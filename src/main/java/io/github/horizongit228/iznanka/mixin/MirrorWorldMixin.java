package io.github.horizongit228.iznanka.mixin;
import io.github.horizongit228.iznanka.BuildMirror;
import io.github.horizongit228.iznanka.OverworldInfection;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(World.class)
public abstract class MirrorWorldMixin {
    @Inject(method="setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;II)Z",at=@At("RETURN"))
    private void iznanka$changed(BlockPos pos,BlockState state,int flags,int depth,CallbackInfoReturnable<Boolean> ci){
        if(!ci.getReturnValue())return;
        World world=(World)(Object)this;
        BuildMirror.changed(world,pos);
        OverworldInfection.notice(world,pos,state);
    }
}
