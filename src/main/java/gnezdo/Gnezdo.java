package gnezdo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.sound.BlockSoundGroup;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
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
    private static final List<Item> ALL = new ArrayList<>();

    public static final Item SKIN = add("spider_skin", new Item(new Item.Settings()));
    public static final Item SHELL = add("spider_shell", new Item(new Item.Settings()));
    public static final Item VENOM = add("venom_sac", new Item(new Item.Settings()));

    public static final Item BANDAGE = add("bandage", new Remedy(0));
    public static final Item ANTIDOTE = add("antidote", new Remedy(1));
    public static final Item TEA = add("calming_tea", new Remedy(2));
    public static final Item BROTH = add("hot_broth", new Remedy(3));
    public static final Block COCOON = Registry.register(Registries.BLOCK, Identifier.of("gnezdo", "cocoon"),
            new CocoonBlock(AbstractBlock.Settings.create().strength(0.6f).sounds(BlockSoundGroup.WOOL).nonOpaque()));
    public static final Item COCOON_ITEM = add("cocoon", new BlockItem(COCOON, new Item.Settings()));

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
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (!alive) Survival.reset(newPlayer.getServerWorld(), newPlayer);
        });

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
        long time = world.getTime();
        if (time % 10 == 0) removeMonsters(world);
        if (time % 20 == 0) for (ServerPlayerEntity player : world.getPlayers()) Survival.tick(world, player);

        State state = State.get(world);
        long day = world.getTimeOfDay() / 24000L + 1;
        if (day != state.lastDay) {
            state.lastDay = day;
            state.markDirty();
            String mood = day == 1 ? "Повсюду коконы..." : day == 2 ? "Они вылупляются." : day == 3 ? "Они начали охоту."
                    : day < 20 ? "Живых всё меньше." : "Гнездо проснулось.";
            for (ServerPlayerEntity player : world.getPlayers()) {
                player.sendMessage(Text.literal("День " + day + ". " + mood).formatted(Formatting.DARK_RED), false);
            }
        }

        if (time % 200 == 0) thinAnimals(world, day);
        if (time % 2000 == 200) for (ServerPlayerEntity player : world.getPlayers()) placeCocoon(world, player);
        if (day >= 4 && day - state.lairDay >= 3 && time % 600 == 100
                && Lair.tryBuild(world, world.getPlayers().get(0), day)) {
            state.lairDay = day;
            state.markDirty();
        }

        if (day < 2 || time % 600 != 0) return;
        int limit = (int) Math.min(1 + day / 3, 5);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            var near = world.getEntitiesByClass(GnezdoSpider.class, player.getBoundingBox().expand(64), LivingEntity::isAlive);
            if (near.size() >= limit) continue;
            int kinds = day >= 15 ? 5 : day >= 11 ? 4 : day >= 8 ? 3 : day >= 5 ? 2 : 1;
            int kind = world.random.nextInt(kinds);
            if (day >= 20 && world.random.nextInt(25) == 0 && near.stream().noneMatch(x -> x.kind() == 5)) kind = 5;
            spawn(world, player, kind);
        }
    }

    // чем дальше, тем меньше животных; рядом с игроком они не пропадают
    private void thinAnimals(ServerWorld world, long day) {
        int allowed = (int) Math.max(0, 40 - day * 2);
        List<Entity> wild = new ArrayList<>();
        int total = 0;
        for (Entity e : world.iterateEntities()) {
            if (!(e instanceof AnimalEntity animal) || !animal.isAlive()) continue;
            total++;
            if (animal.hasCustomName() || animal.isLeashed()
                    || (animal instanceof TameableEntity pet && pet.isTamed())
                    || world.getClosestPlayer(animal, 32) != null) continue;
            wild.add(animal);
        }
        for (int i = 0; i < wild.size() && total > allowed; i++, total--) wild.get(i).discard();
    }

    private void placeCocoon(ServerWorld world, ServerPlayerEntity player) {
        for (int attempt = 0; attempt < 30; attempt++) {
            int dx = world.random.nextBetween(-18, 18);
            int dz = world.random.nextBetween(-18, 18);
            if (dx * dx + dz * dz < 49) continue;
            for (int dy = 5; dy >= -5; dy--) {
                BlockPos pos = player.getBlockPos().add(dx, dy, dz);
                if (!world.getBlockState(pos).isAir()
                        || !world.getBlockState(pos.down()).isSolidBlock(world, pos.down())) continue;
                world.setBlockState(pos, COCOON.getDefaultState());
                return;
            }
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
