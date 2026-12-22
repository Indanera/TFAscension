package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.indanera.tfascension.block.DisplayCaseBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class DisplayCaseRenderer implements BlockEntityRenderer<DisplayCaseBlockEntity> {
    public DisplayCaseRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(DisplayCaseBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        ItemStack stack = be.getItem();
        if (stack.isEmpty() || be.getLevel() == null) {
            return;
        }
        float time = be.getLevel().getGameTime() + partialTick + (be.getBlockPos().asLong() & 63) * 7;
        pose.pushPose();
        pose.translate(0.5, 0.74 + Math.sin(time * 0.05) * 0.02, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(time * 1.2f));
        pose.scale(0.55f, 0.55f, 0.55f);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay,
                pose, buffers, be.getLevel(), (int) be.getBlockPos().asLong());
        pose.popPose();
    }
}
