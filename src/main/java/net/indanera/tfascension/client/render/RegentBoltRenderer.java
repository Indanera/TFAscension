package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.entity.RegentBolt;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

public final class RegentBoltRenderer extends EntityRenderer<RegentBolt, RegentBoltRenderer.State> {
    public static final class State extends EntityRenderState {
        RegentBolt.Kind kind = RegentBolt.Kind.LICH;
    }

    private static final Identifier TEX = TFAscension.id("textures/block/dawn_lamp.png");

    public RegentBoltRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RegentBolt entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.kind = entity.kind();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        float t = state.ageInTicks;
        int cr, cg, cb;
        switch (state.kind) {
            case ICE -> { cr = 128; cg = 236; cb = 255; }
            case VIOLET -> { cr = 204; cg = 128; cb = 255; }
            default -> { cr = 112; cg = 255; cb = 148; }
        }

        final int r = cr, g = cg, b = cb;
        pose.pushPose();
        pose.translate(0, 0.12, 0);

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(t * 22f));
        pose.mulPose(Axis.XP.rotationDegrees(t * 17f));
        collector.submitCustomGeometry(pose, RenderTypes.eyes(TEX), (p, vc) -> drawCube(p, vc, 0.14f, 255, 255, 255));
        pose.popPose();

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-t * 15f));
        pose.mulPose(Axis.ZP.rotationDegrees(45f + t * 13f));
        collector.submitCustomGeometry(pose, RenderTypes.eyes(TEX), (p, vc) -> drawCube(p, vc, 0.24f, r, g, b));
        pose.popPose();

        pose.popPose();
        super.submit(state, pose, collector, camera);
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
