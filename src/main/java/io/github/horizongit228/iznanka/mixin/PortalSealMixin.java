package io.github.horizongit228.iznanka.mixin;

import io.github.horizongit228.iznanka.DimensionSeal;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.block.EndPortalBlock;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.TeleportTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({NetherPortalBlock.class, EndPortalBlock.class})
public abstract class PortalSealMixin {
    @Inject(method="createTeleportTarget", at=@At("HEAD"), cancellable=true)
    private void iznanka$seal(ServerWorld world, Entity entity, BlockPos pos, CallbackInfoReturnable<TeleportTarget> cir) {
        if (DimensionSeal.blocksPortal(world, entity)) cir.setReturnValue(null);
    }
}
