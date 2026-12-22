package net.indanera.tfascension.block;

import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import net.indanera.tfascension.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RegentThroneBlock extends BaseEntityBlock {
    public static final MapCodec<RegentThroneBlock> CODEC = simpleCodec(RegentThroneBlock::new);
    private static final VoxelShape SOUTH_SHAPE = Shapes.or(
            centeredBox(-1.45, 0, -.85, 1.45, .25, .95),
            centeredBox(-1.20, .25, -.78, 1.20, .50, .72),
            centeredBox(-.92, .50, -.60, .92, 1.22, .56),
            centeredBox(-1.27, .50, -.28, -.75, 1.64, .70),
            centeredBox(.75, .50, -.28, 1.27, 1.64, .70),
            centeredBox(-1.37, .50, -.83, -.89, 4.35, -.21),
            centeredBox(.89, .50, -.83, 1.37, 4.35, -.21),
            centeredBox(-.96, 1.05, -.75, .96, 3.80, -.25),
            centeredBox(-.72, 3.80, -.68, .72, 4.22, -.31),
            centeredBox(-.32, 4.22, -.64, .32, 4.78, -.34),
            centeredBox(-.14, 4.78, -.58, .14, 5.05, -.45));
    private static final Map<Direction, VoxelShape> SHAPES = orientedShapes();

    private static VoxelShape centeredBox(double x0, double y0, double z0, double x1, double y1, double z1) {
        return Shapes.box(x0 + .5, y0, z0 + .5, x1 + .5, y1, z1 + .5);
    }

    private static Map<Direction, VoxelShape> orientedShapes() {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        shapes.put(Direction.SOUTH, SOUTH_SHAPE);
        for (Direction direction : new Direction[]{Direction.NORTH, Direction.EAST, Direction.WEST}) {
            VoxelShape shape = Shapes.empty();
            for (var box : SOUTH_SHAPE.toAabbs()) {
                VoxelShape rotated = switch (direction) {
                    case NORTH -> Shapes.box(1 - box.maxX, box.minY, 1 - box.maxZ, 1 - box.minX, box.maxY, 1 - box.minZ);
                    case EAST -> Shapes.box(box.minZ, box.minY, 1 - box.maxX, box.maxZ, box.maxY, 1 - box.minX);
                    case WEST -> Shapes.box(1 - box.maxZ, box.minY, box.minX, 1 - box.minZ, box.maxY, box.maxX);
                    default -> throw new IllegalArgumentException("Unexpected facing: " + direction);
                };
                shape = Shapes.or(shape, rotated);
            }
            shapes.put(direction, shape);
        }
        return shapes;
    }

    public RegentThroneBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(HorizontalDirectionalBlock.FACING, rotation.rotate(state.getValue(HorizontalDirectionalBlock.FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(HorizontalDirectionalBlock.FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(HorizontalDirectionalBlock.FACING));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RegentThroneBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.REGENT_THRONE, RegentThroneBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player.isCreative() && level.getBlockEntity(pos) instanceof RegentThroneBlockEntity throne) {
            throne.awaken(true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
