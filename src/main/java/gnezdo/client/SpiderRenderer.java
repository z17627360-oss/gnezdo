package gnezdo.client;

import gnezdo.GnezdoSpider;
import gnezdo.Mobs;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class SpiderRenderer extends MobEntityRenderer<GnezdoSpider, SpiderModel> {
    public SpiderRenderer(EntityRendererFactory.Context context) {
        super(context, new SpiderModel(context.getPart(GnezdoClient.LAYER)), 0.4f);
    }

    @Override
    public Identifier getTexture(GnezdoSpider entity) {
        return Identifier.of("gnezdo", "textures/entity/" + Mobs.IDS[entity.kind()] + ".png");
    }

    @Override
    protected void scale(GnezdoSpider entity, MatrixStack matrices, float tickDelta) {
        float s = new float[]{0.25f, 0.55f, 0.65f, 0.75f, 1.05f, 3.8f, 0.8f, 1.3f, 0.85f}[entity.kind()];
        matrices.scale(s, s, s);
    }

    @Override
    protected float getLyingAngle(GnezdoSpider entity) {
        return 0f; // мёртвый паук не переворачивается
    }
}
