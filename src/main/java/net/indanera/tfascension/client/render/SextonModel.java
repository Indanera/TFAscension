package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.Sexton;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class SextonModel extends EntityModel<Sexton> {
    private final ModelPart root, body, coatBack, coatL, coatR, head;
    private final ModelPart armL, forearmL, lantern, flame;
    private final ModelPart armR, forearmR, spade;
    private final ModelPart legL, legR;
    private float sink;

    public SextonModel() {
        root = createLayer().bakeRoot();
        legL = root.getChild("LegL");
        legR = root.getChild("LegR");
        body = root.getChild("Body");
        coatBack = body.getChild("CoatBack");
        coatL = body.getChild("CoatL");
        coatR = body.getChild("CoatR");
        head = body.getChild("Head");
        armL = body.getChild("ArmL");
        forearmL = armL.getChild("ForearmL");
        lantern = forearmL.getChild("Lantern");
        flame = lantern.getChild("Flame");
        armR = body.getChild("ArmR");
        forearmR = armR.getChild("ForearmR");
        spade = forearmR.getChild("Spade");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        root.addOrReplaceChild("LegL", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5f, 0.0f, -1.5f, 3, 10, 3)
                .texOffs(14, 0).addBox(-2.0f, 10.0f, -2.5f, 4, 5, 4),
                PartPose.offset(2.3f, 9.0f, 0.0f));
        root.addOrReplaceChild("LegR", CubeListBuilder.create()
                .texOffs(0, 0).mirror().addBox(-1.5f, 0.0f, -1.5f, 3, 10, 3)
                .texOffs(14, 0).mirror().addBox(-2.0f, 10.0f, -2.5f, 4, 5, 4),
                PartPose.offset(-2.3f, 9.0f, 0.0f));

        var body = root.addOrReplaceChild("Body", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4.5f, -14.0f, -2.5f, 9, 14, 5)
                .texOffs(30, 16).addBox(-6.0f, -14.5f, -3.5f, 12, 5, 7, new CubeDeformation(0.1f))
                .texOffs(70, 16).addBox(-4.0f, -16.2f, -1.5f, 8, 3, 5)
                .texOffs(30, 30).addBox(-5.0f, -2.5f, -3.0f, 10, 2, 6, new CubeDeformation(0.08f))
                .texOffs(64, 30).addBox(-5.2f, -0.85f, -1.5f, 1, 5, 2)
                .texOffs(72, 30).addBox(4.35f, -0.85f, -1.5f, 2, 3, 2),
                PartPose.offset(0, 9.0f, 0));

        body.addOrReplaceChild("CoatBack", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-5.0f, 0.0f, 0.0f, 10, 13, 2, new CubeDeformation(0.04f)),
                PartPose.offsetAndRotation(0, -1.0f, 1.5f, 0.08f, 0, 0));
        body.addOrReplaceChild("CoatL", CubeListBuilder.create()
                .texOffs(26, 40).addBox(0.0f, 0.0f, -2.8f, 3, 12, 5, new CubeDeformation(-0.04f)),
                PartPose.offsetAndRotation(2.0f, -1.0f, -0.2f, 0.0f, 0.0f, -0.06f));
        body.addOrReplaceChild("CoatR", CubeListBuilder.create()
                .texOffs(26, 40).mirror().addBox(-3.0f, 0.0f, -2.8f, 3, 12, 5, new CubeDeformation(-0.04f)),
                PartPose.offsetAndRotation(-2.0f, -1.0f, -0.2f, 0.0f, 0.0f, 0.06f));

        var head = body.addOrReplaceChild("Head", CubeListBuilder.create()
                .texOffs(0, 60).addBox(-3.5f, -8.0f, -3.5f, 7, 8, 7)
                .texOffs(30, 60).addBox(-3.5f, -6.5f, -4.0f, 7, 2, 1, new CubeDeformation(0.05f)),
                PartPose.offset(0, -14.2f, -0.5f));

        head.addOrReplaceChild("Hat", CubeListBuilder.create()
                .texOffs(0, 78).addBox(-7.0f, -1.0f, -7.0f, 14, 1, 14)
                .texOffs(58, 78).addBox(-4.0f, -6.8f, -4.0f, 8, 6, 8)
                .texOffs(92, 78).addBox(4.0f, -3.8f, -3.5f, 2, 3, 2)
                .texOffs(102, 78).addBox(4.5f, -5.6f, -3.0f, 1, 2, 1),
                PartPose.offsetAndRotation(0, -7.2f, 0, -0.05f, 0.0f, 0.04f));

        var armL = body.addOrReplaceChild("ArmL", CubeListBuilder.create()
                .texOffs(44, 40).addBox(-1.5f, -1.0f, -1.5f, 3, 8, 3),
                PartPose.offset(6.0f, -12.5f, 0.0f));
        var forearmL = armL.addOrReplaceChild("ForearmL", CubeListBuilder.create()
                .texOffs(58, 40).addBox(-1.5f, 0.0f, -1.5f, 3, 8, 3, new CubeDeformation(-0.04f))
                .texOffs(72, 40).addBox(-2.0f, 4.5f, -2.0f, 4, 2, 4, new CubeDeformation(0.07f)),
                PartPose.offset(0.0f, 7.0f, 0.0f));

        var lantern = forearmL.addOrReplaceChild("Lantern", CubeListBuilder.create()
                .texOffs(90, 40).addBox(-0.5f, 0.0f, -0.5f, 1, 4, 1)
                .texOffs(96, 48).addBox(-1.0f, 2.5f, -1.0f, 2, 1, 2)
                .texOffs(96, 40).addBox(-2.5f, 3.5f, -2.5f, 5, 2, 5, new CubeDeformation(0.05f))
                .texOffs(96, 52).addBox(-2.0f, 5.5f, -2.0f, 4, 5, 4, new CubeDeformation(-0.05f))
                .texOffs(96, 62).addBox(-2.5f, 10.5f, -2.5f, 5, 1, 5),
                PartPose.offset(0.0f, 7.6f, -0.5f));
        lantern.addOrReplaceChild("Flame", CubeListBuilder.create()
                .texOffs(114, 52).addBox(-1.0f, -2.0f, -1.0f, 2, 4, 2),
                PartPose.offset(0.0f, 8.0f, 0.0f));

        var armR = body.addOrReplaceChild("ArmR", CubeListBuilder.create()
                .texOffs(44, 40).mirror().addBox(-1.5f, -1.0f, -1.5f, 3, 8, 3),
                PartPose.offset(-6.0f, -12.5f, 0.0f));
        var forearmR = armR.addOrReplaceChild("ForearmR", CubeListBuilder.create()
                .texOffs(58, 40).mirror().addBox(-1.5f, 0.0f, -1.5f, 3, 8, 3, new CubeDeformation(-0.04f))
                .texOffs(72, 40).mirror().addBox(-2.0f, 4.5f, -2.0f, 4, 2, 4, new CubeDeformation(0.07f)),
                PartPose.offset(0.0f, 7.0f, 0.0f));

        forearmR.addOrReplaceChild("Spade", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-0.5f, -18.0f, -0.5f, 1, 26, 1)
                .texOffs(104, 0).addBox(-2.0f, -19.0f, -1.0f, 4, 2, 2)
                .texOffs(104, 6).addBox(-2.0f, 7.0f, -1.0f, 4, 2, 2)
                .texOffs(104, 12).addBox(-3.0f, 9.0f, -0.5f, 6, 7, 1)
                .texOffs(104, 22).addBox(-2.0f, 16.0f, -0.5f, 4, 2, 1),
                PartPose.offset(0.0f, 6.2f, -0.9f));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void prepareMobModel(Sexton e, float swing, float amount, float partial) {
        sink = e.sinkDepth(partial) * 16f;
    }

    @Override
    public void setupAnim(Sexton e, float swing, float amount, float age, float yaw, float pitch) {
        float partial = age - e.tickCount;
        Sexton.Action action = e.action();
        float p = e.actionProgress(partial);

        float walk = Mth.cos(swing * 0.55f) * 0.92f * amount;
        float breath = Mth.sin(age * 0.09f) * 0.03f;
        legL.xRot = walk;
        legR.xRot = -walk;

        coatBack.xRot = 0.10f + Math.abs(walk) * 0.32f + Mth.sin(age * 0.11f) * 0.04f;
        coatL.xRot = walk * 0.45f;
        coatR.xRot = -walk * 0.45f;
        coatL.zRot = -0.07f - Math.abs(walk) * 0.08f;
        coatR.zRot = 0.07f + Math.abs(walk) * 0.08f;

        body.xRot = 0.14f + breath;
        body.yRot = 0;
        body.zRot = Mth.sin(swing * 0.55f) * 0.04f * amount;

        head.yRot = yaw * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD - 0.08f;
        head.zRot = Mth.sin(age * 0.07f) * 0.03f;

        armL.xRot = -walk * 0.42f - 0.18f;
        armL.yRot = 0;
        armL.zRot = -0.10f;
        forearmL.xRot = -0.28f;

        armR.xRot = walk * 0.35f - 0.30f;
        armR.yRot = 0;
        armR.zRot = 0.08f;
        forearmR.xRot = -0.32f;

        spade.xRot = 0.40f;
        spade.zRot = 0;

        float flick = 0.92f + 0.15f * Mth.sin(age * 0.42f);
        flame.yScale = flick;
        flame.xScale = flame.zScale = 1.0f / Mth.sqrt(flick);

        if (e.isDormant()) {
            body.xRot = 0.22f;
            head.xRot = 0.62f;
            head.yRot = 0;
            armR.xRot = -0.52f;
            forearmR.xRot = -0.30f;
            armL.xRot = -0.08f;
            forearmL.xRot = -0.15f;
            legL.xRot = legR.xRot = 0;
            coatBack.xRot = 0.06f;
            coatL.xRot = coatR.xRot = 0;
            stabilizeLantern(age, 0.04f);
            return;
        }

        float swingCut = AnimUtil.heavySwing(e.swingProgress(partial));
        if (swingCut != 0) {
            armR.xRot = -0.30f - swingCut * 2.25f;
            forearmR.xRot = -0.32f - swingCut * 0.45f;
            armR.yRot = swingCut * 0.42f;
            body.yRot = -swingCut * 0.38f;
            spade.xRot = 0.40f + swingCut * 0.35f;
        }

        switch (action) {
            case WAKE -> {
                float k = AnimUtil.easeOutCubic(p);
                armR.xRot = -2.45f * (1 - k) - 0.30f * k;
                forearmR.xRot = -0.45f * (1 - k) - 0.32f * k;
                armL.xRot = -2.25f * (1 - k) - 0.18f * k;
                forearmL.xRot = -0.35f * (1 - k) - 0.28f * k;
                head.xRot = -0.50f * (1 - k);
            }
            case HEAVE -> {
                float scoop = p < 0.6f ? AnimUtil.easeOutCubic(p / 0.6f) : 1 - AnimUtil.easeInQuad((p - 0.6f) / 0.4f) * 2.1f;
                armR.xRot = -0.30f + scoop * 0.95f;
                forearmR.xRot = -0.35f + scoop * 0.25f;
                armL.xRot = -0.18f + scoop * 0.45f;
                body.xRot = 0.14f + Math.max(0, scoop) * 0.52f;
                spade.xRot = 0.40f + scoop * 0.30f;
            }
            case SINK, EMERGE -> {
                armR.xRot = -2.65f;
                forearmR.xRot = -0.30f;
                armL.xRot = -2.45f;
                forearmL.xRot = -0.25f;
                body.xRot = action == Sexton.Action.SINK ? 0.40f : -0.22f;
                coatBack.xRot = 0.55f;
            }
            case RAISE, PHASE -> {
                float lift = AnimUtil.castCurve(1 - p);
                armL.xRot = -0.18f - lift * 2.55f;
                forearmL.xRot = -0.28f + lift * 0.18f;
                armL.zRot = -0.10f - lift * 0.24f;
                head.xRot = -0.38f * lift;
                if (action == Sexton.Action.PHASE) {
                    armR.xRot = -0.30f - lift * 2.35f;
                    forearmR.xRot = -0.32f + lift * 0.15f;
                    armR.zRot = 0.08f + lift * 0.32f;
                }
            }
            case RING -> {
                float raise = p < 0.6f ? AnimUtil.easeOutCubic(p / 0.6f) : 1 - AnimUtil.easeInQuad((p - 0.6f) / 0.4f) * 1.65f;
                armL.xRot = -0.18f - raise * 2.65f;
                forearmL.xRot = -0.28f + raise * 0.20f;
                body.xRot = 0.14f + Math.max(0, -raise) * 0.60f;
                coatBack.xRot = 0.25f + Math.max(0, -raise) * 0.45f;
            }
            default -> {
            }
        }

        stabilizeLantern(age, 0.12f + amount * 0.14f);
    }

    private void stabilizeLantern(float age, float swayAmp) {
        lantern.xRot = -(armL.xRot + forearmL.xRot + body.xRot) + Mth.sin(age * 0.16f) * swayAmp;
        lantern.zRot = -(armL.zRot + body.zRot) + Mth.cos(age * 0.13f) * swayAmp * 0.55f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        pose.pushPose();
        if (sink > 0) {
            pose.translate(0, sink / 16f, 0);
        }
        root.render(pose, buffer, light, overlay, color);
        pose.popPose();
    }
}
