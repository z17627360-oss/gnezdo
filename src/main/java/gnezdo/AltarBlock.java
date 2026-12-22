package gnezdo;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

// Алтарь Королевы: на него кладут кристалл призыва
public class AltarBlock extends Block {
    public AltarBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
                                             PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!stack.isOf(Gnezdo.CRYSTAL)) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (world.isClient) return ItemActionResult.SUCCESS;
        ServerWorld sw = (ServerWorld) world;
        if (world.getRegistryKey() != Gnezdo.CAVES) {
            player.sendMessage(Text.literal("Алтарь молчит. Он работает только в мире пещер.").formatted(Formatting.GRAY), true);
            return ItemActionResult.FAIL;
        }
        if (State.get(sw).queenDead) {
            player.sendMessage(Text.literal("Королева уже мертва.").formatted(Formatting.GRAY), true);
            return ItemActionResult.FAIL;
        }
        boolean alive = !sw.getEntitiesByClass(GnezdoSpider.class, new net.minecraft.util.math.Box(pos).expand(40),
                s -> s.kind() == 5 && s.isAlive()).isEmpty();
        if (alive) {
            player.sendMessage(Text.literal("Королева уже здесь.").formatted(Formatting.RED), true);
            return ItemActionResult.FAIL;
        }
        stack.decrementUnlessCreative(1, player);
        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
        if (bolt != null) {
            bolt.refreshPositionAfterTeleport(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
            bolt.setCosmetic(true);
            sw.spawnEntity(bolt);
        }
        GnezdoSpider queen = Mobs.TYPES.get(5).create(sw);
        if (queen != null) {
            queen.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + 2, pos.getZ() + 0.5, 0f, 0f);
            queen.setPersistent();
            sw.spawnEntity(queen);
        }
        for (PlayerEntity p : sw.getPlayers()) {
            p.sendMessage(Text.literal("Королева пробуждается...").formatted(Formatting.DARK_RED), false);
        }
        return ItemActionResult.SUCCESS;
    }
}
