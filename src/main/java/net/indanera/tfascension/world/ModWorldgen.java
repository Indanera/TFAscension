package net.indanera.tfascension.world;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModSounds;
import net.indanera.tfascension.world.feature.CandleStumpFeature;
import net.indanera.tfascension.world.feature.GibbetFeature;
import net.indanera.tfascension.world.feature.LoneGraveFeature;
import net.indanera.tfascension.world.feature.OpenGraveFeature;
import net.indanera.tfascension.world.feature.ScarecrowPatchFeature;
import net.indanera.tfascension.world.feature.SpiderNestFeature;
import net.indanera.tfascension.world.structure.GravewoodPiece;
import net.indanera.tfascension.world.structure.GravewoodStructure;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.AmbientAdditionsSettings;
import net.minecraft.world.level.biome.AmbientParticleSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public final class ModWorldgen {
    public static final LoneGraveFeature LONE_GRAVE = Registry.register(BuiltInRegistries.FEATURE, TFAscension.id("lone_grave"),
            new LoneGraveFeature(NoneFeatureConfiguration.CODEC));
    public static final OpenGraveFeature OPEN_GRAVE = Registry.register(BuiltInRegistries.FEATURE, TFAscension.id("open_grave"),
            new OpenGraveFeature(NoneFeatureConfiguration.CODEC));
    public static final GibbetFeature GIBBET = Registry.register(BuiltInRegistries.FEATURE, TFAscension.id("gibbet"),
            new GibbetFeature(NoneFeatureConfiguration.CODEC));
    public static final ScarecrowPatchFeature SCARECROW_PATCH = Registry.register(BuiltInRegistries.FEATURE, TFAscension.id("scarecrow_patch"),
            new ScarecrowPatchFeature(NoneFeatureConfiguration.CODEC));
    public static final CandleStumpFeature CANDLE_STUMP = Registry.register(BuiltInRegistries.FEATURE, TFAscension.id("candle_stump"),
            new CandleStumpFeature(NoneFeatureConfiguration.CODEC));
    public static final SpiderNestFeature SPIDER_NEST = Registry.register(BuiltInRegistries.FEATURE, TFAscension.id("spider_nest"),
            new SpiderNestFeature(NoneFeatureConfiguration.CODEC));

    public static final StructureType<GravewoodStructure> GRAVEWOOD_STRUCTURE =
            Registry.register(BuiltInRegistries.STRUCTURE_TYPE, TFAscension.id("gravewood_ruin"), () -> GravewoodStructure.CODEC);
    public static final StructurePieceType GRAVEWOOD_PIECE =
            Registry.register(BuiltInRegistries.STRUCTURE_PIECE, TFAscension.id("gravewood_ruin"), (StructurePieceType.ContextlessType) GravewoodPiece::new);

    public static void register() {
        addSpawn(MobCategory.CREATURE, ModEntities.CINDER_NEWT, 12, 2, 4, "fire_swamp");
        addSpawn(MobCategory.CREATURE, ModEntities.GLACIER_OWL, 12, 1, 3, "glacier", "snowy_forest");
        addSpawn(MobCategory.CREATURE, ModEntities.CARRION_CROW, 10, 2, 4, "spooky_forest");
        addSpawn(MobCategory.MONSTER, ModEntities.SCARECROW, 6, 1, 1, "spooky_forest");
        addSpawn(MobCategory.AMBIENT, ModEntities.LOST_SOUL, 8, 1, 2, "spooky_forest");
        addSpawn(MobCategory.CREATURE, ModEntities.BRAMBLE_STAG, 12, 1, 3, "thornlands", "final_plateau");
        String[] forests = {"forest", "dense_forest", "firefly_forest", "enchanted_forest", "clearing", "oak_savannah",
                "mushroom_forest", "dense_mushroom_forest", "swamp", "spooky_forest", "dark_forest"};
        addSpawn(MobCategory.CREATURE, ModEntities.LANTERN_MOTH, 10, 2, 4, forests);
        addSpawn(MobCategory.CREATURE, ModEntities.SPOREBACK_HEDGEHOG, 8, 1, 3, forests);

        addFeatures(GenerationStep.Decoration.SURFACE_STRUCTURES,
                "lone_grave", "open_grave", "gibbet", "scarecrow_patch", "candle_stump");
        addFeatures(GenerationStep.Decoration.VEGETAL_DECORATION, "spider_nest", "patch_ghostcap");

        BiomeModifications.create(TFAscension.id("gravewood_ambience")).add(ModificationPhase.ADDITIONS, twilight("spooky_forest"), context -> {
            context.getEffects().setParticleConfig(new AmbientParticleSettings(ParticleTypes.WHITE_ASH, .006f));
            context.getEffects().setAdditionsSound(new AmbientAdditionsSettings(
                    BuiltInRegistries.SOUND_EVENT.wrapAsHolder(ModSounds.GRAVEWOOD_ADDITIONS), .0111));
        });
    }

    private static void addSpawn(MobCategory category, EntityType<?> type, int weight, int min, int max, String... biomes) {
        BiomeModifications.addSpawn(twilight(biomes), category, type, weight, min, max);
    }

    private static void addFeatures(GenerationStep.Decoration step, String... names) {
        for (String name : names) {
            BiomeModifications.addFeature(twilight("spooky_forest"), step,
                    ResourceKey.create(Registries.PLACED_FEATURE, TFAscension.id(name)));
        }
    }

    private static Predicate<BiomeSelectionContext> twilight(String... names) {
        Set<ResourceKey<Biome>> biomes = new HashSet<>();
        for (String name : names) {
            biomes.add(ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("twilightforest", name)));
        }
        return context -> biomes.contains(context.getBiomeKey());
    }

    private ModWorldgen() {}
}
