package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.GreatBellBlock;
import net.indanera.tfascension.block.GreatBellBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class GreatBellRenderer implements BlockEntityRenderer<GreatBellBlockEntity, GreatBellRenderer.State> {
    public static final class State extends BlockEntityRenderState {
        GreatBellBlockEntity be;
        float partialTick;
    }

    private static final Identifier IVORY = TFAscension.id("textures/block/castle_ivory_trim.png");
    private static final Identifier SLATE = TFAscension.id("textures/block/chiseled_gloam_bricks.png");
    private static final Identifier STEEL = TFAscension.id("textures/block/gloamsteel_block.png");
    private static final Identifier BRONZE = TFAscension.id("textures/block/bell_bronze_block.png");
    private static final Identifier BELL_BAND = TFAscension.id("textures/block/great_bell_band.png");
    private static final Identifier BLUE_RUNE = TFAscension.id("textures/block/blue_rune_anchor.png");
    private static final Identifier DAWN_GLOW = TFAscension.id("textures/block/dawn_lamp.png");

    public GreatBellRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public AABB getRenderBoundingBox(GreatBellBlockEntity blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        return new AABB(pos.getX() - 2, pos.getY(), pos.getZ() - 2, pos.getX() + 3, pos.getY() + 5, pos.getZ() + 3);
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
    public void extractRenderState(GreatBellBlockEntity be, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.be = be;
        state.partialTick = partialTick;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        GreatBellBlockEntity be = state.be;
        float partialTick = state.partialTick;
        int packedLight = state.lightCoords, packedOverlay = OverlayTexture.NO_OVERLAY;
        long gameTime = be.clientTicks();
        double time = gameTime + (double) partialTick;
        boolean revealing = be.isRevealing();

        float idleSwing = (float) Math.sin(time * .035) * .85f;
        float ringElapsed = (gameTime - be.clientRingStart()) + partialTick;
        float ringSwing = dampedSwing(ringElapsed, 110f, .26f, 30f, 5f, 24f);
        float shudderElapsed = (gameTime - be.clientShudderStart()) + partialTick;
        float shudder = dampedSwing(shudderElapsed, GreatBellBlockEntity.SHUDDER_TICKS, .72f, 4.5f, 4f, 15f);
        int direction = be.clientRingDirection();
        float pitch = direction < 128 ? 1f : -1f;
        float roll = Mth.lerp((direction % 128) / 127f, -.22f, .22f);
        float clapperLag = .5f * (dampedSwing(ringElapsed - 2f, 110f, .26f, 30f, 5f, 24f) - ringSwing);

        pose.pushPose();
        pose.translate(0.5, 0.0, 0.5);
        BlockState blockState = be.getBlockState();
        if (blockState.hasProperty(GreatBellBlock.FACING)) {
            pose.mulPose(Axis.YP.rotationDegrees(180f - blockState.getValue(GreatBellBlock.FACING).toYRot()));
        }

        Geo slate = new Geo(collector, RenderTypes.entitySolid(SLATE));
        for (float cx : new float[]{-1.16f, 1.16f}) {
            box(pose, slate, cx - 0.34f, 0.00f, -0.44f, cx + 0.34f, 0.24f, 0.44f, packedLight, packedOverlay, 255, 255, 255);
            box(pose, slate, cx - 0.27f, 0.24f, -0.36f, cx + 0.27f, 0.44f, 0.36f, packedLight, packedOverlay, 255, 255, 255);
        }
        box(pose, slate, -0.46f, 3.74f, -0.24f, 0.46f, 3.96f, 0.24f, packedLight, packedOverlay, 255, 255, 255);

        Geo ivory = new Geo(collector, RenderTypes.entitySolid(IVORY));
        for (float cx : new float[]{-1.16f, 1.16f}) {
            box(pose, ivory, cx - 0.22f, 0.44f, -0.26f, cx + 0.22f, 3.08f, 0.26f, packedLight, packedOverlay, 255, 255, 255);
        }

        Geo steel = new Geo(collector, RenderTypes.entitySolid(STEEL));
        for (float cx : new float[]{-1.16f, 1.16f}) {
            box(pose, steel, cx - 0.25f, 1.55f, -0.29f, cx + 0.25f, 1.78f, 0.29f, packedLight, packedOverlay, 255, 255, 255);
            float innerX0 = cx < 0 ? cx + 0.22f : cx - 0.50f;
            float innerX1 = cx < 0 ? cx + 0.50f : cx - 0.22f;
            box(pose, steel, innerX0, 2.86f, -0.18f, innerX1, 3.22f, 0.18f, packedLight, packedOverlay, 255, 255, 255);
        }
        box(pose, steel, -1.56f, 3.24f, -0.28f, 1.56f, 3.62f, 0.28f, packedLight, packedOverlay, 255, 255, 255);

        Geo bronze = new Geo(collector, RenderTypes.entitySolid(BRONZE));
        for (float cx : new float[]{-1.16f, 1.16f}) {
            box(pose, bronze, cx - 0.27f, 3.04f, -0.32f, cx + 0.27f, 3.24f, 0.32f, packedLight, packedOverlay, 255, 240, 210);
        }
        box(pose, bronze, -1.48f, 3.62f, -0.22f, 1.48f, 3.74f, 0.22f, packedLight, packedOverlay, 255, 240, 210);
        box(pose, bronze, -0.24f, 3.96f, -0.18f, 0.24f, 4.18f, 0.18f, packedLight, packedOverlay, 255, 240, 210);
        box(pose, bronze, -0.40f, 3.16f, -0.32f, -0.22f, 3.68f, 0.32f, packedLight, packedOverlay, 255, 240, 210);
        box(pose, bronze, 0.22f, 3.16f, -0.32f, 0.40f, 3.68f, 0.32f, packedLight, packedOverlay, 255, 240, 210);

        float pulse = 0.72f + 0.28f * (float) Math.sin(time * (revealing ? .22 : .07));
        int gr = (int) ((revealing ? 255 : 105) * pulse);
        int gg = (int) ((revealing ? 232 : 196) * pulse);
        int gb = (int) ((revealing ? 156 : 255) * pulse);
        RenderType glowType = RenderTypes.eyes(revealing ? DAWN_GLOW : BLUE_RUNE);
        Geo glow = new Geo(collector, glowType);
        for (float sx : new float[]{-1f, 1f}) {
            float cx = sx * 1.16f;
            box(pose, glow, cx - 0.06f, 0.65f, 0.255f, cx + 0.06f, 2.88f, 0.285f, 0xF000F0, OverlayTexture.NO_OVERLAY, gr, gg, gb);
            box(pose, glow, cx - 0.06f, 0.65f, -0.285f, cx + 0.06f, 2.88f, -0.255f, 0xF000F0, OverlayTexture.NO_OVERLAY, gr, gg, gb);
        }
        box(pose, glow, -0.11f, 3.80f, -0.26f, 0.11f, 4.02f, 0.26f, 0xF000F0, OverlayTexture.NO_OVERLAY, gr, gg, gb);

        pose.pushPose();
        pose.translate(0.0, 3.22, 0.0);
        pose.mulPose(Axis.XP.rotationDegrees(idleSwing + shudder + pitch * ringSwing));
        pose.mulPose(Axis.ZP.rotationDegrees(roll * ringSwing));

        float rOut = 0.88f;
        float rIn = 0.66f;
        float lipTop = -1.86f;
        float lipBot = -2.20f;

        Geo steelSwing = new Geo(collector, RenderTypes.entitySolid(STEEL));
        box(pose, steelSwing, -0.30f, -0.18f, -0.22f, 0.30f, 0.12f, 0.22f, packedLight, packedOverlay, 255, 255, 255);
        box(pose, steelSwing, -rIn, lipTop - 0.04f, -rIn, rIn, lipTop + 0.06f, rIn, packedLight, packedOverlay, 90, 90, 100);

        Geo bronzeSwing = new Geo(collector, RenderTypes.entitySolid(BRONZE));
        box(pose, bronzeSwing, -0.34f, -0.44f, -0.34f, 0.34f, -0.18f, 0.34f, packedLight, packedOverlay, 255, 240, 210);
        box(pose, bronzeSwing, -0.76f, -1.86f, -0.76f, 0.76f, -1.46f, 0.76f, packedLight, packedOverlay, 255, 240, 210);
        box(pose, bronzeSwing, -rOut, lipBot, -rOut, rOut, lipTop, -rIn, packedLight, packedOverlay, 255, 238, 200);
        box(pose, bronzeSwing, -rOut, lipBot, rIn, rOut, lipTop, rOut, packedLight, packedOverlay, 255, 238, 200);
        box(pose, bronzeSwing, -rOut, lipBot, -rIn, -rIn, lipTop, rIn, packedLight, packedOverlay, 255, 238, 200);
        box(pose, bronzeSwing, rIn, lipBot, -rIn, rOut, lipTop, rIn, packedLight, packedOverlay, 255, 238, 200);

        Geo bellTex = new Geo(collector, RenderTypes.entitySolid(BELL_BAND));
        box(pose, bellTex, -0.50f, -0.82f, -0.50f, 0.50f, -0.44f, 0.50f, packedLight, packedOverlay, 255, 245, 225);
        box(pose, bellTex, -0.62f, -1.46f, -0.62f, 0.62f, -0.82f, 0.62f, packedLight, packedOverlay, 255, 245, 225);

        float bRad = 0.635f;
        box(pose, new Geo(collector, glowType), -bRad, -1.24f, -bRad, bRad, -1.06f, bRad, 0xF000F0, OverlayTexture.NO_OVERLAY, gr, gg, gb);

        pose.pushPose();
        pose.translate(0.0, -1.65, 0.0);
        pose.mulPose(Axis.XP.rotationDegrees(pitch * clapperLag));
        pose.mulPose(Axis.ZP.rotationDegrees(roll * clapperLag));
        box(pose, new Geo(collector, RenderTypes.entitySolid(STEEL)), -0.06f, -0.52f, -0.06f, 0.06f, 0.05f, 0.06f, packedLight, packedOverlay, 210, 210, 220);
        box(pose, new Geo(collector, RenderTypes.entitySolid(BRONZE)), -0.17f, -0.78f, -0.17f, 0.17f, -0.44f, 0.17f, packedLight, packedOverlay, 255, 232, 168);
        if (revealing) {
            box(pose, new Geo(collector, glowType), -0.185f, -0.74f, -0.185f, 0.185f, -0.48f, 0.185f, 0xF000F0, OverlayTexture.NO_OVERLAY, gr, gg, gb);
        }
        pose.popPose();

        pose.popPose();
        pose.popPose();
    }

    private static float dampedSwing(float elapsed, float duration, float frequency, float amplitude, float attack, float release) {
        if (elapsed <= 0f || elapsed >= duration) {
            return 0f;
        }
        float envelope = AnimUtil.easeInOut(elapsed / attack) * AnimUtil.easeInOut((duration - elapsed) / release);
        return Mth.sin(elapsed * frequency) * amplitude * envelope * (float) Math.exp(-3f * elapsed / duration);
    }

    private static void box(PoseStack pose, Geo geo, float x0, float y0, float z0, float x1, float y1, float z1,
                            int light, int overlay, int r, int g, int b) {
        geo.submit(pose, (p, vc) -> box(p, vc, x0, y0, z0, x1, y1, z1, light, overlay, r, g, b));
    }

    private static void box(PoseStack.Pose p, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1,
                            int light, int overlay, int r, int g, int b) {
        Matrix4f m = p.pose();
        float w = Math.max(0.25f, x1 - x0);
        float h = Math.max(0.25f, y1 - y0);
        float d = Math.max(0.25f, z1 - z0);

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
