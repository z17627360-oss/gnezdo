package gnezdo.mixin;

import gnezdo.Loot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class NoDropMixin {
    @Inject(method = "dropLoot", at = @At("HEAD"), cancellable = true)
    private void gnezdo$noDrop(DamageSource source, boolean byPlayer, CallbackInfo ci) {
        if (!Loot.butchering && Loot.needsKnife((LivingEntity) (Object) this)) ci.cancel();
    }
}
