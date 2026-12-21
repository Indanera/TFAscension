package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.BrambleStag;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class BrambleStagModel extends EntityModel<BrambleStag> {
    private final ModelPart root, body, neck, head, antlers, blooms, tail;
    private final ModelPart legFL, legFR, legBL, legBR;

    public BrambleStagModel() {
        root = createLayer().bakeRoot();
        body = root.getChild("Body");
        neck = body.getChild("Neck");
        head = neck.getChild("Head");
        antlers = head.getChild("Antlers");
        blooms = antlers.getChild("Blooms");
        tail = body.getChild("Tail");
        legFL = root.getChild("LegFL");
        legFR = root.getChild("LegFR");
        legBL = root.getChild("LegBL");
        legBR = root.getChild("LegBR");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var bodyDef = root.addOrReplaceChild("Body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0f, -4.0f, -8.0f, 8, 8, 16)
                .texOffs(0, 24).addBox(-4.5f, -3.5f, -8.8f, 9, 6, 6, new CubeDeformation(0.08f)),
                PartPose.offset(0f, 10.0f, 0f));

        bodyDef.addOrReplaceChild("Tail", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-1.5f, -1.5f, 0f, 3, 3, 4),
                PartPose.offsetAndRotation(0f, -2.2f, 7.8f, -0.35f, 0f, 0f));

        var neckDef = bodyDef.addOrReplaceChild("Neck", CubeListBuilder.create()
                .texOffs(30, 24).addBox(-2.5f, -8.5f, -2.5f, 5, 9, 5),
                PartPose.offsetAndRotation(0f, -2.5f, -6.5f, 0.28f, 0f, 0f));

        var headDef = neckDef.addOrReplaceChild("Head", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-3.0f, -4.2f, -5.0f, 6, 5, 7)
                .texOffs(26, 38).addBox(-2.0f, -2.5f, -8.8f, 4, 3, 4)
                .texOffs(42, 38).addBox(-4.8f, -5.5f, -0.5f, 2, 3, 1)
                .texOffs(42, 38).mirror().addBox(2.8f, -5.5f, -0.5f, 2, 3, 1),
                PartPose.offsetAndRotation(0f, -8.0f, -0.5f, -0.22f, 0f, 0f));

        var antlersDef = headDef.addOrReplaceChild("Antlers", CubeListBuilder.create(), PartPose.offset(0f, -4.0f, -1.0f));
        antlersDef.addOrReplaceChild("AntlerL", CubeListBuilder.create()
                .texOffs(14, 48).addBox(-0.5f, -7.0f, -0.5f, 1, 7, 1)
                .texOffs(18, 48).addBox(0.8f, -10.2f, 0.4f, 1, 5, 1)
                .texOffs(18, 48).addBox(-0.8f, -9.2f, -1.8f, 1, 4, 1),
                PartPose.offsetAndRotation(2.0f, 0.2f, 0f, -0.18f, -0.25f, 0.46f));
        antlersDef.addOrReplaceChild("AntlerR", CubeListBuilder.create()
                .texOffs(14, 48).mirror().addBox(-0.5f, -7.0f, -0.5f, 1, 7, 1)
                .texOffs(18, 48).mirror().addBox(-1.8f, -10.2f, 0.4f, 1, 5, 1)
                .texOffs(18, 48).mirror().addBox(-0.2f, -9.2f, -1.8f, 1, 4, 1),
                PartPose.offsetAndRotation(-2.0f, 0.2f, 0f, -0.18f, 0.25f, -0.46f));

        antlersDef.addOrReplaceChild("Blooms", CubeListBuilder.create()
                .texOffs(24, 48).addBox(4.8f, -8.8f, -0.8f, 3, 3, 3, new CubeDeformation(0.05f))
                .texOffs(24, 48).addBox(-7.8f, -8.5f, -0.6f, 3, 3, 3, new CubeDeformation(0.05f))
                .texOffs(24, 48).addBox(2.2f, -5.8f, -2.8f, 2, 2, 2)
                .texOffs(24, 48).addBox(-4.2f, -5.8f, -2.6f, 2, 2, 2),
                PartPose.ZERO);

        root.addOrReplaceChild("LegFL", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-1.5f, 0f, -1.5f, 3, 12, 3),
                PartPose.offset(2.6f, 12.0f, -5.5f));
        root.addOrReplaceChild("LegFR", CubeListBuilder.create()
                .texOffs(0, 48).mirror().addBox(-1.5f, 0f, -1.5f, 3, 12, 3),
                PartPose.offset(-2.6f, 12.0f, -5.5f));
        root.addOrReplaceChild("LegBL", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-1.5f, 0f, -1.5f, 3, 12, 3),
                PartPose.offset(2.6f, 12.0f, 5.5f));
        root.addOrReplaceChild("LegBR", CubeListBuilder.create()
                .texOffs(0, 48).mirror().addBox(-1.5f, 0f, -1.5f, 3, 12, 3),
                PartPose.offset(-2.6f, 12.0f, 5.5f));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(BrambleStag e, float swing, float amount, float age, float yaw, float pitch) {
        float stride = Mth.cos(swing * 0.66f) * 1.15f * amount;
        float ram = e.chargeProgress();

        antlers.visible = !e.isBaby();
        blooms.visible = e.hasBlooms() && !e.isBaby();

        body.y = 10.0f - Math.abs(Mth.sin(swing * 0.66f)) * amount * 0.8f;
        body.xRot = ram * 0.25f;

        neck.xRot = 0.28f + ram * 0.72f + Mth.sin(age * 0.06f) * 0.03f;
        head.yRot = Mth.clamp(yaw, -45f, 45f) * Mth.DEG_TO_RAD * 0.75f;
        head.xRot = -0.22f + pitch * Mth.DEG_TO_RAD * 0.55f + ram * 0.45f;

        tail.yRot = Mth.sin(age * 0.14f) * 0.18f;

        legFL.xRot = stride;
        legBR.xRot = stride;
        legFR.xRot = -stride;
        legBL.xRot = -stride;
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
