package net.indanera.tfascension.mixin.client;

import net.indanera.tfascension.client.TelescopeClient;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class TelescopeGuiMixin {
    @Inject(method = "renderCameraOverlays", at = @At("TAIL"))
    private void tfascension$renderTelescope(GuiGraphics gui, DeltaTracker deltaTracker, CallbackInfo ci) {
        TelescopeClient.renderHudLayer(gui, deltaTracker);
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void tfascension$hideCrosshair(GuiGraphics gui, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (TelescopeClient.isMounted()) {
            ci.cancel();
        }
    }
}
