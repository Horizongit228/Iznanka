package io.github.horizongit228.iznanka;

import net.minecraft.block.*;
import net.minecraft.registry.*;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.command.*;
import net.minecraft.text.Text;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.*;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.*;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

/** A dedicated 7-block-wide, 6-block-high procedural world structure, not an item. */
public final class RiftSite {
    public static Block MEMBRANE;
    public static final IntProperty TILE=IntProperty.of("tile",0,11);
    private RiftSite(){}
    static void register(){
        MEMBRANE=Registry.register(Registries.BLOCK,Iznanka.id("rift_membrane"),
            new Membrane(AbstractBlock.Settings.create().strength(2).nonOpaque().noCollision().luminance(st->11).sounds(net.minecraft.sound.BlockSoundGroup.WART_BLOCK)));
    }
    static boolean isSource(BlockState state){return MEMBRANE!=null&&state.isOf(MEMBRANE)&&state.get(TILE)==1;}
    private static BlockPos at(BlockPos p,Direction.Axis axis,int across,int y,int depth){
        return axis==Direction.Axis.X?p.add(across,y,depth):p.add(depth,y,across);
    }
    static BlockPos source(BlockPos pos,BlockState st){
        int tile=st.get(TILE);
        return at(pos,st.get(Properties.HORIZONTAL_AXIS),1-tile%3,-tile/3,0);
    }
    static boolean active(World world,BlockPos center){
        BlockState st=world.getBlockState(center);
        if(!isSource(st))return false;
        Direction.Axis axis=st.get(Properties.HORIZONTAL_AXIS);
        for(int y=0;y<4;y++)for(int x=0;x<3;x++){
            BlockState part=world.getBlockState(at(center,axis,x-1,y,0));
            if(!part.isOf(MEMBRANE)||part.get(TILE)!=y*3+x||part.get(Properties.HORIZONTAL_AXIS)!=axis)return false;
        }
        return true;
    }
    static RiftSiteIndex index(ServerWorld world){
        return world.getPersistentStateManager().getOrCreate(RiftSiteIndex.TYPE,"iznanka_rift_sites_v1");
    }
    static boolean natural(BlockState b){
        return b.isOf(Blocks.GRASS_BLOCK)||b.isOf(Blocks.DIRT)||b.isOf(Blocks.COARSE_DIRT)||b.isOf(Blocks.PODZOL)||b.isOf(Blocks.STONE)||b.isOf(Blocks.SAND)||b.isOf(Blocks.RED_SAND)||b.isOf(Blocks.MYCELIUM)||b.isOf(Blocks.SNOW_BLOCK)||b.isOf(Blocks.GRAVEL)||b.isOf(Blocks.MUD)||b.isOf(Iznanka.DEAD_GRASS)||b.isOf(Iznanka.INFECTED_DIRT)||b.isOf(Iznanka.VEIN_BLOCK);
    }
    static BlockPos generate(ServerWorld world,ChunkPos cp){
        if(!world.getRegistryKey().equals(World.OVERWORLD)||world.getChunkManager().getWorldChunk(cp.x,cp.z)==null)return null;
        Random rng=Random.create(world.getSeed()^cp.toLong()*0x9E3779B97F4A7C15L^0x5F2026L);
        for(int i=0;i<32;i++){
            int x=cp.getStartX()+5+rng.nextInt(6),z=cp.getStartZ()+5+rng.nextInt(6);
            int y=world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,x,z);
            BlockPos center=new BlockPos(x,y,z);
            Direction.Axis axis=rng.nextBoolean()?Direction.Axis.X:Direction.Axis.Z;
            if(canBuild(world,center,axis)){
                build(world,center,axis,rng);
                index(world).add(center);
                return center;
            }
        }
        return null;
    }
    private static boolean canBuild(ServerWorld world,BlockPos center,Direction.Axis axis){
        if(center.getY()<=world.getBottomY()+1||center.getY()>=world.getTopY()-7)return false;
        // Only use empty space over natural, stable ground. No clearing of trees or buildings.
        for(int x=-3;x<=3;x++)for(int z=-1;z<=1;z++){
            BlockPos base=at(center,axis,x,-1,z);
            if(!world.getWorldBorder().contains(base)||!natural(world.getBlockState(base))||!world.getBlockState(base).isFullCube(world,base))return false;
            for(int y=0;y<6;y++){
                BlockPos p=at(center,axis,x,y,z);
                if(!world.getBlockState(p).isAir()||!world.getFluidState(p).isEmpty())return false;
            }
        }
        return world.getOtherEntities(null,new Box(center).expand(4,6,4)).isEmpty();
    }
    private static void put(ServerWorld w,BlockPos p,Block b){w.setBlockState(p,b.getDefaultState(),Block.NOTIFY_LISTENERS);}
    private static void growth(ServerWorld w,BlockPos p,Block b,Direction facing){
        if(!w.getBlockState(p).isAir())return;
        BlockState st=b.getDefaultState().with(LivingGrowthBlock.FACING,facing);
        if(st.canPlaceAt(w,p))w.setBlockState(p,st,Block.NOTIFY_LISTENERS);
    }
    private static void build(ServerWorld world,BlockPos c,Direction.Axis axis,Random rng){
        // A solid ribbed ring with asymmetric buttresses and a clear 3x4 opening.
        for(int x=-3;x<=3;x++){
            put(world,at(c,axis,x,-1,0),x%2==0?Iznanka.VEIN_BLOCK:Iznanka.FOSSILIZED_TENDRILS);
            if(Math.abs(x)<=2)for(int depth:new int[]{-1,1})put(world,at(c,axis,x,-1,depth),Iznanka.ROOTED_FLESH_SOIL);
        }
        for(int side:new int[]{-1,1}){
            for(int y=0;y<4;y++){
                put(world,at(c,axis,side*2,y,0),y==1?Iznanka.HIVE_SHELL:y==3?Iznanka.HIVE_BONE:Iznanka.FOSSILIZED_TENDRILS);
                if(y<=1)put(world,at(c,axis,side*3,y,0),Iznanka.VEIN_BLOCK);
            }
            put(world,at(c,axis,side*3,0,1),Iznanka.FOSSILIZED_TENDRILS);
            put(world,at(c,axis,side*3,0,-1),Iznanka.HIVE_RESIN);
            put(world,at(c,axis,side*2,4,0),Iznanka.HIVE_SHELL);
            put(world,at(c,axis,side,5,0),Iznanka.FOSSILIZED_TENDRILS);
            for(int depth:new int[]{-1,1}){
                Direction out=axis==Direction.Axis.X?(depth==1?Direction.SOUTH:Direction.NORTH):(depth==1?Direction.EAST:Direction.WEST);
                growth(world,at(c,axis,side*2,1,depth),LivingEnvironment.WALL_TENDRILS,out);
                growth(world,at(c,axis,side*2,3,depth),LivingEnvironment.ARTERY_ROOTS,out);
            }
            growth(world,at(c,axis,side*3,2,0),LivingEnvironment.VEIN_BLOSSOM,Direction.UP);
        }
        for(int x=-1;x<=1;x++)put(world,at(c,axis,x,4,0),x==0?Iznanka.EMBER_VEINS:Iznanka.FOSSILIZED_TENDRILS);
        put(world,at(c,axis,0,5,0),Iznanka.HIVE_SHELL);
        // Keep the 12 tiles synchronized with a single planar animated texture, independent of the frame.
        for(int y=0;y<4;y++)for(int x=0;x<3;x++){
            BlockPos p=at(c,axis,x-1,y,0);
            world.setBlockState(p,MEMBRANE.getDefaultState().with(Properties.HORIZONTAL_AXIS,axis).with(TILE,y*3+x),Block.NOTIFY_LISTENERS);
        }
        OverworldInfection.seed(world,c);
        world.spawnParticles(ParticleTypes.CRIMSON_SPORE,c.getX()+0.5,c.getY()+2,c.getZ()+0.5,50,2,2,1,0.02);
    }
    private static boolean safe(ServerWorld w,BlockPos p){
        return w.getWorldBorder().contains(p)&&w.getBlockState(p).isAir()&&w.getBlockState(p.up()).isAir()&&w.getFluidState(p).isEmpty()&&w.getFluidState(p.up()).isEmpty()&&w.getBlockState(p.down()).isFullCube(w,p.down())&&w.getOtherEntities(null,new Box(p).expand(0,0.5,0)).isEmpty();
    }
    private static BlockPos arrival(ServerWorld world,BlockPos center){
        Direction.Axis axis=world.getBlockState(center).get(Properties.HORIZONTAL_AXIS);
        for(int d:new int[]{-2,2,-1,1,-3,3})for(int x:new int[]{0,-1,1,-2,2})for(int y:new int[]{0,1,-1,2,-2}){
            BlockPos p=at(center,axis,x,y,d);
            if(safe(world,p))return p;
        }
        return null;
    }
    public static LiteralArgumentBuilder<ServerCommandSource> command(){
        return CommandManager.literal("rift").then(CommandManager.literal("teleport").executes(c->{
            ServerPlayerEntity player=c.getSource().getPlayerOrThrow();
            ServerWorld world=player.getServerWorld().getServer().getOverworld();
            BlockPos origin=player.getBlockPos();
            var index=index(world);
            BlockPos chosen=null,destination=null;
            int checked=0;
            for(BlockPos center:index.nearest(origin)){
                if(checked++>=8)break;
                if(!world.getWorldBorder().contains(center))continue;
                world.getChunk(center);
                if(!active(world,center)){index.remove(center);continue;}
                BlockPos p=arrival(world,center);
                if(p!=null){chosen=center;destination=p;break;}
            }
            // In a fresh world, try already-loaded nearby chunks without forcing a large search.
            if(destination==null&&IznankaSettings.GAME.on("natural_rifts")){
                ChunkPos cp=new ChunkPos(origin);
                outer:for(int radius=0;radius<=6;radius++)for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++){
                    if(Math.max(Math.abs(dx),Math.abs(dz))!=radius)continue;
                    ChunkPos test=new ChunkPos(cp.x+dx,cp.z+dz);
                    if(world.getChunkManager().getWorldChunk(test.x,test.z)==null)continue;
                    BlockPos center=generate(world,test);
                    if(center==null)continue;
                    BlockPos p=arrival(world,center);
                    if(p!=null){chosen=center;destination=p;break outer;}
                }
            }
            if(destination==null){c.getSource().sendError(Text.translatable("rift.iznanka.not_found"));return 0;}
            player.stopRiding();
            player.teleport(world,destination.getX()+0.5,destination.getY(),destination.getZ()+0.5,player.getYaw(),player.getPitch());
            player.setVelocity(0,0,0);player.fallDistance=0;
            BlockPos result=chosen;
            c.getSource().sendFeedback(()->Text.translatable("rift.iznanka.found",result.getX(),result.getY(),result.getZ()),false);
            return 1;
        }));
    }
    private static final class Membrane extends Block{
        Membrane(Settings s){super(s);setDefaultState(getDefaultState().with(Properties.HORIZONTAL_AXIS,Direction.Axis.X).with(TILE,1));}
        @Override protected void appendProperties(StateManager.Builder<Block,BlockState> builder){builder.add(Properties.HORIZONTAL_AXIS,TILE);}
        @Override protected VoxelShape getOutlineShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context){
            return state.get(Properties.HORIZONTAL_AXIS)==Direction.Axis.X?Block.createCuboidShape(0,0,6,16,16,10):Block.createCuboidShape(6,0,0,10,16,16);
        }
        @Override public void randomDisplayTick(BlockState state,World world,BlockPos pos,Random random){
            if(random.nextInt(3)==0)world.addParticle(ParticleTypes.CRIMSON_SPORE,pos.getX()+random.nextDouble(),pos.getY()+random.nextDouble(),pos.getZ()+random.nextDouble(),0,0.02,0);
        }
    }
}
