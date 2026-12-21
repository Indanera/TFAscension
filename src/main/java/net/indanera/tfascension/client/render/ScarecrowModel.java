package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.Scarecrow;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class ScarecrowModel extends EntityModel<Scarecrow> {
    private final ModelPart root, stake, body, head, hat, hatTip;
    private final ModelPart armL, forearmL, armR, forearmR, sickle;

    public ScarecrowModel() {
        root = createLayer().bakeRoot();
        stake = root.getChild("Stake");
        body = root.getChild("Body");
        head = body.getChild("Head");
        hat = head.getChild("Hat");
        hatTip = hat.getChild("HatTip");
        armL = body.getChild("ArmL");
        forearmL = armL.getChild("ForearmL");
        armR = body.getChild("ArmR");
        forearmR = armR.getChild("ForearmR");
        sickle = forearmR.getChild("Sickle");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        root.addOrReplaceChild("Stake", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0f, -1.0f, -1.0f, 2, 13, 2)
                .texOffs(10, 0).addBox(-1.5f, 0.5f, -1.5f, 3, 2, 3)
                .texOffs(10, 6).addBox(0.5f, 6.0f, -0.5f, 2, 1, 1),
                PartPose.offset(0, 12, 0));

        var body = root.addOrReplaceChild("Body", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-4.0f, -10.0f, -2.5f, 8, 10, 5)
                .texOffs(52, 0).addBox(-4.5f, -2.5f, -3.0f, 9, 2, 6)
                .texOffs(84, 0).addBox(-1.5f, -1.0f, -3.5f, 2, 4, 1)
                .texOffs(92, 0).addBox(-3.5f, -10.8f, -3.0f, 7, 2, 6)
                .texOffs(0, 18).addBox(-4.5f, -0.5f, -3.0f, 9, 5, 6)
                .texOffs(32, 18).addBox(-5.0f, 3.4f, -2.5f, 10, 2, 5, new CubeDeformation(-0.1f))
                .texOffs(64, 18).addBox(-6.0f, -9.2f, 1.5f, 12, 2, 2),
                PartPose.offset(0, 12, 0));

        var head = body.addOrReplaceChild("Head", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-4.0f, -8.0f, -4.0f, 8, 8, 8, new CubeDeformation(-0.04f))
                .texOffs(34, 32).addBox(-4.0f, -7.8f, -4.5f, 8, 2, 1, new CubeDeformation(0.05f))
                .texOffs(54, 32).addBox(-0.5f, -8.8f, -3.5f, 1, 2, 2),
                PartPose.offset(0, -10.2f, 0));

        var hat = head.addOrReplaceChild("Hat", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-6.0f, -1.0f, -6.0f, 12, 1, 12)
                .texOffs(50, 50).addBox(-4.0f, -4.0f, -4.0f, 8, 3, 8),
                PartPose.offsetAndRotation(0, -7.7f, 0, -0.07f, 0.05f, -0.14f));
        hat.addOrReplaceChild("HatTip", CubeListBuilder.create()
                .texOffs(84, 50).addBox(-3.0f, -3.0f, -3.0f, 6, 3, 6)
                .texOffs(110, 50).addBox(-1.5f, -5.4f, -1.0f, 3, 3, 3),
                PartPose.offsetAndRotation(0, -3.8f, 0, -0.22f, 0.0f, 0.26f));

        var armL = body.addOrReplaceChild("ArmL", CubeListBuilder.create()
                .texOffs(0, 68).addBox(0.0f, -1.5f, -1.5f, 5, 3, 3),
                PartPose.offset(4.0f, -8.4f, 0.0f));
        armL.addOrReplaceChild("ForearmL", CubeListBuilder.create()
                .texOffs(18, 68).addBox(0.0f, -1.5f, -1.5f, 4, 3, 3, new CubeDeformation(-0.05f))
                .texOffs(34, 68).addBox(3.4f, -2.0f, -2.0f, 3, 4, 4),
                PartPose.offset(4.6f, 0.0f, 0.0f));

        var armR = body.addOrReplaceChild("ArmR", CubeListBuilder.create()
                .texOffs(0, 68).mirror().addBox(-5.0f, -1.5f, -1.5f, 5, 3, 3),
                PartPose.offset(-4.0f, -8.4f, 0.0f));
        var forearmR = armR.addOrReplaceChild("ForearmR", CubeListBuilder.create()
                .texOffs(18, 68).mirror().addBox(-4.0f, -1.5f, -1.5f, 4, 3, 3, new CubeDeformation(-0.05f))
                .texOffs(34, 68).mirror().addBox(-6.4f, -2.0f, -2.0f, 3, 4, 4),
                PartPose.offset(-4.6f, 0.0f, 0.0f));

        forearmR.addOrReplaceChild("Sickle", CubeListBuilder.create()
                .texOffs(50, 68).addBox(-0.5f, -1.5f, -0.5f, 1, 6, 1)
                .texOffs(56, 68).addBox(-1.0f, 3.6f, -1.0f, 2, 1, 2, new CubeDeformation(0.04f))
                .texOffs(66, 68).addBox(-0.5f, 4.0f, -4.6f, 1, 2, 5, new CubeDeformation(0.04f))
                .texOffs(80, 68).addBox(-0.5f, 2.6f, -7.5f, 1, 2, 4, new CubeDeformation(0.0f))
                .texOffs(92, 68).addBox(-0.5f, 0.6f, -9.0f, 1, 3, 2, new CubeDeformation(-0.04f)),
                PartPose.offsetAndRotation(-4.9f, -0.2f, 0.0f, 0.0f, -Mth.HALF_PI, Mth.PI));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(Scarecrow e, float swing, float amount, float age, float yaw, float pitch) {
        float partial = age - e.tickCount;
        boolean dormant = e.isDormant();
        boolean watched = e.isWatched();
        float hop = dormant || watched ? 0 : Math.abs(Mth.sin(swing * 0.72f)) * 3.8f * Math.min(1, amount * 2);

        body.y = 12 - hop;
        stake.y = 12 - hop;
        body.xRot = 0;
        body.yRot = 0;

        if (dormant) {
            float sway = Mth.sin(age * 0.045f + e.getId()) * 0.035f;
            head.xRot = 0.42f;
            head.yRot = 0;
            head.zRot = 0.24f + sway;
            hatTip.zRot = 0.26f + sway * 1.4f;
            body.zRot = sway * 0.55f;
            stake.zRot = sway * 0.25f;
            armL.xRot = armR.xRot = 0;
            armL.yRot = armR.yRot = 0;
            armL.zRot = 0.08f + sway;
            armR.zRot = -0.08f + sway;
            forearmL.yRot = 0;
            forearmR.yRot = 0;
            forearmL.zRot = 0.16f + sway;
            forearmR.zRot = -0.16f + sway;
            sickle.xRot = 0.0f;
            sickle.yRot = -Mth.HALF_PI;
            sickle.zRot = Mth.PI - 0.35f;
            return;
        }

        float hopTilt = watched ? 0 : Mth.sin(swing * 0.72f) * 0.16f * Math.min(1, amount * 2);
        body.zRot = hopTilt;
        stake.zRot = hopTilt * 0.45f;
        body.xRot = watched ? 0.06f : 0.12f + Math.min(0.14f, amount * 0.25f);

        head.yRot = yaw * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD;
        head.zRot = watched ? 0.22f : Mth.sin(age * 0.22f + e.getId()) * 0.10f;
        hatTip.zRot = 0.26f + (watched ? 0.04f : Mth.sin(age * 0.22f + e.getId() - 0.6f) * 0.08f);

        float twitch = watched ? 0 : Mth.sin(age * 0.46f + e.getId()) * 0.09f;
        armL.yRot = 1.05f;
        armR.yRot = -1.05f;
        armL.zRot = 0.22f;
        armR.zRot = -0.22f;
        armL.xRot = twitch;

        forearmL.yRot = 0.35f;
        forearmL.zRot = 0.12f;
        forearmR.yRot = -0.35f;
        forearmR.zRot = -0.10f;

        float cut = AnimUtil.slashCurve(e.swing(partial));
        armR.xRot = -twitch + cut * 1.45f;
        forearmR.xRot = cut * 0.55f;
        body.yRot = -cut * 0.35f;
        sickle.xRot = 0.0f;
        sickle.yRot = -Mth.HALF_PI;
        sickle.zRot = Mth.PI + 0.12f - cut * 0.55f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
