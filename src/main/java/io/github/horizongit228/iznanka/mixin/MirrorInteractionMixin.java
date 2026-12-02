package io.github.horizongit228.iznanka.mixin;
import io.github.horizongit228.iznanka.BuildMirror;
import net.minecraft.server.network.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerInteractionManager.class)
public abstract class MirrorInteractionMixin {
    @Shadow protected ServerWorld world;
    @Inject(method="tryBreakBlock",at=@At("HEAD"))
    private void iznanka$beforeBreak(BlockPos pos,CallbackInfoReturnable<Boolean> ci){BuildMirror.begin(world,pos);}
    @Inject(method="tryBreakBlock",at=@At("RETURN"))
    private void iznanka$afterBreak(BlockPos pos,CallbackInfoReturnable<Boolean> ci){BuildMirror.finish(ci.getReturnValue());}
    @Inject(method="interactBlock",at=@At("HEAD"))
    private void iznanka$beforeInteract(ServerPlayerEntity player,World world,ItemStack stack,Hand hand,BlockHitResult hit,CallbackInfoReturnable<ActionResult> ci){BuildMirror.begin(world,hit.getBlockPos());}
    @Inject(method="interactBlock",at=@At("RETURN"))
    private void iznanka$afterInteract(ServerPlayerEntity player,World world,ItemStack stack,Hand hand,BlockHitResult hit,CallbackInfoReturnable<ActionResult> ci){BuildMirror.finish(ci.getReturnValue().isAccepted());}
}
