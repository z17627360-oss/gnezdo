package gnezdo.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface DropInvoker {
    @Invoker("dropLoot")
    void gnezdo$dropLoot(DamageSource source, boolean byPlayer);
}
