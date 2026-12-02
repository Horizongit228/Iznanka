package io.github.horizongit228.iznanka;

import net.minecraft.block.*;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.chunk.WorldChunk;
import java.util.*;

/** One pass per loaded chunk; the original structure bounding boxes are preserved. */
public final class RuinedStructures {
    private static final Map<ServerWorld,LinkedHashMap<ChunkPos,Boolean>> QUEUE=new WeakHashMap<>();
    private RuinedStructures(){}
    public static void queue(ServerWorld world,WorldChunk chunk,boolean fresh){
        if(chunk.getStructureReferences().isEmpty())return;
        QUEUE.computeIfAbsent(world,w->new LinkedHashMap<>()).merge(chunk.getPos(),fresh,(a,b)->a||b);
    }
    public static void tick(ServerWorld world){
        if(!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)||world.getTime()%3!=0)return;
        var pending=QUEUE.get(world);if(pending==null||pending.isEmpty())return;
        var it=pending.entrySet().iterator();var entry=it.next();ChunkPos pos=entry.getKey();boolean fresh=entry.getValue();it.remove();
        WorldChunk chunk=world.getChunkManager().getWorldChunk(pos.x,pos.z);if(chunk==null)return;
        var processed=world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE,"iznanka_structures_v1");
        if(processed.contains(pos.toLong()))return;
        var cacheState=world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE,"iznanka_structure_caches_v1");
        var registry=world.getRegistryManager().get(RegistryKeys.STRUCTURE);
        var starts=world.getStructureAccessor().getStructureStarts(pos,structure->{Identifier id=registry.getId(structure);return id!=null&&id.getNamespace().equals("minecraft");});
        if(starts.isEmpty())return;
        int budget=900;
        for(StructureStart start:starts){
            Identifier id=registry.getId(start.getStructure());if(id==null)continue;
            String family=RuinsLore.family(id.getPath());
            long key=start.getPos().toLong()^((long)id.toString().hashCode()*0x9E3779B97F4A7C15L);
            boolean needsCache=!cacheState.contains(key);
            Random rng=Random.create(world.getSeed()^key^pos.toLong());
            int damaged=0,growths=0;
            for(var piece:start.getChildren()){
                BlockBox box=piece.getBoundingBox();
                int x0=Math.max(pos.getStartX()+1,box.getMinX()),x1=Math.min(pos.getStartX()+14,box.getMaxX());
                int z0=Math.max(pos.getStartZ()+1,box.getMinZ()),z1=Math.min(pos.getStartZ()+14,box.getMaxZ());
                int y0=Math.max(world.getBottomY()+1,box.getMinY()),y1=Math.min(world.getTopY()-2,box.getMaxY());
                if(x0>x1||z0>z1||y0>y1)continue;
                int attempts=Math.min(150,Math.max(32,(x1-x0+1)*(z1-z0+1)*(y1-y0+1)/4));
                for(int i=0;i<attempts&&budget>0;i++,budget--){
                    BlockPos p=new BlockPos(x0+rng.nextInt(x1-x0+1),y0+rng.nextInt(y1-y0+1),z0+rng.nextInt(z1-z0+1));
                    BlockState state=world.getBlockState(p);
                    if(!world.getFluidState(p).isEmpty()||state.hasBlockEntity())continue;
                    if(state.isAir()){
                        if(needsCache&&world.getBlockState(p.up()).isAir()&&world.getBlockState(p.down()).isFullCube(world,p.down())
                              && !world.getBlockState(p.down()).isOf(Blocks.BEDROCK)){
                            if(world.setBlockState(p,Blocks.BARREL.getDefaultState().with(net.minecraft.state.property.Properties.FACING,Direction.UP),Block.NOTIFY_ALL)
                                    &&world.getBlockEntity(p) instanceof BarrelBlockEntity barrel){
                                barrel.setStack(4,new ItemStack(RuinsLore.get(family)));
                                barrel.setStack(11,new ItemStack(RuinsLore.reward(family,false),1+rng.nextInt(3)));
                                barrel.setStack(15,new ItemStack(RuinsLore.reward(family,true),1));
                                barrel.setStack(22,new ItemStack(Iznanka.ECHO_FRAGMENT));
                                barrel.markDirty();cacheState.add(key);needsCache=false;continue;
                            }
                        }
                        if(growths>=28)continue;
                        for(Direction out:Direction.values()){
                            BlockPos support=p.offset(out.getOpposite());BlockState below=world.getBlockState(support);
                            if(!below.isFullCube(world,support))continue;
                            Block growth=out==Direction.DOWN?LivingEnvironment.HANGING_TENDRILS:out==Direction.UP?LivingEnvironment.ARTERY_ROOTS:LivingEnvironment.CLINGING_VINES;
                            if(rng.nextInt(5)==0)growth=LivingEnvironment.WATCHER_GROWTH;
                            var placed=growth.getDefaultState().with(LivingGrowthBlock.FACING,out);
                            if(placed.canPlaceAt(world,p)){world.setBlockState(p,placed,Block.NOTIFY_LISTENERS);growths++;break;}
                        }
                    } else if(fresh&&!family.equals("village")&&damaged<20&&y0<p.getY()&&rng.nextInt(4)==0){
                        Identifier blockId=Registries.BLOCK.getId(state.getBlock());String name=blockId.getPath();
                        if(!blockId.getNamespace().equals("iznanka"))continue;
                        if(name.contains("portal")||name.contains("ore")||name.contains("redstone")||name.contains("copper")||name.contains("obsidian"))continue;
                        boolean masonry=name.endsWith("_planks")||name.contains("stone_brick")||name.contains("cobblestone")||name.endsWith("_glass")||name.endsWith("_glass_pane");
                        if(masonry){
                            boolean exposed=false;
                            for(Direction d:Direction.values())if(world.getBlockState(p.offset(d)).isAir()){exposed=true;break;}
                            if(exposed){world.setBlockState(p,rng.nextInt(3)==0?Iznanka.FOSSILIZED_TENDRILS.getDefaultState():Blocks.AIR.getDefaultState(),Block.NOTIFY_ALL);damaged++;}
                        }
                    }
                }
                if(budget<=0)break;
            }
            if(budget<=0)break;
        }
        processed.add(pos.toLong());chunk.setNeedsSaving(true);
    }
}
