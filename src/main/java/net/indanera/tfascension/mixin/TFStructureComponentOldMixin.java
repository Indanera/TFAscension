package net.indanera.tfascension.mixin;

import java.util.List;
import net.indanera.tfascension.castle.DungeonLayout;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import twilightforest.world.components.structures.TFStructureComponentOld;

@Mixin(TFStructureComponentOld.class)
public abstract class TFStructureComponentOldMixin {
    @Inject(method = "findIntersectingExcluding", at = @At("HEAD"), cancellable = true)
    private static void tfascension$castleReach(List<StructurePiece> list, BoundingBox toCheck, StructurePiece exclude,
                                                CallbackInfoReturnable<StructurePiece> cir) {
        if (DungeonLayout.outsideReach(toCheck)) {
            cir.setReturnValue(exclude != null ? exclude : list.isEmpty() ? null : list.get(0));
        }
    }
}
