package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.Fieldweaver;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class FieldweaverModel extends EntityModel<Fieldweaver> {
    private final ModelPart root, body, skirt1, skirt2, skirt3, head, armR, armL, staff, spindle, halo;

    public FieldweaverModel() {
        root = createLayer().bakeRoot();
        body = root.getChild("Body");
        skirt1 = body.getChild("Skirt1");
        skirt2 = skirt1.getChild("Skirt2");
        skirt3 = skirt2.getChild("Skirt3");
        head = body.getChild("Head");
        armR = body.getChild("ArmR");
        armL = body.getChild("ArmL");
        staff = armR.getChild("Staff");
        spindle = body.getChild("Spindle");
        halo = root.getChild("Halo");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var bodyDef = root.addOrReplaceChild("Body", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-4f, -10f, -2.5f, 8, 10, 5)
                .texOffs(98, 25).addBox(-1.5f, -9f, -3f, 3, 7, 1), PartPose.offsetAndRotation(0f, 8f, 0f, 0.06f, 0f, 0f));
        var skirt1Def = bodyDef.addOrReplaceChild("Skirt1", CubeListBuilder.create().texOffs(34, 25).addBox(-4.5f, 0f, -3f, 9, 6, 6), PartPose.offset(0f, 0f, 0f));
        var skirt2Def = skirt1Def.addOrReplaceChild("Skirt2", CubeListBuilder.create().texOffs(0, 25).addBox(-5f, 0f, -3.5f, 10, 5, 7), PartPose.offset(0f, 6f, 0f));
        skirt2Def.addOrReplaceChild("Skirt3", CubeListBuilder.create().texOffs(78, 0).addBox(-5.5f, 0f, -4f, 11, 4, 8), PartPose.offset(0f, 5f, 0f));
        bodyDef.addOrReplaceChild("Mantle", CubeListBuilder.create()
                .texOffs(64, 25).addBox(-5f, -1f, -3.5f, 10, 3, 7)
                .texOffs(28, 37).addBox(-5f, -2f, 1.5f, 2, 1, 2)
                .texOffs(28, 37).addBox(-1f, -2f, 1.5f, 2, 1, 2)
                .texOffs(28, 37).addBox(3f, -2f, 1.5f, 2, 1, 2), PartPose.offset(0f, -10f, 0f));
        var headDef = bodyDef.addOrReplaceChild("Head", CubeListBuilder.create()
                .texOffs(4, 0).addBox(-4f, -8f, -4f, 8, 8, 8, new CubeDeformation(0.05f))
                .texOffs(106, 25).addBox(-1.5f, -10f, -1f, 3, 2, 4), PartPose.offset(0f, -10f, -0.5f));
        headDef.addOrReplaceChild("Hood", hood(), PartPose.ZERO);
        bodyDef.addOrReplaceChild("Spindle", spindle(), PartPose.offsetAndRotation(0f, -6f, 4.3f, 0.55f, 0f, 0f));
        var armRDef = bodyDef.addOrReplaceChild("ArmR", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-3f, 0f, -2f, 4, 9, 4)
                .texOffs(0, 37).addBox(-2.5f, 9f, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(-5f, -9f, 0f, -1.08f, 0f, 0.1f));
        bodyDef.addOrReplaceChild("ArmL", CubeListBuilder.create()
                .texOffs(62, 0).mirror().addBox(-1f, 0f, -2f, 4, 9, 4)
                .texOffs(0, 37).mirror().addBox(-0.5f, 9f, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(5f, -9f, 0f, 0f, 0f, -0.1f));
        armRDef.addOrReplaceChild("Staff", staff(), PartPose.offsetAndRotation(-1f, 10.5f, -1f, 0.9f, 0f, 0f));
        root.addOrReplaceChild("Halo", halo(), PartPose.offset(0f, 3f, 0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static CubeListBuilder hood() {
        return CubeListBuilder.create()
                .texOffs(12, 0).addBox(-4f, -9f, -1f, 3, 2, 3)
                .texOffs(12, 0).addBox(1f, -9f, -1f, 3, 2, 3)
                .texOffs(12, 0).addBox(-4f, -9f, 2f, 4, 2, 2)
                .texOffs(12, 0).addBox(0f, -9f, 2f, 4, 2, 2)
                .texOffs(12, 0).addBox(-4f, -7f, 3f, 4, 4, 2)
                .texOffs(12, 0).addBox(0f, -7f, 3f, 4, 4, 2)
                .texOffs(12, 0).addBox(-4f, -3f, 2.5f, 4, 3, 2)
                .texOffs(12, 0).addBox(0f, -3f, 2.5f, 4, 3, 2)
                .texOffs(12, 0).addBox(-5.2f, -7f, -1f, 1, 4, 3)
                .texOffs(12, 0).addBox(4.2f, -7f, -1f, 1, 4, 3);
    }

    private static CubeListBuilder spindle() {
        return CubeListBuilder.create()
                .texOffs(12, 0).addBox(-0.4f, -3.4f, -0.4f, 0.8f, 6.8f, 0.8f)
                .texOffs(12, 0).addBox(-1.7f, -1.5f, -1.5f, 0.7f, 3f, 3f)
                .texOffs(12, 0).addBox(1f, -1.5f, -1.5f, 0.7f, 3f, 3f)
                .texOffs(12, 0).addBox(-1.15f, -0.85f, -0.85f, 2.3f, 1.7f, 1.7f);
    }

    private static CubeListBuilder staff() {
        return CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5f, -14f, -0.5f, 1, 24, 1)
                .texOffs(36, 37).addBox(-2.5f, -18f, -0.5f, 5, 1, 1)
                .texOffs(36, 37).addBox(-2.5f, -14f, -0.5f, 5, 1, 1, new CubeDeformation(0.05f))
                .texOffs(20, 37).addBox(-2.5f, -17f, -0.5f, 1, 3, 1)
                .texOffs(20, 37).addBox(1.5f, -17f, -0.5f, 1, 3, 1)
                .texOffs(12, 37).addBox(-1f, -16.5f, -1f, 2, 2, 2)
                .texOffs(24, 37).addBox(-1.4f, -16.8f, -0.5f, 2.8f, 0.5f, 1)
                .texOffs(24, 37).addBox(-1.4f, -15.5f, -0.5f, 2.8f, 0.5f, 1);
    }

    private static CubeListBuilder halo() {
        CubeListBuilder ring = CubeListBuilder.create();
        ring.texOffs(24, 37).addBox(-0.5f, -1.5f, -8.2f, 1, 3, 1);
        ring.texOffs(24, 37).addBox(-0.5f, -1.5f, 7.2f, 1, 3, 1);
        ring.texOffs(24, 37).addBox(-8.2f, -1.5f, -0.5f, 1, 3, 1);
        ring.texOffs(24, 37).addBox(7.2f, -1.5f, -0.5f, 1, 3, 1);
        float d = 5.4f;
        ring.texOffs(24, 37).addBox(d, -1.5f, d, 1, 3, 1);
        ring.texOffs(24, 37).addBox(-d - 1f, -1.5f, d, 1, 3, 1);
        ring.texOffs(24, 37).addBox(d, -1.5f, -d - 1f, 1, 3, 1);
        ring.texOffs(24, 37).addBox(-d - 1f, -1.5f, -d - 1f, 1, 3, 1);
        return ring;
    }

    @Override
    public void setupAnim(Fieldweaver e, float swing, float amount, float age, float yaw, float pitch) {
        float cast = AnimUtil.castCurve(e.castProgress(age - e.tickCount));
        float bob = Mth.sin(age * .1f) * 1.25f;
        float weave = Mth.sin(age * .35f);

        body.y = 8f + bob - cast * 1.1f;
        body.xRot = .06f + .15f * amount - .1f * cast;
        body.zRot = Mth.sin(age * .06f) * .04f;

        boolean away = e.shuttleAway();
        halo.visible = !away;
        halo.y = 3f + bob * .7f - cast * 6f;
        halo.yRot = age * .14f + cast * 2.6f;
        halo.xRot = .08f + .2f * cast * Mth.sin(age * .22f);
        float charge = 1f + cast * .28f;
        halo.xScale = halo.yScale = halo.zScale = charge;

        head.yRot = Mth.clamp(yaw, -50f, 50f) * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD - .14f * cast;

        armR.xRot = -.18f - 1.75f * cast - Mth.cos(swing * .6662f) * .25f * amount;
        armR.yRot = 0f;
        armR.zRot = .1f + .22f * cast;
        float staffPitch = 1.15f * cast;
        staff.xRot = Mth.clamp(staffPitch, .9f, 1.15f);
        armR.xRot += staffPitch - staff.xRot;

        armL.xRot = Mth.lerp(cast, .4f + weave * .15f, -1.2f) + Mth.cos(swing * .6662f) * .25f * amount;
        armL.yRot = Mth.lerp(cast, .6f, .22f * Mth.cos(age * .35f));
        armL.zRot = Mth.lerp(cast, -.05f, -.4f);

        spindle.xRot = .55f + weave * .08f;
        spindle.yRot = age * (.12f + cast * .35f);
        spindle.zRot = 0f;

        skirt1.xRot = .14f * amount + .12f * cast + Mth.sin(age * .11f) * .035f;
        skirt2.xRot = .1f * amount + Mth.sin((age - 4.5f) * .11f) * .055f;
        skirt3.xRot = .14f * amount + Mth.sin((age - 9f) * .11f) * .075f;

        float pulse = e.pulseProgress(age - e.tickCount);
        if (pulse > 0f) {
            halo.visible = true;
            float swell = 1f + pulse * 1.2f;
            halo.xScale = halo.yScale = halo.zScale = swell;
            halo.y = 3f + bob * .4f;
            halo.yRot = age * (.25f + pulse);
            halo.xRot = .4f * pulse;
            body.xRot = .2f * pulse;
            armR.xRot = -1.05f;
            armR.yRot = -.35f * pulse;
            armR.zRot = .7f + .4f * pulse;
            armL.xRot = -1.05f;
            armL.yRot = .35f * pulse;
            armL.zRot = -.7f - .4f * pulse;
            staff.xRot = .35f;
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
