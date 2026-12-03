package net.indanera.tfascension.mixin;

import net.indanera.tfascension.entity.CastleAlliance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
abstract class MobTargetMixin {
    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void tfascension$preventFriendlyTargeting(LivingEntity target, CallbackInfo ci) {
        if (CastleAlliance.isMember((Mob) (Object) this) && CastleAlliance.isMember(target)) {
            ci.cancel();
        }
    }
}
