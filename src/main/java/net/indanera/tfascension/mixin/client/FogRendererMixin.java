package net.indanera.tfascension.mixin.client;

import net.indanera.tfascension.client.GravewoodFog;
import net.indanera.tfascension.client.TelescopeClient;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void tfascension$adjustFog(Camera camera, FogRenderer.FogMode mode, float farPlane, boolean thick,
                                              float partialTick, CallbackInfo ci) {
        if (!GravewoodFog.fog(mode, partialTick)) {
            TelescopeClient.fog(mode, partialTick);
        }
    }
}
