package net.indanera.tfascension.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.indanera.tfascension.block.BrassTelescopeBlock;
import net.indanera.tfascension.block.CastleStatueBlock;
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
import net.indanera.tfascension.client.render.SporebackHedgehogModel;
import net.indanera.tfascension.client.render.TwilightRegentModel;
import net.indanera.tfascension.client.render.WovenShuttleRenderer;
import net.indanera.tfascension.registry.ModBlockEntities;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import static net.indanera.tfascension.client.render.AscensionMobRenderer.scaled;

public final class ModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLoadingPlugin.register(context -> {
            context.addModels(EchoBellRenderer.PENDULUM);
            CastleStatueModel.register(context);
        });
        EchoBellClientEvents.register();
        ClientTickEvents.END_CLIENT_TICK.register(GravewoodFog::tick);
        ClientTickEvents.END_CLIENT_TICK.register(TelescopeClient::onClientTick);
        BrassTelescopeBlock.clientToggleHandler = TelescopeClient::toggleMounted;
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(),
                ModBlocks.BOOK_STACK, ModBlocks.SCROLL_PILE, ModBlocks.WRITING_SET, ModBlocks.ALCHEMY_SET, ModBlocks.BONE_PILE, ModBlocks.CASTLE_RUBBLE, ModBlocks.DEADROCK_RUBBLE, ModBlocks.TREASURE_PILE,
                ModBlocks.REGENT_TAPESTRY, ModBlocks.ECLIPSE_TAPESTRY, ModBlocks.CONSTELLATION_TAPESTRY, ModBlocks.DAWN_TAPESTRY, ModBlocks.DAWN_STANDARD, ModBlocks.DUSK_STANDARD, ModBlocks.ROSE_STANDARD, ModBlocks.REGENT_STANDARD,
                ModBlocks.DISPLAY_CASE, ModBlocks.DUSK_RUG, ModBlocks.REGENT_RUG, ModBlocks.EMBER_BRAZIER, ModBlocks.MOTH_LANTERN, ModBlocks.GLOAM_CANDELABRA, ModBlocks.GLOAM_SCONCE, ModBlocks.GREAT_CHANDELIER,
                ModBlocks.SOUL_CAGE, ModBlocks.SPIDER_EGG_SAC, ModBlocks.GHOSTCAP, ModBlocks.TELESCOPE);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.translucent(), ModBlocks.RUNE_BARRIER, ModBlocks.RUNE_LATTICE_GLASS);
        registerItemRenderers();
        registerBowProperties();
        EntityRendererRegistry.register(ModEntities.RUNE_SENTINEL, RuneSentinelRenderer::new);
        EntityRendererRegistry.register(ModEntities.FIELDWEAVER, ctx -> new AscensionMobRenderer<>(ctx, new FieldweaverModel(), .5f,
                "fieldweaver", e -> e.pulseProgress(0) > 0 || e.reweaveProgress(0) > 0 || e.barrageProgress(0) > 0
                        ? 0xFFFFFFFF
                        : scaled(e.runeColor().rgb(), e.hasRunicWard() ? 1.0f : 0.48f), false, false));
        EntityRendererRegistry.register(ModEntities.GLOAM_WISP, ctx -> new AscensionMobRenderer<>(ctx, new GloamWispModel(), .2f,
                "gloam_wisp", e -> scaled(0xFFCE8C, .85f + .15f * Mth.sin(e.tickCount * .3f)), false, true));
        EntityRendererRegistry.register(ModEntities.HOLLOW_COURTIER, ctx -> new AscensionMobRenderer<>(ctx, new HollowCourtierModel(), .4f,
                "hollow_courtier", e -> e.isAmbushing() || e.blinkProgress(0) > 0.1f || e.thrustProgress(0) > 0.4f
                        ? 0xFFFFFFFF
                        : scaled(0x9CE2FF, .86f + .14f * Mth.sin(e.tickCount * .14f)), true, false));
        EntityRendererRegistry.register(ModEntities.CHAIN_WARDEN, ctx -> new AscensionMobRenderer<>(ctx, new ChainWardenModel(), .65f,
                "chain_warden", e -> e.hookWindup() > 0 ? 0xFFFFFFFF : scaled(0x7CEEFF, .8f + .2f * Mth.sin(e.tickCount * .18f)), false, false));
        EntityRendererRegistry.register(ModEntities.GLOOM_CRAWLER, ctx -> new AscensionMobRenderer<>(ctx, new GloomCrawlerModel(), .55f,
                "gloom_crawler", e -> scaled(0xF084E0, .75f + .25f * Mth.sin(e.tickCount * .2f)), false, false));
        EntityRendererRegistry.register(ModEntities.SHACKLED_WRAITH, ctx -> new AscensionMobRenderer<>(ctx, new ShackledWraithModel(), .38f,
                "shackled_wraith", e -> e.isCharging() ? 0xFFFFFFFF : scaled(0x96EEFF, .78f + .22f * Mth.sin(e.tickCount * .22f)), true, false));
        EntityRendererRegistry.register(ModEntities.IMPRISONED_SOUL, ImprisonedSoulRenderer::new);
        EntityRendererRegistry.register(ModEntities.BELLWARDEN, ctx -> new AscensionMobRenderer<>(ctx, new BellwardenModel(), 1.2f,
                "bellwarden", e -> scaled(0xFFD66E, .6f + .4f * Math.max(e.windup(0), e.ring(0))), false, false));
        EntityRendererRegistry.register(ModEntities.GLOAMSMITH, ctx -> new AscensionMobRenderer<>(ctx, new GloamsmithModel(), 1.1f,
                "gloamsmith", e -> e.isSlamming() || e.isBellowing() || e.isCharging()
                        ? 0xFFFFFFFF
                        : e.isTempered() ? scaled(0xFFE0A0, 1) : scaled(0xFF8C3C, e.isStunned() ? .3f : 1), false, false));
        EntityRendererRegistry.register(ModEntities.HOT_BILLET, ctx -> new ThrownItemRenderer<>(ctx, 1.0f, true));
        EntityRendererRegistry.register(ModEntities.TWILIGHT_REGENT, ctx -> new AscensionMobRenderer<>(ctx, new TwilightRegentModel(), 1.5f,
                "twilight_regent", e -> scaled(0xFFFFFF,
                        e.isCrownFalling() || e.isTransitioning() || e.isSlamming()
                                || e.isConstellationActive() || e.isCrossActive() || e.isBeaming() ? 1f
                        : e.phase() == 3 ? .75f + .25f * Mth.sin(e.tickCount * .22f)
                        : e.phase() == 2 ? 1f : .88f), false, false).scaled(1.18f));
        EntityRendererRegistry.register(ModEntities.RUNE_WARD, ctx -> new AscensionMobRenderer<>(ctx, new RuneWardModel(), .5f,
                "rune_ward", e -> scaled(0xEC78BA, .8f + .2f * Mth.sin(e.tickCount * .15f)), false, true));
        EntityRendererRegistry.register(ModEntities.REGENT_BOLT, RegentBoltRenderer::new);
        EntityRendererRegistry.register(ModEntities.WOVEN_SHUTTLE, WovenShuttleRenderer::new);

        EntityRendererRegistry.register(ModEntities.LANTERN_MOTH, ctx -> new AscensionMobRenderer<>(ctx, new LanternMothModel(), .32f,
                "lantern_moth", e -> e.hasNectar()
                        ? scaled(0xFFE08C, .82f + .18f * Mth.sin(e.tickCount * .16f))
                        : scaled(0x88E8DF, .50f + .15f * Mth.sin(e.tickCount * .12f)), false, false));
        EntityRendererRegistry.register(ModEntities.SPOREBACK_HEDGEHOG, ctx -> new AscensionMobRenderer<>(ctx, new SporebackHedgehogModel(), .42f,
                "sporeback_hedgehog", e -> scaled(0x8CF6EC,
                        e.hasMorels() ? (.82f + .18f * Mth.sin(e.tickCount * .10f)) : .35f), false, false));
        EntityRendererRegistry.register(ModEntities.BRAMBLE_STAG, ctx -> new AscensionMobRenderer<>(ctx, new BrambleStagModel(), .72f,
                "bramble_stag", e -> scaled(0xFFFFFF,
                        e.hasBlooms() ? (.82f + .18f * Mth.sin(e.tickCount * .11f)) : .55f), false, false));
        EntityRendererRegistry.register(ModEntities.CINDER_NEWT, ctx -> new AscensionMobRenderer<>(ctx, new CinderNewtModel(), .42f,
                "cinder_newt", e -> scaled(0xFFAE42,
                        e.isEmberCharged() ? (.85f + .15f * Mth.sin(e.tickCount * .20f)) : .42f), false, false));
        EntityRendererRegistry.register(ModEntities.GLACIER_OWL, ctx -> new AscensionMobRenderer<>(ctx, new GlacierOwlModel(), .42f,
                "glacier_owl", e -> scaled(0xFFFFFF,
                        e.hasGift() ? (.82f + .18f * Mth.sin(e.tickCount * .14f)) : .55f), false, false));

        EntityRendererRegistry.register(ModEntities.CARRION_CROW, ctx -> new AscensionMobRenderer<>(ctx, new CarrionCrowModel(), .3f,
                "carrion_crow", e -> scaled(0xC8A0FF, e.hasTrinket() ? .7f + .3f * Mth.sin(e.tickCount * .2f) : .35f), false, false));
        EntityRendererRegistry.register(ModEntities.LOST_SOUL, ctx -> new AscensionMobRenderer<>(ctx, new LostSoulModel(), 0f,
                "lost_soul", e -> scaled(0xFFFFFF, (e.isFollowing() ? .85f : .6f) + .15f * Mth.sin(e.tickCount * .12f)), true, true));
        EntityRendererRegistry.register(ModEntities.SCARECROW, ctx -> new AscensionMobRenderer<>(ctx, new ScarecrowModel(), .4f,
                "scarecrow", e -> e.isDormant() ? 0 : scaled(0xFFFFFF, e.isWatched() ? .55f : .85f + .15f * Mth.sin(e.tickCount * .4f)), false, false));
        EntityRendererRegistry.register(ModEntities.SEXTON, ctx -> new AscensionMobRenderer<>(ctx, new SextonModel(), .7f,
                "sexton", e -> e.isInvisible() ? 0 : scaled(0xFFFFFF, e.isDormant() ? .3f
                        : e.isShielded() ? .9f + .1f * Mth.sin(e.tickCount * .5f) : .7f + .15f * Mth.sin(e.tickCount * .15f)), false, false));
        EntityRendererRegistry.register(ModEntities.GRAVE_CLOD, ctx -> new ThrownItemRenderer<>(ctx, 1.6f, false));

        BlockEntityRendererRegistry.register(ModBlockEntities.REGENT_THRONE, RegentThroneRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.REGENT_TROPHY, RegentTrophyRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.GREAT_BELL, GreatBellRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.ECHO_BELL, EchoBellRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.CASTLE_STATUE, CastleStatueRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.CASTLE_WEAPON_RACK, CastleWeaponRackRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.DISPLAY_CASE, DisplayCaseRenderer::new);
    }

    private static void registerItemRenderers() {
        BuiltinItemRendererRegistry items = BuiltinItemRendererRegistry.INSTANCE;
        items.register(ModItems.REGENT_TROPHY, (stack, mode, pose, buffers, light, overlay) ->
                RegentTrophyRenderer.ItemRenderer.get().renderByItem(stack, mode, pose, buffers, light, overlay));
        items.register(ModItems.GRAVE_LANTERN, (stack, mode, pose, buffers, light, overlay) ->
                GraveLanternRenderer.get().renderByItem(stack, mode, pose, buffers, light, overlay));
        for (Block block : BuiltInRegistries.BLOCK) {
            if (block instanceof CastleStatueBlock) {
                items.register(block, (stack, mode, pose, buffers, light, overlay) ->
                        CastleStatueRenderer.ItemRenderer.get().renderByItem(stack, mode, pose, buffers, light, overlay));
            }
        }
    }

    private static void registerBowProperties() {
            var bow = ModItems.RUNE_BOW;
            ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pull"),
                    (stack, level, entity, seed) -> entity == null || entity.getUseItem() != stack ? 0
                            : (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20f);
            ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pulling"),
                    (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1 : 0);
    }

}
