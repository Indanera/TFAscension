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
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedExtraModel;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import org.jspecify.annotations.Nullable;

public final class EchoBellRenderer implements BlockEntityRenderer<EchoBellBlockEntity, EchoBellRenderer.State> {
    private static final ExtraModelKey<BlockStateModel> PENDULUM = ExtraModelKey.create(
            () -> TFAscension.id("block/echo_bell_pendulum").toString());

    public static void registerModel() {
        var model = new SingleVariant.Unbaked(new Variant(TFAscension.id("block/echo_bell_pendulum")));
        ModelLoadingPlugin.register(context -> context.addModel(PENDULUM, new UnbakedExtraModel<>() {
            @Override
            public void resolveDependencies(ResolvableModel.Resolver resolver) {
                model.resolveDependencies(resolver);
            }

            @Override
            public BlockStateModel bake(ModelBaker baker) {
                return model.bake(baker);
            }
        }));
    }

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
        BlockStateModel model = ((FabricModelManager) Minecraft.getInstance().getModelManager()).getModel(PENDULUM);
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
