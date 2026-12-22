package gnezdo.mixin;

import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Ночь темнее
@Mixin(World.class)
public abstract class NightMixin {
    @Inject(method = "getSkyBrightness", at = @At("RETURN"), cancellable = true, require = 0)
    private void gnezdo$dark(float delta, CallbackInfoReturnable<Float> cir) {
        float v = cir.getReturnValue();
        if (v < 0.85f) cir.setReturnValue(v * 0.45f);
    }
}
