package io.github.horizongit228.iznanka;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.entity.JukeboxBlockEntity;
import net.minecraft.entity.effect.*;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.command.*;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import java.util.*;

public final class VecnaCurse {
    public record Vision(int phase,int seconds,int music,int needed) implements CustomPayload {
        public static final CustomPayload.Id<Vision> ID=new CustomPayload.Id<>(Iznanka.id("curse_vision"));
        public static final PacketCodec<RegistryByteBuf,Vision> CODEC=PacketCodec.tuple(PacketCodecs.VAR_INT,Vision::phase,PacketCodecs.VAR_INT,Vision::seconds,PacketCodecs.VAR_INT,Vision::music,PacketCodecs.VAR_INT,Vision::needed,Vision::new);
        @Override public CustomPayload.Id<Vision> getId(){return ID;}
    }
    private static final Map<ServerPlayerEntity,Long> PORTABLE=new WeakHashMap<>(),CLOCK_COOLDOWN=new WeakHashMap<>();
    private VecnaCurse(){}
    private static CurseState data(ServerPlayerEntity p){return p.getServerWorld().getServer().getOverworld().getPersistentStateManager().getOrCreate(CurseState.TYPE,"iznanka_vecna_curse_v1");}
    private static boolean eligible(ServerPlayerEntity p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&(p.getWorld().getRegistryKey().equals(World.OVERWORLD)||p.getWorld().getRegistryKey().equals(Iznanka.UPSIDE_DOWN));}
    private static boolean enabled(){return IznankaSettings.GAME.on("vecna_curse");}
    private static boolean unlocked(ServerPlayerEntity p){return !IznankaSettings.GAME.on("creature_campaign")||CreatureCampaign.stage(p.getServerWorld())>=2;}
    private static boolean active(CurseState.Entry e){return e!=null&&e.remaining>0;}
    private static void send(ServerPlayerEntity p,int phase,int seconds,int music){
        if(ServerPlayNetworking.canSend(p,Vision.ID))ServerPlayNetworking.send(p,new Vision(phase,seconds,music,IznankaSettings.GAME.get("curse_music_seconds")));
    }
    public static boolean begin(ServerPlayerEntity p,boolean forced){
        if(!enabled()||!eligible(p)||p.getWorld().getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL||!forced&&!unlocked(p))return false;
        var state=data(p);var old=state.get(p.getUuid());
        if(active(old)||!forced&&old!=null&&old.immunity>0)return false;
        var e=state.create(p.getUuid(),IznankaSettings.GAME.get("curse_seconds"));
        e.lastStage=1;DimensionSeal.grant(p,"curse_started");
        p.sendMessage(Text.translatable("curse.iznanka.stage.1"),false);
        p.playSoundToPlayer(CurseContent.CHIME,SoundCategory.HOSTILE,0.8f,1f);
        send(p,1,e.remaining,0);return true;
    }
    public static boolean playMusic(ServerPlayerEntity p){
        if(!active(data(p).get(p.getUuid()))||p.getItemCooldownManager().isCoolingDown(CurseContent.PLAYER))return false;
        PORTABLE.put(p,p.getServerWorld().getTime()+240);
        p.getItemCooldownManager().set(CurseContent.PLAYER,300);
        p.playSoundToPlayer(CurseContent.MELODY,SoundCategory.RECORDS,1f,1f);
        p.sendMessage(Text.translatable("curse.iznanka.music"),true);return true;
    }
    public static void clock(ServerPlayerEntity p){
        if(!eligible(p)||!enabled())return;
        long now=p.getServerWorld().getTime();Long last=CLOCK_COOLDOWN.get(p);
        if(last!=null&&now>=last&&now-last<80)return;
        CLOCK_COOLDOWN.put(p,now);
        p.playSoundToPlayer(CurseContent.CHIME,SoundCategory.HOSTILE,0.8f,0.9f);
        var e=data(p).get(p.getUuid());
        if(active(e)){e.remaining=Math.max(1,e.remaining-8);data(p).markDirty();send(p,phase(e),e.remaining,e.music);p.sendMessage(Text.translatable("curse.iznanka.clock_warning"),true);}
        else if(!begin(p,false))p.sendMessage(Text.translatable("curse.iznanka.clock_sleeping"),true);
    }
    private static int phase(CurseState.Entry e){
        if(e.remaining<=Math.min(12,e.total/5))return 4;
        if(e.remaining*100<=e.total*35)return 3;
        if(e.remaining*100<=e.total*70)return 2;
        return 1;
    }
    private static void clearEffects(ServerPlayerEntity p){
        p.removeStatusEffect(StatusEffects.LEVITATION);
        p.removeStatusEffect(StatusEffects.DARKNESS);
        p.removeStatusEffect(StatusEffects.SLOWNESS);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING,220,0));
    }
    private static void finish(ServerPlayerEntity p,CurseState.Entry e,boolean rescued){
        e.remaining=0;e.music=0;e.nightmare=0;e.immunity=rescued?300:180;data(p).markDirty();PORTABLE.remove(p);
        clearEffects(p);send(p,0,0,0);
        if(rescued){DimensionSeal.grant(p,"curse_escaped");p.sendMessage(Text.translatable("curse.iznanka.escaped"),false);}
        else {p.sendMessage(Text.translatable("curse.iznanka.strike"),false);p.damage(p.getDamageSources().magic(),24f);}
    }
    private static boolean music(ServerPlayerEntity p){
        ServerWorld world=p.getServerWorld();
        Long until=PORTABLE.get(p);
        if(until!=null&&world.getTime()<until&&(p.getMainHandStack().isOf(CurseContent.PLAYER)||p.getOffHandStack().isOf(CurseContent.PLAYER)))return true;
        int radius=IznankaSettings.GAME.get("curse_music_radius");BlockPos at=p.getBlockPos();
        for(int x=(at.getX()-radius)>>4;x<=(at.getX()+radius)>>4;x++)for(int z=(at.getZ()-radius)>>4;z<=(at.getZ()+radius)>>4;z++){
            var chunk=world.getChunkManager().getWorldChunk(x,z);if(chunk==null)continue;
            for(BlockPos pos:chunk.getBlockEntityPositions()){
                if(pos.getSquaredDistance(at)>radius*radius)continue;
                if(world.getBlockEntity(pos) instanceof JukeboxBlockEntity jukebox&&jukebox.getManager().isPlaying())return true;
            }
        }
        return false;
    }
    public static void register(){
        PayloadTypeRegistry.playS2C().register(Vision.ID,Vision.CODEC);
        ServerTickEvents.END_WORLD_TICK.register(VecnaCurse::tick);
        PlayerBlockBreakEvents.AFTER.register((world,player,pos,st,be)->{
            if(player instanceof ServerPlayerEntity p&&st.isOf(CurseContent.CLOCK)&&eligible(p)&&enabled()){
                var e=data(p).get(p.getUuid());
                if(active(e)){e.remaining=Math.max(1,e.remaining-15);data(p).markDirty();p.playSoundToPlayer(CurseContent.CHIME,SoundCategory.HOSTILE,1f,0.7f);}
            }
        });
    }
    private static void tick(ServerWorld world){
        // Sleeping is checked every tick, because single-player night skipping can be fast.
        for(ServerPlayerEntity p:world.getPlayers()){
            var state=data(p);var e=state.get(p.getUuid());
            if(!eligible(p)||!enabled()||world.getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL){
                if(active(e)){if(p.isAlive())clearEffects(p);state.remove(p.getUuid());PORTABLE.remove(p);send(p,0,0,0);}
                continue;
            }
            if(active(e)&&p.isSleeping()&&e.nightmareSeen==0&&phase(e)>=2){
                e.nightmareSeen=1;e.nightmare=6;e.remaining=Math.max(1,e.remaining-10);state.markDirty();
                p.wakeUp(true,true);p.playSoundToPlayer(CurseContent.WHISPER,SoundCategory.HOSTILE,0.85f,0.85f);send(p,5,e.remaining,e.music);
                p.sendMessage(Text.translatable("curse.iznanka.nightmare"),false);
            }
            if(world.getTime()%20!=0)continue;
            if(!active(e)){
                if(e!=null&&e.immunity>0){e.immunity--;state.markDirty();continue;}
                if(e!=null)state.remove(p.getUuid());
                if(world.getTime()%200==0&&unlocked(p)&&DimensionSeal.completed(p,"crossing")&&world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)&&HiveSurvival.pressure(p)>=IznankaSettings.GAME.get("curse_pressure")&&world.getRandom().nextInt(4)==0)begin(p,false);
                continue;
            }
            if(music(p))e.music++;else e.music=0;
            if(e.music>=IznankaSettings.GAME.get("curse_music_seconds")){finish(p,e,true);continue;}
            if(e.remaining<=1){finish(p,e,false);continue;}
            e.remaining--;int stage=phase(e);state.markDirty();
            if(e.lastStage!=stage){
                e.lastStage=stage;p.sendMessage(Text.translatable("curse.iznanka.stage."+stage),false);
                p.playSoundToPlayer(CurseContent.CHIME,SoundCategory.HOSTILE,0.9f,0.85f);
            }
            if(e.nightmare>0)e.nightmare--;
            if(stage>=2&&e.remaining%13==0){
                p.playSoundToPlayer(CurseContent.WHISPER,SoundCategory.HOSTILE,0.6f,0.9f+world.getRandom().nextFloat()*0.2f);
                p.sendMessage(Text.translatable("curse.iznanka.whisper."+world.getRandom().nextInt(3)),true);
            }
            if(stage>=3){
                if(e.remaining%4==0)p.playSoundToPlayer(CurseContent.HEARTBEAT,SoundCategory.HOSTILE,0.6f,1f);
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS,60,0));
            }
            if(stage==4){
                if(e.remaining>5)p.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION,24,0));
                else p.removeStatusEffect(StatusEffects.LEVITATION);
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING,100,0));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,30,1));
                world.spawnParticles(p,ParticleTypes.CRIMSON_SPORE,false,p.getX(),p.getY()+1,p.getZ(),16,0.4,0.7,0.4,0.02);
            }
            send(p,e.nightmare>0?5:stage,e.remaining,e.music);
        }
    }
    public static com.mojang.brigadier.builder.LiteralArgumentBuilder<ServerCommandSource> command(){
        return CommandManager.literal("curse")
            .then(CommandManager.literal("start").executes(c->begin(c.getSource().getPlayerOrThrow(),true)?1:0))
            .then(CommandManager.literal("clear").executes(c->{var p=c.getSource().getPlayerOrThrow();data(p).remove(p.getUuid());PORTABLE.remove(p);clearEffects(p);send(p,0,0,0);return 1;}));
    }
}
