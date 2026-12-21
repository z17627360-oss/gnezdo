package gnezdo.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Тела остаются лежать 5 минут и исчезают без дыма
@Mixin(LivingEntity.class)
public abstract class CorpseMixin {
    @Inject(method = "updatePostDeath", at = @At("HEAD"), cancellable = true)
    private void gnezdo$keepBody(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof PlayerEntity || self instanceof net.minecraft.entity.mob.SlimeEntity) return;
        self.deathTime++;
        if (!self.getWorld().isClient() && self.deathTime >= 20 * 60 * 5) {
            self.remove(Entity.RemovalReason.KILLED);
        }
        ci.cancel();
    }
}
