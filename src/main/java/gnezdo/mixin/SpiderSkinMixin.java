package gnezdo.mixin;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class SpiderSkinMixin {
    @Inject(method = "getRenderLayer", at = @At("HEAD"), cancellable = true)
    private void gnezdo$skin(LivingEntity entity, boolean visible, boolean translucent, boolean outline,
                             CallbackInfoReturnable<RenderLayer> cir) {
        if (!(entity instanceof SpiderEntity) || !visible) return;
        String name = entity.getCustomName() == null ? "" : entity.getCustomName().getString();
        String skin = switch (name) {
            case "Прыгун" -> "jumper";
            case "Ядовитый" -> "poison";
            case "Ткач" -> "weaver";
            case "Охотник" -> "hunter";
            default -> "small";
        };
        cir.setReturnValue(RenderLayer.getEntityCutoutNoCull(
                Identifier.of("gnezdo", "textures/entity/" + skin + ".png")));
    }
}
