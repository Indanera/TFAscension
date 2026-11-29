package net.indanera.tfascension.mixin;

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
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.world.components.structures.finalcastle.FinalCastleDungeonEntranceComponent;

@Mixin(FinalCastleDungeonEntranceComponent.class)
public abstract class FinalCastleDungeonEntranceMixin {
    @Inject(method = "addChildren", at = @At("TAIL"))
    private void tfascension$ensureExit(StructurePiece parent, StructurePieceAccessor list, RandomSource random, CallbackInfo ci) {
        if (list instanceof StructurePiecesBuilder builder) {
            DungeonLayout.ensureExit((FinalCastleDungeonEntranceComponent) (Object) this, builder, random);
        }
    }

    @Inject(method = "postProcess", at = @At("TAIL"))
    private void tfascension$fallbackForge(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
                                           BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pos, CallbackInfo ci) {
        CastlePlacer.dungeonEntrance((StructurePiece) (Object) this, level, manager, chunkBox, random);
    }
}
