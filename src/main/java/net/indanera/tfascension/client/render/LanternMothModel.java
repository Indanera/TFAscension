package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.LanternMoth;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class LanternMothModel extends EntityModel<LanternMoth> {
    private final ModelPart root, body, head, antennaL, antennaR, lanternTail;
    private final ModelPart forewingL, forewingR, hindwingL, hindwingR;

    public LanternMothModel() {
        root = createLayer().bakeRoot();
        body = root.getChild("Body");
        head = body.getChild("Head");
        antennaL = head.getChild("AntennaL");
        antennaR = head.getChild("AntennaR");
        lanternTail = body.getChild("LanternTail");
        forewingL = body.getChild("ForewingL");
        forewingR = body.getChild("ForewingR");
        hindwingL = body.getChild("HindwingL");
        hindwingR = body.getChild("HindwingR");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var bodyDef = root.addOrReplaceChild("Body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5f, -2.0f, -3.5f, 5, 4, 7)
                .texOffs(0, 11).addBox(-3.0f, -2.5f, -4.2f, 6, 4, 2, new CubeDeformation(0.08f))
                .texOffs(18, 11).addBox(-2.0f, 2.0f, -2.2f, 1, 2, 1)
                .texOffs(18, 11).addBox(1.0f, 2.0f, -2.2f, 1, 2, 1)
                .texOffs(18, 11).addBox(-2.0f, 2.0f, 0.5f, 1, 2, 1)
                .texOffs(18, 11).addBox(1.0f, 2.0f, 0.5f, 1, 2, 1),
                PartPose.offset(0f, 19.5f, 0f));

        var headDef = bodyDef.addOrReplaceChild("Head", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-2.0f, -1.8f, -3.2f, 4, 3, 3),
                PartPose.offset(0f, -0.3f, -3.5f));

        headDef.addOrReplaceChild("AntennaL", CubeListBuilder.create()
                .texOffs(14, 17).addBox(0f, -2.8f, -2.2f, 1, 3, 2),
                PartPose.offsetAndRotation(1.1f, -1.3f, -2.6f, 0.38f, -0.35f, 0.28f));
        headDef.addOrReplaceChild("AntennaR", CubeListBuilder.create()
                .texOffs(14, 17).mirror().addBox(-1f, -2.8f, -2.2f, 1, 3, 2),
                PartPose.offsetAndRotation(-1.1f, -1.3f, -2.6f, 0.38f, 0.35f, -0.28f));

        bodyDef.addOrReplaceChild("LanternTail", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-2.0f, -1.6f, 0f, 4, 4, 5)
                .texOffs(42, 0).addBox(-1.5f, -1.1f, 4.5f, 3, 3, 3, new CubeDeformation(0.12f)),
                PartPose.offsetAndRotation(0f, 0.2f, 3.0f, -0.18f, 0f, 0f));

        bodyDef.addOrReplaceChild("ForewingL", CubeListBuilder.create()
                .texOffs(0, 26).addBox(0f, -0.4f, -4.5f, 11, 1, 8)
                .texOffs(0, 35).addBox(9.5f, -0.4f, -5.0f, 4, 1, 5, new CubeDeformation(-0.04f)),
                PartPose.offset(2.2f, -1.2f, -1.2f));
        bodyDef.addOrReplaceChild("ForewingR", CubeListBuilder.create()
                .texOffs(0, 26).mirror().addBox(-11f, -0.4f, -4.5f, 11, 1, 8)
                .texOffs(0, 35).mirror().addBox(-13.5f, -0.4f, -5.0f, 4, 1, 5, new CubeDeformation(-0.04f)),
                PartPose.offset(-2.2f, -1.2f, -1.2f));

        bodyDef.addOrReplaceChild("HindwingL", CubeListBuilder.create()
                .texOffs(0, 42).addBox(0f, -0.3f, 0f, 8, 1, 7)
                .texOffs(30, 42).addBox(2.5f, -0.3f, 6.5f, 3, 1, 4, new CubeDeformation(-0.04f)),
                PartPose.offset(1.8f, -0.8f, 1.2f));
        bodyDef.addOrReplaceChild("HindwingR", CubeListBuilder.create()
                .texOffs(0, 42).mirror().addBox(-8f, -0.3f, 0f, 8, 1, 7)
                .texOffs(30, 42).mirror().addBox(-5.5f, -0.3f, 6.5f, 3, 1, 4, new CubeDeformation(-0.04f)),
                PartPose.offset(-1.8f, -0.8f, 1.2f));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LanternMoth e, float swing, float amount, float age, float yaw, float pitch) {
        float hover = Mth.sin(age * 0.22f);
        float flapSpeed = e.isFlying() ? 0.58f : 0.16f;
        float flapAmp = e.isFlying() ? 0.72f : 0.18f;
        float flap = Mth.sin(age * flapSpeed) * flapAmp;
        float hindFlap = Mth.sin(age * flapSpeed - 0.55f) * (flapAmp * 0.85f);

        body.y = 19.2f + hover * 1.15f;
        body.xRot = 0.08f + Mth.cos(age * 0.22f) * 0.06f + amount * 0.18f;
        body.zRot = Mth.sin(age * 0.14f) * 0.06f;

        head.yRot = Mth.clamp(yaw, -40f, 40f) * Mth.DEG_TO_RAD * 0.55f;
        head.xRot = pitch * Mth.DEG_TO_RAD * 0.35f;

        antennaL.xRot = 0.38f + Mth.sin(age * 0.25f) * 0.12f;
        antennaR.xRot = 0.38f + Mth.cos(age * 0.25f) * 0.12f;

        lanternTail.xRot = -0.18f - hover * 0.08f;

        forewingL.zRot = -0.15f - flap;
        forewingR.zRot = 0.15f + flap;
        forewingL.yRot = -0.08f + flap * 0.12f;
        forewingR.yRot = 0.08f - flap * 0.12f;

        hindwingL.zRot = -0.10f - hindFlap;
        hindwingR.zRot = 0.10f + hindFlap;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        if (this.young) {
            pose.pushPose();
            pose.scale(0.55f, 0.55f, 0.55f);
            pose.translate(0.0, 1.25, 0.0);
            root.render(pose, buffer, light, overlay, color);
            pose.popPose();
        } else {
            root.render(pose, buffer, light, overlay, color);
        }
    }
}
