package net.indanera.tfascension.mixin;

import java.util.List;
import net.indanera.tfascension.castle.DungeonLayout;
import net.indanera.tfascension.castle.PieceListAccess;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StructurePiecesBuilder.class)
public abstract class StructurePiecesBuilderMixin implements PieceListAccess {
    @Shadow @Final private List<StructurePiece> pieces;

    @Override
    public List<StructurePiece> tfascension$pieces() {
        return pieces;
    }

    @Inject(method = "findCollisionPiece", at = @At("HEAD"), cancellable = true)
    private void tfascension$castleReach(BoundingBox box, CallbackInfoReturnable<StructurePiece> cir) {
        if (!pieces.isEmpty() && DungeonLayout.outsideReach(box)) {
            cir.setReturnValue(pieces.get(0));
        }
    }
}
