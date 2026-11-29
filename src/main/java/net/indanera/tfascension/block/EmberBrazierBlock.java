package net.indanera.tfascension.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class EmberBrazierBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 12, 14);
    public static final BooleanProperty GLOWING = BooleanProperty.create("glowing");

    public EmberBrazierBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(GLOWING, false));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && !state.getValue(GLOWING)) {
            server.setBlockAndUpdate(pos, state.setValue(GLOWING, true));
            server.scheduleTick(pos, this, 30);
            server.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, .55f, 1.35f);
            server.playSound(null, pos, SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, .65f, 1.15f);
            for (int wing = -5; wing <= 5; wing++) {
                double span = Math.abs(wing) / 5.0;
                server.sendParticles(ParticleTypes.FLAME, pos.getX() + .5 + wing * .12,
                        pos.getY() + .82 + span * span * .38, pos.getZ() + .5 + span * .18, 0, wing * .012, .11, .01, 1);
            }
            for (int tail = 0; tail < 5; tail++) {
                server.sendParticles(ParticleTypes.SMALL_FLAME, pos.getX() + .5, pos.getY() + .80 - tail * .03,
                        pos.getZ() + .34 + tail * .12, 0, 0, .09, 0, 1);
            }
            server.sendParticles(ParticleTypes.LAVA, pos.getX() + .5, pos.getY() + 1.05, pos.getZ() + .5, 8, .22, .16, .22, 0);
            for (Player near : server.getEntitiesOfClass(Player.class, new AABB(pos).inflate(6))) {
                near.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 240, 0, false, false));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(GLOWING)) {
            level.addParticle(ParticleTypes.FLAME,
                    pos.getX() + .5 + (random.nextDouble() - .5) * .35,
                    pos.getY() + .82,
                    pos.getZ() + .5 + (random.nextDouble() - .5) * .35,
                    0, .06, 0);
            if (random.nextInt(2) == 0) {
                level.addParticle(ParticleTypes.LAVA, pos.getX() + .5, pos.getY() + .85, pos.getZ() + .5, 0, .05, 0);
            }
        } else if (random.nextInt(5) == 0) {
            level.addParticle(ParticleTypes.SMALL_FLAME,
                    pos.getX() + .5 + (random.nextDouble() - .5) * .32,
                    pos.getY() + .65,
                    pos.getZ() + .5 + (random.nextDouble() - .5) * .32,
                    0, .02, 0);
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.SMOKE, pos.getX() + .5, pos.getY() + .72, pos.getZ() + .5, 0, .025, 0);
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlockAndUpdate(pos, state.setValue(GLOWING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(GLOWING);
    }
}
