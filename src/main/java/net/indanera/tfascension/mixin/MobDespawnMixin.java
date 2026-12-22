package net.indanera.tfascension.mixin;

import net.indanera.tfascension.world.WildFaunaSpawner;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
abstract class MobDespawnMixin {
    @Inject(method = "checkDespawn", at = @At("HEAD"), cancellable = true)
    private void tfascension$despawnWildFauna(CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;
        if (WildFaunaSpawner.shouldDespawn(mob)) {
            mob.discard();
            ci.cancel();
        }
    }
}
