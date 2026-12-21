package gnezdo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public class Gnezdo implements ModInitializer {
    private long lastDay = 0;
    private static final List<Item> ALL = new ArrayList<>();

    public static final Item SKIN = add("spider_skin", new Item(new Item.Settings()));
    public static final Item SHELL = add("spider_shell", new Item(new Item.Settings()));
    public static final Item VENOM = add("venom_sac", new Item(new Item.Settings()));

    public static Item add(String name, Item item) {
        ALL.add(item);
        return Registry.register(Registries.ITEM, Identifier.of("gnezdo", name), item);
    }

    @Override
    public void onInitialize() {
        Mobs.register();
        Gear.register();
        int[] back = {0x694A2E, 0x80786A, 0x2C2C32, 0xBEB9AA, 0x4A2E28, 0x44225A};
        int[] spots = {0xC81919, 0xF5A50A, 0x73E128, 0x645F55, 0xFF1414, 0xFF2878};
        for (int i = 0; i < Mobs.IDS.length; i++) {
            add(Mobs.IDS[i] + "_spawn_egg", new SpawnEggItem(Mobs.TYPES.get(i), back[i], spots[i], new Item.Settings()));
        }
        Registry.register(Registries.ITEM_GROUP, Identifier.of("gnezdo", "main"), FabricItemGroup.builder()
                .icon(() -> new ItemStack(Gear.knife))
                .displayName(Text.translatable("itemGroup.gnezdo"))
                .entries((context, entries) -> ALL.forEach(entries::add))
                .build());

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                handler.player.unlockRecipes(server.getRecipeManager().values().stream()
                        .filter(r -> r.id().getNamespace().equals("gnezdo")).toList()));

        ServerTickEvents.END_WORLD_TICK.register(this::tick);

        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!(entity instanceof LivingEntity body) || body instanceof PlayerEntity) return ActionResult.PASS;
            if (body.isAlive() || body.isRemoved() || player.isSpectator()) return ActionResult.PASS;
            var stack = player.getStackInHand(hand);
            if (!stack.isOf(Gear.knife) || !Loot.needsKnife(body)) return ActionResult.PASS;
            if (!world.isClient) {
                Loot.butcher(body, player);
                stack.damage(1, player, LivingEntity.getSlotForHand(hand));
                body.discard();
            }
            return ActionResult.SUCCESS;
        });
    }

    private void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD || world.getPlayers().isEmpty()) return;
        if (world.getTime() % 10 == 0) removeMonsters(world);

        long day = world.getTimeOfDay() / 24000L + 1;
        if (day != lastDay) {
            lastDay = day;
            String mood = day == 1 ? "Тихо... пока что." : day < 4 ? "Они начали охоту." : day < 18 ? "Их становится больше." : "Гнездо проснулось.";
            for (ServerPlayerEntity player : world.getPlayers()) {
                player.sendMessage(Text.literal("День " + day + ". " + mood).formatted(Formatting.DARK_RED), false);
            }
        }

        if (world.getTime() % 300 != 0) return;
        int limit = (int) Math.min(2 + day, 10);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            var near = world.getEntitiesByClass(GnezdoSpider.class, player.getBoundingBox().expand(64), LivingEntity::isAlive);
            if (near.size() >= limit) continue;
            int kinds = day >= 14 ? 5 : day >= 10 ? 4 : day >= 7 ? 3 : day >= 4 ? 2 : 1;
            int kind = world.random.nextInt(kinds);
            if (day >= 18 && world.random.nextInt(40) == 0 && near.stream().noneMatch(s -> s.kind() == 5)) kind = 5;
            spawn(world, player, kind);
        }
    }

    // в обычном мире остаются только пауки из мода (эндермены нужны для прохождения)
    private void removeMonsters(ServerWorld world) {
        List<Entity> remove = new ArrayList<>();
        for (Entity e : world.iterateEntities()) {
            if (e instanceof Monster && !(e instanceof GnezdoSpider) && !(e instanceof EndermanEntity)
                    && !(e instanceof GuardianEntity) && !(e instanceof WitherEntity)
                    && e instanceof LivingEntity living && living.isAlive()) {
                remove.add(e);
            }
        }
        remove.forEach(Entity::discard);
    }

    private void spawn(ServerWorld world, ServerPlayerEntity player, int kind) {
        for (int attempt = 0; attempt < 30; attempt++) {
            int dx = world.random.nextBetween(-28, 28);
            int dz = world.random.nextBetween(-28, 28);
            if (dx * dx + dz * dz < (kind == 5 ? 400 : 64)) continue;
            for (int dy = 6; dy >= -6; dy--) {
                BlockPos pos = player.getBlockPos().add(dx, dy, dz);
                if (!world.getBlockState(pos).isAir()
                        || !world.getBlockState(pos.down()).isSolidBlock(world, pos.down())) continue;
                GnezdoSpider spider = Mobs.TYPES.get(kind).create(world);
                if (spider == null) return;
                spider.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                        world.random.nextFloat() * 360f, 0f);
                if (!world.isSpaceEmpty(spider)) continue;
                world.spawnEntity(spider);
                return;
            }
        }
    }
}
