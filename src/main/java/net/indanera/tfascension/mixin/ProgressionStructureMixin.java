package net.indanera.tfascension.mixin;

import net.indanera.tfascension.castle.CastleSpawns;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStackTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import twilightforest.world.components.structures.type.FinalCastleStructure;
import twilightforest.world.components.structures.util.ProgressionStructure;

@Mixin(ProgressionStructure.class)
public abstract class ProgressionStructureMixin {
    @Inject(method = "createHintBook", at = @At("HEAD"), cancellable = true)
    private void tfascension$castleHintBook(RegistryAccess registries, CallbackInfoReturnable<ItemStackTemplate> cir) {
        if ((Object) this instanceof FinalCastleStructure) {
            cir.setReturnValue(CastleSpawns.hintBook());
        }
    }
}
