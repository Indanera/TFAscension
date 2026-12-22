package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.RuneSentinel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class RuneSentinelModel extends EntityModel<RuneSentinel> {
    private final ModelPart root, waist, tabard1, tabard2, tassetR, tassetL, legR, legL, torso, head, armR, armL, mace;

    public RuneSentinelModel() {
        root = createLayer().bakeRoot();
        waist = root.getChild("Waist");
        tabard1 = waist.getChild("Tabard1");
        tabard2 = tabard1.getChild("Tabard2");
        tassetR = waist.getChild("TassetR");
        tassetL = waist.getChild("TassetL");
        legR = root.getChild("LegR");
        legL = root.getChild("LegL");
        torso = root.getChild("Torso");
        head = torso.getChild("Head");
        armR = torso.getChild("ArmR");
        armL = torso.getChild("ArmL");
        mace = armR.getChild("Mace");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var waistDef = root.addOrReplaceChild("Waist", CubeListBuilder.create().texOffs(32, 31).addBox(-5f, -1f, -3f, 10, 4, 6, new CubeDeformation(0.06f)), PartPose.offset(0f, 8f, 0f));
        waistDef.addOrReplaceChild("TassetR", CubeListBuilder.create().texOffs(48, 19).addBox(-1f, 0f, -3f, 1, 6, 6, new CubeDeformation(-0.04f)), PartPose.offsetAndRotation(-5f, 1f, 0f, 0f, 0f, 0.22f));
        waistDef.addOrReplaceChild("TassetL", CubeListBuilder.create().texOffs(48, 19).mirror().addBox(0f, 0f, -3f, 1, 6, 6, new CubeDeformation(-0.04f)), PartPose.offsetAndRotation(5f, 1f, 0f, 0f, 0f, -0.22f));
        var tabard1Def = waistDef.addOrReplaceChild("Tabard1", CubeListBuilder.create().texOffs(48, 42).addBox(-3f, 0f, -0.5f, 6, 6, 1), PartPose.offsetAndRotation(0f, 2f, -3.2f, -0.08f, 0f, 0f));
        tabard1Def.addOrReplaceChild("Tabard2", CubeListBuilder.create().texOffs(62, 42).addBox(-3f, 0f, -0.5f, 6, 5, 1, new CubeDeformation(-0.05f)), PartPose.offsetAndRotation(0f, 6f, 0f, -0.06f, 0f, 0f));
        root.addOrReplaceChild("LegR", CubeListBuilder.create().texOffs(84, 31).addBox(-2f, 0f, -2f, 4, 6, 4).texOffs(96, 0).addBox(-2.5f, 6f, -3f, 5, 8, 5).texOffs(114, 42).addBox(-2f, 5f, -3.5f, 4, 3, 1), PartPose.offset(-2.5f, 10f, 0f));
        root.addOrReplaceChild("LegL", CubeListBuilder.create().texOffs(84, 31).mirror().addBox(-2f, 0f, -2f, 4, 6, 4).texOffs(96, 0).mirror().addBox(-2.5f, 6f, -3f, 5, 8, 5).texOffs(114, 42).mirror().addBox(-2f, 5f, -3.5f, 4, 3, 1), PartPose.offset(2.5f, 10f, 0f));
        var torsoDef = root.addOrReplaceChild("Torso", CubeListBuilder.create().texOffs(0, 0).addBox(-6f, -14f, -4f, 12, 11, 8).texOffs(0, 42).addBox(-4f, -3f, -3f, 8, 3, 6).texOffs(28, 42).addBox(-4.5f, -13f, -5f, 9, 7, 1).texOffs(0, 51).addBox(-1.5f, -11.5f, -5.5f, 3, 3, 1), PartPose.offsetAndRotation(0f, 8f, 0f, 0.1f, 0f, 0f));
        torsoDef.addOrReplaceChild("Gorget", CubeListBuilder.create().texOffs(62, 19).addBox(-4.5f, -1f, -4.5f, 9, 2, 9), PartPose.offset(0f, -14f, 0f));
        torsoDef.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(60, 0).addBox(-3.5f, -8f, -3.5f, 7, 8, 7, new CubeDeformation(0.05f)).texOffs(92, 42).addBox(-3f, -5.5f, -4.2f, 6, 4, 1).texOffs(100, 31).addBox(-0.5f, -11f, -3f, 1, 4, 6), PartPose.offset(0f, -14f, -0.5f));
        torsoDef.addOrReplaceChild("ShoulderR", CubeListBuilder.create().texOffs(0, 19).addBox(-4f, -2f, -4f, 6, 4, 8, new CubeDeformation(0.05f)).texOffs(98, 19).addBox(-4.5f, -1f, -3.5f, 1, 4, 7), PartPose.offsetAndRotation(-7f, -12f, 0f, 0f, 0f, 0.3f));
        var armRDef = torsoDef.addOrReplaceChild("ArmR", CubeListBuilder.create().texOffs(0, 31).addBox(-2f, 0f, -2f, 4, 7, 4).texOffs(28, 19).addBox(-2.5f, 7f, -2.5f, 5, 7, 5), PartPose.offset(-7.5f, -11f, 0f));
        torsoDef.addOrReplaceChild("ShoulderL", CubeListBuilder.create().texOffs(0, 19).mirror().addBox(-2f, -2f, -4f, 6, 4, 8, new CubeDeformation(0.05f)).texOffs(98, 19).mirror().addBox(3.5f, -1f, -3.5f, 1, 4, 7), PartPose.offsetAndRotation(7f, -12f, 0f, 0f, 0f, -0.3f));
        var armLDef = torsoDef.addOrReplaceChild("ArmL", CubeListBuilder.create().texOffs(0, 31).mirror().addBox(-2f, 0f, -2f, 4, 7, 4).texOffs(28, 19).mirror().addBox(-2.5f, 7f, -2.5f, 5, 7, 5), PartPose.offset(7.5f, -11f, 0f));
        armRDef.addOrReplaceChild("Mace", CubeListBuilder.create().texOffs(88, 0).addBox(-1f, -3f, -1f, 2, 12, 2).texOffs(64, 31).addBox(-2.5f, 9f, -2.5f, 5, 5, 5).texOffs(76, 42).addBox(-3.5f, 9.5f, -0.5f, 7, 4, 1).texOffs(16, 31).addBox(-0.5f, 9.5f, -3.5f, 1, 4, 7, new CubeDeformation(0.05f)), PartPose.offsetAndRotation(-0.5f, 12.5f, -0.5f, -0.35f, 0f, 0f));
        armLDef.addOrReplaceChild("Shield", CubeListBuilder.create().texOffs(40, 0).addBox(-7f, -8f, -1.5f, 9, 16, 1).texOffs(8, 51).addBox(-7f, -9f, -1.5f, 2, 1, 1).texOffs(8, 51).addBox(-3.5f, -9f, -1.5f, 2, 1, 1).texOffs(8, 51).addBox(0f, -9f, -1.5f, 2, 1, 1).texOffs(106, 42).addBox(-4f, -3f, -2.5f, 3, 4, 1), PartPose.offset(3f, 9f, -5f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(RuneSentinel e, float swing, float amount, float age, float yaw, float pitch) {
        float partial = age - e.tickCount;
        float stride = Mth.cos(swing * .62f) * amount;
        float stomp = Math.abs(Mth.sin(swing * .62f)) * amount;
        float arc = AnimUtil.heavySwing(e.swingProgress(partial));
        boolean slamming = e.isSlamming();
        boolean stunned = e.isStunned();
        float breath = Mth.sin(age * .07f);

        float yShift = (stunned ? 1.1f : -stomp * .9f) + Math.max(0f, -arc) * (slamming ? 1.4f : .5f);
        waist.y = 8f + yShift;
        torso.y = 8f + yShift;
        torso.xRot = .1f + breath * .025f
                + (slamming ? -.32f * Math.max(0f, arc) + .55f * Math.max(0f, -arc) : -.18f * Math.max(0f, arc) + .26f * Math.max(0f, -arc))
                + (stunned ? .38f : 0f);
        torso.yRot = -.26f * arc + stride * .08f;
        torso.zRot = stride * .06f + (stunned ? Mth.sin(age * .14f) * .06f : 0f);

        head.yRot = Mth.clamp(yaw, -50f, 50f) * Mth.DEG_TO_RAD - torso.yRot * .6f;
        head.xRot = pitch * Mth.DEG_TO_RAD + (stunned ? .48f + Mth.sin(age * .18f) * .1f : 0f);

        legR.xRot = stride * .95f;
        legL.xRot = -stride * .95f;

        if (arc != 0f) {
            float lift = slamming ? 2.75f : 2.35f;
            armR.xRot = -.2f - lift * Math.max(0f, arc) + 1.1f * Math.max(0f, -arc);
            armR.zRot = .08f + .22f * Math.max(0f, arc);
            mace.xRot = -.35f - 1.15f * Math.max(0f, arc) + .65f * Math.max(0f, -arc);
        } else {
            armR.xRot = -.12f - stride * .48f + breath * .03f;
            armR.zRot = .06f + (stunned ? .18f : 0f);
            mace.xRot = -.35f + stride * .12f;
        }

        if (stunned) {
            armL.xRot = .22f + Mth.sin(age * .12f) * .05f;
            armL.yRot = .1f;
            armL.zRot = -.38f;
        } else {
            float brace = Math.abs(arc) * .25f;
            armL.xRot = -.58f + stride * .16f - brace;
            armL.yRot = -.38f - brace * .4f;
            armL.zRot = -.04f + brace * .15f;
        }

        tabard1.xRot = -.08f - Math.abs(stride) * .55f + Mth.sin(age * .12f) * .04f;
        tabard2.xRot = -.06f + Mth.sin((age - 4.5f) * .12f) * .06f;
        tassetR.zRot = .22f + Math.max(0f, stride) * .25f + breath * .025f;
        tassetL.zRot = -.22f - Math.max(0f, -stride) * .25f - breath * .025f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
