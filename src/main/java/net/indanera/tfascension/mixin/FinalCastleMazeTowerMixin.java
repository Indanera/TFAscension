package net.indanera.tfascension.mixin;

import net.indanera.tfascension.castle.CastlePlacer;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.util.RotationUtil;
import twilightforest.world.components.structures.finalcastle.FinalCastleBellTower21Component;
import twilightforest.world.components.structures.finalcastle.FinalCastleEntranceBottomTowerComponent;
import twilightforest.world.components.structures.finalcastle.FinalCastleEntranceSideTowerComponent;
import twilightforest.world.components.structures.finalcastle.FinalCastleEntranceTowerComponent;
import twilightforest.world.components.structures.finalcastle.FinalCastleMazeTower13Component;
import twilightforest.world.components.structures.lichtower.TowerWingComponent;

@Mixin(FinalCastleMazeTower13Component.class)
public abstract class FinalCastleMazeTowerMixin extends TowerWingComponent {
    protected FinalCastleMazeTowerMixin(StructurePieceType type, CompoundTag nbt) {
        super(type, nbt);
    }

    @Shadow
    protected abstract boolean hasAccessibleRoof();

    @Shadow
    private void addStairsDown(WorldGenLevel level, BoundingBox sbb, Rotation rotation, int y) {
        throw new AssertionError();
    }

    @Inject(method = "addFloors", at = @At("TAIL"))
    private void tfascension$ensureRoofAccess(WorldGenLevel level, BoundingBox sbb, CallbackInfo ci) {
        Object self = this;
        if (!(self.getClass() == FinalCastleMazeTower13Component.class
                || self instanceof FinalCastleEntranceTowerComponent
                || self instanceof FinalCastleEntranceSideTowerComponent)) {
            return;
        }
        if (this.hasAccessibleRoof()) {
            return;
        }
        int roofY = this.height - 1;
        int totalFloors = roofY / 8;
        int existingFloors = this.highestOpening / 8 + 1;
        if (totalFloors < 1 || roofY < 8) {
            return;
        }
        Rotation rot = Rotation.CLOCKWISE_90;
        for (int k = 1; k < existingFloors; k++) {
            rot = rot.getRotated(Rotation.CLOCKWISE_180);
        }
        for (int i = existingFloors; i < totalFloors; i++) {
            this.generateBox(level, sbb, 1, i * 8, 1, 11, i * 8, 11, this.deco.blockState, this.deco.blockState, false);
            rot = rot.getRotated(Rotation.CLOCKWISE_180);
            this.addStairsDown(level, sbb, rot, i * 8);
        }
        this.addStairsDown(level, sbb, RotationUtil.ROTATIONS[(totalFloors + 2) & 3], roofY);
    }

    @Inject(method = "postProcess", at = @At("TAIL"))
    private void tfascension$furnishMazeTower(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
                                              BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pos, CallbackInfo ci) {
        if ((Object) getClass() == FinalCastleMazeTower13Component.class) {
            CastlePlacer.mazeTower((FinalCastleMazeTower13Component) (Object) this, level, chunkBox, random);
        } else if ((Object) this instanceof FinalCastleBellTower21Component bellTower) {
            CastlePlacer.bellTower(bellTower, level, chunkBox, random);
        } else if ((Object) this instanceof FinalCastleEntranceTowerComponent
                || (Object) this instanceof FinalCastleEntranceSideTowerComponent
                || (Object) this instanceof FinalCastleEntranceBottomTowerComponent) {
            CastlePlacer.entranceTower((FinalCastleMazeTower13Component) (Object) this, level, chunkBox, random);
        }
    }

    @Inject(method = "makeDoorOpening", at = @At("TAIL"))
    private void tfascension$markDoor(WorldGenLevel level, int x, int y, int z, BoundingBox bounds, CallbackInfo ci) {
        var tower = (FinalCastleMazeTower13Component) (Object) this;
        if (tower.color == null) return;
        var inv = (StructurePieceInvoker) this;
        boolean sideWall = x == 0 || x == tower.getBoundingBox().getXSpan() - 1;
        for (int side : new int[]{-2, 2}) {
            int px = sideWall ? x : x + side;
            int pz = sideWall ? z + side : z;
            inv.tfascension$placeBlock(level, tower.color, px, y + 1, pz, bounds);
            inv.tfascension$placeBlock(level, ModBlocks.DAWN_LAMP.get().defaultBlockState(),
                    px, y + 2, pz, bounds);
        }
    }
}
