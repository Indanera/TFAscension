package net.indanera.tfascension.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class StarAtlasBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(1, 0, 2, 15, 7, 14);
    public static final IntegerProperty PAGE = IntegerProperty.create("page", 0, 2);
    private static final int[][][] STARS = {
            {{-3, 0}, {-2, 3}, {0, 1}, {2, 3}, {3, 0}, {0, 4}},
            {{0, 4}, {-2, 2}, {-3, 0}, {3, 0}, {2, 2}, {0, 1}},
            {{-3, 2}, {3, 2}, {2, 0}, {-2, 0}, {0, 4}, {0, 1}}
    };

    public StarAtlasBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PAGE, 0));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            BlockState next = state.cycle(PAGE);
            int page = next.getValue(PAGE);
            server.setBlockAndUpdate(pos, next);
            server.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, .75f, 1.0f);
            server.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, .35f, 1.35f + page * 0.15f);
            int[][] constellation = STARS[page];
            for (int i = 0; i < constellation.length; i++) {
                double sx = pos.getX() + .5 + constellation[i][0] * .14;
                double sy = pos.getY() + .58 + constellation[i][1] * .12;
                double sz = pos.getZ() + .5 + ((i % 2 == 0) ? -.06 : .06);
                server.sendParticles(ParticleTypes.END_ROD, sx, sy, sz, 1, 0, 0.015, 0, 0);
                if (i + 1 < constellation.length) {
                    double nx = pos.getX() + .5 + constellation[i + 1][0] * .14;
                    double ny = pos.getY() + .58 + constellation[i + 1][1] * .12;
                    double nz = pos.getZ() + .5 + (((i + 1) % 2 == 0) ? -.06 : .06);
                    server.sendParticles(ParticleTypes.ENCHANT, (sx + nx) * .5, (sy + ny) * .5, (sz + nz) * .5, 1, .02, .02, .02, 0);
                }
            }
            if (player != null) {
                player.displayClientMessage(Component.translatable("message.tfascension.star_atlas." + page), true);
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 200, 0, false, false));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0) {
            int page = state.getValue(PAGE);
            int[][] constellation = STARS[page];
            int[] star = constellation[random.nextInt(constellation.length)];
            level.addParticle(ParticleTypes.END_ROD,
                    pos.getX() + .5 + star[0] * .12,
                    pos.getY() + .48 + star[1] * .10,
                    pos.getZ() + .5 + (random.nextDouble() - .5) * .18,
                    0, 0.012, 0);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PAGE);
    }
}
