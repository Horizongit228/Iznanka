package io.github.horizongit228.iznanka.mixin;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.horizongit228.iznanka.Iznanka;
import io.github.horizongit228.iznanka.LivingAtmosphere;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.block.enums.CameraSubmersionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(BackgroundRenderer.class)
public abstract class LivingFogMixin {
    @Inject(method="applyFog",at=@At("TAIL"))
    private static void iznanka$livingFog(Camera camera,BackgroundRenderer.FogType type,float viewDistance,boolean thickFog,float tickDelta,CallbackInfo ci){
        if(io.github.horizongit228.iznanka.IznankaSettings.VISUAL.get("fog_percent")==0)return;
        var world=MinecraftClient.getInstance().world;
        if(world==null||!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)||type!=BackgroundRenderer.FogType.FOG_TERRAIN||camera.getSubmersionType()!=CameraSubmersionType.NONE)return;
        float end=Math.min(RenderSystem.getShaderFogEnd(),Math.min(viewDistance,LivingAtmosphere.fogDistance()));
        RenderSystem.setShaderFogEnd(end);
        RenderSystem.setShaderFogStart(Math.min(RenderSystem.getShaderFogStart(),end*0.22f));
    }
}
