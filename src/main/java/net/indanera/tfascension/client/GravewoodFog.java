package net.indanera.tfascension.client;

import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FogType;

public final class GravewoodFog {
    private static final ResourceKey<Biome> SPOOKY_FOREST =
            ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("twilightforest", "spooky_forest"));
    private static final float FAR_SCALE = .55f, NEAR_SCALE = .2f;
    private static final float ASH_PROBABILITY = .006f;
    private static final double ADDITIONS_CHANCE = .0111;
    private static float strength, prevStrength;

    private GravewoodFog() {}

    static void tick(Minecraft mc) {
        prevStrength = strength;
        if (mc.level == null || mc.player == null || mc.isPaused()) {
            return;
        }
        boolean inside = mc.level.getBiome(mc.player.blockPosition()).is(SPOOKY_FOREST);
        strength = Mth.clamp(strength + (inside ? .01f : -.02f), 0, 1);
        ambience(mc, inside);
    }

    private static void ambience(Minecraft mc, boolean inside) {
        var level = mc.level;
        RandomSource random = level.getRandom();
        if (inside && random.nextDouble() < ADDITIONS_CHANCE) {
            mc.getSoundManager().play(SimpleSoundInstance.forAmbientAddition(ModSounds.GRAVEWOOD_ADDITIONS));
        }
        if (strength <= 0) {
            return;
        }
        BlockPos center = mc.player.blockPosition();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 667; i++) {
            for (int r : RANGES) {
                pos.set(center.getX() + random.nextInt(r) - random.nextInt(r),
                        center.getY() + random.nextInt(r) - random.nextInt(r),
                        center.getZ() + random.nextInt(r) - random.nextInt(r));
                if (random.nextFloat() > ASH_PROBABILITY || level.getBlockState(pos).isCollisionShapeFullBlock(level, pos)
                        || !level.getBiome(pos).is(SPOOKY_FOREST)) {
                    continue;
                }
                level.addParticle(ParticleTypes.WHITE_ASH, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(),
                        pos.getZ() + random.nextDouble(), 0, 0, 0);
            }
        }
    }

    private static final int[] RANGES = {16, 32};

    public static void fog(FogData fog, FogType type, float partialTick) {
        float k = Mth.lerp(partialTick, prevStrength, strength);
        if (k <= 0 || type != FogType.ATMOSPHERIC) {
            return;
        }
        k = k * k * (3 - 2 * k);
        float far = Mth.lerp(k, 1, FAR_SCALE), near = Mth.lerp(k, 1, NEAR_SCALE);
        fog.renderDistanceEnd *= far;
        fog.renderDistanceStart *= near;
        fog.environmentalEnd = Math.min(fog.environmentalEnd, fog.renderDistanceEnd);
        fog.environmentalStart = Math.min(fog.environmentalStart, fog.renderDistanceStart);
    }
}
