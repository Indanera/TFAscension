package net.indanera.tfascension.mixin.client;

import net.indanera.tfascension.client.TelescopeClient;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
abstract class TelescopeFovMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void tfascension$zoom(Camera camera, float partialTick, boolean configuredFov, CallbackInfoReturnable<Double> cir) {
        if (configuredFov) {
            cir.setReturnValue(TelescopeClient.zoomFov(cir.getReturnValue(), partialTick));
        }
    }
}
