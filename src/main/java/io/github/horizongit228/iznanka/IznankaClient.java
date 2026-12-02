package io.github.horizongit228.iznanka;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.DimensionEffects;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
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
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), Iznanka.DEAD_LEAVES, Iznanka.WITHERED_GRASS, Iznanka.WITHERED_FERN, Iznanka.INFECTED_DEAD_BUSH, Iznanka.WITHERED_TALL_GRASS, Iznanka.WITHERED_LARGE_FERN, Iznanka.DEAD_SPRUCE_LEAVES, Iznanka.DEAD_BIRCH_LEAVES, Iznanka.DEAD_JUNGLE_LEAVES, Iznanka.DEAD_ACACIA_LEAVES, Iznanka.DEAD_DARK_OAK_LEAVES, Iznanka.DEAD_MANGROVE_LEAVES, Iznanka.DEAD_CHERRY_LEAVES);
        EntityModelLayerRegistry.registerModelLayer(VecnaModel.LAYER, VecnaModel::modelData);
        EntityRendererRegistry.register(Iznanka.VECNA, VecnaRenderer::new);
    }
}
