package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.CinderNewt;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class CinderNewtModel extends EntityModel<CinderNewt> {
    private final ModelPart root, body, head, tail1, tail2;
    private final ModelPart legFL, legFR, legBL, legBR;

    public CinderNewtModel() {
        root = createLayer().bakeRoot();
        body = root.getChild("Body");
        head = body.getChild("Head");
        tail1 = body.getChild("Tail1");
        tail2 = tail1.getChild("Tail2");
        legFL = body.getChild("LegFL");
        legFR = body.getChild("LegFR");
        legBL = body.getChild("LegBL");
        legBR = body.getChild("LegBR");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var bodyDef = root.addOrReplaceChild("Body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5f, -2.5f, -5.5f, 7, 5, 11)
                .texOffs(36, 0).addBox(-0.5f, -5.2f, -4.5f, 1, 3, 9),
                PartPose.offset(0f, 20.5f, 0f));

        var headDef = bodyDef.addOrReplaceChild("Head", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3.5f, -2.5f, -5.5f, 7, 4, 6, new CubeDeformation(0.05f)),
                PartPose.offset(0f, -0.3f, -5.2f));
        headDef.addOrReplaceChild("GillL", CubeListBuilder.create()
                .texOffs(26, 16).addBox(0f, -2.2f, -0.5f, 3, 4, 1),
                PartPose.offsetAndRotation(3.3f, -0.8f, -1.2f, 0f, -0.45f, 0.18f));
        headDef.addOrReplaceChild("GillR", CubeListBuilder.create()
                .texOffs(26, 16).mirror().addBox(-3f, -2.2f, -0.5f, 3, 4, 1),
                PartPose.offsetAndRotation(-3.3f, -0.8f, -1.2f, 0f, 0.45f, -0.18f));

        var tail1Def = bodyDef.addOrReplaceChild("Tail1", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-2.0f, -1.9f, 0f, 4, 4, 7)
                .texOffs(40, 26).addBox(-0.5f, -4.2f, 0.5f, 1, 3, 6),
                PartPose.offset(0f, 0.3f, 5.2f));
        tail1Def.addOrReplaceChild("Tail2", CubeListBuilder.create()
                .texOffs(22, 26).addBox(-1.0f, -1.2f, 0f, 2, 3, 7)
                .texOffs(40, 26).addBox(-0.5f, -3.2f, 0.5f, 1, 3, 6),
                PartPose.offset(0f, 0.2f, 6.6f));

        bodyDef.addOrReplaceChild("LegFL", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-1.0f, 0f, -1.0f, 2, 4, 2),
                PartPose.offsetAndRotation(3.8f, 0.6f, -3.6f, 0f, 0f, -0.42f));
        bodyDef.addOrReplaceChild("LegFR", CubeListBuilder.create()
                .texOffs(0, 38).mirror().addBox(-1.0f, 0f, -1.0f, 2, 4, 2),
                PartPose.offsetAndRotation(-3.8f, 0.6f, -3.6f, 0f, 0f, 0.42f));
        bodyDef.addOrReplaceChild("LegBL", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-1.0f, 0f, -1.0f, 2, 4, 2),
                PartPose.offsetAndRotation(3.8f, 0.6f, 3.6f, 0f, 0f, -0.42f));
        bodyDef.addOrReplaceChild("LegBR", CubeListBuilder.create()
                .texOffs(0, 38).mirror().addBox(-1.0f, 0f, -1.0f, 2, 4, 2),
                PartPose.offsetAndRotation(-3.8f, 0.6f, 3.6f, 0f, 0f, 0.42f));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CinderNewt e, float swing, float amount, float age, float yaw, float pitch) {
        float scurry = Mth.cos(swing * 1.15f) * 0.95f * amount;
        float sway = Mth.sin(age * 0.14f) * 0.14f + Mth.sin(swing * 1.15f) * amount * 0.35f;

        body.y = 20.5f + Mth.sin(age * 0.12f) * 0.15f;
        body.yRot = sway * 0.25f;

        head.yRot = Mth.clamp(yaw, -45f, 45f) * Mth.DEG_TO_RAD * 0.7f - body.yRot;
        head.xRot = pitch * Mth.DEG_TO_RAD * 0.5f;

        tail1.yRot = -sway * 0.85f;
        tail2.yRot = -Mth.sin((age - 3.5f) * 0.14f) * 0.22f - Mth.sin(swing * 1.15f - 0.8f) * amount * 0.45f;

        legFL.xRot = scurry;
        legBR.xRot = scurry;
        legFR.xRot = -scurry;
        legBL.xRot = -scurry;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        if (this.young) {
            pose.pushPose();
            pose.scale(0.55f, 0.55f, 0.55f);
            pose.translate(0.0, 1.25, 0.0);
            root.render(pose, buffer, light, overlay, color);
            pose.popPose();
        } else {
            root.render(pose, buffer, light, overlay, color);
        }
    }
}
