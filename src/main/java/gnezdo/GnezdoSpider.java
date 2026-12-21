package gnezdo;

import net.minecraft.block.Blocks;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

import java.util.EnumSet;
import java.util.List;

// 0 мелкий, 1 прыгун, 2 ядовитый, 3 ткач, 4 охотник, 5 королева
public class GnezdoSpider extends SpiderEntity {
    private final ServerBossBar bar = new ServerBossBar(Text.literal("Королева"), BossBar.Color.PURPLE, BossBar.Style.PROGRESS);
    private Vec3d lastTargetPos;
    private int jumpCooldown;

    public GnezdoSpider(EntityType<? extends SpiderEntity> type, World world) {
        super(type, world);
    }

    public int kind() {
        for (int i = 0; i < Mobs.TYPES.size(); i++) if (getType() == Mobs.TYPES.get(i)) return i;
        return 0;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new RetreatGoal());
        goalSelector.add(2, new FlankGoal());
        goalSelector.add(3, new PounceAtTargetGoal(this, 0.4f));
        goalSelector.add(4, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
        goalSelector.add(6, new LookAroundGoal(this));
        targetSelector.add(1, new RevengeGoal(this));
        // со 2-го дня нападают на всех, кроме пауков
        targetSelector.add(2, new ActiveTargetGoal<>(this, LivingEntity.class, 10, true, false,
                t -> getWorld().getTimeOfDay() / 24000L >= 2 && !(t instanceof SpiderEntity)
                        && !(t instanceof ArmorStandEntity) && !(t instanceof WaterCreatureEntity)
                        && !(t instanceof AmbientEntity)));
    }

    private List<GnezdoSpider> pack(double radius) {
        return getWorld().getEntitiesByClass(GnezdoSpider.class, getBoundingBox().expand(radius),
                s -> s != this && s.isAlive());
    }

    private void callPack(LivingEntity target, double radius) {
        for (GnezdoSpider other : pack(radius)) if (other.getTarget() == null) other.setTarget(target);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        int k = kind();
        LivingEntity target = getTarget();
        if (k == 5) bar.setPercent(getHealth() / getMaxHealth());
        if (jumpCooldown > 0) jumpCooldown--;

        if (target == null) {
            lastTargetPos = null;
            // слышит бег
            PlayerEntity p = getWorld().getClosestPlayer(this, 32);
            if (getWorld().getTimeOfDay() / 24000L >= 2 && age % 20 == 0 && p != null && p.isSprinting() && !p.isCreative() && !p.isSpectator()) {
                getNavigation().startMovingTo(p, 1.1);
            }
            return;
        }
        if (age % 20 == 0) callPack(target, 14);

        Vec3d move = lastTargetPos == null ? Vec3d.ZERO : target.getPos().subtract(lastTargetPos);
        lastTargetPos = target.getPos();
        double dist = squaredDistanceTo(target);

        // прыгун целится туда, куда бежит жертва
        if (k == 1 && jumpCooldown == 0 && isOnGround() && dist > 16 && dist < 144) {
            Vec3d dir = target.getPos().add(move.multiply(6)).subtract(getPos()).normalize();
            setVelocity(dir.x * 1.1, 0.55, dir.z * 1.1);
            velocityModified = true;
            jumpCooldown = 60;
        }
        if ((k == 3 || k == 5) && dist < 144 && age % 100 == 0 && canSee(target)) {
            BlockPos feet = target.getBlockPos();
            if (getWorld().getBlockState(feet).isAir()) getWorld().setBlockState(feet, Blocks.COBWEB.getDefaultState());
        }
        // королева призывает детёнышей
        if (k == 5 && age % 200 == 0 && pack(24).size() < 4 && getWorld() instanceof ServerWorld server) {
            for (int i = 0; i < 2; i++) {
                GnezdoSpider child = Mobs.TYPES.get(0).create(server);
                if (child == null) continue;
                child.refreshPositionAndAngles(getX() + i * 2 - 1, getY(), getZ(), getYaw(), 0);
                child.setTarget(target);
                server.spawnEntity(child);
            }
        }
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && (kind() == 2 || kind() == 5) && target instanceof LivingEntity living) {
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 0));
        }
        return hit;
    }

    @Override
    public net.minecraft.entity.EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty,
                                                      SpawnReason reason, net.minecraft.entity.EntityData data) {
        return data; // без наездников-скелетов
    }

    @Override
    public boolean cannotDespawn() {
        return kind() == 5 || super.cannotDespawn();
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        if (kind() == 5 && isAlive()) bar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        bar.removePlayer(player);
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        bar.clearPlayers();
    }

    // раненый отступает, зовёт стаю и возвращается
    private class RetreatGoal extends Goal {
        private int ticks;
        private boolean used;

        RetreatGoal() {
            setControls(EnumSet.of(Goal.Control.MOVE));
        }

        @Override
        public boolean canStart() {
            return !used && kind() != 0 && kind() != 5 && getTarget() != null && getHealth() < getMaxHealth() * 0.35f;
        }

        @Override
        public void start() {
            used = true;
            ticks = 60;
            Vec3d away = getPos().add(getPos().subtract(getTarget().getPos()).normalize().multiply(12));
            getNavigation().startMovingTo(away.x, away.y, away.z, 1.35);
        }

        @Override
        public boolean shouldContinue() {
            return ticks-- > 0;
        }

        @Override
        public void stop() {
            heal(getMaxHealth() * 0.2f);
            if (getTarget() != null) callPack(getTarget(), 24);
        }
    }

    // если рядом сородич, заходит сбоку
    private class FlankGoal extends Goal {
        private int ticks;
        private int wait;

        FlankGoal() {
            setControls(EnumSet.of(Goal.Control.MOVE));
        }

        @Override
        public boolean canStart() {
            if (wait > 0) wait--;
            LivingEntity t = getTarget();
            return wait == 0 && t != null && squaredDistanceTo(t) > 36 && !pack(8).isEmpty();
        }

        @Override
        public void start() {
            ticks = 30;
            wait = 100;
            Vec3d t = getTarget().getPos();
            Vec3d to = t.subtract(getPos()).normalize();
            double side = getId() % 2 == 0 ? 5 : -5;
            getNavigation().startMovingTo(t.x - to.z * side, t.y, t.z + to.x * side, 1.2);
        }

        @Override
        public boolean shouldContinue() {
            return ticks-- > 0 && getTarget() != null;
        }
    }
}
