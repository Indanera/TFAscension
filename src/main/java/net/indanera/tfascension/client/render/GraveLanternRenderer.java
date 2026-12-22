package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.jspecify.annotations.Nullable;
import net.indanera.tfascension.TFAscension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.PlayerModelType;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import twilightforest.client.listeners.ClientGameEventListeners;

public final class GraveLanternRenderer implements SpecialModelRenderer<Float> {
    public static final Identifier TYPE = TFAscension.id("grave_lantern");
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final Identifier TEXTURE = TFAscension.id("textures/item/grave_lantern_3d.png");
    private static final RenderType GLOW = RenderTypes.eyes(TFAscension.id("textures/item/grave_lantern_3d_glow.png"));

    private static final float FP_X_OFFSET = 0.08f;
    private static final float FP_Y = 1.06f;
    private static final float FP_Z = 0.30f;

    private final ItemDisplayContext ctx;
    private final ModelPart root;
    private final ModelPart bail;
    private final ModelPart lantern;
    private final ModelPart flame;
    private final ModelPart glass;

    private GraveLanternRenderer(ItemDisplayContext ctx) {
        this.ctx = ctx;
        root = createLayer().bakeRoot();
        bail = root.getChild("Bail");
        lantern = bail.getChild("Lantern");
        flame = lantern.getChild("Flame");
        glass = lantern.getChild("Glass");
    }

