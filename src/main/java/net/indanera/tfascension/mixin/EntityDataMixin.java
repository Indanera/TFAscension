package net.indanera.tfascension.mixin;

import net.indanera.tfascension.entity.AscensionEntityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class EntityDataMixin implements AscensionEntityData {
    @Unique private CompoundTag tfascension$data = new CompoundTag();

    @Override
    public CompoundTag tfascension$data() {
        return tfascension$data;
    }

    @Inject(method = "saveWithoutId", at = @At("RETURN"))
    private void tfascension$save(CompoundTag tag, CallbackInfoReturnable<CompoundTag> ci) {
        if (!tfascension$data.isEmpty()) {
            tag.put("TFAscensionData", tfascension$data.copy());
        }
    }

    @Inject(method = "load", at = @At("RETURN"))
    private void tfascension$load(CompoundTag tag, CallbackInfo ci) {
        tfascension$data = tag.getCompound(tag.contains("TFAscensionData") ? "TFAscensionData" : "NeoForgeData").copy();
    }
}
