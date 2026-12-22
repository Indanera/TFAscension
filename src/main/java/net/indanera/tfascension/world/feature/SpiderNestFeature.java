package net.indanera.tfascension.world.feature;

import com.mojang.serialization.Codec;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class SpiderNestFeature extends GravewoodFeature {
    public SpiderNestFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource random = ctx.random();
        BlockPos center = surface(level, ctx.origin());
        if (center == null) {
            return false;
        }
        int sacs = 0;
        for (int i = 0; i < 14; i++) {
            BlockPos p = surface(level, center.getX() + random.nextInt(7) - 3, center.getZ() + random.nextInt(7) - 3);
            if (p == null || Math.abs(p.getY() - center.getY()) > 2) {
                continue;
            }
            if (sacs < 3 && random.nextInt(3) == 0) {
                level.setBlock(p, ModBlocks.SPIDER_EGG_SAC.get().defaultBlockState(), 2);
                sacs++;
            } else {
                BlockPos web = p.above(random.nextInt(3));
                if (level.getBlockState(web).isAir()) {
                    level.setBlock(web, Blocks.COBWEB.defaultBlockState(), 2);
                }
            }
        }
        if (sacs == 0 && isClear(level.getBlockState(center))) {
            level.setBlock(center, ModBlocks.SPIDER_EGG_SAC.get().defaultBlockState(), 2);
        }
        return true;
    }
}
