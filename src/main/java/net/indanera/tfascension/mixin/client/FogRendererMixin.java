package net.indanera.tfascension.mixin.client;

import net.indanera.tfascension.client.GravewoodFog;
import net.indanera.tfascension.client.TelescopeClient;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
    @Shadow
    private FogType getFogType(Camera camera) {
        throw new AssertionError();
    }

    @Inject(method = "setupFog", at = @At("RETURN"))
    private void tfascension$adjustFog(Camera camera, int renderDistance, DeltaTracker deltaTracker, float darkenWorldAmount,
                                       ClientLevel level, CallbackInfoReturnable<FogData> cir) {
        FogType type = getFogType(camera);
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        GravewoodFog.fog(cir.getReturnValue(), type, partialTick);
        TelescopeClient.fog(cir.getReturnValue(), type, partialTick);
    }
}
