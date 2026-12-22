package net.indanera.tfascension.mixin.client;

import net.indanera.tfascension.client.TelescopeClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class TelescopeScrollMixin {
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void tfascension$zoomTelescope(long window, double xOffset, double yOffset, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (window == mc.getWindow().getWindow() && mc.getOverlay() == null && TelescopeClient.onMouseScroll(yOffset)) {
            ci.cancel();
        }
    }
}
