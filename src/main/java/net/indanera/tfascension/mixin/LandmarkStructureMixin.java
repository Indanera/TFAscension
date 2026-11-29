package net.indanera.tfascension.mixin;

import net.indanera.tfascension.castle.DungeonLayout;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.world.components.structures.type.FinalCastleStructure;
import twilightforest.world.components.structures.util.LandmarkStructure;

@Mixin(LandmarkStructure.class)
public abstract class LandmarkStructureMixin {
    @Inject(method = "generateFromStartingPiece", at = @At("HEAD"))
    private void tfascension$beginLayout(StructurePiece start, Structure.GenerationContext context, StructurePiecesBuilder builder, CallbackInfo ci) {
        if ((Object) this instanceof FinalCastleStructure) {
            DungeonLayout.begin(context);
        }
    }

    @Inject(method = "generateFromStartingPiece", at = @At("RETURN"))
    private void tfascension$endLayout(StructurePiece start, Structure.GenerationContext context, StructurePiecesBuilder builder, CallbackInfo ci) {
        DungeonLayout.end();
    }
}
