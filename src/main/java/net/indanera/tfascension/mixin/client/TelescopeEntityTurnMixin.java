package net.indanera.tfascension.mixin.client;

import net.indanera.tfascension.client.TelescopeClient;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
abstract class TelescopeEntityTurnMixin {
    @ModifyVariable(method = "turn(DD)V", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private double tfascension$scaleTurnY(double yRot) {
        if ((Object) this == Minecraft.getInstance().player) {
            return yRot * TelescopeClient.turnSensitivityScale();
        }
        return yRot;
    }

    @ModifyVariable(method = "turn(DD)V", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private double tfascension$scaleTurnX(double xRot) {
        if ((Object) this == Minecraft.getInstance().player) {
            return xRot * TelescopeClient.turnSensitivityScale();
        }
        return xRot;
    }
}
