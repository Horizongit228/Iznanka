package io.github.horizongit228.iznanka;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;
public final class DemoRenderer extends MobEntityRenderer<DemoEntity,DemoModel>{
    public DemoRenderer(EntityRendererFactory.Context context,int kind){super(context,new DemoModel(context.getPart(DemoModel.LAYERS[kind]),kind),kind==0?0.55f:kind==1?0.5f:0.25f);}
    @Override public Identifier getTexture(DemoEntity entity){return Iznanka.id("textures/entity/"+DemoCreatures.id(entity.kind())+".png");}
}
