package net.indanera.tfascension.mixin;

import net.minecraft.world.level.levelgen.structure.StructurePiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import twilightforest.world.components.structures.finalcastle.FinalCastleDungeonExitComponent;

@Mixin(FinalCastleDungeonExitComponent.class)
public abstract class FinalCastleDungeonExitMixin {
    @ModifyArg(method = "addChildren", index = 1, at = @At(value = "INVOKE",
            target = "Ltwilightforest/world/components/structures/finalcastle/FinalCastleDungeonStepsComponent;<init>(IIIILnet/minecraft/core/Direction;)V"))
    private int tfascension$stairsX(int x) {
        return ((StructurePiece) (Object) this).getBoundingBox().minX() + 15;
    }
}
