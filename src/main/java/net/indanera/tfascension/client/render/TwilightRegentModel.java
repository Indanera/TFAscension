package net.indanera.tfascension.client.render;

import net.indanera.tfascension.entity.TwilightRegent;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class TwilightRegentModel extends EntityModel<AscensionRenderState<TwilightRegent>> {
    private final ModelPart body, skirt1, skirt2, skirt3, frontTasset, cape1, cape2, cape3, sideMantleR, sideMantleL;
    private final ModelPart shoulderR, shoulderL, head, crown, armR, forearmR, armL, forearmL, scepter, runeRing, outerHalo;

    public TwilightRegentModel() {
        super(createLayer().bakeRoot());
        body = root.getChild("Body");
        skirt1 = body.getChild("Skirt1");
        skirt2 = skirt1.getChild("Skirt2");
        skirt3 = skirt2.getChild("Skirt3");
        frontTasset = body.getChild("FrontTasset");
        cape1 = body.getChild("Cape1");
        cape2 = cape1.getChild("Cape2");
        cape3 = cape2.getChild("Cape3");
        sideMantleR = body.getChild("SideMantleR");
        sideMantleL = body.getChild("SideMantleL");
        shoulderR = body.getChild("ShoulderR");
        shoulderL = body.getChild("ShoulderL");
        head = body.getChild("Head");
        crown = head.getChild("Crown");
        armR = body.getChild("ArmR");
        forearmR = armR.getChild("ForearmR");
        scepter = forearmR.getChild("Scepter");
        armL = body.getChild("ArmL");
        forearmL = armL.getChild("ForearmL");
        runeRing = body.getChild("RuneRing");
        outerHalo = body.getChild("OuterHalo");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var bodyDef = root.addOrReplaceChild("Body", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-5.5f, -13f, -3.5f, 11, 13, 7)
                .texOffs(36, 18).addBox(-4.5f, -12.2f, -4.4f, 9, 9, 2, new CubeDeformation(0.04f))
                .texOffs(36, 29).addBox(-6f, -2.2f, -4f, 12, 3, 8, new CubeDeformation(0.05f))
                .texOffs(114, 18).addBox(-1.5f, -10.2f, -5.0f, 3, 3, 1),
                PartPose.offsetAndRotation(0f, 2f, 0f, 0.04f, 0f, 0f));

        bodyDef.addOrReplaceChild("Collar", CubeListBuilder.create()
                .texOffs(76, 18).addBox(-5f, -1.6f, -3.2f, 10, 2, 6)
                .texOffs(108, 18).addBox(-5.2f, -5.6f, 2.2f, 2, 5, 1)
                .texOffs(108, 18).addBox(3.2f, -5.6f, 2.2f, 2, 5, 1)
                .texOffs(108, 18).addBox(-1f, -6.5f, 2.6f, 2, 5, 1),
                PartPose.offset(0f, -13f, 0f));

        var skirt1Def = bodyDef.addOrReplaceChild("Skirt1", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-5.5f, 0f, -3.5f, 11, 8, 7, new CubeDeformation(0.05f))
                .texOffs(90, 40).addBox(-6.2f, 0.2f, -2.5f, 3, 11, 1)
                .texOffs(90, 40).mirror().addBox(3.2f, 0.2f, -2.5f, 3, 11, 1),
                PartPose.offset(0f, 0f, 0f));
        var skirt2Def = skirt1Def.addOrReplaceChild("Skirt2", CubeListBuilder.create()
                .texOffs(36, 40).addBox(-6.5f, 0f, -4.5f, 13, 7, 9),
                PartPose.offset(0f, 8f, 0f));
        skirt2Def.addOrReplaceChild("Skirt3", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-7.5f, 0f, -5.5f, 15, 7, 11),
                PartPose.offset(0f, 7f, 0f));
        bodyDef.addOrReplaceChild("FrontTasset", CubeListBuilder.create()
                .texOffs(80, 40).addBox(-2f, 0f, -0.5f, 4, 10, 1, new CubeDeformation(0.08f)),
                PartPose.offset(0f, 0.2f, -4.3f));

        var cape1Def = bodyDef.addOrReplaceChild("Cape1", CubeListBuilder.create()
                .texOffs(52, 56).addBox(-7f, 0f, 0f, 14, 10, 1),
                PartPose.offsetAndRotation(0f, -11.5f, 3.8f, 0.14f, 0f, 0f));
        var cape2Def = cape1Def.addOrReplaceChild("Cape2", CubeListBuilder.create()
                .texOffs(82, 56).addBox(-7.5f, 0f, 0f, 15, 10, 1, new CubeDeformation(-0.04f)),
                PartPose.offset(0f, 10f, 0f));
        cape2Def.addOrReplaceChild("Cape3", CubeListBuilder.create()
                .texOffs(52, 68).addBox(-8f, 0f, 0f, 16, 8, 1, new CubeDeformation(-0.08f)),
                PartPose.offset(0f, 10f, 0f));

        bodyDef.addOrReplaceChild("SideMantleR", CubeListBuilder.create()
                .texOffs(114, 56).addBox(-4f, 0f, 0f, 4, 16, 1),
                PartPose.offsetAndRotation(-6.6f, -11f, 2.8f, 0.15f, -0.2f, 0.18f));
        bodyDef.addOrReplaceChild("SideMantleL", CubeListBuilder.create()
                .texOffs(114, 56).mirror().addBox(0f, 0f, 0f, 4, 16, 1),
                PartPose.offsetAndRotation(6.6f, -11f, 2.8f, 0.15f, 0.2f, -0.18f));

        bodyDef.addOrReplaceChild("ShoulderR", CubeListBuilder.create()
                .texOffs(0, 76).addBox(-5.2f, -2.6f, -4.5f, 7, 4, 9)
                .texOffs(32, 76).addBox(-6.0f, 0.8f, -4.5f, 2, 4, 9, new CubeDeformation(0.05f))
                .texOffs(54, 76).addBox(-5.12f, -6.5f, -2.8f, 2, 5, 2)
                .texOffs(54, 76).addBox(-5.12f, -5.5f, 1.0f, 2, 5, 2),
                PartPose.offsetAndRotation(-6.6f, -12.2f, 0f, 0f, 0f, 0.24f));
        bodyDef.addOrReplaceChild("ShoulderL", CubeListBuilder.create()
                .texOffs(0, 76).mirror().addBox(-1.8f, -2.6f, -4.5f, 7, 4, 9)
                .texOffs(32, 76).mirror().addBox(4.0f, 0.8f, -4.5f, 2, 4, 9, new CubeDeformation(0.05f))
                .texOffs(54, 76).mirror().addBox(3.12f, -6.5f, -2.8f, 2, 5, 2)
                .texOffs(54, 76).mirror().addBox(3.12f, -5.5f, 1.0f, 2, 5, 2),
                PartPose.offsetAndRotation(6.6f, -12.2f, 0f, 0f, 0f, -0.24f));

        var armRDef = bodyDef.addOrReplaceChild("ArmR", CubeListBuilder.create()
                .texOffs(64, 78).addBox(-2.5f, 0f, -2f, 4, 7, 4),
                PartPose.offsetAndRotation(-7.2f, -10.5f, 0f, -0.22f, 0f, 0.08f));
        var forearmRDef = armRDef.addOrReplaceChild("ForearmR", CubeListBuilder.create()
                .texOffs(80, 78).addBox(-2f, 0f, -2f, 4, 7, 4, new CubeDeformation(-0.05f))
                .texOffs(96, 78).addBox(-2.5f, 4.4f, -2.5f, 5, 3, 5, new CubeDeformation(0.05f)),
                PartPose.offsetAndRotation(-0.5f, 6.4f, 0f, -0.45f, 0f, 0f));
        forearmRDef.addOrReplaceChild("Scepter", scepterGlaive(), PartPose.offsetAndRotation(0f, 6.2f, -1.2f, 1.08f, 0f, 0f));

        var armLDef = bodyDef.addOrReplaceChild("ArmL", CubeListBuilder.create()
                .texOffs(64, 78).mirror().addBox(-1.5f, 0f, -2f, 4, 7, 4),
                PartPose.offsetAndRotation(7.2f, -10.5f, 0f, -0.18f, 0f, -0.08f));
        armLDef.addOrReplaceChild("ForearmL", CubeListBuilder.create()
                .texOffs(80, 78).mirror().addBox(-2f, 0f, -2f, 4, 7, 4, new CubeDeformation(-0.05f))
                .texOffs(96, 78).mirror().addBox(-2.5f, 4.4f, -2.5f, 5, 3, 5, new CubeDeformation(0.05f)),
                PartPose.offsetAndRotation(0.5f, 6.4f, 0f, -0.35f, 0f, 0f));

        var headDef = bodyDef.addOrReplaceChild("Head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5f, -9f, -4.5f, 9, 9, 9)
                .texOffs(0, 104).addBox(-5.0f, -8.3f, -5.4f, 10, 2, 2, new CubeDeformation(0.05f))
                .texOffs(24, 104).addBox(-1.0f, -7.8f, -5.6f, 2, 4, 1)
                .texOffs(60, 104).addBox(-1.0f, -9.2f, -5.8f, 2, 2, 1, new CubeDeformation(0.06f))
                .texOffs(30, 104).addBox(-5.1f, -6.5f, -5.1f, 2, 6, 5, new CubeDeformation(0.04f))
                .texOffs(30, 104).mirror().addBox(3.1f, -6.5f, -5.1f, 2, 6, 5, new CubeDeformation(0.04f))
                .texOffs(44, 104).addBox(-3.0f, -2.8f, -5.2f, 6, 3, 2, new CubeDeformation(0.05f))
                .texOffs(68, 104).addBox(-4.5f, -9.4f, -3.5f, 9, 2, 8, new CubeDeformation(0.08f)),
                PartPose.offset(0f, -13.2f, -0.5f));
        headDef.addOrReplaceChild("HornL", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-1f, -5.5f, -1f, 2, 6, 2)
                .texOffs(104, 104).addBox(-0.8f, -10.0f, 0.2f, 2, 5, 2, new CubeDeformation(-0.15f)),
                PartPose.offsetAndRotation(4.6f, -7.8f, -1.0f, -0.35f, -0.18f, 0.42f));
        headDef.addOrReplaceChild("HornR", CubeListBuilder.create()
                .texOffs(94, 0).mirror().addBox(-1f, -5.5f, -1f, 2, 6, 2)
                .texOffs(104, 104).mirror().addBox(-1.2f, -10.0f, 0.2f, 2, 5, 2, new CubeDeformation(-0.15f)),
                PartPose.offsetAndRotation(-4.6f, -7.8f, -1.0f, -0.35f, 0.18f, -0.42f));
        var crownDef = headDef.addOrReplaceChild("Crown", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-4.5f, -1.5f, -4.5f, 9, 2, 9)
                .texOffs(72, 0).addBox(-1f, -6.5f, -4.9f, 2, 6, 1),
                PartPose.offset(0f, -10.6f, 0f));
        crownDef.addOrReplaceChild("Tine0", CubeListBuilder.create().texOffs(78, 0).addBox(-0.5f, -5f, -0.5f, 1, 5, 1), PartPose.offset(-3.6f, -1.5f, -3.6f));
        crownDef.addOrReplaceChild("Tine1", CubeListBuilder.create().texOffs(82, 0).addBox(-0.5f, -5f, -0.5f, 1, 5, 1), PartPose.offset(3.6f, -1.5f, -3.6f));
        crownDef.addOrReplaceChild("Tine2", CubeListBuilder.create().texOffs(86, 0).addBox(-0.5f, -5f, -0.5f, 1, 5, 1), PartPose.offset(-3.6f, -1.5f, 3.6f));
        crownDef.addOrReplaceChild("Tine3", CubeListBuilder.create().texOffs(90, 0).addBox(-0.5f, -5f, -0.5f, 1, 5, 1), PartPose.offset(3.6f, -1.5f, 3.6f));

        var runeRingDef = bodyDef.addOrReplaceChild("RuneRing", CubeListBuilder.create(), PartPose.offset(0f, -14.5f, 6.4f));
        runeRingDef.addOrReplaceChild("Halo0", CubeListBuilder.create().texOffs(42, 92).addBox(-1f, -3f, -0.5f, 2, 6, 1), PartPose.offset(0f, -12.5f, 0f));
        runeRingDef.addOrReplaceChild("Halo1", CubeListBuilder.create().texOffs(48, 92).addBox(-1f, -3f, -0.5f, 2, 6, 1), PartPose.offset(12.5f, 0f, 0f));
        runeRingDef.addOrReplaceChild("Halo2", CubeListBuilder.create().texOffs(54, 92).addBox(-1f, -3f, -0.5f, 2, 6, 1), PartPose.offset(0f, 12.5f, 0f));
        runeRingDef.addOrReplaceChild("Halo3", CubeListBuilder.create().texOffs(60, 92).addBox(-1f, -3f, -0.5f, 2, 6, 1), PartPose.offset(-12.5f, 0f, 0f));

        var outerHaloDef = bodyDef.addOrReplaceChild("OuterHalo", CubeListBuilder.create(), PartPose.offset(0f, -14.5f, 7.6f));
        for (int i = 0; i < 8; i++) {
            float a = i * Mth.TWO_PI / 8f + Mth.PI / 8f;
            float r = (i % 2 == 0) ? 17.5f : 15.8f;
            CubeListBuilder shard = (i % 2 == 0)
                    ? CubeListBuilder.create().texOffs(68, 92).addBox(-1f, -2f, -0.5f, 2, 4, 1)
                    : CubeListBuilder.create().texOffs(74, 92).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(0.04f));
            outerHaloDef.addOrReplaceChild("Outer" + i, shard,
                    PartPose.offsetAndRotation(Mth.cos(a) * r, Mth.sin(a) * r, 0f, 0f, 0f, a + Mth.HALF_PI));
        }

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static CubeListBuilder scepterGlaive() {
        return CubeListBuilder.create()
                .texOffs(120, 76).addBox(-0.5f, -24f, -0.5f, 1, 30, 1)
                .texOffs(0, 92).addBox(-3.5f, -24.5f, -0.5f, 7, 2, 1, new CubeDeformation(0.06f))
                .texOffs(16, 92).addBox(-4.2f, -31.5f, -0.5f, 2, 8, 1)
                .texOffs(16, 92).mirror().addBox(2.2f, -31.5f, -0.5f, 2, 8, 1)
                .texOffs(24, 92).addBox(-1.5f, -29.2f, -1.5f, 3, 3, 3)
                .texOffs(36, 92).addBox(-0.5f, -34.5f, -0.5f, 1, 5, 1);
    }

    private void setScepterPitch(float pitch) {
        scepter.xRot = Mth.clamp(pitch, 0.95f, 1.65f);
        forearmR.xRot += (pitch - scepter.xRot) * 0.6f;
        armR.xRot += (pitch - scepter.xRot) * 0.4f;
    }

    public void setupSeatedPose(float age) {
        float breath = Mth.sin(age * .035f);
        body.y = 6.5f + breath * .18f;
        body.xRot = .05f + breath * .015f;
        body.yRot = 0f;
        body.zRot = 0f;

        head.yRot = Mth.sin(age * .02f) * .04f;
        head.xRot = .20f + breath * .02f;
        crown.y = -10.6f + Mth.sin(age * .06f) * .35f;
        crown.yRot = Mth.sin(age * .025f) * .06f;

        armR.xRot = -.38f;
        armR.yRot = .08f;
        armR.zRot = .14f;
        forearmR.xRot = -.35f;
        scepter.xRot = 1.05f;
        scepter.zRot = -.06f;

        armL.xRot = -.42f;
        armL.yRot = -.12f;
        armL.zRot = -.22f;
        forearmL.xRot = -.35f;

        shoulderR.zRot = .24f;
        shoulderL.zRot = -.24f;

        skirt1.xRot = -.95f;
        skirt2.xRot = .85f;
        skirt3.xRot = .12f;
        frontTasset.xRot = -.88f;

        cape1.xRot = .08f;
        cape2.xRot = .02f;
        cape3.xRot = 0f;
        sideMantleR.xRot = .1f;
        sideMantleR.yRot = -.15f;
        sideMantleR.zRot = .22f;
        sideMantleL.xRot = .1f;
        sideMantleL.yRot = .15f;
        sideMantleL.zRot = -.22f;

        runeRing.zRot = age * .012f;
        runeRing.xRot = 0f;
        runeRing.xScale = runeRing.yScale = runeRing.zScale = 1f;
        outerHalo.zRot = -age * .008f;
        outerHalo.xRot = 0f;
        outerHalo.xScale = outerHalo.yScale = outerHalo.zScale = 0.92f;
    }

    @Override
    public void setupAnim(AscensionRenderState<TwilightRegent> state) {
        super.setupAnim(state);
        if (state.seated) {
            setupSeatedPose(state.ageInTicks);
            return;
        }
        TwilightRegent e = state.entity;
        if (e == null) {
            return;
        }
        float swing = state.walkAnimationPos, amount = state.walkAnimationSpeed, age = state.ageInTicks;
        float yaw = state.yRot, pitch = state.xRot;
        float partial = age - e.tickCount;
        int phase = e.phase();
        boolean hovering = phase >= 2;
        float breath = Mth.sin(age * .07f);

        float cast = AnimUtil.castCurve(e.castProgress(partial));
        int style = e.castStyle();
        float strike = AnimUtil.heavySwing(e.swingProgress(partial));
        float transition = AnimUtil.castCurve(e.transitionProgress(partial));

        body.yRot = 0f;
        body.zRot = 0f;
        armR.yRot = 0f;
        armL.yRot = 0f;
        forearmR.xRot = -0.42f;
        forearmR.yRot = 0f;
        forearmR.zRot = 0f;
        forearmL.xRot = -0.35f;
        forearmL.yRot = 0f;
        forearmL.zRot = 0f;
        scepter.zRot = 0f;
        crown.y = -10.6f + Mth.sin(age * .09f) * (hovering ? .65f : .32f);
        crown.yRot = 0f;

        float haloScale = phase == 3 ? 1.18f : phase == 2 ? 1.08f : 0.95f;
        runeRing.xScale = runeRing.yScale = runeRing.zScale = haloScale;
        outerHalo.xScale = outerHalo.yScale = outerHalo.zScale = haloScale;

        if (e.isAwakening()) {
            float t = AnimUtil.easeInOut(e.awakenProgress(partial));
            body.y = Mth.lerp(t, 5.5f, 1.5f);
            body.xRot = Mth.lerp(t, .18f, -.04f);
            head.yRot = yaw * Mth.DEG_TO_RAD * t;
            head.xRot = Mth.lerp(t, .32f, -.12f);
            armR.xRot = Mth.lerp(t, -.35f, -0.95f);
            armR.zRot = Mth.lerp(t, .12f, .44f);
            forearmR.xRot = Mth.lerp(t, -.3f, -.55f);
            armL.xRot = Mth.lerp(t, -.45f, -.85f);
            armL.zRot = Mth.lerp(t, -.18f, -.48f);
            forearmL.xRot = Mth.lerp(t, -.3f, -.5f);
            scepter.xRot = Mth.lerp(t, 1.0f, 1.25f);
            crown.yRot = t * 1.6f;
            runeRing.zRot = age * .03f + t * 2.0f;
            outerHalo.zRot = -age * .02f - t * 1.4f;
            runeRing.xRot = .18f * t;
            outerHalo.xRot = -.14f * t;
            animateCloth(amount, age, true, .55f * t);
            shoulderR.zRot = .24f + .22f * t;
            shoulderL.zRot = -.24f - .22f * t;
            return;
        }

        if (e.isCrownFalling()) {
            float cf = e.crownFallProgress(partial);
            float pulse = Mth.sin(age * .45f);
            body.y = -2.0f + Mth.sin(age * .14f) * 1.3f;
            body.xRot = -.18f - .08f * cf;
            head.yRot = yaw * Mth.DEG_TO_RAD * .35f;
            head.xRot = -.40f - .12f * cf + pulse * .04f;
            armR.xRot = -2.25f - .2f * cf;
            armR.yRot = -.15f;
            armR.zRot = .45f + .16f * cf;
            forearmR.xRot = -0.35f;
            scepter.xRot = 1.65f;
            armL.xRot = -2.15f - .2f * cf;
            armL.yRot = .15f;
            armL.zRot = -.45f - .16f * cf;
            forearmL.xRot = -0.35f;
            crown.y = -12.0f - 2.8f * cf + pulse * .45f;
            crown.yRot = age * (.24f + .38f * cf);
            runeRing.zRot = age * (.14f + .22f * cf);
            outerHalo.zRot = -age * (.10f + .18f * cf);
            runeRing.xRot = .25f * Mth.sin(age * .15f);
            outerHalo.xRot = -.22f * Mth.cos(age * .15f);
            outerHalo.xScale = outerHalo.yScale = outerHalo.zScale = 1.25f + 0.35f * cf;
            shoulderR.zRot = .45f;
            shoulderL.zRot = -.45f;
            animateCloth(amount, age, true, .75f + .25f * cf);
            return;
        }

        float stride = Mth.cos(swing * .6662f) * amount;
        body.y = 2f + (hovering ? Mth.sin(age * .09f) * 1.8f - 1.5f : Math.abs(stride) * .6f);
        body.xRot = .04f + .15f * amount + breath * .02f;
        head.yRot = Mth.clamp(yaw, -55f, 55f) * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD * .65f + e.headTilt(partial);

        if (e.isCharging()) {
            body.xRot = .46f;
            body.yRot = Mth.sin(age * .4f) * .12f;
            head.xRot = -.26f;
            armR.xRot = .42f;
            armR.zRot = .38f;
            forearmR.xRot = -.25f;
            scepter.xRot = 1.0f;
            armL.xRot = .42f;
            armL.zRot = -.38f;
            forearmL.xRot = -.25f;
            runeRing.zRot = age * .20f;
            outerHalo.zRot = -age * .16f;
            runeRing.xRot = -.35f;
            outerHalo.xRot = -.35f;
            shoulderR.zRot = .36f;
            shoulderL.zRot = -.36f;
            animateCloth(1f, age, true, .68f);
            return;
        }

        if (e.isBreathing()) {
            float tremor = Mth.sin(age * .9f) * .05f;
            body.xRot = -.14f + tremor;
            head.xRot = -.16f + tremor * 1.5f;
            armR.xRot = -.72f;
            armR.zRot = .58f;
            forearmR.xRot = -.32f;
            scepter.xRot = 1.0f;
            armL.xRot = -.72f;
            armL.zRot = -.58f;
            forearmL.xRot = -.32f;
            runeRing.zRot = age * .12f;
            outerHalo.zRot = -age * .09f;
            runeRing.xRot = .15f;
            outerHalo.xRot = -.15f;
            shoulderR.zRot = .40f;
            shoulderL.zRot = -.40f;
            animateCloth(amount, age, true, .52f);
            return;
        }

        float flare = (hovering ? .25f : 0f) + .35f * cast + .6f * transition;

        if (transition > 0f) {
            body.y -= 2.5f * transition;
            body.xRot -= .20f * transition;
            head.xRot -= .28f * transition;
            armR.xRot = -1.55f * transition;
            armR.zRot = .08f + .75f * transition;
            forearmR.xRot = -0.35f;
            armL.xRot = -1.50f * transition;
            armL.zRot = -.08f - .75f * transition;
            forearmL.xRot = -0.35f;
            scepter.xRot = 1.15f + 0.45f * transition;
            crown.yRot = age * .18f;
            outerHalo.xScale = outerHalo.yScale = outerHalo.zScale = haloScale + 0.45f * transition;
        } else if (e.isSlamming()) {
            float t = e.slamElapsed(partial);
            float impactT = (TwilightRegent.SLAM_TICKS - TwilightRegent.SLAM_IMPACT_REMAINING) / (float) TwilightRegent.SLAM_TICKS;
            if (t < impactT) {
                float w = AnimUtil.easeOutCubic(t / impactT);
                body.y -= 3.2f * w;
                body.xRot = -0.24f * w;
                head.xRot = -0.25f * w;
                armR.xRot = Mth.lerp(w, -0.25f, -2.55f);
                armR.zRot = Mth.lerp(w, 0.1f, 0.25f);
                forearmR.xRot = Mth.lerp(w, -0.4f, -0.25f);
                armL.xRot = Mth.lerp(w, -0.2f, -2.35f);
                armL.zRot = Mth.lerp(w, -0.1f, -0.22f);
                forearmL.xRot = -0.35f;
                scepter.xRot = Mth.lerp(w, 1.05f, 1.55f);
                flare = 0.55f * w;
            } else {
                float k = (t - impactT) / (1f - impactT);
                float slam = 1f - AnimUtil.easeInOut(Mth.clamp((k - 0.15f) / 0.85f, 0f, 1f));
                body.y += 1.4f * slam;
                body.xRot = 0.42f * slam;
                head.xRot = 0.22f * slam;
                armR.xRot = Mth.lerp(slam, -0.25f, 0.35f);
                armR.zRot = 0.14f;
                forearmR.xRot = Mth.lerp(slam, -0.42f, -0.15f);
                armL.xRot = Mth.lerp(slam, -0.18f, 0.25f);
                armL.zRot = -0.35f * slam;
                scepter.xRot = Mth.lerp(slam, 1.05f, 1.65f);
                flare = 0.8f * slam;
            }
        } else if (e.isConstellationActive()) {
            float prog = e.constellationProgress(partial);
            float pulse = Mth.sin(age * 0.7f);
            body.y -= 1.8f;
            body.xRot = -0.12f;
            armR.xRot = -1.95f + pulse * 0.12f;
            armR.zRot = 0.35f;
            forearmR.xRot = -0.45f;
            scepter.xRot = 1.48f;
            armL.xRot = -1.35f + (prog > 0.4f ? pulse * 0.32f : 0f);
            armL.yRot = 0.25f;
            armL.zRot = -0.42f;
            forearmL.xRot = -0.65f;
            crown.yRot = age * 0.16f;
            flare = 0.65f;
        } else if (e.isCrossActive()) {
            float prog = e.crossProgress(partial);
            float env = Mth.sin(Mth.clamp(prog, 0f, 1f) * Mth.PI);
            body.y -= 1.2f * env;
            body.xRot = -0.14f * env;
            body.yRot = Mth.sin(age * 0.08f) * 0.1f;
            armR.xRot = -0.95f * env;
            armR.zRot = 0.12f + 1.05f * env;
            forearmR.xRot = -0.15f;
            scepter.xRot = 1.15f;
            armL.xRot = -0.95f * env;
            armL.zRot = -0.12f - 1.05f * env;
            forearmL.xRot = -0.15f;
            outerHalo.xScale = outerHalo.yScale = outerHalo.zScale = haloScale + 0.42f * env;
            flare = 0.85f * env;
        } else if (e.isBeaming()) {
            float prog = e.beamProgress(partial);
            float tremor = prog > 0.33f ? Mth.sin(age * 1.4f) * 0.045f : 0f;
            body.xRot = -0.08f + tremor;
            body.yRot = 0.22f;
            armR.xRot = -1.48f + tremor;
            armR.yRot = -0.18f;
            armR.zRot = 0.08f;
            forearmR.xRot = -0.12f;
            scepter.xRot = 1.58f;
            armL.xRot = -1.32f - tremor;
            armL.yRot = 0.42f;
            armL.zRot = -0.14f;
            forearmL.xRot = -0.45f;
            flare = 0.72f;
        } else if (e.isPerformingDecree()) {
            float elapsed = e.decreeElapsed(partial);
            float untilImpact = TwilightRegent.DECREE_WARNING_TICKS - elapsed;
            float plant = AnimUtil.easeInOut(Mth.clamp(elapsed / 4f, 0f, 1f));
            float lift = AnimUtil.easeInOut(Mth.clamp((7f - untilImpact) / 4f, 0f, 1f));
            float sweep = AnimUtil.easeInOut(Mth.clamp((3f - untilImpact) / 6f, 0f, 1f));
            float recover = AnimUtil.easeInOut(Mth.clamp((-untilImpact - 3f) / (TwilightRegent.DECREE_RECOVERY_TICKS - 3f), 0f, 1f));
            float pose = plant * (1f - recover);
            float twist = (2f * sweep - 1f) * lift * pose;
            body.xRot += .16f * pose * (1f - lift);
            body.yRot = .42f * twist;
            head.yRot = -.32f * twist;
            armR.xRot = Mth.lerp(pose, -.22f, Mth.lerp(lift, -.05f, -.92f));
            armR.yRot = .95f * twist;
            armR.zRot = .10f + .28f * lift * pose;
            forearmR.xRot = Mth.lerp(lift, -.35f, -.18f);
            setScepterPitch(Mth.lerp(pose, 1.05f, Mth.lerp(lift, 1.0f, 1.65f)));
            armL.xRot = -.15f - .38f * pose;
            armL.zRot = -.10f - .22f * pose;
            flare = 0.48f * pose;
        } else if (strike != 0f) {
            float dir = e.isReverseSwing() ? -1f : 1f;
            body.yRot = -.32f * strike * dir;
            body.xRot += .14f * Math.max(0f, -strike);
            armR.xRot = -.28f - 1.48f * strike;
            armR.yRot = -.28f * strike * dir;
            armR.zRot = .12f + .22f * Math.max(0f, strike);
            forearmR.xRot = -.42f - .32f * Math.max(0f, strike);
            setScepterPitch(1.05f + .55f * Math.max(0f, strike) - .25f * Math.min(0f, strike));
            armL.xRot = -.15f + .38f * strike;
            armL.zRot = -.12f - .20f * Math.abs(strike);
        } else if (cast > 0f) {
            switch (style) {
                case TwilightRegent.CAST_STYLE_SKY -> {
                    body.xRot -= .12f * cast;
                    armR.xRot = -.22f - 2.05f * cast;
                    armR.zRot = .08f + .24f * cast;
                    forearmR.xRot = -.32f;
                    setScepterPitch(1.55f * cast);
                    armL.xRot = -.22f - 1.25f * cast;
                    armL.zRot = -.10f - .40f * cast;
                }
                case TwilightRegent.CAST_STYLE_WAVE -> {
                    body.xRot -= .10f * cast;
                    armR.xRot = -.92f * cast;
                    armR.yRot = -.38f * cast;
                    armR.zRot = .12f + .78f * cast;
                    forearmR.xRot = -.25f;
                    setScepterPitch(1.05f + .25f * cast);
                    armL.xRot = -.92f * cast;
                    armL.yRot = .38f * cast;
                    armL.zRot = -.12f - .78f * cast;
                    forearmL.xRot = -.25f;
                }
                case TwilightRegent.CAST_STYLE_CRESCENT -> {
                    float sw = Mth.sin(cast * Mth.PI);
                    body.yRot = -0.45f * sw;
                    armR.xRot = -1.15f * cast;
                    armR.yRot = 0.85f * sw;
                    armR.zRot = 0.45f * cast;
                    forearmR.xRot = -0.18f;
                    scepter.xRot = 1.62f;
                    scepter.zRot = -0.45f * sw;
                    armL.xRot = -0.65f * cast;
                    armL.zRot = -0.35f * cast;
                }
                case TwilightRegent.CAST_STYLE_VOLLEY -> {
                    body.yRot = .20f * cast;
                    armR.xRot = -1.42f * cast;
                    armR.yRot = -.15f * cast;
                    armR.zRot = .08f;
                    forearmR.xRot = -.22f;
                    setScepterPitch(1.42f * cast);
                    armL.xRot = -.75f * cast;
                    armL.zRot = -.28f * cast;
                }
                default -> {
                    armR.xRot = -.22f - 1.32f * cast;
                    armR.zRot = .08f + .18f * cast;
                    setScepterPitch(1.15f * cast);
                    armL.xRot = -.25f - 1.48f * cast;
                    armL.zRot = -.08f - .32f * cast;
                }
            }
        } else {
            armR.xRot = -.22f - stride * .24f + breath * .03f;
            armR.zRot = .08f + (hovering ? .10f : 0f);
            forearmR.xRot = -.42f - stride * .12f;
            scepter.xRot = 1.08f + stride * .08f;
            armL.xRot = -.16f + stride * .24f - breath * .03f;
            armL.zRot = -.08f - (hovering ? .12f : 0f);
            forearmL.xRot = -.35f + stride * .12f;
        }

        float ringSpeed = phase == 3 ? .095f : phase == 2 ? .055f : .025f;
        float boost = e.isCrossActive() || e.isBeaming() || e.isConstellationActive() ? 2.4f : 1.0f;
        runeRing.zRot = age * ringSpeed * boost + cast * .55f + transition * 1.6f;
        outerHalo.zRot = -age * ringSpeed * 0.68f * boost - cast * .4f - transition * 1.2f;
        runeRing.xRot = hovering ? Mth.sin(age * .05f) * .16f : .04f;
        outerHalo.xRot = hovering ? -Mth.cos(age * .045f) * .14f : -.04f;

        if (phase == 3) {
            crown.yRot = Mth.sin(age * .07f) * .14f;
        }

        shoulderR.zRot = .24f + flare * .24f;
        shoulderL.zRot = -.24f - flare * .24f;
        animateCloth(amount, age, hovering, flare);
    }

    private void animateCloth(float amount, float age, boolean hovering, float flare) {
        float wave = hovering ? .12f : .06f;
        cape1.xRot = .14f + amount * .45f + (hovering ? .22f : 0f) + flare * .26f + Mth.sin(age * .13f) * wave;
        cape2.xRot = .06f + Mth.sin((age - 4.5f) * .13f) * (wave + .03f);
        cape3.xRot = Mth.sin((age - 9f) * .13f) * (wave + .05f);

        sideMantleR.xRot = .15f + amount * .3f + flare * .22f + Mth.sin(age * .14f) * .06f;
        sideMantleR.yRot = -.2f - flare * .35f;
        sideMantleR.zRot = .18f + flare * .50f + Mth.sin(age * .12f) * .05f;

        sideMantleL.xRot = .15f + amount * .3f + flare * .22f + Mth.cos(age * .14f) * .06f;
        sideMantleL.yRot = .2f + flare * .35f;
        sideMantleL.zRot = -.18f - flare * .50f - Mth.cos(age * .12f) * .05f;

        frontTasset.xRot = -0.05f - 0.12f * amount - flare * 0.14f + Mth.sin(age * .12f) * .04f;
        skirt1.xRot = .12f * amount + (hovering ? .08f : 0f) + Mth.sin(age * .11f) * .04f;
        skirt2.xRot = .08f * amount + Mth.sin((age - 4.5f) * .11f) * .06f;
        skirt3.xRot = .1f * amount + Mth.sin((age - 9f) * .11f) * .08f + (hovering ? .08f : 0f);
    }

}
