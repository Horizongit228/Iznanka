package io.github.horizongit228.iznanka;

import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.minecraft.block.*;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import java.util.*;

/** One-way player edits. No entity data, inventories, loot tables or forced chunk loading. */
public final class BuildMirror {
    private record Capture(ServerWorld world,BlockPos origin,Set<BlockPos> changed){}
    private static final ThreadLocal<Capture> ACTIVE=new ThreadLocal<>();
    private static final Map<ServerWorld,LinkedHashSet<Long>> LOADED=new WeakHashMap<>();
    private static boolean warned;
    private BuildMirror(){}
    private static MirrorJournal journal(ServerWorld world){
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(MirrorJournal.TYPE,"iznanka_build_mirror_v1");
    }
    public static void register(){
        ServerChunkEvents.CHUNK_LOAD.register((world,chunk)->{
            if(world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN))LOADED.computeIfAbsent(world,w->new LinkedHashSet<>()).add(chunk.getPos().toLong());
        });
        ServerChunkEvents.CHUNK_UNLOAD.register((world,chunk)->{var set=LOADED.get(world);if(set!=null)set.remove(chunk.getPos().toLong());});
        ServerTickEvents.END_WORLD_TICK.register(BuildMirror::tick);
        ServerTickEvents.END_SERVER_TICK.register(server->ACTIVE.remove());
    }
    public static void begin(World world,BlockPos origin){
        ACTIVE.remove();
        if(world instanceof ServerWorld sw&&world.getRegistryKey().equals(World.OVERWORLD)&&IznankaSettings.GAME.on("mirror_builds"))
            ACTIVE.set(new Capture(sw,origin.toImmutable(),new LinkedHashSet<>()));
    }
    public static void changed(World world,BlockPos pos){
        var c=ACTIVE.get();
        if(c!=null&&c.world()==world&&c.changed().size()<256&&Math.abs(pos.getX()-c.origin().getX())<=4&&Math.abs(pos.getY()-c.origin().getY())<=4&&Math.abs(pos.getZ()-c.origin().getZ())<=4)c.changed().add(pos.toImmutable());
    }
    public static void finish(boolean success){
        var c=ACTIVE.get();ACTIVE.remove();
        if(c==null||!success)return;
        var journal=journal(c.world());
        for(BlockPos pos:c.changed()){
            BlockState state=c.world().getBlockState(pos);
            if(!copyable(state))continue;
            if(!journal.put(pos,state)&&!warned){warned=true;org.slf4j.LoggerFactory.getLogger("Iznanka").warn("Mirror queue limit reached; load corresponding Upside Down chunks.");}
        }
    }
    private static boolean copyable(BlockState state){
        if(state.isAir())return true;
        String id=Registries.BLOCK.getId(state.getBlock()).getPath();
        return Registries.BLOCK.getId(state.getBlock()).getNamespace().equals("minecraft")&&!state.hasBlockEntity()
            &&!(state.getBlock() instanceof FallingBlock)&&state.getFluidState().isEmpty()&&!id.contains("portal")&&!id.contains("command")&&!id.contains("structure")&&!id.equals("bedrock")&&!id.equals("tnt");
    }
    private static <T extends Comparable<T>> BlockState transfer(BlockState from,BlockState to,Property<T> p){
        return to.contains(p)&&p.getValues().contains(from.get(p))?to.with(p,from.get(p)):to;
    }
    private static BlockState infected(BlockState source){
        if(source.isAir())return Blocks.AIR.getDefaultState();
        Block block=Iznanka.CORRUPTION.getOrDefault(source.getBlock(),source.getBlock());
        BlockState result=block.getDefaultState();
        for(Property<?> property:source.getProperties())result=transfer(source,result,property);
        return result;
    }
    private static boolean protectedBlock(BlockState st){
        return st.hasBlockEntity()||st.isOf(MindFlayer.NODE)||st.isOf(SurfaceRifts.GATE)||st.isOf(RiftSite.MEMBRANE)||st.isOf(LivingEnvironment.ORGANIC_RIFT)||st.isOf(LivingEnvironment.HIVE_HEART)||st.isOf(Iznanka.HIVE_CORE)||st.isOf(Blocks.BEDROCK)||st.isOf(Blocks.END_PORTAL)||st.isOf(Blocks.NETHER_PORTAL);
    }
    private static void tick(ServerWorld world){
        if(!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)||!IznankaSettings.GAME.on("mirror_builds"))return;
        var loaded=LOADED.get(world);if(loaded==null||loaded.isEmpty())return;
        var journal=journal(world);if(journal.size()==0)return;
        int budget=IznankaSettings.GAME.get("mirror_budget");
        // Apply to already-loaded destination chunks only; rotate through loaded chunks.
        int scanned=0;
        var it=loaded.iterator();var rotate=new ArrayList<Long>();
        while(it.hasNext()&&scanned++<64&&budget>0){
            long key=it.next();it.remove();rotate.add(key);
            var pending=journal.get(key);if(pending==null)continue;
            ChunkPos cp=new ChunkPos(key);
            if(world.getChunkManager().getWorldChunk(cp.x,cp.z)==null)continue;
            // Put lower blocks before upper blocks where possible.
            var entries=new ArrayList<>(pending.entrySet());
            entries.sort(Comparator.comparingInt(e->BlockPos.fromLong(e.getKey()).getY()));
            for(var e:entries){
                if(budget--<=0)break;
                BlockPos pos=BlockPos.fromLong(e.getKey());
                if(pos.getY()<=world.getBottomY()||pos.getY()>=world.getTopY()||!world.getWorldBorder().contains(pos)){journal.remove(key,e.getKey());continue;}
                BlockState old=world.getBlockState(pos),target=infected(e.getValue());
                if(protectedBlock(old)||target.hasBlockEntity()){journal.remove(key,e.getKey());continue;}
                if(!target.isAir()&&!world.getOtherEntities(null,new Box(pos)).isEmpty())continue;
                if(old.equals(target)||world.setBlockState(pos,target,Block.NOTIFY_LISTENERS))journal.remove(key,e.getKey());
            }
        }
        loaded.addAll(rotate);
    }
    /** Explicit import of an existing cuboid, including its air; all source chunks must be loaded. */
    public static int snapshot(ServerWorld source,BlockPos a,BlockPos b){
        if(!source.getRegistryKey().equals(World.OVERWORLD))return -1;
        int x0=Math.min(a.getX(),b.getX()),x1=Math.max(a.getX(),b.getX()),y0=Math.min(a.getY(),b.getY()),y1=Math.max(a.getY(),b.getY()),z0=Math.min(a.getZ(),b.getZ()),z1=Math.max(a.getZ(),b.getZ());
        if(y0<=source.getBottomY()||y1>=source.getTopY()||(long)x1-x0>=48||(long)y1-y0>=48||(long)z1-z0>=48)return -1;
        long volume=(long)(x1-x0+1)*(y1-y0+1)*(z1-z0+1);
        if(volume>32768)return -1;
        for(int x=x0>>4;x<=x1>>4;x++)for(int z=z0>>4;z<=z1>>4;z++)if(source.getChunkManager().getWorldChunk(x,z)==null)return -1;
        var journal=journal(source);if(journal.size()+volume>MirrorJournal.MAX_PENDING)return -1;
        int count=0;
        for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++){
            BlockPos p=new BlockPos(x,y,z);
            if(!source.getWorldBorder().contains(p))continue;
            BlockState st=source.getBlockState(p);
            if(copyable(st)&&journal.put(p,st))count++;
        }
        return count;
    }
}
