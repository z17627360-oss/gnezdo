package gnezdo.client;

import gnezdo.GnezdoSpider;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

public class SpiderModel extends SinglePartEntityModel<GnezdoSpider> {
    private final ModelPart root;

    public SpiderModel(ModelPart root) {
        this.root = root;
    }

    public static TexturedModelData data() {
        ModelData model = new ModelData();
        ModelPartData root = model.getRoot();
        ModelPartData body = root.addChild("body", ModelPartBuilder.create(), ModelTransform.pivot(0.000f,0.000f,0.000f));
        ModelPartData abdomen = body.addChild("abdomen", ModelPartBuilder.create().uv(0,0).cuboid(-6.000f,-4.500f,-0.500f,12.000f,9.000f,13.000f).uv(0,0).cuboid(-4.000f,-5.500f,1.500f,8.000f,2.000f,9.000f).uv(64,0).cuboid(-4.000f,-3.000f,12.000f,8.000f,6.000f,2.000f).uv(0,32).cuboid(-2.000f,-6.000f,9.000f,4.000f,0.600f,2.000f).uv(0,32).cuboid(-1.750f,-6.000f,5.000f,3.500f,0.600f,2.000f).uv(0,32).cuboid(-1.500f,-6.000f,1.000f,3.000f,0.600f,2.000f), ModelTransform.pivot(0.000f,15.000f,3.000f));
        ModelPartData thorax = body.addChild("thorax", ModelPartBuilder.create().uv(64,0).cuboid(-2.000f,14.000f,-3.500f,4.000f,4.000f,5.000f).uv(0,0).cuboid(-4.500f,12.500f,-10.000f,9.000f,6.000f,8.000f), ModelTransform.pivot(0.000f,0.000f,0.000f));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(0,0).cuboid(-3.500f,-2.750f,-4.500f,7.000f,5.500f,5.000f).uv(32,32).cuboid(-2.300f,-2.400f,-5.000f,1.800f,1.800f,0.600f).uv(32,32).cuboid(0.500f,-2.400f,-5.000f,1.800f,1.800f,0.600f).uv(32,32).cuboid(-3.550f,-1.050f,-5.000f,1.100f,1.100f,0.600f).uv(32,32).cuboid(2.450f,-1.050f,-5.000f,1.100f,1.100f,0.600f).uv(32,32).cuboid(-1.400f,-3.200f,-5.000f,0.800f,0.800f,0.600f).uv(32,32).cuboid(0.600f,-3.200f,-5.000f,0.800f,0.800f,0.600f), ModelTransform.pivot(0.000f,15.500f,-10.000f));
        body.addChild("fang_a0", ModelPartBuilder.create().uv(64,0).cuboid(0f,-1.000f,-1.000f,4.272f,2.000f,2.000f), ModelTransform.of(-2.000f,17.000f,-14.000f,0f,0.779f,1.736f));
        body.addChild("fang_b0", ModelPartBuilder.create().uv(64,32).cuboid(0f,-0.500f,-0.500f,2.915f,1.000f,1.000f), ModelTransform.of(-2.500f,20.000f,-17.000f,0f,-0.000f,1.030f));
        body.addChild("fang_a1", ModelPartBuilder.create().uv(64,0).cuboid(0f,-1.000f,-1.000f,4.272f,2.000f,2.000f), ModelTransform.of(2.000f,17.000f,-14.000f,0f,0.779f,1.406f));
        body.addChild("fang_b1", ModelPartBuilder.create().uv(64,32).cuboid(0f,-0.500f,-0.500f,2.915f,1.000f,1.000f), ModelTransform.of(2.500f,20.000f,-17.000f,0f,-0.000f,2.111f));
        ModelPartData spines = body.addChild("spines", ModelPartBuilder.create().uv(64,0).cuboid(-0.700f,8.200f,3.300f,1.400f,2.200f,1.400f).uv(64,0).cuboid(-0.700f,8.200f,5.700f,1.400f,2.200f,1.400f).uv(64,0).cuboid(-0.700f,8.200f,8.100f,1.400f,2.200f,1.400f).uv(64,0).cuboid(-0.700f,8.200f,10.500f,1.400f,2.200f,1.400f).uv(64,0).cuboid(-0.700f,8.200f,12.900f,1.400f,2.200f,1.400f), ModelTransform.pivot(0.000f,0.000f,0.000f));
        ModelPartData palp = body.addChild("palp", ModelPartBuilder.create().uv(64,0).cuboid(-3.000f,16.900f,-17.100f,1.200f,1.200f,3.400f).uv(64,0).cuboid(1.800f,16.900f,-17.100f,1.200f,1.200f,3.400f), ModelTransform.pivot(0.000f,0.000f,0.000f));
        ModelPartData crown = body.addChild("crown", ModelPartBuilder.create(), ModelTransform.pivot(0.000f,0.000f,0.000f));
        crown.addChild("c0", ModelPartBuilder.create().uv(0,32).cuboid(0f,-0.600f,-0.600f,7.499f,1.200f,1.200f), ModelTransform.of(-3.000f,13.000f,-6.000f,0f,-0.270f,-1.822f));
        crown.addChild("c1", ModelPartBuilder.create().uv(0,32).cuboid(0f,-0.600f,-0.600f,7.280f,1.200f,1.200f), ModelTransform.of(0.000f,13.000f,-6.000f,0f,-0.278f,-1.571f));
        crown.addChild("c2", ModelPartBuilder.create().uv(0,32).cuboid(0f,-0.600f,-0.600f,7.499f,1.200f,1.200f), ModelTransform.of(3.000f,13.000f,-6.000f,0f,-0.270f,-1.319f));
        crown.addChild("c3", ModelPartBuilder.create().uv(0,32).cuboid(0f,-0.700f,-0.700f,6.708f,1.400f,1.400f), ModelTransform.of(0.000f,10.000f,15.000f,0f,-0.464f,-1.571f));
        crown.addChild("c4", ModelPartBuilder.create().uv(0,32).cuboid(0f,-0.700f,-0.700f,6.708f,1.400f,1.400f), ModelTransform.of(0.000f,10.000f,10.000f,0f,-0.464f,-1.571f));
        crown.addChild("c5", ModelPartBuilder.create().uv(0,32).cuboid(0f,-0.700f,-0.700f,6.708f,1.400f,1.400f), ModelTransform.of(0.000f,10.000f,5.000f,0f,-0.464f,-1.571f));
        ModelPartData dead = root.addChild("dead", ModelPartBuilder.create(), ModelTransform.pivot(0.000f,0.000f,0.000f));
        ModelPartData leg0_0 = root.addChild("leg0_0", ModelPartBuilder.create().uv(64,32).cuboid(-9.500f,-12.100f,-10.500f,1.000f,2.800f,1.000f), ModelTransform.pivot(-4.000f,16.000f,-9.000f));
        leg0_0.addChild("u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,16.186f,2.400f,2.400f), ModelTransform.of(0.000f,0.000f,0.000f,0f,0.666f,-2.356f));
        leg0_0.addChild("m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,13.493f,1.800f,1.800f), ModelTransform.of(-9.000f,-9.000f,-10.000f,0f,0.545f,2.093f));
        leg0_0.addChild("l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,8.063f,1.200f,1.200f), ModelTransform.of(-14.750f,1.000f,-17.000f,0f,0.505f,1.443f));
        dead.addChild("leg0_0u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,8.276f,2.400f,2.400f), ModelTransform.of(-4.000f,21.000f,-9.000f,0f,0.546f,3.000f));
        dead.addChild("leg0_0m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,6.404f,1.800f,1.800f), ModelTransform.of(-11.000f,22.000f,-13.300f,0f,0.871f,2.897f));
        dead.addChild("leg0_0l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,7.167f,1.200f,1.200f), ModelTransform.of(-15.000f,23.000f,-18.200f,0f,-0.575f,0.067f));
        ModelPartData leg0_1 = root.addChild("leg0_1", ModelPartBuilder.create().uv(64,32).cuboid(-13.500f,-12.100f,-4.500f,1.000f,2.800f,1.000f), ModelTransform.pivot(-4.000f,16.000f,-7.000f));
        leg0_1.addChild("u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,16.310f,2.400f,2.400f), ModelTransform.of(0.000f,0.000f,0.000f,0f,0.248f,-2.536f));
        leg0_1.addChild("m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,13.949f,1.800f,1.800f), ModelTransform.of(-13.000f,-9.000f,-4.000f,0f,0.217f,2.317f));
        leg0_1.addChild("l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,7.308f,1.200f,1.200f), ModelTransform.of(-22.250f,1.000f,-7.000f,0f,0.291f,1.571f));
        dead.addChild("leg0_1u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,9.082f,2.400f,2.400f), ModelTransform.of(-4.000f,21.000f,-7.000f,0f,0.077f,3.031f));
        dead.addChild("leg0_1m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,2.532f,1.800f,1.800f), ModelTransform.of(-13.000f,22.000f,-7.700f,0f,0.978f,0.785f));
        dead.addChild("leg0_1l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,3.684f,1.200f,1.200f), ModelTransform.of(-12.000f,23.000f,-9.800f,0f,-0.607f,0.133f));
        ModelPartData leg0_2 = root.addChild("leg0_2", ModelPartBuilder.create().uv(64,32).cuboid(-13.500f,-12.100f,3.500f,1.000f,2.800f,1.000f), ModelTransform.pivot(-4.000f,16.000f,-4.000f));
        leg0_2.addChild("u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,16.310f,2.400f,2.400f), ModelTransform.of(0.000f,0.000f,0.000f,0f,-0.248f,-2.536f));
        leg0_2.addChild("m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,14.885f,1.800f,1.800f), ModelTransform.of(-13.000f,-9.000f,4.000f,0f,-0.415f,2.317f));
        leg0_2.addChild("l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,7.058f,1.200f,1.200f), ModelTransform.of(-22.250f,1.000f,10.000f,0f,-0.128f,1.571f));
        dead.addChild("leg0_2u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,8.124f,2.400f,2.400f), ModelTransform.of(-4.000f,21.000f,-4.000f,0f,-0.515f,3.000f));
        dead.addChild("leg0_2m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,5.886f,1.800f,1.800f), ModelTransform.of(-11.000f,22.000f,-0.000f,0f,-0.795f,2.897f));
        dead.addChild("leg0_2l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,6.080f,1.200f,1.200f), ModelTransform.of(-15.000f,23.000f,4.200f,0f,0.149f,0.067f));
        ModelPartData leg0_3 = root.addChild("leg0_3", ModelPartBuilder.create().uv(64,32).cuboid(-9.500f,-12.100f,10.500f,1.000f,2.800f,1.000f), ModelTransform.pivot(-4.000f,16.000f,-2.000f));
        leg0_3.addChild("u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,16.823f,2.400f,2.400f), ModelTransform.of(0.000f,0.000f,0.000f,0f,-0.713f,-2.356f));
        leg0_3.addChild("m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,17.597f,1.800f,1.800f), ModelTransform.of(-9.000f,-9.000f,11.000f,0f,-0.831f,2.138f));
        leg0_3.addChild("l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,7.753f,1.200f,1.200f), ModelTransform.of(-15.375f,1.000f,24.000f,0f,-0.440f,1.503f));
        dead.addChild("leg0_3u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,12.284f,2.400f,2.400f), ModelTransform.of(-4.000f,21.000f,-2.000f,0f,-0.742f,3.031f));
        dead.addChild("leg0_3m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,9.209f,1.800f,1.800f), ModelTransform.of(-13.000f,22.000f,6.300f,0f,-1.417f,0.785f));
        dead.addChild("leg0_3l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,4.478f,1.200f,1.200f), ModelTransform.of(-12.000f,23.000f,15.400f,0f,0.829f,0.133f));
        ModelPartData leg1_0 = root.addChild("leg1_0", ModelPartBuilder.create().uv(64,32).cuboid(8.500f,-12.100f,-10.500f,1.000f,2.800f,1.000f), ModelTransform.pivot(4.000f,16.000f,-9.000f));
        leg1_0.addChild("u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,16.186f,2.400f,2.400f), ModelTransform.of(0.000f,0.000f,0.000f,0f,0.666f,-0.785f));
        leg1_0.addChild("m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,13.493f,1.800f,1.800f), ModelTransform.of(9.000f,-9.000f,-10.000f,0f,0.545f,1.049f));
        leg1_0.addChild("l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,8.063f,1.200f,1.200f), ModelTransform.of(14.750f,1.000f,-17.000f,0f,0.505f,1.699f));
        dead.addChild("leg1_0u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,8.276f,2.400f,2.400f), ModelTransform.of(4.000f,21.000f,-9.000f,0f,0.546f,0.142f));
        dead.addChild("leg1_0m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,6.404f,1.800f,1.800f), ModelTransform.of(11.000f,22.000f,-13.300f,0f,0.871f,0.245f));
        dead.addChild("leg1_0l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,7.167f,1.200f,1.200f), ModelTransform.of(15.000f,23.000f,-18.200f,0f,-0.575f,3.075f));
        ModelPartData leg1_1 = root.addChild("leg1_1", ModelPartBuilder.create().uv(64,32).cuboid(12.500f,-12.100f,-4.500f,1.000f,2.800f,1.000f), ModelTransform.pivot(4.000f,16.000f,-7.000f));
        leg1_1.addChild("u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,16.310f,2.400f,2.400f), ModelTransform.of(0.000f,0.000f,0.000f,0f,0.248f,-0.606f));
        leg1_1.addChild("m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,13.949f,1.800f,1.800f), ModelTransform.of(13.000f,-9.000f,-4.000f,0f,0.217f,0.824f));
        leg1_1.addChild("l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,7.308f,1.200f,1.200f), ModelTransform.of(22.250f,1.000f,-7.000f,0f,0.291f,1.571f));
        dead.addChild("leg1_1u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,9.082f,2.400f,2.400f), ModelTransform.of(4.000f,21.000f,-7.000f,0f,0.077f,0.111f));
        dead.addChild("leg1_1m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,2.532f,1.800f,1.800f), ModelTransform.of(13.000f,22.000f,-7.700f,0f,0.978f,2.356f));
        dead.addChild("leg1_1l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,3.684f,1.200f,1.200f), ModelTransform.of(12.000f,23.000f,-9.800f,0f,-0.607f,3.009f));
        ModelPartData leg1_2 = root.addChild("leg1_2", ModelPartBuilder.create().uv(64,32).cuboid(12.500f,-12.100f,3.500f,1.000f,2.800f,1.000f), ModelTransform.pivot(4.000f,16.000f,-4.000f));
        leg1_2.addChild("u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,16.310f,2.400f,2.400f), ModelTransform.of(0.000f,0.000f,0.000f,0f,-0.248f,-0.606f));
        leg1_2.addChild("m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,14.885f,1.800f,1.800f), ModelTransform.of(13.000f,-9.000f,4.000f,0f,-0.415f,0.824f));
        leg1_2.addChild("l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,7.058f,1.200f,1.200f), ModelTransform.of(22.250f,1.000f,10.000f,0f,-0.128f,1.571f));
        dead.addChild("leg1_2u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,8.124f,2.400f,2.400f), ModelTransform.of(4.000f,21.000f,-4.000f,0f,-0.515f,0.142f));
        dead.addChild("leg1_2m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,5.886f,1.800f,1.800f), ModelTransform.of(11.000f,22.000f,-0.000f,0f,-0.795f,0.245f));
        dead.addChild("leg1_2l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,6.080f,1.200f,1.200f), ModelTransform.of(15.000f,23.000f,4.200f,0f,0.149f,3.075f));
        ModelPartData leg1_3 = root.addChild("leg1_3", ModelPartBuilder.create().uv(64,32).cuboid(8.500f,-12.100f,10.500f,1.000f,2.800f,1.000f), ModelTransform.pivot(4.000f,16.000f,-2.000f));
        leg1_3.addChild("u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,16.823f,2.400f,2.400f), ModelTransform.of(0.000f,0.000f,0.000f,0f,-0.713f,-0.785f));
        leg1_3.addChild("m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,17.597f,1.800f,1.800f), ModelTransform.of(9.000f,-9.000f,11.000f,0f,-0.831f,1.003f));
        leg1_3.addChild("l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,7.753f,1.200f,1.200f), ModelTransform.of(15.375f,1.000f,24.000f,0f,-0.440f,1.639f));
        dead.addChild("leg1_3u", ModelPartBuilder.create().uv(0,0).cuboid(0f,-1.200f,-1.200f,12.284f,2.400f,2.400f), ModelTransform.of(4.000f,21.000f,-2.000f,0f,-0.742f,0.111f));
        dead.addChild("leg1_3m", ModelPartBuilder.create().uv(64,0).cuboid(0f,-0.900f,-0.900f,9.209f,1.800f,1.800f), ModelTransform.of(13.000f,22.000f,6.300f,0f,-1.417f,2.356f));
        dead.addChild("leg1_3l", ModelPartBuilder.create().uv(0,0).cuboid(0f,-0.600f,-0.600f,4.478f,1.200f,1.200f), ModelTransform.of(12.000f,23.000f,15.400f,0f,0.829f,3.009f));
        return TexturedModelData.of(model, 128, 64);
    }

    @Override
    public ModelPart getPart() {
        return root;
    }

    @Override
    public void setAngles(GnezdoSpider e, float limb, float distance, float time, float headYaw, float headPitch) {
        boolean dead = e.deathTime > 0;
        int kind = e.kind();
        ModelPart body = root.getChild("body");
        body.pivotY = dead ? 4.5f : MathHelper.sin(time * 0.08f) * 0.3f;

        float big = new float[]{0.85f, 0.85f, 1.15f, 1.25f, 1.05f, 1.4f, 0.9f, 1.4f, 1.5f}[kind];
        ModelPart abdomen = body.getChild("abdomen");
        abdomen.xScale = big;
        abdomen.yScale = big;
        abdomen.zScale = big;
        abdomen.pitch = dead ? 0f : MathHelper.sin(time * 0.1f) * 0.04f;
        body.getChild("crown").visible = kind == 5;

        ModelPart head = body.getChild("head");
        head.yaw = dead ? 0.3f : headYaw * 0.0175f * 0.5f;
        head.pitch = dead ? 0.15f : headPitch * 0.0175f * 0.5f + MathHelper.sin(e.handSwingProgress * 3.14f) * 0.5f;

        root.getChild("dead").visible = dead;
        boolean angry = e.isAttacking();
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? -1f : 1f;
            for (int i = 0; i < 4; i++) {
                ModelPart leg = root.getChild("leg" + s + "_" + i);
                leg.visible = !dead;
                float phase = i * 1.7f + s * 3.14f;
                float speed = Math.min(distance, 1f);
                float lift = Math.max(0f, MathHelper.sin(limb * 1.2f + phase)) * 0.45f * speed
                        + MathHelper.sin(time * 0.12f + phase) * 0.025f;
                leg.yaw = MathHelper.cos(limb * 1.2f + phase) * 0.3f * speed * side;
                leg.roll = -side * lift;
                if (angry && i == 0) leg.roll = -side * (0.45f + MathHelper.sin(time * 0.5f) * 0.15f);
            }
        }
    }
}
