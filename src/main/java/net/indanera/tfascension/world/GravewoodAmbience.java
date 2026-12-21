package net.indanera.tfascension.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.biome.AmbientAdditionsSettings;
import net.minecraft.world.level.biome.AmbientParticleSettings;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

public record GravewoodAmbience(HolderSet<Biome> biomes, ParticleOptions particle, float particleProbability,
                                Holder<SoundEvent> additionsSound, double additionsChance) implements BiomeModifier {
    public static final MapCodec<GravewoodAmbience> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(GravewoodAmbience::biomes),
            ParticleTypes.CODEC.fieldOf("particle").forGetter(GravewoodAmbience::particle),
            Codec.FLOAT.fieldOf("particle_probability").forGetter(GravewoodAmbience::particleProbability),
            SoundEvent.CODEC.fieldOf("additions_sound").forGetter(GravewoodAmbience::additionsSound),
            Codec.DOUBLE.fieldOf("additions_chance").forGetter(GravewoodAmbience::additionsChance)
    ).apply(i, GravewoodAmbience::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.MODIFY && biomes.contains(biome)) {
            builder.getSpecialEffects()
                    .ambientParticle(new AmbientParticleSettings(particle, particleProbability))
                    .ambientAdditionsSound(new AmbientAdditionsSettings(additionsSound, additionsChance));
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}
