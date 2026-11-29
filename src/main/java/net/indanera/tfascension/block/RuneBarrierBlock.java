package net.indanera.tfascension.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

public class RuneBarrierBlock extends HalfTransparentBlock {
    public static final int LIFETIME = 160;

    public RuneBarrierBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.removeBlock(pos, false);
    }

    @Override
    protected MapCodec<? extends HalfTransparentBlock> codec() {
        return simpleCodec(RuneBarrierBlock::new);
    }
}
