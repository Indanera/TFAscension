package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.RegentThroneBlockEntity;
import net.indanera.tfascension.entity.TwilightRegent;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class RegentThroneRenderer implements BlockEntityRenderer<RegentThroneBlockEntity, RegentThroneRenderer.State> {
    public static final class State extends BlockEntityRenderState {
        RegentThroneBlockEntity be;
        float partialTick;
    }

    private static final Identifier IVORY = TFAscension.id("textures/block/castle_ivory_trim.png");
    private static final Identifier SLATE = TFAscension.id("textures/block/gloam_bricks.png");
    private static final Identifier BRONZE = TFAscension.id("textures/block/bell_bronze_block.png");
    private static final Identifier RUNE_GLOW = TFAscension.id("textures/block/dawn_lamp.png");
    private static final Identifier REGENT_TEX = TFAscension.id("textures/entity/twilight_regent.png");
    private static final RenderType REGENT_GLOW = RenderTypes.eyes(TFAscension.id("textures/entity/twilight_regent_glow.png"));

    private final TwilightRegentModel seatedRegent = new TwilightRegentModel();

    public RegentThroneRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public AABB getRenderBoundingBox(RegentThroneBlockEntity blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        return new AABB(pos.getX() - 2, pos.getY(), pos.getZ() - 2, pos.getX() + 3, pos.getY() + 6, pos.getZ() + 3);
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RegentThroneBlockEntity be, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.be = be;
        state.partialTick = partialTick;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        RegentThroneBlockEntity be = state.be;
        float partialTick = state.partialTick;
        int packedLight = state.lightCoords, packedOverlay = OverlayTexture.NO_OVERLAY;
        Direction facing = be.getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)
                ? be.getBlockState().getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
        float time = be.getLevel() != null ? be.getLevel().getGameTime() + partialTick : 0f;
        boolean defeated = be.defeated();

        pose.pushPose();
        pose.translate(0.5, 0.0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));

        Geo ivory = new Geo(collector, RenderTypes.entitySolid(IVORY));
        box(pose, ivory, -1.45f, 0.00f, -0.85f, 1.45f, 0.25f, 0.95f, packedLight, packedOverlay, 255, 255, 255);
        box(pose, ivory, -1.20f, 0.25f, -0.78f, 1.20f, 0.50f, 0.72f, packedLight, packedOverlay, 255, 255, 255);
        for (float sx : new float[]{-1f, 1f}) {
            float x0 = sx < 0 ? -1.32f : 0.94f;
            float x1 = sx < 0 ? -0.94f : 1.32f;
            box(pose, ivory, x0, 0.50f, -0.78f, x1, 3.85f, -0.26f, packedLight, packedOverlay, 255, 255, 255);
            box(pose, ivory, x0 - 0.05f, 3.85f, -0.83f, x1 + 0.05f, 4.05f, -0.21f, packedLight, packedOverlay, 255, 255, 255);
            box(pose, ivory, x0 + 0.06f, 4.05f, -0.68f, x1 - 0.06f, 4.35f, -0.36f, packedLight, packedOverlay, 255, 255, 255);
            float ax0 = sx < 0 ? -1.22f : 0.80f;
            float ax1 = sx < 0 ? -0.80f : 1.22f;
            box(pose, ivory, ax0, 0.50f, -0.26f, ax1, 1.48f, 0.62f, packedLight, packedOverlay, 255, 255, 255);
            box(pose, ivory, ax0 - 0.05f, 1.48f, -0.28f, ax1 + 0.05f, 1.64f, 0.70f, packedLight, packedOverlay, 255, 255, 255);
        }
        box(pose, ivory, -0.96f, 3.58f, -0.75f, 0.96f, 3.80f, -0.28f, packedLight, packedOverlay, 255, 255, 255);

        Geo slate = new Geo(collector, RenderTypes.entitySolid(SLATE));
        box(pose, slate, -0.92f, 0.50f, -0.60f, 0.92f, 1.05f, 0.56f, packedLight, packedOverlay, 255, 255, 255);
        box(pose, slate, -0.94f, 1.05f, -0.72f, 0.94f, 3.58f, -0.32f, packedLight, packedOverlay, 255, 255, 255);
        box(pose, slate, -0.72f, 3.80f, -0.68f, 0.72f, 4.22f, -0.35f, packedLight, packedOverlay, 255, 255, 255);
        box(pose, slate, -0.32f, 4.22f, -0.64f, 0.32f, 4.78f, -0.39f, packedLight, packedOverlay, 255, 255, 255);
        box(pose, slate, -0.78f, 1.05f, -0.44f, 0.78f, 1.22f, 0.50f, packedLight, packedOverlay, 118, 72, 168);
        box(pose, slate, -0.68f, 1.22f, -0.32f, 0.68f, 3.40f, -0.25f, packedLight, packedOverlay, 96, 56, 146);

        Geo bronze = new Geo(collector, RenderTypes.entitySolid(BRONZE));
        box(pose, bronze, -1.24f, 0.46f, 0.66f, 1.24f, 0.54f, 0.76f, packedLight, packedOverlay, 255, 240, 200);
        box(pose, bronze, -0.82f, 1.00f, 0.52f, 0.82f, 1.12f, 0.60f, packedLight, packedOverlay, 255, 240, 200);
        box(pose, bronze, -0.74f, 1.22f, -0.31f, -0.68f, 3.48f, -0.23f, packedLight, packedOverlay, 255, 240, 200);
        box(pose, bronze, 0.68f, 1.22f, -0.31f, 0.74f, 3.48f, -0.23f, packedLight, packedOverlay, 255, 240, 200);
        box(pose, bronze, -0.74f, 3.40f, -0.31f, 0.74f, 3.52f, -0.23f, packedLight, packedOverlay, 255, 240, 200);
        box(pose, bronze, -1.16f, 1.64f, 0.48f, -0.86f, 1.78f, 0.68f, packedLight, packedOverlay, 255, 240, 200);
        box(pose, bronze, 0.86f, 1.64f, 0.48f, 1.16f, 1.78f, 0.68f, packedLight, packedOverlay, 255, 240, 200);
        box(pose, bronze, -0.14f, 4.78f, -0.58f, 0.14f, 5.05f, -0.45f, packedLight, packedOverlay, 255, 240, 200);

        float pulse = 0.78f + 0.22f * Mth.sin(time * 0.08f);
        int rr = (int) ((defeated ? 255 : 196) * pulse);
        int rg = (int) ((defeated ? 222 : 124) * pulse);
        int rb = (int) ((defeated ? 128 : 255) * pulse);
        Geo glow = new Geo(collector, RenderTypes.eyes(RUNE_GLOW));
        box(pose, glow, -1.18f, 1.10f, -0.26f, -1.08f, 3.60f, -0.22f, 0xF000F0, OverlayTexture.NO_OVERLAY, rr, rg, rb);
        box(pose, glow, 1.08f, 1.10f, -0.26f, 1.18f, 3.60f, -0.22f, 0xF000F0, OverlayTexture.NO_OVERLAY, rr, rg, rb);
        box(pose, glow, -0.26f, 2.58f, -0.25f, 0.26f, 3.12f, -0.21f, 0xF000F0, OverlayTexture.NO_OVERLAY, rr, rg, rb);
        box(pose, glow, -0.12f, 3.12f, -0.25f, 0.12f, 3.34f, -0.21f, 0xF000F0, OverlayTexture.NO_OVERLAY, rr, rg, rb);
        box(pose, glow, -0.12f, 2.36f, -0.25f, 0.12f, 2.58f, -0.21f, 0xF000F0, OverlayTexture.NO_OVERLAY, rr, rg, rb);
        box(pose, glow, -0.11f, 4.30f, -0.39f, 0.11f, 4.64f, -0.34f, 0xF000F0, OverlayTexture.NO_OVERLAY, rr, rg, rb);
        int[] jewelColors = defeated
                ? new int[]{0xFFE082, 0xFFE082, 0xFFE082, 0xFFE082}
                : new int[]{0xF6D65C, 0x60AAF0, 0xEC78BA, 0xB26EEC};
        float[] jewelX = {-0.54f, -0.18f, 0.18f, 0.54f};
        for (int i = 0; i < 4; i++) {
            int c = jewelColors[i];
            box(pose, glow, jewelX[i] - 0.08f, 3.92f, -0.35f, jewelX[i] + 0.08f, 4.10f, -0.31f,
                    0xF000F0, OverlayTexture.NO_OVERLAY,
                    ARGB.red(c), ARGB.green(c), ARGB.blue(c));
        }

        if (be.showsSeatedRegent()) {
            pose.pushPose();
            pose.translate(0.0, 0.06, 0.08);
            pose.mulPose(Axis.YP.rotationDegrees(180f));
            pose.scale(-1.18f, -1.18f, 1.18f);
            pose.translate(0.0, -1.501, 0.0);
            AscensionRenderState<TwilightRegent> seated = new AscensionRenderState<>();
            seated.seated = true;
            seated.ageInTicks = time;
            collector.submitModel(seatedRegent, seated, pose, RenderTypes.entityCutout(REGENT_TEX),
                    packedLight, packedOverlay, 0xFFFFFFFF, null, 0, null);
            int glowPulse = AscensionMobRenderer.scaled(0xFFFFFF, 0.72f + 0.2f * Mth.sin(time * 0.06f));
            collector.order(1).submitModel(seatedRegent, seated, pose, REGENT_GLOW,
                    0xF000F0, OverlayTexture.NO_OVERLAY, glowPulse, null, 0, null);
            pose.popPose();
        }

        pose.popPose();
    }

    private static void box(PoseStack pose, Geo geo, float x0, float y0, float z0, float x1, float y1, float z1,
                            int light, int overlay, int r, int g, int b) {
        geo.submit(pose, (p, vc) -> box(p, vc, x0, y0, z0, x1, y1, z1, light, overlay, r, g, b));
    }

    private static void box(PoseStack.Pose p, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1,
                            int light, int overlay, int r, int g, int b) {
        Matrix4f m = p.pose();
        float w = x1 - x0, h = y1 - y0, d = z1 - z0;

        quad(m, p, vc, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, 0, 0, w, d, light, overlay, r, g, b, 1.0f, 0, 1, 0);
        quad(m, p, vc, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, 0, 0, w, d, light, overlay, r, g, b, 0.65f, 0, -1, 0);
        quad(m, p, vc, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, 0, 0, w, h, light, overlay, r, g, b, 0.92f, 0, 0, 1);
        quad(m, p, vc, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, 0, 0, w, h, light, overlay, r, g, b, 0.85f, 0, 0, -1);
        quad(m, p, vc, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, 0, 0, d, h, light, overlay, r, g, b, 0.88f, 1, 0, 0);
        quad(m, p, vc, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, 0, 0, d, h, light, overlay, r, g, b, 0.88f, -1, 0, 0);
    }

    private static void quad(Matrix4f m, PoseStack.Pose p, VertexConsumer vc,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3,
                             float u0, float v0, float u1, float v1,
                             int light, int overlay, int r, int g, int b, float shade, float nx, float ny, float nz) {
        int sr = Math.min(255, (int) (r * shade));
        int sg = Math.min(255, (int) (g * shade));
        int sb = Math.min(255, (int) (b * shade));
        vc.addVertex(m, x0, y0, z0).setColor(sr, sg, sb, 255).setUv(u0, v0).setOverlay(overlay).setLight(light).setNormal(p, nx, ny, nz);
        vc.addVertex(m, x1, y1, z1).setColor(sr, sg, sb, 255).setUv(u0, v1).setOverlay(overlay).setLight(light).setNormal(p, nx, ny, nz);
        vc.addVertex(m, x2, y2, z2).setColor(sr, sg, sb, 255).setUv(u1, v1).setOverlay(overlay).setLight(light).setNormal(p, nx, ny, nz);
        vc.addVertex(m, x3, y3, z3).setColor(sr, sg, sb, 255).setUv(u1, v0).setOverlay(overlay).setLight(light).setNormal(p, nx, ny, nz);
    }
}
