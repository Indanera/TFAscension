package net.indanera.tfascension.client;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.BrassTelescopeBlock;
import net.indanera.tfascension.client.render.AscensionMobRenderer;
import net.indanera.tfascension.client.render.BellwardenModel;
import net.indanera.tfascension.client.render.BrambleStagModel;
import net.indanera.tfascension.client.render.CarrionCrowModel;
import net.indanera.tfascension.client.render.CastleStatueModel;
import net.indanera.tfascension.client.render.CastleStatueRenderer;
import net.indanera.tfascension.client.render.CastleWeaponRackRenderer;
import net.indanera.tfascension.client.render.ChainWardenModel;
import net.indanera.tfascension.client.render.CinderNewtModel;
import net.indanera.tfascension.client.render.DisplayCaseRenderer;
import net.indanera.tfascension.client.render.SporebackHedgehogModel;
import net.indanera.tfascension.client.render.EchoBellRenderer;
import net.indanera.tfascension.client.render.FieldweaverModel;
import net.indanera.tfascension.client.render.GlacierOwlModel;
import net.indanera.tfascension.client.render.GloamWispModel;
import net.indanera.tfascension.client.render.GloamsmithModel;
import net.indanera.tfascension.client.render.GloomCrawlerModel;
import net.indanera.tfascension.client.render.GraveLanternRenderer;
import net.indanera.tfascension.client.render.GreatBellRenderer;
import net.indanera.tfascension.client.render.HollowCourtierModel;
import net.indanera.tfascension.client.render.ImprisonedSoulRenderer;
import net.indanera.tfascension.client.render.LanternMothModel;
import net.indanera.tfascension.client.render.LostSoulModel;
import net.indanera.tfascension.client.render.RegentBoltRenderer;
import net.indanera.tfascension.client.render.RegentThroneRenderer;
import net.indanera.tfascension.client.render.RegentTrophyRenderer;
import net.indanera.tfascension.client.render.RuneSentinelRenderer;
import net.indanera.tfascension.client.render.RuneWardModel;
import net.indanera.tfascension.client.render.ScarecrowModel;
import net.indanera.tfascension.client.render.SextonModel;
import net.indanera.tfascension.client.render.ShackledWraithModel;
import net.indanera.tfascension.client.render.TwilightRegentModel;
import net.indanera.tfascension.client.render.WovenShuttleRenderer;
import net.indanera.tfascension.registry.ModBlockEntities;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import static net.indanera.tfascension.client.render.AscensionMobRenderer.scaled;

