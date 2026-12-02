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
        IznankaSettings.VISUAL.load();
        PauseMenuSettings.register();
        var key=net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(new net.minecraft.client.option.KeyBinding("key.iznanka.settings",net.minecraft.client.util.InputUtil.Type.KEYSYM,org.lwjgl.glfw.GLFW.GLFW_KEY_F8,"key.categories.iznanka"));
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(mc->{while(key.wasPressed())if(mc.currentScreen==null)mc.setScreen(new IznankaOptionsScreen(null));});
        DimensionRenderingRegistry.registerDimensionEffects(Iznanka.id("upside_down"),
                new DimensionEffects(Float.NaN, false, DimensionEffects.SkyType.NONE, false, true) {
                    @Override public Vec3d adjustFogColor(Vec3d color,float sunHeight) {
                        return LivingAtmosphere.fogColor();
                    }
                    @Override public boolean useThickFog(int x,int z) { return IznankaSettings.VISUAL.get("fog_percent")>0; }
                });
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), Iznanka.DEAD_LEAVES, Iznanka.WITHERED_GRASS, Iznanka.WITHERED_FERN, Iznanka.INFECTED_DEAD_BUSH, Iznanka.WITHERED_TALL_GRASS, Iznanka.WITHERED_LARGE_FERN, Iznanka.DEAD_SPRUCE_LEAVES, Iznanka.DEAD_BIRCH_LEAVES, Iznanka.DEAD_JUNGLE_LEAVES, Iznanka.DEAD_ACACIA_LEAVES, Iznanka.DEAD_DARK_OAK_LEAVES, Iznanka.DEAD_MANGROVE_LEAVES, Iznanka.DEAD_CHERRY_LEAVES);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), Iznanka.RUINED_OAK_DOOR, Iznanka.RUINED_SPRUCE_DOOR, Iznanka.RUINED_BIRCH_DOOR, Iznanka.RUINED_JUNGLE_DOOR, Iznanka.RUINED_ACACIA_DOOR, Iznanka.RUINED_DARK_OAK_DOOR, Iznanka.RUINED_MANGROVE_DOOR, Iznanka.RUINED_CHERRY_DOOR, Iznanka.RUINED_BAMBOO_DOOR, Iznanka.RUINED_CRIMSON_DOOR, Iznanka.RUINED_WARPED_DOOR, Iznanka.RUINED_IRON_DOOR, Iznanka.RUINED_COPPER_DOOR, Iznanka.RUINED_WAXED_COPPER_DOOR, Iznanka.RUINED_EXPOSED_COPPER_DOOR, Iznanka.RUINED_WAXED_EXPOSED_COPPER_DOOR, Iznanka.RUINED_WEATHERED_COPPER_DOOR, Iznanka.RUINED_WAXED_WEATHERED_COPPER_DOOR, Iznanka.RUINED_OXIDIZED_COPPER_DOOR, Iznanka.RUINED_WAXED_OXIDIZED_COPPER_DOOR);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getTranslucent(), Iznanka.INFECTED_ICE, Iznanka.INFECTED_FROSTED_ICE);
        MirrorBuildingBlocks.CUTOUT.forEach(b -> BlockRenderLayerMap.INSTANCE.putBlock(b,RenderLayer.getCutout()));
        MirrorBuildingBlocks.TRANSLUCENT.forEach(b -> BlockRenderLayerMap.INSTANCE.putBlock(b,RenderLayer.getTranslucent()));
        LivingEnvironment.GROWTHS.forEach(b -> BlockRenderLayerMap.INSTANCE.putBlock(b,RenderLayer.getCutout()));
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(),InfectedSeagrass.SHORT,InfectedSeagrass.TALL,SurfaceRifts.GATE,RiftSite.MEMBRANE);
        MirrorFluidVisuals.register();
        RiftTransitionHud.register();
        HiveStatusHud.register();
        CurseHud.register();
        MindFlayerSky.register();
        BlockRenderLayerMap.INSTANCE.putBlock(MindFlayer.NODE,RenderLayer.getCutout());
        EntityRendererRegistry.register(HiveSurvival.CRAWLER,HiveCrawlerRenderer::new);
        for(int i=0;i<3;i++){
            final int kind=i;
            EntityModelLayerRegistry.registerModelLayer(DemoModel.LAYERS[i],()->DemoModel.modelData(kind));
            EntityRendererRegistry.register(DemoCreatures.type(i),context->new DemoRenderer(context,kind));
        }
        EntityModelLayerRegistry.registerModelLayer(VecnaModel.LAYER, VecnaModel::modelData);
        EntityRendererRegistry.register(Iznanka.VECNA, VecnaRenderer::new);
    }
}
