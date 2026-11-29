package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.entity.RegentBolt;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public final class RegentBoltRenderer extends EntityRenderer<RegentBolt> {
    private static final ResourceLocation TEX = TFAscension.id("textures/block/dawn_lamp.png");

    public RegentBoltRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(RegentBolt entity) {
        return TEX;
    }

    @Override
    public void render(RegentBolt entity, float entityYaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight) {
        float t = entity.tickCount + partialTick;
        int cr, cg, cb;
        switch (entity.kind()) {
            case ICE -> { cr = 128; cg = 236; cb = 255; }
            case VIOLET -> { cr = 204; cg = 128; cb = 255; }
            default -> { cr = 112; cg = 255; cb = 148; }
        }

        pose.pushPose();
        pose.translate(0, 0.12, 0);
        VertexConsumer vc = buffers.getBuffer(RenderType.eyes(TEX));

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(t * 22f));
        pose.mulPose(Axis.XP.rotationDegrees(t * 17f));
        drawCube(pose, vc, 0.14f, 255, 255, 255);
        pose.popPose();

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-t * 15f));
        pose.mulPose(Axis.ZP.rotationDegrees(45f + t * 13f));
        drawCube(pose, vc, 0.24f, cr, cg, cb);
        pose.popPose();

        pose.popPose();
        super.render(entity, entityYaw, partialTick, pose, buffers, packedLight);
    }

    private static void drawCube(PoseStack pose, VertexConsumer vc, float s, int r, int g, int b) {
        PoseStack.Pose p = pose.last();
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