@EventBusSubscriber(modid = TFAscension.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ModClient {
    @SubscribeEvent
    static void additionalModels(ModelEvent.RegisterAdditional event) {
        event.register(EchoBellRenderer.PENDULUM);
    }

    @SubscribeEvent
    static void bakeStatues(ModelEvent.ModifyBakingResult event) {
        CastleStatueModel.replaceBlockModels(event);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.RUNE_SENTINEL.get(), RuneSentinelRenderer::new);
        event.registerEntityRenderer(ModEntities.FIELDWEAVER.get(), ctx -> new AscensionMobRenderer<>(ctx, new FieldweaverModel(), .5f,
                "fieldweaver", e -> e.pulseProgress(0) > 0 || e.reweaveProgress(0) > 0 || e.barrageProgress(0) > 0
                        ? 0xFFFFFFFF
                        : scaled(e.runeColor().rgb(), e.hasRunicWard() ? 1.0f : 0.48f), false, false));
        event.registerEntityRenderer(ModEntities.GLOAM_WISP.get(), ctx -> new AscensionMobRenderer<>(ctx, new GloamWispModel(), .2f,
                "gloam_wisp", e -> scaled(0xFFCE8C, .85f + .15f * Mth.sin(e.tickCount * .3f)), false, true));
        event.registerEntityRenderer(ModEntities.HOLLOW_COURTIER.get(), ctx -> new AscensionMobRenderer<>(ctx, new HollowCourtierModel(), .4f,
                "hollow_courtier", e -> e.isAmbushing() || e.blinkProgress(0) > 0.1f || e.thrustProgress(0) > 0.4f
                        ? 0xFFFFFFFF
                        : scaled(0x9CE2FF, .86f + .14f * Mth.sin(e.tickCount * .14f)), true, false));
        event.registerEntityRenderer(ModEntities.CHAIN_WARDEN.get(), ctx -> new AscensionMobRenderer<>(ctx, new ChainWardenModel(), .65f,
                "chain_warden", e -> e.hookWindup() > 0 ? 0xFFFFFFFF : scaled(0x7CEEFF, .8f + .2f * Mth.sin(e.tickCount * .18f)), false, false));
        event.registerEntityRenderer(ModEntities.GLOOM_CRAWLER.get(), ctx -> new AscensionMobRenderer<>(ctx, new GloomCrawlerModel(), .55f,
                "gloom_crawler", e -> scaled(0xF084E0, .75f + .25f * Mth.sin(e.tickCount * .2f)), false, false));
        event.registerEntityRenderer(ModEntities.SHACKLED_WRAITH.get(), ctx -> new AscensionMobRenderer<>(ctx, new ShackledWraithModel(), .38f,
                "shackled_wraith", e -> e.isCharging() ? 0xFFFFFFFF : scaled(0x96EEFF, .78f + .22f * Mth.sin(e.tickCount * .22f)), true, false));
        event.registerEntityRenderer(ModEntities.IMPRISONED_SOUL.get(), ImprisonedSoulRenderer::new);
        event.registerEntityRenderer(ModEntities.BELLWARDEN.get(), ctx -> new AscensionMobRenderer<>(ctx, new BellwardenModel(), 1.2f,
                "bellwarden", e -> scaled(0xFFD66E, .6f + .4f * Math.max(e.windup(0), e.ring(0))), false, false));
        event.registerEntityRenderer(ModEntities.GLOAMSMITH.get(), ctx -> new AscensionMobRenderer<>(ctx, new GloamsmithModel(), 1.1f,
                "gloamsmith", e -> e.isSlamming() || e.isBellowing() || e.isCharging()
                        ? 0xFFFFFFFF
                        : e.isTempered() ? scaled(0xFFE0A0, 1) : scaled(0xFF8C3C, e.isStunned() ? .3f : 1), false, false));
        event.registerEntityRenderer(ModEntities.HOT_BILLET.get(), ctx -> new ThrownItemRenderer<>(ctx, 1.0f, true));
        event.registerEntityRenderer(ModEntities.TWILIGHT_REGENT.get(), ctx -> new AscensionMobRenderer<>(ctx, new TwilightRegentModel(), 1.5f,
                "twilight_regent", e -> scaled(0xFFFFFF,
                        e.isCrownFalling() || e.isTransitioning() || e.isSlamming()
                                || e.isConstellationActive() || e.isCrossActive() || e.isBeaming() ? 1f
                        : e.phase() == 3 ? .75f + .25f * Mth.sin(e.tickCount * .22f)
                        : e.phase() == 2 ? 1f : .88f), false, false).scaled(1.18f));
        event.registerEntityRenderer(ModEntities.RUNE_WARD.get(), ctx -> new AscensionMobRenderer<>(ctx, new RuneWardModel(), .5f,
                "rune_ward", e -> scaled(0xEC78BA, .8f + .2f * Mth.sin(e.tickCount * .15f)), false, true));
        event.registerEntityRenderer(ModEntities.REGENT_BOLT.get(), RegentBoltRenderer::new);
        event.registerEntityRenderer(ModEntities.WOVEN_SHUTTLE.get(), WovenShuttleRenderer::new);

        event.registerEntityRenderer(ModEntities.LANTERN_MOTH.get(), ctx -> new AscensionMobRenderer<>(ctx, new LanternMothModel(), .32f,
                "lantern_moth", e -> e.hasNectar()
                        ? scaled(0xFFE08C, .82f + .18f * Mth.sin(e.tickCount * .16f))
                        : scaled(0x88E8DF, .50f + .15f * Mth.sin(e.tickCount * .12f)), false, false));
        event.registerEntityRenderer(ModEntities.SPOREBACK_HEDGEHOG.get(), ctx -> new AscensionMobRenderer<>(ctx, new SporebackHedgehogModel(), .42f,
                "sporeback_hedgehog", e -> scaled(0x8CF6EC,
                        e.hasMorels() ? (.82f + .18f * Mth.sin(e.tickCount * .10f)) : .35f), false, false));
        event.registerEntityRenderer(ModEntities.BRAMBLE_STAG.get(), ctx -> new AscensionMobRenderer<>(ctx, new BrambleStagModel(), .72f,
                "bramble_stag", e -> scaled(0xFFFFFF,
                        e.hasBlooms() ? (.82f + .18f * Mth.sin(e.tickCount * .11f)) : .55f), false, false));
        event.registerEntityRenderer(ModEntities.CINDER_NEWT.get(), ctx -> new AscensionMobRenderer<>(ctx, new CinderNewtModel(), .42f,
                "cinder_newt", e -> scaled(0xFFAE42,
                        e.isEmberCharged() ? (.85f + .15f * Mth.sin(e.tickCount * .20f)) : .42f), false, false));
        event.registerEntityRenderer(ModEntities.GLACIER_OWL.get(), ctx -> new AscensionMobRenderer<>(ctx, new GlacierOwlModel(), .42f,
                "glacier_owl", e -> scaled(0xFFFFFF,
                        e.hasGift() ? (.82f + .18f * Mth.sin(e.tickCount * .14f)) : .55f), false, false));

        event.registerEntityRenderer(ModEntities.CARRION_CROW.get(), ctx -> new AscensionMobRenderer<>(ctx, new CarrionCrowModel(), .3f,
                "carrion_crow", e -> scaled(0xC8A0FF, e.hasTrinket() ? .7f + .3f * Mth.sin(e.tickCount * .2f) : .35f), false, false));
        event.registerEntityRenderer(ModEntities.LOST_SOUL.get(), ctx -> new AscensionMobRenderer<>(ctx, new LostSoulModel(), 0f,
                "lost_soul", e -> scaled(0xFFFFFF, (e.isFollowing() ? .85f : .6f) + .15f * Mth.sin(e.tickCount * .12f)), true, true));
        event.registerEntityRenderer(ModEntities.SCARECROW.get(), ctx -> new AscensionMobRenderer<>(ctx, new ScarecrowModel(), .4f,
                "scarecrow", e -> e.isDormant() ? 0 : scaled(0xFFFFFF, e.isWatched() ? .55f : .85f + .15f * Mth.sin(e.tickCount * .4f)), false, false));
        event.registerEntityRenderer(ModEntities.SEXTON.get(), ctx -> new AscensionMobRenderer<>(ctx, new SextonModel(), .7f,
                "sexton", e -> e.isInvisible() ? 0 : scaled(0xFFFFFF, e.isDormant() ? .3f
                        : e.isShielded() ? .9f + .1f * Mth.sin(e.tickCount * .5f) : .7f + .15f * Mth.sin(e.tickCount * .15f)), false, false));
        event.registerEntityRenderer(ModEntities.GRAVE_CLOD.get(), ctx -> new ThrownItemRenderer<>(ctx, 1.6f, false));

        event.registerBlockEntityRenderer(ModBlockEntities.REGENT_THRONE.get(), RegentThroneRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.REGENT_TROPHY.get(), RegentTrophyRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.GREAT_BELL.get(), GreatBellRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ECHO_BELL.get(), EchoBellRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CASTLE_STATUE.get(), CastleStatueRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CASTLE_WEAPON_RACK.get(), CastleWeaponRackRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DISPLAY_CASE.get(), DisplayCaseRenderer::new);
    }

    @SubscribeEvent
    static void clientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return RegentTrophyRenderer.ItemRenderer.get();
            }
        }, ModItems.REGENT_TROPHY.get());

        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return GraveLanternRenderer.get();
            }
        }, ModItems.GRAVE_LANTERN.get());

        IClientItemExtensions statueExt = new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return CastleStatueRenderer.ItemRenderer.get();
            }
        };
        event.registerItem(statueExt,
                ModBlocks.DAWN_GUARDIAN_STATUE.asItem(),
                ModBlocks.STAG_KNIGHT_STATUE.asItem(),
                ModBlocks.TWILIGHT_OWL_STATUE.asItem(),
                ModBlocks.CHAINED_PILGRIM_STATUE.asItem(),
                ModBlocks.FORGE_COLOSSUS_STATUE.asItem(),
                ModBlocks.BELL_SERAPH_STATUE.asItem(),
                ModBlocks.WALL_DAWN_SENTINEL_STATUE.asItem(),
                ModBlocks.WALL_GARGOYLE_STATUE.asItem(),
                ModBlocks.WALL_STAG_HERALD_STATUE.asItem());
    }

    @SubscribeEvent
    static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, TelescopeClient.HUD_LAYER_ID, TelescopeClient::renderHudLayer);
    }

    @SubscribeEvent
    static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            BrassTelescopeBlock.clientToggleHandler = TelescopeClient::toggleMounted;
            var bow = ModItems.RUNE_BOW.get();
            ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pull"),
                    (stack, level, entity, seed) -> entity == null || entity.getUseItem() != stack ? 0
                            : (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20f);
            ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pulling"),
                    (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1 : 0);
        });
    }

    private ModClient() {}
}
