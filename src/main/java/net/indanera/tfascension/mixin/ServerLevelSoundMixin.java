package net.indanera.tfascension.mixin;

import net.indanera.tfascension.registry.LayeredSounds;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
abstract class ServerLevelSoundMixin {
    @Inject(method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V",
            at = @At("HEAD"))
    private void tfascension$layerAtPosition(Player player, double x, double y, double z, Holder<SoundEvent> sound,
                                             SoundSource source, float volume, float pitch, long seed, CallbackInfo ci) {
        LayeredSounds.playAt((ServerLevel) (Object) this, x, y, z, sound, source, volume, pitch);
    }

    @Inject(method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V",
            at = @At("HEAD"))
    private void tfascension$layerAtEntity(Player player, Entity entity, Holder<SoundEvent> sound,
                                           SoundSource source, float volume, float pitch, long seed, CallbackInfo ci) {
        LayeredSounds.playAt((ServerLevel) (Object) this, entity, sound, source, volume, pitch);
    }
}
