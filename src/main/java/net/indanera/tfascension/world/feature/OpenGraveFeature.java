package net.indanera.tfascension.world.feature;

import com.mojang.serialization.Codec;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.GravestoneBlock;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

public class OpenGraveFeature extends GravewoodFeature {
    public static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE, TFAscension.id("chests/gravewood/open_grave"));

    public OpenGraveFeature(Codec<NoneFeatureConfiguration> codec) {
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
        Direction side = dir.getClockWise();
        BlockPos head = base.relative(dir.getOpposite());
        for (int k = -1; k <= 2; k++) {
            for (int s = 0; s <= 1; s++) {
                BlockPos p = base.relative(dir, k).relative(side, s);
                if (!isSoil(level.getBlockState(p.below())) || !isClear(level.getBlockState(p))
                        || !level.getBlockState(p.below(3)).isSolid()) {
                    return false;
                }
            }
        }
        for (int k = 0; k <= 2; k++) {
            BlockPos cell = base.relative(dir, k);
            level.setBlock(cell, Blocks.AIR.defaultBlockState(), 2);
            level.setBlock(cell.below(), Blocks.AIR.defaultBlockState(), 2);
            level.setBlock(cell.below(2), Blocks.AIR.defaultBlockState(), 2);
            level.setBlock(cell.below(3), Blocks.COARSE_DIRT.defaultBlockState(), 2);
            BlockPos heap = cell.relative(side);
            if (random.nextInt(3) > 0) {
                level.setBlock(heap, graveEarth(random), 2);
            }
        }
        BlockPos coffin = base.relative(dir, 2).below(2);
        level.setBlock(coffin, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, dir.getOpposite()), 2);
        RandomizableContainer.setBlockEntityLootTable(level, random, coffin, LOOT);
        if (random.nextBoolean()) {
            level.setBlock(base.below(2), Blocks.SKELETON_SKULL.defaultBlockState()
                    .setValue(SkullBlock.ROTATION, random.nextInt(16)), 2);
        }
        level.setBlock(head, ModBlocks.GRAVESTONE.get().defaultBlockState().setValue(GravestoneBlock.FACING, dir), 2);
        if (random.nextInt(3) == 0) {
            placeCandles(level, head.relative(side.getOpposite()), random);
        }
        return true;
    }
}
