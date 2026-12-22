package gnezdo.client;

import gnezdo.GnezdoSpider;
import gnezdo.Mobs;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class SpiderRenderer extends MobEntityRenderer<GnezdoSpider, SpiderModel> {
    private static final float[] SCALE = {0.5f, 0.75f, 0.85f, 1.0f, 1.1f, 3.0f, 1.0f, 1.15f, 1.0f};

    public SpiderRenderer(EntityRendererFactory.Context context, int kind) {
        super(context, new SpiderModel(context.getPart(GnezdoClient.LAYERS[kind]), kind), 0.4f);
    }

    @Override
    public Identifier getTexture(GnezdoSpider entity) {
        return Identifier.of("gnezdo", "textures/entity/" + Mobs.IDS[entity.kind()] + ".png");
    }

    @Override
    protected void scale(GnezdoSpider entity, MatrixStack matrices, float tickDelta) {
        float s = SCALE[entity.kind()];
        matrices.scale(s, s, s);
    }

    @Override
    protected float getLyingAngle(GnezdoSpider entity) {
        return 0f;
    }
}
