package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.Fieldweaver;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class FieldweaverModel extends EntityModel<Fieldweaver> {
    private final ModelPart root, body, skirt1, skirt2, skirt3, head, armR, armL, staff, halo;

    public FieldweaverModel() {
        root = createLayer().bakeRoot();
        body = root.getChild("Body");
        skirt1 = body.getChild("Skirt1");
        skirt2 = skirt1.getChild("Skirt2");
        skirt3 = skirt2.getChild("Skirt3");
        head = body.getChild("Head");
        armR = body.getChild("ArmR");
        armL = body.getChild("ArmL");
        staff = armR.getChild("Staff");
        halo = root.getChild("Halo");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var bodyDef = root.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(36, 0).addBox(-4f, -10f, -2.5f, 8, 10, 5).texOffs(98, 25).addBox(-1.5f, -9f, -3f, 3, 7, 1), PartPose.offsetAndRotation(0f, 8f, 0f, 0.06f, 0f, 0f));
        var skirt1Def = bodyDef.addOrReplaceChild("Skirt1", CubeListBuilder.create().texOffs(34, 25).addBox(-4.5f, 0f, -3f, 9, 6, 6), PartPose.offset(0f, 0f, 0f));
        var skirt2Def = skirt1Def.addOrReplaceChild("Skirt2", CubeListBuilder.create().texOffs(0, 25).addBox(-5f, 0f, -3.5f, 10, 5, 7), PartPose.offset(0f, 6f, 0f));
        skirt2Def.addOrReplaceChild("Skirt3", CubeListBuilder.create().texOffs(78, 0).addBox(-5.5f, 0f, -4f, 11, 4, 8), PartPose.offset(0f, 5f, 0f));
        bodyDef.addOrReplaceChild("Mantle", CubeListBuilder.create().texOffs(64, 25).addBox(-5f, -1f, -3.5f, 10, 3, 7).texOffs(28, 37).addBox(-5f, -2f, 1.5f, 2, 1, 2).texOffs(28, 37).addBox(-1f, -2f, 1.5f, 2, 1, 2).texOffs(28, 37).addBox(3f, -2f, 1.5f, 2, 1, 2), PartPose.offset(0f, -10f, 0f));
        bodyDef.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(4, 0).addBox(-4f, -8f, -4f, 8, 8, 8, new CubeDeformation(0.05f)).texOffs(106, 25).addBox(-1.5f, -10f, -1f, 3, 2, 4), PartPose.offset(0f, -10f, -0.5f));
        var armRDef = bodyDef.addOrReplaceChild("ArmR", CubeListBuilder.create().texOffs(62, 0).addBox(-3f, 0f, -2f, 4, 9, 4).texOffs(0, 37).addBox(-2.5f, 9f, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(-5f, -9f, 0f, -1.08f, 0f, 0.1f));
        bodyDef.addOrReplaceChild("ArmL", CubeListBuilder.create().texOffs(62, 0).mirror().addBox(-1f, 0f, -2f, 4, 9, 4).texOffs(0, 37).mirror().addBox(-0.5f, 9f, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(5f, -9f, 0f, 0f, 0f, -0.1f));
        armRDef.addOrReplaceChild("Staff", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, -14f, -0.5f, 1, 24, 1).texOffs(36, 37).addBox(-2.5f, -18f, -0.5f, 5, 1, 1).texOffs(36, 37).addBox(-2.5f, -14f, -0.5f, 5, 1, 1, new CubeDeformation(0.05f)).texOffs(20, 37).addBox(-2.5f, -17f, -0.5f, 1, 3, 1).texOffs(20, 37).addBox(1.5f, -17f, -0.5f, 1, 3, 1).texOffs(12, 37).addBox(-1f, -16.5f, -1f, 2, 2, 2), PartPose.offsetAndRotation(-1f, 10.5f, -1f, 0.9f, 0f, 0f));
        root.addOrReplaceChild("Halo", CubeListBuilder.create().texOffs(24, 37).addBox(-0.5f, -1.5f, -8.5f, 1, 3, 1).texOffs(24, 37).addBox(-0.5f, -1.5f, 7.5f, 1, 3, 1).texOffs(24, 37).addBox(-8.5f, -1.5f, -0.5f, 1, 3, 1).texOffs(24, 37).addBox(7.5f, -1.5f, -0.5f, 1, 3, 1), PartPose.offset(0f, 6f, 0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(Fieldweaver e, float swing, float amount, float age, float yaw, float pitch) {
        float cast = AnimUtil.castCurve(e.castProgress(age - e.tickCount));
        float bob = Mth.sin(age * .1f) * 1.25f;
        float weave = Mth.sin(age * .35f);

        body.y = 8f + bob - cast * 1.1f;
        body.xRot = .06f + .15f * amount - .1f * cast;
        body.zRot = Mth.sin(age * .06f) * .04f;

        halo.y = 6f + bob * .8f - cast * 2.2f;
        halo.yRot = age * .06f + cast * 1.6f;
        halo.xRot = .08f + .26f * cast * Mth.sin(age * .22f);
        halo.zRot = .22f * cast * Mth.cos(age * .22f);

        head.yRot = Mth.clamp(yaw, -50f, 50f) * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD - .14f * cast;

        armR.xRot = -.18f - 1.75f * cast - Mth.cos(swing * .6662f) * .25f * amount;
        armR.zRot = .1f + .22f * cast;
        float staffPitch = 1.15f * cast;
        staff.xRot = Mth.clamp(staffPitch, .9f, 1.15f);
        armR.xRot += staffPitch - staff.xRot;

        armL.xRot = -.14f - (1.25f + weave * .28f) * cast + Mth.cos(swing * .6662f) * .25f * amount;
        armL.yRot = .25f * cast * Mth.cos(age * .35f);
        armL.zRot = -.1f - .38f * cast;

        skirt1.xRot = .14f * amount + .12f * cast + Mth.sin(age * .11f) * .035f;
        skirt2.xRot = .1f * amount + Mth.sin((age - 4.5f) * .11f) * .055f;
        skirt3.xRot = .14f * amount + Mth.sin((age - 9f) * .11f) * .075f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
