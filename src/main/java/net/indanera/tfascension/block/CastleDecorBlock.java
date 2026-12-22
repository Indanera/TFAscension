package net.indanera.tfascension.block;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CastleDecorBlock extends Block {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    public enum Mount { FLOOR, HANGING, FREE }

    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
    private final Mount mount;

    public CastleDecorBlock(Properties properties, VoxelShape northShape, Mount mount) {
        super(properties);
        this.mount = mount;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            shapes.put(d, rotate(northShape, d));
        }
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public Mount mount() {
        return mount;
    }

    static VoxelShape rotate(VoxelShape north, Direction to) {
        VoxelShape[] out = {Shapes.empty()};
        int turns = switch (to) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };
        for (AABB box : north.toAabbs()) {
            double x0 = box.minX, z0 = box.minZ, x1 = box.maxX, z1 = box.maxZ;
            for (int i = 0; i < turns; i++) {
                double nx0 = 1 - z1, nz0 = x0, nx1 = 1 - z0, nz1 = x1;
                x0 = nx0; z0 = nz0; x1 = nx1; z1 = nz1;
            }
            out[0] = Shapes.or(out[0], Shapes.box(x0, box.minY, z0, x1, box.maxY, z1));
        }
        return out[0];
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state.getValue(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return switch (mount) {
            case FLOOR -> level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
                    || !level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty();
            case HANGING -> !level.getBlockState(pos.above()).isAir();
            case FREE -> true;
        };
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        if (dir.getAxis() == Direction.Axis.Y && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, dir, neighborPos, neighbor, random);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}
