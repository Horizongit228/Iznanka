package io.github.horizongit228.iznanka;

import net.minecraft.block.*;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.*;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.WorldChunk;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import org.joml.Vector3f;
import java.util.*;

public final class LivingEnvironment {
    public static final List<Block> GROWTHS=new ArrayList<>();
    private static final Map<ServerWorld,LinkedHashSet<ChunkPos>> PENDING=new WeakHashMap<>();
    private static final Map<ServerPlayerEntity,Long> NEXT_AMBIENT=new WeakHashMap<>();
    private static final DustParticleEffect RED=new DustParticleEffect(new Vector3f(0.94f,0.018f,0.075f),1.35f);
    private static final DustParticleEffect BRIGHT=new DustParticleEffect(new Vector3f(1f,0.30f,0.34f),0.85f);
    public static Block CLINGING_VINES;
    public static Block HANGING_TENDRILS;
    public static Block VEIN_MAT;
    public static Block HIVE_BULB;
    public static Block SPORE_BLOSSOM;
    public static Block RIB_CAGE;
    public static Block HIVE_EGG;
    public static Block ORGANIC_RIFT;
    public static Block RED_ROOT_SPIKE;
    public static Block WEBBED_MEMBRANE;
    private LivingEnvironment(){}
    public static void register(){
        CLINGING_VINES=add("clinging_vines",0,4,true);
        HANGING_TENDRILS=add("hanging_tendrils",0,15,true);
        VEIN_MAT=add("vein_mat",0,3,true);
        HIVE_BULB=add("hive_bulb",5,11,true);
        SPORE_BLOSSOM=add("spore_blossom",2,8,true);
        RIB_CAGE=add("rib_cage",0,7,false);
        HIVE_EGG=add("hive_egg",3,13,true);
        ORGANIC_RIFT=add("organic_rift",11,15,true);
        RED_ROOT_SPIKE=add("red_root_spike",0,15,false);
        WEBBED_MEMBRANE=add("webbed_membrane",0,4,true);
        ServerChunkEvents.CHUNK_LOAD.register((world,chunk)->{
            if(world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN))
                PENDING.computeIfAbsent(world,w->new LinkedHashSet<>()).add(chunk.getPos());
        });
        ServerChunkEvents.CHUNK_UNLOAD.register((world,chunk)->{
            var pending=PENDING.get(world);if(pending!=null)pending.remove(chunk.getPos());
        });
        ServerTickEvents.END_WORLD_TICK.register(LivingEnvironment::tick);
        UseBlockCallback.EVENT.register((player,world,hand,hit)->{
            if(!world.getBlockState(hit.getBlockPos()).isOf(ORGANIC_RIFT))return ActionResult.PASS;
            if(hand!=Hand.MAIN_HAND||player.isSpectator())return ActionResult.PASS;
            if(!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)&&!world.getRegistryKey().equals(World.OVERWORLD))return ActionResult.PASS;
            if(player instanceof ServerPlayerEntity sp){
                if(sp.getItemCooldownManager().isCoolingDown(Iznanka.RIFT_KEY))return ActionResult.FAIL;
                if(!Iznanka.travel(sp))return ActionResult.FAIL;
                DimensionSeal.grant(sp,"living_rift");
            }
            return ActionResult.SUCCESS;
        });
    }
    private static Block add(String id,int light,int depth,boolean spores){
        Block block=new LivingGrowthBlock(AbstractBlock.Settings.create().strength(0.45f).noCollision().nonOpaque()
            .sounds(net.minecraft.sound.BlockSoundGroup.WART_BLOCK).luminance(state->light),depth,spores);
        Registry.register(Registries.BLOCK,Iznanka.id(id),block);
        Iznanka.ITEMS.put(id,Registry.register(Registries.ITEM,Iznanka.id(id),new BlockItem(block,new Item.Settings())));
        GROWTHS.add(block);
        return block;
    }
    private static void tick(ServerWorld world){
        if(!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN))return;
        if(world.getTime()%4==0)decorateNext(world);
        if(world.getTime()%20!=0)return;
        for(ServerPlayerEntity player:world.getPlayers()){
            if(player.isSpectator())continue;
            long time=world.getTime();
            Random random=world.getRandom();
            if(time%400==0) strike(world,player,random);
            Long next=NEXT_AMBIENT.get(player);
            if(next==null||time>=next){
                NEXT_AMBIENT.put(player,time+180+random.nextInt(260));
                int sound=random.nextInt(5);
                var event=switch(sound){
                    case 0->SoundEvents.BLOCK_BELL_USE;
                    case 1->SoundEvents.ENTITY_WARDEN_AMBIENT;
                    case 2->SoundEvents.ENTITY_ENDERMAN_STARE;
                    case 3->SoundEvents.BLOCK_SCULK_SHRIEKER_SHRIEK;
                    default->SoundEvents.BLOCK_SCULK_SENSOR_CLICKING;
                };
                BlockPos origin=player.getBlockPos().add(random.nextInt(15)-7,2,random.nextInt(15)-7);
                world.playSound(null,origin,event,SoundCategory.AMBIENT,0.5f,0.5f+random.nextFloat()*0.25f);
            }
            if(random.nextInt(4)==0)world.spawnParticles(player,ParticleTypes.CRIMSON_SPORE,false,player.getX(),player.getY()+1.3,player.getZ(),28,5,2,5,0.014);
        }
    }
    private static void decorateNext(ServerWorld world){
        var pending=PENDING.get(world);
        if(pending==null||pending.isEmpty())return;
        var iterator=pending.iterator();ChunkPos pos=iterator.next();iterator.remove();
        WorldChunk chunk=world.getChunkManager().getWorldChunk(pos.x,pos.z);
        if(chunk==null)return;
        CorruptionState state=world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE,"iznanka_living_v1");
        if(state.contains(pos.toLong()))return;
        Random random=Random.create(world.getSeed() ^ pos.toLong()*0x9E3779B97F4A7C15L);
        for(int i=0;i<42;i++){
            int x=pos.getStartX()+2+random.nextInt(12),z=pos.getStartZ()+2+random.nextInt(12);
            int top=world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,x,z);
            int y=i<22?top+random.nextInt(4)-1:top-1-random.nextInt(30);
            if(y<world.getBottomY()+1||y>=world.getTopY()-1)continue;
            BlockPos p=new BlockPos(x,y,z);
            if(!world.getBlockState(p).isAir()||!world.getFluidState(p).isEmpty())continue;
            Direction[] directions=Direction.values();
            Direction out=directions[random.nextInt(directions.length)];
            BlockPos support=p.offset(out.getOpposite());
            BlockState floor=world.getBlockState(support);
            if(!floor.isFullCube(world,support)||!Registries.BLOCK.getId(floor.getBlock()).getNamespace().equals(Iznanka.MOD_ID))continue;
            Block growth;
            if(out==Direction.DOWN)growth=random.nextBoolean()?HANGING_TENDRILS:SPORE_BLOSSOM;
            else if(out==Direction.UP)growth=switch(random.nextInt(6)){case 0->HIVE_EGG;case 1->HIVE_BULB;case 2->RED_ROOT_SPIKE;case 3->RIB_CAGE;default->VEIN_MAT;};
            else growth=switch(random.nextInt(5)){case 0->HIVE_BULB;case 1->WEBBED_MEMBRANE;case 2->VEIN_MAT;default->CLINGING_VINES;};
            BlockState placed=growth.getDefaultState().with(LivingGrowthBlock.FACING,out);
            if(placed.canPlaceAt(world,p))world.setBlockState(p,placed,Block.NOTIFY_LISTENERS);
        }
        // Rare, non-destructive naturally occurring gate; it always leads to the Overworld.
        if(random.nextInt(38)==0){
            int x=pos.getStartX()+8,z=pos.getStartZ()+8;
            BlockPos p=new BlockPos(x,world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,x,z),z);
            BlockState gate=ORGANIC_RIFT.getDefaultState().with(LivingGrowthBlock.FACING,Direction.UP);
            if(world.getBlockState(p).isAir()&&world.getFluidState(p).isEmpty()&&gate.canPlaceAt(world,p))world.setBlockState(p,gate,Block.NOTIFY_LISTENERS);
        }
        state.add(pos.toLong());
    }
    // A red branching particle bolt, not a destructive vanilla lightning entity.
    private static void strike(ServerWorld world,ServerPlayerEntity player,Random random){
        double x=player.getX()+random.nextInt(43)-21,z=player.getZ()+random.nextInt(43)-21;
        double y=Math.min(world.getTopY()-2,player.getY()+25);
        double startX=x,startZ=z;
        for(int i=0;i<48;i++){
            double nextX=x+(random.nextDouble()-0.5)*1.25,nextZ=z+(random.nextDouble()-0.5)*1.25,nextY=y-0.60;
            for(int k=0;k<3;k++){
                double t=k/3.0,px=x+(nextX-x)*t,py=y+(nextY-y)*t,pz=z+(nextZ-z)*t;
                world.spawnParticles(player,RED,true,px,py,pz,1,0.05,0.05,0.05,0);
                if(k==1)world.spawnParticles(player,BRIGHT,true,px,py,pz,1,0,0,0,0);
            }
            if(i%11==4){
                double dx=(random.nextBoolean()?1:-1)*0.46,dz=(random.nextDouble()-0.5)*0.65;
                for(int b=1;b<=8;b++)world.spawnParticles(player,RED,true,x+dx*b,y-b*0.36,z+dz*b,1,0.05,0.05,0.05,0);
            }
            x=nextX;y=nextY;z=nextZ;
        }
        world.playSound(null,player.getBlockPos(),SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,SoundCategory.AMBIENT,0.65f,0.67f);
    }
}
