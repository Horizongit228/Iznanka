package io.github.horizongit228.iznanka;

import net.minecraft.block.*;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.*;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.WorldChunk;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import java.util.*;

/** Additional ecology without replacing the original terrain generator or structure coordinates. */
public final class HiveZones {
    private static final Map<ServerWorld,LinkedHashSet<ChunkPos>> QUEUE=new WeakHashMap<>();
    private HiveZones(){}
    public static int region(BlockPos p){
        long x=Math.floorDiv(p.getX(),128),z=Math.floorDiv(p.getZ(),128);
        long h=x*341873128712L^z*132897987541L;
        h=(h^(h>>>33))*0xff51afd7ed558ccdL;
        return (int)Math.floorMod(h,3);
    }
    public static void register(){
        ServerChunkEvents.CHUNK_LOAD.register((world,chunk)->{
            if(world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN))QUEUE.computeIfAbsent(world,w->new LinkedHashSet<>()).add(chunk.getPos());
        });
        ServerChunkEvents.CHUNK_UNLOAD.register((world,chunk)->{var q=QUEUE.get(world);if(q!=null)q.remove(chunk.getPos());});
        ServerTickEvents.END_WORLD_TICK.register(HiveZones::tick);
    }
    private static void tick(ServerWorld world){
        if(!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)||world.getTime()%4!=1||IznankaSettings.GAME.get("organic_density")==0)return;
        var q=QUEUE.get(world);if(q==null||q.isEmpty())return;
        var it=q.iterator();ChunkPos cp=it.next();it.remove();
        WorldChunk chunk=world.getChunkManager().getWorldChunk(cp.x,cp.z);if(chunk==null)return;
        var done=world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE,"iznanka_ecology_v1");
        if(done.contains(cp.toLong()))return;
        Random rng=Random.create(world.getSeed()^cp.toLong()*0x9E3779B97F4A7C15L^0x904321L);
        int zone=region(new BlockPos(cp.getStartX()+8,0,cp.getStartZ()+8));
        int density=IznankaSettings.GAME.get("organic_density");
        int count=0,limit=(zone==2?54:zone==1?34:22)*density/100;
        boolean heart=false;
        for(int i=0;i<320*density/100&&count<limit;i++){
            int x=cp.getStartX()+1+rng.nextInt(14),z=cp.getStartZ()+1+rng.nextInt(14);
            int top=world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,x,z);
            int low=world.getBottomY()+2,high=Math.min(top-3,world.getTopY()-2);
            if(high<=low)continue;
            int y=i<80?top+rng.nextInt(4)-1:low+rng.nextInt(high-low+1);
            if(y<=low||y>=world.getTopY()-1)continue;
            BlockPos p=new BlockPos(x,y,z);
            if(!world.getOtherEntities(null,new Box(p)).isEmpty())continue;
            if(world.getBlockState(p).isOf(Blocks.WATER)&&zone==2&&rng.nextInt(5)==0){
                BlockState floor=world.getBlockState(p.down());
                if(floor.isFullCube(world,p.down())&&Registries.BLOCK.getId(floor.getBlock()).getNamespace().equals(Iznanka.MOD_ID)){
                    world.setBlockState(p,Iznanka.VEIN_BLOCK.getDefaultState(),Block.NOTIFY_LISTENERS);count++;
                }
                continue;
            }
            if(!world.getBlockState(p).isAir()||!world.getFluidState(p).isEmpty())continue;
            Direction[] directions=Direction.values();int first=rng.nextInt(directions.length);
            for(int d=0;d<directions.length;d++){
                Direction out=directions[(first+d)%directions.length];BlockPos support=p.offset(out.getOpposite());
                BlockState floor=world.getBlockState(support);
                if(!floor.isFullCube(world,support)||!Registries.BLOCK.getId(floor.getBlock()).getNamespace().equals(Iznanka.MOD_ID))continue;
                Block block=LivingEnvironment.chooseGrowth(out,rng);
                if(!heart&&zone==2&&out==Direction.UP&&y<top-12&&rng.nextInt(10)==0){block=LivingEnvironment.HIVE_HEART;}
                else if(zone==1&&out==Direction.UP&&rng.nextInt(3)==0)block=LivingEnvironment.ECHO_OBELISK;
                else if(zone==2&&rng.nextInt(3)==0)block=out==Direction.DOWN?LivingEnvironment.HANGING_ROOT_NET:LivingEnvironment.NERVE_JUNCTION;
                var state=block.getDefaultState().with(LivingGrowthBlock.FACING,out);
                if(state.canPlaceAt(world,p)&&world.setBlockState(p,state,Block.NOTIFY_LISTENERS)){
                    count++;if(block==LivingEnvironment.HIVE_HEART)heart=true;break;
                }
            }
        }
        // A bounded second pass decorates genuinely deep caves even in previously generated chunks.
        done.add(cp.toLong());chunk.setNeedsSaving(true);
    }
}
