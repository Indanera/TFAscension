package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.GlacierOwl;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class GlacierOwlModel extends EntityModel<GlacierOwl> {
    private final ModelPart root, body, head, earL, earR, wingL, wingOuterL, wingR, wingOuterR, tail, talonL, talonR;

    public GlacierOwlModel() {
        root = createLayer().bakeRoot();
        body = root.getChild("Body");
        head = body.getChild("Head");
        earL = head.getChild("EarL");
        earR = head.getChild("EarR");
        wingL = body.getChild("WingL");
        wingOuterL = wingL.getChild("WingOuterL");
        wingR = body.getChild("WingR");
        wingOuterR = wingR.getChild("WingOuterR");
        tail = body.getChild("Tail");
        talonL = body.getChild("TalonL");
        talonR = body.getChild("TalonR");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var bodyDef = root.addOrReplaceChild("Body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0f, -9.0f, -3.5f, 8, 9, 7)
                .texOffs(30, 0).addBox(-3.0f, -7.8f, -4.2f, 6, 6, 2, new CubeDeformation(0.08f)),
                PartPose.offset(0f, 21.4f, 0f));

        var headDef = bodyDef.addOrReplaceChild("Head", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3.5f, -6.0f, -3.5f, 7, 6, 7)
                .texOffs(28, 16).addBox(-3.0f, -5.0f, -4.1f, 6, 4, 1)
                .texOffs(42, 16).addBox(-1.0f, -2.8f, -5.2f, 2, 2, 2),
                PartPose.offset(0f, -9.0f, -0.3f));
        headDef.addOrReplaceChild("EarL", CubeListBuilder.create()
                .texOffs(50, 16).addBox(0f, -3.0f, -0.5f, 2, 3, 1),
                PartPose.offsetAndRotation(2.2f, -5.2f, -1.5f, 0.15f, -0.2f, 0.35f));
        headDef.addOrReplaceChild("EarR", CubeListBuilder.create()
                .texOffs(50, 16).mirror().addBox(-2f, -3.0f, -0.5f, 2, 3, 1),
                PartPose.offsetAndRotation(-2.2f, -5.2f, -1.5f, 0.15f, 0.2f, -0.35f));

        var wingLDef = bodyDef.addOrReplaceChild("WingL", CubeListBuilder.create()
                .texOffs(0, 30).addBox(0f, 0f, -3.0f, 2, 8, 6),
                PartPose.offset(4.0f, -8.2f, 0f));
        wingLDef.addOrReplaceChild("WingOuterL", CubeListBuilder.create()
                .texOffs(16, 30).addBox(0.5f, 0f, -2.5f, 1, 7, 5),
                PartPose.offset(0f, 7.6f, 0.3f));

        var wingRDef = bodyDef.addOrReplaceChild("WingR", CubeListBuilder.create()
                .texOffs(0, 30).mirror().addBox(-2f, 0f, -3.0f, 2, 8, 6),
                PartPose.offset(-4.0f, -8.2f, 0f));
        wingRDef.addOrReplaceChild("WingOuterR", CubeListBuilder.create()
                .texOffs(16, 30).mirror().addBox(-1.5f, 0f, -2.5f, 1, 7, 5),
                PartPose.offset(0f, 7.6f, 0.3f));

        bodyDef.addOrReplaceChild("Tail", CubeListBuilder.create()
                .texOffs(28, 30).addBox(-3.0f, -0.5f, 0f, 6, 1, 6),
                PartPose.offsetAndRotation(0f, -1.2f, 3.2f, -0.55f, 0f, 0f));

        bodyDef.addOrReplaceChild("TalonL", CubeListBuilder.create()
                .texOffs(0, 46).addBox(-1.0f, 0f, -1.5f, 2, 3, 2),
                PartPose.offset(1.8f, -0.4f, -0.3f));
        bodyDef.addOrReplaceChild("TalonR", CubeListBuilder.create()
                .texOffs(0, 46).mirror().addBox(-1.0f, 0f, -1.5f, 2, 3, 2),
                PartPose.offset(-1.8f, -0.4f, -0.3f));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(GlacierOwl e, float swing, float amount, float age, float yaw, float pitch) {
        float partial = age - e.tickCount;
        float fly = e.wingSpread(partial);
        float phase = age * 0.42f + e.getId() * 0.7f;
        float flap = (Mth.sin(phase) + 0.18f * Mth.sin(2.0f * phase)) * 0.56f * fly;
        float outerFlap = Mth.sin(phase - 0.65f) * 0.38f * fly;

        float breath = Mth.sin(age * 0.10f + e.getId()) * 0.03f * (1f - fly);
        body.y = 21.4f - fly * 2.2f + Mth.sin(phase - 1.0f) * 0.75f * fly;
        body.xRot = Mth.lerp(fly, 0.06f + breath, 0.52f) + Mth.sin(phase) * 0.04f * fly;

        head.yRot = Mth.clamp(yaw, -110f, 110f) * Mth.DEG_TO_RAD;
        head.xRot = Mth.lerp(fly, -breath, -0.44f) + pitch * Mth.DEG_TO_RAD * 0.65f;
        head.zRot = Mth.sin(age * 0.07f + e.getId() * 2.1f) * 0.09f * (1f - fly);

        float earTwitch = Mth.sin(age * 0.14f + e.getId() * 1.3f) * 0.05f;
        earL.zRot = 0.35f + earTwitch;
        earR.zRot = -0.35f - earTwitch;

        wingL.zRot = Mth.lerp(fly, -0.06f, -1.38f) - flap;
        wingR.zRot = Mth.lerp(fly, 0.06f, 1.38f) + flap;
        wingOuterL.zRot = Mth.lerp(fly, 0.04f, -0.18f) - outerFlap;
        wingOuterR.zRot = Mth.lerp(fly, -0.04f, 0.18f) + outerFlap;

        tail.xRot = Mth.lerp(fly, -0.55f, -0.10f) + Mth.sin(age * 0.2f + e.getId()) * 0.06f;

        float walk = Mth.cos(swing * 0.9f) * 0.65f * amount * (1f - fly);
        talonL.xRot = Mth.lerp(fly, walk - body.xRot, 0.62f);
        talonR.xRot = Mth.lerp(fly, -walk - body.xRot, 0.62f);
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
