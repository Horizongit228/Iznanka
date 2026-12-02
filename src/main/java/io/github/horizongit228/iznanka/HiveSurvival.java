package io.github.horizongit228.iznanka;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.block.*;
import net.minecraft.entity.*;
import net.minecraft.entity.effect.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import java.util.*;

public final class HiveSurvival {
    public static final List<Item> ITEMS=new ArrayList<>();
    public static final EntityType<HiveCrawler> CRAWLER=Registry.register(Registries.ENTITY_TYPE,Iznanka.id("hive_crawler"),
        EntityType.Builder.<HiveCrawler>create(HiveCrawler::new,SpawnGroup.MONSTER).dimensions(1.45f,0.8f).maxTrackingRange(8).build("iznanka:hive_crawler"));
    public static final Item CRAWLER_EGG=add("hive_crawler_spawn_egg",new SpawnEggItem(CRAWLER,0x27131d,0xad263e,new Item.Settings()));
    public static final Item NERVE_SHARD=add("nerve_shard",new Item(new Item.Settings()));
    public static final Item SPORE_FILTER=add("spore_filter",new Item(new Item.Settings().maxCount(1)));
    public static final Item QUIETING_SERUM=add("quieting_serum",new Item(new Item.Settings().maxCount(16)){
        @Override public TypedActionResult<ItemStack> use(World world,PlayerEntity user,Hand hand){
            ItemStack stack=user.getStackInHand(hand);
            if(!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN))return TypedActionResult.pass(stack);
            if(user instanceof ServerPlayerEntity p){
                var data=data(p);if(data.get(p.getUuid())==0)return TypedActionResult.fail(stack);
                data.set(p.getUuid(),data.get(p.getUuid())-45);
                if(!p.isCreative())stack.decrement(1);
                p.getItemCooldownManager().set(this,100);
                p.sendMessage(Text.translatable("story.iznanka.serum"),true);
                send(p);
            }
            return TypedActionResult.success(stack,world.isClient);
        }
    });
    public static final Item HIVE_COMPASS=add("hive_compass",new Item(new Item.Settings().maxCount(1)){
        @Override public TypedActionResult<ItemStack> use(World world,PlayerEntity user,Hand hand){
            if(user instanceof ServerPlayerEntity p&&world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)){
                int zone=HiveZones.region(p.getBlockPos());
                p.sendMessage(Text.translatable("story.iznanka.zone."+zone).append(Text.literal(" · ")).append(Text.translatable("hud.iznanka.pressure",data(p).get(p.getUuid()))),true);
                p.getItemCooldownManager().set(this,40);
            }
            return TypedActionResult.success(user.getStackInHand(hand),world.isClient);
        }
    });
    public static final Item HEART_RELIC=add("heart_relic",new Item(new Item.Settings().maxCount(1)));
    public record Status(int pressure,int zone) implements CustomPayload {
        public static final CustomPayload.Id<Status> ID=new CustomPayload.Id<>(Iznanka.id("hive_status"));
        public static final PacketCodec<RegistryByteBuf,Status> CODEC=PacketCodec.tuple(PacketCodecs.VAR_INT,Status::pressure,PacketCodecs.VAR_INT,Status::zone,Status::new);
        @Override public CustomPayload.Id<Status> getId(){return ID;}
    }
    private static final Map<ServerPlayerEntity,Long> NEXT_HUNT=new WeakHashMap<>();
    private static final Map<ServerPlayerEntity,Integer> LAST_ZONE=new WeakHashMap<>();
    private HiveSurvival(){}
    private static Item add(String name,Item item){ITEMS.add(Registry.register(Registries.ITEM,Iznanka.id(name),item));return item;}
    private static HivePressureState data(ServerPlayerEntity p){
        return p.getServerWorld().getServer().getOverworld().getPersistentStateManager().getOrCreate(HivePressureState.TYPE,"iznanka_hive_pressure");
    }
    public static int pressure(ServerPlayerEntity p){return data(p).get(p.getUuid());}
    private static void send(ServerPlayerEntity p){
        if(ServerPlayNetworking.canSend(p,Status.ID))ServerPlayNetworking.send(p,new Status(data(p).get(p.getUuid()),HiveZones.region(p.getBlockPos())));
    }
    public static void register(){
        FabricDefaultAttributeRegistry.register(CRAWLER,HiveCrawler.attributes());
        PayloadTypeRegistry.playS2C().register(Status.ID,Status.CODEC);
        PlayerBlockBreakEvents.AFTER.register((world,player,pos,state,blockEntity)->{
            if(!(player instanceof ServerPlayerEntity p)||!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)||p.isCreative()||p.isSpectator())return;
            if(!IznankaSettings.GAME.on("hive_pressure"))return;
            if(!(state.getBlock() instanceof LivingGrowthBlock)&&!state.isOf(Iznanka.VEIN_BLOCK)&&!state.isOf(Iznanka.HIVE_CORE))return;
            var data=data(p);int before=data.get(p.getUuid());
            data.set(p.getUuid(),before+(state.isOf(LivingEnvironment.HIVE_HEART)?24:7));
            if(world instanceof ServerWorld sw){
                sw.spawnParticles(ParticleTypes.CRIMSON_SPORE,pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5,20,0.4,0.4,0.4,0.02);
                if(before<50&&data.get(p.getUuid())>=50)sw.playSound(null,pos,VecnaSounds.CURSE,SoundCategory.HOSTILE,0.8f,0.9f);
            }
            if(p.getRandom().nextInt(5)==0)p.giveItemStack(new ItemStack(NERVE_SHARD));
            DimensionSeal.grant(p,"hive_awake");send(p);
        });
        UseBlockCallback.EVENT.register((player,world,hand,hit)->{
            if(hand!=Hand.MAIN_HAND||player.isSpectator()||!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN))return ActionResult.PASS;
            if(!world.getBlockState(hit.getBlockPos()).isOf(LivingEnvironment.HIVE_HEART)||!player.getStackInHand(hand).isOf(Iznanka.MEMORY_ANCHOR))return ActionResult.PASS;
            if(player instanceof ServerPlayerEntity p){
                if(!DimensionSeal.completed(p,"memory")||!DimensionSeal.completed(p,"archive_complete")){
                    p.sendMessage(Text.translatable("story.iznanka.heart_locked"),true);return ActionResult.FAIL;
                }
                if(DimensionSeal.grant(p,"heart_truth")){
                    p.giveItemStack(new ItemStack(HEART_RELIC));
                    data(p).set(p.getUuid(),15);
                    p.getServerWorld().playSound(null,hit.getBlockPos(),VecnaSounds.PHASE,SoundCategory.AMBIENT,1f,0.8f);
                    send(p);
                }else p.sendMessage(Text.translatable("story.iznanka.heart_read"),true);
            }
            return ActionResult.SUCCESS;
        });
        ServerTickEvents.END_WORLD_TICK.register(HiveSurvival::tick);
    }
    private static void tick(ServerWorld world){
        if(world.getTime()%100!=0||!IznankaSettings.GAME.on("hive_pressure"))return;
        boolean mirror=world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN);
        for(ServerPlayerEntity p:world.getPlayers()){
            if(p.isCreative()||p.isSpectator()||!p.isAlive())continue;
            var data=data(p);int value=data.get(p.getUuid());
            if(!mirror){if(value>0)data.set(p.getUuid(),value-3);LAST_ZONE.remove(p);continue;}
            int zone=HiveZones.region(p.getBlockPos());
            Integer old=LAST_ZONE.put(p,zone);
            if(old==null||old!=zone)p.sendMessage(Text.translatable("story.iznanka.zone."+zone),true);
            boolean filter=p.getOffHandStack().isOf(SPORE_FILTER);
            boolean relic=p.getOffHandStack().isOf(HEART_RELIC);
            boolean shelter=p.getBlockPos().getY()<world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,p.getBlockX(),p.getBlockZ())-3;
            int change=relic?-4:filter?-2:zone==2?4:zone==1?2:1;
            if(shelter&&change>0)change=Math.max(1,change-1);
            if(value>=80&&!filter&&!relic){
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS,65,0));
                if(value>=95)p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,80,0));
            }
            data.set(p.getUuid(),value+change);send(p);
            long now=world.getTime();Long next=NEXT_HUNT.get(p);
            if(next==null){NEXT_HUNT.put(p,now+400);continue;}
            if(now<next)continue;
            NEXT_HUNT.put(p,now+(value>=65?260:600));
            if(IznankaSettings.GAME.on("hive_hunts")&&(!IznankaSettings.GAME.on("creature_campaign")||CreatureCampaign.stage(world)>=2)&&(value>=65||zone==2&&world.getRandom().nextInt(3)==0)){
                if(spawnCrawler(world,p)){
                    p.sendMessage(Text.translatable("story.iznanka.hunted"),true);
                    world.playSound(null,p.getBlockPos(),VecnaSounds.AMBIENT,SoundCategory.HOSTILE,0.65f,0.8f);
                }
            }
        }
    }
    private static boolean spawnCrawler(ServerWorld world,ServerPlayerEntity target){
        if(world.getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL)return false;
        if(world.getEntitiesByClass(HiveCrawler.class,target.getBoundingBox().expand(40),HiveCrawler::isAlive).size()>=3)return false;
        var rng=world.getRandom();
        for(int i=0;i<16;i++){
            int dx=rng.nextInt(29)-14,dz=rng.nextInt(29)-14;
            if(dx*dx+dz*dz<64||dx*dx+dz*dz>196)continue;
            BlockPos pos=target.getBlockPos().add(dx,0,dz);
            if(world.getChunkManager().getWorldChunk(pos.getX()>>4,pos.getZ()>>4)==null)continue;
            for(int dy=-3;dy<=3;dy++){
                BlockPos at=pos.up(dy);
                if(!world.getBlockState(at).isAir()||!world.getBlockState(at.up()).isAir()||!world.getBlockState(at.down()).isFullCube(world,at.down()))continue;
                HiveCrawler crawler=CRAWLER.create(world);if(crawler==null)return false;
                crawler.refreshPositionAndAngles(at.getX()+0.5,at.getY(),at.getZ()+0.5,rng.nextFloat()*360,0);
                if(world.isSpaceEmpty(crawler)&&world.spawnEntity(crawler)){crawler.setHealth(crawler.getMaxHealth());crawler.setTarget(target);return true;}
            }
        }
        return false;
    }
}
