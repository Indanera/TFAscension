package net.indanera.tfascension.world;

import com.mojang.serialization.MapCodec;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.world.feature.CandleStumpFeature;
import net.indanera.tfascension.world.feature.GibbetFeature;
import net.indanera.tfascension.world.feature.LoneGraveFeature;
import net.indanera.tfascension.world.feature.OpenGraveFeature;
import net.indanera.tfascension.world.feature.ScarecrowPatchFeature;
import net.indanera.tfascension.world.feature.SpiderNestFeature;
import net.indanera.tfascension.world.structure.GravewoodPiece;
import net.indanera.tfascension.world.structure.GravewoodStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModWorldgen {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, TFAscension.MOD_ID);
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, TFAscension.MOD_ID);
    public static final DeferredRegister<StructurePieceType> PIECE_TYPES = DeferredRegister.create(Registries.STRUCTURE_PIECE, TFAscension.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOME_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, TFAscension.MOD_ID);

    public static final DeferredHolder<Feature<?>, LoneGraveFeature> LONE_GRAVE = FEATURES.register("lone_grave",
            () -> new LoneGraveFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, OpenGraveFeature> OPEN_GRAVE = FEATURES.register("open_grave",
            () -> new OpenGraveFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, GibbetFeature> GIBBET = FEATURES.register("gibbet",
            () -> new GibbetFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, ScarecrowPatchFeature> SCARECROW_PATCH = FEATURES.register("scarecrow_patch",
            () -> new ScarecrowPatchFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, CandleStumpFeature> CANDLE_STUMP = FEATURES.register("candle_stump",
            () -> new CandleStumpFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, SpiderNestFeature> SPIDER_NEST = FEATURES.register("spider_nest",
            () -> new SpiderNestFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<StructureType<?>, StructureType<GravewoodStructure>> GRAVEWOOD_STRUCTURE =
            STRUCTURE_TYPES.register("gravewood_ruin", () -> () -> GravewoodStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> GRAVEWOOD_PIECE =
            PIECE_TYPES.register("gravewood_ruin", () -> (StructurePieceType.ContextlessType) GravewoodPiece::new);

    public static final DeferredHolder<MapCodec<? extends BiomeModifier>, MapCodec<GravewoodAmbience>> AMBIENCE =
            BIOME_MODIFIERS.register("ambience", () -> GravewoodAmbience.CODEC);

    public static void register(IEventBus modBus) {
        FEATURES.register(modBus);
        STRUCTURE_TYPES.register(modBus);
        PIECE_TYPES.register(modBus);
        BIOME_MODIFIERS.register(modBus);
    }

    private ModWorldgen() {}
}
