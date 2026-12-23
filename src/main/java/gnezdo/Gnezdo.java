package gnezdo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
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
    public static final RegistryKey<World> CAVES = RegistryKey.of(RegistryKeys.WORLD, Identifier.of("gnezdo", "caves"));

    public static final net.minecraft.sound.SoundEvent CRAWL = Registry.register(Registries.SOUND_EVENT,
            Identifier.of("gnezdo", "crawl"), net.minecraft.sound.SoundEvent.of(Identifier.of("gnezdo", "crawl")));
    public static final Item SKIN = add("spider_skin", new Item(new Item.Settings()));
    public static final Item SHELL = add("spider_shell", new Item(new Item.Settings()));
    public static final Item VENOM = add("venom_sac", new Item(new Item.Settings()));
    public static final Item BANDAGE = add("bandage", new Remedy(0));
    public static final Item ANTIDOTE = add("antidote", new Remedy(1));
    public static final Item TEA = add("calming_tea", new Remedy(2));
    public static final Item BROTH = add("hot_broth", new Remedy(3));
    public static final Item CRYSTAL = add("summoning_crystal", new Item(new Item.Settings().maxCount(4)));
    public static final Item NEST_EYE = add("nest_eye", new NestEye());
    public static final Item HEART = add("queen_heart", new Item(new Item.Settings().maxCount(16)));

    public static final Block COCOON = Registry.register(Registries.BLOCK, Identifier.of("gnezdo", "cocoon"),
            new CocoonBlock(AbstractBlock.Settings.create().strength(0.6f).sounds(BlockSoundGroup.WOOL).nonOpaque()));
    public static final Item COCOON_ITEM = add("cocoon", new BlockItem(COCOON, new Item.Settings()));
    public static final Block ALTAR = Registry.register(Registries.BLOCK, Identifier.of("gnezdo", "altar"),
            new AltarBlock(AbstractBlock.Settings.create().strength(50f, 1200f).sounds(BlockSoundGroup.DEEPSLATE).luminance(s -> 6)));
    public static final Item ALTAR_ITEM = add("altar", new BlockItem(ALTAR, new Item.Settings()));
    public static final Block PORTAL = Registry.register(Registries.BLOCK, Identifier.of("gnezdo", "nest_portal"),
            new PortalBlock(AbstractBlock.Settings.create().noCollision().strength(-1f).luminance(s -> 9).nonOpaque()));

    public static Item add(String name, Item item) {
        ALL.add(item);
        return Registry.register(Registries.ITEM, Identifier.of("gnezdo", name), item);
    }

    // какой паук вылупляется из кокона или приходит на помощь
    public static int randomKind(ServerWorld world) {
        if (world.getRegistryKey() == CAVES) {
            int[] all = {0, 1, 2, 3, 4, 6, 7, 8};
            return all[world.random.nextInt(all.length)];
        }
        long day = world.getServer().getOverworld().getTimeOfDay() / 24000L + 1;
        List<Integer> k = new ArrayList<>(List.of(0));
        if (day >= 5) k.add(1);
        if (day >= 6) k.add(6);
        if (day >= 8) k.add(2);
        if (day >= 9) k.add(7);
        if (day >= 11) k.add(3);
        if (day >= 13) k.add(8);
        if (day >= 15) k.add(4);
        return k.get(world.random.nextInt(k.size()));
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(SanityPayload.ID, SanityPayload.CODEC);
        Mobs.register();
        Gear.register();
        int[] back = {0x694A2E, 0x80786A, 0x2C2C32, 0xBEB9AA, 0x4A2E28, 0x44225A, 0x202028, 0x3A2A1E, 0x6A5A3A};
        int[] spots = {0xC81919, 0xF5A50A, 0x73E128, 0x645F55, 0xFF1414, 0xFF2878, 0x9696FF, 0xB48C50, 0xE8E0C0};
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
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (!alive) Survival.reset(newPlayer.getServerWorld(), newPlayer);
        });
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
        boolean overworld = world.getRegistryKey() == World.OVERWORLD;
        boolean caves = world.getRegistryKey() == CAVES;
        if ((!overworld && !caves) || world.getPlayers().isEmpty()) return;
        long time = world.getTime();
        if (time % 10 == 0) removeMonsters(world);
        if (time % 20 == 0) for (ServerPlayerEntity player : world.getPlayers()) Survival.tick(world, player);

        State state = State.get(world);
        if (state.queenDead) return;

        if (caves) {
            if (time % 400 == 0) {
                for (ServerPlayerEntity player : world.getPlayers()) {
                    var near = world.getEntitiesByClass(GnezdoSpider.class, player.getBoundingBox().expand(48), LivingEntity::isAlive);
                    if (near.size() < 6) spawn(world, player, randomKind(world));
                }
            }
            return;
        }

        long day = world.getTimeOfDay() / 24000L + 1;
        if (day != state.lastDay) {
            state.lastDay = day;
            state.markDirty();
            String mood = day == 1 ? "Повсюду коконы..." : day == 2 ? "Они вылупляются." : day == 3 ? "Они начали охоту."
                    : day < 20 ? "Живых всё меньше." : "Гнездо ждёт.";
            for (ServerPlayerEntity player : world.getPlayers()) {
                player.sendMessage(Text.literal("День " + day + ". " + mood).formatted(Formatting.DARK_RED), false);
            }
        }

        if (time % 200 == 0) thinAnimals(world, day);
        if (time % 1800 == 200) for (ServerPlayerEntity player : world.getPlayers()) placeCocoon(world, player);
        if (day >= 4 && day - state.lairDay >= 3 && time % 600 == 100
                && Lair.tryBuild(world, world.getPlayers().get(0), day)) {
            state.lairDay = day;
            state.markDirty();
        }

        if (day < 2 || time % 400 != 0) return;
        int limit = (int) Math.min(2 + day / 2, 7);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            var near = world.getEntitiesByClass(GnezdoSpider.class, player.getBoundingBox().expand(64), LivingEntity::isAlive);
            if (near.size() >= limit) continue;
            spawn(world, player, randomKind(world));
        }
    }

    // чем дальше, тем меньше животных; рядом с игроком они не пропадают
    private void thinAnimals(ServerWorld world, long day) {
        if (day <= 3) return;
        int allowed = (int) Math.max(0, 120 - (day - 3) * 7);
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

    // в мире остаются только пауки из мода (стражи моря и Иссушитель не трогаются)
    private void removeMonsters(ServerWorld world) {
        List<Entity> remove = new ArrayList<>();
        for (Entity e : world.iterateEntities()) {
            if (e instanceof Monster && !(e instanceof GnezdoSpider)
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
            if (dx * dx + dz * dz < 64) continue;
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
