package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.EchoBellBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.jspecify.annotations.Nullable;

public final class EchoBellRenderer implements BlockEntityRenderer<EchoBellBlockEntity, EchoBellRenderer.State> {
    public static final StandaloneModelKey<BlockStateModel> PENDULUM = new StandaloneModelKey<>(
            (ModelDebugName) () -> TFAscension.id("block/echo_bell_pendulum").toString());

    public static final class State extends BlockEntityRenderState {
        float angle;
    }

    public EchoBellRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EchoBellBlockEntity bell, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(bell, state, partialTick, cameraPosition, breakProgress);
        state.angle = bell.swingAngle(partialTick);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        BlockStateModel model = Minecraft.getInstance().getModelManager().getStandaloneModel(PENDULUM);
        if (model == null) {
            return;
        }
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42L), parts);
        double pivotY = 13.5 / 16;
        pose.pushPose();
        pose.translate(.5, pivotY, .5);
        pose.mulPose(Axis.XP.rotationDegrees(state.angle));
        pose.translate(-.5, -pivotY, -.5);
        collector.submitBlockModel(pose, Sheets.cutoutBlockSheet(), parts, new int[0], state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
