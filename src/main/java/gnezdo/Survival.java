package gnezdo;

import net.minecraft.block.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class Survival {
    private static NbtCompound data(ServerWorld world, PlayerEntity player) {
        State state = State.get(world.getServer().getOverworld());
        String key = player.getUuidAsString();
        if (!state.players.contains(key)) {
            NbtCompound n = new NbtCompound();
            n.putFloat("t", 36.6f);
            n.putFloat("s", 100f);
            state.players.put(key, n);
        }
        state.markDirty();
        return state.players.getCompound(key);
    }

    public static void change(ServerWorld world, PlayerEntity player, float temp, float sanity) {
        NbtCompound n = data(world, player);
        n.putFloat("t", MathHelper.clamp(n.getFloat("t") + temp, 30f, 41f));
        n.putFloat("s", MathHelper.clamp(n.getFloat("s") + sanity, 0f, 100f));
    }

    public static void reset(ServerWorld world, PlayerEntity player) {
        State state = State.get(world.getServer().getOverworld());
        state.players.remove(player.getUuidAsString());
        state.markDirty();
    }

    private static boolean nearFire(ServerWorld world, BlockPos pos) {
        for (BlockPos p : BlockPos.iterate(pos.add(-4, -2, -4), pos.add(4, 2, 4))) {
            BlockState s = world.getBlockState(p);
            if (s.isOf(Blocks.FIRE) || s.isOf(Blocks.LAVA)) return true;
            if (s.getBlock() instanceof CampfireBlock && s.get(CampfireBlock.LIT)) return true;
            if (s.getBlock() instanceof AbstractFurnaceBlock && s.get(AbstractFurnaceBlock.LIT)) return true;
        }
        return false;
    }

    // вызывается раз в секунду
    public static void tick(ServerWorld world, ServerPlayerEntity player) {
        if (player.isCreative() || player.isSpectator() || !player.isAlive()) return;
        NbtCompound n = data(world, player);
        BlockPos pos = player.getBlockPos();
        boolean fire = nearFire(world, pos);
        boolean sky = world.isSkyVisible(pos);
        float biome = world.getBiome(pos).value().getTemperature();

        float goal = 36.6f;
        if (biome < 0.3f) goal -= 2.2f;
        if (biome > 1.5f && !world.isNight() && sky) goal += 2.8f;
        if (world.isNight() && sky) goal -= 1.4f;
        if (world.isRaining() && sky) goal -= 1.2f;
        if (player.isTouchingWater()) goal -= 2.0f;
        goal += player.getArmor() * 0.06f;
        if (fire) goal = Math.max(goal, 36.8f);

        float t = n.getFloat("t");
        t += MathHelper.clamp(goal - t, -0.03f, fire ? 0.2f : 0.05f);

        var box = player.getBoundingBox().expand(12);
        var spiders = world.getEntitiesByClass(GnezdoSpider.class, box, LivingEntity::isAlive);
        int bodies = world.getEntitiesByClass(LivingEntity.class, player.getBoundingBox().expand(6),
                e -> e.deathTime > 0 && !(e instanceof PlayerEntity)).size();
        boolean dark = world.getLightLevel(pos) < 7;

        float s = n.getFloat("s");
        s -= Math.min(spiders.size() * 0.3f, 1.2f);
        if (spiders.stream().anyMatch(x -> x.kind() == 5)) s -= 1.5f;
        if (bodies > 0) s -= 0.2f;
        if (dark) s -= 0.25f;
        if (spiders.isEmpty() && !dark) s += fire ? 0.8f : 0.15f;
        if (player.isSleeping()) s += 5f;

        t = MathHelper.clamp(t, 30f, 41f);
        s = MathHelper.clamp(s, 0f, 100f);
        n.putFloat("t", t);
        n.putFloat("s", s);

        if (t < 35f) effect(player, new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0));
        if (t < 34f && world.getTime() % 80 == 0) player.damage(player.getDamageSources().freeze(), 1f);
        if (t > 38.5f) effect(player, new StatusEffectInstance(StatusEffects.HUNGER, 60, 0));
        if (s < 50f && world.random.nextInt(20) == 0) {
            player.playSoundToPlayer(SoundEvents.ENTITY_SPIDER_AMBIENT, SoundCategory.HOSTILE, 0.8f, 0.5f);
        }
        if (s < 25f && world.getTime() % 400 == 0) effect(player, new StatusEffectInstance(StatusEffects.DARKNESS, 120, 0));
        if (s < 10f) effect(player, new StatusEffectInstance(StatusEffects.WEAKNESS, 60, 0));

        Formatting color = t < 35f || t > 38.5f || s < 25f ? Formatting.RED : Formatting.GRAY;
        player.sendMessage(Text.literal(String.format("Температура: %.1f°    Рассудок: %d%%", t, (int) s)).formatted(color), true);
    }

    private static void effect(ServerPlayerEntity player, StatusEffectInstance e) {
        player.addStatusEffect(e);
    }
}
