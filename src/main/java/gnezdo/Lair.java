package gnezdo;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

// Паучье логово: земляной купол в паутине с коконами и сундуком
public class Lair {
    public static boolean tryBuild(ServerWorld world, ServerPlayerEntity player, long day) {
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = world.random.nextDouble() * Math.PI * 2;
            int x = player.getBlockX() + (int) (Math.cos(angle) * 56);
            int z = player.getBlockZ() + (int) (Math.sin(angle) * 56);
            if (!world.isChunkLoaded(x >> 4, z >> 4)) continue;
            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos center = new BlockPos(x, y, z);
            if (!world.getFluidState(center.down()).isEmpty()) continue;
            build(world, center, day);
            player.sendMessage(Text.literal("Где-то выросло паучье логово: X " + x + ", Z " + z)
                    .formatted(Formatting.RED), false);
            return true;
        }
        return false;
    }

    private static void build(ServerWorld world, BlockPos c, long day) {
        int r = 7;
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) for (int dy = -1; dy <= 5; dy++) {
            double d = Math.sqrt(dx * dx + dz * dz + dy * dy * 1.8);
            if (d > r) continue;
            BlockPos p = c.add(dx, dy, dz);
            BlockState state;
            if (dy == -1) state = Blocks.COARSE_DIRT.getDefaultState();
            else if (d > r - 1.6) {
                if (Math.abs(dx) <= 1 && dz > 0 && dy <= 2) state = Blocks.AIR.getDefaultState(); // вход
                else state = world.random.nextInt(4) == 0 ? Blocks.COBWEB.getDefaultState() : Blocks.ROOTED_DIRT.getDefaultState();
            } else {
                state = dy >= 2 && world.random.nextInt(6) == 0 ? Blocks.COBWEB.getDefaultState() : Blocks.AIR.getDefaultState();
            }
            world.setBlockState(p, state);
        }
        for (int[] o : new int[][]{{-3, -1}, {3, -1}, {-2, 2}, {3, 2}, {-1, -3}}) {
            world.setBlockState(c.add(o[0], 0, o[1]), Gnezdo.COCOON.getDefaultState());
        }
        BlockPos chestPos = c.add(1, 0, -4);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState());
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setStack(3, new ItemStack(Items.IRON_INGOT, 3 + world.random.nextInt(5)));
            chest.setStack(7, new ItemStack(Gnezdo.SHELL, 4));
            chest.setStack(11, new ItemStack(Gnezdo.VENOM, 2));
            chest.setStack(15, new ItemStack(Items.BREAD, 5));
            chest.setStack(20, new ItemStack(Gnezdo.BANDAGE, 3));
            if (world.random.nextInt(4) == 0) chest.setStack(22, new ItemStack(Items.DIAMOND, 2));
        }
        guard(world, c.add(0, 0, -1), day >= 15 ? 4 : day >= 11 ? 3 : 0);
        guard(world, c.add(-1, 0, 1), 0);
    }

    private static void guard(ServerWorld world, BlockPos p, int kind) {
        GnezdoSpider s = Mobs.TYPES.get(kind).create(world);
        if (s == null) return;
        s.refreshPositionAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0f, 0f);
        s.setPersistent();
        world.spawnEntity(s);
    }
}
