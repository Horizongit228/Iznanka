package io.github.horizongit228.iznanka;

import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.block.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.effect.*;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.*;
import net.minecraft.server.command.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.text.Text;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import java.util.*;

public final class MindFlayer {
    public static Block NODE;
    static SoundEvent ROAR,PULSE,SEVER;
    private static final String LINK="iznanka_mind_link";
    private MindFlayer(){}
    public record Signal(int phase,int seconds,int nodes,int total,int angle) implements CustomPayload {
        public static final CustomPayload.Id<Signal> ID=new CustomPayload.Id<>(Iznanka.id("mind_flayer"));
        public static final PacketCodec<RegistryByteBuf,Signal> CODEC=PacketCodec.tuple(PacketCodecs.VAR_INT,Signal::phase,PacketCodecs.VAR_INT,Signal::seconds,PacketCodecs.VAR_INT,Signal::nodes,PacketCodecs.VAR_INT,Signal::total,PacketCodecs.VAR_INT,Signal::angle,Signal::new);
        @Override public CustomPayload.Id<Signal> getId(){return ID;}
    }
    private static SoundEvent sound(String id){var key=Iznanka.id("mind."+id);return Registry.register(Registries.SOUND_EVENT,key,SoundEvent.of(key));}
    public static void register(){
        NODE=Registry.register(Registries.BLOCK,Iznanka.id("mind_node"),new Block(AbstractBlock.Settings.create().strength(2.4f,5f).nonOpaque().luminance(st->8).sounds(BlockSoundGroup.WART_BLOCK)));
        ROAR=sound("roar");PULSE=sound("pulse");SEVER=sound("sever");
        PayloadTypeRegistry.playS2C().register(Signal.ID,Signal.CODEC);
        ServerTickEvents.END_WORLD_TICK.register(MindFlayer::tick);
        ServerChunkEvents.CHUNK_LOAD.register((world,chunk)->{
            if(!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN))return;
            // Do not mutate during chunk loading; queued cleanup runs during ticks.
            data(world);
        });
        PlayerBlockBreakEvents.AFTER.register((world,player,pos,st,be)->{
            if(world instanceof ServerWorld w&&w.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)&&st.isOf(NODE)){
                var d=data(w);
                if(d.remaining>0&&d.nodes.remove(pos)){
                    d.markDirty();w.playSound(null,pos,SEVER,SoundCategory.HOSTILE,1f,1f);
                    w.spawnParticles(ParticleTypes.CRIMSON_SPORE,pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5,50,0.6,0.8,0.6,0.06);
                    if(d.nodes.isEmpty())finish(w,d,true);
                }
            }
        });
    }
    private static MindFlayerState data(ServerWorld w){return w.getPersistentStateManager().getOrCreate(MindFlayerState.TYPE,"iznanka_mind_flayer_v1");}
    private static boolean eligible(ServerPlayerEntity p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator();}
    private static boolean loaded(ServerWorld w,BlockPos p){return w.getChunkManager().getWorldChunk(p.getX()>>4,p.getZ()>>4)!=null;}
    private static boolean near(MindFlayerState d,ServerPlayerEntity p){return p.getBlockPos().getSquaredDistance(d.center)<96*96;}
    private static void send(ServerPlayerEntity p,MindFlayerState d,int phase){
        if(ServerPlayNetworking.canSend(p,Signal.ID))ServerPlayNetworking.send(p,new Signal(phase,d.remaining,d.nodes.size(),d.initial,d.angle));
    }
    private static int phase(MindFlayerState d){return d.remaining>d.total*2/3?1:d.remaining>d.total/3?2:3;}
    public static boolean linked(HostileEntity mob){
        return mob.getWorld() instanceof ServerWorld w&&w.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)&&IznankaSettings.GAME.on("mind_flayer")&&mob.getCommandTags().contains(LINK)&&data(w).remaining>0&&mob.getBlockPos().getSquaredDistance(data(w).center)<96*96;
    }
    public static ServerPlayerEntity target(HostileEntity mob){
        if(!linked(mob))return null;
        ServerWorld w=(ServerWorld)mob.getWorld();var d=data(w);
        ServerPlayerEntity best=null;double score=48*48;
        for(var p:w.getPlayers()){
            if(!eligible(p)||!near(d,p))continue;
            double n=mob.squaredDistanceTo(p)*(p.getHealth()<p.getMaxHealth()*0.5f?0.65:1);
            if(n<score){score=n;best=p;}
        }
        return best;
    }
    private static boolean begin(ServerWorld w,ServerPlayerEntity p,boolean forced){
        if(!w.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)||!IznankaSettings.GAME.on("mind_flayer")||w.getDifficulty()==Difficulty.PEACEFUL)return false;
        var d=data(w);
        if(d.remaining>0||!forced&&(!eligible(p)||!DimensionSeal.completed(p,"curse_escaped")||w.getTime()<d.next))return false;
        d.center=p.getBlockPos();d.nodes.clear();d.angle=w.getRandom().nextInt(360);
        var rng=w.getRandom();
        // Search three sectors, use only air on solid natural terrain, never destroy buildings.
        for(int sector=0;sector<3;sector++){
            for(int i=0;i<32;i++){
                double angle=(d.angle+sector*120+rng.nextInt(61)-30)*Math.PI/180.0;
                int distance=9+rng.nextInt(13);
                BlockPos col=d.center.add((int)Math.round(Math.cos(angle)*distance),0,(int)Math.round(Math.sin(angle)*distance));
                if(!loaded(w,col))continue;
                BlockPos found=null;
                for(int dy:new int[]{0,1,-1,2,-2,3,-3,4,-4,5,-5}){
                    BlockPos at=col.up(dy);
                    if(!w.getWorldBorder().contains(at)||!w.getBlockState(at).isAir()||!w.getBlockState(at.up()).isAir()||!w.getFluidState(at).isEmpty())continue;
                    BlockState below=w.getBlockState(at.down());
                    if(!below.isFullCube(w,at.down())||below.hasBlockEntity()||below.isOf(Blocks.BEDROCK)||!w.getOtherEntities(null,new Box(at)).isEmpty())continue;
                    if(d.nodes.stream().anyMatch(n->n.getSquaredDistance(at)<36))continue;
                    found=at;break;
                }
                if(found==null)continue;
                if(w.setBlockState(found,NODE.getDefaultState(),Block.NOTIFY_ALL)){
                    d.nodes.add(found);
                    for(Direction dir:Direction.Type.HORIZONTAL){
                        BlockPos at=found.offset(dir);
                        if(!loaded(w,at)||!w.getBlockState(at).isAir()||!w.getOtherEntities(null,new Box(at)).isEmpty())continue;
                        var st=LivingEnvironment.ARTERY_ROOTS.getDefaultState().with(LivingGrowthBlock.FACING,Direction.UP);
                        if(st.canPlaceAt(w,at))w.setBlockState(at,st,Block.NOTIFY_LISTENERS);
                    }
                    break;
                }
            }
        }
        if(d.nodes.isEmpty()){d.next=w.getTime()+600;d.markDirty();return false;}
        d.initial=d.nodes.size();d.total=IznankaSettings.GAME.get("mind_seconds");d.remaining=d.total;d.markDirty();
        for(var player:w.getPlayers())if(near(d,player)){
            send(player,d,1);player.playSoundToPlayer(ROAR,SoundCategory.HOSTILE,0.9f,0.85f);
            player.sendMessage(Text.translatable("mind.iznanka.start"),false);
            for(BlockPos n:d.nodes)player.sendMessage(Text.translatable("mind.iznanka.node",n.getX(),n.getY(),n.getZ()),false);
        }
        return true;
    }
    private static void finish(ServerWorld w,MindFlayerState d,boolean won){
        d.cleanup.addAll(d.nodes);d.nodes.clear();d.remaining=0;d.next=w.getTime()+IznankaSettings.GAME.get("mind_cooldown")*20L;d.markDirty();
        for(var p:w.getPlayers()){
            send(p,d,0);
            if(!near(d,p))continue;
            if(won&&eligible(p)){DimensionSeal.grant(p,"mind_severed");p.giveItemStack(new net.minecraft.item.ItemStack(HiveSurvival.NERVE_SHARD,3));}
            p.sendMessage(Text.translatable(won?"mind.iznanka.win":"mind.iznanka.end"),false);
            p.playSoundToPlayer(SEVER,SoundCategory.HOSTILE,0.7f,0.8f);
        }
    }
    private static void wave(ServerWorld w,ServerPlayerEntity p,MindFlayerState d){
        if(w.getEntitiesByClass(DemoEntity.class,p.getBoundingBox().expand(40),m->m.isAlive()).size()>=8)return;
        var rng=w.getRandom();
        int count=phase(d)==1?1:2;
        for(int i=0;i<count;i++)for(int attempt=0;attempt<16;attempt++){
            int dx=rng.nextInt(33)-16,dz=rng.nextInt(33)-16;
            if(dx*dx+dz*dz<64||dx*dx+dz*dz>256)continue;
            BlockPos pos=p.getBlockPos().add(dx,3,dz);
            if(!loaded(w,pos)||!w.getWorldBorder().contains(pos)||!w.getBlockState(pos).isAir())continue;
            DemoEntity mob=DemoCreatures.type(2).create(w);if(mob==null)break;
            mob.refreshPositionAndAngles(pos.getX()+0.5,pos.getY(),pos.getZ()+0.5,rng.nextFloat()*360,0);
            if(!w.isSpaceEmpty(mob)||!w.getOtherEntities(null,mob.getBoundingBox()).isEmpty())continue;
            mob.addCommandTag(LINK);mob.addCommandTag("iznanka_campaign");mob.setHealth(mob.getMaxHealth());mob.setTarget(p);
            if(w.spawnEntity(mob))break;
        }
    }
    private static void tick(ServerWorld w){
        if(!w.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)||w.getTime()%20!=0)return;
        var d=data(w);
        int limit=16;
        for(var it=d.cleanup.iterator();it.hasNext()&&limit>0;){
            BlockPos p=it.next();if(!loaded(w,p))continue;
            if(w.getBlockState(p).isOf(NODE))w.setBlockState(p,Blocks.AIR.getDefaultState(),Block.NOTIFY_ALL);
            it.remove();d.markDirty();limit--;
        }
        if(!IznankaSettings.GAME.on("mind_flayer")||w.getDifficulty()==Difficulty.PEACEFUL){if(d.remaining>0)finish(w,d,false);return;}
        if(d.remaining<=0){
            if(w.getTime()%200==0&&w.getTime()>=d.next)for(var p:w.getPlayers()){
                if(eligible(p)&&DimensionSeal.completed(p,"curse_escaped")&&HiveSurvival.pressure(p)>=IznankaSettings.GAME.get("mind_pressure")&&w.getRandom().nextInt(3)==0){
                    begin(w,p,false);break;
                }
            }
            return;
        }
        // External destruction (explosions or commands) counts too, only inspect loaded positions.
        if(d.nodes.removeIf(p->loaded(w,p)&&!w.getBlockState(p).isOf(NODE)))d.markDirty();
        if(d.nodes.isEmpty()){finish(w,d,true);return;}
        int phase=phase(d);
        boolean present=false;ServerPlayerEntity attack=null;
        for(var p:w.getPlayers()){
            if(!near(d,p)){send(p,d,0);continue;}
            present=true;send(p,d,phase);
            if(eligible(p)&&attack==null)attack=p;
        }
        if(!present)return; // Pause event when nobody is nearby.
        d.remaining--;d.markDirty();
        if(d.remaining<=0){finish(w,d,false);return;}
        if(attack!=null){
            final ServerPlayerEntity victim=attack;
            var mobs=w.getEntitiesByClass(HostileEntity.class,victim.getBoundingBox().expand(40),m->m.isAlive()&&!(m instanceof VecnaEntity)&&!(m instanceof net.minecraft.entity.mob.CreeperEntity)&&!(m instanceof net.minecraft.entity.boss.WitherEntity));
            int count=0;
            for(var mob:mobs){
                if(count++>=24)break;
                mob.addCommandTag(LINK);var target=target(mob);
                if(target!=null)mob.setTarget(target);
                mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED,40,phase>=3?1:0,false,false));
                if(phase>=2)mob.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH,40,0,false,false));
            }
            if(d.remaining%15==0)wave(w,victim,d);
        }
        // Root pulses telegraph their attack one second in advance, with a limited radius and damage.
        for(BlockPos node:d.nodes){
            if(!loaded(w,node))continue;
            if(d.remaining%5==1){
                w.playSound(null,node,PULSE,SoundCategory.HOSTILE,0.8f,1f);
                w.spawnParticles(ParticleTypes.CRIMSON_SPORE,node.getX()+0.5,node.getY()+0.7,node.getZ()+0.5,35,1.2,0.8,1.2,0.03);
            }
            if(d.remaining%5==0)for(var p:w.getPlayers()){
                if(!eligible(p)||p.getBlockPos().getSquaredDistance(node)>9)continue;
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,60,1));
                p.damage(p.getDamageSources().magic(),phase==3?4f:2f);
                Vec3d pull=Vec3d.ofCenter(node).subtract(p.getPos()).normalize().multiply(0.25);
                p.addVelocity(pull.x,0.08,pull.z);p.velocityModified=true;
            }
        }
    }
    public static com.mojang.brigadier.builder.LiteralArgumentBuilder<ServerCommandSource> command(){
        return CommandManager.literal("mind")
            .then(CommandManager.literal("start").executes(c->{var p=c.getSource().getPlayerOrThrow();if(begin(p.getServerWorld(),p,true))return 1;c.getSource().sendError(Text.translatable("mind.iznanka.no_site"));return 0;}))
            .then(CommandManager.literal("stop").executes(c->{var w=c.getSource().getWorld();if(!w.getRegistryKey().equals(Iznanka.UPSIDE_DOWN))return 0;var d=data(w);if(d.remaining>0)finish(w,d,false);return 1;}));
    }
}
