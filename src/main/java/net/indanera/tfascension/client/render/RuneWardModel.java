package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;
import net.indanera.tfascension.entity.RuneWard;

public final class RuneWardModel extends EntityModel<RuneWard> {
    private final ModelPart root, crystal;

    public RuneWardModel() {
        root = createLayer().bakeRoot();
        crystal = root.getChild("Crystal");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("Plinth", CubeListBuilder.create().texOffs(24, 0).addBox(-5f, -4f, -5f, 10, 4, 10), PartPose.offset(0f, 24f, 0f));
        var crystalDef = root.addOrReplaceChild("Crystal", CubeListBuilder.create().texOffs(0, 0).addBox(-3f, -22f, -3f, 6, 22, 6).texOffs(8, 28).addBox(-2f, -26f, -2f, 4, 4, 4), PartPose.offset(0f, 20f, 0f));
        crystalDef.addOrReplaceChild("ShardA", CubeListBuilder.create().texOffs(0, 28).addBox(-1f, -11f, -1f, 2, 11, 2), PartPose.offsetAndRotation(3.5f, -5f, 0f, 0f, 0f, -0.35f));
        crystalDef.addOrReplaceChild("ShardB", CubeListBuilder.create().texOffs(0, 28).addBox(-1f, -11f, -1f, 2, 11, 2, new CubeDeformation(0.05f)), PartPose.offsetAndRotation(-3.5f, -8f, 0f, 0f, 0f, 0.35f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RuneWard e, float swing, float amount, float age, float yaw, float pitch) {
        crystal.yRot = age * .03f;
        crystal.y = 20 + Mth.sin(age * .1f) * .6f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}
