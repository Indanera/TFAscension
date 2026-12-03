package net.indanera.tfascension.mixin;

import net.indanera.tfascension.entity.CastleAlliance;
import net.indanera.tfascension.entity.DawnBlessing;
import net.indanera.tfascension.item.GearEffects;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void tfascension$blockDamage(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (CastleAlliance.isMember(entity) && CastleAlliance.isMember(source.getEntity())) {
            ci.setReturnValue(false);
        }
    }

    @Inject(method = "hurtServer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;isSleeping()Z"), cancellable = true)
    private void tfascension$consumeWard(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> ci) {
        if (GearEffects.consumeWard((LivingEntity) (Object) this)) {
            ci.setReturnValue(false);
        }
    }

    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float tfascension$reduceDamage(float amount, ServerLevel level, DamageSource source) {
        LivingEntity entity = (LivingEntity) (Object) this;
        return GearEffects.reduceDamage(entity, source, DawnBlessing.reduceDamage(entity, source, amount));
    }

    @ModifyVariable(method = "calculateFallDamage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float tfascension$reduceFallDamage(float multiplier) {
        LivingEntity entity = (LivingEntity) (Object) this;
        return GearEffects.wearing(entity, EquipmentSlot.FEET, ModItems.DAWN_BOOTS)
                ? multiplier * GearEffects.BOOTS_FALL_DAMAGE_MULTIPLIER : multiplier;
    }
}
