package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.ImprisonedSoul;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class ImprisonedSoulModel extends EntityModel<ImprisonedSoul> {
    private final ModelPart root, torso, head, armR, armL, legR, legL;

    public ImprisonedSoulModel() {
        root = createLayer().bakeRoot();
        torso = root.getChild("Torso");
        head = torso.getChild("Head");
        armR = torso.getChild("ArmR");
        armL = torso.getChild("ArmL");
        legR = root.getChild("LegR");
        legL = root.getChild("LegL");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var torsoDef = root.addOrReplaceChild("Torso", CubeListBuilder.create().texOffs(24, 0).addBox(-3f, -7f, -2f, 6, 7, 4).texOffs(0, 22).addBox(-3.5f, -7.5f, -2.5f, 7, 2, 5).texOffs(12, 12).addBox(-3f, -1f, -2.5f, 6, 4, 5, new CubeDeformation(0.05f)), PartPose.offsetAndRotation(0f, 16f, 0f, 0.22f, 0f, 0f));
        torsoDef.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(0, 0).addBox(-3f, -6f, -3f, 6, 6, 6, new CubeDeformation(0.05f)), PartPose.offsetAndRotation(0f, -7f, 0f, 0.28f, 0f, 0f));
        torsoDef.addOrReplaceChild("ArmR", CubeListBuilder.create().texOffs(0, 12).addBox(-1.5f, 0f, -1.5f, 3, 7, 3, new CubeDeformation(-0.04f)).texOffs(24, 22).addBox(-2f, 5f, -2f, 4, 2, 4, new CubeDeformation(0.09f)).texOffs(40, 22).addBox(-0.5f, 7f, -0.5f, 1, 1, 1), PartPose.offsetAndRotation(-4f, -6f, 0f, 0f, 0f, 2.75f));
        torsoDef.addOrReplaceChild("ArmL", CubeListBuilder.create().texOffs(0, 12).mirror().addBox(-1.5f, 0f, -1.5f, 3, 7, 3, new CubeDeformation(-0.04f)).texOffs(24, 22).mirror().addBox(-2f, 5f, -2f, 4, 2, 4, new CubeDeformation(0.09f)).texOffs(40, 22).mirror().addBox(-0.5f, 7f, -0.5f, 1, 1, 1), PartPose.offsetAndRotation(4f, -6f, 0f, 0f, 0f, -2.75f));
        root.addOrReplaceChild("LegR", CubeListBuilder.create().texOffs(34, 12).addBox(-1.5f, 0f, -1.5f, 3, 5, 3).texOffs(44, 0).addBox(-1.5f, 5f, -1.5f, 3, 3, 7), PartPose.offset(-1.8f, 16f, 0f));
        root.addOrReplaceChild("LegL", CubeListBuilder.create().texOffs(34, 12).mirror().addBox(-1.5f, 0f, -1.5f, 3, 5, 3).texOffs(44, 0).mirror().addBox(-1.5f, 5f, -1.5f, 3, 3, 7), PartPose.offset(1.8f, 16f, 0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(ImprisonedSoul e, float swing, float amount, float age, float yaw, float pitch) {
        float rise = AnimUtil.easeInOut(e.riseProgress(age - e.tickCount));
        float breath = Mth.sin(age * .06f);
        float sway = Mth.sin(age * .038f);

        torso.xRot = Mth.lerp(rise, .22f + breath * .045f, -.18f);
        torso.zRot = (1f - rise) * sway * .04f;
        head.xRot = Mth.lerp(rise, .28f + breath * .06f, -.42f);
        head.yRot = (1f - rise) * Mth.clamp(yaw, -40f, 40f) * Mth.DEG_TO_RAD * .45f;
        head.zRot = (1f - rise) * sway * .05f;

        armR.zRot = Mth.lerp(rise, 2.75f + sway * .03f, .65f);
        armR.xRot = Mth.lerp(rise, -.08f, -.25f);
        armL.zRot = -armR.zRot;
        armL.xRot = armR.xRot;

        legR.xRot = rise * (.25f + Mth.sin(age * .12f) * .06f);
        legL.xRot = rise * (.25f - Mth.sin(age * .12f) * .06f);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
