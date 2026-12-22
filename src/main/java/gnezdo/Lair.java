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

// Паучье гнездо: курган в паутине с туннелем, костями, коконами и сундуком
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
            player.sendMessage(Text.literal("Где-то выросло паучье гнездо: X " + x + ", Z " + z)
                    .formatted(Formatting.RED), false);
            return true;
        }
        return false;
    }

    private static void set(ServerWorld w, BlockPos p, BlockState s) {
        w.setBlockState(p, s, 2);
    }

    private static void build(ServerWorld world, BlockPos c, long day) {
        int r = 10;
        // курган неровной формы: земля, корни и паутина
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            double flat = Math.sqrt(dx * dx + dz * dz);
            if (flat > r + 1) continue;
            double bump = 1.0 + 0.25 * Math.sin(dx * 0.9) * Math.cos(dz * 0.7);
            int height = (int) Math.round((r - flat) * 0.55 * bump) + 1;
            for (int dy = -2; dy <= Math.max(height, 0); dy++) {
                BlockPos p = c.add(dx, dy, dz);
                double inner = flat / r;
                boolean hollow = dy >= 0 && dy <= height - 2 && flat < r - 2.2;
                int roll = world.random.nextInt(8);
                BlockState s = hollow ? Blocks.AIR.getDefaultState()
                        : roll == 0 ? Blocks.ROOTED_DIRT.getDefaultState()
                        : roll == 1 ? Blocks.COBWEB.getDefaultState()
                        : roll < 4 ? Blocks.COARSE_DIRT.getDefaultState()
                        : inner > 0.8 ? Blocks.PODZOL.getDefaultState() : Blocks.MUD.getDefaultState();
                set(world, p, s);
            }
        }
        // пол камеры и подстилка из паутины
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) {
            if (dx * dx + dz * dz > 40) continue;
            set(world, c.add(dx, -1, dz), Blocks.MUD.getDefaultState());
            if (world.random.nextInt(5) == 0) set(world, c.add(dx, 0, dz), Blocks.COBWEB.getDefaultState());
        }
        // туннель-вход с юга
        for (int dz = 5; dz <= 12; dz++) {
            for (int dx = -1; dx <= 1; dx++) for (int dy = 0; dy <= 2; dy++) {
                set(world, c.add(dx, dy, dz), Blocks.AIR.getDefaultState());
            }
            for (int dx = -2; dx <= 2; dx += 4) for (int dy = 0; dy <= 3; dy++) set(world, c.add(dx, dy, dz), Blocks.ROOTED_DIRT.getDefaultState());
            set(world, c.add(0, 3, dz), Blocks.COBWEB.getDefaultState());
            set(world, c.add(0, -1, dz), Blocks.COARSE_DIRT.getDefaultState());
        }
        // костяные шипы снаружи
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4 + 0.3;
            BlockPos base = c.add((int) (Math.cos(a) * 12), 0, (int) (Math.sin(a) * 12));
            int top = world.getTopY(Heightmap.Type.WORLD_SURFACE, base.getX(), base.getZ());
            int h = 3 + world.random.nextInt(3);
            for (int i = 0; i < h; i++) set(world, new BlockPos(base.getX(), top + i, base.getZ()), Blocks.BONE_BLOCK.getDefaultState());
            set(world, new BlockPos(base.getX() + 1, top + h - 1, base.getZ()), Blocks.COBWEB.getDefaultState());
        }
        // кости, черепа и коконы внутри
        for (int[] o : new int[][]{{-4, -3}, {4, -2}, {-3, 3}, {3, 4}}) {
            set(world, c.add(o[0], 0, o[1]), Blocks.BONE_BLOCK.getDefaultState());
            set(world, c.add(o[0], 1, o[1]), Blocks.SKELETON_SKULL.getDefaultState());
        }
        for (int[] o : new int[][]{{-3, -1}, {3, -1}, {-2, 2}, {3, 2}, {-1, -3}, {1, 3}, {-5, 0}, {5, 0}}) {
            set(world, c.add(o[0], 0, o[1]), Gnezdo.COCOON.getDefaultState());
        }
        // сундук с припасами
        BlockPos chestPos = c.add(1, 0, -4);
        set(world, chestPos, Blocks.CHEST.getDefaultState());
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setStack(3, new ItemStack(Items.IRON_INGOT, 3 + world.random.nextInt(5)));
            chest.setStack(7, new ItemStack(Gnezdo.SHELL, 4));
            chest.setStack(11, new ItemStack(Gnezdo.VENOM, 2));
            chest.setStack(15, new ItemStack(Items.BREAD, 5));
            chest.setStack(20, new ItemStack(Gnezdo.BANDAGE, 3));
            if (world.random.nextInt(3) == 0) chest.setStack(22, new ItemStack(Items.GOLD_INGOT, 3));
            if (world.random.nextInt(4) == 0) chest.setStack(24, new ItemStack(Items.DIAMOND, 2));
        }
        guard(world, c.add(0, 0, -1), day >= 13 ? 8 : day >= 11 ? 3 : 0);
        guard(world, c.add(-1, 0, 1), day >= 9 ? 7 : 0);
        guard(world, c.add(2, 0, 1), 0);
    }

    private static void guard(ServerWorld world, BlockPos p, int kind) {
        GnezdoSpider s = Mobs.TYPES.get(kind).create(world);
        if (s == null) return;
        s.refreshPositionAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0f, 0f);
        s.setPersistent();
        world.spawnEntity(s);
    }
}
