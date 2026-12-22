package net.indanera.tfascension.block;

import com.mojang.serialization.MapCodec;
import org.jetbrains.annotations.Nullable;
import net.indanera.tfascension.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class GreatBellBlock extends BaseEntityBlock {
    public static final MapCodec<GreatBellBlock> CODEC = simpleCodec(GreatBellBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE_X = shape(false);
    private static final VoxelShape SHAPE_Z = shape(true);

    private static VoxelShape shape(boolean swap) {
        return Shapes.or(
            centeredBox(swap, -1.50, 0, -.44, -.82, .44, .44),
            centeredBox(swap, .82, 0, -.44, 1.50, .44, .44),
            centeredBox(swap, -1.41, .44, -.29, -.91, 3.24, .29),
            centeredBox(swap, .91, .44, -.29, 1.41, 3.24, .29),
            centeredBox(swap, -1.56, 3.24, -.28, 1.56, 3.74, .28),
            centeredBox(swap, -.46, 3.74, -.24, .46, 4.18, .24),
            centeredBox(swap, -.34, 2.40, -.34, .34, 3.34, .34),
            centeredBox(swap, -.62, 1.76, -.62, .62, 2.40, .62),
            centeredBox(swap, -.76, 1.36, -.76, .76, 1.76, .76),
            centeredBox(swap, -.88, 1.02, -.88, .88, 1.36, .88));
    }

    private static VoxelShape centeredBox(boolean swap, double x0, double y0, double z0, double x1, double y1, double z1) {
        return swap ? Shapes.box(z0 + .5, y0, x0 + .5, z1 + .5, y1, x1 + .5)
                : Shapes.box(x0 + .5, y0, z0 + .5, x1 + .5, y1, z1 + .5);
    }

    public GreatBellBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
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
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? SHAPE_X : SHAPE_Z;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GreatBellBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.GREAT_BELL,
                level.isClientSide ? GreatBellBlockEntity::clientTick : GreatBellBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof GreatBellBlockEntity bell) {
            bell.ring(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
