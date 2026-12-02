package io.github.horizongit228.iznanka;

import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.minecraft.block.*;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import net.minecraft.world.Heightmap;
import java.util.*;

public final class OverworldInfection {
    private static final Map<ServerWorld,LinkedHashSet<BlockPos>> SOURCES=new WeakHashMap<>();
    private OverworldInfection(){}
    public static void register(){
        ServerChunkEvents.CHUNK_LOAD.register((world,chunk)->{
            if(!world.getRegistryKey().equals(World.OVERWORLD))return;
            var sections=chunk.getSectionArray();
            for(int i=0;i<sections.length;i++){
                var section=sections[i];
                if(section.isEmpty()||!section.hasAny(st->st.isOf(SurfaceRifts.GATE)||RiftSite.isSource(st)))continue;
                for(int y=0;y<16;y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    var st=section.getBlockState(x,y,z);
                    if(st.isOf(SurfaceRifts.GATE)&&st.get(Properties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.LOWER||RiftSite.isSource(st))
                        notice(world,new BlockPos(chunk.getPos().getStartX()+x,world.getBottomY()+i*16+y,chunk.getPos().getStartZ()+z),st);
                }
            }
        });
        ServerChunkEvents.CHUNK_UNLOAD.register((world,chunk)->{var set=SOURCES.get(world);if(set!=null)set.removeIf(p->new ChunkPos(p).equals(chunk.getPos()));});
        ServerTickEvents.END_WORLD_TICK.register(OverworldInfection::tick);
    }
    public static void notice(World world,BlockPos pos,BlockState state){
        if((SurfaceRifts.GATE!=null&&state.isOf(SurfaceRifts.GATE)&&state.get(Properties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.LOWER||RiftSite.isSource(state))&&world instanceof ServerWorld sw&&world.getRegistryKey().equals(World.OVERWORLD))
            {
                SOURCES.computeIfAbsent(sw,w->new LinkedHashSet<>()).add(pos.toImmutable());
                if(RiftSite.isSource(state))RiftSite.index(sw).add(pos);
            }
    }
    /** Immediate visible infection around a newly generated structure, then normal gradual spread. */
    static void seed(ServerWorld world,BlockPos center){
        if(!IznankaSettings.GAME.on("overworld_infection"))return;
        int radius=Math.min(5,IznankaSettings.GAME.get("infection_radius"));
        var rng=world.getRandom();
        for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++){
            int d=dx*dx+dz*dz;
            if(d>radius*radius||d>9&&rng.nextInt(3)==0)continue;
            BlockPos col=center.add(dx,0,dz);
            if(!loaded(world,col)||!world.getWorldBorder().contains(col))continue;
            // Do not pick the roof or alter the arch itself.
            for(int dy=0;dy>=-2;dy--){
                BlockPos p=col.down(1-dy);
                BlockState current=world.getBlockState(p);
                Block replacement=conversion(current);
                if(replacement==null||!current.getFluidState().isEmpty()||current.hasBlockEntity())continue;
                BlockPos above=p.up();
                if(!world.getBlockState(above).isAir()&&!world.getBlockState(above).isOf(RiftSite.MEMBRANE))continue;
                world.setBlockState(p,replacement.getDefaultState(),Block.NOTIFY_LISTENERS);
                if(d>9&&rng.nextInt(3)==0&&world.getBlockState(above).isAir()&&world.getOtherEntities(null,new Box(above)).isEmpty()){
                    BlockState growth=LivingEnvironment.ARTERY_ROOTS.getDefaultState().with(LivingGrowthBlock.FACING,Direction.UP);
                    if(growth.canPlaceAt(world,above))world.setBlockState(above,growth,Block.NOTIFY_LISTENERS);
                }
                break;
            }
        }
    }
    private static Block conversion(BlockState state){
        if(state.isOf(Blocks.GRASS_BLOCK))return Iznanka.DEAD_GRASS;
        if(state.isOf(Blocks.DIRT))return Iznanka.INFECTED_DIRT;
        if(state.isOf(Blocks.COARSE_DIRT))return Iznanka.ROTTED_COARSE_DIRT;
        if(state.isOf(Blocks.STONE))return Iznanka.INFECTED_STONE;
        if(state.isOf(Blocks.SAND))return Iznanka.ASH_SAND;
        if(state.isOf(Blocks.RED_SAND))return Iznanka.BLOOD_SAND;
        if(state.isOf(Blocks.GRAVEL))return Iznanka.INFECTED_GRAVEL;
        if(state.isOf(Blocks.MOSS_BLOCK))return Iznanka.DEAD_MOSS;
        if(state.isOf(Blocks.PODZOL))return Iznanka.WITHERED_PODZOL;
        if(state.isOf(Blocks.MUD))return Iznanka.INFECTED_MUD;
        return null;
    }
    private static boolean infected(BlockState st){
        return st.isOf(Iznanka.DEAD_GRASS)||st.isOf(Iznanka.INFECTED_DIRT)||st.isOf(Iznanka.ROTTED_COARSE_DIRT)||st.isOf(Iznanka.INFECTED_STONE)||st.isOf(Iznanka.ASH_SAND)||st.isOf(Iznanka.BLOOD_SAND)||st.isOf(Iznanka.INFECTED_GRAVEL)||st.isOf(Iznanka.DEAD_MOSS)||st.isOf(Iznanka.WITHERED_PODZOL)||st.isOf(Iznanka.INFECTED_MUD);
    }
    private static boolean loaded(ServerWorld world,BlockPos p){return world.getChunkManager().getWorldChunk(p.getX()>>4,p.getZ()>>4)!=null;}
    private static void tick(ServerWorld world){
        if(!world.getRegistryKey().equals(World.OVERWORLD)||!IznankaSettings.GAME.on("overworld_infection")||world.getTime()%IznankaSettings.GAME.get("infection_interval")!=0)return;
        var set=SOURCES.get(world);if(set==null||set.isEmpty())return;
        var rng=world.getRandom();
        int radius=IznankaSettings.GAME.get("infection_radius"),attempts=IznankaSettings.GAME.get("infection_attempts");
        var it=set.iterator();var rotate=new ArrayList<BlockPos>();int sources=0;
        while(it.hasNext()&&sources++<16){
            BlockPos gate=it.next();it.remove();
            if(!loaded(world,gate))continue;
            BlockState source=world.getBlockState(gate);
            if(!source.isOf(SurfaceRifts.GATE)&&!RiftSite.active(world,gate))continue;
            rotate.add(gate);
            for(int i=0;i<attempts;i++){
                int dx=rng.nextInt(radius*2+1)-radius,dz=rng.nextInt(radius*2+1)-radius;
                if(dx*dx+dz*dz>radius*radius||dx*dx+dz*dz<=1)continue;
                BlockPos column=gate.add(dx,0,dz);
                if(!loaded(world,column)||!world.getWorldBorder().contains(column))continue;
                int top=world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,column.getX(),column.getZ());
                if(Math.abs(top-gate.getY())>6||top<=world.getBottomY()+1||top>=world.getTopY()-2)continue;
                BlockPos p=new BlockPos(column.getX(),top-1,column.getZ());
                BlockState current=world.getBlockState(p);
                if(current.hasBlockEntity()||!current.getFluidState().isEmpty())continue;
                boolean near=dx*dx+dz*dz<=9;
                if(!near)for(Direction d:Direction.Type.HORIZONTAL){
                    for(int dy=-1;dy<=1;dy++){
                        BlockPos q=p.offset(d).up(dy);
                        if(loaded(world,q)&&infected(world.getBlockState(q))){near=true;break;}
                    }
                    if(near)break;
                }
                if(!near)continue;
                Block replacement=conversion(current);
                if(replacement!=null){
                    world.setBlockState(p,replacement.getDefaultState(),Block.NOTIFY_ALL);
                    world.spawnParticles(ParticleTypes.CRIMSON_SPORE,p.getX()+0.5,p.getY()+1.1,p.getZ()+0.5,8,0.3,0.2,0.3,0.01);
                }else if(!infected(current))continue;
                BlockPos up=p.up();
                if((!RiftSite.isSource(source)||dx*dx+dz*dz>9)&&rng.nextInt(3)==0&&world.getBlockState(up).isAir()&&world.getOtherEntities(null,new Box(up)).isEmpty()){
                    Block[] growths={LivingEnvironment.VEIN_MAT,LivingEnvironment.ARTERY_ROOTS,LivingEnvironment.CRIMSON_MOLD,LivingEnvironment.NERVE_JUNCTION,LivingEnvironment.SPORE_CLUSTER};
                    BlockState growth=growths[rng.nextInt(growths.length)].getDefaultState().with(LivingGrowthBlock.FACING,Direction.UP);
                    if(growth.canPlaceAt(world,up))world.setBlockState(up,growth,Block.NOTIFY_LISTENERS);
                }
            }
        }
        set.addAll(rotate);
    }
}
