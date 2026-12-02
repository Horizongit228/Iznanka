package io.github.horizongit228.iznanka.mixin;
import io.github.horizongit228.iznanka.RiftTransitionHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class RiftCrosshairMixin {
    @Inject(method="renderCrosshair",at=@At("HEAD"),cancellable=true)
    private void iznanka$hideCrosshair(DrawContext context,RenderTickCounter tickCounter,CallbackInfo ci){
        if(RiftTransitionHud.hideCrosshair())ci.cancel();
    }
}
