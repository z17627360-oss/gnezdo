package gnezdo.client;

import gnezdo.GnezdoSpider;
import gnezdo.Mobs;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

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
    protected void setupTransforms(GnezdoSpider entity, MatrixStack matrices, float animationProgress,
                                   float bodyYaw, float tickDelta, float scale) {
        super.setupTransforms(entity, matrices, animationProgress, bodyYaw, tickDelta, scale);
        if (entity.isClimbing() && entity.deathTime == 0) {
            float cy = 0.35f * SCALE[entity.kind()];
            matrices.translate(0f, cy, 0f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90f));
            matrices.translate(0f, -cy, 0f);
        }
    }

    @Override
    protected float getLyingAngle(GnezdoSpider entity) {
        return 0f;
    }
}
