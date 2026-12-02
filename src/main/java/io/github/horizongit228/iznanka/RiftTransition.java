package io.github.horizongit228.iznanka;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import java.util.*;

public final class RiftTransition {
    public record Visual(int phase) implements CustomPayload {
        public static final CustomPayload.Id<Visual> ID=new CustomPayload.Id<>(Iznanka.id("rift_transition"));
        public static final PacketCodec<RegistryByteBuf,Visual> CODEC=PacketCodec.tuple(PacketCodecs.VAR_INT,Visual::phase,Visual::new);
        @Override public CustomPayload.Id<Visual> getId(){return ID;}
    }
    private record Pending(ServerWorld source,Vec3d origin,long finish,boolean organic){}
    private static final Map<ServerPlayerEntity,Pending> QUEUE=new WeakHashMap<>();
    private RiftTransition(){}
    public static void register(){
        PayloadTypeRegistry.playS2C().register(Visual.ID,Visual.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var iterator=QUEUE.entrySet().iterator();
            while(iterator.hasNext()){
                var entry=iterator.next();ServerPlayerEntity player=entry.getKey();Pending p=entry.getValue();
                if(player.isRemoved()||!player.isAlive()||player.getServerWorld()!=p.source()||player.getPos().squaredDistanceTo(p.origin())>9){
                    send(player,3);iterator.remove();continue;
                }
                if(p.source().getTime()<p.finish()){
                    if(p.source().getTime()%5==0)p.source().spawnParticles(player,ParticleTypes.CRIMSON_SPORE,false,player.getX(),player.getY()+1,player.getZ(),25,0.8,1,0.8,0.025);
                    continue;
                }
                iterator.remove();
                boolean ok=Iznanka.travelNow(player);
                if(ok&&p.organic())DimensionSeal.grant(player,"living_rift");
                player.getItemCooldownManager().set(Iznanka.RIFT_KEY,ok?100:60);
                send(player,ok?2:3);
            }
        });
    }
    public static boolean begin(ServerPlayerEntity player,boolean organic){
        ServerWorld world=player.getServerWorld();
        boolean entering=world.getRegistryKey().equals(World.OVERWORLD);
        if(!entering&&!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)){
            player.sendMessage(Text.translatable("message.iznanka.wrong_dimension"),true);return false;
        }
        if(player.isSpectator()||QUEUE.containsKey(player))return false;
        QUEUE.put(player,new Pending(world,player.getPos(),world.getTime()+32,organic));
        player.getItemCooldownManager().set(Iznanka.RIFT_KEY,40);
        send(player,entering?0:1);
        world.playSound(null,player.getBlockPos(),SoundEvents.BLOCK_PORTAL_AMBIENT,SoundCategory.PLAYERS,0.7f,0.5f);
        return true;
    }
    private static void send(ServerPlayerEntity player,int phase){
        if(!player.isRemoved()&&ServerPlayNetworking.canSend(player,Visual.ID))ServerPlayNetworking.send(player,new Visual(phase));
    }
}
