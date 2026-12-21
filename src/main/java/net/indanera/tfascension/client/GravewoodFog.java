package net.indanera.tfascension.client;

import net.indanera.tfascension.TFAscension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = TFAscension.MOD_ID, value = Dist.CLIENT)
public final class GravewoodFog {
    private static final ResourceKey<Biome> SPOOKY_FOREST =
            ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("twilightforest", "spooky_forest"));
    private static final float FAR_SCALE = .55f, NEAR_SCALE = .2f;
    private static float strength, prevStrength;

    private GravewoodFog() {}

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        prevStrength = strength;
        if (mc.level == null || mc.player == null || mc.isPaused()) {
            return;
        }
        boolean inside = mc.level.getBiome(mc.player.blockPosition()).is(SPOOKY_FOREST);
        strength = Mth.clamp(strength + (inside ? .01f : -.02f), 0, 1);
    }

    @SubscribeEvent
    static void fog(ViewportEvent.RenderFog event) {
        float k = Mth.lerp((float) event.getPartialTick(), prevStrength, strength);
        if (k <= 0 || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) {
            return;
        }
        k = k * k * (3 - 2 * k);
        event.setFarPlaneDistance(event.getFarPlaneDistance() * Mth.lerp(k, 1, FAR_SCALE));
        event.setNearPlaneDistance(event.getNearPlaneDistance() * Mth.lerp(k, 1, NEAR_SCALE));
        event.setCanceled(true);
    }
}
