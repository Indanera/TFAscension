package net.indanera.tfascension.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SentryFloorboardBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1.5, 16);
    public static final BooleanProperty PRESSED = BooleanProperty.create("pressed");

    public SentryFloorboardBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PRESSED, false));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(PRESSED) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return direction == Direction.UP && state.getValue(PRESSED) ? 15 : 0;
    }

    private static boolean triggersBoard(Entity entity) {
        if (entity.isSpectator() || entity.isSteppingCarefully()) {
            return false;
        }
        return entity instanceof Player || entity instanceof Enemy;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (level instanceof ServerLevel server && triggersBoard(entity) && !state.getValue(PRESSED)) {
            server.setBlockAndUpdate(pos, state.setValue(PRESSED, true));
            server.updateNeighborsAt(pos, this);
            server.updateNeighborsAt(pos.below(), this);
            server.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, .45f, 1.85f);
            server.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, .25f, 1.4f);
            if (entity instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, false, false));
            }
            for (int i = 0; i < 12; i++) {
                double a = (Math.PI * 2 * i) / 12.0;
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        pos.getX() + .5 + Math.cos(a) * .42, pos.getY() + .16, pos.getZ() + .5 + Math.sin(a) * .42,
                        0, Math.cos(a) * .05, .04, Math.sin(a) * .05, 1.0);
            }
            server.sendParticles(ParticleTypes.NOTE, pos.getX() + .5, pos.getY() + .35, pos.getZ() + .5, 1, 0, 0, 0, 0.25);
            server.scheduleTick(pos, this, 2);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        AABB surface = new AABB(pos).setMaxY(pos.getY() + .25);
        if (level.getEntitiesOfClass(LivingEntity.class, surface, SentryFloorboardBlock::triggersBoard).isEmpty()) {
            level.setBlockAndUpdate(pos, state.setValue(PRESSED, false));
            level.updateNeighborsAt(pos, this);
            level.updateNeighborsAt(pos.below(), this);
        } else {
            level.scheduleTick(pos, this, 2);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (state.getValue(PRESSED)) {
            level.updateNeighborsAt(pos, this);
            level.updateNeighborsAt(pos.below(), this);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PRESSED);
    }
}
