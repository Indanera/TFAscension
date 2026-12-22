package net.indanera.tfascension.mixin;

import java.util.List;
import java.util.function.Predicate;
import net.indanera.tfascension.castle.CastlePlacer;
import net.indanera.tfascension.castle.DungeonLayout;
import net.indanera.tfascension.castle.PieceListAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.world.components.structures.TFStructureComponentOld;
import twilightforest.world.components.structures.finalcastle.FinalCastleDungeonExitComponent;
import twilightforest.world.components.structures.finalcastle.FinalCastleDungeonRoom31Component;

@Mixin(FinalCastleDungeonRoom31Component.class)
public abstract class FinalCastleDungeonRoomMixin {
    @Redirect(method = "addDungeonExit", at = @At(value = "INVOKE", target =
            "Ltwilightforest/world/components/structures/TFStructureComponentOld;findIntersectingExcluding(Ljava/util/List;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;Lnet/minecraft/world/level/levelgen/structure/StructurePiece;)Lnet/minecraft/world/level/levelgen/structure/StructurePiece;"))
    private StructurePiece tfascension$exitOnPlateau(List<StructurePiece> pieces, BoundingBox box, StructurePiece exclude) {
        StructurePiece hit = TFStructureComponentOld.findIntersectingExcluding(pieces, box, exclude);
        return hit == null && DungeonLayout.rejectExit(box) ? (StructurePiece) (Object) this : hit;
    }

    @WrapMethod(method = "addDungeonExit")
    private boolean tfascension$exitWithinReach(StructurePieceAccessor list, RandomSource random, Rotation rotation, Operation<Boolean> original) {
        if (!(list instanceof StructurePiecesBuilder builder) || !DungeonLayout.reachActive()) {
            return original.call(list, random, rotation);
        }
        List<StructurePiece> pieces = ((PieceListAccess) builder).tfascension$pieces();
        int before = pieces.size();
        boolean built = original.call(list, random, rotation);
        if (built) {
            List<StructurePiece> added = pieces.subList(before, pieces.size());
            if (added.stream().anyMatch(p -> DungeonLayout.outsideReach(p.getBoundingBox()))) {
                added.clear();
                return false;
            }
        }
        return built;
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
        } else if ((Object) this instanceof FinalCastleDungeonExitComponent) {
            CastlePlacer.dungeonExit((StructurePiece) (Object) this, level, chunkBox, random);
        } else {
            CastlePlacer.pruneInvalidPropsInBox(level, ((StructurePiece) (Object) this).getBoundingBox(), chunkBox);
        }
    }
}
