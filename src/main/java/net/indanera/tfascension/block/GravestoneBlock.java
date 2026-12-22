package net.indanera.tfascension.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class GravestoneBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<GravestoneBlock> CODEC = simpleCodec(GravestoneBlock::new);
    public static final EnumProperty<Soul> SOUL = EnumProperty.create("soul", Soul.class);

    private static final VoxelShape NORTH_SOUTH = Shapes.or(Block.box(2, 0, 4, 14, 2, 12), Block.box(3, 2, 6, 13, 14, 10));
    private static final VoxelShape EAST_WEST = Shapes.or(Block.box(4, 0, 2, 12, 2, 14), Block.box(6, 2, 3, 10, 14, 13));

    public GravestoneBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SOUL, Soul.NONE));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SOUL);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NORTH_SOUTH : EAST_WEST;
    }

    public static boolean isAwaiting(BlockState state) {
        return state.getBlock() instanceof GravestoneBlock && state.getValue(SOUL) == Soul.AWAITING;
    }

    public static boolean rest(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!isAwaiting(state)) {
            return false;
        }
        level.setBlock(pos, state.setValue(SOUL, Soul.RESTED), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.SOUL_ESCAPE.value(), SoundSource.BLOCKS, 1.4f, .8f);
        level.playSound(null, pos, SoundEvents.CANDLE_AMBIENT, SoundSource.BLOCKS, 1f, .7f);
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Soul soul = state.getValue(SOUL);
        if (soul == Soul.AWAITING && random.nextInt(5) == 0) {
            level.addParticle(ParticleTypes.SOUL, pos.getX() + .2 + random.nextDouble() * .6, pos.getY() + .1,
                    pos.getZ() + .2 + random.nextDouble() * .6, 0, .015, 0);
        } else if (soul == Soul.RESTED) {
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + .5, pos.getY() + 1.02, pos.getZ() + .5, 0, .004, 0);
            }
            if (random.nextInt(12) == 0) {
                level.addParticle(ParticleTypes.SMOKE, pos.getX() + .5, pos.getY() + 1.1, pos.getZ() + .5, 0, .01, 0);
            }
        }
    }

    public enum Soul implements StringRepresentable {
        NONE("none"), AWAITING("awaiting"), RESTED("rested");

        private final String name;

        Soul(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
