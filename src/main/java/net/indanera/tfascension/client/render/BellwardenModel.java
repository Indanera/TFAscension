package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.Bellwarden;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class BellwardenModel extends EntityModel<Bellwarden> {
    private final ModelPart root, waist, legR, legL, torso, belfry, bell, clapper, armR, armL;

    public BellwardenModel() {
        root = createLayer().bakeRoot();
        waist = root.getChild("Waist");
        legR = root.getChild("LegR");
        legL = root.getChild("LegL");
        torso = root.getChild("Torso");
        belfry = torso.getChild("Belfry");
        bell = belfry.getChild("Bell");
        clapper = bell.getChild("Clapper");
        armR = torso.getChild("ArmR");
        armL = torso.getChild("ArmL");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("LegR", CubeListBuilder.create().texOffs(50, 56).addBox(-2.5f, 0f, -2.5f, 5, 6, 5).texOffs(92, 27).addBox(-3.5f, 6f, -3.5f, 7, 8, 7), PartPose.offset(-4.5f, 10f, 0f));
        root.addOrReplaceChild("LegL", CubeListBuilder.create().texOffs(50, 56).mirror().addBox(-2.5f, 0f, -2.5f, 5, 6, 5).texOffs(92, 27).mirror().addBox(-3.5f, 6f, -3.5f, 7, 8, 7), PartPose.offset(4.5f, 10f, 0f));
        root.addOrReplaceChild("Waist", CubeListBuilder.create().texOffs(0, 44).addBox(-6f, -2f, -4f, 12, 4, 8), PartPose.offset(0f, 8f, 0f));
        var torsoDef = root.addOrReplaceChild("Torso", CubeListBuilder.create().texOffs(0, 0).addBox(-9f, -16f, -5.5f, 18, 16, 11).texOffs(70, 56).addBox(-6f, -12f, -6.5f, 12, 9, 1), PartPose.offsetAndRotation(0f, 6f, 0f, 0.15f, 0f, 0f));
        var belfryDef = torsoDef.addOrReplaceChild("Belfry", CubeListBuilder.create().texOffs(94, 0).mirror(false).addBox(-7f, -14f, -2f, 2, 14, 4).texOffs(94, 0).mirror().addBox(5f, -14f, -2f, 2, 14, 4).texOffs(0, 56).mirror(false).addBox(-8.5f, -17f, -4f, 17, 3, 8).texOffs(0, 67).mirror(false).addBox(-6f, -19f, -3f, 12, 2, 6), PartPose.offset(0f, -16f, 0f));
        var bellDef = belfryDef.addOrReplaceChild("Bell", CubeListBuilder.create().texOffs(0, 27).addBox(-4f, 0f, -4f, 8, 9, 8).texOffs(40, 44).addBox(-5f, 8f, -5f, 10, 2, 10).texOffs(48, 67).addBox(-2f, -1f, -2f, 4, 1, 4), PartPose.offset(0f, -13f, 0f));
        bellDef.addOrReplaceChild("Clapper", CubeListBuilder.create().texOffs(96, 56).addBox(-0.5f, 0f, -0.5f, 1, 8, 1, new CubeDeformation(0.05f)).texOffs(36, 67).addBox(-1.5f, 8f, -1.5f, 3, 3, 3), PartPose.offset(0f, 2f, 0f));
        torsoDef.addOrReplaceChild("ShoulderR", CubeListBuilder.create().texOffs(32, 27).addBox(-5f, -3f, -5f, 8, 6, 10), PartPose.offsetAndRotation(-10f, -14f, 0f, 0f, 0f, 0.3f));
        torsoDef.addOrReplaceChild("ShoulderL", CubeListBuilder.create().texOffs(32, 27).mirror().addBox(-3f, -3f, -5f, 8, 6, 10), PartPose.offsetAndRotation(10f, -14f, 0f, 0f, 0f, -0.3f));
        torsoDef.addOrReplaceChild("ArmR", CubeListBuilder.create().texOffs(68, 27).addBox(-3f, 0f, -3f, 6, 10, 6).texOffs(58, 0).addBox(-4.5f, 10f, -4.5f, 9, 9, 9).texOffs(80, 44).addBox(-5f, 12f, -5f, 10, 2, 10), PartPose.offsetAndRotation(-11f, -12f, 0f, 0f, 0f, 0.05f));
        torsoDef.addOrReplaceChild("ArmL", CubeListBuilder.create().texOffs(68, 27).mirror().addBox(-3f, 0f, -3f, 6, 10, 6).texOffs(58, 0).mirror().addBox(-4.5f, 10f, -4.5f, 9, 9, 9).texOffs(80, 44).mirror().addBox(-5f, 12f, -5f, 10, 2, 10), PartPose.offsetAndRotation(11f, -12f, 0f, 0f, 0f, -0.05f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(Bellwarden e, float swing, float amount, float age, float yaw, float pitch) {
        float partial = age - e.tickCount;
        float wind = AnimUtil.easeOutCubic(e.windup(partial));
        float ring = e.ring(partial);
        float punch = AnimUtil.heavySwing(e.punchProgress(partial));
        boolean leftPunch = e.isPunchLeft();
        float stride = Mth.cos(swing * .48f) * amount * .82f;
        float stomp = Math.abs(Mth.sin(swing * .48f)) * amount;
        float tremor = wind > 0f ? Mth.sin(age * 1.4f) * .05f * wind : 0f;

        float yShift = -stomp * 1.1f + wind * .8f;
        waist.y = 8f + yShift;
        torso.y = 6f + yShift;
        legR.xRot = stride;
        legL.xRot = -stride;

        float punchSide = leftPunch ? 1f : -1f;
        torso.xRot = .15f - .34f * wind + .14f * ring - .12f * Math.max(0f, punch) + .22f * Math.max(0f, -punch);
        torso.yRot = punchSide * .28f * punch + stride * .08f;
        torso.zRot = stride * .09f + tremor;

        belfry.yRot = Mth.clamp(yaw, -40f, 40f) * Mth.DEG_TO_RAD * .55f;

        if (wind > 0f) {
            bell.zRot = -.68f * wind + tremor * 1.5f;
            bell.xRot = -.15f * wind;
            clapper.zRot = -bell.zRot * .8f;
        } else if (ring > 0f) {
            float damp = ring * ring;
            bell.zRot = .85f * damp * Mth.sin(age * .65f);
            bell.xRot = .12f * damp * Mth.cos(age * .65f);
            clapper.zRot = -1.35f * damp * Mth.sin(age * .65f - .5f);
        } else {
            bell.zRot = stride * .16f + Mth.sin(age * .06f) * .04f;
            bell.xRot = .05f * amount;
            clapper.zRot = -bell.zRot * 1.25f;
        }

        float rSwing = !leftPunch ? punch : 0f;
        float lSwing = leftPunch ? punch : 0f;
        armR.xRot = -.12f - stride * .45f - 1.9f * Math.max(0f, rSwing) + .85f * Math.max(0f, -rSwing) - .45f * wind;
        armL.xRot = -.12f + stride * .45f - 1.9f * Math.max(0f, lSwing) + .85f * Math.max(0f, -lSwing) - .45f * wind;
        armR.zRot = .08f + wind * .78f + tremor + Math.max(0f, rSwing) * .18f;
        armL.zRot = -.08f - wind * .78f - tremor - Math.max(0f, lSwing) * .18f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