    public record Unbaked(ItemDisplayContext display) implements SpecialModelRenderer.Unbaked<Float> {
        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                ItemDisplayContext.CODEC.fieldOf("display").forGetter(Unbaked::display)
        ).apply(i, Unbaked::new));

        @Override
        public SpecialModelRenderer<Float> bake(SpecialModelRenderer.BakingContext context) {
            return new GraveLanternRenderer(display);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }

    @Override
    public Float extractArgument(ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return 0f;
        }
        float cd = mc.player.getCooldowns().getCooldownPercent(stack, mc.getDeltaTracker().getRealtimeDeltaTicks());
        return cd > 0.65f ? Mth.clamp((cd - 0.65f) / 0.35f, 0f, 1f) : 0f;
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (int i = 0; i < 8; i++) {
            output.accept(new Vector3f(i & 1, i >> 1 & 1, i >> 2 & 1));
        }
    }

    @Override
    public void submit(@Nullable Float flare, PoseStack pose, SubmitNodeCollector collector, int light, int overlay,
                       boolean hasFoil, int outlineColor) {
        RecordedGeometry buffers = new RecordedGeometry();
        draw(flare == null ? 0f : flare, pose, collector, buffers, light, overlay);
        buffers.submit(collector);
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var bailDef = root.addOrReplaceChild("Bail", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.0f, -0.5f, -0.5f, 4, 1, 1, new CubeDeformation(0.06f))
                        .texOffs(12, 0).addBox(1.5f, 0.56f, -0.5f, 1, 2, 1)
                        .texOffs(12, 0).addBox(-2.5f, 0.56f, -0.5f, 1, 2, 1)
                        .texOffs(0, 0).addBox(-2.0f, 2.0f, -0.5f, 4, 1, 1, new CubeDeformation(-0.04f)),
                PartPose.ZERO);

        var lanternDef = bailDef.addOrReplaceChild("Lantern", CubeListBuilder.create()
                        .texOffs(18, 0).addBox(-1.0f, 0.0f, -0.5f, 2, 2, 1, new CubeDeformation(0.03f))
                        .texOffs(26, 0).addBox(-1.0f, 1.8f, -1.0f, 2, 2, 2)
                        .texOffs(0, 6).addBox(-3.0f, 3.8f, -3.0f, 6, 2, 6)
                        .texOffs(0, 16).addBox(-4.0f, 5.8f, -4.0f, 8, 2, 8)
                        .texOffs(50, 0).addBox(-4.4f, 5.0f, -4.4f, 1, 1, 1)
                        .texOffs(50, 0).addBox(3.4f, 5.0f, -4.4f, 1, 1, 1)
                        .texOffs(50, 0).addBox(-4.4f, 5.0f, 3.4f, 1, 1, 1)
                        .texOffs(50, 0).addBox(3.4f, 5.0f, 3.4f, 1, 1, 1)
                        .texOffs(34, 16).addBox(-3.5f, 7.8f, -3.5f, 7, 1, 7)
                        .texOffs(34, 0).addBox(-3.5f, 8.8f, -3.5f, 1, 7, 1, new CubeDeformation(-0.04f))
                        .texOffs(34, 0).addBox(2.5f, 8.8f, -3.5f, 1, 7, 1, new CubeDeformation(-0.04f))
                        .texOffs(34, 0).addBox(-3.5f, 8.8f, 2.5f, 1, 7, 1, new CubeDeformation(-0.04f))
                        .texOffs(34, 0).addBox(2.5f, 8.8f, 2.5f, 1, 7, 1, new CubeDeformation(-0.04f))
                        .texOffs(34, 16).addBox(-3.5f, 15.8f, -3.5f, 7, 1, 7)
                        .texOffs(0, 28).addBox(-4.0f, 16.8f, -4.0f, 8, 2, 8)
                        .texOffs(34, 28).addBox(-3.0f, 18.8f, -3.0f, 6, 1, 6)
                        .texOffs(40, 0).addBox(-1.0f, 19.8f, -1.0f, 2, 2, 2),
                PartPose.offset(0f, 2.6f, 0f));

        lanternDef.addOrReplaceChild("Flame", CubeListBuilder.create()
                        .texOffs(24, 40).addBox(-1.0f, -2.0f, -1.0f, 2, 4, 2)
                        .texOffs(34, 40).addBox(-0.5f, -3.6f, -0.5f, 1, 2, 1),
                PartPose.offset(0f, 13.0f, 0f));

        lanternDef.addOrReplaceChild("Glass", CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-2.5f, 9.3f, -2.5f, 5, 6, 5),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    private void draw(float flare, PoseStack pose, SubmitNodeCollector collector, MultiBufferSource buffers, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        float partial = mc.getDeltaTracker().getRealtimeDeltaTicks();
        float age = mc.isPaused() ? 0f : ClientGameEventListeners.time + partial;

        float walkAmp = 0f;
        if (mc.player != null) {
            if (ctx.firstPerson() || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
                double speed = mc.player.getDeltaMovement().horizontalDistance();
                walkAmp = (float) Mth.clamp(speed * 3.8, 0.0, 1.0);
            }
        }

        boolean inHand = ctx.firstPerson()
                || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        if (inHand) {
            float swayFreq = 0.09f + walkAmp * 0.14f;
            float swayAmp = 0.055f + walkAmp * 0.14f;
            lantern.zRot = Mth.sin(age * swayFreq) * swayAmp;
            lantern.xRot = Mth.cos(age * (swayFreq * 0.85f)) * (swayAmp * 0.75f);
        } else {
            lantern.zRot = 0f;
            lantern.xRot = 0f;
        }

        float flick = 0.92f + 0.14f * Mth.sin(age * 0.36f) + 0.07f * Mth.cos(age * 0.63f) + flare * 0.35f;
        flame.yScale = flick;
        flame.xScale = flame.zScale = (1.0f + flare * 0.25f) / Mth.sqrt(Math.max(0.5f, flick));
        flame.yRot = age * 0.08f;

        if (ctx.firstPerson() && mc.player != null && !mc.player.isInvisible()) {
            renderFirstPersonArm(mc, mc.player, ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                    pose, collector, light, flare);
        }

        pose.pushPose();
        applyContextTransform(pose, ctx, flare);

        glass.visible = false;
        flame.visible = false;
        root.render(pose, buffers.getBuffer(RenderTypes.entityCutout(TEXTURE)), light, overlay, 0xFFFFFFFF);

        flame.visible = true;
        pose.pushPose();
        bail.translateAndRotate(pose);
        lantern.translateAndRotate(pose);
        flame.render(pose, buffers.getBuffer(RenderTypes.entityCutout(TEXTURE)),
                FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        pose.popPose();

        glass.visible = true;
        pose.pushPose();
        bail.translateAndRotate(pose);
        lantern.translateAndRotate(pose);
        glass.render(pose, buffers.getBuffer(RenderTypes.entityTranslucent(TEXTURE)),
                FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        pose.popPose();

        float glowPulse = Mth.clamp(0.76f + 0.16f * Mth.sin(age * 0.18f) + flare * 0.24f, 0.5f, 1.0f);
        int glowColor = AscensionMobRenderer.scaled(0xFFFFFF, glowPulse);
        root.render(pose, buffers.getBuffer(GLOW), FULL_BRIGHT, OverlayTexture.NO_OVERLAY, glowColor);

        pose.popPose();
    }

    private static void renderFirstPersonArm(Minecraft mc, AbstractClientPlayer player, boolean isRight,
                                             PoseStack pose, SubmitNodeCollector collector, int light, float flare) {
        AvatarRenderer<AbstractClientPlayer> playerRenderer = mc.getEntityRenderDispatcher().getPlayerRenderer(player);
        float sign = isRight ? 1.0f : -1.0f;
        boolean slim = player.getSkin().model() == PlayerModelType.SLIM;
        float armCenterX = slim ? (5.5f / 16.0f) : (6.0f / 16.0f);

        pose.pushPose();
        pose.translate(0.50f - sign * FP_X_OFFSET, FP_Y + 0.02f + flare * 0.14f, FP_Z + 0.02f);
        pose.mulPose(Axis.YP.rotationDegrees(sign * 12.0f));
        pose.mulPose(Axis.XP.rotationDegrees(-52.0f));
        pose.mulPose(Axis.ZP.rotationDegrees(sign * 26.0f));
        pose.scale(0.64f, 1.05f, 0.64f);
        pose.translate(sign * armCenterX, -0.70f, 0.0f);

        Identifier skin = player.getSkin().body().texturePath();
        if (isRight) {
            playerRenderer.renderRightHand(pose, collector, light, skin, player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE));
        } else {
            playerRenderer.renderLeftHand(pose, collector, light, skin, player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE));
        }
        pose.popPose();
    }

    private static void applyContextTransform(PoseStack pose, ItemDisplayContext ctx, float flare) {
        if (ctx == ItemDisplayContext.GUI) {
            pose.translate(0.50f, 0.93f, 0.50f);
            pose.mulPose(Axis.XP.rotationDegrees(18.0f));
            pose.mulPose(Axis.YP.rotationDegrees(-32.0f));
            float s = 0.60f;
            pose.scale(-s, -s, s);
        } else if (ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            pose.translate(0.50f - FP_X_OFFSET, FP_Y + flare * 0.14f, FP_Z);
            pose.mulPose(Axis.YP.rotationDegrees(-28.0f));
            pose.mulPose(Axis.XP.rotationDegrees(-6.0f));
            pose.mulPose(Axis.ZP.rotationDegrees(5.0f));
            float s = 0.44f;
            pose.scale(-s, -s, s);
        } else if (ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND) {
            pose.translate(0.50f + FP_X_OFFSET, FP_Y + flare * 0.14f, FP_Z);
            pose.mulPose(Axis.YP.rotationDegrees(28.0f));
            pose.mulPose(Axis.XP.rotationDegrees(-6.0f));
            pose.mulPose(Axis.ZP.rotationDegrees(-5.0f));
            float s = 0.44f;
            pose.scale(-s, -s, s);
        } else if (ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            pose.translate(0.50f, 0.55f, 0.48f);
            pose.mulPose(Axis.XP.rotationDegrees(72.0f));
            pose.mulPose(Axis.YP.rotationDegrees(ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND ? -15.0f : 15.0f));
            float s = 0.43f;
            pose.scale(-s, -s, s);
        } else if (ctx == ItemDisplayContext.GROUND) {
            pose.translate(0.50f, 0.82f, 0.50f);
            float s = 0.44f;
            pose.scale(-s, -s, s);
        } else if (ctx == ItemDisplayContext.FIXED) {
            pose.translate(0.50f, 0.92f, 0.50f);
            pose.mulPose(Axis.YP.rotationDegrees(180.0f));
            float s = 0.58f;
            pose.scale(-s, -s, s);
        } else {
            pose.translate(0.50f, 0.90f, 0.50f);
            float s = 0.55f;
            pose.scale(-s, -s, s);
        }
    }
}
