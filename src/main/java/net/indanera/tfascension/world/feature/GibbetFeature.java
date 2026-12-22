package net.indanera.tfascension.world.feature;

import com.mojang.serialization.Codec;
import net.indanera.tfascension.block.SoulCageBlock;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import twilightforest.init.TFBlocks;

public class GibbetFeature extends GravewoodFeature {
    public GibbetFeature(Codec<NoneFeatureConfiguration> codec) {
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
        Direction dir = randomHorizontal(random);
        int height = 4 + random.nextInt(2);
        BlockPos hang = base.relative(dir, 2);
        for (int y = 0; y <= height; y++) {
            if (!isClear(level.getBlockState(base.above(y))) || !isClear(level.getBlockState(hang.above(y)))
                    || !isClear(level.getBlockState(base.relative(dir).above(y)))) {
                return false;
            }
        }
        if (surface(level, hang) == null) {
            return false;
        }
        BlockState log = TFBlocks.DARK_LOG.get().defaultBlockState();
        for (int y = 0; y < height; y++) {
            level.setBlock(base.above(y), log.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), 2);
        }
        BlockPos beam = base.above(height);
        level.setBlock(beam, log.setValue(RotatedPillarBlock.AXIS, dir.getAxis()), 2);
        level.setBlock(beam.relative(dir), log.setValue(RotatedPillarBlock.AXIS, dir.getAxis()), 2);
        level.setBlock(beam.relative(dir, 2), log.setValue(RotatedPillarBlock.AXIS, dir.getAxis()), 2);
        if (random.nextBoolean()) {
            level.setBlock(beam.relative(dir).below(), Blocks.COBWEB.defaultBlockState(), 2);
        }
        BlockPos chain = beam.relative(dir, 2).below();
        int links = 1 + random.nextInt(2);
        for (int i = 0; i < links; i++) {
            level.setBlock(chain.below(i), Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y), 2);
        }
        BlockPos hanging = chain.below(links);
        if (random.nextInt(3) > 0) {
            level.setBlock(hanging, ModBlocks.SOUL_CAGE.get().defaultBlockState().setValue(SoulCageBlock.HANGING, true), 2);
        } else {
            level.setBlock(hanging, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), 2);
        }
        BlockPos ground = surface(level, hang);
        if (ground != null && ground.getY() < hanging.getY()) {
            level.setBlock(ground, ModBlocks.BONE_PILE.get().defaultBlockState(), 2);
        }
        return true;
    }
}
