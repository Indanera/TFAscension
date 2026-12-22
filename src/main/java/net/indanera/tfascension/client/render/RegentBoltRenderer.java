package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.entity.RegentBolt;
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

public final class RegentBoltRenderer extends EntityRenderer<RegentBolt, RegentBoltRenderer.State> {
    public static final class State extends EntityRenderState {
        RegentBolt.Kind kind = RegentBolt.Kind.LICH;
        int rgb;
        Vec3 vel = Vec3.ZERO;
        float yaw;
    }

    private SubmitNodeCollector out;

    private static final Identifier TEX = TFAscension.id("textures/block/dawn_lamp.png");

    public RegentBoltRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }


    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RegentBolt entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.kind = entity.kind();
        state.rgb = entity.runeColor().rgb();
        state.vel = entity.getDeltaMovement();
        state.yaw = entity.getYRot(partialTick);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        out = collector;
        float t = state.ageInTicks;
        RegentBolt.Kind kind = state.kind;
        int cr, cg, cb;
        switch (kind) {
            case ICE -> { cr = 110; cg = 232; cb = 255; }
            case VIOLET -> { cr = 204; cg = 116; cb = 255; }
            case GOLD_SPEAR -> { cr = 255; cg = 216; cb = 92; }
            case CRESCENT -> { cr = 255; cg = 200; cb = 82; }
            case ECLIPSE -> { cr = 216; cg = 64; cb = 210; }
            case LOOM -> {
                int rgb = state.rgb;
                cr = rgb >> 16 & 255;
                cg = rgb >> 8 & 255;
                cb = rgb & 255;
            }
            default -> { cr = 100; cg = 255; cb = 142; }
        }

        pose.pushPose();
        pose.translate(0, 0.14, 0);
        RenderType vc = RenderTypes.eyes(TEX);

        if (kind == RegentBolt.Kind.CRESCENT) {
            Vec3 vel = state.vel;
            float yaw = vel.horizontalDistanceSqr() > 1.0E-4
                    ? (float) (Mth.atan2(-vel.x, vel.z) * Mth.RAD_TO_DEG)
                    : state.yaw;
            pose.mulPose(Axis.YP.rotationDegrees(-yaw));
            for (int i = -4; i <= 4; i++) {
                float frac = i / 4.0f;
                float x = frac * 1.38f;
                float z = -frac * frac * 0.55f + 0.2f;
                float thick = 0.08f * (1.15f - Math.abs(frac) * 0.5f);
                pose.pushPose();
                pose.translate(x, 0.06, z);
                pose.mulPose(Axis.YP.rotationDegrees(-frac * 32f));
                drawBox(pose, vc, 0.22f, thick * 0.65f, 0.16f, cr, cg, cb);
                drawBox(pose, vc, 0.16f, thick * 0.35f, 0.08f, 255, 250, 225);
                pose.popPose();
            }
        } else if (kind == RegentBolt.Kind.GOLD_SPEAR) {
            Vec3 vel = state.vel;
            if (vel.lengthSqr() > 1.0E-4) {
                float yaw = (float) (Mth.atan2(vel.x, vel.z) * Mth.RAD_TO_DEG);
                float pitch = (float) (Mth.atan2(vel.y, vel.horizontalDistance()) * Mth.RAD_TO_DEG);
                pose.mulPose(Axis.YP.rotationDegrees(yaw));
                pose.mulPose(Axis.XP.rotationDegrees(-pitch));
            }
            pose.mulPose(Axis.ZP.rotationDegrees(t * 28f));
            drawBox(pose, vc, 0.10f, 0.10f, 0.62f, cr, cg, cb);
            drawBox(pose, vc, 0.055f, 0.055f, 0.72f, 255, 255, 240);
            pose.pushPose();
            pose.translate(0, 0, -0.22);
            pose.mulPose(Axis.ZP.rotationDegrees(45f));
            drawBox(pose, vc, 0.22f, 0.22f, 0.08f, 215, 130, 255);
            pose.popPose();
        } else if (kind == RegentBolt.Kind.ECLIPSE) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(t * 26f));
            pose.mulPose(Axis.XP.rotationDegrees(t * 19f));
            drawBox(pose, vc, 0.16f, 0.16f, 0.16f, 255, 220, 255);
            pose.popPose();

            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-t * 18f));
            pose.mulPose(Axis.ZP.rotationDegrees(45f + t * 14f));
            drawBox(pose, vc, 0.29f, 0.29f, 0.29f, cr, cg, cb);
            pose.popPose();

            pose.pushPose();
            pose.mulPose(Axis.XP.rotationDegrees(45f - t * 20f));
            pose.mulPose(Axis.YP.rotationDegrees(t * 20f));
            drawBox(pose, vc, 0.34f, 0.07f, 0.34f, 255, 200, 90);
            pose.popPose();
        } else if (kind == RegentBolt.Kind.LOOM) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(t * 30f));
            pose.mulPose(Axis.ZP.rotationDegrees(45f));
            drawBox(pose, vc, 0.16f, 0.16f, 0.16f, 255, 255, 255);
            pose.popPose();

            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-t * 22f));
            pose.mulPose(Axis.XP.rotationDegrees(45f));
            drawBox(pose, vc, 0.26f, 0.26f, 0.26f, cr, cg, cb);
            pose.popPose();
        } else {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(t * 22f));
            pose.mulPose(Axis.XP.rotationDegrees(t * 17f));
            drawBox(pose, vc, 0.14f, 0.14f, 0.14f, 255, 255, 255);
            pose.popPose();

            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-t * 15f));
            pose.mulPose(Axis.ZP.rotationDegrees(45f + t * 13f));
            drawBox(pose, vc, 0.24f, 0.24f, 0.24f, cr, cg, cb);
            pose.popPose();
        }

        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    private void drawBox(PoseStack pose, RenderType type, float sx, float sy, float sz, int r, int g, int b) {
        out.submitCustomGeometry(pose, type, (p, vc) -> drawBox(p, vc, sx, sy, sz, r, g, b));
    }

    private static void drawBox(PoseStack.Pose p, VertexConsumer vc, float sx, float sy, float sz, int r, int g, int b) {
        Matrix4f m = p.pose();
        face(m, p, vc, -sx, sy, -sz, -sx, sy, sz, sx, sy, sz, sx, sy, -sz, r, g, b);
        face(m, p, vc, -sx, -sy, sz, -sx, -sy, -sz, sx, -sy, -sz, sx, -sy, sz, r, g, b);
        face(m, p, vc, -sx, sy, sz, -sx, -sy, sz, sx, -sy, sz, sx, sy, sz, r, g, b);
        face(m, p, vc, sx, sy, -sz, sx, -sy, -sz, -sx, -sy, -sz, -sx, sy, -sz, r, g, b);
        face(m, p, vc, sx, sy, sz, sx, -sy, sz, sx, -sy, -sz, sx, sy, -sz, r, g, b);
        face(m, p, vc, -sx, sy, -sz, -sx, -sy, -sz, -sx, -sy, sz, -sx, sy, sz, r, g, b);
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
