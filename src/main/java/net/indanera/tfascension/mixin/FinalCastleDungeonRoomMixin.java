package net.indanera.tfascension.mixin;

import java.util.List;
import java.util.function.Predicate;
import net.indanera.tfascension.castle.CastlePlacer;
import net.indanera.tfascension.castle.DungeonLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.world.components.structures.TFStructureComponentOld;
import twilightforest.world.components.structures.finalcastle.FinalCastleDungeonRoom31Component;

@Mixin(FinalCastleDungeonRoom31Component.class)
public abstract class FinalCastleDungeonRoomMixin {
    @Redirect(method = "addDungeonExit", at = @At(value = "INVOKE", target =
            "Ltwilightforest/world/components/structures/TFStructureComponentOld;findIntersectingExcluding(Ljava/util/List;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;Lnet/minecraft/world/level/levelgen/structure/StructurePiece;)Lnet/minecraft/world/level/levelgen/structure/StructurePiece;"))
    private StructurePiece tfascension$exitOnPlateau(List<StructurePiece> pieces, BoundingBox box, StructurePiece exclude) {
        StructurePiece hit = TFStructureComponentOld.findIntersectingExcluding(pieces, box, exclude);
        return hit == null && DungeonLayout.rejectExit(box) ? (StructurePiece) (Object) this : hit;
    }

    @Redirect(method = "postProcess", at = @At(value = "INVOKE", target =
            "Ltwilightforest/world/components/structures/finalcastle/FinalCastleDungeonRoom31Component;isBoundingBoxOutsideBiomes(Lnet/minecraft/world/level/WorldGenLevel;Ljava/util/function/Predicate;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean tfascension$alwaysBuild(FinalCastleDungeonRoom31Component self, WorldGenLevel level, Predicate<?> biomes, BlockPos pos) {
        return false;
    }

    @Inject(method = "postProcess", at = @At("TAIL"))
    private void tfascension$soulCell(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
                                      BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pos, CallbackInfo ci) {
        if ((Object) getClass() == FinalCastleDungeonRoom31Component.class) {
            CastlePlacer.dungeonRoom((StructurePiece) (Object) this, level, chunkBox, random);
        }
    }
}
