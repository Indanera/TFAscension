package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.entity.WovenShuttle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

public final class WovenShuttleRenderer extends EntityRenderer<WovenShuttle, WovenShuttleRenderer.State> {
    public static final class State extends EntityRenderState {
        int rgb = 0xB26EEC;
        boolean anchored;
    }

    private static final Identifier TEX = TFAscension.id("textures/block/dawn_lamp.png");

    public WovenShuttleRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(WovenShuttle entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.rgb = entity.runeColor().rgb();
        state.anchored = entity.isAnchored();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        float t = state.ageInTicks;
        int r = state.rgb >> 16 & 255, g = state.rgb >> 8 & 255, b = state.rgb & 255;
        pose.pushPose();
        pose.translate(0, 0.2, 0);
        drawRing(pose, collector, 0.42f, t * 22f, 8, 0.09f, 255, 255, 255);
        drawRing(pose, collector, 0.58f, -t * 16f, 8, 0.11f, r, g, b);
        pose.mulPose(Axis.XP.rotationDegrees(90f));
        drawRing(pose, collector, 0.5f, t * 18f, 8, 0.08f, r, g, b);
        pose.popPose();

        if (state.anchored) {
            float pulse = 1f + 0.04f * (float) Math.sin(t * 0.35f);
            pose.pushPose();
            pose.scale(pulse, pulse, pulse);
            drawRing(pose, collector, (float) WovenShuttle.RADIUS, t * 3.5f, 16, 0.07f, r, g, b);
            pose.popPose();
        }
        super.submit(state, pose, collector, camera);
    }

    private static void drawRing(PoseStack pose, SubmitNodeCollector collector, float radius, float spin, int steps, float size, int r, int g, int b) {
        for (int i = 0; i < steps; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(spin + i * (360f / steps)));
            pose.translate(radius, 0, 0);
            collector.submitCustomGeometry(pose, RenderTypes.eyes(TEX), (p, vc) -> drawCube(p, vc, size, r, g, b));
            pose.popPose();
        }
    }

    private static void drawCube(PoseStack.Pose p, VertexConsumer vc, float s, int r, int g, int b) {
        Matrix4f m = p.pose();
        face(m, p, vc, -s, s, -s, -s, s, s, s, s, s, s, s, -s, r, g, b);
        face(m, p, vc, -s, -s, s, -s, -s, -s, s, -s, -s, s, -s, s, r, g, b);
        face(m, p, vc, -s, s, s, -s, -s, s, s, -s, s, s, s, s, r, g, b);
        face(m, p, vc, s, s, -s, s, -s, -s, -s, -s, -s, -s, s, -s, r, g, b);
        face(m, p, vc, s, s, s, s, -s, s, s, -s, -s, s, s, -s, r, g, b);
        face(m, p, vc, -s, s, -s, -s, -s, -s, -s, -s, s, -s, s, s, r, g, b);
    }

    private static void face(Matrix4f m, PoseStack.Pose p, VertexConsumer vc,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3, int r, int g, int b) {
        vc.addVertex(m, x0, y0, z0).setColor(r, g, b, 255).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0);
        vc.addVertex(m, x1, y1, z1).setColor(r, g, b, 255).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0);
        vc.addVertex(m, x2, y2, z2).setColor(r, g, b, 255).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0);
        vc.addVertex(m, x3, y3, z3).setColor(r, g, b, 255).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0);
    }
}
