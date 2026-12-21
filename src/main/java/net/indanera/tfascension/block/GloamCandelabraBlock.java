package net.indanera.tfascension.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class GloamCandelabraBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 16, 14);

    public GloamCandelabraBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(2) == 0) {
            int pick = random.nextInt(3);
            double ox = pick == 0 ? 0.18 : (pick == 1 ? 0.50 : 0.82);
            double oy = pick == 1 ? 1.18 : 1.08;
            level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + ox, pos.getY() + oy, pos.getZ() + 0.5, 0, 0.01, 0);
            if (random.nextInt(4) == 0) {
                level.addParticle(ParticleTypes.SMOKE, pos.getX() + ox, pos.getY() + oy + 0.05, pos.getZ() + 0.5, 0, 0.015, 0);
            }
        }
    }
}
