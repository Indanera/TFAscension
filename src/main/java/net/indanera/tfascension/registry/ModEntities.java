package net.indanera.tfascension.registry;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.entity.Bellwarden;
import net.indanera.tfascension.entity.Fieldweaver;
import net.indanera.tfascension.entity.GloamWisp;
import net.indanera.tfascension.entity.Gloamsmith;
import net.indanera.tfascension.entity.HollowCourtier;
import net.indanera.tfascension.entity.HotBillet;
import net.indanera.tfascension.entity.ImprisonedSoul;
import net.indanera.tfascension.entity.RegentBolt;
import net.indanera.tfascension.entity.RuneSentinel;
import net.indanera.tfascension.entity.RuneWard;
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

    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(RUNE_SENTINEL.get(), RuneSentinel.createAttributes().build());
        event.put(FIELDWEAVER.get(), Fieldweaver.createAttributes().build());
        event.put(GLOAM_WISP.get(), GloamWisp.createAttributes().build());
        event.put(HOLLOW_COURTIER.get(), HollowCourtier.createAttributes().build());
        event.put(IMPRISONED_SOUL.get(), ImprisonedSoul.createAttributes().build());
        event.put(BELLWARDEN.get(), Bellwarden.createAttributes().build());
        event.put(GLOAMSMITH.get(), Gloamsmith.createAttributes().build());
        event.put(TWILIGHT_REGENT.get(), TwilightRegent.createAttributes().build());
        event.put(RUNE_WARD.get(), RuneWard.createAttributes().build());
    }

    private ModEntities() {}
}
