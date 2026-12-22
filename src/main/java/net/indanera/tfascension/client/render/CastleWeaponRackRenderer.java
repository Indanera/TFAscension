package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.indanera.tfascension.block.CastleWeaponRackBlock;
import net.indanera.tfascension.block.CastleWeaponRackBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class CastleWeaponRackRenderer implements BlockEntityRenderer<CastleWeaponRackBlockEntity> {
    public CastleWeaponRackRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(CastleWeaponRackBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        BlockState state = be.getBlockState();
        if (!(state.getBlock() instanceof CastleWeaponRackBlock)) {
            return;
        }
        Direction facing = state.getValue(CastleWeaponRackBlock.FACING);
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));

        for (int i = 0; i < CastleWeaponRackBlockEntity.SLOTS; i++) {
            ItemStack stack = be.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            float xOff = (i == 0) ? -0.22f : 0.22f;
            float zTilt = (i == 0) ? -42f : -48f;
            pose.pushPose();
            pose.translate(xOff, 0.02f, -0.34f);
            pose.mulPose(Axis.ZP.rotationDegrees(zTilt));
            pose.scale(0.68f, 0.68f, 0.68f);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, pose, buffers, be.getLevel(), i);
            pose.popPose();
        }
        pose.popPose();
    }
}
