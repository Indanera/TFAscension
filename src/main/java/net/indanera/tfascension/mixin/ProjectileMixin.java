package net.indanera.tfascension.mixin;

import net.indanera.tfascension.entity.CastleAlliance;
import net.indanera.tfascension.item.GearEffects;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Projectile.class)
abstract class ProjectileMixin {
    @Inject(method = "hitTargetOrDeflectSelf", at = @At("HEAD"), cancellable = true)
    private void tfascension$onImpact(HitResult result, CallbackInfoReturnable<ProjectileDeflection> ci) {
        Projectile projectile = (Projectile) (Object) this;
        if (result instanceof EntityHitResult hit && CastleAlliance.isMember(projectile.getOwner())
                && CastleAlliance.isMember(hit.getEntity())) {
            ci.setReturnValue(ProjectileDeflection.NONE);
            return;
        }
        GearEffects.arrowImpact(projectile, result);
    }
}
