package io.github.horizongit228.iznanka;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.SpiderEntityModel;
import net.minecraft.util.Identifier;
public final class HiveCrawlerRenderer extends MobEntityRenderer<HiveCrawler,SpiderEntityModel<HiveCrawler>> {
    public HiveCrawlerRenderer(EntityRendererFactory.Context context){super(context,new SpiderEntityModel<>(context.getPart(EntityModelLayers.SPIDER)),0.65f);}
    @Override public Identifier getTexture(HiveCrawler mob){return Iznanka.id("textures/entity/hive_crawler.png");}
}
