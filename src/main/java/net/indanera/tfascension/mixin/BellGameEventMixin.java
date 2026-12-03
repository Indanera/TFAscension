package net.indanera.tfascension.mixin;

import net.indanera.tfascension.block.EchoBellBlock;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
abstract class BellGameEventMixin {
    @Inject(method = "gameEvent", at = @At("HEAD"))
    private void tfascension$echoBell(Holder<GameEvent> event, Vec3 position, GameEvent.Context context, CallbackInfo ci) {
        if (event == GameEvent.BLOCK_CHANGE) {
            EchoBellBlock.onBellEvent((ServerLevel) (Object) this, position);
        }
    }
}
