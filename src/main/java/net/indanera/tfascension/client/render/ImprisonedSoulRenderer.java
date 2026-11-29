package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.ImprisonedSoul;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class ImprisonedSoulRenderer extends AscensionMobRenderer<ImprisonedSoul, ImprisonedSoulModel> {
    private static final Identifier CHAIN_TEX = Identifier.withDefaultNamespace("textures/block/iron_chain.png");

    public static final class State extends AscensionRenderState<ImprisonedSoul> {
        boolean chained;
        Vec3 anchor = Vec3.ZERO, rightWrist = Vec3.ZERO, leftWrist = Vec3.ZERO;
    }

    public ImprisonedSoulRenderer(EntityRendererProvider.Context context) {
        super(context, new ImprisonedSoulModel(), .3f, "imprisoned_soul",
                e -> scaled(0xBEE6FF, 1f - e.riseProgress(0)), true, false);
    }

    @Override
    public AscensionRenderState<ImprisonedSoul> createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ImprisonedSoul entity, AscensionRenderState<ImprisonedSoul> base, float partialTick) {
        super.extractRenderState(entity, base, partialTick);
        State state = (State) base;
        state.chained = !entity.isFreed();
        if (!state.chained) {
            return;
        }
        double ex = Mth.lerp(partialTick, entity.xo, entity.getX());
        double ey = Mth.lerp(partialTick, entity.yo, entity.getY());
        double ez = Mth.lerp(partialTick, entity.zo, entity.getZ());
        state.anchor = findCeilingAnchor(entity.level(), entity.blockPosition(), ex, ey, ez).subtract(ex, ey, ez);

        float bodyYaw = Mth.lerp(partialTick, entity.yBodyRotO, entity.yBodyRot) * Mth.DEG_TO_RAD;
        float age = entity.tickCount + partialTick;
        float sway = Mth.sin(age * .038f) * .02f;

        double fwdX = -Mth.sin(bodyYaw);
        double fwdZ = Mth.cos(bodyYaw);
        double rightX = -Mth.cos(bodyYaw);
        double rightZ = -Mth.sin(bodyYaw);

        double wristY = 1.28;
        double wristFwd = 0.16;
        double wristSide = 0.43;

        state.rightWrist = new Vec3(
                rightX * (wristSide + sway) + fwdX * wristFwd,
                wristY,
                rightZ * (wristSide + sway) + fwdZ * wristFwd);
        state.leftWrist = new Vec3(
                -rightX * (wristSide - sway) + fwdX * wristFwd,
                wristY,
                -rightZ * (wristSide - sway) + fwdZ * wristFwd);
    }

    @Override
    public void submit(AscensionRenderState<ImprisonedSoul> base, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(base, pose, collector, camera);
        State state = (State) base;
        if (!state.chained) {
            return;
        }
        int light = state.lightCoords;
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(CHAIN_TEX), (p, vc) -> {
            drawChainSegment(p, vc, state.rightWrist, state.anchor, light);
            drawChainSegment(p, vc, state.leftWrist, state.anchor, light);
        });
    }

    private static Vec3 findCeilingAnchor(Level level, BlockPos base, double ex, double ey, double ez) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = 1; dy <= 5; dy++) {
            cursor.set(base.getX(), base.getY() + dy, base.getZ());
            BlockState state = level.getBlockState(cursor);
            if (state.is(Blocks.IRON_CHAIN)) {
                return new Vec3(cursor.getX() + .5, cursor.getY() + .08, cursor.getZ() + .5);
            }
            if (!state.isAir() && state.isSolidRender()) {
                return new Vec3(ex, cursor.getY() + .02, ez);
            }
        }
        return new Vec3(ex, ey + 2.35, ez);
    }

    private static void drawChainSegment(PoseStack.Pose p, VertexConsumer vc, Vec3 a, Vec3 b, int light) {
        Vec3 diff = b.subtract(a);
        double len = diff.length();
        if (len < 0.05) {
            return;
        }
        Vec3 dir = diff.scale(1.0 / len);
        Vec3 ref = Math.abs(dir.x) < 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 0, 1);
        Vec3 side1 = dir.cross(ref).normalize().scale(0.095);
        Vec3 side2 = dir.cross(side1).normalize().scale(0.095);

        float vRepeat = (float) len;
        Matrix4f mat = p.pose();

        emitQuad(mat, p, vc, a, b, side1, 0f, 3f / 16f, vRepeat, light);
        emitQuad(mat, p, vc, a, b, side2, 3f / 16f, 6f / 16f, vRepeat, light);
    }

    private static void emitQuad(Matrix4f mat, PoseStack.Pose p, VertexConsumer vc, Vec3 a, Vec3 b, Vec3 halfWidth,
                                 float u0, float u1, float vLen, int light) {
        float ax1 = (float) (a.x - halfWidth.x), ay1 = (float) (a.y - halfWidth.y), az1 = (float) (a.z - halfWidth.z);
        float ax2 = (float) (a.x + halfWidth.x), ay2 = (float) (a.y + halfWidth.y), az2 = (float) (a.z + halfWidth.z);
        float bx1 = (float) (b.x - halfWidth.x), by1 = (float) (b.y - halfWidth.y), bz1 = (float) (b.z - halfWidth.z);
        float bx2 = (float) (b.x + halfWidth.x), by2 = (float) (b.y + halfWidth.y), bz2 = (float) (b.z + halfWidth.z);

        vc.addVertex(mat, ax1, ay1, az1).setColor(255, 255, 255, 255).setUv(u0, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
        vc.addVertex(mat, ax2, ay2, az2).setColor(255, 255, 255, 255).setUv(u1, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
        vc.addVertex(mat, bx2, by2, bz2).setColor(255, 255, 255, 255).setUv(u1, vLen).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
        vc.addVertex(mat, bx1, by1, bz1).setColor(255, 255, 255, 255).setUv(u0, vLen).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
    }
}
