package io.github.horizongit228.iznanka;

import net.minecraft.block.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;
import java.util.*;

public final class AbandonedVillages {
    private static final Map<ServerWorld, LinkedHashMap<ChunkPos,Boolean>> PENDING = new WeakHashMap<>();
    private AbandonedVillages(){}
    public static void queue(ServerWorld world,WorldChunk chunk,boolean damage) {
        var registry=world.getRegistryManager().get(RegistryKeys.STRUCTURE);
        boolean village=chunk.getStructureReferences().keySet().stream().anyMatch(s -> isVillage(registry.getId(s)));
        if(village) PENDING.computeIfAbsent(world,w->new LinkedHashMap<>()).put(chunk.getPos(),damage&&IznankaSettings.GAME.on("structure_damage"));
    }
    private static boolean isVillage(Identifier id) {
        return id!=null && id.getNamespace().equals("minecraft") && id.getPath().startsWith("village_");
    }
    public static void tick(ServerWorld world) {
        if(!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)) return;
        if(world.getTime()%20==0) {
            List<Entity> remove=new ArrayList<>();
            for(Entity e:world.iterateEntities())
                if(e.getType()==EntityType.VILLAGER||e.getType()==EntityType.WANDERING_TRADER||e.getType()==EntityType.IRON_GOLEM) remove.add(e);
            remove.forEach(Entity::discard);
        }
        var pending=PENDING.get(world);
        if(pending==null||pending.isEmpty())return;
        var it=pending.entrySet().iterator();
        var entry=it.next();ChunkPos pos=entry.getKey();boolean damage=entry.getValue();it.remove();
        WorldChunk chunk=world.getChunkManager().getWorldChunk(pos.x,pos.z);
        if(chunk==null)return;
        var registry=world.getRegistryManager().get(RegistryKeys.STRUCTURE);
        var starts=world.getStructureAccessor().getStructureStarts(pos,s->isVillage(registry.getId(s)));
        if(starts.isEmpty())return;
        List<BlockBox> rooms=new ArrayList<>();
        for(StructureStart start:starts) for(var piece:start.getChildren()) rooms.add(piece.getBoundingBox());
        BlockPos.Mutable p=new BlockPos.Mutable();
        int minX=pos.getStartX(),minZ=pos.getStartZ();
        for(BlockBox box:rooms) {
            int fromX=Math.max(minX,box.getMinX()),toX=Math.min(minX+15,box.getMaxX());
            int fromZ=Math.max(minZ,box.getMinZ()),toZ=Math.min(minZ+15,box.getMaxZ());
            int fromY=Math.max(world.getBottomY(),box.getMinY()),toY=Math.min(world.getTopY()-1,box.getMaxY());
            for(int y=fromY;y<=toY;y++)for(int x=fromX;x<=toX;x++)for(int z=fromZ;z<=toZ;z++){
                p.set(x,y,z);
                BlockState state=world.getBlockState(p);
                if(state.hasBlockEntity()||!world.getFluidState(p).isEmpty())continue;
                Block b=state.getBlock();
                if(b instanceof DoorBlock) { world.setBlockState(p,Blocks.AIR.getDefaultState(),Block.NOTIFY_ALL); continue; }
                if(!damage)continue;
                String name=net.minecraft.registry.Registries.BLOCK.getId(b).getPath();
                boolean glass=name.contains("glass")||name.contains("iron_bars");
                boolean building=b instanceof StairsBlock||b instanceof SlabBlock||b instanceof FenceBlock
                    ||name.endsWith("_planks")||name.endsWith("_terracotta")||name.contains("brick")||name.contains("cobblestone");
                if(!glass&&!building)continue;
                long h=(long)x*341873128712L+(long)z*132897987541L+(long)y*42317861L+world.getSeed();
                h=(h^(h>>>33))*0xff51afd7ed558ccdL;
                int chance=(int)((h>>>33)%100);
                if(chance<(glass?55:11)) world.setBlockState(p,Blocks.AIR.getDefaultState(),Block.NOTIFY_ALL);
                else if(chance<16&&building&&state.isFullCube(world,p))world.setBlockState(p,Iznanka.FOSSILIZED_TENDRILS.getDefaultState(),Block.NOTIFY_ALL);
            }
        }
        chunk.setNeedsSaving(true);
    }
}
