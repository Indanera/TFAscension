package net.indanera.tfascension.mixin.client;

import net.indanera.tfascension.client.TelescopeClient;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
abstract class TelescopeFovMixin {
    @Inject(method = "calculateFov", at = @At("TAIL"), cancellable = true)
    private void tfascension$zoom(float partialTick, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(TelescopeClient.zoomFov(cir.getReturnValue(), partialTick));
    }
}
