package net.indanera.tfascension.mixin.client;

import net.indanera.tfascension.client.TelescopeClient;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class TelescopeCameraMixin {
    @Shadow
    public abstract Vector3f getLookVector();

    @Shadow
    protected abstract void setPosition(Vec3 pos);

    @Inject(method = "setup", at = @At("RETURN"))
    private void tfascension$anchorMountedTelescope(BlockGetter level, Entity entity, boolean detached,
                                                    boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        if (!detached && TelescopeClient.isMounted()) {
            Vec3 pos = TelescopeClient.mountedCameraPosition(this.getLookVector());
            if (pos != null) {
                this.setPosition(pos);
            }
        }
    }
}
