package net.indanera.tfascension.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.indanera.tfascension.client.render.AscensionMobRenderer;
import net.indanera.tfascension.client.render.BellwardenModel;
import net.indanera.tfascension.client.render.EchoBellRenderer;
import net.indanera.tfascension.client.render.FieldweaverModel;
import net.indanera.tfascension.client.render.GloamWispModel;
import net.indanera.tfascension.client.render.GloamsmithModel;
import net.indanera.tfascension.client.render.GreatBellRenderer;
import net.indanera.tfascension.client.render.HollowCourtierModel;
import net.indanera.tfascension.client.render.ImprisonedSoulRenderer;
import net.indanera.tfascension.client.render.RegentBoltRenderer;
import net.indanera.tfascension.client.render.RegentThroneRenderer;
import net.indanera.tfascension.client.render.RuneSentinelRenderer;
import net.indanera.tfascension.client.render.RuneWardModel;
import net.indanera.tfascension.client.render.TwilightRegentModel;
import net.indanera.tfascension.client.render.WovenShuttleRenderer;
import net.indanera.tfascension.registry.ModBlockEntities;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import static net.indanera.tfascension.client.render.AscensionMobRenderer.scaled;

public final class ModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLoadingPlugin.register(context -> context.addModels(EchoBellRenderer.PENDULUM));
        EchoBellClientEvents.register();
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), ModBlocks.EMBER_BRAZIER, ModBlocks.MOTH_LANTERN);
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.RUNE_BARRIER, RenderType.translucent());
        registerBowProperties();
        EntityRendererRegistry.register(ModEntities.RUNE_SENTINEL, RuneSentinelRenderer::new);
        EntityRendererRegistry.register(ModEntities.FIELDWEAVER, ctx -> new AscensionMobRenderer<>(ctx, new FieldweaverModel(), .5f,
                "fieldweaver", e -> scaled(e.runeColor().rgb(), 1), false, false));
        EntityRendererRegistry.register(ModEntities.GLOAM_WISP, ctx -> new AscensionMobRenderer<>(ctx, new GloamWispModel(), .2f,
                "gloam_wisp", e -> scaled(0xFFCE8C, .85f + .15f * Mth.sin(e.tickCount * .3f)), false, true));
        EntityRendererRegistry.register(ModEntities.HOLLOW_COURTIER, ctx -> new AscensionMobRenderer<>(ctx, new HollowCourtierModel(), .4f,
                "hollow_courtier", e -> e.isAmbushing() ? 0xFFFFFFFF : scaled(0xAADCFF, 1), true, false));
        EntityRendererRegistry.register(ModEntities.IMPRISONED_SOUL, ImprisonedSoulRenderer::new);
        EntityRendererRegistry.register(ModEntities.BELLWARDEN, ctx -> new AscensionMobRenderer<>(ctx, new BellwardenModel(), 1.2f,
                "bellwarden", e -> scaled(0xFFD66E, .6f + .4f * Math.max(e.windup(0), e.ring(0))), false, false));
        EntityRendererRegistry.register(ModEntities.GLOAMSMITH, ctx -> new AscensionMobRenderer<>(ctx, new GloamsmithModel(), 1.1f,
                "gloamsmith", e -> e.isTempered() ? scaled(0xFFE0A0, 1) : scaled(0xFF8C3C, e.isStunned() ? .3f : 1), false, false));
        EntityRendererRegistry.register(ModEntities.HOT_BILLET, ctx -> new ThrownItemRenderer<>(ctx, 1.0f, true));
        EntityRendererRegistry.register(ModEntities.TWILIGHT_REGENT, ctx -> new AscensionMobRenderer<>(ctx, new TwilightRegentModel(), 1.5f,
                "twilight_regent", e -> scaled(0xFFFFFF, e.isCrownFalling() || e.isTransitioning() ? 1f
                        : e.phase() == 3 ? .75f + .25f * Mth.sin(e.tickCount * .22f)
                        : e.phase() == 2 ? 1f : .88f), false, false).scaled(1.18f));
        EntityRendererRegistry.register(ModEntities.RUNE_WARD, ctx -> new AscensionMobRenderer<>(ctx, new RuneWardModel(), .5f,
                "rune_ward", e -> scaled(0xEC78BA, .8f + .2f * Mth.sin(e.tickCount * .15f)), false, true));
        EntityRendererRegistry.register(ModEntities.REGENT_BOLT, RegentBoltRenderer::new);
        EntityRendererRegistry.register(ModEntities.WOVEN_SHUTTLE, WovenShuttleRenderer::new);

        BlockEntityRendererRegistry.register(ModBlockEntities.REGENT_THRONE, RegentThroneRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.GREAT_BELL, GreatBellRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.ECHO_BELL, EchoBellRenderer::new);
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
