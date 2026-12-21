package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.LostSoul;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class LostSoulModel extends EntityModel<LostSoul> {
    private final ModelPart root, spirit, hood, robe, core;
    private final ModelPart ribbonL, ribbonR;
    private final ModelPart armL, forearmL, armR, forearmR;
    private final ModelPart wisp1, wisp2, tip;
    private float restSink, restScale = 1, restAmt;

    public LostSoulModel() {
        root = createLayer().bakeRoot();
        spirit = root.getChild("Spirit");
        hood = spirit.getChild("Hood");
        robe = spirit.getChild("Robe");
        core = robe.getChild("Core");
        ribbonL = robe.getChild("RibbonL");
        ribbonR = robe.getChild("RibbonR");
        armL = robe.getChild("ArmL");
        forearmL = armL.getChild("ForearmL");
        armR = robe.getChild("ArmR");
        forearmR = armR.getChild("ForearmR");
        wisp1 = robe.getChild("Wisp1");
        wisp2 = wisp1.getChild("Wisp2");
        tip = wisp2.getChild("Tip");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var spirit = root.addOrReplaceChild("Spirit", CubeListBuilder.create(), PartPose.offset(0, 7.5f, 0));

        var hood = spirit.addOrReplaceChild("Hood", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5f, -5.5f, -2.5f, 5, 5, 5)
                .texOffs(20, 0).addBox(-3.5f, -6.5f, -3.5f, 7, 7, 7, new CubeDeformation(0.15f))
                .texOffs(48, 0).addBox(-3.0f, -7.2f, -4.3f, 6, 2, 2),
                PartPose.offset(0, -1.0f, 0));

        hood.addOrReplaceChild("HoodTail", CubeListBuilder.create()
                .texOffs(48, 5).addBox(-2.0f, -4.8f, 2.8f, 4, 5, 3),
                PartPose.offsetAndRotation(0, 0, 0, 0.28f, 0, 0));

        var robe = spirit.addOrReplaceChild("Robe", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-3.5f, 0.0f, -2.5f, 7, 7, 5)
                .texOffs(24, 15).addBox(-4.5f, -0.5f, -3.0f, 9, 3, 6, new CubeDeformation(0.12f)),
                PartPose.offset(0, -0.8f, 0));

        robe.addOrReplaceChild("Core", CubeListBuilder.create()
                .texOffs(54, 15).addBox(-1.5f, -1.5f, -0.5f, 3, 3, 1),
                PartPose.offset(0, 3.0f, -2.35f));

        robe.addOrReplaceChild("RibbonL", CubeListBuilder.create()
                .texOffs(54, 20).addBox(0.0f, 0.0f, -1.5f, 1, 6, 3),
                PartPose.offsetAndRotation(3.7f, 2.5f, 0.4f, 0.10f, 0.0f, -0.14f));
        robe.addOrReplaceChild("RibbonR", CubeListBuilder.create()
                .texOffs(54, 20).mirror().addBox(-1.0f, 0.0f, -1.5f, 1, 6, 3),
                PartPose.offsetAndRotation(-3.7f, 2.5f, 0.4f, 0.10f, 0.0f, 0.14f));

        var armL = robe.addOrReplaceChild("ArmL", CubeListBuilder.create()
                .texOffs(0, 29).addBox(-1.0f, 0.0f, -1.5f, 2, 5, 3),
                PartPose.offset(4.6f, 0.6f, 0.0f));
        armL.addOrReplaceChild("ForearmL", CubeListBuilder.create()
                .texOffs(10, 29).addBox(-1.0f, 0.0f, -1.5f, 2, 4, 3, new CubeDeformation(-0.05f))
                .texOffs(20, 29).addBox(-0.5f, 3.5f, -1.0f, 1, 3, 2),
                PartPose.offset(0.0f, 4.4f, 0.0f));

        var armR = robe.addOrReplaceChild("ArmR", CubeListBuilder.create()
                .texOffs(0, 29).mirror().addBox(-1.0f, 0.0f, -1.5f, 2, 5, 3),
                PartPose.offset(-4.6f, 0.6f, 0.0f));
        armR.addOrReplaceChild("ForearmR", CubeListBuilder.create()
                .texOffs(10, 29).mirror().addBox(-1.0f, 0.0f, -1.5f, 2, 4, 3, new CubeDeformation(-0.05f))
                .texOffs(20, 29).mirror().addBox(-0.5f, 3.5f, -1.0f, 1, 3, 2),
                PartPose.offset(0.0f, 4.4f, 0.0f));

        var wisp1 = robe.addOrReplaceChild("Wisp1", CubeListBuilder.create()
                .texOffs(0, 39).addBox(-3.0f, 0.0f, -2.0f, 6, 5, 4),
                PartPose.offset(0.0f, 6.5f, 0.0f));
        var wisp2 = wisp1.addOrReplaceChild("Wisp2", CubeListBuilder.create()
                .texOffs(20, 39).addBox(-2.0f, 0.0f, -1.5f, 4, 5, 3),
                PartPose.offset(0.0f, 4.4f, 0.35f));
        wisp2.addOrReplaceChild("Tip", CubeListBuilder.create()
                .texOffs(34, 39).addBox(-1.0f, 0.0f, -1.0f, 2, 4, 2),
                PartPose.offset(0.0f, 4.3f, 0.4f));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void prepareMobModel(LostSoul e, float swing, float amount, float partial) {
        float rest = e.restProgress(partial);
        restAmt = rest;
        restSink = rest * 14f;
        restScale = 1f - rest * 0.7f;
    }

    @Override
    public void setupAnim(LostSoul e, float swing, float amount, float age, float yaw, float pitch) {
        float id = e.getId() * 1.3f;
        float bob = Mth.sin(age * 0.085f + id) * 1.35f;
        float driftTilt = Mth.sin(age * 0.055f + id) * 0.08f;

        spirit.y = 7.5f + bob;
        spirit.zRot = driftTilt;
        spirit.xRot = Math.min(0.28f, amount * 0.45f);

        hood.yRot = yaw * Mth.DEG_TO_RAD;
        hood.xRot = Mth.lerp(restAmt, pitch * Mth.DEG_TO_RAD * 0.5f + 0.10f - spirit.xRot * 0.5f, -0.35f);
        hood.zRot = Mth.sin(age * 0.06f + id) * 0.07f;

        float corePulse = 0.92f + 0.14f * Mth.sin(age * 0.16f + id);
        core.xScale = core.yScale = corePulse;

        float moveDrag = Math.min(0.75f, amount * 0.8f);
        wisp1.xRot = 0.16f + Mth.sin(age * 0.10f + id) * 0.12f + moveDrag * 0.55f;
        wisp1.zRot = Mth.sin(age * 0.075f + id + 0.8f) * 0.11f;
        wisp2.xRot = 0.22f + Mth.sin(age * 0.10f + id - 0.8f) * 0.16f + moveDrag * 0.45f;
        wisp2.zRot = Mth.sin(age * 0.075f + id - 0.5f) * 0.14f;
        tip.xRot = 0.28f + Mth.sin(age * 0.10f + id - 1.6f) * 0.22f + moveDrag * 0.35f;
        tip.zRot = Mth.sin(age * 0.075f + id - 1.4f) * 0.18f;

        ribbonL.xRot = 0.14f + moveDrag * 0.5f + Mth.sin(age * 0.12f + id) * 0.12f;
        ribbonR.xRot = 0.14f + moveDrag * 0.5f + Mth.sin(age * 0.12f + id + 1.5f) * 0.12f;
        ribbonL.zRot = -0.16f - Mth.sin(age * 0.09f + id) * 0.10f;
        ribbonR.zRot = 0.16f + Mth.sin(age * 0.09f + id + 1.2f) * 0.10f;

        float follow = e.isFollowing() ? 1.0f : 0.0f;
        float reachUpper = Mth.lerp(restAmt, Mth.lerp(follow, -0.25f, -0.95f), -0.65f);
        float reachLower = Mth.lerp(restAmt, Mth.lerp(follow, -0.22f, -0.45f), -0.75f);

        armL.xRot = reachUpper + Mth.sin(age * 0.09f + id) * 0.12f;
        armR.xRot = reachUpper + Mth.sin(age * 0.09f + id + 1.4f) * 0.12f;
        armL.zRot = Mth.lerp(restAmt, -0.14f + Mth.sin(age * 0.07f + id) * 0.06f, 0.22f);
        armR.zRot = Mth.lerp(restAmt, 0.14f - Mth.sin(age * 0.07f + id) * 0.06f, -0.22f);
        armL.yRot = Mth.lerp(follow, 0.0f, -0.18f);
        armR.yRot = Mth.lerp(follow, 0.0f, 0.18f);

        forearmL.xRot = reachLower + Mth.sin(age * 0.09f + id - 0.7f) * 0.10f;
        forearmR.xRot = reachLower + Mth.sin(age * 0.09f + id + 0.7f) * 0.10f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        pose.pushPose();
        pose.translate(0, restSink / 16f, 0);
        if (restScale != 1) {
            pose.scale(restScale, restScale, restScale);
        }
        root.render(pose, buffer, light, overlay, color);
        pose.popPose();
    }
}
