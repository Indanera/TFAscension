package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.GloamWisp;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class GloamWispModel extends EntityModel<GloamWisp> {
    private final ModelPart root, core, cage, wingTopR, wingTopL, wingBotR, wingBotL, spark1, spark2;

    public GloamWispModel() {
        root = createLayer().bakeRoot();
        core = root.getChild("Core");
        cage = core.getChild("Cage");
        wingTopR = core.getChild("WingTopR");
        wingTopL = core.getChild("WingTopL");
        wingBotR = core.getChild("WingBotR");
        wingBotL = core.getChild("WingBotL");
        spark1 = core.getChild("Spark1");
        spark2 = spark1.getChild("Spark2");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var coreDef = root.addOrReplaceChild("Core", CubeListBuilder.create().texOffs(0, 0).addBox(-2f, -2.5f, -2f, 4, 5, 4).texOffs(52, 0).addBox(-1f, -4.5f, -1f, 2, 2, 2).texOffs(52, 0).addBox(-1f, 2.5f, -1f, 2, 2, 2), PartPose.offset(0f, 15f, 0f));
        coreDef.addOrReplaceChild("Cage", CubeListBuilder.create().texOffs(16, 0).addBox(-2.5f, -3.5f, -2.5f, 5, 1, 5, new CubeDeformation(0.05f)).texOffs(16, 0).addBox(-2.5f, 2.5f, -2.5f, 5, 1, 5, new CubeDeformation(0.05f)).texOffs(18, 9).addBox(-1f, -5f, -1f, 2, 1, 2, new CubeDeformation(0.05f)).texOffs(36, 0).addBox(-2.5f, -2.5f, -2.5f, 1, 5, 1, new CubeDeformation(0.1f)).texOffs(36, 0).addBox(1.5f, -2.5f, -2.5f, 1, 5, 1, new CubeDeformation(0.1f)).texOffs(36, 0).addBox(-2.5f, -2.5f, 1.5f, 1, 5, 1, new CubeDeformation(0.1f)).texOffs(36, 0).addBox(1.5f, -2.5f, 1.5f, 1, 5, 1, new CubeDeformation(0.1f)), PartPose.offset(0f, 0f, 0f));
        coreDef.addOrReplaceChild("WingTopR", CubeListBuilder.create().texOffs(40, 0).addBox(-5f, -2f, -0.5f, 5, 3, 1).texOffs(26, 9).addBox(-7f, -3.5f, -0.5f, 3, 2, 1, new CubeDeformation(0.05f)), PartPose.offsetAndRotation(-2.5f, -1f, 0f, 0f, 0.25f, -0.15f));
        coreDef.addOrReplaceChild("WingTopL", CubeListBuilder.create().texOffs(40, 0).mirror().addBox(0f, -2f, -0.5f, 5, 3, 1).texOffs(26, 9).mirror().addBox(4f, -3.5f, -0.5f, 3, 2, 1, new CubeDeformation(0.05f)), PartPose.offsetAndRotation(2.5f, -1f, 0f, 0f, -0.25f, 0.15f));
        coreDef.addOrReplaceChild("WingBotR", CubeListBuilder.create().texOffs(8, 9).addBox(-4f, -1f, -0.5f, 4, 2, 1), PartPose.offsetAndRotation(-2.2f, 1f, 0.5f, 0f, 0.2f, 0.15f));
        coreDef.addOrReplaceChild("WingBotL", CubeListBuilder.create().texOffs(8, 9).mirror().addBox(0f, -1f, -0.5f, 4, 2, 1), PartPose.offsetAndRotation(2.2f, 1f, 0.5f, 0f, -0.2f, -0.15f));
        var spark1Def = coreDef.addOrReplaceChild("Spark1", CubeListBuilder.create().texOffs(0, 9).addBox(-1f, 0f, -1f, 2, 2, 2), PartPose.offset(0f, 5.5f, 0f));
        spark1Def.addOrReplaceChild("Spark2", CubeListBuilder.create().texOffs(34, 9).addBox(-0.5f, 0f, -0.5f, 1, 1, 1), PartPose.offset(0f, 3f, 0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(GloamWisp e, float swing, float amount, float age, float yaw, float pitch) {
        core.y = 14.5f + Mth.sin(age * .22f) * 1.3f;
        core.xRot = .12f + amount * .32f + Mth.cos(age * .22f) * .08f;
        core.zRot = Mth.sin(age * .14f) * .12f;

        cage.yRot = Mth.sin(age * .06f) * .18f;

        float flapTop = Mth.sin(age * .85f);
        float flapBot = Mth.sin(age * .85f - .7f);
        wingTopR.yRot = .35f + flapTop * .68f;
        wingTopL.yRot = -wingTopR.yRot;
        wingTopR.zRot = -.18f + flapTop * .22f;
        wingTopL.zRot = -wingTopR.zRot;

        wingBotR.yRot = .25f + flapBot * .52f;
        wingBotL.yRot = -wingBotR.yRot;
        wingBotR.zRot = .15f - flapBot * .18f;
        wingBotL.zRot = -wingBotR.zRot;

        spark1.xRot = .2f * amount + Mth.sin(age * .28f) * .22f;
        spark1.zRot = Mth.cos(age * .23f) * .18f;
        spark2.xRot = .25f * amount + Mth.sin((age - 3.5f) * .28f) * .28f;
        spark2.zRot = Mth.cos((age - 3.5f) * .23f) * .22f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
