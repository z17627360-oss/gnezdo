package gnezdo;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// Мир пещер: свои пещеры без комнат; здесь только вход и далеко в глубине пещера с алтарём
public class Dim {
    private static final Map<UUID, Long> LAST = new HashMap<>();
    private static final BlockPos ENTRY = new BlockPos(0, 0, 0);
    private static final BlockPos ALTAR_POS = new BlockPos(170, -8, 30);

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
            build(caves);
            player.teleport(caves, 0.5, 0, 3.5, 180f, 0f);
            player.sendMessage(Text.literal("Алтарь Королевы где-то глубоко в пещерах, на востоке...").formatted(Formatting.DARK_PURPLE), false);
        }
    }

    private static void set(ServerWorld w, int x, int y, int z, BlockState s) {
        w.setBlockState(new BlockPos(x, y, z), s, 2);
    }

    // неровная пещера: несколько пересекающихся «пузырей», ровный пол
    private static void cavern(ServerWorld w, BlockPos c, int radius, long seed) {
        java.util.Random rnd = new java.util.Random(seed);
        int lobes = 4;
        int[][] lob = new int[lobes][3];
        for (int i = 0; i < lobes; i++) {
            lob[i][0] = i == 0 ? 0 : rnd.nextInt(radius) - radius / 2;
            lob[i][1] = i == 0 ? 0 : rnd.nextInt(3);
            lob[i][2] = i == 0 ? 0 : rnd.nextInt(radius) - radius / 2;
        }
        int R = radius + radius / 2 + 2;
        for (int dx = -R; dx <= R; dx++) for (int dz = -R; dz <= R; dz++) {
            boolean floor = false;
            for (int dy = 0; dy <= R; dy++) {
                boolean in = false;
                for (int[] l : lob) {
                    double rr = radius * (0.7 + 0.3 * Math.sin((dx + l[0]) * 0.35 + seed) * Math.cos((dz + l[2]) * 0.3));
                    double ex = dx - l[0], ey = (dy - l[1]) * 1.3, ez = dz - l[2];
                    if (Math.sqrt(ex * ex + ey * ey + ez * ez) < rr) { in = true; break; }
                }
                if (in) {
                    set(w, c.getX() + dx, c.getY() + dy, c.getZ() + dz, Blocks.AIR.getDefaultState());
                    floor = true;
                }
            }
            if (floor) {
                set(w, c.getX() + dx, c.getY() - 1, c.getZ() + dz, w.random.nextInt(4) == 0
                        ? Blocks.TUFF.getDefaultState() : Blocks.DEEPSLATE.getDefaultState());
            }
        }
        // паутина, кости и коконы
        for (int i = 0; i < radius * 8; i++) {
            int x = c.getX() + w.random.nextBetween(-R, R), z = c.getZ() + w.random.nextBetween(-R, R);
            int y = c.getY() + w.random.nextInt(radius);
            BlockPos p = new BlockPos(x, y, z);
            if (!w.getBlockState(p).isAir()) continue;
            if (!w.getBlockState(p.up()).isAir() || !w.getBlockState(p.down()).isAir()) {
                set(w, x, y, z, w.random.nextInt(3) == 0 ? Blocks.COBWEB.getDefaultState() : Blocks.AIR.getDefaultState());
            }
        }
        for (int i = 0; i < radius; i++) {
            int x = c.getX() + w.random.nextBetween(-radius, radius), z = c.getZ() + w.random.nextBetween(-radius, radius);
            BlockPos p = new BlockPos(x, c.getY(), z);
            if (w.getBlockState(p).isAir() && w.getBlockState(p.down()).isSolidBlock(w, p.down())) {
                set(w, x, c.getY(), z, i % 3 == 0 ? Gnezdo.COCOON.getDefaultState()
                        : i % 3 == 1 ? Blocks.BONE_BLOCK.getDefaultState() : Blocks.COBWEB.getDefaultState());
            }
        }
    }

    private static void build(ServerWorld w) {
        // вход: небольшая пещера с порталом домой
        if (!w.getBlockState(new BlockPos(0, 0, -5)).isOf(Gnezdo.PORTAL)) {
            cavern(w, ENTRY, 9, 3);
        }
        for (int u = -1; u <= 2; u++) for (int v = -1; v <= 3; v++) {
            boolean edge = u == -1 || u == 2 || v == -1 || v == 3;
            if ((u == -1 || u == 2) && (v == -1 || v == 3)) continue;
            BlockState s = edge ? Blocks.OBSIDIAN.getDefaultState()
                    : Gnezdo.PORTAL.getDefaultState().with(PortalBlock.AXIS, Direction.Axis.X);
            set(w, u, v, -5, s);
        }
        // далёкая пещера с алтарём
        if (!w.getBlockState(ALTAR_POS.up()).isOf(Gnezdo.ALTAR)) {
            cavern(w, ALTAR_POS, 13, 11);
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                set(w, ALTAR_POS.getX() + dx, ALTAR_POS.getY(), ALTAR_POS.getZ() + dz, Blocks.POLISHED_DEEPSLATE.getDefaultState());
            }
            set(w, ALTAR_POS.getX(), ALTAR_POS.getY() + 1, ALTAR_POS.getZ(), Gnezdo.ALTAR.getDefaultState());
        }
    }
}
