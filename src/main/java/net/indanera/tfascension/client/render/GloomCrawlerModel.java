package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.GloomCrawler;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class GloomCrawlerModel extends EntityModel<GloomCrawler> {
    private final ModelPart root, thorax, head, mandibleL, mandibleR, antennaL, antennaR, abdomen, tail, stingerTip;
    private final ModelPart[] legsL = new ModelPart[4];
    private final ModelPart[] legsR = new ModelPart[4];

    public GloomCrawlerModel() {
        root = createLayer().bakeRoot();
        thorax = root.getChild("Thorax");
        head = thorax.getChild("Head");
        mandibleL = head.getChild("MandibleL");
        mandibleR = head.getChild("MandibleR");
        antennaL = head.getChild("AntennaL");
        antennaR = head.getChild("AntennaR");
        abdomen = thorax.getChild("Abdomen");
        tail = abdomen.getChild("Tail");
        stingerTip = tail.getChild("StingerTip");
        for (int i = 0; i < 4; i++) {
            legsL[i] = thorax.getChild("LegL" + i);
            legsR[i] = thorax.getChild("LegR" + i);
        }
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var thoraxDef = root.addOrReplaceChild("Thorax", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5f, -3.5f, -4f, 9, 6, 8)
                        .texOffs(34, 0).addBox(-5f, -4.2f, -3f, 10, 2, 6)
                        .texOffs(20, 30).addBox(-5.6f, -3f, -1.5f, 2, 3, 2)
                        .texOffs(20, 30).mirror().addBox(3.6f, -3f, -1.5f, 2, 3, 2),
                PartPose.offset(0f, 17.5f, -1f));

        thoraxDef.addOrReplaceChild("ThoraxCrystal", CubeListBuilder.create()
                        .texOffs(0, 30).addBox(-1f, -5f, -1.5f, 2, 5, 3),
                PartPose.offsetAndRotation(0f, -3.6f, -0.5f, -0.25f, 0f, 0f));

        var headDef = thoraxDef.addOrReplaceChild("Head", CubeListBuilder.create()
                        .texOffs(66, 0).addBox(-3.5f, -3f, -6f, 7, 5, 6)
                        .texOffs(92, 0).addBox(-4f, -3.7f, -5.5f, 8, 2, 4),
                PartPose.offset(0f, 0.3f, -3.8f));

        headDef.addOrReplaceChild("AntennaL", CubeListBuilder.create()
                        .texOffs(50, 30).addBox(-0.5f, -0.5f, -5f, 1, 1, 5, new CubeDeformation(-0.04f)),
                PartPose.offsetAndRotation(2.2f, -2.5f, -5.5f, -0.35f, -0.35f, 0f));
        headDef.addOrReplaceChild("AntennaR", CubeListBuilder.create()
                        .texOffs(50, 30).mirror().addBox(-0.5f, -0.5f, -5f, 1, 1, 5, new CubeDeformation(-0.04f)),
                PartPose.offsetAndRotation(-2.2f, -2.5f, -5.5f, -0.35f, 0.35f, 0f));

        var mandL = headDef.addOrReplaceChild("MandibleL", CubeListBuilder.create()
                        .texOffs(28, 30).addBox(-1f, -1f, -4f, 2, 2, 4),
                PartPose.offsetAndRotation(2.3f, 1.4f, -5.4f, 0.12f, -0.28f, 0f));
        mandL.addOrReplaceChild("FangL", CubeListBuilder.create()
                        .texOffs(40, 30).addBox(-1f, -0.9f, -3f, 2, 2, 3),
                PartPose.offsetAndRotation(-0.2f, 0.1f, -3.6f, 0.08f, 0.55f, 0f));

        var mandR = headDef.addOrReplaceChild("MandibleR", CubeListBuilder.create()
                        .texOffs(28, 30).mirror().addBox(-1f, -1f, -4f, 2, 2, 4),
                PartPose.offsetAndRotation(-2.3f, 1.4f, -5.4f, 0.12f, 0.28f, 0f));
        mandR.addOrReplaceChild("FangR", CubeListBuilder.create()
                        .texOffs(40, 30).mirror().addBox(-1f, -0.9f, -3f, 2, 2, 3),
                PartPose.offsetAndRotation(0.2f, 0.1f, -3.6f, 0.08f, -0.55f, 0f));

        var abdomenDef = thoraxDef.addOrReplaceChild("Abdomen", CubeListBuilder.create()
                        .texOffs(0, 14).addBox(-4.5f, -3.5f, 0f, 9, 6, 9, new CubeDeformation(0.06f))
                        .texOffs(36, 14).addBox(-5f, -4.1f, 1f, 10, 2, 7),
                PartPose.offsetAndRotation(0f, -0.4f, 3.6f, -0.06f, 0f, 0f));

        abdomenDef.addOrReplaceChild("AbdCrystal1", CubeListBuilder.create()
                        .texOffs(0, 30).addBox(-1f, -5f, -1.5f, 2, 5, 3),
                PartPose.offsetAndRotation(0f, -3.6f, 3f, -0.32f, 0f, 0f));
        abdomenDef.addOrReplaceChild("AbdCrystal2", CubeListBuilder.create()
                        .texOffs(10, 30).addBox(-1f, -4f, -1.5f, 2, 4, 3),
                PartPose.offsetAndRotation(0f, -3.4f, 6.8f, -0.45f, 0f, 0f));

        var tailDef = abdomenDef.addOrReplaceChild("Tail", CubeListBuilder.create()
                        .texOffs(70, 14).addBox(-2.5f, -2f, 0f, 5, 4, 5),
                PartPose.offsetAndRotation(0f, -0.6f, 8.6f, 0.35f, 0f, 0f));

        tailDef.addOrReplaceChild("StingerTip", CubeListBuilder.create()
                        .texOffs(90, 14).addBox(-1.5f, -1.5f, 0f, 3, 3, 5)
                        .texOffs(106, 14).addBox(-0.5f, -1f, 4.5f, 1, 2, 3),
                PartPose.offsetAndRotation(0f, -0.6f, 4.6f, 0.58f, 0f, 0f));

        float[] zOffsets = {-3.2f, -0.9f, 1.4f, 3.6f};
        float[] yAngles = {0.58f, 0.18f, -0.18f, -0.58f};
        for (int i = 0; i < 4; i++) {
            var legL = thoraxDef.addOrReplaceChild("LegL" + i, CubeListBuilder.create()
                            .texOffs(62, 30).addBox(0f, -1f, -1f, 7, 2, 2)
                            .texOffs(80, 30).addBox(5.2f, -1.5f, -1.55f, 3, 3, 3),
                    PartPose.offsetAndRotation(4.2f, 0.4f, zOffsets[i], 0f, yAngles[i], -0.32f));
            legL.addOrReplaceChild("ShinL" + i, CubeListBuilder.create()
                            .texOffs(92, 30).addBox(-1f, 0f, -1f, 2, 8, 2, new CubeDeformation(-0.05f))
                            .texOffs(100, 30).addBox(-0.5f, 7.6f, -0.5f, 1, 3, 1),
                    PartPose.offsetAndRotation(6.8f, 0.2f, 0f, 0f, 0f, 0.44f));

            var legR = thoraxDef.addOrReplaceChild("LegR" + i, CubeListBuilder.create()
                            .texOffs(62, 30).mirror().addBox(-7f, -1f, -1f, 7, 2, 2)
                            .texOffs(80, 30).mirror().addBox(-8.2f, -1.5f, -1.55f, 3, 3, 3),
                    PartPose.offsetAndRotation(-4.2f, 0.4f, zOffsets[i], 0f, -yAngles[i], 0.32f));
            legR.addOrReplaceChild("ShinR" + i, CubeListBuilder.create()
                            .texOffs(92, 30).mirror().addBox(-1f, 0f, -1f, 2, 8, 2, new CubeDeformation(-0.05f))
                            .texOffs(100, 30).mirror().addBox(-0.5f, 7.6f, -0.5f, 1, 3, 1),
                    PartPose.offsetAndRotation(-6.8f, 0.2f, 0f, 0f, 0f, -0.44f));
        }

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(GloomCrawler e, float swing, float amount, float age, float yaw, float pitch) {
        head.yRot = Mth.clamp(yaw, -45f, 45f) * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD;

        float chitter = Mth.sin(age * 0.48f) * 0.16f;
        mandibleL.yRot = -0.28f + chitter;
        mandibleR.yRot = 0.28f - chitter;
        antennaL.xRot = -0.35f + Mth.sin(age * 0.3f) * 0.14f;
        antennaR.xRot = -0.35f + Mth.cos(age * 0.32f) * 0.14f;

        thorax.y = 17.5f + Mth.sin(age * 0.18f) * 0.32f;
        abdomen.xRot = -0.06f + Mth.sin(age * 0.16f) * 0.05f;
        tail.xRot = 0.35f + Mth.sin(age * 0.22f) * 0.1f;
        stingerTip.xRot = 0.58f + Mth.sin(age * 0.22f - 0.8f) * 0.14f;

        float[] baseY = {0.58f, 0.18f, -0.18f, -0.58f};
        for (int i = 0; i < 4; i++) {
            float phase = swing * 1.15f + i * 1.65f;
            float stride = Mth.cos(phase) * 0.42f * amount;
            float lift = Math.max(0f, Mth.sin(phase)) * 0.34f * amount;
            float sign = (i % 2 == 0) ? 1f : -1f;
            legsL[i].yRot = baseY[i] + sign * stride;
            legsL[i].zRot = -0.32f - lift;
            legsR[i].yRot = -baseY[i] + sign * stride;
            legsR[i].zRot = 0.32f + lift;
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
