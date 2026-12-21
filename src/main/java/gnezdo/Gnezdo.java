package gnezdo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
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

    public static final Item SKIN = item("spider_skin");
    public static final Item SHELL = item("spider_shell");
    public static final Item VENOM = item("venom_sac");

    private static Item item(String name) {
        return Registry.register(Registries.ITEM, Identifier.of("gnezdo", name), new Item(new Item.Settings()));
    }

    @Override
    public void onInitialize() {
        ServerTickEvents.END_WORLD_TICK.register(this::tick);

        Gear.register();

        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!(entity instanceof LivingEntity body) || body instanceof PlayerEntity) return ActionResult.PASS;
            if (body.isAlive() || body.isRemoved() || player.isSpectator()) return ActionResult.PASS;
            var stack = player.getStackInHand(hand);
            if (!stack.isOf(Gear.knife) || !Loot.needsKnife(body)) return ActionResult.PASS;
            if (!world.isClient) {
                Loot.butcher(body);
                stack.damage(1, player, LivingEntity.getSlotForHand(hand));
                body.discard();
            }
            return ActionResult.SUCCESS;
        });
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

        if (world.getTime() % 20 == 0) think(world);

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

    // Раз в секунду: стая, слух, прыжки и паутина
    private void think(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || player.isCreative()) continue;
            var spiders = world.getEntitiesByClass(SpiderEntity.class,
                    player.getBoundingBox().expand(48), s -> s.isAlive());
            for (SpiderEntity spider : spiders) {
                var target = spider.getTarget();
                if (target == null) {
                    // паук слышит бег
                    if (player.isSprinting() && spider.squaredDistanceTo(player) < 32 * 32) {
                        spider.getNavigation().startMovingTo(player, 1.1);
                    }
                    continue;
                }
                // зовёт стаю
                for (SpiderEntity other : spiders) {
                    if (other.getTarget() == null && other.squaredDistanceTo(spider) < 12 * 12) {
                        other.setTarget(target);
                    }
                }
                double dist = spider.squaredDistanceTo(target);
                if (spider.getCommandTags().contains("gnezdo_jumper")
                        && spider.isOnGround() && dist > 16 && dist < 144) {
                    Vec3d dir = target.getPos().subtract(spider.getPos()).normalize();
                    spider.setVelocity(dir.x * 1.1, 0.55, dir.z * 1.1);
                    spider.velocityModified = true;
                }
                if (spider.getCommandTags().contains("gnezdo_weaver")
                        && dist < 100 && world.getTime() % 100 == 0) {
                    BlockPos feet = target.getBlockPos();
                    if (world.getBlockState(feet).isAir()) {
                        world.setBlockState(feet, Blocks.COBWEB.getDefaultState());
                    }
                }
            }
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

                long day = world.getTimeOfDay() / 24000L + 1;
                // какие виды уже открыты
                int kinds = day >= 14 ? 5 : day >= 10 ? 4 : day >= 7 ? 3 : day >= 4 ? 2 : 1;
                int kind = world.random.nextInt(kinds);
                SpiderEntity spider = kind == 2 ? EntityType.CAVE_SPIDER.create(world)
                        : EntityType.SPIDER.create(world);
                if (spider == null) return;
                spider.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                        world.random.nextFloat() * 360f, 0f);
                double[] scale = {0.35, 0.8, 1.2, 1.0, 1.8};
                double[] health = {4, 12, 14, 18, 40};
                double[] damage = {1, 3, 2, 3, 7};
                String[] tags = {"gnezdo_tiny", "gnezdo_jumper", "gnezdo_poison", "gnezdo_weaver", "gnezdo_hunter"};
                String[] names = {"", "Прыгун", "Ядовитый", "Ткач", "Охотник"};
                double grow = 1.0 + Math.min(day, 30) * 0.02; // сильнее с каждым днём
                spider.getAttributeInstance(EntityAttributes.GENERIC_SCALE).setBaseValue(scale[kind]);
                spider.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(health[kind] * grow);
                spider.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(damage[kind] * grow);
                spider.getAttributeInstance(EntityAttributes.GENERIC_FOLLOW_RANGE).setBaseValue(32);
                spider.setHealth(spider.getMaxHealth());
                spider.addCommandTag(tags[kind]);
                if (kind > 0) spider.setCustomName(Text.literal(names[kind]));
                spider.addCommandTag(TAG);
                world.spawnEntity(spider);
                return;
            }
        }
    }
}
