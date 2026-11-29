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

public class MothLanternBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 16, 13);
    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    public MothLanternBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && !state.getValue(LIT)) {
            server.setBlockAndUpdate(pos, state.setValue(LIT, true));
            server.scheduleTick(pos, this, 200);
            server.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, .5f, 1.55f);
            server.playSound(null, pos, SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundSource.BLOCKS, .35f, 1.4f);
            server.sendParticles(ParticleTypes.END_ROD, pos.getX() + .5, pos.getY() + .55, pos.getZ() + .5, 14, .28, .22, .28, .03);
            server.sendParticles(ParticleTypes.GLOW, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 10, .25, .25, .25, .01);
            for (Player near : server.getEntitiesOfClass(Player.class, new AABB(pos).inflate(8))) {
                near.removeEffect(MobEffects.BLINDNESS);
                near.removeEffect(MobEffects.DARKNESS);
                near.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 140, 0, false, false));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlockAndUpdate(pos, state.setValue(LIT, false));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            double angle = level.getGameTime() * .32;
            level.addParticle(ParticleTypes.END_ROD, pos.getX() + .5 + .18 * Math.cos(angle),
                    pos.getY() + .48 + .09 * Math.sin(angle * 2), pos.getZ() + .5 + .18 * Math.sin(angle), 0, .006, 0);
            if (random.nextInt(2) == 0) {
                double outer = -angle * .65;
                level.addParticle(ParticleTypes.GLOW, pos.getX() + .5 + .42 * Math.cos(outer),
                        pos.getY() + .65 + .14 * Math.sin(outer * 2), pos.getZ() + .5 + .42 * Math.sin(outer), 0, .01, 0);
            }
        } else if (random.nextInt(10) == 0) {
            level.addParticle(ParticleTypes.GLOW, pos.getX() + .5 + (random.nextDouble() - .5) * .22,
                    pos.getY() + .42, pos.getZ() + .5 + (random.nextDouble() - .5) * .22, 0, .005, 0);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }
}
