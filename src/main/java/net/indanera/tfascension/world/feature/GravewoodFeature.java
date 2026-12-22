package net.indanera.tfascension.world.feature;

import com.mojang.serialization.Codec;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

abstract class GravewoodFeature extends Feature<NoneFeatureConfiguration> {
    GravewoodFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    static boolean isSoil(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.MOSS_BLOCK);
    }

    static boolean isClear(BlockState state) {
        return state.isAir() || state.canBeReplaced() || state.is(BlockTags.FLOWERS) || state.is(BlockTags.REPLACEABLE);
    }

    @Nullable
    static BlockPos surface(WorldGenLevel level, int x, int z) {
        BlockPos top = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, new BlockPos(x, 0, z));
        if (!isSoil(level.getBlockState(top.below())) || !isClear(level.getBlockState(top))) {
            return null;
        }
        return top;
    }

    @Nullable
    static BlockPos surface(WorldGenLevel level, BlockPos near) {
        return surface(level, near.getX(), near.getZ());
    }

    static Direction randomHorizontal(RandomSource random) {
        return Direction.Plane.HORIZONTAL.getRandomDirection(random);
    }

    static BlockState graveEarth(RandomSource random) {
        return switch (random.nextInt(4)) {
            case 0 -> Blocks.PODZOL.defaultBlockState();
            case 1 -> Blocks.ROOTED_DIRT.defaultBlockState();
            default -> Blocks.COARSE_DIRT.defaultBlockState();
        };
    }

    static boolean placeCandles(WorldGenLevel level, BlockPos pos, RandomSource random) {
        BlockPos below = pos.below();
        if (!isClear(level.getBlockState(pos)) || !level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
            return false;
        }
        level.setBlock(pos, litCandles(random), 2);
        return true;
    }

    static BlockState litCandles(RandomSource random) {
        BlockState candle = switch (random.nextInt(4)) {
            case 0 -> Blocks.WHITE_CANDLE.defaultBlockState();
            case 1 -> Blocks.LIGHT_GRAY_CANDLE.defaultBlockState();
            case 2 -> Blocks.BLACK_CANDLE.defaultBlockState();
            default -> Blocks.CANDLE.defaultBlockState();
        };
        return candle.setValue(CandleBlock.CANDLES, 1 + random.nextInt(4)).setValue(CandleBlock.LIT, true);
    }
}
