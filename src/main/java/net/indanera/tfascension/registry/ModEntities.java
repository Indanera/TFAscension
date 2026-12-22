package net.indanera.tfascension.registry;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.entity.Bellwarden;
import net.indanera.tfascension.entity.BrambleStag;
import net.indanera.tfascension.entity.ChainWarden;
import net.indanera.tfascension.entity.CarrionCrow;
import net.indanera.tfascension.entity.CinderNewt;
import net.indanera.tfascension.entity.SporebackHedgehog;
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
import net.indanera.tfascension.entity.TwilightRegent;
import net.indanera.tfascension.entity.WovenShuttle;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, TFAscension.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<RuneSentinel>> RUNE_SENTINEL = ENTITIES.register("rune_sentinel",
            () -> EntityType.Builder.of(RuneSentinel::new, MobCategory.MONSTER).sized(1.0f, 2.6f).eyeHeight(2.25f)
                    .clientTrackingRange(8).build(key("rune_sentinel")));

    public static final DeferredHolder<EntityType<?>, EntityType<Fieldweaver>> FIELDWEAVER = ENTITIES.register("fieldweaver",
            () -> EntityType.Builder.of(Fieldweaver::new, MobCategory.MONSTER).sized(.7f, 2.2f).eyeHeight(1.85f)
                    .clientTrackingRange(8).build(key("fieldweaver")));
    public static final DeferredHolder<EntityType<?>, EntityType<GloamWisp>> GLOAM_WISP = ENTITIES.register("gloam_wisp",
            () -> EntityType.Builder.of(GloamWisp::new, MobCategory.MONSTER).sized(.5f, .6f).eyeHeight(.3f)
                    .clientTrackingRange(8).build(key("gloam_wisp")));
    public static final DeferredHolder<EntityType<?>, EntityType<HollowCourtier>> HOLLOW_COURTIER = ENTITIES.register("hollow_courtier",
            () -> EntityType.Builder.of(HollowCourtier::new, MobCategory.MONSTER).sized(.7f, 2.5f).eyeHeight(2.15f)
                    .clientTrackingRange(8).build(key("hollow_courtier")));
    public static final DeferredHolder<EntityType<?>, EntityType<ChainWarden>> CHAIN_WARDEN = ENTITIES.register("chain_warden",
            () -> EntityType.Builder.of(ChainWarden::new, MobCategory.MONSTER).sized(.95f, 2.55f).eyeHeight(2.15f)
                    .clientTrackingRange(8).build(key("chain_warden")));
    public static final DeferredHolder<EntityType<?>, EntityType<GloomCrawler>> GLOOM_CRAWLER = ENTITIES.register("gloom_crawler",
            () -> EntityType.Builder.of(GloomCrawler::new, MobCategory.MONSTER).sized(1.1f, .85f).eyeHeight(.55f)
                    .clientTrackingRange(8).build(key("gloom_crawler")));
    public static final DeferredHolder<EntityType<?>, EntityType<ShackledWraith>> SHACKLED_WRAITH = ENTITIES.register("shackled_wraith",
            () -> EntityType.Builder.of(ShackledWraith::new, MobCategory.MONSTER).sized(.75f, 1.95f).eyeHeight(1.55f)
                    .clientTrackingRange(8).build(key("shackled_wraith")));
    public static final DeferredHolder<EntityType<?>, EntityType<ImprisonedSoul>> IMPRISONED_SOUL = ENTITIES.register("imprisoned_soul",
            () -> EntityType.Builder.of(ImprisonedSoul::new, MobCategory.MISC).sized(.8f, 1.3f).eyeHeight(1.0f).noLootTable()
                    .clientTrackingRange(8).build(key("imprisoned_soul")));
    public static final DeferredHolder<EntityType<?>, EntityType<Bellwarden>> BELLWARDEN = ENTITIES.register("bellwarden",
            () -> EntityType.Builder.of(Bellwarden::new, MobCategory.MONSTER).sized(1.6f, 3.3f).eyeHeight(2.6f)
                    .clientTrackingRange(10).build(key("bellwarden")));
    public static final DeferredHolder<EntityType<?>, EntityType<Gloamsmith>> GLOAMSMITH = ENTITIES.register("gloamsmith",
            () -> EntityType.Builder.of(Gloamsmith::new, MobCategory.MONSTER).sized(1.5f, 2.8f).eyeHeight(2.1f).fireImmune()
                    .clientTrackingRange(10).build(key("gloamsmith")));
    public static final DeferredHolder<EntityType<?>, EntityType<HotBillet>> HOT_BILLET = ENTITIES.register("hot_billet",
            () -> EntityType.Builder.<HotBillet>of(HotBillet::new, MobCategory.MISC).sized(.3f, .3f).noLootTable()
                    .clientTrackingRange(4).updateInterval(10).build(key("hot_billet")));

    public static final DeferredHolder<EntityType<?>, EntityType<TwilightRegent>> TWILIGHT_REGENT = ENTITIES.register("twilight_regent",
            () -> EntityType.Builder.of(TwilightRegent::new, MobCategory.MONSTER).sized(1.2f, 3.4f).eyeHeight(3.0f).fireImmune()
                    .clientTrackingRange(12).build(key("twilight_regent")));
    public static final DeferredHolder<EntityType<?>, EntityType<RuneWard>> RUNE_WARD = ENTITIES.register("rune_ward",
            () -> EntityType.Builder.of(RuneWard::new, MobCategory.MISC).sized(.9f, 2.2f).eyeHeight(1.5f).noLootTable().fireImmune()
                    .clientTrackingRange(10).build(key("rune_ward")));
    public static final DeferredHolder<EntityType<?>, EntityType<RegentBolt>> REGENT_BOLT = ENTITIES.register("regent_bolt",
            () -> EntityType.Builder.<RegentBolt>of(RegentBolt::new, MobCategory.MISC).sized(.3f, .3f).noLootTable()
                    .clientTrackingRange(6).updateInterval(5).build(key("regent_bolt")));
    public static final DeferredHolder<EntityType<?>, EntityType<WovenShuttle>> WOVEN_SHUTTLE = ENTITIES.register("woven_shuttle",
            () -> EntityType.Builder.<WovenShuttle>of(WovenShuttle::new, MobCategory.MISC).sized(.9f, .4f).noLootTable()
                    .clientTrackingRange(10).updateInterval(1).build(key("woven_shuttle")));

    private static ResourceKey<EntityType<?>> key(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, TFAscension.id(name));
    }

    public static final DeferredHolder<EntityType<?>, EntityType<LanternMoth>> LANTERN_MOTH = ENTITIES.register("lantern_moth",
            () -> EntityType.Builder.of(LanternMoth::new, MobCategory.CREATURE).sized(.7f, .55f).eyeHeight(.3f)
                    .clientTrackingRange(8).build(key("lantern_moth")));
    public static final DeferredHolder<EntityType<?>, EntityType<SporebackHedgehog>> SPOREBACK_HEDGEHOG = ENTITIES.register("sporeback_hedgehog",
            () -> EntityType.Builder.of(SporebackHedgehog::new, MobCategory.CREATURE).sized(.75f, .62f).eyeHeight(.32f)
                    .clientTrackingRange(8).build(key("sporeback_hedgehog")));
    public static final DeferredHolder<EntityType<?>, EntityType<BrambleStag>> BRAMBLE_STAG = ENTITIES.register("bramble_stag",
            () -> EntityType.Builder.of(BrambleStag::new, MobCategory.CREATURE).sized(1.05f, 1.65f).eyeHeight(1.45f)
                    .clientTrackingRange(10).build(key("bramble_stag")));
    public static final DeferredHolder<EntityType<?>, EntityType<CinderNewt>> CINDER_NEWT = ENTITIES.register("cinder_newt",
            () -> EntityType.Builder.of(CinderNewt::new, MobCategory.CREATURE).sized(.85f, .5f).eyeHeight(.32f).fireImmune()
                    .clientTrackingRange(8).build(key("cinder_newt")));
    public static final DeferredHolder<EntityType<?>, EntityType<GlacierOwl>> GLACIER_OWL = ENTITIES.register("glacier_owl",
            () -> EntityType.Builder.of(GlacierOwl::new, MobCategory.CREATURE).sized(.72f, .95f).eyeHeight(.78f)
                    .clientTrackingRange(10).build(key("glacier_owl")));

    public static final DeferredHolder<EntityType<?>, EntityType<CarrionCrow>> CARRION_CROW = ENTITIES.register("carrion_crow",
            () -> EntityType.Builder.of(CarrionCrow::new, MobCategory.CREATURE).sized(.5f, .6f).eyeHeight(.45f)
                    .clientTrackingRange(10).build(key("carrion_crow")));
    public static final DeferredHolder<EntityType<?>, EntityType<LostSoul>> LOST_SOUL = ENTITIES.register("lost_soul",
            () -> EntityType.Builder.of(LostSoul::new, MobCategory.AMBIENT).sized(.6f, 1.1f).eyeHeight(.8f).fireImmune()
                    .clientTrackingRange(10).build(key("lost_soul")));
    public static final DeferredHolder<EntityType<?>, EntityType<Scarecrow>> SCARECROW = ENTITIES.register("scarecrow",
            () -> EntityType.Builder.of(Scarecrow::new, MobCategory.MONSTER).sized(.7f, 2.2f).eyeHeight(1.95f)
                    .clientTrackingRange(10).build(key("scarecrow")));
    public static final DeferredHolder<EntityType<?>, EntityType<Sexton>> SEXTON = ENTITIES.register("sexton",
            () -> EntityType.Builder.of(Sexton::new, MobCategory.MONSTER).sized(.9f, 2.9f).eyeHeight(2.55f)
                    .clientTrackingRange(10).build(key("sexton")));
    public static final DeferredHolder<EntityType<?>, EntityType<GraveClod>> GRAVE_CLOD = ENTITIES.register("grave_clod",
            () -> EntityType.Builder.<GraveClod>of(GraveClod::new, MobCategory.MISC).sized(.4f, .4f).noLootTable()
                    .clientTrackingRange(6).updateInterval(10).build(key("grave_clod")));

    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(RUNE_SENTINEL.get(), RuneSentinel.createAttributes().build());
        event.put(FIELDWEAVER.get(), Fieldweaver.createAttributes().build());
        event.put(GLOAM_WISP.get(), GloamWisp.createAttributes().build());
        event.put(HOLLOW_COURTIER.get(), HollowCourtier.createAttributes().build());
        event.put(CHAIN_WARDEN.get(), ChainWarden.createAttributes().build());
        event.put(GLOOM_CRAWLER.get(), GloomCrawler.createAttributes().build());
        event.put(SHACKLED_WRAITH.get(), ShackledWraith.createAttributes().build());
        event.put(IMPRISONED_SOUL.get(), ImprisonedSoul.createAttributes().build());
        event.put(BELLWARDEN.get(), Bellwarden.createAttributes().build());
        event.put(GLOAMSMITH.get(), Gloamsmith.createAttributes().build());
        event.put(TWILIGHT_REGENT.get(), TwilightRegent.createAttributes().build());
        event.put(RUNE_WARD.get(), RuneWard.createAttributes().build());
        event.put(LANTERN_MOTH.get(), LanternMoth.createAttributes().build());
        event.put(SPOREBACK_HEDGEHOG.get(), SporebackHedgehog.createAttributes().build());
        event.put(BRAMBLE_STAG.get(), BrambleStag.createAttributes().build());
        event.put(CINDER_NEWT.get(), CinderNewt.createAttributes().build());
        event.put(GLACIER_OWL.get(), GlacierOwl.createAttributes().build());
        event.put(CARRION_CROW.get(), CarrionCrow.createAttributes().build());
        event.put(LOST_SOUL.get(), LostSoul.createAttributes().build());
        event.put(SCARECROW.get(), Scarecrow.createAttributes().build());
        event.put(SEXTON.get(), Sexton.createAttributes().build());
    }

    private ModEntities() {}
}
