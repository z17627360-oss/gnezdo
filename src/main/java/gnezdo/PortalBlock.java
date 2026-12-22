package gnezdo;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PortalBlock extends Block {
    public static final net.minecraft.state.property.EnumProperty<Direction.Axis> AXIS = Properties.HORIZONTAL_AXIS;
    private static final VoxelShape X = Block.createCuboidShape(0, 0, 6, 16, 16, 10);
    private static final VoxelShape Z = Block.createCuboidShape(6, 0, 0, 10, 16, 16);

    public PortalBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(AXIS, Direction.Axis.X));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(AXIS) == Direction.Axis.X ? X : Z;
    }

    @Override
    protected void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
        if (!world.isClient && entity instanceof ServerPlayerEntity player) Dim.enter(player, (ServerWorld) world);
    }

    private static BlockPos along(Direction.Axis axis, int i) {
        return axis == Direction.Axis.X ? new BlockPos(i, 0, 0) : new BlockPos(0, 0, i);
    }

    // ищет раму 4x5 из обсидиана вокруг нажатого блока и зажигает её
    public static boolean light(World world, BlockPos clicked) {
        for (Direction.Axis axis : new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}) {
            for (int i = -3; i <= 1; i++) {
                for (int j = -4; j <= 1; j++) {
                    BlockPos bl = clicked.add(along(axis, i)).add(0, j, 0);
                    if (frameOk(world, bl, axis)) {
                        for (int u = 0; u < 2; u++) for (int v = 0; v < 3; v++) {
                            world.setBlockState(bl.add(along(axis, u)).add(0, v, 0),
                                    Gnezdo.PORTAL.getDefaultState().with(AXIS, axis));
                        }
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean frameOk(World world, BlockPos bl, Direction.Axis axis) {
        for (int u = -1; u <= 2; u++) {
            for (int v = -1; v <= 3; v++) {
                boolean edgeU = u == -1 || u == 2, edgeV = v == -1 || v == 3;
                if (edgeU && edgeV) continue;
                BlockState s = world.getBlockState(bl.add(along(axis, u)).add(0, v, 0));
                if (edgeU || edgeV) {
                    if (!s.isOf(Blocks.OBSIDIAN)) return false;
                } else if (!s.isAir()) return false;
            }
        }
        return true;
    }
}
