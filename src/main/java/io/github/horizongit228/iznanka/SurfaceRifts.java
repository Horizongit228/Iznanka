package io.github.horizongit228.iznanka;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.*;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.*;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.*;
import net.minecraft.world.chunk.WorldChunk;
import java.util.*;

public final class SurfaceRifts {
    public static Block GATE;
    private static final Map<ServerWorld,LinkedHashSet<ChunkPos>> QUEUE=new WeakHashMap<>();
    private SurfaceRifts(){}
    public static void register(){
        GATE=Registry.register(Registries.BLOCK,Iznanka.id("surface_rift"),new Gate(AbstractBlock.Settings.create().strength(2).nonOpaque().noCollision().luminance(state->9).sounds(net.minecraft.sound.BlockSoundGroup.WART_BLOCK)));
        Iznanka.ITEMS.put("surface_rift",Registry.register(Registries.ITEM,Iznanka.id("surface_rift"),new TallBlockItem(GATE,new Item.Settings())));
        ServerChunkEvents.CHUNK_LOAD.register((world,chunk)->{
            if(world.getRegistryKey().equals(World.OVERWORLD)&&candidate(world,chunk.getPos()))
                QUEUE.computeIfAbsent(world,w->new LinkedHashSet<>()).add(chunk.getPos());
        });
        ServerChunkEvents.CHUNK_UNLOAD.register((world,chunk)->{var q=QUEUE.get(world);if(q!=null)q.remove(chunk.getPos());});
        ServerTickEvents.END_WORLD_TICK.register(SurfaceRifts::tick);
        UseBlockCallback.EVENT.register((player,world,hand,hit)->{
            if(hand!=Hand.MAIN_HAND||player.isSpectator()||!world.getBlockState(hit.getBlockPos()).isOf(GATE))return ActionResult.PASS;
            if(!world.getRegistryKey().equals(World.OVERWORLD)&&!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN))return ActionResult.PASS;
            if(player instanceof ServerPlayerEntity p&&!enter(p))return ActionResult.FAIL;
            return ActionResult.SUCCESS;
        });
    }
    private static boolean enter(ServerPlayerEntity p){
        if(p.getItemCooldownManager().isCoolingDown(Iznanka.RIFT_KEY))return false;
        return RiftTransition.begin(p,true);
    }
    // One deterministic candidate chunk per 8x8-chunk region. Failed sites are not forced into the terrain.
    private static boolean candidate(ServerWorld world,ChunkPos p){
        long x=Math.floorDiv(p.x,8),z=Math.floorDiv(p.z,8);
        Random rng=Random.create(world.getSeed()^x*341873128712L^z*132897987541L^0x91AC52L);
        return Math.floorMod(p.x,8)==rng.nextInt(8)&&Math.floorMod(p.z,8)==rng.nextInt(8);
    }
    private static boolean natural(BlockState b){
        return b.isOf(Blocks.GRASS_BLOCK)||b.isOf(Blocks.DIRT)||b.isOf(Blocks.COARSE_DIRT)||b.isOf(Blocks.PODZOL)||b.isOf(Blocks.STONE)||b.isOf(Blocks.SAND)||b.isOf(Blocks.RED_SAND)||b.isOf(Blocks.MYCELIUM)||b.isOf(Blocks.SNOW_BLOCK)||b.isOf(Blocks.GRAVEL)||b.isOf(Blocks.MUD);
    }
    private static void tick(ServerWorld world){
        boolean upper=world.getRegistryKey().equals(World.OVERWORLD);
        if(!upper&&!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN))return;
        if(world.getTime()%5==0)for(ServerPlayerEntity player:world.getPlayers()){
            if(player.isSpectator()||!player.isAlive())continue;
            BlockPos p=player.getBlockPos();
            if(world.getBlockState(p).isOf(GATE)||world.getBlockState(p.up()).isOf(GATE))enter(player);
        }
        if(!upper||world.getTime()%8!=0||!IznankaSettings.GAME.on("natural_rifts"))return;
        var q=QUEUE.get(world);if(q==null||q.isEmpty())return;
        var it=q.iterator();ChunkPos cp=it.next();it.remove();
        WorldChunk chunk=world.getChunkManager().getWorldChunk(cp.x,cp.z);if(chunk==null)return;
        var done=world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE,"iznanka_surface_rifts_v1");
        if(done.contains(cp.toLong()))return;
        Random rng=Random.create(world.getSeed()^cp.toLong()*0x9E3779B97F4A7C15L^0xC4A91L);
        for(int i=0;i<32;i++){
            int x=cp.getStartX()+3+rng.nextInt(10),z=cp.getStartZ()+3+rng.nextInt(10);
            int y=world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,x,z);
            if(y<=world.getBottomY()+1||y>=world.getTopY()-3)continue;
            BlockPos p=new BlockPos(x,y,z);
            if(!world.getWorldBorder().contains(p)||!natural(world.getBlockState(p.down()))||!world.getBlockState(p).isAir()||!world.getBlockState(p.up()).isAir()||!world.getBlockState(p.up(2)).isAir())continue;
            boolean clear=true;
            for(Direction d:Direction.Type.HORIZONTAL){
                if(!world.getBlockState(p.offset(d)).isAir()||!world.getBlockState(p.offset(d).up()).isAir()||!natural(world.getBlockState(p.offset(d).down()))){clear=false;break;}
            }
            if(!clear||!world.getOtherEntities(null,new Box(p).expand(1,2,1)).isEmpty())continue;
            BlockState lower=GATE.getDefaultState().with(Properties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.LOWER);
            if(!lower.canPlaceAt(world,p))continue;
            world.setBlockState(p,lower,Block.NOTIFY_LISTENERS);
            world.setBlockState(p.up(),lower.with(Properties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER),Block.NOTIFY_ALL);
            world.updateNeighbors(p,GATE);
            break;
        }
        done.add(cp.toLong());chunk.setNeedsSaving(true);
    }
    private static final class Gate extends TallPlantBlock {
        Gate(Settings settings){super(settings);}
        @Override protected boolean canPlantOnTop(BlockState floor,BlockView world,BlockPos pos){return floor.isSideSolidFullSquare(world,pos,Direction.UP);}
        @Override protected VoxelShape getOutlineShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context){return Block.createCuboidShape(2,0,2,14,16,14);}
        @Override public void randomDisplayTick(BlockState state,World world,BlockPos pos,Random random){
            if(random.nextInt(2)==0)world.addParticle(ParticleTypes.CRIMSON_SPORE,pos.getX()+random.nextDouble(),pos.getY()+random.nextDouble(),pos.getZ()+random.nextDouble(),0,0.015,0);
        }
    }
}
