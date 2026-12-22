package gnezdo;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public class CocoonBlock extends Block {
    public CocoonBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState old, boolean notify) {
        if (!world.isClient) world.scheduleBlockTick(pos, this, 100);
    }

    @Override
    protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        long day = world.getServer().getOverworld().getTimeOfDay() / 24000L + 1;
        if (State.get(world).queenDead) {
            world.removeBlock(pos, false);
            return;
        }
        boolean close = world.getClosestPlayer(pos.getX(), pos.getY(), pos.getZ(), 5, false) != null;
        boolean around = world.getClosestPlayer(pos.getX(), pos.getY(), pos.getZ(), 40, false) != null;
        if ((day >= 2 || world.getRegistryKey() == Gnezdo.CAVES) && (close || (around && random.nextInt(30) == 0))) {
            world.removeBlock(pos, false);
            world.playSound(null, pos, SoundEvents.ENTITY_SPIDER_AMBIENT, SoundCategory.HOSTILE, 1f, 1.6f);
            for (int i = 0; i < 2; i++) {
                GnezdoSpider s = Mobs.TYPES.get(Gnezdo.randomKind(world)).create(world);
                if (s == null) continue;
                s.refreshPositionAndAngles(pos.getX() + 0.3 + i * 0.4, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360f, 0f);
                world.spawnEntity(s);
            }
            return;
        }
        world.scheduleBlockTick(pos, this, 100);
    }
}
