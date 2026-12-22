package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import org.jspecify.annotations.Nullable;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.entity.WovenShuttle;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class WovenShuttleRenderer extends EntityRenderer<WovenShuttle, WovenShuttleRenderer.State> {
    public static final class State extends EntityRenderState {
        boolean snap;
        int rgb;
        boolean anchored;
        @Nullable Vec3 beamDiff;
    }

    private SubmitNodeCollector out;

    private static final Identifier TEX = TFAscension.id("textures/block/castle_ivory_trim.png");

    public WovenShuttleRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }


    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(WovenShuttle entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.snap = entity.isSnapWarning();
        state.rgb = entity.runeColor().rgb();
        state.anchored = entity.isAnchored();
        state.beamDiff = beamDiff(entity, partialTick);
    }

    @Nullable
    private static Vec3 beamDiff(WovenShuttle entity, float partialTick) {
        WovenShuttle partner = entity.isAnchored() ? entity.findLinkedPartner() : null;
        return partner != null && entity.getId() < partner.getId()
                ? partner.getPosition(partialTick).subtract(entity.getPosition(partialTick))
                : null;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        out = collector;
        float t = state.ageInTicks;
        boolean snap = state.snap;
        int rgb = state.rgb;
        int r = rgb >> 16 & 255;
        int g = rgb >> 8 & 255;
        int b = rgb & 255;
        int br = Math.min(255, r + (snap ? 90 : 50));
        int bg = Math.min(255, g + (snap ? 90 : 50));
        int bb = Math.min(255, b + (snap ? 90 : 50));

        float spinMul = snap ? 2.6f : 1.0f;
        boolean anchored = state.anchored;
        float anchorPulse = snap
                ? 0.62f + 0.18f * Mth.sin(t * 1.6f)
                : 1f + 0.04f * Mth.sin(t * 0.35f);
        Vec3 beamDiff = state.beamDiff;

        RenderType solidVc = RenderTypes.entityTranslucent(TEX);
        pose.pushPose();
        pose.translate(0, 0.35, 0);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(t * 16f * spinMul));
        pose.mulPose(Axis.ZP.rotationDegrees(45f));
        drawBox(pose, solidVc, 0.19f, 0.30f, 0.19f, r, g, b, 235);
        pose.popPose();
        drawRing(pose, solidVc, 0.42f, t * 22f * spinMul, 8, snap ? 0.085f : 0.065f, r, g, b, 230);
        pose.mulPose(Axis.XP.rotationDegrees(90f));
        drawRing(pose, solidVc, 0.50f, t * 18f * spinMul, 8, 0.06f, r, g, b, 220);
        pose.popPose();

        if (anchored) {
            pose.pushPose();
            pose.translate(0, 0.08, 0);
            pose.scale(anchorPulse, 1f, anchorPulse);
            drawRing(pose, solidVc, (float) WovenShuttle.RADIUS, t * (snap ? 15f : 4.5f), 24, snap ? 0.09f : 0.065f, r, g, b, 210);
            pose.popPose();

            if (snap) {
                float h = 2.6f + 0.5f * Mth.sin(t * 1.8f);
                pose.pushPose();
                pose.translate(0, h * 0.5f, 0);
                pose.mulPose(Axis.YP.rotationDegrees(t * 32f));
                drawBox(pose, solidVc, 0.22f, h * 0.5f, 0.22f, r, g, b, 150);
                pose.popPose();
            }

            if (beamDiff != null) {
                drawRunicBeamPass(pose, solidVc, beamDiff, t, r, g, b, 185, false);
            }
        }

        RenderType glowVc = RenderTypes.eyes(TEX);
        pose.pushPose();
        pose.translate(0, 0.35, 0);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(t * 16f * spinMul));
        pose.mulPose(Axis.ZP.rotationDegrees(45f));
        drawBox(pose, glowVc, 0.13f, 0.22f, 0.13f, br, bg, bb, 255);
        pose.popPose();
        drawRing(pose, glowVc, 0.60f, -t * 15f * spinMul, 8, 0.07f, br, bg, bb, 255);
        pose.popPose();

        if (anchored) {
            pose.pushPose();
            pose.translate(0, 0.08, 0);
            pose.scale(anchorPulse, 1f, anchorPulse);
            drawRing(pose, glowVc, (float) WovenShuttle.RADIUS, t * (snap ? 15f : 4.5f), 12, 0.045f, br, bg, bb, 255);
            pose.popPose();

            if (snap) {
                float h = 2.6f + 0.5f * Mth.sin(t * 1.8f);
                pose.pushPose();
                pose.translate(0, h * 0.5f, 0);
                pose.mulPose(Axis.YP.rotationDegrees(t * 32f));
                drawBox(pose, glowVc, 0.09f, h * 0.5f, 0.09f, 255, 255, 255, 255);
                pose.popPose();
            }

            if (beamDiff != null) {
                drawRunicBeamPass(pose, glowVc, beamDiff, t, br, bg, bb, 255, true);
            }
        }

        super.submit(state, pose, collector, camera);
    }

    private void drawRunicBeamPass(PoseStack pose, RenderType vc, Vec3 diff, float t,
                                          int r, int g, int b, int a, boolean corePass) {
        double len = diff.length();
        if (len < 0.2 || len > 26.0) {
            return;
        }
        float yaw = (float) (Mth.atan2(diff.x, diff.z) * Mth.RAD_TO_DEG);
        float pitch = (float) (Mth.atan2(diff.y, Math.sqrt(diff.x * diff.x + diff.z * diff.z)) * Mth.RAD_TO_DEG);
        float halfLen = (float) (len * 0.5);
        float pulse = 1.0f + 0.22f * Mth.sin(t * 0.65f);

        pose.pushPose();
        pose.translate(diff.x * 0.5, 0.35 + diff.y * 0.5, diff.z * 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.mulPose(Axis.XP.rotationDegrees(-pitch));

        if (!corePass) {
            drawBox(pose, vc, 0.13f * pulse, 0.13f * pulse, halfLen, r, g, b, a);
        } else {
            drawBox(pose, vc, 0.055f, 0.055f, halfLen, r, g, b, a);
            int nodes = Math.max(4, (int) (len * 1.4));
            for (int i = 0; i < nodes; i++) {
                float frac = ((i / (float) nodes) + (t * 0.03f)) % 1.0f;
                float z = (frac - 0.5f) * (float) len;
                float ang = t * 0.35f + i * 1.4f;
                pose.pushPose();
                pose.translate(Mth.cos(ang) * 0.16f, Mth.sin(ang) * 0.16f, z);
                pose.mulPose(Axis.ZP.rotationDegrees(45f + t * 20f));
                drawBox(pose, vc, 0.065f, 0.065f, 0.065f, 255, 255, 255, 255);
                pose.popPose();
            }
        }

        pose.popPose();
    }

    private void drawRing(PoseStack pose, RenderType vc, float radius, float spin, int steps, float size, int r, int g, int b, int a) {
        for (int i = 0; i < steps; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(spin + i * (360f / steps)));
            pose.translate(radius, 0, 0);
            drawBox(pose, vc, size, size, size, r, g, b, a);
            pose.popPose();
        }
    }

    private void drawBox(PoseStack pose, RenderType type, float sx, float sy, float sz, int r, int g, int b, int a) {
        out.submitCustomGeometry(pose, type, (p, vc) -> drawBox(p, vc, sx, sy, sz, r, g, b, a));
    }

    private static void drawBox(PoseStack.Pose p, VertexConsumer vc, float sx, float sy, float sz, int r, int g, int b, int a) {
        Matrix4f m = p.pose();
        face(m, p, vc, -sx, sy, -sz, -sx, sy, sz, sx, sy, sz, sx, sy, -sz, r, g, b, a);
        face(m, p, vc, -sx, -sy, sz, -sx, -sy, -sz, sx, -sy, -sz, sx, -sy, sz, r, g, b, a);
        face(m, p, vc, -sx, sy, sz, -sx, -sy, sz, sx, -sy, sz, sx, sy, sz, r, g, b, a);
        face(m, p, vc, sx, sy, -sz, sx, -sy, -sz, -sx, -sy, -sz, -sx, sy, -sz, r, g, b, a);
        face(m, p, vc, sx, sy, sz, sx, -sy, sz, sx, -sy, -sz, sx, sy, -sz, r, g, b, a);
        face(m, p, vc, -sx, sy, -sz, -sx, -sy, -sz, -sx, -sy, sz, -sx, sy, sz, r, g, b, a);
    }

    private static void face(Matrix4f m, PoseStack.Pose p, VertexConsumer vc,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3, int r, int g, int b, int a) {
        vc.addVertex(m, x0, y0, z0).setColor(r, g, b, a).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0);
        vc.addVertex(m, x1, y1, z1).setColor(r, g, b, a).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0);
        vc.addVertex(m, x2, y2, z2).setColor(r, g, b, a).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0);
        vc.addVertex(m, x3, y3, z3).setColor(r, g, b, a).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0);
    }
}
