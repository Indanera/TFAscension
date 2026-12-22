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
    private final ModelPart root, legR, legL, torso, head, apron1, apron2, shoulderR, shoulderL;
    private final ModelPart armR, forearmR, hammer, armL, forearmL, tongs;

    public GloamsmithModel() {
        root = createLayer().bakeRoot();
        legR = root.getChild("LegR");
        legL = root.getChild("LegL");
        torso = root.getChild("Torso");
        head = torso.getChild("Head");
        apron1 = torso.getChild("Apron1");
        apron2 = apron1.getChild("Apron2");
        shoulderR = torso.getChild("ShoulderR");
        shoulderL = torso.getChild("ShoulderL");
        armR = torso.getChild("ArmR");
        forearmR = armR.getChild("ForearmR");
        hammer = forearmR.getChild("Hammer");
        armL = torso.getChild("ArmL");
        forearmL = armL.getChild("ForearmL");
        tongs = forearmL.getChild("Tongs");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        root.addOrReplaceChild("LegR", CubeListBuilder.create()
                .texOffs(64, 26).addBox(-3f, 0f, -3f, 6, 7, 6)
                .texOffs(88, 26).addBox(-3.5f, 6.5f, -4.5f, 7, 5, 8, new CubeDeformation(0.05f)),
                PartPose.offset(-4.2f, 12.5f, 0f));
        root.addOrReplaceChild("LegL", CubeListBuilder.create()
                .texOffs(64, 26).mirror().addBox(-3f, 0f, -3f, 6, 7, 6)
                .texOffs(88, 26).mirror().addBox(-3.5f, 6.5f, -4.5f, 7, 5, 8, new CubeDeformation(0.05f)),
                PartPose.offset(4.2f, 12.5f, 0f));

        var torsoDef = root.addOrReplaceChild("Torso", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8f, -14f, -6f, 16, 14, 12)
                .texOffs(56, 0).addBox(-4f, -11f, -7.2f, 8, 7, 2, new CubeDeformation(0.05f))
                .texOffs(0, 68).addBox(-8.5f, -2.5f, -6.5f, 17, 3, 13, new CubeDeformation(0.05f))
                .texOffs(56, 10).addBox(-6f, -13.5f, 5.5f, 12, 10, 6)
                .texOffs(92, 10).addBox(-6.2f, -22.2f, 6.6f, 3, 9, 3, new CubeDeformation(0.05f))
                .texOffs(92, 10).mirror().addBox(3.2f, -20.8f, 6.6f, 3, 9, 3, new CubeDeformation(0.05f))
                .texOffs(104, 10).addBox(-6.7f, -23.6f, 6.1f, 4, 2, 4)
                .texOffs(104, 10).addBox(2.7f, -22.2f, 6.1f, 4, 2, 4),
                PartPose.offsetAndRotation(0f, 12.5f, 0f, 0.36f, 0f, 0f));

        var apron1Def = torsoDef.addOrReplaceChild("Apron1", CubeListBuilder.create()
                .texOffs(0, 58).addBox(-5f, 0f, -0.5f, 10, 7, 1),
                PartPose.offsetAndRotation(0f, -0.2f, -6.7f, -0.36f, 0f, 0f));
        apron1Def.addOrReplaceChild("Apron2", CubeListBuilder.create()
                .texOffs(22, 58).addBox(-5f, 0f, -0.5f, 10, 6, 1, new CubeDeformation(-0.05f)),
                PartPose.offset(0f, 7f, 0f));

        torsoDef.addOrReplaceChild("Head", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-4f, -7.5f, -4.5f, 8, 8, 8)
                .texOffs(32, 26).addBox(-4.5f, -6.2f, -5.6f, 9, 5, 2, new CubeDeformation(0.05f))
                .texOffs(32, 33).addBox(-3f, -1.2f, -5.4f, 6, 4, 2)
                .texOffs(54, 26).addBox(-5.6f, -11.2f, -2.5f, 2, 5, 2)
                .texOffs(54, 26).mirror().addBox(3.6f, -11.2f, -2.5f, 2, 5, 2),
                PartPose.offsetAndRotation(0f, -13.2f, -4.2f, -0.34f, 0f, 0f));

        torsoDef.addOrReplaceChild("ShoulderR", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-6f, -4f, -4.5f, 8, 5, 9)
                .texOffs(34, 42).addBox(-6.6f, 0.5f, -3.5f, 2, 5, 7, new CubeDeformation(0.05f)),
                PartPose.offsetAndRotation(-8.2f, -12f, 0f, 0f, 0f, 0.30f));
        torsoDef.addOrReplaceChild("ShoulderL", CubeListBuilder.create()
                .texOffs(0, 42).mirror().addBox(-2f, -4f, -4.5f, 8, 5, 9)
                .texOffs(34, 42).mirror().addBox(4.6f, 0.5f, -3.5f, 2, 5, 7, new CubeDeformation(0.05f)),
                PartPose.offsetAndRotation(8.2f, -12f, 0f, 0f, 0f, -0.30f));

        var armRDef = torsoDef.addOrReplaceChild("ArmR", CubeListBuilder.create()
                .texOffs(54, 42).addBox(-4f, -2f, -3f, 6, 8, 6),
                PartPose.offsetAndRotation(-9.5f, -11f, 0f, -0.32f, 0f, 0.08f));
        var forearmRDef = armRDef.addOrReplaceChild("ForearmR", CubeListBuilder.create()
                .texOffs(78, 42).addBox(-3.5f, 0f, -3.5f, 7, 9, 7, new CubeDeformation(0.05f)),
                PartPose.offsetAndRotation(-1f, 6f, 0f, -0.38f, 0f, 0f));
        forearmRDef.addOrReplaceChild("Hammer", CubeListBuilder.create()
                .texOffs(108, 42).addBox(-1f, -4f, -1f, 2, 18, 2)
                .texOffs(60, 68).addBox(-5f, 10.5f, -3.5f, 10, 7, 7)
                .texOffs(94, 68).addBox(-6.6f, 10.0f, -4.0f, 2, 8, 8, new CubeDeformation(0.05f))
                .texOffs(94, 68).mirror().addBox(4.6f, 10.0f, -4.0f, 2, 8, 8, new CubeDeformation(0.05f)),
                PartPose.offsetAndRotation(0f, 7.6f, -1.5f, -1.05f, 0f, 0f));

        var armLDef = torsoDef.addOrReplaceChild("ArmL", CubeListBuilder.create()
                .texOffs(54, 42).mirror().addBox(-2f, -2f, -3f, 6, 8, 6),
                PartPose.offsetAndRotation(9.5f, -11f, 0f, -0.32f, 0f, -0.08f));
        var forearmLDef = armLDef.addOrReplaceChild("ForearmL", CubeListBuilder.create()
                .texOffs(78, 42).mirror().addBox(-3.5f, 0f, -3.5f, 7, 9, 7, new CubeDeformation(0.05f)),
                PartPose.offsetAndRotation(1f, 6f, 0f, -0.35f, 0f, 0f));
        forearmLDef.addOrReplaceChild("Tongs", CubeListBuilder.create()
                .texOffs(44, 58).addBox(-1.6f, 0f, -0.5f, 1, 11, 1)
                .texOffs(44, 58).addBox(0.6f, 0f, -0.5f, 1, 11, 1)
                .texOffs(114, 68).addBox(-2f, 9.6f, -1.5f, 4, 2, 3, new CubeDeformation(0.08f)),
                PartPose.offsetAndRotation(0f, 7.6f, -1.2f, -0.68f, 0f, 0f));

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
        float furnaceHeat = tempered ? Mth.sin(age * 1.15f) * .04f : 0f;

        legR.xRot = stride;
        legL.xRot = -stride;

        torso.y = 12.5f - stomp * .9f + (stunned ? 1.6f : 0f);
        torso.xRot = .36f - .25f * Math.max(0f, smash) + .40f * Math.max(0f, -smash)
                + (stunned ? .42f : 0f) + Mth.sin(age * .07f) * .025f;
        torso.yRot = -.26f * smash + .28f * toss + stride * .07f;
        torso.zRot = stride * .07f + furnaceHeat;

        head.yRot = Mth.clamp(yaw, -45f, 45f) * Mth.DEG_TO_RAD * .75f - torso.yRot * .55f;
        head.xRot = -.34f + pitch * Mth.DEG_TO_RAD * .5f + (stunned ? .36f + Mth.sin(age * .15f) * .09f : 0f);

        armR.xRot = -.32f - stride * .36f - 2.25f * Math.max(0f, smash) + .85f * Math.max(0f, -smash);
        armR.yRot = 0f;
        armR.zRot = .08f + .22f * Math.max(0f, smash) + (stunned ? .28f : 0f);
        forearmR.xRot = -.38f - .42f * Math.max(0f, smash) + .25f * Math.max(0f, -smash);
        hammer.xRot = -1.05f - .45f * Math.max(0f, smash) + .68f * Math.max(0f, -smash);

        armL.xRot = -.32f + stride * .36f - 1.35f * Math.max(0f, toss) + .45f * Math.max(0f, -toss);
        armL.yRot = 0f;
        armL.zRot = -.08f - .18f * Math.max(0f, toss) - (stunned ? .28f : 0f);
        forearmL.xRot = -.35f - .38f * Math.max(0f, toss);
        tongs.xRot = -.68f - .42f * toss;

        shoulderR.zRot = .30f + (tempered ? .08f : 0f);
        shoulderL.zRot = -.30f - (tempered ? .08f : 0f);

        if (e.isSlamming()) {
            float t = e.slamProgress(partial);
            float impactT = (Gloamsmith.SLAM_TICKS - Gloamsmith.SLAM_IMPACT_REMAINING) / (float) Gloamsmith.SLAM_TICKS;
            if (t < impactT) {
                float w = AnimUtil.easeOutCubic(t / impactT);
                torso.y = 12.5f - 1.4f * w;
                torso.xRot = Mth.lerp(w, 0.36f, -0.22f);
                armR.xRot = Mth.lerp(w, -0.32f, -2.55f);
                armR.zRot = 0.28f * w;
                forearmR.xRot = -0.25f;
                hammer.xRot = Mth.lerp(w, -1.05f, -0.55f);
                armL.xRot = Mth.lerp(w, -0.32f, -2.25f);
                armL.zRot = -0.32f * w;
                forearmL.xRot = -0.35f;
                shoulderR.zRot = 0.30f + 0.25f * w;
                shoulderL.zRot = -0.30f - 0.25f * w;
            } else {
                float k = (t - impactT) / (1f - impactT);
                float slam = 1f - AnimUtil.easeInOut(Mth.clamp((k - 0.15f) / 0.85f, 0f, 1f));
                torso.y = 12.5f + 2.2f * slam;
                torso.xRot = Mth.lerp(slam, 0.36f, 0.88f);
                armR.xRot = Mth.lerp(slam, -0.32f, 0.25f);
                forearmR.xRot = -0.15f;
                hammer.xRot = Mth.lerp(slam, -1.05f, -0.25f);
                armL.xRot = Mth.lerp(slam, -0.32f, 0.15f);
                armL.zRot = -0.38f * slam;
            }
        } else if (e.isBellowing()) {
            float t = e.bellowsProgress(partial);
            float roar = t < 0.45f ? -AnimUtil.easeOutCubic(t / 0.45f) : AnimUtil.easeOutCubic((t - 0.45f) / 0.55f);
            float vib = t >= 0.45f ? Mth.sin(age * 1.5f) * 0.05f : 0f;
            torso.xRot = 0.36f - 0.28f * (1f - Math.max(0f, roar)) + 0.20f * Math.max(0f, roar) + vib;
            head.xRot = -0.34f - 0.22f * Math.max(0f, roar);
            armR.xRot = -0.85f;
            armR.zRot = 0.55f + 0.25f * Math.max(0f, roar);
            armL.xRot = -0.95f;
            armL.zRot = -0.55f - 0.25f * Math.max(0f, roar);
            shoulderR.zRot = 0.52f;
            shoulderL.zRot = -0.52f;
        } else if (e.isCharging()) {
            torso.xRot = 0.68f;
            head.xRot = -0.25f;
            armR.xRot = 0.45f;
            armR.zRot = 0.32f;
            armL.xRot = -1.25f;
            armL.zRot = -0.18f;
        }

        apron1.xRot = -.36f - Math.abs(stride) * .45f + Mth.sin(age * .12f) * .04f;
        apron2.xRot = Mth.sin((age - 4.5f) * .12f) * .06f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
