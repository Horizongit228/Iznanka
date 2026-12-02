package io.github.horizongit228.iznanka;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.DimensionEffects;
import net.minecraft.client.render.entity.ZombieEntityRenderer;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public final class IznankaClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        DimensionRenderingRegistry.registerDimensionEffects(Iznanka.id("upside_down"),
                new DimensionEffects(Float.NaN, false, DimensionEffects.SkyType.NONE, false, true) {
                    @Override public Vec3d adjustFogColor(Vec3d color,float sunHeight) {
                        return new Vec3d(0.27,0.035,0.055);
                    }
                    @Override public boolean useThickFog(int x,int z) { return true; }
                });
        EntityRendererRegistry.register(Iznanka.VECNA, context -> new ZombieEntityRenderer(context) {
            @Override public Identifier getTexture(ZombieEntity entity) {
                return Identifier.ofVanilla("textures/entity/zombie/husk.png");
            }
        });
    }
}
