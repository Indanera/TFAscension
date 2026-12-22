package net.indanera.tfascension.world.feature;

import com.mojang.serialization.Codec;
import net.indanera.tfascension.block.GravestoneBlock;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class LoneGraveFeature extends GravewoodFeature {
    public LoneGraveFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource random = ctx.random();
        Direction facing = randomHorizontal(random);
        Direction side = facing.getClockWise();
        int plots = random.nextInt(4) == 0 ? 2 + random.nextInt(2) : 1;
        boolean any = false;
        for (int i = 0; i < plots; i++) {
            BlockPos base = surface(level, ctx.origin().relative(side, i * 2));
            if (base != null) {
                any |= placeGrave(level, base, facing, random, .55f);
            }
        }
        return any;
    }

    static boolean placeGrave(WorldGenLevel level, BlockPos base, Direction facing, RandomSource random, float awaitingChance) {
        BlockPos m1 = base.relative(facing), m2 = base.relative(facing, 2);
        if (!isSoil(level.getBlockState(m1.below())) || !isSoil(level.getBlockState(m2.below()))
                || !isClear(level.getBlockState(m1)) || !isClear(level.getBlockState(m2))) {
            return false;
        }
        GravestoneBlock.Soul soul = random.nextFloat() < awaitingChance ? GravestoneBlock.Soul.AWAITING : GravestoneBlock.Soul.NONE;
        level.setBlock(base, ModBlocks.GRAVESTONE.get().defaultBlockState()
                .setValue(GravestoneBlock.FACING, facing).setValue(GravestoneBlock.SOUL, soul), 2);
        level.setBlock(m1.below(), graveEarth(random), 2);
        level.setBlock(m2.below(), graveEarth(random), 2);
        level.setBlock(m1, Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(m2, Blocks.AIR.defaultBlockState(), 2);
        BlockPos offering = random.nextBoolean() ? m1 : m2;
        int roll = random.nextInt(10);
        if (roll < 3) {
            placeCandles(level, offering, random);
        } else if (roll < 4) {
            level.setBlock(offering, Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, random.nextInt(16)), 2);
        } else if (roll < 6) {
            level.setBlock(offering, ModBlocks.GHOSTCAP.get().defaultBlockState(), 2);
        }
        return true;
    }
}
