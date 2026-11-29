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
    private final ModelPart root, body, head, skirt1, skirt2, skirt3, armR, armL, rapier;

    public HollowCourtierModel() {
        root = createLayer().bakeRoot();
        body = root.getChild("Body");
        head = body.getChild("Head");
        skirt1 = body.getChild("Skirt1");
        skirt2 = skirt1.getChild("Skirt2");
        skirt3 = skirt2.getChild("Skirt3");
        armR = body.getChild("ArmR");
        armL = body.getChild("ArmL");
        rapier = armR.getChild("Rapier");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var bodyDef = root.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(0, 0).addBox(-4f, -12f, -2.5f, 8, 12, 5).texOffs(108, 17).addBox(-2f, -11f, -3f, 4, 8, 1).texOffs(66, 29).addBox(-1f, -9f, -3.5f, 2, 2, 1), PartPose.offsetAndRotation(0f, 8f, 0f, 0.06f, 0f, 0f));
        bodyDef.addOrReplaceChild("Collar", CubeListBuilder.create().texOffs(76, 17).mirror(false).addBox(-5f, -1.5f, -2.5f, 10, 3, 6, new CubeDeformation(0.05f)).texOffs(48, 29).mirror(false).addBox(-5.5f, -3.5f, 0f, 2, 2, 3).texOffs(48, 29).mirror().addBox(3.5f, -3.5f, 0f, 2, 2, 3), PartPose.offset(0f, -12f, 0f));
        bodyDef.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(26, 0).addBox(-4f, -8f, -4f, 8, 8, 8, new CubeDeformation(0.1f)).texOffs(0, 29).addBox(-2f, -10f, -1f, 4, 2, 5).texOffs(34, 29).addBox(-3f, -6.5f, -4.5f, 6, 5, 1).texOffs(82, 29).addBox(-3.5f, -8.5f, -4.4f, 7, 1, 1).texOffs(78, 29).addBox(-0.5f, -10.5f, -4.4f, 1, 2, 1), PartPose.offset(0f, -13f, -0.5f));
        var skirt1Def = bodyDef.addOrReplaceChild("Skirt1", CubeListBuilder.create().texOffs(34, 17).addBox(-4.5f, 0f, -3f, 9, 6, 6), PartPose.offset(0f, 0f, 0f));
        var skirt2Def = skirt1Def.addOrReplaceChild("Skirt2", CubeListBuilder.create().texOffs(0, 17).addBox(-5f, 0f, -3.5f, 10, 5, 7), PartPose.offset(0f, 6f, 0f));
        skirt2Def.addOrReplaceChild("Skirt3", CubeListBuilder.create().texOffs(88, 0).addBox(-5.5f, 0f, -4f, 11, 5, 8), PartPose.offset(0f, 5f, 0f));
        var armRDef = bodyDef.addOrReplaceChild("ArmR", CubeListBuilder.create().texOffs(64, 17).addBox(-3f, 0f, -1.5f, 3, 9, 3).texOffs(18, 29).addBox(-3.5f, 7f, -2f, 4, 3, 4).texOffs(58, 29).addBox(-2.5f, 10f, -1f, 2, 2, 2), PartPose.offsetAndRotation(-5f, -11f, 0f, 0f, 0f, 0.08f));
        bodyDef.addOrReplaceChild("ArmL", CubeListBuilder.create().texOffs(64, 17).mirror().addBox(0f, 0f, -1.5f, 3, 9, 3).texOffs(18, 29).mirror().addBox(-0.5f, 7f, -2f, 4, 3, 4).texOffs(58, 29).mirror().addBox(0.5f, 10f, -1f, 2, 2, 2), PartPose.offsetAndRotation(5f, -11f, 0f, 0f, 0f, -0.08f));
        armRDef.addOrReplaceChild("Rapier", CubeListBuilder.create().texOffs(98, 29).addBox(-2f, -0.5f, -1.5f, 4, 1, 1).texOffs(72, 29).addBox(-0.5f, -0.5f, 0.5f, 1, 1, 2).texOffs(58, 0).addBox(-0.5f, -1f, -15f, 1, 2, 14), PartPose.offset(-1.5f, 11f, -0.5f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(HollowCourtier e, float swing, float amount, float age, float yaw, float pitch) {
        float partial = age - e.tickCount;
        float lunge = AnimUtil.lungeCurve(e.thrustProgress(partial));
        boolean ambush = e.isAmbushing();
        float hover = Mth.sin(age * .09f);

        body.y = 7.4f + hover * .9f + (ambush ? 1.1f : 0f) - Math.max(0f, lunge) * .7f;
        body.xRot = .08f + (ambush ? .24f : 0f) + .16f * amount + .26f * Math.max(0f, lunge);
        body.yRot = -.22f + .52f * lunge;
        body.zRot = Mth.sin(age * .06f) * .04f - .08f * lunge;

        head.yRot = yaw * Mth.DEG_TO_RAD - body.yRot * .65f;
        head.xRot = pitch * Mth.DEG_TO_RAD - (ambush ? .16f : 0f) - .14f * Math.max(0f, lunge);

        armR.xRot = (ambush ? -.35f : -.58f) - .98f * lunge + hover * .04f;
        armR.yRot = -.18f + .16f * lunge;
        armR.zRot = .1f - .08f * lunge;
        rapier.xRot = .22f + .75f * Math.max(0f, lunge) - .2f * Math.min(0f, lunge);
        rapier.z = -.5f;

        armL.xRot = .28f + .45f * Math.max(0f, lunge) - .15f * amount;
        armL.yRot = .2f;
        armL.zRot = -.42f - .32f * Math.max(0f, lunge) + hover * .05f;

        float trail = .22f * amount + .25f * Math.max(0f, lunge);
        skirt1.xRot = trail + Mth.sin(age * .13f) * .04f;
        skirt2.xRot = trail * .75f + Mth.sin((age - 4.5f) * .13f) * .06f;
        skirt3.xRot = trail * .9f + Mth.sin((age - 9f) * .13f) * .08f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
