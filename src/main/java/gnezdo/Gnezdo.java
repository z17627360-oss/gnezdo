package gnezdo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class Gnezdo implements ModInitializer {
    private static final String TAG = "gnezdo_small";
    private long lastDay = 0;

    @Override
    public void onInitialize() {
        ServerTickEvents.END_WORLD_TICK.register(this::tick);
    }

    private void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD || world.getPlayers().isEmpty()) return;

        long day = world.getTimeOfDay() / 24000L + 1;
        if (day != lastDay) {
            lastDay = day;
            for (ServerPlayerEntity player : world.getPlayers()) {
                player.sendMessage(Text.literal("День " + day + ". " + mood(day)).formatted(Formatting.DARK_RED), false);
            }
        }

        // раз в 15 секунд пробуем подселить паучка
        if (world.getTime() % 300 != 0) return;
        int limit = (int) Math.min(2 + day, 10);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            int near = world.getEntitiesByClass(SpiderEntity.class, player.getBoundingBox().expand(48),
                    s -> s.isAlive() && s.getCommandTags().contains(TAG)).size();
            if (near < limit) spawnSmall(world, player);
        }
    }

    private String mood(long day) {
        if (day == 1) return "Тихо... пока что.";
        if (day < 3) return "Что-то шуршит в траве.";
        if (day < 6) return "Их становится больше.";
        return "Гнездо проснулось.";
    }

    private void spawnSmall(ServerWorld world, ServerPlayerEntity player) {
        for (int attempt = 0; attempt < 20; attempt++) {
            int dx = world.random.nextBetween(-20, 20);
            int dz = world.random.nextBetween(-20, 20);
            if (dx * dx + dz * dz < 64) continue; // не ближе 8 блоков

            for (int dy = 6; dy >= -6; dy--) {
                BlockPos pos = player.getBlockPos().add(dx, dy, dz);
                if (!world.getBlockState(pos).isAir()
                        || !world.getBlockState(pos.down()).isSolidBlock(world, pos.down())) continue;

                SpiderEntity spider = EntityType.SPIDER.create(world);
                if (spider == null) return;
                spider.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                        world.random.nextFloat() * 360f, 0f);
                spider.getAttributeInstance(EntityAttributes.GENERIC_SCALE).setBaseValue(0.35);
                spider.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(4.0);
                spider.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(1.0);
                spider.setHealth(4f);
                spider.addCommandTag(TAG);
                world.spawnEntity(spider);
                return;
            }
        }
    }
}
