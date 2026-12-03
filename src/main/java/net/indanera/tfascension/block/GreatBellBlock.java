package net.indanera.tfascension.block;

import com.mojang.serialization.MapCodec;
import org.jetbrains.annotations.Nullable;
import net.indanera.tfascension.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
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
    private static final VoxelShape SHAPE = Shapes.or(
            centeredBox(-1.50, 0, -.44, -.82, .44, .44),
            centeredBox(.82, 0, -.44, 1.50, .44, .44),
            centeredBox(-1.41, .44, -.29, -.91, 3.24, .29),
            centeredBox(.91, .44, -.29, 1.41, 3.24, .29),
            centeredBox(-1.56, 3.24, -.28, 1.56, 3.74, .28),
            centeredBox(-.46, 3.74, -.24, .46, 4.18, .24),
            centeredBox(-.34, 2.40, -.34, .34, 3.34, .34),
            centeredBox(-.62, 1.76, -.62, .62, 2.40, .62),
            centeredBox(-.76, 1.36, -.76, .76, 1.76, .76),
            centeredBox(-.88, 1.02, -.88, .88, 1.36, .88));

    private static VoxelShape centeredBox(double x0, double y0, double z0, double x1, double y1, double z1) {
        return Shapes.box(x0 + .5, y0, z0 + .5, x1 + .5, y1, z1 + .5);
    }

    public GreatBellBlock(Properties properties) {
        super(properties);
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
        return SHAPE;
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
