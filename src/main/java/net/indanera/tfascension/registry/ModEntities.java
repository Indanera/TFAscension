package net.indanera.tfascension.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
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

    public static void registerAttributes() {
        FabricDefaultAttributeRegistry.register(RUNE_SENTINEL, RuneSentinel.createAttributes().build());
        FabricDefaultAttributeRegistry.register(FIELDWEAVER, Fieldweaver.createAttributes().build());
        FabricDefaultAttributeRegistry.register(GLOAM_WISP, GloamWisp.createAttributes().build());
        FabricDefaultAttributeRegistry.register(HOLLOW_COURTIER, HollowCourtier.createAttributes().build());
        FabricDefaultAttributeRegistry.register(IMPRISONED_SOUL, ImprisonedSoul.createAttributes().build());
        FabricDefaultAttributeRegistry.register(BELLWARDEN, Bellwarden.createAttributes().build());
        FabricDefaultAttributeRegistry.register(GLOAMSMITH, Gloamsmith.createAttributes().build());
        FabricDefaultAttributeRegistry.register(TWILIGHT_REGENT, TwilightRegent.createAttributes().build());
        FabricDefaultAttributeRegistry.register(RUNE_WARD, RuneWard.createAttributes().build());
    }

    private ModEntities() {}
}
