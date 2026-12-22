package net.indanera.tfascension.mixin;

import net.indanera.tfascension.castle.CastlePlacer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.world.components.structures.type.FinalCastleStructure;

@Mixin(Structure.class)
public abstract class FinalCastleAfterPlaceMixin {
    @Inject(method = "afterPlace", at = @At("TAIL"))
    private void tfascension$pruneCastleAfterPlace(WorldGenLevel level, StructureManager structureManager,
                                                   ChunkGenerator chunkGenerator, RandomSource random,
                                                   BoundingBox chunkBox, ChunkPos chunkPos,
                                                   PiecesContainer pieces, CallbackInfo ci) {
        if ((Object) this instanceof FinalCastleStructure) {
            CastlePlacer.pruneInvalidPropsInBox(level, pieces.calculateBoundingBox(), chunkBox);
        }
    }
}
