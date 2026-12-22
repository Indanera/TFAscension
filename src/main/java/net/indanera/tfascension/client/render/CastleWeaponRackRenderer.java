package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.indanera.tfascension.block.CastleWeaponRackBlock;
import net.indanera.tfascension.block.CastleWeaponRackBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class CastleWeaponRackRenderer implements BlockEntityRenderer<CastleWeaponRackBlockEntity, CastleWeaponRackRenderer.State> {
    public static final class State extends BlockEntityRenderState {
        final ItemStackRenderState[] items = new ItemStackRenderState[CastleWeaponRackBlockEntity.SLOTS];
        @Nullable Direction facing;

        State() {
            for (int i = 0; i < items.length; i++) {
                items[i] = new ItemStackRenderState();
            }
        }
    }

    private final ItemModelResolver itemModelResolver;

    public CastleWeaponRackRenderer(BlockEntityRendererProvider.Context ctx) {
        this.itemModelResolver = ctx.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CastleWeaponRackBlockEntity be, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        BlockState block = be.getBlockState();
        state.facing = block.getBlock() instanceof CastleWeaponRackBlock ? block.getValue(CastleWeaponRackBlock.FACING) : null;
        for (int i = 0; i < CastleWeaponRackBlockEntity.SLOTS; i++) {
            itemModelResolver.updateForTopItem(state.items[i], be.getItem(i), ItemDisplayContext.FIXED, be.getLevel(), null, i);
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.facing == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-state.facing.toYRot()));
        for (int i = 0; i < CastleWeaponRackBlockEntity.SLOTS; i++) {
            ItemStackRenderState item = state.items[i];
            if (item.isEmpty()) {
                continue;
            }
            float xOff = (i == 0) ? -0.22f : 0.22f;
            float zTilt = (i == 0) ? -42f : -48f;
            pose.pushPose();
            pose.translate(xOff, 0.02f, -0.34f);
            pose.mulPose(Axis.ZP.rotationDegrees(zTilt));
            pose.scale(0.68f, 0.68f, 0.68f);
            item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        pose.popPose();
    }
}
