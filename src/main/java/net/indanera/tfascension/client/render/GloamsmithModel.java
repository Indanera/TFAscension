package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.Gloamsmith;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class GloamsmithModel extends EntityModel<Gloamsmith> {
    private final ModelPart root, legR, legL, torso, head, apron1, apron2, armR, armL, hammer, tongs;

    public GloamsmithModel() {
        root = createLayer().bakeRoot();
        legR = root.getChild("LegR");
        legL = root.getChild("LegL");
        torso = root.getChild("Torso");
        head = torso.getChild("Head");
        apron1 = torso.getChild("Apron1");
        apron2 = apron1.getChild("Apron2");
        armR = torso.getChild("ArmR");
        armL = torso.getChild("ArmL");
        hammer = armR.getChild("Hammer");
        tongs = armL.getChild("Tongs");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("LegR", CubeListBuilder.create().texOffs(58, 26).addBox(-3f, 0f, -3f, 6, 7, 6).texOffs(82, 26).addBox(-3.5f, 7f, -4.5f, 7, 4, 8), PartPose.offset(-4f, 13f, 0f));
        root.addOrReplaceChild("LegL", CubeListBuilder.create().texOffs(58, 26).mirror().addBox(-3f, 0f, -3f, 6, 7, 6).texOffs(82, 26).mirror().addBox(-3.5f, 7f, -4.5f, 7, 4, 8), PartPose.offset(4f, 13f, 0f));
        var torsoDef = root.addOrReplaceChild("Torso", CubeListBuilder.create().texOffs(0, 0).addBox(-8f, -14f, -6f, 16, 14, 12).texOffs(78, 39).addBox(-4f, -10f, -7f, 8, 6, 1).texOffs(28, 39).addBox(-6f, -20f, 3f, 3, 8, 3, new CubeDeformation(0.05f)).texOffs(44, 39).addBox(3f, -18f, 3f, 3, 6, 3, new CubeDeformation(0.05f)).texOffs(32, 51).addBox(-6.5f, -21f, 2.5f, 4, 1, 4).texOffs(32, 51).addBox(2.5f, -19f, 2.5f, 4, 1, 4), PartPose.offsetAndRotation(0f, 13f, 0f, 0.45f, 0f, 0f));
        var apron1Def = torsoDef.addOrReplaceChild("Apron1", CubeListBuilder.create().texOffs(56, 39).addBox(-5f, 0f, -0.5f, 10, 6, 1), PartPose.offsetAndRotation(0f, 0f, -6.2f, -0.45f, 0f, 0f));
        apron1Def.addOrReplaceChild("Apron2", CubeListBuilder.create().texOffs(96, 39).addBox(-5f, 0f, -0.5f, 10, 5, 1), PartPose.offset(0f, 6f, 0f));
        torsoDef.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(30, 26).addBox(-3.5f, -6f, -4f, 7, 6, 7).texOffs(14, 51).addBox(-4f, -5f, -5f, 8, 4, 1).texOffs(0, 51).addBox(-2.5f, 0f, -5f, 5, 4, 2), PartPose.offsetAndRotation(0f, -13f, -4f, -0.4f, 0f, 0f));
        torsoDef.addOrReplaceChild("ShoulderR", CubeListBuilder.create().texOffs(0, 26).addBox(-5f, -4f, -4f, 7, 5, 8), PartPose.offsetAndRotation(-8f, -12f, 0f, 0f, 0f, 0.35f));
        torsoDef.addOrReplaceChild("ShoulderL", CubeListBuilder.create().texOffs(0, 26).mirror().addBox(-2f, -4f, -4f, 7, 5, 8), PartPose.offsetAndRotation(8f, -12f, 0f, 0f, 0f, -0.35f));
        var armRDef = torsoDef.addOrReplaceChild("ArmR", CubeListBuilder.create().texOffs(84, 0).addBox(-4f, -2f, -3f, 6, 10, 6).texOffs(56, 0).addBox(-4.5f, 8f, -3.5f, 7, 9, 7), PartPose.offsetAndRotation(-9f, -11f, 0f, -0.45f, 0f, 0.05f));
        var armLDef = torsoDef.addOrReplaceChild("ArmL", CubeListBuilder.create().texOffs(84, 0).mirror().addBox(-2f, -2f, -3f, 6, 10, 6).texOffs(56, 0).mirror().addBox(-2.5f, 8f, -3.5f, 7, 9, 7), PartPose.offsetAndRotation(9f, -11f, 0f, -0.45f, 0f, -0.05f));
        armRDef.addOrReplaceChild("Hammer", CubeListBuilder.create().texOffs(108, 0).addBox(-1f, -2f, -1f, 2, 14, 2).texOffs(0, 39).addBox(-4f, 10f, -3f, 8, 6, 6), PartPose.offsetAndRotation(-1f, 15f, 0f, -1.1f, 0f, 0f));
        armLDef.addOrReplaceChild("Tongs", CubeListBuilder.create().texOffs(40, 39).addBox(-1.5f, 0f, -0.5f, 1, 10, 1).texOffs(40, 39).addBox(0.5f, 0f, -0.5f, 1, 10, 1).texOffs(48, 51).addBox(-1.5f, 9f, -1.5f, 3, 2, 3, new CubeDeformation(0.05f)), PartPose.offsetAndRotation(1f, 15f, 0f, -0.7f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(Gloamsmith e, float swing, float amount, float age, float yaw, float pitch) {
        float partial = age - e.tickCount;
        float smash = AnimUtil.heavySwing(e.hammerProgress(partial));
        float toss = AnimUtil.lungeCurve(e.throwProgress(partial));
        float stride = Mth.cos(swing * .52f) * amount * .72f;
        float stomp = Math.abs(Mth.sin(swing * .52f)) * amount;
        boolean stunned = e.isStunned();
        boolean tempered = e.isTempered();
        float furnaceHeat = tempered ? Mth.sin(age * 1.1f) * .035f : 0f;

        legR.xRot = stride;
        legL.xRot = -stride;

        torso.y = 13f - stomp * .85f + (stunned ? 1.2f : 0f);
        torso.xRot = .45f - .26f * Math.max(0f, smash) + .42f * Math.max(0f, -smash)
                + (stunned ? .38f : 0f) + Mth.sin(age * .07f) * .025f;
        torso.yRot = -.24f * smash + .28f * toss + stride * .07f;
        torso.zRot = stride * .07f + furnaceHeat;

        head.yRot = Mth.clamp(yaw, -45f, 45f) * Mth.DEG_TO_RAD * .75f - torso.yRot * .55f;
        head.xRot = -.4f + pitch * Mth.DEG_TO_RAD * .5f + (stunned ? .32f + Mth.sin(age * .15f) * .08f : 0f);

        armR.xRot = -.45f - stride * .4f - 2.65f * Math.max(0f, smash) + .95f * Math.max(0f, -smash);
        armR.zRot = .08f + .22f * Math.max(0f, smash) + (stunned ? .25f : 0f);
        hammer.xRot = -1.1f - .45f * Math.max(0f, smash) + .75f * Math.max(0f, -smash);

        armL.xRot = -.45f + stride * .4f - 1.55f * Math.max(0f, toss) + .55f * Math.max(0f, -toss);
        armL.zRot = -.08f - .18f * Math.max(0f, toss) - (stunned ? .25f : 0f);
        tongs.xRot = -.7f - .45f * toss;

        apron1.xRot = -.45f - Math.abs(stride) * .45f + Mth.sin(age * .12f) * .04f;
        apron2.xRot = Mth.sin((age - 4.5f) * .12f) * .06f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
