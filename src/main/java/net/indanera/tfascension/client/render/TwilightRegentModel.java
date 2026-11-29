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
    private final ModelPart body, skirt1, skirt2, skirt3, cape1, cape2, cape3, sideMantleR, sideMantleL;
    private final ModelPart shoulderR, shoulderL, head, crown, armR, armL, scepter, runeRing;

    public TwilightRegentModel() {
        super(createLayer().bakeRoot());
        body = root.getChild("Body");
        skirt1 = body.getChild("Skirt1");
        skirt2 = skirt1.getChild("Skirt2");
        skirt3 = skirt2.getChild("Skirt3");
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
        armL = body.getChild("ArmL");
        scepter = armR.getChild("Scepter");
        runeRing = body.getChild("RuneRing");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var bodyDef = root.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(4, 0).addBox(-5.5f, -13f, -3.5f, 11, 13, 7).texOffs(70, 59).addBox(-4.5f, -12f, -4.2f, 9, 8, 1).texOffs(30, 59).addBox(-6f, -2f, -4f, 12, 2, 8, new CubeDeformation(0.05f)).texOffs(56, 78).addBox(-1.5f, -10f, -4.7f, 3, 3, 1), PartPose.offsetAndRotation(0f, 2f, 0f, 0.04f, 0f, 0f));
        bodyDef.addOrReplaceChild("Collar", CubeListBuilder.create().texOffs(34, 70).addBox(-5f, -1.5f, -3.2f, 10, 2, 6).texOffs(80, 78).addBox(-4.5f, -4.5f, 2.2f, 2, 3, 1).texOffs(80, 78).addBox(2.5f, -4.5f, 2.2f, 2, 3, 1).texOffs(30, 78).addBox(-1f, -5.5f, 2.2f, 2, 4, 1), PartPose.offset(0f, -13f, 0f));
        var skirt1Def = bodyDef.addOrReplaceChild("Skirt1", CubeListBuilder.create().texOffs(54, 30).addBox(-5.5f, 0f, -3.5f, 11, 8, 7).texOffs(90, 59).addBox(-2f, 0f, -4f, 4, 8, 1, new CubeDeformation(0.1f)), PartPose.offset(0f, 0f, 0f));
        var skirt2Def = skirt1Def.addOrReplaceChild("Skirt2", CubeListBuilder.create().texOffs(0, 30).addBox(-6.5f, 0f, -4.5f, 13, 7, 9).texOffs(66, 70).addBox(-2f, 0f, -5f, 4, 7, 1, new CubeDeformation(0.05f)), PartPose.offset(0f, 8f, 0f));
        skirt2Def.addOrReplaceChild("Skirt3", CubeListBuilder.create().texOffs(40, 0).addBox(-7.5f, 0f, -5.5f, 15, 7, 11), PartPose.offset(0f, 7f, 0f));
        var cape1Def = bodyDef.addOrReplaceChild("Cape1", CubeListBuilder.create().texOffs(0, 59).addBox(-7f, 0f, 0f, 14, 10, 1), PartPose.offsetAndRotation(0f, -11.5f, 3.8f, 0.12f, 0f, 0f));
        var cape2Def = cape1Def.addOrReplaceChild("Cape2", CubeListBuilder.create().texOffs(90, 46).addBox(-7.5f, 0f, 0f, 15, 10, 1), PartPose.offset(0f, 10f, 0f));
        cape2Def.addOrReplaceChild("Cape3", CubeListBuilder.create().texOffs(0, 70).addBox(-8f, 0f, 0f, 16, 7, 1), PartPose.offset(0f, 10f, 0f));
        bodyDef.addOrReplaceChild("SideMantleR", CubeListBuilder.create().texOffs(44, 30).addBox(-4f, 0f, 0f, 4, 15, 1), PartPose.offsetAndRotation(-6.5f, -11f, 2.6f, 0.15f, -0.2f, 0.18f));
        bodyDef.addOrReplaceChild("SideMantleL", CubeListBuilder.create().texOffs(44, 30).mirror().addBox(0f, 0f, 0f, 4, 15, 1), PartPose.offsetAndRotation(6.5f, -11f, 2.6f, 0.15f, 0.2f, -0.18f));
        bodyDef.addOrReplaceChild("ShoulderR", CubeListBuilder.create().texOffs(0, 46).addBox(-5f, -2.5f, -4.5f, 7, 4, 9).texOffs(32, 46).addBox(-5.5f, 1f, -4.5f, 2, 3, 9, new CubeDeformation(0.05f)).texOffs(64, 78).addBox(-4.5f, -4.5f, -3.5f, 2, 2, 2).texOffs(72, 78).addBox(-4.5f, -4.5f, 1.5f, 2, 2, 2), PartPose.offsetAndRotation(-6.5f, -12f, 0f, 0f, 0f, 0.24f));
        bodyDef.addOrReplaceChild("ShoulderL", CubeListBuilder.create().texOffs(0, 46).mirror().addBox(-2f, -2.5f, -4.5f, 7, 4, 9).texOffs(32, 46).mirror().addBox(3.5f, 1f, -4.5f, 2, 3, 9, new CubeDeformation(0.05f)).texOffs(64, 78).mirror().addBox(2.5f, -4.5f, -3.5f, 2, 2, 2).texOffs(72, 78).mirror().addBox(2.5f, -4.5f, 1.5f, 2, 2, 2), PartPose.offsetAndRotation(6.5f, -12f, 0f, 0f, 0f, -0.24f));
        var armRDef = bodyDef.addOrReplaceChild("ArmR", CubeListBuilder.create().texOffs(90, 30).addBox(-2.5f, 0f, -2f, 4, 11, 4).texOffs(76, 70).addBox(-3f, 9f, -2.5f, 5, 2, 5, new CubeDeformation(0.05f)).texOffs(0, 78).addBox(-2f, 11f, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(-7f, -10.5f, 0f, -1.1f, 0f, 0.06f));
        bodyDef.addOrReplaceChild("ArmL", CubeListBuilder.create().texOffs(90, 30).mirror().addBox(-1.5f, 0f, -2f, 4, 11, 4).texOffs(76, 70).mirror().addBox(-2f, 9f, -2.5f, 5, 2, 5, new CubeDeformation(0.05f)).texOffs(0, 78).mirror().addBox(-1f, 11f, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(7f, -10.5f, 0f, 0f, 0f, -0.06f));
        armRDef.addOrReplaceChild("Scepter", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, -23f, -0.5f, 1, 29, 1).texOffs(110, 78).addBox(-3f, -24f, -0.5f, 6, 1, 1).texOffs(36, 78).addBox(-3f, -28f, -0.5f, 1, 4, 1).texOffs(36, 78).addBox(2f, -28f, -0.5f, 1, 4, 1).texOffs(86, 78).addBox(-0.5f, -30f, -0.5f, 1, 2, 1).texOffs(12, 78).addBox(-1.5f, -27.5f, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(-0.5f, 12.5f, -1f, 1.04f, 0f, 0f));
        var headDef = bodyDef.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(92, 0).addBox(-4.5f, -9f, -4.5f, 9, 9, 9, new CubeDeformation(0.05f)).texOffs(94, 78).addBox(-3.5f, -7.5f, -4.8f, 7, 1, 1), PartPose.offset(0f, -13f, -0.5f));
        var crownDef = headDef.addOrReplaceChild("Crown", CubeListBuilder.create().texOffs(54, 46).addBox(-4.5f, -1.5f, -4.5f, 9, 2, 9).texOffs(24, 78).addBox(-1f, -5.5f, -4.8f, 2, 5, 1).texOffs(90, 78).addBox(-0.5f, -4.5f, -5.2f, 1, 2, 1), PartPose.offset(0f, -10.4f, 0f));
        crownDef.addOrReplaceChild("Tine0", CubeListBuilder.create().texOffs(40, 78).addBox(-0.5f, -4f, -0.5f, 1, 4, 1), PartPose.offset(-3.5f, -1.5f, -3.5f));
        crownDef.addOrReplaceChild("Tine1", CubeListBuilder.create().texOffs(44, 78).addBox(-0.5f, -4f, -0.5f, 1, 4, 1), PartPose.offset(3.5f, -1.5f, -3.5f));
        crownDef.addOrReplaceChild("Tine2", CubeListBuilder.create().texOffs(48, 78).addBox(-0.5f, -4f, -0.5f, 1, 4, 1), PartPose.offset(-3.5f, -1.5f, 3.5f));
        crownDef.addOrReplaceChild("Tine3", CubeListBuilder.create().texOffs(52, 78).addBox(-0.5f, -4f, -0.5f, 1, 4, 1), PartPose.offset(3.5f, -1.5f, 3.5f));
        var runeRingDef = bodyDef.addOrReplaceChild("RuneRing", CubeListBuilder.create(), PartPose.offset(0f, -15f, 6.2f));
        runeRingDef.addOrReplaceChild("Halo0", CubeListBuilder.create().texOffs(96, 70).addBox(-1f, -3f, -0.5f, 2, 6, 1), PartPose.offset(0f, -13f, 0f));
        runeRingDef.addOrReplaceChild("Halo1", CubeListBuilder.create().texOffs(102, 70).addBox(-1f, -3f, -0.5f, 2, 6, 1), PartPose.offset(13f, 0f, 0f));
        runeRingDef.addOrReplaceChild("Halo2", CubeListBuilder.create().texOffs(108, 70).addBox(-1f, -3f, -0.5f, 2, 6, 1), PartPose.offset(0f, 13f, 0f));
        runeRingDef.addOrReplaceChild("Halo3", CubeListBuilder.create().texOffs(114, 70).addBox(-1f, -3f, -0.5f, 2, 6, 1), PartPose.offset(-13f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private void setScepterPitch(float pitch) {
        scepter.xRot = Mth.clamp(pitch, 1.04f, 1.55f);
        armR.xRot += pitch - scepter.xRot;
    }

    public void setupSeatedPose(float age) {
        float breath = Mth.sin(age * .035f);
        body.y = 6.5f + breath * .18f;
        body.xRot = .05f + breath * .015f;
        body.yRot = 0f;
        body.zRot = 0f;

        head.yRot = Mth.sin(age * .02f) * .04f;
        head.xRot = .22f + breath * .02f;
        crown.y = -10.4f + Mth.sin(age * .06f) * .35f;
        crown.yRot = Mth.sin(age * .025f) * .06f;

        armR.xRot = -.52f;
        armR.yRot = .08f;
        armR.zRot = .14f;
        setScepterPitch(.48f);
        scepter.zRot = -.06f;

        armL.xRot = -.65f;
        armL.yRot = -.12f;
        armL.zRot = -.22f;

        shoulderR.zRot = .24f;
        shoulderL.zRot = -.24f;

        skirt1.xRot = -.95f;
        skirt2.xRot = .85f;
        skirt3.xRot = .12f;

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
        scepter.zRot = 0f;
        crown.y = -10.4f + Mth.sin(age * .09f) * (hovering ? .6f : .3f);
        crown.yRot = 0f;

        if (e.isAwakening()) {
            float t = AnimUtil.easeInOut(e.awakenProgress(partial));
            body.y = Mth.lerp(t, 5.5f, 1.5f);
            body.xRot = Mth.lerp(t, .18f, -.04f);
            head.yRot = yaw * Mth.DEG_TO_RAD * t;
            head.xRot = Mth.lerp(t, .32f, -.12f);
            armR.xRot = Mth.lerp(t, -.45f, -1.1f);
            armR.zRot = Mth.lerp(t, .12f, .42f);
            armL.xRot = Mth.lerp(t, -.55f, -.95f);
            armL.zRot = Mth.lerp(t, -.18f, -.48f);
            setScepterPitch(Mth.lerp(t, .4f, .85f));
            crown.yRot = t * 1.4f;
            runeRing.zRot = age * .03f + t * 1.8f;
            runeRing.xRot = .18f * t;
            animateCloth(amount, age, true, .55f * t);
            shoulderR.zRot = .24f + .2f * t;
            shoulderL.zRot = -.24f - .2f * t;
            return;
        }

        if (e.isCrownFalling()) {
            float cf = e.crownFallProgress(partial);
            float pulse = Mth.sin(age * .45f);
            body.y = -1.5f + Mth.sin(age * .14f) * 1.2f;
            body.xRot = -.16f - .08f * cf;
            head.yRot = yaw * Mth.DEG_TO_RAD * .35f;
            head.xRot = -.38f - .12f * cf + pulse * .04f;
            armR.xRot = -2.45f - .2f * cf;
            armR.yRot = -.15f;
            armR.zRot = .42f + .15f * cf;
            setScepterPitch(1.95f);
            armL.xRot = -2.35f - .2f * cf;
            armL.yRot = .15f;
            armL.zRot = -.42f - .15f * cf;
            crown.y = -11.8f - 2.6f * cf + pulse * .4f;
            crown.yRot = age * (.22f + .35f * cf);
            runeRing.zRot = age * (.12f + .2f * cf);
            runeRing.xRot = .25f * Mth.sin(age * .15f);
            shoulderR.zRot = .42f;
            shoulderL.zRot = -.42f;
            animateCloth(amount, age, true, .7f + .25f * cf);
            return;
        }

        float stride = Mth.cos(swing * .6662f) * amount;
        body.y = 2f + (hovering ? Mth.sin(age * .09f) * 1.8f - 1.5f : Math.abs(stride) * .6f);
        body.xRot = .04f + .16f * amount + breath * .02f;
        head.yRot = Mth.clamp(yaw, -55f, 55f) * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD * .65f + e.headTilt(partial);

        if (e.isCharging()) {
            body.xRot = .44f;
            body.yRot = Mth.sin(age * .4f) * .12f;
            head.xRot = -.25f;
            armR.xRot = .45f;
            armR.zRot = .35f;
            setScepterPitch(.35f);
            armL.xRot = .45f;
            armL.zRot = -.35f;
            runeRing.zRot = age * .18f;
            runeRing.xRot = -.35f;
            shoulderR.zRot = .34f;
            shoulderL.zRot = -.34f;
            animateCloth(1f, age, true, .65f);
            return;
        }

        if (e.isBreathing()) {
            float tremor = Mth.sin(age * .9f) * .05f;
            body.xRot = -.12f + tremor;
            head.xRot = -.15f + tremor * 1.5f;
            armR.xRot = -.75f;
            armR.zRot = .55f;
            setScepterPitch(.55f);
            armL.xRot = -.75f;
            armL.zRot = -.55f;
            runeRing.zRot = age * .11f;
            runeRing.xRot = .15f;
            shoulderR.zRot = .38f;
            shoulderL.zRot = -.38f;
            animateCloth(amount, age, true, .5f);
            return;
        }

        float flare = (hovering ? .25f : 0f) + .35f * cast + .6f * transition;

        if (transition > 0f) {
            body.y -= 2.2f * transition;
            body.xRot -= .18f * transition;
            head.xRot -= .25f * transition;
            armR.xRot = -1.6f * transition;
            armR.zRot = .06f + .7f * transition;
            armL.xRot = -1.5f * transition;
            armL.zRot = -.06f - .7f * transition;
            setScepterPitch(1.15f * transition);
            crown.yRot = age * .15f;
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
            body.yRot = .38f * twist;
            head.yRot = -.3f * twist;
            armR.xRot = Mth.lerp(pose, -.18f, Mth.lerp(lift, -.05f, -.95f));
            armR.yRot = .9f * twist;
            armR.zRot = .08f + .25f * lift * pose;
            setScepterPitch(Mth.lerp(pose, .12f, Mth.lerp(lift, .08f, 2.25f)));
            armL.xRot = -.12f - .35f * pose;
            armL.zRot = -.08f - .2f * pose;
        } else if (strike != 0f) {
            body.yRot = -.28f * strike;
            body.xRot += .14f * Math.max(0f, -strike);
            armR.xRot = -.25f - 1.55f * strike;
            armR.yRot = -.22f * strike;
            armR.zRot = .12f + .16f * Math.max(0f, strike);
            setScepterPitch(.12f + .95f * Math.max(0f, strike) - .35f * Math.min(0f, strike));
            armL.xRot = -.15f + .35f * strike;
            armL.zRot = -.12f - .18f * Math.abs(strike);
        } else if (cast > 0f) {
            switch (style) {
                case TwilightRegent.CAST_STYLE_SKY -> {
                    body.xRot -= .1f * cast;
                    armR.xRot = -.2f - 2.15f * cast;
                    armR.zRot = .08f + .22f * cast;
                    setScepterPitch(1.65f * cast);
                    armL.xRot = -.2f - 1.2f * cast;
                    armL.zRot = -.1f - .38f * cast;
                }
                case TwilightRegent.CAST_STYLE_WAVE -> {
                    body.xRot -= .08f * cast;
                    armR.xRot = -.95f * cast;
                    armR.yRot = -.35f * cast;
                    armR.zRot = .1f + .75f * cast;
                    setScepterPitch(.65f * cast);
                    armL.xRot = -.95f * cast;
                    armL.yRot = .35f * cast;
                    armL.zRot = -.1f - .75f * cast;
                }
                case TwilightRegent.CAST_STYLE_VOLLEY -> {
                    body.yRot = .18f * cast;
                    armR.xRot = -1.48f * cast;
                    armR.yRot = -.15f * cast;
                    armR.zRot = .06f;
                    setScepterPitch(1.28f * cast);
                    armL.xRot = -.75f * cast;
                    armL.zRot = -.25f * cast;
                }
                default -> {
                    armR.xRot = -.2f - 1.35f * cast;
                    armR.zRot = .08f + .18f * cast;
                    setScepterPitch(.95f * cast);
                    armL.xRot = -.25f - 1.55f * cast;
                    armL.zRot = -.08f - .32f * cast;
                }
            }
        } else {
            armR.xRot = -.18f - stride * .28f + breath * .03f;
            armR.zRot = .08f + (hovering ? .08f : 0f);
            setScepterPitch(.12f + stride * .12f);
            armL.xRot = -.12f + stride * .28f - breath * .03f;
            armL.zRot = -.08f - (hovering ? .12f : 0f);
        }

        float ringSpeed = phase == 3 ? .085f : phase == 2 ? .05f : .022f;
        runeRing.zRot = age * ringSpeed + cast * .5f + transition * 1.4f;
        runeRing.xRot = hovering ? Mth.sin(age * .05f) * .16f : .04f;
        if (phase == 3) {
            crown.yRot = Mth.sin(age * .06f) * .12f;
        }

        shoulderR.zRot = .24f + flare * .22f;
        shoulderL.zRot = -.24f - flare * .22f;
        animateCloth(amount, age, hovering, flare);
    }

    private void animateCloth(float amount, float age, boolean hovering, float flare) {
        float wave = hovering ? .12f : .06f;
        cape1.xRot = .14f + amount * .45f + (hovering ? .22f : 0f) + flare * .25f + Mth.sin(age * .13f) * wave;
        cape2.xRot = .06f + Mth.sin((age - 4.5f) * .13f) * (wave + .03f);
        cape3.xRot = Mth.sin((age - 9f) * .13f) * (wave + .05f);

        sideMantleR.xRot = .15f + amount * .3f + flare * .2f + Mth.sin(age * .14f) * .06f;
        sideMantleR.yRot = -.2f - flare * .35f;
        sideMantleR.zRot = .18f + flare * .48f + Mth.sin(age * .12f) * .05f;

        sideMantleL.xRot = .15f + amount * .3f + flare * .2f + Mth.cos(age * .14f) * .06f;
        sideMantleL.yRot = .2f + flare * .35f;
        sideMantleL.zRot = -.18f - flare * .48f - Mth.cos(age * .12f) * .05f;

        skirt1.xRot = .12f * amount + (hovering ? .08f : 0f) + Mth.sin(age * .11f) * .04f;
        skirt2.xRot = .08f * amount + Mth.sin((age - 4.5f) * .11f) * .06f;
        skirt3.xRot = .1f * amount + Mth.sin((age - 9f) * .11f) * .08f + (hovering ? .08f : 0f);
    }

}
