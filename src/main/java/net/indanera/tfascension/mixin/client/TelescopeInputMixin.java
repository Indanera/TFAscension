package net.indanera.tfascension.mixin.client;

import net.indanera.tfascension.client.TelescopeClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
abstract class TelescopeInputMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void tfascension$blockAttack(CallbackInfoReturnable<Boolean> cir) {
        if (TelescopeClient.isMounted()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void tfascension$blockMining(boolean leftClick, CallbackInfo ci) {
        if (leftClick && TelescopeClient.isMounted()) {
            ci.cancel();
        }
    }

    @Inject(method = "startUseItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isHandsBusy()Z"), cancellable = true)
    private void tfascension$leaveTelescope(CallbackInfo ci) {
        if (TelescopeClient.isMounted()) {
            TelescopeClient.onUseKey();
            ci.cancel();
        }
    }

    @Inject(method = "pickBlockOrEntity", at = @At("HEAD"), cancellable = true)
    private void tfascension$blockPicking(CallbackInfo ci) {
        if (TelescopeClient.isMounted()) {
            ci.cancel();
        }
    }
}
