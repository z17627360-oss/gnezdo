package gnezdo.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Порталы Нижнего мира больше не работают: вместо него мир пещер
@Mixin(NetherPortalBlock.class)
public abstract class NetherPortalMixin {
    @Inject(method = "onEntityCollision", at = @At("HEAD"), cancellable = true, require = 0)
    private void gnezdo$off(BlockState state, World world, BlockPos pos, Entity entity, CallbackInfo ci) {
        ci.cancel();
    }
}
