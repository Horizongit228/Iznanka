package io.github.horizongit228.iznanka;

import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.Fluid;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;

public final class MirrorFluidVisuals {
    private MirrorFluidVisuals() {}
    public static void register() {
        replace(Fluids.WATER,Fluids.FLOWING_WATER,true);
        replace(Fluids.LAVA,Fluids.FLOWING_LAVA,false);
    }
    private static void replace(Fluid still,Fluid flowing,boolean water) {
        var registry=FluidRenderHandlerRegistry.INSTANCE;
        FluidRenderHandler original=registry.get(still);
        if(original==null) return;
        FluidRenderHandler handler=new FluidRenderHandler() {
            private Sprite[] mirror;
            private boolean active(BlockRenderView view,BlockPos pos) {
                var world=MinecraftClient.getInstance().world;
                return view!=null && pos!=null && world!=null && world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN) && mirror!=null;
            }
            @Override public Sprite[] getFluidSprites(BlockRenderView view,BlockPos pos,FluidState state) {
                return active(view,pos)?mirror:original.getFluidSprites(view,pos,state);
            }
            @Override public int getFluidColor(BlockRenderView view,BlockPos pos,FluidState state) {
                return active(view,pos)?0xFFFFFF:original.getFluidColor(view,pos,state);
            }
            @Override public void reloadTextures(SpriteAtlasTexture atlas) {
                original.reloadTextures(atlas);
                String prefix=water?"mirror_water":"mirror_lava";
                Sprite stillSprite=atlas.getSprite(Iznanka.id("block/"+prefix+"_still"));
                Sprite flowSprite=atlas.getSprite(Iznanka.id("block/"+prefix+"_flow"));
                mirror=water?new Sprite[]{stillSprite,flowSprite,atlas.getSprite(Iznanka.id("block/mirror_water_overlay"))}:new Sprite[]{stillSprite,flowSprite};
            }
        };
        registry.register(still,flowing,handler);
    }
}
