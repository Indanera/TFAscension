package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.HollowCourtier;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class HollowCourtierModel extends EntityModel<HollowCourtier> {
    private final ModelPart root, body, head, capeUpper, capeLower, skirt1, skirt2, skirt3, tailL, tailR;
    private final ModelPart armR, forearmR, rapier, armL, forearmL;

    public HollowCourtierModel() {
        root = createLayer().bakeRoot();
        body = root.getChild("Body");
        head = body.getChild("Head");
        capeUpper = body.getChild("CapeUpper");
        capeLower = capeUpper.getChild("CapeLower");
        skirt1 = body.getChild("Skirt1");
        skirt2 = skirt1.getChild("Skirt2");
        skirt3 = skirt2.getChild("Skirt3");
        tailL = body.getChild("TailL");
        tailR = body.getChild("TailR");
        armR = body.getChild("ArmR");
        forearmR = armR.getChild("ForearmR");
        rapier = forearmR.getChild("Rapier");
        armL = body.getChild("ArmL");
        forearmL = armL.getChild("ForearmL");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var bodyDef = root.addOrReplaceChild("Body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4f, -11f, -2.5f, 8, 11, 5)
                        .texOffs(26, 0).addBox(-1.5f, -10.5f, -3.1f, 3, 6, 1)
                        .texOffs(34, 0).addBox(-1f, -8.2f, -3.5f, 2, 2, 1),
                PartPose.offsetAndRotation(0f, 7.6f, 0f, 0.06f, 0f, 0f));

        bodyDef.addOrReplaceChild("Collar", CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-5f, -2.2f, -2.5f, 10, 3, 6, new CubeDeformation(0.05f))
                        .texOffs(72, 0).addBox(-5.6f, -5.2f, -1.0f, 2, 4, 4)
                        .texOffs(72, 0).mirror().addBox(3.6f, -5.2f, -1.0f, 2, 4, 4)
                        .texOffs(84, 0).addBox(-6.8f, -1.2f, -2.5f, 3, 2, 5, new CubeDeformation(0.12f))
                        .texOffs(84, 0).mirror().addBox(3.8f, -1.2f, -2.5f, 3, 2, 5, new CubeDeformation(0.12f)),
                PartPose.offset(0f, -11f, 0f));

        bodyDef.addOrReplaceChild("Head", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-4f, -8f, -4f, 8, 8, 8, new CubeDeformation(0.08f))
                        .texOffs(32, 16).addBox(-3f, -6.8f, -4.6f, 6, 6, 1)
                        .texOffs(46, 16).addBox(-3.5f, -8.8f, -4.5f, 7, 2, 1)
                        .texOffs(62, 16).addBox(-1f, -11f, -3.5f, 2, 3, 5)
                        .texOffs(76, 16).addBox(-4.4f, -9.2f, -4.2f, 1, 3, 2)
                        .texOffs(76, 16).mirror().addBox(3.4f, -9.2f, -4.2f, 1, 3, 2),
                PartPose.offset(0f, -12.5f, -0.4f));

        var capeUpperDef = bodyDef.addOrReplaceChild("CapeUpper", CubeListBuilder.create()
                        .texOffs(84, 16).addBox(-4.5f, 0f, -0.5f, 9, 9, 1),
                PartPose.offsetAndRotation(0f, -10.8f, 2.7f, 0.16f, 0f, 0f));
        capeUpperDef.addOrReplaceChild("CapeLower", CubeListBuilder.create()
                        .texOffs(104, 16).addBox(-5f, 0f, -0.5f, 10, 9, 1, new CubeDeformation(-0.04f)),
                PartPose.offsetAndRotation(0f, 8.6f, 0f, 0.12f, 0f, 0f));

        var skirt1Def = bodyDef.addOrReplaceChild("Skirt1", CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-4f, 0f, -2.5f, 8, 6, 5, new CubeDeformation(0.05f)),
                PartPose.offset(0f, 0f, 0f));
        var skirt2Def = skirt1Def.addOrReplaceChild("Skirt2", CubeListBuilder.create()
                        .texOffs(26, 32).addBox(-4.5f, 0f, -3f, 9, 5, 6),
                PartPose.offset(0f, 5.8f, 0f));
        skirt2Def.addOrReplaceChild("Skirt3", CubeListBuilder.create()
                        .texOffs(56, 32).addBox(-5f, 0f, -3.5f, 10, 5, 7),
                PartPose.offset(0f, 4.8f, 0f));

        bodyDef.addOrReplaceChild("TailR", CubeListBuilder.create()
                        .texOffs(90, 32).addBox(-2f, 0f, -0.5f, 4, 11, 1, new CubeDeformation(-0.04f)),
                PartPose.offsetAndRotation(-4.2f, -0.4f, 0.3f, 0.08f, -1.18f, 0.12f));
        bodyDef.addOrReplaceChild("TailL", CubeListBuilder.create()
                        .texOffs(90, 32).mirror().addBox(-2f, 0f, -0.5f, 4, 11, 1, new CubeDeformation(-0.04f)),
                PartPose.offsetAndRotation(4.2f, -0.4f, 0.3f, 0.08f, 1.18f, -0.12f));

        var armRDef = bodyDef.addOrReplaceChild("ArmR", CubeListBuilder.create()
                        .texOffs(0, 46).addBox(-1.5f, 0f, -1.5f, 3, 6, 3)
                        .texOffs(12, 46).addBox(-2f, 0.5f, -2f, 4, 3, 4),
                PartPose.offsetAndRotation(-5.2f, -10.2f, 0f, -0.45f, 0f, 0.12f));
        var forearmRDef = armRDef.addOrReplaceChild("ForearmR", CubeListBuilder.create()
                        .texOffs(28, 46).addBox(-1.5f, 0f, -1.5f, 3, 6, 3, new CubeDeformation(-0.05f))
                        .texOffs(40, 46).addBox(-2f, 2.5f, -2f, 4, 3, 4)
                        .texOffs(56, 46).addBox(-1f, 5.5f, -1f, 2, 2, 2),
                PartPose.offsetAndRotation(0f, 5.5f, 0f, -0.42f, 0f, 0f));
        forearmRDef.addOrReplaceChild("Rapier", CubeListBuilder.create()
                        .texOffs(64, 46).addBox(-2.5f, -0.5f, -1.6f, 5, 1, 1)
                        .texOffs(76, 46).addBox(-1.5f, -1.5f, -1.0f, 3, 3, 3, new CubeDeformation(0.09f))
                        .texOffs(64, 52).addBox(-0.5f, -0.5f, -0.5f, 1, 1, 4)
                        .texOffs(96, 44).addBox(-0.5f, -1.0f, -16.5f, 1, 2, 15)
                        .texOffs(74, 52).addBox(-0.5f, -0.5f, -19.5f, 1, 1, 4, new CubeDeformation(-0.04f)),
                PartPose.offset(0f, 6.4f, -0.6f));

        var armLDef = bodyDef.addOrReplaceChild("ArmL", CubeListBuilder.create()
                        .texOffs(0, 46).mirror().addBox(-1.5f, 0f, -1.5f, 3, 6, 3)
                        .texOffs(12, 46).mirror().addBox(-2f, 0.5f, -2f, 4, 3, 4),
                PartPose.offsetAndRotation(5.2f, -10.2f, 0f, 0.22f, 0f, -0.28f));
        armLDef.addOrReplaceChild("ForearmL", CubeListBuilder.create()
                        .texOffs(28, 46).mirror().addBox(-1.5f, 0f, -1.5f, 3, 6, 3, new CubeDeformation(-0.05f))
                        .texOffs(40, 46).mirror().addBox(-2f, 2.5f, -2f, 4, 3, 4)
                        .texOffs(56, 46).mirror().addBox(-1f, 5.5f, -1f, 2, 2, 2)
                        .texOffs(100, 0).addBox(-0.5f, 6.0f, -5.5f, 1, 1, 7),
                PartPose.offsetAndRotation(0f, 5.5f, 0f, -0.68f, 0f, 0f));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(HollowCourtier e, float swing, float amount, float age, float yaw, float pitch) {
        float partial = age - e.tickCount;
        float lunge = AnimUtil.lungeCurve(e.thrustProgress(partial));
        float slash = AnimUtil.slashCurve(e.slashProgress(partial));
        float blink = AnimUtil.easeOutCubic(e.blinkProgress(partial));
        boolean ambush = e.isAmbushing();

        float hover = Mth.sin(age * 0.095f);
        float sway = Mth.sin(age * 0.055f);
        float lungePos = Math.max(0f, lunge);
        float slashAbs = Math.abs(slash);

        body.y = 7.4f + hover * 0.85f + (ambush ? 1.25f : 0f) + blink * 1.4f - lungePos * 0.85f;
        body.xRot = 0.08f + (ambush ? 0.24f : 0f) + 0.18f * amount + 0.30f * lungePos + 0.16f * blink;
        body.yRot = -0.32f + 0.68f * lunge - 0.58f * slash + blink * 0.42f;
        body.zRot = sway * 0.045f - 0.10f * lunge + 0.12f * slash;

        head.yRot = Mth.clamp(yaw, -55f, 55f) * Mth.DEG_TO_RAD - body.yRot * 0.72f;
        head.xRot = pitch * Mth.DEG_TO_RAD - (ambush ? 0.16f : 0f) - 0.15f * lungePos - 0.12f * blink;
        head.zRot = sway * 0.07f * (1f - Math.min(1f, lungePos + slashAbs));

        if (slashAbs > 0.01f) {
            armR.xRot = -0.82f - 0.28f * slashAbs;
            armR.yRot = -0.25f + 1.05f * slash;
            armR.zRot = 0.35f + 0.45f * slash;
            forearmR.xRot = -0.28f + 0.22f * slashAbs;
            forearmR.yRot = 0.25f * slash;
            rapier.xRot = 0.48f + 0.35f * slashAbs;
            rapier.yRot = 0.28f * slash;
        } else {
            float baseShoulderX = ambush ? -0.18f : -0.44f;
            float baseElbowX = ambush ? -0.85f : -0.46f;
            armR.xRot = baseShoulderX - 1.05f * lunge + hover * 0.045f + blink * 0.25f;
            armR.yRot = -0.22f + 0.24f * lunge;
            armR.zRot = 0.14f - 0.10f * lunge + blink * 0.22f;
            forearmR.xRot = baseElbowX + 0.44f * lungePos - 0.28f * Math.min(0f, lunge);
            forearmR.yRot = 0f;
            rapier.xRot = 0.28f + 0.72f * lungePos - 0.24f * Math.min(0f, lunge);
            rapier.yRot = 0f;
        }

        armL.xRot = 0.26f + 0.55f * lungePos - 0.20f * amount - 0.45f * blink + 0.35f * slash;
        armL.yRot = 0.25f + 0.40f * blink;
        armL.zRot = -0.36f - 0.38f * lungePos - 0.52f * blink - (ambush ? 0.22f : 0f) + hover * 0.05f;
        forearmL.xRot = -0.72f + 0.35f * lungePos + 0.25f * blink;

        float cloakBillow = 0.18f + 0.42f * amount + 0.48f * lungePos + 0.65f * blink + (ambush ? 0.24f : 0f);
        capeUpper.xRot = cloakBillow + Mth.sin(age * 0.12f) * 0.06f;
        capeUpper.zRot = -body.yRot * 0.18f;
        capeLower.xRot = 0.14f + 0.28f * amount + 0.32f * blink + Mth.sin((age - 5.0f) * 0.12f) * 0.10f;

        float tailFlare = 0.12f + 0.22f * amount + 0.30f * blink + 0.25f * lungePos;
        tailR.xRot = 0.10f + 0.26f * amount + Mth.sin(age * 0.15f) * 0.08f;
        tailR.zRot = tailFlare + Mth.sin(age * 0.11f) * 0.05f;
        tailL.xRot = 0.10f + 0.26f * amount + Mth.cos(age * 0.15f) * 0.08f;
        tailL.zRot = -tailFlare - Mth.cos(age * 0.11f) * 0.05f;

        float trail = 0.22f * amount + 0.28f * lungePos + 0.20f * blink;
        skirt1.xRot = trail + Mth.sin(age * 0.13f) * 0.045f;
        skirt2.xRot = trail * 0.78f + Mth.sin((age - 4.5f) * 0.13f) * 0.065f;
        skirt3.xRot = trail * 0.92f + Mth.sin((age - 9.0f) * 0.13f) * 0.09f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
