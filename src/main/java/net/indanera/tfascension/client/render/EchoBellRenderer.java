package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.EchoBellBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class EchoBellRenderer implements BlockEntityRenderer<EchoBellBlockEntity> {
    public static final ModelResourceLocation PENDULUM =
            ModelResourceLocation.standalone(TFAscension.id("block/echo_bell_pendulum"));

    public EchoBellRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(EchoBellBlockEntity bell, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        float angle = bell.swingAngle(partialTick);
        double pivotY = 13.5 / 16;
        pose.pushPose();
        pose.translate(.5, pivotY, .5);
        pose.mulPose(Axis.XP.rotationDegrees(angle));
        pose.translate(-.5, -pivotY, -.5);

        Minecraft minecraft = Minecraft.getInstance();
        var model = minecraft.getModelManager().getModel(PENDULUM);
        minecraft.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.solidBlockSheet()),
                bell.getBlockState(), model, 1f, 1f, 1f, packedLight, packedOverlay, ModelData.EMPTY, null);
        pose.popPose();
    }
}
