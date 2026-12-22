package gnezdo;

import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

// Глаз гнезда открывает портал в мир пещер
public class NestEye extends Item {
    public NestEye() {
        super(new Item.Settings().maxCount(16));
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext ctx) {
        World world = ctx.getWorld();
        BlockPos pos = ctx.getBlockPos();
        if (!world.getBlockState(pos).isOf(Blocks.OBSIDIAN)) return ActionResult.PASS;
        if (world.isClient) return ActionResult.SUCCESS;
        if (!PortalBlock.light(world, pos)) return ActionResult.PASS;
        world.playSound(null, pos, SoundEvents.ENTITY_SPIDER_AMBIENT, SoundCategory.BLOCKS, 1f, 0.5f);
        ctx.getStack().decrementUnlessCreative(1, ctx.getPlayer());
        return ActionResult.SUCCESS;
    }
}
