package net.indanera.tfascension.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import net.indanera.tfascension.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CastleStatueBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<StatueRune> RUNE = EnumProperty.create("rune", StatueRune.class);
    public static final MapCodec<CastleStatueBlock> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.STRING.xmap(
                    s -> StatueType.valueOf(s.toUpperCase()),
                    t -> t.name()
            ).fieldOf("statue_type").forGetter(CastleStatueBlock::statueType),
            propertiesCodec()
    ).apply(inst, CastleStatueBlock::new));

    private final StatueType statueType;
    private final VoxelShape floorShape;
    private final VoxelShape wallNorth;
    private final VoxelShape wallSouth;
    private final VoxelShape wallWest;
    private final VoxelShape wallEast;

    public CastleStatueBlock(StatueType statueType, Properties properties) {
        super(properties);
        this.statueType = statueType;
        this.floorShape = Shapes.or(
                Shapes.box(0.06, 0.0, 0.06, 0.94, 0.32, 0.94),
                Shapes.box(0.14, 0.32, 0.14, 0.86, Math.min(2.0, statueType.height), 0.86)
        );
        double h = Math.min(1.65, statueType.height);
        this.wallNorth = Shapes.box(0.12, 0.02, 0.44, 0.88, h, 1.0);
        this.wallSouth = Shapes.box(0.12, 0.02, 0.0, 0.88, h, 0.56);
        this.wallWest = Shapes.box(0.44, 0.02, 0.12, 1.0, h, 0.88);
        this.wallEast = Shapes.box(0.0, 0.02, 0.12, 0.56, h, 0.88);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(RUNE, StatueRune.NONE));
    }

    public StatueType statueType() {
        return statueType;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    private VoxelShape shapeFor(BlockState state) {
        if (!statueType.wallMounted) {
            return floorShape;
        }
        return switch (state.getValue(FACING)) {
            case SOUTH -> wallSouth;
            case WEST -> wallWest;
            case EAST -> wallEast;
            default -> wallNorth;
        };
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (statueType.wallMounted && context.getClickedFace().getAxis().isHorizontal()) {
            return defaultBlockState().setValue(FACING, context.getClickedFace());
        }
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
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, RUNE);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CastleStatueBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.CASTLE_STATUE, CastleStatueBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        StatueRune incoming = StatueRune.fromStack(stack);
        if (incoming == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        StatueRune current = state.getValue(RUNE);
        if (current == incoming) {
            return ItemInteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            if (current.active() && current.shardItem() != null) {
                Block.popResource(level, pos.above(), new ItemStack(current.shardItem()));
            }
            level.setBlock(pos, state.setValue(RUNE, incoming), Block.UPDATE_ALL);
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0f, 1.15f);
            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                        18, 0.4, 0.6, 0.4, 0.03);
            }
            player.displayClientMessage(Component.translatable("message.tfascension.statue_inlaid", statueType.inlaidRadius), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        StatueRune current = state.getValue(RUNE);
        if (player.isShiftKeyDown() && current.active()) {
            if (!level.isClientSide) {
                if (current.shardItem() != null) {
                    Block.popResource(level, pos.above(), new ItemStack(current.shardItem()));
                }
                level.setBlock(pos, state.setValue(RUNE, StatueRune.NONE), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 0.8f, 1.2f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            StatueRune current = state.getValue(RUNE);
            if (current.active() && current.shardItem() != null) {
                Block.popResource(level, pos, new ItemStack(current.shardItem()));
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(RUNE).active() || random.nextInt(4) != 0) {
            return;
        }
        Direction facing = state.getValue(FACING);
        double x = pos.getX() + 0.5 + (statueType.wallMounted ? -facing.getStepX() * 0.18 : 0) + (random.nextDouble() - 0.5) * 0.7;
        double y = pos.getY() + 0.25 + random.nextDouble() * Math.max(0.5, statueType.height - 0.35);
        double z = pos.getZ() + 0.5 + (statueType.wallMounted ? -facing.getStepZ() * 0.18 : 0) + (random.nextDouble() - 0.5) * 0.7;
        level.addParticle(ParticleTypes.END_ROD, x, y, z, 0, 0.015, 0);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(statueType.tooltipKey()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("block.tfascension.statue.inlay_hint",
                statueType.baseRadius, statueType.inlaidRadius).withStyle(ChatFormatting.GRAY));
    }
}
