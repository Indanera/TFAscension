package net.indanera.tfascension.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import twilightforest.init.TFBlocks;

public class CandleStumpFeature extends GravewoodFeature {
    public CandleStumpFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource random = ctx.random();
        BlockPos base = surface(level, ctx.origin());
        if (base == null) {
            return false;
        }
        int height = 1 + random.nextInt(2);
        for (int y = 0; y <= height; y++) {
            if (!isClear(level.getBlockState(base.above(y)))) {
                return false;
            }
        }
        for (int y = 0; y < height; y++) {
            level.setBlock(base.above(y), TFBlocks.CANOPY_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), 2);
        }
        level.setBlock(base.above(height), litCandles(random), 2);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos ring = surface(level, base.relative(d));
            if (ring == null || Math.abs(ring.getY() - base.getY()) > 1) {
                continue;
            }
            int roll = random.nextInt(5);
            if (roll < 2) {
                placeCandles(level, ring, random);
            } else if (roll == 2) {
                level.setBlock(ring, Blocks.COBWEB.defaultBlockState(), 2);
            } else if (roll == 3) {
                level.setBlock(ring.below(), Blocks.MOSS_BLOCK.defaultBlockState(), 2);
                level.setBlock(ring, Blocks.MOSS_CARPET.defaultBlockState(), 2);
            }
        }
        return true;
    }
}
