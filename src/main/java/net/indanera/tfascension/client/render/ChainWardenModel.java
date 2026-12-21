package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.ChainWarden;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class ChainWardenModel extends EntityModel<ChainWarden> {
    private final ModelPart root, waist, tabard1, tabard2, tassetR, tassetL, body, head, armR, armL, shackleL, censer, legR, legL;

    public ChainWardenModel() {
        root = createLayer().bakeRoot();
        waist = root.getChild("Waist");
        tabard1 = waist.getChild("Tabard1");
        tabard2 = tabard1.getChild("Tabard2");
        tassetR = waist.getChild("TassetR");
        tassetL = waist.getChild("TassetL");
        body = root.getChild("Body");
        head = body.getChild("Head");
        armR = body.getChild("ArmR");
        armL = body.getChild("ArmL");
        shackleL = armL.getChild("ShackleL");
        censer = armR.getChild("Censer");
        legR = root.getChild("LegR");
        legL = root.getChild("LegL");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var waistDef = root.addOrReplaceChild("Waist", CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-5.5f, -1f, -3.5f, 11, 3, 7, new CubeDeformation(0.06f))
                        .texOffs(32, 50).addBox(3.8f, 0.5f, -3.8f, 3, 4, 1),
                PartPose.offset(0f, 11f, 0f));

        waistDef.addOrReplaceChild("TassetR", CubeListBuilder.create()
                        .texOffs(0, 43).addBox(-1.5f, 0f, -3.5f, 2, 6, 7, new CubeDeformation(-0.04f)),
                PartPose.offsetAndRotation(-5.2f, 1f, 0f, 0f, 0f, 0.2f));
        waistDef.addOrReplaceChild("TassetL", CubeListBuilder.create()
                        .texOffs(0, 43).mirror().addBox(-0.5f, 0f, -3.5f, 2, 6, 7, new CubeDeformation(-0.04f)),
                PartPose.offsetAndRotation(5.2f, 1f, 0f, 0f, 0f, -0.2f));

        var tab1 = waistDef.addOrReplaceChild("Tabard1", CubeListBuilder.create()
                        .texOffs(18, 43).addBox(-3f, 0f, -0.5f, 6, 6, 1),
                PartPose.offsetAndRotation(0f, 1.8f, -3.6f, -0.06f, 0f, 0f));
        tab1.addOrReplaceChild("Tabard2", CubeListBuilder.create()
                        .texOffs(18, 50).addBox(-3f, 0f, -0.5f, 6, 5, 1, new CubeDeformation(-0.05f)),
                PartPose.offsetAndRotation(0f, 6f, 0f, -0.05f, 0f, 0f));

        var bodyDef = root.addOrReplaceChild("Body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.5f, -13f, -3.5f, 11, 12, 7)
                        .texOffs(102, 11).addBox(-4.5f, -11.5f, -4.6f, 9, 8, 2)
                        .texOffs(32, 43).addBox(-2f, -9.5f, -4.1f, 4, 4, 2)
                        .texOffs(80, 11).addBox(-4f, -12f, 3.5f, 8, 9, 3),
                PartPose.offsetAndRotation(0f, 11f, 0f, 0.1f, 0f, 0f));

        bodyDef.addOrReplaceChild("Gorget", CubeListBuilder.create()
                        .texOffs(68, 0).addBox(-4.5f, -1f, -4.5f, 9, 2, 9, new CubeDeformation(0.05f)),
                PartPose.offset(0f, -13.5f, 0f));

        bodyDef.addOrReplaceChild("PauldronR", CubeListBuilder.create()
                        .texOffs(36, 16).addBox(-4f, -2f, -4f, 6, 4, 8, new CubeDeformation(0.05f))
                        .texOffs(64, 16).addBox(-4.5f, 1.5f, -3.5f, 1, 4, 7)
                        .texOffs(116, 29).addBox(-2.5f, -5f, -1f, 2, 3, 2),
                PartPose.offsetAndRotation(-7f, -12f, 0f, 0f, 0f, 0.25f));

        bodyDef.addOrReplaceChild("PauldronL", CubeListBuilder.create()
                        .texOffs(36, 16).mirror().addBox(-2f, -2f, -4f, 6, 4, 8, new CubeDeformation(0.05f))
                        .texOffs(64, 16).mirror().addBox(3.5f, 1.5f, -3.5f, 1, 4, 7)
                        .texOffs(116, 29).mirror().addBox(0.5f, -5f, -1f, 2, 3, 2),
                PartPose.offsetAndRotation(7f, -12f, 0f, 0f, 0f, -0.25f));

        var headDef = bodyDef.addOrReplaceChild("Head", CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-4f, -8f, -4f, 8, 8, 8)
                        .texOffs(80, 35).addBox(-3.5f, -6f, -4.8f, 7, 5, 1)
                        .texOffs(104, 0).addBox(-1f, -11.5f, -3.5f, 2, 4, 7),
                PartPose.offset(0f, -14f, -0.8f));

        headDef.addOrReplaceChild("HornR", CubeListBuilder.create()
                        .texOffs(116, 23).addBox(-1f, -4f, -1f, 2, 4, 2),
                PartPose.offsetAndRotation(-4.2f, -6.5f, -0.5f, 0.15f, 0f, -0.45f));
        headDef.addOrReplaceChild("HornL", CubeListBuilder.create()
                        .texOffs(116, 23).mirror().addBox(-1f, -4f, -1f, 2, 4, 2),
                PartPose.offsetAndRotation(4.2f, -6.5f, -0.5f, 0.15f, 0f, 0.45f));

        var armRDef = bodyDef.addOrReplaceChild("ArmR", CubeListBuilder.create()
                        .texOffs(44, 28).addBox(-2f, 0f, -2f, 4, 6, 4)
                        .texOffs(60, 27).addBox(-2.5f, 6f, -2.5f, 5, 7, 5),
                PartPose.offsetAndRotation(-7.5f, -11f, 0f, -0.58f, 0f, 0.12f));

        armRDef.addOrReplaceChild("Censer", CubeListBuilder.create()
                        .texOffs(44, 39).addBox(-1f, 0f, -1f, 2, 4.5f, 2)
                        .texOffs(52, 39).addBox(-2.5f, 4.0f, -2.5f, 5, 2, 5)
                        .texOffs(0, 29).addBox(-3.5f, 6.0f, -3.5f, 7, 7, 7)
                        .texOffs(28, 29).addBox(-2f, 7.5f, -2f, 4, 4, 4)
                        .texOffs(52, 46).addBox(-4.5f, 8.0f, -1f, 9, 3, 2)
                        .texOffs(74, 41).addBox(-1f, 8.0f, -4.5f, 2, 3, 9, new CubeDeformation(-0.04f))
                        .texOffs(96, 41).addBox(-1.5f, 13.0f, -1.5f, 3, 3, 3),
                PartPose.offset(-0.5f, 12.2f, -0.5f));

        var armLDef = bodyDef.addOrReplaceChild("ArmL", CubeListBuilder.create()
                        .texOffs(44, 28).mirror().addBox(-2f, 0f, -2f, 4, 6, 4)
                        .texOffs(60, 27).mirror().addBox(-2.5f, 6f, -2.5f, 5, 7, 5),
                PartPose.offsetAndRotation(7.5f, -11f, 0f, -0.18f, 0f, -0.08f));

        armLDef.addOrReplaceChild("ShackleL", CubeListBuilder.create()
                        .texOffs(44, 39).addBox(-1f, 0f, -1f, 2, 7, 2)
                        .texOffs(96, 47).addBox(-2.5f, 6.5f, -1.5f, 5, 2, 3)
                        .texOffs(112, 47).addBox(-2.5f, 8.5f, -1.5f, 2, 4, 3)
                        .texOffs(112, 47).mirror().addBox(0.5f, 8.5f, -1.5f, 2, 4, 3),
                PartPose.offset(0.5f, 12.2f, 0f));

        root.addOrReplaceChild("LegR", CubeListBuilder.create()
                        .texOffs(80, 23).addBox(-2f, 0f, -2f, 4, 6, 4)
                        .texOffs(96, 23).addBox(-2.5f, 6f, -3f, 5, 7, 5)
                        .texOffs(116, 35).addBox(-2f, 4.5f, -3.5f, 4, 3, 1),
                PartPose.offset(-2.8f, 11f, 0f));

        root.addOrReplaceChild("LegL", CubeListBuilder.create()
                        .texOffs(80, 23).mirror().addBox(-2f, 0f, -2f, 4, 6, 4)
                        .texOffs(96, 23).mirror().addBox(-2.5f, 6f, -3f, 5, 7, 5)
                        .texOffs(116, 35).mirror().addBox(-2f, 4.5f, -3.5f, 4, 3, 1),
                PartPose.offset(2.8f, 11f, 0f));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(ChainWarden e, float swing, float amount, float age, float yaw, float pitch) {
        float partial = age - e.tickCount;
        float hook = e.hookWindup() > 0 ? Mth.clamp((14f - e.hookWindup() + partial) / 14f, 0f, 1f) : 0f;
        float atk = AnimUtil.heavySwing(e.swingProgress(partial));
        float walk = Mth.cos(swing * 0.55f) * amount;
        float stomp = Math.abs(Mth.sin(swing * 0.55f)) * amount;
        float breath = Mth.sin(age * 0.08f);

        float yShift = -stomp * 0.7f;
        waist.y = 11f + yShift;
        body.y = 11f + yShift;

        body.xRot = 0.1f + breath * 0.025f + 0.08f * amount - 0.16f * hook
                - 0.2f * Math.max(0f, atk) + 0.32f * Math.max(0f, -atk);
        body.yRot = -0.35f * hook - 0.32f * atk + walk * 0.06f;

        head.yRot = Mth.clamp(yaw, -45f, 45f) * Mth.DEG_TO_RAD - body.yRot * 0.55f;
        head.xRot = pitch * Mth.DEG_TO_RAD - 0.08f;

        legR.xRot = walk * 0.8f;
        legL.xRot = -walk * 0.8f;

        tabard1.xRot = -0.06f - Math.abs(walk) * 0.45f + Mth.sin(age * 0.1f) * 0.04f;
        tabard2.xRot = -0.05f + Mth.sin((age - 4f) * 0.1f) * 0.06f;
        tassetR.zRot = 0.2f + Math.max(0f, walk) * 0.22f;
        tassetL.zRot = -0.2f - Math.max(0f, -walk) * 0.22f;

        if (atk != 0f) {
            armR.xRot = -0.58f - 2.0f * Math.max(0f, atk) + 1.1f * Math.max(0f, -atk);
            armR.zRot = 0.12f + 0.25f * Math.max(0f, atk);
        } else {
            armR.xRot = -0.58f + walk * 0.45f + breath * 0.03f;
            armR.zRot = 0.12f;
        }
        censer.xRot = -armR.xRot * 0.65f + Mth.sin(age * 0.14f) * 0.14f + 0.45f * Math.abs(atk);
        censer.zRot = Mth.cos(age * 0.11f) * 0.1f;

        armL.xRot = -0.18f - walk * 0.45f - 1.75f * hook;
        armL.yRot = 0.38f * hook;
        armL.zRot = -0.08f - 0.25f * hook;
        shackleL.xRot = -armL.xRot * 0.7f + Mth.sin(age * 0.18f) * 0.16f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
