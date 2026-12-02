package io.github.horizongit228.iznanka;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public final class VecnaRenderer extends MobEntityRenderer<VecnaEntity, VecnaModel> {
    private static final Identifier TEXTURE = Iznanka.id("textures/entity/vecna_reborn.png");
    public VecnaRenderer(EntityRendererFactory.Context context) {
        super(context, new VecnaModel(context.getPart(VecnaModel.LAYER)), 0.5f);
    }
    @Override public Identifier getTexture(VecnaEntity entity) { return TEXTURE; }
}
