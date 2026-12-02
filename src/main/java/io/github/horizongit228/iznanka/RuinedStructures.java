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
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.WorldChunk;
import java.util.*;

public final class RuinedStructures {
    private static final Map<ServerWorld,LinkedHashMap<ChunkPos,Boolean>> QUEUE=new WeakHashMap<>();
    private RuinedStructures(){}
    public static void queue(ServerWorld world,WorldChunk chunk,boolean fresh){
        QUEUE.computeIfAbsent(world,w->new LinkedHashMap<>()).merge(chunk.getPos(),fresh,(a,b)->a||b);
    }
    private static boolean masonry(BlockState state){
        if(state.isAir()||state.hasBlockEntity()||state.getBlock() instanceof LivingGrowthBlock)return false;
        String n=Registries.BLOCK.getId(state.getBlock()).getPath();
        if(n.contains("portal")||n.contains("obsidian")||n.endsWith("_ore")||n.contains("redstone")||
            n.contains("tnt")||n.contains("spawner")||n.contains("vault")||n.contains("command")||n.contains("bedrock"))return false;
        return state.getBlock() instanceof StairsBlock||state.getBlock() instanceof SlabBlock||
            state.getBlock() instanceof WallBlock||state.getBlock() instanceof FenceBlock||
            n.contains("sandstone")||n.contains("terracotta")||n.contains("brick")||n.contains("cobblestone")||
            n.contains("plank")||n.contains("prismarine")||n.contains("polished")||n.contains("chiseled")||
            n.contains("tuff")||n.contains("glass")||n.contains("concrete")||n.contains("copper")||
            n.contains("stone")||n.contains("quartz")||n.endsWith("_log")||n.endsWith("_wood")||
            n.endsWith("_wool")||n.contains("snow")||n.contains("ice")||n.contains("mud")||n.contains("packed");
    }
    private static boolean water(ServerWorld world,BlockPos p){return world.getBlockState(p).isOf(Blocks.WATER);}
    private static boolean exposed(ServerWorld world,BlockPos p){
        for(Direction d:Direction.values())if(world.getBlockState(p.offset(d)).isAir()||water(world,p.offset(d)))return true;
        return false;
    }
    private static boolean wet(ServerWorld world,BlockPos p){
        if(!world.getFluidState(p).isEmpty())return true;
        for(Direction d:Direction.values())if(!world.getFluidState(p.offset(d)).isEmpty())return true;
        return false;
    }
    private static boolean vacant(ServerWorld world,BlockPos p){return world.getOtherEntities(null,new Box(p)).isEmpty();}
    private static boolean cache(ServerWorld world,BlockPos p,String family,Random rng){
        if(!(world.getBlockState(p).isAir()||water(world,p))||!vacant(world,p))return false;
        if(!world.getBlockState(p.down()).isFullCube(world,p.down())||world.getBlockState(p.down()).isOf(Blocks.BEDROCK))return false;
        if(!world.setBlockState(p,Blocks.BARREL.getDefaultState().with(net.minecraft.state.property.Properties.FACING,Direction.UP),Block.NOTIFY_ALL))return false;
        if(!(world.getBlockEntity(p) instanceof BarrelBlockEntity barrel))return false;
        barrel.setStack(4,new ItemStack(RuinsLore.get(family)));
        barrel.setStack(11,new ItemStack(RuinsLore.reward(family,false),1+rng.nextInt(3)));
        barrel.setStack(15,new ItemStack(RuinsLore.reward(family,true),1));
        barrel.setStack(22,new ItemStack(Iznanka.ECHO_FRAGMENT));
        barrel.markDirty();
        if(rng.nextInt(3)==0)CurseContent.placeNear(world,p);
        return true;
    }
    private static boolean decorate(ServerWorld world,BlockPos p,Random rng){
        if(!vacant(world,p))return false;
        if(water(world,p)){
            if(!world.getBlockState(p.down()).isFullCube(world,p.down())||rng.nextInt(4)!=0)return false;
            return world.setBlockState(p,Iznanka.VEIN_BLOCK.getDefaultState(),Block.NOTIFY_LISTENERS);
        }
        if(!world.getBlockState(p).isAir()||!world.getFluidState(p).isEmpty())return false;
        Direction[] ds=Direction.values();int first=rng.nextInt(ds.length);
        for(int i=0;i<ds.length;i++){
            Direction out=ds[(first+i)%ds.length];
            BlockPos support=p.offset(out.getOpposite());
            if(!world.getBlockState(support).isFullCube(world,support))continue;
            BlockState placed=LivingEnvironment.chooseGrowth(out,rng).getDefaultState().with(LivingGrowthBlock.FACING,out);
            if(placed.canPlaceAt(world,p))return world.setBlockState(p,placed,Block.NOTIFY_LISTENERS);
        }
        return false;
    }
    private static int processPiece(ServerWorld world,ChunkPos pos,BlockBox box,String family,Random rng,int budget,boolean fresh,boolean needsCache,boolean[] madeCache){
        int x0=Math.max(pos.getStartX()+1,box.getMinX()),x1=Math.min(pos.getStartX()+14,box.getMaxX());
        int z0=Math.max(pos.getStartZ()+1,box.getMinZ()),z1=Math.min(pos.getStartZ()+14,box.getMaxZ());
        int y0=Math.max(world.getBottomY()+1,box.getMinY()),y1=Math.min(world.getTopY()-2,box.getMaxY());
        if(x0>x1||z0>z1||y0>y1||budget<=0)return budget;
        int volume=(x1-x0+1)*(z1-z0+1)*(y1-y0+1);
        int attempts=Math.min(budget,Math.min(450,Math.max(100,volume/2)));
        List<BlockPos> candidates=new ArrayList<>();
        List<BlockPos> spaces=new ArrayList<>();
        for(int i=0;i<attempts;i++){
            BlockPos p=new BlockPos(x0+rng.nextInt(x1-x0+1),y0+rng.nextInt(y1-y0+1),z0+rng.nextInt(z1-z0+1));
            BlockState st=world.getBlockState(p);
            if(st.isAir()||water(world,p)){spaces.add(p);continue;}
            if(masonry(st)&&exposed(world,p))candidates.add(p);
        }
        // Cluster damage into visible breaches before adding growth. Old structures also receive a bounded pass.
        int cap=IznankaSettings.GAME.on("structure_damage")?Math.min(fresh?42:25,Math.max(3,volume/45)):0,damaged=0;
        Set<BlockPos> visited=new HashSet<>();
        for(BlockPos center:candidates){
            if(damaged>=cap)break;
            if(visited.contains(center)||(damaged>0&&rng.nextInt(4)!=0))continue;
            for(int dy=0;dy<=1&&damaged<cap;dy++)for(int dx=-1;dx<=1&&damaged<cap;dx++)for(int dz=-1;dz<=1&&damaged<cap;dz++){
                if(Math.abs(dx)+Math.abs(dz)>1||(dx!=0||dy!=0||dz!=0)&&rng.nextInt(4)==0)continue;
                BlockPos p=center.add(dx,dy,dz);
                if(p.getX()<x0||p.getX()>x1||p.getZ()<z0||p.getZ()>z1||p.getY()<y0||p.getY()>y1||!visited.add(p))continue;
                BlockState st=world.getBlockState(p);
                if(!masonry(st)||!exposed(world,p)||!vacant(world,p))continue;
                boolean submerged=wet(world,p);
                BlockState replacement=submerged||rng.nextInt(4)==0?Iznanka.FOSSILIZED_TENDRILS.getDefaultState():Blocks.AIR.getDefaultState();
                if(world.setBlockState(p,replacement,Block.NOTIFY_ALL)){damaged++;if(replacement.isAir())spaces.add(p);}
            }
        }
        if(needsCache&&!madeCache[0])for(BlockPos p:spaces)if(cache(world,p,family,rng)){madeCache[0]=true;break;}
        int growths=0;
        int limit=(HiveZones.region(new BlockPos(pos.getStartX(),0,pos.getStartZ()))==2?76:48)*IznankaSettings.GAME.get("organic_density")/100;
        for(BlockPos p:spaces){if(growths>=limit)break;if(decorate(world,p,rng))growths++;}
        return budget-attempts;
    }
    public static void tick(ServerWorld world){
        if(!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)||world.getTime()%3!=0)return;
        var pending=QUEUE.get(world);if(pending==null||pending.isEmpty())return;
        var it=pending.entrySet().iterator();var entry=it.next();ChunkPos pos=entry.getKey();boolean fresh=entry.getValue();it.remove();
        WorldChunk chunk=world.getChunkManager().getWorldChunk(pos.x,pos.z);if(chunk==null)return;
        var processed=world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE,"iznanka_structures_v3");
        var outposts=world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE,"iznanka_outpost_ruins_v1");
        boolean genericDone=processed.contains(pos.toLong());
        if(genericDone&&(outposts.contains(pos.toLong())||!IznankaSettings.GAME.on("structure_damage")))return;
        var cacheState=world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE,"iznanka_structure_caches_v1");
        var registry=world.getRegistryManager().get(RegistryKeys.STRUCTURE);
        Set<StructureStart> starts=new LinkedHashSet<>(world.getStructureAccessor().getStructureStarts(pos,structure->true));
        starts.addAll(chunk.getStructureStarts().values());
        if(!outposts.contains(pos.toLong())&&IznankaSettings.GAME.on("structure_damage")){
            for(StructureStart start:starts){
                Identifier id=registry.getId(start.getStructure());
                if(id==null||!id.getPath().equals("pillager_outpost")||start.getChildren().isEmpty())continue;
                for(var piece:start.getChildren())damageOutpost(world,pos,piece.getBoundingBox());
            }
            outposts.add(pos.toLong());
            chunk.setNeedsSaving(true);
        }
        if(genericDone)return;
        int budget=2400;
        for(StructureStart start:starts){
            if(start.getChildren().isEmpty())continue;
            Identifier id=registry.getId(start.getStructure());if(id==null)continue;
            String family=RuinsLore.family(id.getPath());
            long key=start.getPos().toLong()^((long)id.toString().hashCode()*0x9E3779B97F4A7C15L);
            boolean needsCache=!cacheState.contains(key);
            Random rng=Random.create(world.getSeed()^key^pos.toLong()^0x83a1L);
            boolean[] made={false};
            for(var piece:start.getChildren()){
                BlockBox box=piece.getBoundingBox();
                if(id.getPath().equals("buried_treasure"))box=new BlockBox(box.getMinX()-2,box.getMinY()-1,box.getMinZ()-2,box.getMaxX()+2,box.getMaxY()+3,box.getMaxZ()+2);
                budget=processPiece(world,pos,box,family,rng,budget,fresh,needsCache,made);
                if(budget<=0)break;
            }
            if(made[0])cacheState.add(key);
            if(budget<=0)break;
        }
        // Dungeon features have no registered structure starts. Detect spawners surrounded by cobblestone.
        for(BlockPos spawner:new ArrayList<>(chunk.getBlockEntityPositions())){
            if(budget<=0)break;
            if(!world.getBlockState(spawner).isOf(Blocks.SPAWNER))continue;
            int cobble=0;
            for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++){
                BlockPos test=spawner.add(dx,-1,dz);
                if(!new ChunkPos(test).equals(pos))continue;
                if(Registries.BLOCK.getId(world.getBlockState(test).getBlock()).getPath().contains("cobblestone"))cobble++;
            }
            if(cobble<4)continue;
            long key=spawner.asLong()^0x4272F991L;boolean[] made={false};
            BlockBox room=new BlockBox(spawner.getX()-4,spawner.getY()-1,spawner.getZ()-4,spawner.getX()+4,spawner.getY()+3,spawner.getZ()+4);
            budget=processPiece(world,pos,room,"mine",Random.create(world.getSeed()^key),budget,fresh,!cacheState.contains(key),made);
            if(made[0])cacheState.add(key);
        }
        // Desert wells: recognize their cross-shaped water basin and sandstone roof.
        if(budget>0)for(int x=pos.getStartX()+2;x<=pos.getStartX()+13&&budget>0;x++)for(int z=pos.getStartZ()+2;z<=pos.getStartZ()+13&&budget>0;z++){
            int top=world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,x,z);
            for(int y=top-6;y<=top-2;y++){
                if(y<=world.getBottomY()||y+4>=world.getTopY())continue;
                BlockPos p=new BlockPos(x,y,z);
                if(!water(world,p)||!sandstone(world,p.down())||!sandstone(world,p.up(4)))continue;
                if(!water(world,p.north())||!water(world,p.south())||!water(world,p.east())||!water(world,p.west()))continue;
                if(!sandstone(world,p.north(2))||!sandstone(world,p.south(2))||!sandstone(world,p.east(2))||!sandstone(world,p.west(2)))continue;
                long key=p.asLong()^0x53AB219L;boolean[] made={false};
                budget=processPiece(world,pos,new BlockBox(x-2,y-1,z-2,x+2,y+4,z+2),"temple",Random.create(world.getSeed()^key),budget,fresh,!cacheState.contains(key),made);
                if(made[0])cacheState.add(key);break;
            }
        }
        processed.add(pos.toLong());chunk.setNeedsSaving(true);
    }
    /**
     * Scan actual masonry instead of randomly sampling air in a tall tower's bounding box.
     * Cuts are seeded by the whole piece, so adjacent chunks agree on their location.
     */
    private static void damageOutpost(ServerWorld world,ChunkPos cp,BlockBox box){
        int x0=Math.max(cp.getStartX(),box.getMinX()),x1=Math.min(cp.getStartX()+15,box.getMaxX());
        int z0=Math.max(cp.getStartZ(),box.getMinZ()),z1=Math.min(cp.getStartZ()+15,box.getMaxZ());
        int y0=Math.max(world.getBottomY()+1,box.getMinY()),y1=Math.min(world.getTopY()-2,box.getMaxY());
        if(x0>x1||z0>z1||y0>y1)return;
        int height=y1-y0+1;
        int cx=(box.getMinX()+box.getMaxX())/2,cz=(box.getMinZ()+box.getMaxZ())/2;
        long seed=world.getSeed()^new BlockPos(cx,box.getMinY(),cz).asLong()^0x6C1D90AL;
        Random rng=Random.create(seed);
        boolean axis=rng.nextBoolean();
        int side=rng.nextBoolean()?1:-1;
        int level=y0+Math.max(1,height/3);
        int roof=y0+Math.max(1,height*3/4);
        int width=Math.max(2,Math.min(4,(axis?box.getMaxZ()-box.getMinZ():box.getMaxX()-box.getMinX())/3));
        List<BlockPos> targets=new ArrayList<>();
        List<BlockPos> fallback=new ArrayList<>();
        for(int y=y0+1;y<=y1;y++)for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++){
            BlockPos p=new BlockPos(x,y,z);
            BlockState st=world.getBlockState(p);
            if(!masonry(st)||!world.getFluidState(p).isEmpty())continue;
            String name=Registries.BLOCK.getId(st.getBlock()).getPath();
            // The tower uses dark oak, cobblestone, fences and slabs. Do not excavate the natural hillside.
            if(!(name.contains("plank")||name.contains("_log")||name.contains("_wood")||name.contains("cobblestone")||name.contains("brick")||name.contains("glass")||st.getBlock() instanceof FenceBlock||st.getBlock() instanceof StairsBlock||st.getBlock() instanceof SlabBlock))continue;
            int along=axis?z-cz:x-cx, across=axis?x-cx:z-cz;
            boolean hole=y>=level&&y<level+Math.min(5,height/3+1)&&Math.abs(along)<=width&&across*side>=1;
            boolean roofLoss=y>=roof&&across*side>=1&&along>=0&&along<=width+2;
            boolean secondHole=y>=level+Math.max(3,height/4)&&y<level+Math.max(3,height/4)+3&&across*side<=-2&&Math.abs(along+2)<=2;
            if(hole||roofLoss||secondHole)targets.add(p);
            else if(y>=level&&y<=roof&&Math.abs(along)<=width+1&&across*side>=1)fallback.add(p);
        }
        int limit=height>=12?80:18,damaged=0;
        // Keep a recognizable silhouette and retain containers, banners and other block entities.
        for(BlockPos p:targets){
            if(damaged>=limit)break;
            if(!vacant(world,p))continue;
            if(world.setBlockState(p,Blocks.AIR.getDefaultState(),Block.NOTIFY_ALL))damaged++;
        }
        // Thin structures / unusual piece bounds still receive a visible local breach.
        if(damaged<Math.min(8,limit))for(BlockPos p:fallback){
            if(damaged>=Math.min(12,limit))break;
            if(!vacant(world,p)||!masonry(world.getBlockState(p)))continue;
            if(world.setBlockState(p,Blocks.AIR.getDefaultState(),Block.NOTIFY_ALL))damaged++;
        }
    }
    private static boolean sandstone(ServerWorld world,BlockPos p){return Registries.BLOCK.getId(world.getBlockState(p).getBlock()).getPath().contains("sandstone");}
}
