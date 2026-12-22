package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.ShackledWraith;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class ShackledWraithModel extends EntityModel<ShackledWraith> {
    private final ModelPart root, body, head, core, coreRing, armR, armL, chainR, chainL, yokeChainR, yokeChainL, tail, mid, wisp;

    public ShackledWraithModel() {
        root = createLayer().bakeRoot();
        body = root.getChild("Body");
        head = body.getChild("Head");
        core = body.getChild("SoulCore");
        coreRing = core.getChild("CoreRing");
        yokeChainR = body.getChild("YokeChainR");
        yokeChainL = body.getChild("YokeChainL");
        armR = body.getChild("ArmR");
        armL = body.getChild("ArmL");
        chainR = armR.getChild("ChainR");
        chainL = armL.getChild("ChainL");
        tail = body.getChild("ShroudTail");
        mid = tail.getChild("ShroudMid");
        wisp = mid.getChild("ShroudWisp");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var bodyDef = root.addOrReplaceChild("Body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5f, -9.5f, -2f, 7, 9, 4)
                        .texOffs(22, 0).addBox(-4.5f, -10f, -2.5f, 9, 9, 5, new CubeDeformation(0.12f))
                        .texOffs(24, 16).addBox(-6.5f, -11.5f, -2.5f, 13, 2, 5)
                        .texOffs(60, 16).addBox(-3.5f, -12.2f, -3.5f, 7, 2, 7, new CubeDeformation(0.06f)),
                PartPose.offsetAndRotation(0f, 8f, 0f, 0.12f, 0f, 0f));

        bodyDef.addOrReplaceChild("YokeChainR", CubeListBuilder.create()
                        .texOffs(12, 40).addBox(-1f, 0f, -1f, 2, 5, 2),
                PartPose.offset(-5.6f, -9.5f, 0f));
        bodyDef.addOrReplaceChild("YokeChainL", CubeListBuilder.create()
                        .texOffs(12, 40).mirror().addBox(-1f, 0f, -1f, 2, 5, 2),
                PartPose.offset(5.6f, -9.5f, 0f));

        var coreDef = bodyDef.addOrReplaceChild("SoulCore", CubeListBuilder.create()
                        .texOffs(88, 16).addBox(-2f, -2f, -2f, 4, 4, 4),
                PartPose.offset(0f, -5.2f, -0.4f));
        coreDef.addOrReplaceChild("CoreRing", CubeListBuilder.create()
                        .texOffs(104, 16).addBox(-3f, -0.5f, -3f, 6, 1, 6),
                PartPose.ZERO);

        bodyDef.addOrReplaceChild("Head", CubeListBuilder.create()
                        .texOffs(0, 14).addBox(-3f, -6.5f, -3f, 6, 6, 6, new CubeDeformation(-0.04f))
                        .texOffs(50, 0).addBox(-4f, -7.5f, -4f, 8, 8, 8, new CubeDeformation(0.16f))
                        .texOffs(82, 0).addBox(-2.5f, -9.5f, -1.2f, 5, 3, 7),
                PartPose.offset(0f, -11.5f, -0.5f));

        var armRDef = bodyDef.addOrReplaceChild("ArmR", CubeListBuilder.create()
                        .texOffs(60, 26).addBox(-1.5f, 0f, -1.5f, 3, 10, 3)
                        .texOffs(72, 26).addBox(-2f, 1.5f, -2f, 4, 7, 4, new CubeDeformation(-0.04f))
                        .texOffs(88, 26).addBox(-2f, 8f, -2f, 4, 2, 4, new CubeDeformation(0.06f))
                        .texOffs(104, 26).addBox(-1.5f, 10f, -1.5f, 3, 3, 3),
                PartPose.offsetAndRotation(-5.5f, -9.2f, 0f, -0.88f, 0f, 0.2f));
        armRDef.addOrReplaceChild("ChainR", CubeListBuilder.create()
                        .texOffs(116, 26).addBox(-1f, 0f, -1f, 2, 8, 2)
                        .texOffs(0, 40).addBox(-1.5f, 7.5f, -1.5f, 3, 3, 3),
                PartPose.offset(-0.4f, 9.5f, 0f));

        var armLDef = bodyDef.addOrReplaceChild("ArmL", CubeListBuilder.create()
                        .texOffs(60, 26).mirror().addBox(-1.5f, 0f, -1.5f, 3, 10, 3)
                        .texOffs(72, 26).mirror().addBox(-2f, 1.5f, -2f, 4, 7, 4, new CubeDeformation(-0.04f))
                        .texOffs(88, 26).mirror().addBox(-2f, 8f, -2f, 4, 2, 4, new CubeDeformation(0.06f))
                        .texOffs(104, 26).mirror().addBox(-1.5f, 10f, -1.5f, 3, 3, 3),
                PartPose.offsetAndRotation(5.5f, -9.2f, 0f, -0.88f, 0f, -0.2f));
        armLDef.addOrReplaceChild("ChainL", CubeListBuilder.create()
                        .texOffs(116, 26).mirror().addBox(-1f, 0f, -1f, 2, 8, 2)
                        .texOffs(0, 40).mirror().addBox(-1.5f, 7.5f, -1.5f, 3, 3, 3),
                PartPose.offset(0.4f, 9.5f, 0f));

        var tailDef = bodyDef.addOrReplaceChild("ShroudTail", CubeListBuilder.create()
                        .texOffs(0, 26).addBox(-4f, 0f, -2.5f, 8, 7, 5),
                PartPose.offset(0f, -0.5f, 0f));
        var midDef = tailDef.addOrReplaceChild("ShroudMid", CubeListBuilder.create()
                        .texOffs(26, 26).addBox(-3f, 0f, -2f, 6, 6, 4),
                PartPose.offset(0f, 6.2f, 0.2f));
        midDef.addOrReplaceChild("ShroudWisp", CubeListBuilder.create()
                        .texOffs(46, 26).addBox(-2f, 0f, -1.5f, 4, 6, 3),
                PartPose.offset(0f, 5.2f, 0.3f));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(ShackledWraith e, float swing, float amount, float age, float yaw, float pitch) {
        float hover = Mth.sin(age * 0.13f);
        boolean charging = e.isCharging();

        body.y = 7.5f + hover * 1.4f - (charging ? 1.8f : 0f);
        body.xRot = (charging ? -0.18f : 0.12f) + 0.18f * amount;
        body.zRot = Mth.sin(age * 0.08f) * 0.06f;

        head.yRot = Mth.clamp(yaw, -55f, 55f) * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD - (charging ? 0.25f : 0f);

        core.yRot = age * (charging ? 0.34f : 0.12f);
        core.xRot = age * 0.08f;
        coreRing.yRot = -age * (charging ? 0.5f : 0.22f);
        coreRing.zRot = Mth.sin(age * 0.12f) * 0.45f;
        float coreScale = charging ? 1.32f + Mth.sin(age * 0.6f) * 0.12f : 1.0f + hover * 0.06f;
        core.xScale = core.yScale = core.zScale = coreScale;

        yokeChainR.xRot = -body.xRot * 0.8f + Mth.sin(age * 0.16f) * 0.14f;
        yokeChainL.xRot = -body.xRot * 0.8f + Mth.cos(age * 0.16f) * 0.14f;

        if (charging) {
            armR.xRot = -2.2f + Mth.sin(age * 0.5f) * 0.12f;
            armL.xRot = -2.2f - Mth.sin(age * 0.5f) * 0.12f;
            armR.zRot = 0.55f;
            armL.zRot = -0.55f;
        } else {
            armR.xRot = -0.92f + hover * 0.12f;
            armL.xRot = -0.92f - hover * 0.12f;
            armR.zRot = 0.2f + 0.08f * Mth.cos(age * 0.1f);
            armL.zRot = -0.2f - 0.08f * Mth.cos(age * 0.1f);
        }

        chainR.xRot = -armR.xRot * 0.8f + Mth.sin(age * 0.18f) * 0.16f;
        chainL.xRot = -armL.xRot * 0.8f + Mth.cos(age * 0.18f) * 0.16f;

        tail.xRot = 0.18f * amount + Mth.sin(age * 0.14f) * 0.12f;
        mid.xRot = 0.22f * amount + Mth.sin(age * 0.14f - 0.9f) * 0.16f;
        wisp.xRot = 0.26f * amount + Mth.sin(age * 0.14f - 1.8f) * 0.2f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
