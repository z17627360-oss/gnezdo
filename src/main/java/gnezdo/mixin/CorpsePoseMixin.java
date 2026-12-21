package gnezdo.mixin;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.QuadrupedEntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Обмякшее тело: ноги подогнуты, голова опущена
@Mixin(QuadrupedEntityModel.class)
public abstract class CorpsePoseMixin {
    @Shadow @Final protected ModelPart head;
    @Shadow @Final protected ModelPart rightHindLeg;
    @Shadow @Final protected ModelPart leftHindLeg;
    @Shadow @Final protected ModelPart rightFrontLeg;
    @Shadow @Final protected ModelPart leftFrontLeg;

    @Inject(method = "setAngles", at = @At("TAIL"))
    private void gnezdo$limp(Entity entity, float a, float b, float c, float d, float e, CallbackInfo ci) {
        boolean dead = entity instanceof LivingEntity living && living.deathTime > 0;
        rightHindLeg.roll = dead ? 0.15f : 0f;
        leftHindLeg.roll = dead ? -0.5f : 0f;
        rightFrontLeg.roll = dead ? 0.1f : 0f;
        leftFrontLeg.roll = dead ? -0.35f : 0f;
        if (dead) {
            rightHindLeg.pitch = 0.9f;
            leftHindLeg.pitch = 0.4f;
            rightFrontLeg.pitch = -0.8f;
            leftFrontLeg.pitch = -0.3f;
            head.pitch = 0.6f;
            head.yaw = 0.25f;
        }
    }
}
