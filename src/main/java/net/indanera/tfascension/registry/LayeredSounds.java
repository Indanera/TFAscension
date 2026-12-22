package net.indanera.tfascension.registry;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

public final class LayeredSounds {
    public static void playAt(ServerLevel level, double x, double y, double z, Holder<SoundEvent> sound,
                              SoundSource source, float volume, float pitch) {
        Holder<SoundEvent> layer = ModSounds.layerOf(sound);
        if (layer != null) {
            level.playSeededSound(null, x, y, z, layer, source, volume, pitch, level.getRandom().nextLong());
        }
    }

    public static void playAt(ServerLevel level, Entity entity, Holder<SoundEvent> sound,
                              SoundSource source, float volume, float pitch) {
        Holder<SoundEvent> layer = ModSounds.layerOf(sound);
        if (layer != null) {
            level.playSeededSound(null, entity, layer, source, volume, pitch, level.getRandom().nextLong());
        }
    }

    private LayeredSounds() {}
}
