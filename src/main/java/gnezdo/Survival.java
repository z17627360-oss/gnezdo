package gnezdo;

import net.minecraft.block.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

// Рассудок: падает от темноты, пауков и тел, растёт от еды, света, простора и особых вещей
public class Survival {
    private static NbtCompound data(ServerWorld world, PlayerEntity player) {
        State state = State.get(world);
        String key = player.getUuidAsString();
        if (!state.players.contains(key)) {
            NbtCompound n = new NbtCompound();
            n.putFloat("s", 100f);
            n.putInt("food", player.getHungerManager().getFoodLevel());
            state.players.put(key, n);
        }
        state.markDirty();
        return state.players.getCompound(key);
    }

    public static void change(ServerWorld world, PlayerEntity player, float sanity) {
        NbtCompound n = data(world, player);
        n.putFloat("s", MathHelper.clamp(n.getFloat("s") + sanity, 0f, 100f));
    }

    public static void reset(ServerWorld world, PlayerEntity player) {
        State state = State.get(world);
        state.players.remove(player.getUuidAsString());
        state.markDirty();
    }

    private static boolean nearFire(ServerWorld world, BlockPos pos) {
        for (BlockPos p : BlockPos.iterate(pos.add(-4, -2, -4), pos.add(4, 2, 4))) {
            BlockState s = world.getBlockState(p);
            if (s.isOf(Blocks.FIRE) || s.isOf(Blocks.LAVA) || s.isOf(Blocks.TORCH) || s.isOf(Blocks.LANTERN)) return true;
            if (s.getBlock() instanceof CampfireBlock && s.get(CampfireBlock.LIT)) return true;
            if (s.getBlock() instanceof AbstractFurnaceBlock && s.get(AbstractFurnaceBlock.LIT)) return true;
        }
        return false;
    }

    public static void tick(ServerWorld world, ServerPlayerEntity player) {
        if (player.isCreative() || player.isSpectator() || !player.isAlive()) return;
        NbtCompound n = data(world, player);
        BlockPos pos = player.getBlockPos();
        float before = n.getFloat("s");
        float s = before;

        var spiders = world.getEntitiesByClass(GnezdoSpider.class, player.getBoundingBox().expand(12), LivingEntity::isAlive);
        int bodies = world.getEntitiesByClass(LivingEntity.class, player.getBoundingBox().expand(6),
                e -> e.deathTime > 0 && !(e instanceof PlayerEntity)).size();
        boolean dark = world.getLightLevel(pos) < 7;
        boolean open = world.isSkyVisible(pos) && !world.isNight() && world.getRegistryKey() == World_OVERWORLD();
        boolean fire = nearFire(world, pos);

        s -= Math.min(spiders.size() * 0.3f, 1.2f);
        if (spiders.stream().anyMatch(x -> x.kind() == 5)) s -= 1.5f;
        if (bodies > 0) s -= 0.2f;
        if (dark) s -= 0.25f;
        if (spiders.isEmpty() && !dark) s += 0.1f;
        if (open) s += 0.25f;
        if (fire && spiders.isEmpty()) s += 0.5f;
        if (player.isSleeping()) s += 5f;

        int food = player.getHungerManager().getFoodLevel();
        int last = n.getInt("food");
        if (food > last) s += (food - last) * 2.5f;
        n.putInt("food", food);

        s = MathHelper.clamp(s, 0f, 100f);
        n.putFloat("s", s);

        float delta = s - before;
        int trend = delta < -0.05f ? -1 : delta > 0.05f ? 1 : 0;
        ServerPlayNetworking.send(player, new SanityPayload(s, trend));

        if (s < 50f && world.random.nextInt(20) == 0) {
            player.playSoundToPlayer(SoundEvents.ENTITY_SPIDER_AMBIENT, SoundCategory.HOSTILE, 0.8f, 0.5f);
        }
        if (s < 25f && world.getTime() % 400 == 0) player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 120, 0));
        if (s <= 0f) player.damage(world.getDamageSources().magic(), 2f);
        if (s < 10f) player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 60, 0));
    }

    private static net.minecraft.registry.RegistryKey<net.minecraft.world.World> World_OVERWORLD() {
        return net.minecraft.world.World.OVERWORLD;
    }
}
