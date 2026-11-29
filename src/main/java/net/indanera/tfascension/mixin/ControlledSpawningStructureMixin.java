package net.indanera.tfascension.mixin;

import net.indanera.tfascension.castle.CastleSpawns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import twilightforest.world.components.structures.type.FinalCastleStructure;
import twilightforest.world.components.structures.util.ControlledSpawningStructure;
import twilightforest.world.components.structures.util.ControlledSpawns.ControlledSpawningConfig;

@Mixin(ControlledSpawningStructure.class)
public abstract class ControlledSpawningStructureMixin {
    @Inject(method = "getConfig", at = @At("HEAD"), cancellable = true)
    private void tfascension$castleGarrison(CallbackInfoReturnable<ControlledSpawningConfig> cir) {
        if ((Object) this instanceof FinalCastleStructure) {
            cir.setReturnValue(CastleSpawns.config());
        }
    }
}
