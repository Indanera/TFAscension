package net.indanera.tfascension.client;

import net.indanera.tfascension.TFAscension;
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
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

import static net.indanera.tfascension.client.render.AscensionMobRenderer.scaled;

@EventBusSubscriber(modid = TFAscension.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ModClient {
    @SubscribeEvent
    static void additionalModels(ModelEvent.RegisterAdditional event) {
        event.register(EchoBellRenderer.PENDULUM);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.RUNE_SENTINEL.get(), RuneSentinelRenderer::new);
        event.registerEntityRenderer(ModEntities.FIELDWEAVER.get(), ctx -> new AscensionMobRenderer<>(ctx, new FieldweaverModel(), .5f,
                "fieldweaver", e -> scaled(e.runeColor().rgb(), 1), false, false));
        event.registerEntityRenderer(ModEntities.GLOAM_WISP.get(), ctx -> new AscensionMobRenderer<>(ctx, new GloamWispModel(), .2f,
                "gloam_wisp", e -> scaled(0xFFCE8C, .85f + .15f * Mth.sin(e.tickCount * .3f)), false, true));
        event.registerEntityRenderer(ModEntities.HOLLOW_COURTIER.get(), ctx -> new AscensionMobRenderer<>(ctx, new HollowCourtierModel(), .4f,
                "hollow_courtier", e -> e.isAmbushing() ? 0xFFFFFFFF : scaled(0xAADCFF, 1), true, false));
        event.registerEntityRenderer(ModEntities.IMPRISONED_SOUL.get(), ImprisonedSoulRenderer::new);
        event.registerEntityRenderer(ModEntities.BELLWARDEN.get(), ctx -> new AscensionMobRenderer<>(ctx, new BellwardenModel(), 1.2f,
                "bellwarden", e -> scaled(0xFFD66E, .6f + .4f * Math.max(e.windup(0), e.ring(0))), false, false));
        event.registerEntityRenderer(ModEntities.GLOAMSMITH.get(), ctx -> new AscensionMobRenderer<>(ctx, new GloamsmithModel(), 1.1f,
                "gloamsmith", e -> e.isTempered() ? scaled(0xFFE0A0, 1) : scaled(0xFF8C3C, e.isStunned() ? .3f : 1), false, false));
        event.registerEntityRenderer(ModEntities.HOT_BILLET.get(), ctx -> new ThrownItemRenderer<>(ctx, 1.0f, true));
        event.registerEntityRenderer(ModEntities.TWILIGHT_REGENT.get(), ctx -> new AscensionMobRenderer<>(ctx, new TwilightRegentModel(), 1.5f,
                "twilight_regent", e -> scaled(0xFFFFFF, e.isCrownFalling() || e.isTransitioning() ? 1f
                        : e.phase() == 3 ? .75f + .25f * Mth.sin(e.tickCount * .22f)
                        : e.phase() == 2 ? 1f : .88f), false, false).scaled(1.18f));
        event.registerEntityRenderer(ModEntities.RUNE_WARD.get(), ctx -> new AscensionMobRenderer<>(ctx, new RuneWardModel(), .5f,
                "rune_ward", e -> scaled(0xEC78BA, .8f + .2f * Mth.sin(e.tickCount * .15f)), false, true));
        event.registerEntityRenderer(ModEntities.REGENT_BOLT.get(), RegentBoltRenderer::new);
        event.registerEntityRenderer(ModEntities.WOVEN_SHUTTLE.get(), WovenShuttleRenderer::new);

        event.registerBlockEntityRenderer(ModBlockEntities.REGENT_THRONE.get(), RegentThroneRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.GREAT_BELL.get(), GreatBellRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ECHO_BELL.get(), EchoBellRenderer::new);
    }

    @SubscribeEvent
    static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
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
