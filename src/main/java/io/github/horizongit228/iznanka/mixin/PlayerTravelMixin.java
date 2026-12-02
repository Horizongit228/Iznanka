package io.github.horizongit228.iznanka.mixin;

import io.github.horizongit228.iznanka.DimensionSeal;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.TeleportTarget;
import java.util.Set;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerEntity.class)
public abstract class PlayerTravelMixin {
    @Inject(method="teleportTo",at=@At("HEAD"),cancellable=true)
    private void iznanka$target(TeleportTarget target, CallbackInfoReturnable<Entity> cir) {
        if (DimensionSeal.blocksTravel((ServerPlayerEntity)(Object)this,target.world())) cir.setReturnValue(null);
    }
    @Inject(method="teleport(Lnet/minecraft/server/world/ServerWorld;DDDLjava/util/Set;FF)Z",at=@At("HEAD"),cancellable=true)
    private void iznanka$command(ServerWorld world,double x,double y,double z,Set<PositionFlag> flags,float yaw,float pitch,CallbackInfoReturnable<Boolean> cir) {
        if (DimensionSeal.blocksTravel((ServerPlayerEntity)(Object)this,world)) cir.setReturnValue(false);
    }
    @Inject(method="teleport(Lnet/minecraft/server/world/ServerWorld;DDDFF)V",at=@At("HEAD"),cancellable=true)
    private void iznanka$direct(ServerWorld world,double x,double y,double z,float yaw,float pitch,CallbackInfo ci) {
        if (DimensionSeal.blocksTravel((ServerPlayerEntity)(Object)this,world)) ci.cancel();
    }
}
