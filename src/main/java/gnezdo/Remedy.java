package gnezdo;

import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

// 0 бинт, 1 противоядие, 2 чай, 3 бульон
public class Remedy extends Item {
    private final int kind;

    public Remedy(int kind) {
        super(new Item.Settings().maxCount(16));
        this.kind = kind;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (world instanceof ServerWorld server) {
            if (kind == 0) player.heal(6);
            if (kind == 1) player.removeStatusEffect(StatusEffects.POISON);
            if (kind == 2) Survival.change(server, player, 0, 35);
            if (kind == 3) {
                Survival.change(server, player, 2.0f, 10);
                player.getHungerManager().add(6, 0.6f);
            }
        }
        player.getItemCooldownManager().set(this, 60);
        stack.decrementUnlessCreative(1, player);
        return TypedActionResult.success(stack, world.isClient());
    }
}
