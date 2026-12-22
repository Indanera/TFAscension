package net.indanera.tfascension.registry;

import net.indanera.tfascension.TFAscension;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;

@EventBusSubscriber(modid = TFAscension.MOD_ID)
public final class LayeredSounds {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onSoundAtPosition(PlayLevelSoundEvent.AtPosition event) {
        Holder<SoundEvent> layer = layerFor(event);
        if (layer != null) {
            ServerLevel level = (ServerLevel) event.getLevel();
            Vec3 pos = event.getPosition();
            level.playSeededSound(null, pos.x, pos.y, pos.z, layer, event.getSource(),
                    event.getNewVolume(), event.getNewPitch(), level.getRandom().nextLong());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onSoundAtEntity(PlayLevelSoundEvent.AtEntity event) {
        Holder<SoundEvent> layer = layerFor(event);
        if (layer != null) {
            ServerLevel level = (ServerLevel) event.getLevel();
            level.playSeededSound(null, event.getEntity(), layer, event.getSource(),
                    event.getNewVolume(), event.getNewPitch(), level.getRandom().nextLong());
        }
    }

    private static Holder<SoundEvent> layerFor(PlayLevelSoundEvent event) {
        if (event.getLevel().isClientSide() || event.getSound() == null) {
            return null;
        }
        return ModSounds.layerOf(event.getSound());
    }

    private LayeredSounds() {}
}
