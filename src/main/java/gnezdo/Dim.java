package gnezdo;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Dim {
    private static final Map<UUID, Long> LAST = new HashMap<>();
    private static final int Y = 40;

    public static void enter(ServerPlayerEntity player, ServerWorld from) {
        long now = System.currentTimeMillis();
        Long last = LAST.get(player.getUuid());
        if (last != null && now - last < 4000) return;
        LAST.put(player.getUuid(), now);
        MinecraftServer server = from.getServer();
        if (from.getRegistryKey() == Gnezdo.CAVES) {
            ServerWorld ow = server.getOverworld();
            BlockPos sp = ow.getSpawnPos();
            int y = ow.getTopY(Heightmap.Type.MOTION_BLOCKING, sp.getX(), sp.getZ());
            player.teleport(ow, sp.getX() + 0.5, y, sp.getZ() + 0.5, player.getYaw(), 0f);
        } else {
            ServerWorld caves = server.getWorld(Gnezdo.CAVES);
            if (caves == null) {
                player.sendMessage(Text.literal("Мир пещер не загрузился."), false);
                return;
            }
            hall(caves);
            player.teleport(caves, 0.5, Y, -5.5, 0f, 0f);
        }
    }

    private static void set(ServerWorld w, int x, int y, int z, BlockState s) {
        w.setBlockState(new BlockPos(x, y, z), s, 2);
    }

    // Зал королевы: круглый, с колоннами, алтарём в центре и порталом домой
    private static void hall(ServerWorld w) {
        if (w.getBlockState(new BlockPos(0, Y - 1, 0)).isOf(Blocks.DEEPSLATE_TILES)) return;
        int r = 11;
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            double d = Math.sqrt(dx * dx + dz * dz);
            if (d > r + 1) continue;
            for (int dy = -1; dy <= 13; dy++) {
                BlockState s;
                if (d > r) s = Blocks.DEEPSLATE_BRICKS.getDefaultState();
                else if (dy == -1) s = ((dx + dz) & 1) == 0 ? Blocks.DEEPSLATE_TILES.getDefaultState() : Blocks.POLISHED_DEEPSLATE.getDefaultState();
                else if (dy == 13) s = Blocks.DEEPSLATE_BRICKS.getDefaultState();
                else s = Blocks.AIR.getDefaultState();
                set(w, dx, Y + dy, dz, s);
            }
        }
        for (int k = 0; k < 8; k++) {
            int px = (int) Math.round(Math.cos(k * Math.PI / 4) * 7), pz = (int) Math.round(Math.sin(k * Math.PI / 4) * 7);
            for (int dy = 0; dy <= 12; dy++) set(w, px, Y + dy, pz, Blocks.POLISHED_DEEPSLATE.getDefaultState());
            set(w, px, Y + 13, pz, Blocks.CHISELED_DEEPSLATE.getDefaultState());
            for (int dy = 6; dy <= 11; dy += 2) set(w, px + 1, Y + dy, pz, Blocks.COBWEB.getDefaultState());
        }
        for (int i = 0; i < 90; i++) {
            int x = w.random.nextBetween(-9, 9), z = w.random.nextBetween(-9, 9);
            if (x * x + z * z < 100) set(w, x, Y + 12 - w.random.nextInt(4), z, Blocks.COBWEB.getDefaultState());
        }
        for (int i = 0; i < 10; i++) {
            int x = w.random.nextBetween(-9, 9), z = w.random.nextBetween(-9, 9);
            if (x * x + z * z < 100 && Math.abs(x) + Math.abs(z) > 3) set(w, x, Y, z, Gnezdo.COCOON.getDefaultState());
        }
        // алтарь
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) set(w, dx, Y, dz, Blocks.POLISHED_DEEPSLATE.getDefaultState());
        set(w, 0, Y + 1, 0, Gnezdo.ALTAR.getDefaultState());
        // портал домой у южной... северной стены
        int fz = -9;
        for (int u = -1; u <= 2; u++) for (int v = -1; v <= 3; v++) {
            boolean edge = u == -1 || u == 2 || v == -1 || v == 3;
            BlockState s = edge ? Blocks.OBSIDIAN.getDefaultState()
                    : Gnezdo.PORTAL.getDefaultState().with(PortalBlock.AXIS, Direction.Axis.X);
            set(w, u, Y + v, fz, s);
        }
    }
}
