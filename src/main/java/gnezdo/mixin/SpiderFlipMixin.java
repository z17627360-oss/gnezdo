package gnezdo.mixin;

import net.minecraft.client.render.entity.SpiderEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Мёртвый паук не переворачивается и не уходит под землю
@Mixin(SpiderEntityRenderer.class)
public abstract class SpiderFlipMixin {
    @Inject(method = "getLyingAngle", at = @At("HEAD"), cancellable = true)
    private void gnezdo$noFlip(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(0f);
    }
}
