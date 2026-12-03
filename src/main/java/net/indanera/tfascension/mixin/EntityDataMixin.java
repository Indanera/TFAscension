package net.indanera.tfascension.mixin;

import net.indanera.tfascension.entity.AscensionEntityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class EntityDataMixin implements AscensionEntityData {
    @Unique private CompoundTag tfascension$data = new CompoundTag();

    @Override
    public CompoundTag tfascension$data() {
        return tfascension$data;
    }

    @Inject(method = "saveWithoutId", at = @At("RETURN"))
    private void tfascension$save(ValueOutput tag, CallbackInfo ci) {
        if (!tfascension$data.isEmpty()) {
            tag.store("TFAscensionData", CompoundTag.CODEC, tfascension$data);
        }
    }

    @Inject(method = "load", at = @At("RETURN"))
    private void tfascension$load(ValueInput tag, CallbackInfo ci) {
        tfascension$data = tag.read("TFAscensionData", CompoundTag.CODEC)
                .or(() -> tag.read("NeoForgeData", CompoundTag.CODEC)).orElseGet(CompoundTag::new);
    }
}
