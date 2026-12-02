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
    public static Block CREEPING_MEMBRANE;
    public static Block WALL_EYES;
    public static Block FLESHY_PILLAR;
    public static Block SPORE_CLUSTER;
    public static Block VEIN_LANTERN;
    public static Block HIVE_PUSTULE;
    public static Block ORGANIC_COCOON;
    public static Block CLOCK_SHARD_BLOCK;
    public static Block CORRUPTED_BELL_VINES;
    public static Block WATCHER_GROWTH;
    public static Block ARTERY_ROOTS;
    public static Block HANGING_SPORE_SACS;
    public static Block FLESH_NEST;
    public static Block TENDON_WEB;
    public static Block BONE_ARCH;
    public static Block SPORE_PILLAR;
    public static Block PULSING_HEART_MASS;
    public static Block WALL_TENDRILS;
    public static Block INFECTED_LAMP;
    public static Block EYE_CLUSTER;
    public static Block HIVE_CURTAIN;
    public static Block ROTTING_ROOT_BUNDLE;
    public static Block VEIN_COLUMN;
    public static Block CRIMSON_MOLD;
    public static Block NERVE_JUNCTION;
    public static Block HIVE_HEART;
    public static Block ECHO_OBELISK;
    public static Block ROOT_BARRICADE;
    public static Block HIVE_CYST;
    public static Block HANGING_ROOT_NET;
    public static Block SPORE_CHIMNEY;
    public static Block BONE_FRAGMENTS;
    public static Block VEINED_STALACTITE;
    public static Block SPORE_ANEMONE;
    public static Block WATCHING_MASK;
    public static Block NERVE_BRIDGE;
    public static Block HIVE_SHELL_ARCH;
    public static Block BLACK_SPORE_MAT;
    public static Block VEIN_BLOSSOM;
    public static Block CALCIFIED_COCOON;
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
        CREEPING_MEMBRANE=add("creeping_membrane",0,3,true);
        WALL_EYES=add("wall_eyes",3,5,true);
        FLESHY_PILLAR=add("fleshy_pillar",0,16,false);
        SPORE_CLUSTER=add("spore_cluster",2,8,true);
        VEIN_LANTERN=add("vein_lantern",9,12,true);
        HIVE_PUSTULE=add("hive_pustule",2,7,true);
        ORGANIC_COCOON=add("organic_cocoon",0,15,true);
        CLOCK_SHARD_BLOCK=add("clock_shard_block",0,7,false);
        CORRUPTED_BELL_VINES=add("corrupted_bell_vines",0,13,true);
        WATCHER_GROWTH=add("watcher_growth",4,10,true);
        ARTERY_ROOTS=add("artery_roots",0,4,true);
        HANGING_SPORE_SACS=add("hanging_spore_sacs",1,15,true);
        FLESH_NEST=add("flesh_nest",0,9,true);
        TENDON_WEB=add("tendon_web",0,5,true);
        BONE_ARCH=add("bone_arch",0,15,false);
        SPORE_PILLAR=add("spore_pillar",2,15,true);
        PULSING_HEART_MASS=add("pulsing_heart_mass",6,13,true);
        WALL_TENDRILS=add("wall_tendrils",0,7,true);
        INFECTED_LAMP=add("infected_lamp",10,13,true);
        EYE_CLUSTER=add("eye_cluster",3,7,true);
        HIVE_CURTAIN=add("hive_curtain",0,16,true);
        ROTTING_ROOT_BUNDLE=add("rotting_root_bundle",0,13,true);
        VEIN_COLUMN=add("vein_column",0,16,true);
        CRIMSON_MOLD=add("crimson_mold",0,4,true);
        NERVE_JUNCTION=add("nerve_junction",3,16,true);
        HIVE_HEART=add("hive_heart",8,16,true);
        ECHO_OBELISK=add("echo_obelisk",2,16,false);
        ROOT_BARRICADE=add("root_barricade",0,16,false);
        HIVE_CYST=add("hive_cyst",3,16,true);
        HANGING_ROOT_NET=add("hanging_root_net",0,16,true);
        SPORE_CHIMNEY=add("spore_chimney",3,16,true);
        BONE_FRAGMENTS=add("bone_fragments",0,16,false);
        VEINED_STALACTITE=add("veined_stalactite",0,16,false);
        SPORE_ANEMONE=add("spore_anemone",3,16,true);
        WATCHING_MASK=add("watching_mask",2,16,true);
        NERVE_BRIDGE=add("nerve_bridge",0,16,true);
        HIVE_SHELL_ARCH=add("hive_shell_arch",0,16,false);
        BLACK_SPORE_MAT=add("black_spore_mat",0,16,true);
        VEIN_BLOSSOM=add("vein_blossom",5,16,true);
        CALCIFIED_COCOON=add("calcified_cocoon",0,16,false);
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
                if(!RiftTransition.begin(sp,true))return ActionResult.FAIL;
            }
            return ActionResult.SUCCESS;
        });
    }
    private static Block add(String id,int light,int depth,boolean spores){
        Block block=new LivingGrowthBlock(AbstractBlock.Settings.create().strength(0.45f).nonOpaque().dynamicBounds()
            .sounds(net.minecraft.sound.BlockSoundGroup.WART_BLOCK).luminance(state->light),id,spores);
        Registry.register(Registries.BLOCK,Iznanka.id(id),block);
        Iznanka.ITEMS.put(id,Registry.register(Registries.ITEM,Iznanka.id(id),new BlockItem(block,new Item.Settings())));
        GROWTHS.add(block);
        return block;
    }
    private static void tick(ServerWorld world){
        if(!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN))return;
        if(world.getTime()%4==0&&IznankaSettings.GAME.get("organic_density")>0)decorateNext(world);
        if(world.getTime()%20!=0)return;
        for(ServerPlayerEntity player:world.getPlayers()){
            if(player.isSpectator())continue;
            long time=world.getTime();
            Random random=world.getRandom();
            int interval=IznankaSettings.GAME.get("lightning_ticks");
            if(interval>0&&time%(Math.max(20,((interval+19)/20)*20)*(HiveZones.region(player.getBlockPos())==2?1:2))==0)strike(world,player,random);
            Long next=NEXT_AMBIENT.get(player);
            if(IznankaSettings.GAME.on("ambient_sounds")&&(next==null||time>=next)){
                NEXT_AMBIENT.put(player,time+120+random.nextInt(180));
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
            if(random.nextInt(2)==0)world.spawnParticles(player,ParticleTypes.CRIMSON_SPORE,false,player.getX(),player.getY()+1.3,player.getZ(),36,5,2,5,0.014);
        }
    }
    private static void decorateNext(ServerWorld world){
        var pending=PENDING.get(world);
        if(pending==null||pending.isEmpty())return;
        var iterator=pending.iterator();ChunkPos pos=iterator.next();iterator.remove();
        WorldChunk chunk=world.getChunkManager().getWorldChunk(pos.x,pos.z);
        if(chunk==null)return;
        CorruptionState state=world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE,"iznanka_living_v3");
        if(state.contains(pos.toLong()))return;
        Random random=Random.create(world.getSeed() ^ pos.toLong()*0x9E3779B97F4A7C15L ^ 0x71B9D3L);
        int placedCount=0;
        for(int i=0;i<260*IznankaSettings.GAME.get("organic_density")/100&&placedCount<44*IznankaSettings.GAME.get("organic_density")/100;i++){
            int x=pos.getStartX()+2+random.nextInt(12),z=pos.getStartZ()+2+random.nextInt(12);
            int top=world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,x,z);
            int y=i<150?top+random.nextInt(3)-1:top-1-random.nextInt(40);
            if(y<world.getBottomY()+1||y>=world.getTopY()-1)continue;
            BlockPos p=new BlockPos(x,y,z);
            if(!world.getBlockState(p).isAir()||!world.getFluidState(p).isEmpty())continue;
            Direction[] directions=Direction.values();
            int first=random.nextInt(directions.length);
            for(int d=0;d<directions.length;d++){
                Direction out=directions[(first+d)%directions.length];
                BlockPos support=p.offset(out.getOpposite());
                BlockState floor=world.getBlockState(support);
                if(!floor.isFullCube(world,support)||!Registries.BLOCK.getId(floor.getBlock()).getNamespace().equals(Iznanka.MOD_ID))continue;
                Block growth=chooseGrowth(out,random);
                BlockState placed=growth.getDefaultState().with(LivingGrowthBlock.FACING,out);
                if(placed.canPlaceAt(world,p)&&world.getOtherEntities(null,new net.minecraft.util.math.Box(p)).isEmpty()){
                    world.setBlockState(p,placed,Block.NOTIFY_LISTENERS);
                    placedCount++;
                    break;
                }
            }
        }
        // Rare, non-destructive naturally occurring gate; it always leads to the Overworld.
        if(random.nextInt(8)==0){
            int x=pos.getStartX()+8,z=pos.getStartZ()+8;
            BlockPos p=new BlockPos(x,world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,x,z),z);
            BlockState gate=ORGANIC_RIFT.getDefaultState().with(LivingGrowthBlock.FACING,Direction.UP);
            if(world.getBlockState(p).isAir()&&world.getFluidState(p).isEmpty()&&gate.canPlaceAt(world,p)&&world.getOtherEntities(null,new net.minecraft.util.math.Box(p)).isEmpty())world.setBlockState(p,gate,Block.NOTIFY_LISTENERS);
        }
        state.add(pos.toLong());
    }
    static Block chooseGrowth(Direction out,Random random){
        Block[] options;
        if(out==Direction.DOWN) options=new Block[]{HANGING_TENDRILS,SPORE_BLOSSOM,ORGANIC_COCOON,CORRUPTED_BELL_VINES,HANGING_SPORE_SACS,VEIN_LANTERN,HIVE_CURTAIN,TENDON_WEB,INFECTED_LAMP,ROTTING_ROOT_BUNDLE,HANGING_ROOT_NET,VEINED_STALACTITE,CALCIFIED_COCOON};
        else if(out==Direction.UP) options=new Block[]{HIVE_EGG,HIVE_BULB,RED_ROOT_SPIKE,RIB_CAGE,VEIN_MAT,VEIN_MAT,FLESHY_PILLAR,SPORE_CLUSTER,HIVE_PUSTULE,CLOCK_SHARD_BLOCK,ARTERY_ROOTS,CREEPING_MEMBRANE,FLESH_NEST,BONE_ARCH,SPORE_PILLAR,PULSING_HEART_MASS,VEIN_COLUMN,CRIMSON_MOLD,NERVE_JUNCTION,ECHO_OBELISK,ROOT_BARRICADE,HIVE_CYST,SPORE_CHIMNEY,BONE_FRAGMENTS,SPORE_ANEMONE,HIVE_SHELL_ARCH,BLACK_SPORE_MAT,VEIN_BLOSSOM};
        else options=new Block[]{CLINGING_VINES,CLINGING_VINES,WEBBED_MEMBRANE,VEIN_MAT,WALL_EYES,HIVE_PUSTULE,WATCHER_GROWTH,ARTERY_ROOTS,CREEPING_MEMBRANE,VEIN_LANTERN,WALL_TENDRILS,EYE_CLUSTER,ROTTING_ROOT_BUNDLE,TENDON_WEB,CRIMSON_MOLD,WATCHING_MASK,NERVE_BRIDGE,HIVE_CYST,NERVE_JUNCTION,VEIN_BLOSSOM};
        return options[random.nextInt(options.length)];
    }
    // A red branching particle bolt, not a destructive vanilla lightning entity.
    static void strike(ServerWorld world,ServerPlayerEntity player,Random random){
        double x=player.getX()+random.nextInt(43)-21,z=player.getZ()+random.nextInt(43)-21;
        double y=Math.min(world.getTopY()-2,player.getY()+29);
        
        for(int i=0;i<48;i++){
            double nextX=x+(random.nextDouble()-0.5)*1.25,nextZ=z+(random.nextDouble()-0.5)*1.25,nextY=y-0.60;
            for(int k=0;k<3;k++){
                double t=k/3.0,px=x+(nextX-x)*t,py=y+(nextY-y)*t,pz=z+(nextZ-z)*t;
                world.spawnParticles(player,RED,true,px,py,pz,1,0.05,0.05,0.05,0);
                if(k==1)world.spawnParticles(player,BRIGHT,true,px,py,pz,1,0,0,0,0);
            }
            if(i%6==3){
                double dx=(random.nextBoolean()?1:-1)*0.46,dz=(random.nextDouble()-0.5)*0.65;
                for(int b=1;b<=12;b++)world.spawnParticles(player,RED,true,x+dx*b,y-b*0.36,z+dz*b,1,0.05,0.05,0.05,0);
            }
            x=nextX;y=nextY;z=nextZ;
        }
        world.playSound(null,player.getBlockPos(),SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,SoundCategory.AMBIENT,0.65f,0.67f);
    }
}
