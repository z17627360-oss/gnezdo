package gnezdo.mixin;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Через секунду после смерти тело теряет красный цвет
@Mixin(LivingEntityRenderer.class)
public abstract class CorpseColorMixin {
    @Inject(method = "getOverlay", at = @At("HEAD"), cancellable = true)
    private static void gnezdo$noRed(LivingEntity entity, float white, CallbackInfoReturnable<Integer> cir) {
        if (entity.deathTime > 20) {
            cir.setReturnValue(OverlayTexture.packUv(OverlayTexture.getU(white), OverlayTexture.getV(false)));
        }
    }
}
