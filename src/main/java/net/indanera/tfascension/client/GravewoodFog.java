package net.indanera.tfascension.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;

public final class GravewoodFog {
    private static final ResourceKey<Biome> SPOOKY_FOREST =
            ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("twilightforest", "spooky_forest"));
    private static final float FAR_SCALE = .55f, NEAR_SCALE = .2f;
    private static float strength, prevStrength;

    private GravewoodFog() {}

    static void tick(Minecraft mc) {
        prevStrength = strength;
        if (mc.level == null || mc.player == null || mc.isPaused()) {
            return;
        }
        boolean inside = mc.level.getBiome(mc.player.blockPosition()).is(SPOOKY_FOREST);
        strength = Mth.clamp(strength + (inside ? .01f : -.02f), 0, 1);
    }

    public static boolean fog(FogRenderer.FogMode mode, float partialTick) {
        float k = Mth.lerp(partialTick, prevStrength, strength);
        if (k <= 0 || mode != FogRenderer.FogMode.FOG_TERRAIN) {
            return false;
        }
        k = k * k * (3 - 2 * k);
        RenderSystem.setShaderFogEnd(RenderSystem.getShaderFogEnd() * Mth.lerp(k, 1, FAR_SCALE));
        RenderSystem.setShaderFogStart(RenderSystem.getShaderFogStart() * Mth.lerp(k, 1, NEAR_SCALE));
        return true;
    }
}
