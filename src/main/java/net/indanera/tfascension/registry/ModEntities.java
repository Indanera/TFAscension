package net.indanera.tfascension.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.entity.Bellwarden;
import net.indanera.tfascension.entity.BrambleStag;
import net.indanera.tfascension.entity.CarrionCrow;
import net.indanera.tfascension.entity.ChainWarden;
import net.indanera.tfascension.entity.CinderNewt;
import net.indanera.tfascension.entity.Fieldweaver;
import net.indanera.tfascension.entity.GlacierOwl;
import net.indanera.tfascension.entity.GloamWisp;
import net.indanera.tfascension.entity.Gloamsmith;
import net.indanera.tfascension.entity.GloomCrawler;
import net.indanera.tfascension.entity.GraveClod;
import net.indanera.tfascension.entity.HollowCourtier;
import net.indanera.tfascension.entity.HotBillet;
import net.indanera.tfascension.entity.ImprisonedSoul;
import net.indanera.tfascension.entity.LanternMoth;
import net.indanera.tfascension.entity.LostSoul;
import net.indanera.tfascension.entity.RegentBolt;
import net.indanera.tfascension.entity.RuneSentinel;
import net.indanera.tfascension.entity.RuneWard;
import net.indanera.tfascension.entity.Scarecrow;
import net.indanera.tfascension.entity.Sexton;
import net.indanera.tfascension.entity.ShackledWraith;
import net.indanera.tfascension.entity.SporebackHedgehog;
import net.indanera.tfascension.entity.TwilightRegent;
import net.indanera.tfascension.entity.WovenShuttle;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    public static final EntityType<RuneSentinel> RUNE_SENTINEL = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("rune_sentinel"),
            EntityType.Builder.of(RuneSentinel::new, MobCategory.MONSTER).sized(1.0f, 2.6f).eyeHeight(2.25f)
                    .clientTrackingRange(8).build(key("rune_sentinel")));

    public static final EntityType<Fieldweaver> FIELDWEAVER = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("fieldweaver"),
            EntityType.Builder.of(Fieldweaver::new, MobCategory.MONSTER).sized(.7f, 2.2f).eyeHeight(1.85f)
                    .clientTrackingRange(8).build(key("fieldweaver")));
    public static final EntityType<GloamWisp> GLOAM_WISP = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("gloam_wisp"),
            EntityType.Builder.of(GloamWisp::new, MobCategory.MONSTER).sized(.5f, .6f).eyeHeight(.3f)
                    .clientTrackingRange(8).build(key("gloam_wisp")));
    public static final EntityType<HollowCourtier> HOLLOW_COURTIER = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("hollow_courtier"),
            EntityType.Builder.of(HollowCourtier::new, MobCategory.MONSTER).sized(.7f, 2.5f).eyeHeight(2.15f)
                    .clientTrackingRange(8).build(key("hollow_courtier")));
    public static final EntityType<ChainWarden> CHAIN_WARDEN = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("chain_warden"),
            EntityType.Builder.of(ChainWarden::new, MobCategory.MONSTER).sized(.95f, 2.55f).eyeHeight(2.15f)
                    .clientTrackingRange(8).build(key("chain_warden")));
    public static final EntityType<GloomCrawler> GLOOM_CRAWLER = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("gloom_crawler"),
            EntityType.Builder.of(GloomCrawler::new, MobCategory.MONSTER).sized(1.1f, .85f).eyeHeight(.55f)
                    .clientTrackingRange(8).build(key("gloom_crawler")));
    public static final EntityType<ShackledWraith> SHACKLED_WRAITH = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("shackled_wraith"),
            EntityType.Builder.of(ShackledWraith::new, MobCategory.MONSTER).sized(.75f, 1.95f).eyeHeight(1.55f)
                    .clientTrackingRange(8).build(key("shackled_wraith")));
    public static final EntityType<ImprisonedSoul> IMPRISONED_SOUL = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("imprisoned_soul"),
            EntityType.Builder.of(ImprisonedSoul::new, MobCategory.MISC).sized(.8f, 1.3f).eyeHeight(1.0f).noLootTable()
                    .clientTrackingRange(8).build(key("imprisoned_soul")));
    public static final EntityType<Bellwarden> BELLWARDEN = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("bellwarden"),
            EntityType.Builder.of(Bellwarden::new, MobCategory.MONSTER).sized(1.6f, 3.3f).eyeHeight(2.6f)
                    .clientTrackingRange(10).build(key("bellwarden")));
    public static final EntityType<Gloamsmith> GLOAMSMITH = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("gloamsmith"),
            EntityType.Builder.of(Gloamsmith::new, MobCategory.MONSTER).sized(1.5f, 2.8f).eyeHeight(2.1f).fireImmune()
                    .clientTrackingRange(10).build(key("gloamsmith")));
    public static final EntityType<HotBillet> HOT_BILLET = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("hot_billet"),
            EntityType.Builder.<HotBillet>of(HotBillet::new, MobCategory.MISC).sized(.3f, .3f).noLootTable()
                    .clientTrackingRange(4).updateInterval(10).build(key("hot_billet")));

    public static final EntityType<TwilightRegent> TWILIGHT_REGENT = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("twilight_regent"),
            EntityType.Builder.of(TwilightRegent::new, MobCategory.MONSTER).sized(1.2f, 3.4f).eyeHeight(3.0f).fireImmune()
                    .clientTrackingRange(12).build(key("twilight_regent")));
    public static final EntityType<RuneWard> RUNE_WARD = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("rune_ward"),
            EntityType.Builder.of(RuneWard::new, MobCategory.MISC).sized(.9f, 2.2f).eyeHeight(1.5f).noLootTable().fireImmune()
                    .clientTrackingRange(10).build(key("rune_ward")));
    public static final EntityType<RegentBolt> REGENT_BOLT = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("regent_bolt"),
            EntityType.Builder.<RegentBolt>of(RegentBolt::new, MobCategory.MISC).sized(.3f, .3f).noLootTable()
                    .clientTrackingRange(6).updateInterval(5).build(key("regent_bolt")));
    public static final EntityType<WovenShuttle> WOVEN_SHUTTLE = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("woven_shuttle"),
            EntityType.Builder.<WovenShuttle>of(WovenShuttle::new, MobCategory.MISC).sized(.9f, .4f).noLootTable()
                    .clientTrackingRange(10).updateInterval(1).build(key("woven_shuttle")));

    private static ResourceKey<EntityType<?>> key(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, TFAscension.id(name));
    }

    public static final EntityType<LanternMoth> LANTERN_MOTH = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("lantern_moth"),
            EntityType.Builder.of(LanternMoth::new, MobCategory.CREATURE).sized(.7f, .55f).eyeHeight(.3f)
                    .clientTrackingRange(8).build(key("lantern_moth")));
    public static final EntityType<SporebackHedgehog> SPOREBACK_HEDGEHOG = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("sporeback_hedgehog"),
            EntityType.Builder.of(SporebackHedgehog::new, MobCategory.CREATURE).sized(.75f, .62f).eyeHeight(.32f)
                    .clientTrackingRange(8).build(key("sporeback_hedgehog")));
    public static final EntityType<BrambleStag> BRAMBLE_STAG = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("bramble_stag"),
            EntityType.Builder.of(BrambleStag::new, MobCategory.CREATURE).sized(1.05f, 1.65f).eyeHeight(1.45f)
                    .clientTrackingRange(10).build(key("bramble_stag")));
    public static final EntityType<CinderNewt> CINDER_NEWT = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("cinder_newt"),
            EntityType.Builder.of(CinderNewt::new, MobCategory.CREATURE).sized(.85f, .5f).eyeHeight(.32f).fireImmune()
                    .clientTrackingRange(8).build(key("cinder_newt")));
    public static final EntityType<GlacierOwl> GLACIER_OWL = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("glacier_owl"),
            EntityType.Builder.of(GlacierOwl::new, MobCategory.CREATURE).sized(.72f, .95f).eyeHeight(.78f)
                    .clientTrackingRange(10).build(key("glacier_owl")));

    public static final EntityType<CarrionCrow> CARRION_CROW = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("carrion_crow"),
            EntityType.Builder.of(CarrionCrow::new, MobCategory.CREATURE).sized(.5f, .6f).eyeHeight(.45f)
                    .clientTrackingRange(10).build(key("carrion_crow")));
    public static final EntityType<LostSoul> LOST_SOUL = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("lost_soul"),
            EntityType.Builder.of(LostSoul::new, MobCategory.AMBIENT).sized(.6f, 1.1f).eyeHeight(.8f).fireImmune()
                    .clientTrackingRange(10).build(key("lost_soul")));
    public static final EntityType<Scarecrow> SCARECROW = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("scarecrow"),
            EntityType.Builder.of(Scarecrow::new, MobCategory.MONSTER).sized(.7f, 2.2f).eyeHeight(1.95f)
                    .clientTrackingRange(10).build(key("scarecrow")));
    public static final EntityType<Sexton> SEXTON = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("sexton"),
            EntityType.Builder.of(Sexton::new, MobCategory.MONSTER).sized(.9f, 2.9f).eyeHeight(2.55f)
                    .clientTrackingRange(10).build(key("sexton")));
    public static final EntityType<GraveClod> GRAVE_CLOD = Registry.register(BuiltInRegistries.ENTITY_TYPE, TFAscension.id("grave_clod"),
            EntityType.Builder.<GraveClod>of(GraveClod::new, MobCategory.MISC).sized(.4f, .4f).noLootTable()
                    .clientTrackingRange(6).updateInterval(10).build(key("grave_clod")));

    public static void registerAttributes() {
        FabricDefaultAttributeRegistry.register(RUNE_SENTINEL, RuneSentinel.createAttributes().build());
        FabricDefaultAttributeRegistry.register(FIELDWEAVER, Fieldweaver.createAttributes().build());
        FabricDefaultAttributeRegistry.register(GLOAM_WISP, GloamWisp.createAttributes().build());
        FabricDefaultAttributeRegistry.register(HOLLOW_COURTIER, HollowCourtier.createAttributes().build());
        FabricDefaultAttributeRegistry.register(CHAIN_WARDEN, ChainWarden.createAttributes().build());
        FabricDefaultAttributeRegistry.register(GLOOM_CRAWLER, GloomCrawler.createAttributes().build());
        FabricDefaultAttributeRegistry.register(SHACKLED_WRAITH, ShackledWraith.createAttributes().build());
        FabricDefaultAttributeRegistry.register(IMPRISONED_SOUL, ImprisonedSoul.createAttributes().build());
        FabricDefaultAttributeRegistry.register(BELLWARDEN, Bellwarden.createAttributes().build());
        FabricDefaultAttributeRegistry.register(GLOAMSMITH, Gloamsmith.createAttributes().build());
        FabricDefaultAttributeRegistry.register(TWILIGHT_REGENT, TwilightRegent.createAttributes().build());
        FabricDefaultAttributeRegistry.register(RUNE_WARD, RuneWard.createAttributes().build());
        FabricDefaultAttributeRegistry.register(LANTERN_MOTH, LanternMoth.createAttributes().build());
        FabricDefaultAttributeRegistry.register(SPOREBACK_HEDGEHOG, SporebackHedgehog.createAttributes().build());
        FabricDefaultAttributeRegistry.register(BRAMBLE_STAG, BrambleStag.createAttributes().build());
        FabricDefaultAttributeRegistry.register(CINDER_NEWT, CinderNewt.createAttributes().build());
        FabricDefaultAttributeRegistry.register(GLACIER_OWL, GlacierOwl.createAttributes().build());
        FabricDefaultAttributeRegistry.register(CARRION_CROW, CarrionCrow.createAttributes().build());
        FabricDefaultAttributeRegistry.register(LOST_SOUL, LostSoul.createAttributes().build());
        FabricDefaultAttributeRegistry.register(SCARECROW, Scarecrow.createAttributes().build());
        FabricDefaultAttributeRegistry.register(SEXTON, Sexton.createAttributes().build());
    }

    private ModEntities() {}
}
