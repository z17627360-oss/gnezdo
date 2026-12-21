package gnezdo.mixin;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.render.entity.model.SpiderEntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpiderEntityModel.class)
public abstract class SpiderAnimMixin {
    @Inject(method = "setAngles", at = @At("TAIL"))
    private void gnezdo$animate(Entity entity, float limbAngle, float limbDistance, float time,
                                float headYaw, float headPitch, CallbackInfo ci) {
        ModelPart root = ((SinglePartEntityModel<?>) (Object) this).getPart();
        boolean dead = entity instanceof LivingEntity living && living.deathTime > 0;
        boolean angry = entity instanceof MobEntity mob && mob.isAttacking();
        root.pivotY = dead ? 5f : 0f;

        String[] legs = {"front", "middle_front", "middle_hind", "hind"};
        for (int i = 0; i < 4; i++) {
            for (int side = -1; side <= 1; side += 2) {
                ModelPart leg;
                try {
                    leg = root.getChild((side < 0 ? "right_" : "left_") + legs[i] + "_leg");
                } catch (RuntimeException e) {
                    continue;
                }
                if (dead) {
                    leg.roll = side * 0.25f;
                    continue;
                }
                // лапы поднимаются волной и подёргиваются на месте
                float wave = Math.max(0f, MathHelper.sin(limbAngle * 1.3f + i * 1.6f + (side < 0 ? 0f : 3.14f)));
                leg.roll -= side * wave * 0.5f * Math.min(limbDistance, 1f);
                leg.roll += MathHelper.sin(time * 0.15f + i * 2f + side) * 0.05f;
                if (angry && i == 0) {
                    // угрожающая стойка: передние лапы вверх
                    leg.roll = -side * (0.5f + MathHelper.sin(time * 0.6f) * 0.2f);
                }
            }
        }
    }
}
