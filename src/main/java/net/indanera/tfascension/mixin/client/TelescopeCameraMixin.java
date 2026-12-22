package net.indanera.tfascension.mixin.client;

import net.indanera.tfascension.client.TelescopeClient;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class TelescopeCameraMixin {
    @Shadow
    public abstract Vector3fc forwardVector();

    @Shadow
    public abstract boolean isDetached();

    @Shadow
    protected abstract void setPosition(Vec3 pos);

    @Inject(method = "alignWithEntity", at = @At("RETURN"))
    private void tfascension$anchorMountedTelescope(float partialTicks, CallbackInfo ci) {
        if (!this.isDetached() && TelescopeClient.isMounted()) {
            Vec3 pos = TelescopeClient.mountedCameraPosition(this.forwardVector());
            if (pos != null) {
                this.setPosition(pos);
            }
        }
    }
}
