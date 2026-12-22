package net.indanera.tfascension.world.feature;

import com.mojang.serialization.Codec;
import net.indanera.tfascension.entity.Scarecrow;
import net.indanera.tfascension.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.HayBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class ScarecrowPatchFeature extends GravewoodFeature {
    public ScarecrowPatchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource random = ctx.random();
        BlockPos center = surface(level, ctx.origin());
        if (center == null || !isClear(level.getBlockState(center.above())) || !isClear(level.getBlockState(center.above(2)))) {
            return false;
        }
        int placed = 0;
        for (int i = 0; i < 40; i++) {
            int dx = random.nextInt(9) - 4, dz = random.nextInt(9) - 4;
            if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1 || dx * dx + dz * dz > 18) {
                continue;
            }
            BlockPos p = surface(level, center.getX() + dx, center.getZ() + dz);
            if (p == null || Math.abs(p.getY() - center.getY()) > 2) {
                continue;
            }
            if (random.nextInt(3) == 0) {
                level.setBlock(p.below(), random.nextBoolean() ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.ROOTED_DIRT.defaultBlockState(), 2);
            }
            int roll = random.nextInt(14);
            BlockState crop = roll < 7 ? Blocks.PUMPKIN.defaultBlockState()
                    : roll < 10 ? Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, randomHorizontal(random))
                    : roll < 11 ? Blocks.JACK_O_LANTERN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, randomHorizontal(random))
                    : roll < 12 ? Blocks.HAY_BLOCK.defaultBlockState().setValue(HayBlock.AXIS, randomHorizontal(random).getAxis())
                    : null;
            if (crop != null && isClear(level.getBlockState(p))) {
                level.setBlock(p, crop, 2);
                placed++;
            }
        }
        if (placed < 4) {
            return placed > 0;
        }
        level.setBlock(center.below(), Blocks.COARSE_DIRT.defaultBlockState(), 2);
        for (int y = 0; y < 3; y++) {
            level.setBlock(center.above(y), Blocks.AIR.defaultBlockState(), 2);
        }
        Scarecrow scarecrow = ModEntities.SCARECROW.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (scarecrow != null) {
            float yaw = Direction.from2DDataValue(random.nextInt(4)).toYRot();
            scarecrow.snapTo(center.getX() + .5, center.getY(), center.getZ() + .5, yaw, 0);
            scarecrow.finalizeSpawn(level, level.getCurrentDifficultyAt(center), EntitySpawnReason.STRUCTURE, null);
            scarecrow.setPost(center, yaw);
            level.addFreshEntityWithPassengers(scarecrow);
        }
        return true;
    }
}
