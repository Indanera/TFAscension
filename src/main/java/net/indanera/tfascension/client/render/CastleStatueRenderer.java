package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.CastleStatueBlock;
import net.indanera.tfascension.block.CastleStatueBlockEntity;
import net.indanera.tfascension.block.StatueRune;
import net.indanera.tfascension.block.StatueType;
import net.minecraft.client.Minecraft;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class CastleStatueRenderer implements BlockEntityRenderer<CastleStatueBlockEntity, CastleStatueRenderer.State> {
    public static final Identifier ITEM_TYPE = TFAscension.id("castle_statue");

    public static final class State extends BlockEntityRenderState {
        @Nullable StatueType type;
        StatueRune rune = StatueRune.NONE;
        Direction facing = Direction.NORTH;
        float time;
    }

    private static final Identifier STONE = TFAscension.id("textures/block/castle_statue_stone.png");
    private static final Identifier WING = TFAscension.id("textures/block/castle_statue_wing.png");
    private static final Identifier SLATE = TFAscension.id("textures/block/castle_statue_slate.png");
    private static final Identifier BRONZE = TFAscension.id("textures/block/bell_bronze_block.png");
    private static final Identifier RUNE_GLOW = TFAscension.id("textures/block/dawn_lamp.png");

    private static final RenderType RT_STONE = RenderTypes.entitySolid(STONE);
    private static final RenderType RT_WING = RenderTypes.entitySolid(WING);
    private static final RenderType RT_SLATE = RenderTypes.entitySolid(SLATE);
    private static final RenderType RT_BRONZE = RenderTypes.entitySolid(BRONZE);
    private static final RenderType RT_GLOW = RenderTypes.eyes(RUNE_GLOW);

    private static final float RIDER_SEAT_Y = 1.33f;
    private static final float RIDER_SEAT_Z = -0.40f;
    private static final float RIDER_LEAN = -8f;

    public CastleStatueRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Nullable
    static Identifier atlasSprite(RenderType rt) {
        if (rt == RT_STONE) return TFAscension.id("block/castle_statue_stone");
        if (rt == RT_WING) return TFAscension.id("block/castle_statue_wing");
        if (rt == RT_SLATE) return TFAscension.id("block/castle_statue_slate");
        if (rt == RT_BRONZE) return TFAscension.id("block/bell_bronze_block");
        return null;
    }

    @Override
    public AABB getRenderBoundingBox(CastleStatueBlockEntity be) {
        BlockPos pos = be.getBlockPos();
        return new AABB(pos.getX() - 2, pos.getY() - 1, pos.getZ() - 2, pos.getX() + 3, pos.getY() + 4.5, pos.getZ() + 3);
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
    public void extractRenderState(CastleStatueBlockEntity be, State out, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, out, partialTick, cameraPosition, breakProgress);
        BlockState state = be.getBlockState();
        if (!(state.getBlock() instanceof CastleStatueBlock statueBlock)) {
            out.type = null;
            return;
        }
        out.type = statueBlock.statueType();
        out.rune = state.getValue(CastleStatueBlock.RUNE);
        out.facing = state.getValue(CastleStatueBlock.FACING);
        out.time = be.getLevel() != null ? be.getLevel().getGameTime() + partialTick : 0f;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.type == null || !state.rune.active()) {
            return;
        }
        RecordedGeometry buffers = new RecordedGeometry();
        pose.pushPose();
        pose.translate(0.5, 0.0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-state.facing.toYRot()));
        renderRuneInlay(state.type, state.rune, state.time, pose, buffers);
        pose.popPose();
        buffers.submit(collector);
    }

    public static void renderStatue(StatueType type, StatueRune rune, float time, PoseStack pose,
                                    MultiBufferSource buffers, int light, int overlay) {
        if (!type.wallMounted) {
            renderPlinth(type, pose, buffers, light, overlay);
        }

        switch (type) {
            case DAWN_GUARDIAN -> renderDawnGuardian(pose, buffers, light, overlay);
            case STAG_KNIGHT -> renderStagKnight(pose, buffers, light, overlay);
            case TWILIGHT_OWL -> renderTwilightOwl(pose, buffers, light, overlay);
            case CHAINED_PILGRIM -> renderChainedPilgrim(pose, buffers, light, overlay);
            case FORGE_COLOSSUS -> renderForgeColossus(pose, buffers, light, overlay);
            case BELL_SERAPH -> renderBellSeraph(pose, buffers, light, overlay);
            case WALL_DAWN_SENTINEL -> renderWallDawnSentinel(pose, buffers, light, overlay);
            case WALL_GARGOYLE -> renderWallGargoyle(pose, buffers, light, overlay);
            case WALL_STAG_HERALD -> renderWallStagHerald(pose, buffers, light, overlay);
        }

        if (rune.active()) {
            renderRuneInlay(type, rune, time, pose, buffers);
        }
    }

    private static void renderPlinth(StatueType type, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float w = type == StatueType.STAG_KNIGHT ? 0.64f : 0.48f;
        float d = type == StatueType.STAG_KNIGHT ? 0.76f : 0.48f;
        box(pose, buffers, RT_STONE, -w, 0.00f, -d, w, 0.11f, d, light, overlay, 236, 232, 224);
        box(pose, buffers, RT_SLATE, -(w - 0.06f), 0.11f, -(d - 0.06f), w - 0.06f, 0.24f, d - 0.06f, light, overlay, 220, 220, 232);
        for (float sx : new float[]{-1f, 1f}) {
            for (float sz : new float[]{-1f, 1f}) {
                float cx = sx * (w - 0.06f);
                float cz = sz * (d - 0.06f);
                box(pose, buffers, RT_STONE, cx - 0.055f, 0.10f, cz - 0.055f, cx + 0.055f, 0.26f, cz + 0.055f, light, overlay, 246, 242, 234);
            }
        }
        box(pose, buffers, RT_STONE, -(w - 0.03f), 0.24f, -(d - 0.03f), w - 0.03f, 0.31f, d - 0.03f, light, overlay, 250, 246, 240);
        box(pose, buffers, RT_BRONZE, -(w - 0.05f), 0.31f, -(d - 0.05f), w - 0.05f, 0.34f, d - 0.05f, light, overlay, 245, 228, 192);
    }

    private static void renderDawnGuardian(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        box(pose, buffers, RT_STONE, -0.30f, 0.34f, -0.24f, 0.30f, 0.62f, 0.24f, light, overlay, 238, 234, 226);
        box(pose, buffers, RT_STONE, -0.25f, 0.62f, -0.21f, 0.25f, 1.04f, 0.21f, light, overlay, 246, 242, 235);
        for (float sx : new float[]{-0.20f, 0.0f, 0.20f}) {
            box(pose, buffers, RT_STONE, sx - 0.045f, 0.35f, 0.19f, sx + 0.045f, 1.02f, 0.25f, light, overlay, 252, 248, 242);
            box(pose, buffers, RT_STONE, sx - 0.045f, 0.35f, -0.25f, sx + 0.045f, 1.02f, -0.19f, light, overlay, 234, 228, 222);
        }
        box(pose, buffers, RT_SLATE, -0.09f, 0.38f, 0.22f, 0.09f, 1.44f, 0.26f, light, overlay, 220, 222, 234);
        box(pose, buffers, RT_BRONZE, -0.04f, 0.42f, 0.25f, 0.04f, 1.42f, 0.275f, light, overlay, 246, 228, 190);
        box(pose, buffers, RT_BRONZE, -0.27f, 1.01f, -0.22f, 0.27f, 1.09f, 0.23f, light, overlay, 244, 224, 184);

        box(pose, buffers, RT_STONE, -0.26f, 1.09f, -0.19f, 0.26f, 1.66f, 0.19f, light, overlay, 252, 248, 242);
        box(pose, buffers, RT_STONE, -0.34f, 1.44f, -0.23f, 0.34f, 1.68f, 0.22f, light, overlay, 246, 240, 234);
        box(pose, buffers, RT_SLATE, -0.36f, 1.48f, -0.21f, 0.36f, 1.56f, 0.23f, light, overlay, 215, 218, 232);
        box(pose, buffers, RT_BRONZE, -0.10f, 1.46f, 0.20f, 0.10f, 1.64f, 0.27f, light, overlay, 250, 234, 196);

        pose.pushPose();
        pose.translate(0.0f, 1.67f, 0.03f);
        pose.mulPose(Axis.XP.rotationDegrees(20f));
        box(pose, buffers, RT_SLATE, -0.16f, 0.04f, -0.14f, 0.16f, 0.34f, 0.20f, light, overlay, 172, 174, 188);
        box(pose, buffers, RT_STONE, -0.23f, 0.00f, -0.24f, 0.23f, 0.42f, 0.14f, light, overlay, 252, 248, 242);
        box(pose, buffers, RT_STONE, -0.25f, 0.28f, -0.26f, 0.25f, 0.46f, 0.27f, light, overlay, 246, 240, 234);
        box(pose, buffers, RT_STONE, -0.25f, 0.04f, 0.10f, -0.16f, 0.36f, 0.25f, light, overlay, 242, 236, 230);
        box(pose, buffers, RT_STONE, 0.16f, 0.04f, 0.10f, 0.25f, 0.36f, 0.25f, light, overlay, 242, 236, 230);
        box(pose, buffers, RT_STONE, -0.16f, 0.44f, -0.32f, 0.16f, 0.54f, 0.12f, light, overlay, 240, 234, 226);
        pose.popPose();

        for (float sx : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(sx * 0.28f, 1.54f, 0.02f);
            pose.mulPose(Axis.XP.rotationDegrees(-24f));
            pose.mulPose(Axis.ZP.rotationDegrees(sx * -20f));
            box(pose, buffers, RT_STONE, -0.10f, -0.38f, -0.10f, 0.10f, 0.04f, 0.10f, light, overlay, 248, 244, 238);
            pose.translate(0f, -0.34f, 0.05f);
            pose.mulPose(Axis.ZP.rotationDegrees(sx * -44f));
            pose.mulPose(Axis.XP.rotationDegrees(-18f));
            box(pose, buffers, RT_STONE, -0.09f, -0.32f, -0.09f, 0.09f, 0.02f, 0.09f, light, overlay, 244, 238, 232);
            box(pose, buffers, RT_BRONZE, -0.075f, -0.34f, -0.075f, 0.075f, -0.26f, 0.075f, light, overlay, 248, 228, 188);
            pose.popPose();
        }

        for (float sx : new float[]{-1f, 1f}) {
            renderFeatheredWing(pose, buffers, sx, 1.54f, -0.19f, 20f, 10f, 1.04f, light, overlay);
            renderFeatheredWing(pose, buffers, sx, 1.24f, -0.21f, -16f, 14f, 0.92f, light, overlay);
        }
    }

    private static void renderStagKnight(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        for (float sx : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(sx * 0.22f, 0.34f, -0.30f);
            pose.mulPose(Axis.XP.rotationDegrees(-10f));
            box(pose, buffers, RT_SLATE, -0.095f, 0.00f, -0.105f, 0.095f, 0.12f, 0.105f, light, overlay, 205, 208, 222);
            box(pose, buffers, RT_STONE, -0.085f, 0.12f, -0.09f, 0.085f, 0.44f, 0.09f, light, overlay, 236, 232, 224);
            box(pose, buffers, RT_STONE, -0.115f, 0.40f, -0.13f, 0.115f, 0.68f, 0.12f, light, overlay, 244, 238, 232);
            pose.popPose();
        }

        pose.pushPose();
        pose.translate(0.0f, 0.90f, -0.18f);
        pose.mulPose(Axis.XP.rotationDegrees(-32f));
        box(pose, buffers, RT_STONE, -0.26f, -0.10f, -0.30f, 0.26f, 0.40f, 0.62f, light, overlay, 246, 240, 234);
        box(pose, buffers, RT_STONE, -0.22f, -0.06f, 0.46f, 0.22f, 0.38f, 0.72f, light, overlay, 250, 246, 240);
        box(pose, buffers, RT_SLATE, -0.285f, 0.08f, -0.14f, 0.285f, 0.43f, 0.30f, light, overlay, 218, 220, 235);
        box(pose, buffers, RT_BRONZE, -0.295f, 0.04f, -0.16f, 0.295f, 0.11f, 0.32f, light, overlay, 248, 228, 188);
        box(pose, buffers, RT_STONE, -0.07f, 0.06f, -0.44f, 0.07f, 0.24f, -0.28f, light, overlay, 242, 236, 230);

        for (float sx : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(sx * 0.20f, 0.06f, 0.56f);
            pose.mulPose(Axis.XP.rotationDegrees(sx < 0 ? 48f : 28f));
            box(pose, buffers, RT_STONE, -0.085f, -0.42f, -0.085f, 0.085f, 0.06f, 0.085f, light, overlay, 240, 234, 228);
            pose.translate(0f, -0.40f, 0f);
            pose.mulPose(Axis.XP.rotationDegrees(44f));
            box(pose, buffers, RT_STONE, -0.07f, -0.34f, -0.07f, 0.07f, 0.04f, 0.07f, light, overlay, 232, 226, 220);
            box(pose, buffers, RT_SLATE, -0.08f, -0.40f, -0.08f, 0.08f, -0.30f, 0.08f, light, overlay, 205, 208, 220);
            pose.popPose();
        }

        pose.pushPose();
        pose.translate(0.0f, 0.34f, 0.56f);
        pose.mulPose(Axis.XP.rotationDegrees(50f));
        pose.mulPose(Axis.YP.rotationDegrees(-30f));
        box(pose, buffers, RT_STONE, -0.15f, -0.04f, -0.15f, 0.15f, 0.46f, 0.17f, light, overlay, 250, 246, 240);
        box(pose, buffers, RT_STONE, -0.06f, 0.04f, -0.20f, 0.06f, 0.42f, -0.13f, light, overlay, 238, 232, 226);

        pose.translate(0.0f, 0.44f, 0.05f);
        pose.mulPose(Axis.XP.rotationDegrees(-18f));
        box(pose, buffers, RT_STONE, -0.15f, -0.08f, -0.14f, 0.15f, 0.22f, 0.22f, light, overlay, 255, 252, 248);
        box(pose, buffers, RT_STONE, -0.105f, -0.06f, 0.22f, 0.105f, 0.13f, 0.44f, light, overlay, 246, 240, 234);
        box(pose, buffers, RT_BRONZE, -0.16f, 0.08f, 0.04f, 0.16f, 0.14f, 0.24f, light, overlay, 248, 230, 190);
        for (float sx : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(sx * 0.15f, 0.16f, -0.08f);
            pose.mulPose(Axis.ZP.rotationDegrees(sx * -42f));
            box(pose, buffers, RT_STONE, -0.035f, 0.0f, -0.04f, 0.035f, 0.18f, 0.04f, light, overlay, 244, 238, 232);
            pose.popPose();
        }
        renderStagAntlers(pose, buffers, 0.10f, 0.20f, -0.02f, 1.0f, light, overlay);
        pose.popPose();

        for (float sx : new float[]{-1f, 1f}) {
            renderFeatheredWing(pose, buffers, sx, 0.28f, 0.26f, 16f, 18f, 0.88f, light, overlay);
        }
        pose.popPose();

        pose.pushPose();
        pose.translate(0.0f, RIDER_SEAT_Y, RIDER_SEAT_Z);
        for (float sx : new float[]{-1f, 1f}) {
            box(pose, buffers, RT_SLATE, sx * 0.33f - 0.06f, -0.20f, -0.10f, sx * 0.33f + 0.06f, 0.06f, 0.12f, light, overlay, 232, 234, 246);
            box(pose, buffers, RT_BRONZE, sx * 0.37f - 0.055f, -0.25f, 0.00f, sx * 0.37f + 0.055f, -0.15f, 0.13f, light, overlay, 248, 230, 190);
            box(pose, buffers, RT_SLATE, sx * 0.40f - 0.05f, -0.46f, -0.02f, sx * 0.40f + 0.05f, -0.18f, 0.10f, light, overlay, 222, 224, 238);
            box(pose, buffers, RT_BRONZE, sx * 0.40f - 0.055f, -0.52f, -0.03f, sx * 0.40f + 0.055f, -0.44f, 0.15f, light, overlay, 246, 226, 186);
        }

        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(RIDER_LEAN));
        box(pose, buffers, RT_SLATE, -0.21f, 0.02f, -0.15f, 0.21f, 0.50f, 0.15f, light, overlay, 236, 238, 250);
        box(pose, buffers, RT_BRONZE, -0.225f, 0.03f, -0.165f, 0.225f, 0.11f, 0.165f, light, overlay, 246, 226, 186);
        box(pose, buffers, RT_STONE, -0.12f, 0.11f, 0.15f, 0.12f, 0.46f, 0.18f, light, overlay, 252, 248, 242);
        box(pose, buffers, RT_STONE, -0.10f, -0.20f, 0.14f, 0.10f, 0.03f, 0.17f, light, overlay, 244, 240, 234);
        box(pose, buffers, RT_SLATE, -0.17f, 0.46f, -0.15f, 0.17f, 0.57f, 0.15f, light, overlay, 214, 216, 230);
        for (float sx : new float[]{-1f, 1f}) {
            box(pose, buffers, RT_SLATE, sx * 0.29f - 0.075f, 0.30f, -0.12f, sx * 0.29f + 0.075f, 0.42f, 0.12f, light, overlay, 224, 226, 240);
            box(pose, buffers, RT_BRONZE, sx * 0.28f - 0.09f, 0.40f, -0.14f, sx * 0.28f + 0.09f, 0.56f, 0.14f, light, overlay, 250, 232, 190);
        }
        pose.pushPose();
        pose.translate(0f, 0.52f, -0.16f);
        pose.mulPose(Axis.XP.rotationDegrees(26f));
        box(pose, buffers, RT_SLATE, -0.22f, -0.46f, -0.04f, 0.22f, 0.0f, 0.0f, light, overlay, 200, 204, 222);
        pose.translate(0f, -0.46f, -0.02f);
        pose.mulPose(Axis.XP.rotationDegrees(32f));
        box(pose, buffers, RT_SLATE, -0.25f, -0.30f, -0.02f, 0.25f, 0.0f, 0.02f, light, overlay, 192, 196, 214);
        box(pose, buffers, RT_BRONZE, -0.255f, -0.34f, -0.025f, 0.255f, -0.28f, 0.025f, light, overlay, 240, 218, 176);
        pose.popPose();
        box(pose, buffers, RT_SLATE, -0.15f, 0.56f, -0.16f, 0.15f, 0.88f, 0.16f, light, overlay, 240, 242, 252);
        box(pose, buffers, RT_BRONZE, -0.155f, 0.77f, -0.165f, 0.155f, 0.81f, 0.165f, light, overlay, 248, 230, 188);
        box(pose, buffers, RT_SLATE, -0.11f, 0.69f, 0.15f, 0.11f, 0.73f, 0.175f, light, overlay, 80, 82, 96);
        box(pose, buffers, RT_BRONZE, -0.035f, 0.88f, -0.20f, 0.035f, 1.02f, 0.12f, light, overlay, 250, 232, 188);
        box(pose, buffers, RT_BRONZE, -0.03f, 0.84f, -0.30f, 0.03f, 0.96f, -0.18f, light, overlay, 236, 214, 170);

        pose.pushPose();
        pose.translate(-0.27f, 0.44f, 0.02f);
        pose.mulPose(Axis.XP.rotationDegrees(-50f));
        box(pose, buffers, RT_SLATE, -0.07f, -0.30f, -0.07f, 0.07f, 0.04f, 0.07f, light, overlay, 228, 230, 244);
        box(pose, buffers, RT_BRONZE, -0.08f, -0.42f, -0.08f, 0.08f, -0.29f, 0.08f, light, overlay, 248, 228, 186);
        pose.popPose();

        pose.pushPose();
        pose.translate(0.27f, 0.46f, 0.02f);
        pose.mulPose(Axis.XP.rotationDegrees(-20f));
        pose.mulPose(Axis.ZP.rotationDegrees(125f));
        box(pose, buffers, RT_SLATE, -0.07f, -0.32f, -0.07f, 0.07f, 0.04f, 0.07f, light, overlay, 228, 230, 244);
        box(pose, buffers, RT_BRONZE, -0.08f, -0.44f, -0.08f, 0.08f, -0.31f, 0.08f, light, overlay, 248, 228, 186);
        pose.translate(0.0f, -0.44f, 0.0f);
        pose.mulPose(Axis.ZP.rotationDegrees(-125f));
        pose.mulPose(Axis.XP.rotationDegrees(20f));
        renderRecurveBow(pose, buffers, light, overlay);
        pose.popPose();

        pose.popPose();
        pose.popPose();
    }

    private static void renderRecurveBow(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        box(pose, buffers, RT_BRONZE, -0.055f, -0.14f, -0.055f, 0.055f, 0.14f, 0.055f, light, overlay, 250, 232, 188);
        for (float sy : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(0f, sy * 0.12f, 0f);
            pose.mulPose(Axis.XP.rotationDegrees(sy * -16f));
            box(pose, buffers, RT_STONE, -0.042f, sy < 0 ? -0.30f : 0f, -0.045f, 0.042f, sy < 0 ? 0f : 0.30f, 0.045f, light, overlay, 252, 248, 242);
            pose.translate(0f, sy * 0.28f, 0f);
            pose.mulPose(Axis.XP.rotationDegrees(sy * -22f));
            box(pose, buffers, RT_STONE, -0.036f, sy < 0 ? -0.28f : 0f, -0.04f, 0.036f, sy < 0 ? 0f : 0.28f, 0.04f, light, overlay, 246, 240, 234);
            pose.translate(0f, sy * 0.26f, 0f);
            pose.mulPose(Axis.XP.rotationDegrees(sy * -14f));
            box(pose, buffers, RT_BRONZE, -0.03f, sy < 0 ? -0.22f : 0f, -0.035f, 0.03f, sy < 0 ? 0f : 0.22f, 0.035f, light, overlay, 248, 228, 184);
            pose.popPose();
        }
        box(pose, buffers, RT_BRONZE, -0.014f, -0.73f, -0.34f, 0.014f, 0.73f, -0.31f, light, overlay, 242, 220, 174);
        box(pose, buffers, RT_STONE, -0.022f, -0.022f, -0.34f, 0.022f, 0.022f, 0.32f, light, overlay, 255, 252, 246);
        box(pose, buffers, RT_BRONZE, -0.055f, -0.055f, 0.26f, 0.055f, 0.055f, 0.40f, light, overlay, 250, 232, 188);
    }

    private static void renderStagAntlers(PoseStack pose, MultiBufferSource buffers,
                                          float spreadX, float baseY, float baseZ, float scale,
                                          int light, int overlay) {
        for (float sx : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(sx * spreadX, baseY, baseZ);
            pose.scale(scale, scale, scale);
            pose.mulPose(Axis.ZP.rotationDegrees(sx * -28f));
            pose.mulPose(Axis.XP.rotationDegrees(-16f));
            box(pose, buffers, RT_STONE, -0.042f, 0.0f, -0.042f, 0.042f, 0.44f, 0.042f, light, overlay, 255, 252, 246);
            pose.pushPose();
            pose.translate(0f, 0.14f, 0.02f);
            pose.mulPose(Axis.XP.rotationDegrees(54f));
            box(pose, buffers, RT_STONE, -0.03f, 0.0f, -0.03f, 0.03f, 0.24f, 0.03f, light, overlay, 250, 246, 240);
            pose.popPose();
            pose.pushPose();
            pose.translate(0f, 0.28f, 0f);
            pose.mulPose(Axis.ZP.rotationDegrees(sx * 24f));
            pose.mulPose(Axis.XP.rotationDegrees(18f));
            box(pose, buffers, RT_STONE, -0.03f, 0.0f, -0.03f, 0.03f, 0.24f, 0.03f, light, overlay, 252, 248, 242);
            pose.popPose();
            pose.pushPose();
            pose.translate(0f, 0.40f, 0f);
            pose.mulPose(Axis.ZP.rotationDegrees(sx * -26f));
            box(pose, buffers, RT_STONE, -0.032f, 0.0f, -0.032f, 0.032f, 0.28f, 0.032f, light, overlay, 255, 252, 248);
            pose.popPose();
            pose.popPose();
        }
    }

    private static void renderTwilightOwl(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        box(pose, buffers, RT_STONE, -0.24f, 0.34f, -0.24f, 0.24f, 0.96f, 0.24f, light, overlay, 238, 234, 226);
        for (float s : new float[]{-0.15f, 0.0f, 0.15f}) {
            box(pose, buffers, RT_STONE, s - 0.035f, 0.36f, 0.22f, s + 0.035f, 0.94f, 0.26f, light, overlay, 248, 244, 238);
            box(pose, buffers, RT_STONE, s - 0.035f, 0.36f, -0.26f, s + 0.035f, 0.94f, -0.22f, light, overlay, 232, 228, 222);
        }
        box(pose, buffers, RT_SLATE, -0.32f, 0.96f, -0.32f, 0.32f, 1.08f, 0.32f, light, overlay, 222, 224, 236);
        box(pose, buffers, RT_BRONZE, -0.30f, 1.08f, -0.30f, 0.30f, 1.12f, 0.30f, light, overlay, 246, 228, 188);
        box(pose, buffers, RT_BRONZE, -0.14f, 1.12f, 0.08f, 0.14f, 1.38f, 0.34f, light, overlay, 250, 232, 190);
        for (float sx : new float[]{-1f, 1f}) {
            box(pose, buffers, RT_SLATE, sx * 0.15f - 0.04f, 1.12f, 0.02f, sx * 0.15f + 0.04f, 1.24f, 0.22f, light, overlay, 200, 204, 218);
        }
        box(pose, buffers, RT_STONE, -0.27f, 1.16f, -0.23f, 0.27f, 1.80f, 0.21f, light, overlay, 250, 246, 240);
        box(pose, buffers, RT_STONE, -0.22f, 1.26f, 0.18f, 0.22f, 1.72f, 0.25f, light, overlay, 255, 252, 246);
        box(pose, buffers, RT_STONE, -0.17f, 0.88f, -0.34f, 0.17f, 1.32f, -0.18f, light, overlay, 232, 226, 220);
        box(pose, buffers, RT_STONE, -0.26f, 1.80f, -0.21f, 0.26f, 2.18f, 0.23f, light, overlay, 255, 252, 248);
        box(pose, buffers, RT_SLATE, -0.22f, 1.88f, 0.21f, 0.22f, 2.10f, 0.25f, light, overlay, 192, 195, 210);
        box(pose, buffers, RT_BRONZE, -0.055f, 1.86f, 0.23f, 0.055f, 1.99f, 0.34f, light, overlay, 250, 225, 170);
        for (float sx : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(sx * 0.22f, 2.15f, 0.06f);
            pose.mulPose(Axis.ZP.rotationDegrees(sx * -26f));
            box(pose, buffers, RT_STONE, -0.055f, 0.0f, -0.055f, 0.055f, 0.26f, 0.055f, light, overlay, 248, 242, 236);
            pose.popPose();
            renderFeatheredWing(pose, buffers, sx, 1.66f, -0.08f, -10f, 28f, 0.82f, light, overlay);
        }
    }

    private static void renderChainedPilgrim(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        box(pose, buffers, RT_STONE, -0.32f, 0.34f, -0.34f, 0.32f, 0.72f, 0.24f, light, overlay, 238, 232, 226);
        box(pose, buffers, RT_STONE, -0.26f, 0.36f, 0.20f, 0.26f, 0.66f, 0.30f, light, overlay, 246, 240, 234);
        pose.pushPose();
        pose.translate(0.0f, 0.70f, -0.04f);
        pose.mulPose(Axis.XP.rotationDegrees(8f));
        box(pose, buffers, RT_STONE, -0.26f, 0.0f, -0.20f, 0.26f, 0.70f, 0.20f, light, overlay, 250, 246, 240);
        box(pose, buffers, RT_SLATE, -0.30f, 0.44f, -0.23f, -0.14f, 0.70f, 0.24f, light, overlay, 200, 202, 218);
        box(pose, buffers, RT_SLATE, 0.14f, 0.44f, -0.23f, 0.30f, 0.70f, 0.24f, light, overlay, 200, 202, 218);
        box(pose, buffers, RT_SLATE, -0.28f, 0.10f, -0.22f, 0.28f, 0.22f, 0.24f, light, overlay, 195, 198, 212);
        pose.pushPose();
        pose.translate(0.0f, 0.70f, 0.0f);
        pose.mulPose(Axis.XP.rotationDegrees(-16f));
        box(pose, buffers, RT_STONE, -0.22f, 0.0f, -0.22f, 0.22f, 0.44f, 0.20f, light, overlay, 255, 252, 248);
        box(pose, buffers, RT_SLATE, -0.15f, 0.06f, 0.16f, 0.15f, 0.32f, 0.22f, light, overlay, 180, 182, 196);
        pose.popPose();
        for (float sx : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(sx * 0.25f, 0.52f, 0.08f);
            pose.mulPose(Axis.XP.rotationDegrees(-62f));
            box(pose, buffers, RT_STONE, -0.08f, -0.44f, -0.08f, 0.08f, 0.04f, 0.08f, light, overlay, 246, 240, 234);
            box(pose, buffers, RT_SLATE, -0.10f, -0.36f, -0.10f, 0.10f, -0.24f, 0.10f, light, overlay, 192, 195, 210);
            pose.popPose();
        }
        box(pose, buffers, RT_BRONZE, -0.16f, 0.30f, 0.32f, 0.16f, 0.45f, 0.58f, light, overlay, 250, 232, 192);
        box(pose, buffers, RT_BRONZE, -0.06f, 0.18f, 0.38f, 0.06f, 0.30f, 0.50f, light, overlay, 240, 215, 170);
        box(pose, buffers, RT_BRONZE, -0.11f, 0.14f, 0.34f, 0.11f, 0.19f, 0.54f, light, overlay, 246, 224, 180);
        pose.popPose();
    }

    private static void renderForgeColossus(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        box(pose, buffers, RT_SLATE, -0.30f, 0.34f, -0.18f, -0.06f, 1.04f, 0.18f, light, overlay, 218, 220, 232);
        box(pose, buffers, RT_SLATE, 0.06f, 0.34f, -0.18f, 0.30f, 1.04f, 0.18f, light, overlay, 218, 220, 232);
        box(pose, buffers, RT_STONE, -0.33f, 0.88f, -0.22f, 0.33f, 1.14f, 0.22f, light, overlay, 244, 238, 232);
        box(pose, buffers, RT_BRONZE, -0.34f, 1.08f, -0.23f, 0.34f, 1.16f, 0.23f, light, overlay, 248, 228, 186);
        box(pose, buffers, RT_STONE, -0.36f, 1.16f, -0.24f, 0.36f, 1.86f, 0.24f, light, overlay, 252, 248, 242);
        box(pose, buffers, RT_BRONZE, -0.48f, 1.56f, -0.26f, -0.26f, 1.90f, 0.26f, light, overlay, 248, 228, 188);
        box(pose, buffers, RT_BRONZE, 0.26f, 1.56f, -0.26f, 0.48f, 1.90f, 0.26f, light, overlay, 248, 228, 188);
        box(pose, buffers, RT_STONE, -0.22f, 1.86f, -0.22f, 0.22f, 2.30f, 0.22f, light, overlay, 255, 252, 248);
        box(pose, buffers, RT_SLATE, -0.18f, 2.00f, 0.18f, 0.18f, 2.10f, 0.25f, light, overlay, 175, 178, 192);
        for (float sx : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(sx * 0.22f, 2.18f, 0.0f);
            pose.mulPose(Axis.ZP.rotationDegrees(sx * -34f));
            box(pose, buffers, RT_BRONZE, -0.05f, 0.0f, -0.05f, 0.05f, 0.30f, 0.05f, light, overlay, 250, 230, 185);
            pose.popPose();
            pose.pushPose();
            pose.translate(sx * 0.34f, 1.66f, 0.06f);
            pose.mulPose(Axis.XP.rotationDegrees(-26f));
            pose.mulPose(Axis.ZP.rotationDegrees(sx * -22f));
            box(pose, buffers, RT_STONE, -0.10f, -0.52f, -0.10f, 0.10f, 0.04f, 0.10f, light, overlay, 246, 240, 234);
            pose.popPose();
        }
        box(pose, buffers, RT_SLATE, -0.28f, 0.34f, 0.26f, 0.28f, 0.72f, 0.56f, light, overlay, 218, 220, 232);
        box(pose, buffers, RT_BRONZE, -0.30f, 0.43f, 0.24f, 0.30f, 0.63f, 0.58f, light, overlay, 250, 230, 188);
        box(pose, buffers, RT_BRONZE, -0.06f, 0.72f, 0.35f, 0.06f, 1.48f, 0.47f, light, overlay, 242, 218, 172);
    }

    private static void renderBellSeraph(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        box(pose, buffers, RT_STONE, -0.26f, 0.34f, -0.22f, 0.26f, 0.90f, 0.22f, light, overlay, 244, 240, 234);
        box(pose, buffers, RT_STONE, -0.23f, 0.90f, -0.19f, 0.23f, 1.72f, 0.19f, light, overlay, 252, 248, 242);
        box(pose, buffers, RT_BRONZE, -0.065f, 0.36f, 0.19f, 0.065f, 1.68f, 0.235f, light, overlay, 248, 230, 190);
        box(pose, buffers, RT_STONE, -0.19f, 1.72f, -0.19f, 0.19f, 2.14f, 0.19f, light, overlay, 255, 252, 248);
        box(pose, buffers, RT_BRONZE, -0.21f, 2.02f, -0.21f, 0.21f, 2.17f, 0.21f, light, overlay, 252, 236, 196);
        box(pose, buffers, RT_BRONZE, -0.05f, 2.17f, 0.14f, 0.05f, 2.28f, 0.22f, light, overlay, 255, 240, 200);
        for (float sx : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(sx * 0.24f, 1.54f, 0.04f);
            pose.mulPose(Axis.XP.rotationDegrees(-40f));
            box(pose, buffers, RT_STONE, -0.08f, -0.38f, -0.08f, 0.08f, 0.02f, 0.08f, light, overlay, 248, 242, 236);
            pose.popPose();
            renderFeatheredWing(pose, buffers, sx, 1.56f, -0.19f, 42f, 10f, 1.04f, light, overlay);
        }
        box(pose, buffers, RT_BRONZE, -0.17f, 1.06f, 0.23f, 0.17f, 1.22f, 0.53f, light, overlay, 252, 234, 190);
        box(pose, buffers, RT_BRONZE, -0.12f, 1.22f, 0.27f, 0.12f, 1.40f, 0.49f, light, overlay, 246, 224, 178);
        box(pose, buffers, RT_SLATE, -0.05f, 1.00f, 0.34f, 0.05f, 1.10f, 0.44f, light, overlay, 205, 208, 224);
    }


    private static void renderWallDawnSentinel(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        box(pose, buffers, RT_STONE, -0.16f, -0.16f, -0.50f, 0.16f, 0.04f, -0.32f, light, overlay, 230, 226, 218);
        box(pose, buffers, RT_STONE, -0.26f, 0.04f, -0.50f, 0.26f, 0.22f, -0.18f, light, overlay, 240, 236, 228);
        box(pose, buffers, RT_SLATE, -0.32f, 0.22f, -0.50f, 0.32f, 0.32f, -0.06f, light, overlay, 216, 218, 232);
        box(pose, buffers, RT_BRONZE, -0.30f, 0.32f, -0.48f, 0.30f, 0.36f, -0.04f, light, overlay, 246, 228, 188);
        box(pose, buffers, RT_STONE, -0.36f, 0.34f, -0.50f, 0.36f, 1.56f, -0.41f, light, overlay, 236, 232, 224);
        box(pose, buffers, RT_BRONZE, -0.38f, 1.52f, -0.50f, 0.38f, 1.60f, -0.39f, light, overlay, 244, 226, 186);

        box(pose, buffers, RT_STONE, -0.22f, 0.36f, -0.41f, 0.22f, 0.86f, -0.12f, light, overlay, 248, 244, 238);
        box(pose, buffers, RT_SLATE, -0.25f, 0.86f, -0.41f, 0.25f, 1.28f, -0.10f, light, overlay, 220, 224, 238);
        box(pose, buffers, RT_STONE, -0.30f, 1.12f, -0.41f, 0.30f, 1.32f, -0.08f, light, overlay, 252, 248, 242);
        pose.pushPose();
        pose.translate(0.0f, 1.32f, -0.22f);
        pose.mulPose(Axis.XP.rotationDegrees(14f));
        box(pose, buffers, RT_STONE, -0.17f, 0.0f, -0.17f, 0.17f, 0.34f, 0.17f, light, overlay, 255, 252, 248);
        box(pose, buffers, RT_SLATE, -0.13f, 0.08f, 0.14f, 0.13f, 0.18f, 0.19f, light, overlay, 176, 180, 196);
        box(pose, buffers, RT_BRONZE, -0.04f, 0.30f, -0.18f, 0.04f, 0.44f, 0.12f, light, overlay, 250, 232, 190);
        pose.popPose();

        for (float sx : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(sx * 0.25f, 1.20f, -0.20f);
            pose.mulPose(Axis.XP.rotationDegrees(-26f));
            pose.mulPose(Axis.ZP.rotationDegrees(sx * -26f));
            box(pose, buffers, RT_STONE, -0.08f, -0.40f, -0.08f, 0.08f, 0.02f, 0.08f, light, overlay, 246, 240, 234);
            pose.popPose();
            renderFeatheredWing(pose, buffers, sx, 1.24f, -0.36f, 24f, 10f, 0.78f, light, overlay);
        }
        box(pose, buffers, RT_STONE, -0.045f, 0.36f, -0.08f, 0.045f, 0.92f, -0.02f, light, overlay, 245, 242, 236);
        box(pose, buffers, RT_BRONZE, -0.18f, 0.90f, -0.09f, 0.18f, 0.97f, -0.01f, light, overlay, 250, 232, 188);
        box(pose, buffers, RT_SLATE, -0.035f, 0.97f, -0.08f, 0.035f, 1.14f, -0.02f, light, overlay, 200, 204, 218);
        box(pose, buffers, RT_BRONZE, -0.055f, 1.14f, -0.09f, 0.055f, 1.22f, -0.01f, light, overlay, 252, 236, 194);
    }

    private static void renderWallGargoyle(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        box(pose, buffers, RT_STONE, -0.18f, 0.00f, -0.50f, 0.18f, 0.18f, -0.26f, light, overlay, 228, 224, 218);
        box(pose, buffers, RT_STONE, -0.30f, 0.18f, -0.50f, 0.30f, 0.34f, -0.02f, light, overlay, 240, 236, 228);
        box(pose, buffers, RT_SLATE, -0.34f, 0.34f, -0.50f, 0.34f, 0.42f, 0.12f, light, overlay, 215, 218, 230);
        box(pose, buffers, RT_BRONZE, -0.32f, 0.36f, 0.09f, 0.32f, 0.41f, 0.14f, light, overlay, 242, 224, 182);

        box(pose, buffers, RT_STONE, -0.24f, 0.42f, -0.44f, 0.24f, 0.78f, -0.12f, light, overlay, 234, 230, 224);
        pose.pushPose();
        pose.translate(0.0f, 0.74f, -0.22f);
        pose.mulPose(Axis.XP.rotationDegrees(34f));
        box(pose, buffers, RT_STONE, -0.26f, -0.04f, -0.18f, 0.26f, 0.44f, 0.20f, light, overlay, 244, 240, 234);
        box(pose, buffers, RT_SLATE, -0.05f, 0.02f, -0.23f, 0.05f, 0.40f, -0.16f, light, overlay, 198, 202, 216);
        pose.popPose();

        for (float sx : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(sx * 0.24f, 0.96f, -0.04f);
            pose.mulPose(Axis.XP.rotationDegrees(-16f));
            box(pose, buffers, RT_STONE, -0.08f, -0.54f, -0.08f, 0.08f, 0.02f, 0.08f, light, overlay, 242, 238, 232);
            pose.popPose();
            box(pose, buffers, RT_SLATE, sx * 0.22f - 0.07f, 0.38f, 0.04f, sx * 0.22f + 0.07f, 0.48f, 0.18f, light, overlay, 195, 198, 212);
        }

        pose.pushPose();
        pose.translate(0.0f, 1.02f, 0.04f);
        pose.mulPose(Axis.XP.rotationDegrees(22f));
        box(pose, buffers, RT_STONE, -0.21f, -0.10f, -0.18f, 0.21f, 0.24f, 0.20f, light, overlay, 252, 248, 242);
        box(pose, buffers, RT_SLATE, -0.19f, 0.08f, 0.16f, 0.19f, 0.17f, 0.24f, light, overlay, 182, 185, 200);
        box(pose, buffers, RT_BRONZE, -0.06f, -0.04f, 0.18f, 0.06f, 0.08f, 0.30f, light, overlay, 246, 226, 182);
        for (float sx : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(sx * 0.16f, 0.20f, -0.02f);
            pose.mulPose(Axis.ZP.rotationDegrees(sx * -28f));
            pose.mulPose(Axis.XP.rotationDegrees(-32f));
            box(pose, buffers, RT_STONE, -0.045f, 0.0f, -0.045f, 0.045f, 0.28f, 0.045f, light, overlay, 246, 240, 234);
            pose.popPose();
        }
        pose.popPose();

        for (float sx : new float[]{-1f, 1f}) {
            renderFeatheredWing(pose, buffers, sx, 0.96f, -0.32f, 32f, 12f, 0.74f, light, overlay);
        }
    }

    private static void renderWallStagHerald(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        box(pose, buffers, RT_SLATE, -0.34f, 0.36f, -0.50f, 0.34f, 1.18f, -0.41f, light, overlay, 212, 216, 232);
        box(pose, buffers, RT_SLATE, -0.24f, 0.18f, -0.50f, 0.24f, 0.36f, -0.41f, light, overlay, 212, 216, 232);
        box(pose, buffers, RT_SLATE, -0.12f, 0.06f, -0.50f, 0.12f, 0.18f, -0.41f, light, overlay, 212, 216, 232);
        box(pose, buffers, RT_STONE, -0.28f, 0.40f, -0.43f, 0.28f, 1.12f, -0.37f, light, overlay, 246, 242, 236);
        box(pose, buffers, RT_STONE, -0.18f, 0.22f, -0.43f, 0.18f, 0.40f, -0.37f, light, overlay, 246, 242, 236);
        box(pose, buffers, RT_BRONZE, -0.36f, 1.14f, -0.49f, 0.36f, 1.22f, -0.36f, light, overlay, 248, 230, 188);
        box(pose, buffers, RT_BRONZE, -0.36f, 0.36f, -0.49f, -0.30f, 1.16f, -0.36f, light, overlay, 246, 226, 184);
        box(pose, buffers, RT_BRONZE, 0.30f, 0.36f, -0.49f, 0.36f, 1.16f, -0.36f, light, overlay, 246, 226, 184);
        box(pose, buffers, RT_BRONZE, -0.14f, 0.04f, -0.49f, 0.14f, 0.14f, -0.36f, light, overlay, 248, 230, 188);

        pose.pushPose();
        pose.translate(0.0f, 0.50f, -0.36f);
        box(pose, buffers, RT_STONE, -0.20f, -0.06f, -0.02f, 0.20f, 0.26f, 0.18f, light, overlay, 244, 238, 232);
        pose.pushPose();
        pose.translate(0.0f, 0.10f, 0.10f);
        pose.mulPose(Axis.XP.rotationDegrees(24f));
        box(pose, buffers, RT_STONE, -0.14f, 0.0f, -0.14f, 0.14f, 0.44f, 0.16f, light, overlay, 250, 246, 240);
        pose.popPose();

        pose.translate(0.0f, 0.44f, 0.26f);
        box(pose, buffers, RT_STONE, -0.16f, -0.08f, -0.14f, 0.16f, 0.22f, 0.20f, light, overlay, 255, 252, 248);
        box(pose, buffers, RT_STONE, -0.10f, -0.06f, 0.20f, 0.10f, 0.12f, 0.44f, light, overlay, 248, 242, 236);
        box(pose, buffers, RT_BRONZE, -0.17f, 0.07f, 0.04f, 0.17f, 0.14f, 0.22f, light, overlay, 250, 232, 190);
        for (float sx : new float[]{-1f, 1f}) {
            pose.pushPose();
            pose.translate(sx * 0.16f, 0.15f, -0.06f);
            pose.mulPose(Axis.ZP.rotationDegrees(sx * -42f));
            box(pose, buffers, RT_STONE, -0.035f, 0.0f, -0.04f, 0.035f, 0.18f, 0.04f, light, overlay, 244, 238, 232);
            pose.popPose();
        }
        renderStagAntlers(pose, buffers, 0.11f, 0.20f, -0.04f, 1.08f, light, overlay);
        pose.popPose();
    }

    private static void renderFeatheredWing(PoseStack pose, MultiBufferSource buffers,
                                            float sx, float y, float z, float rollDeg, float yawDeg, float scale,
                                            int light, int overlay) {
        pose.pushPose();
        pose.translate(sx * 0.22f, y, z);
        pose.mulPose(Axis.YP.rotationDegrees(sx * yawDeg));
        pose.mulPose(Axis.ZP.rotationDegrees(sx * rollDeg));
        pose.scale(scale, scale, scale);

        box(pose, buffers, RT_STONE, sx < 0 ? -0.46f : 0.0f, 0.04f, -0.055f, sx < 0 ? 0.0f : 0.46f, 0.18f, 0.055f, light, overlay, 252, 248, 242);
        box(pose, buffers, RT_STONE, sx < 0 ? -0.84f : 0.40f, 0.10f, -0.045f, sx < 0 ? -0.40f : 0.84f, 0.22f, 0.045f, light, overlay, 246, 240, 234);

        float[][] coverts = {
                {0.08f, 0.28f, -0.18f, 0.08f},
                {0.26f, 0.48f, -0.24f, 0.12f},
                {0.46f, 0.70f, -0.22f, 0.16f},
                {0.66f, 0.88f, -0.14f, 0.19f}
        };
        for (int i = 0; i < coverts.length; i++) {
            float x0 = sx < 0 ? -coverts[i][1] : coverts[i][0];
            float x1 = sx < 0 ? -coverts[i][0] : coverts[i][1];
            box(pose, buffers, RT_STONE, x0, coverts[i][2], -0.048f, x1, coverts[i][3], 0.048f, light, overlay, 248 - i * 4, 244 - i * 4, 238 - i * 4);
        }

        float[][] blades = {
                {0.05f, 0.22f, -0.46f, 0.06f, 0f},
                {0.19f, 0.37f, -0.58f, 0.10f, 3f},
                {0.34f, 0.53f, -0.66f, 0.14f, 6f},
                {0.50f, 0.69f, -0.60f, 0.18f, 9f},
                {0.65f, 0.84f, -0.48f, 0.21f, 12f},
                {0.79f, 0.97f, -0.32f, 0.23f, 15f},
                {0.92f, 1.09f, -0.12f, 0.25f, 18f}
        };
        for (int i = 0; i < blades.length; i++) {
            float x0 = sx < 0 ? -blades[i][1] : blades[i][0];
            float x1 = sx < 0 ? -blades[i][0] : blades[i][1];
            float y0 = blades[i][2];
            float y1 = blades[i][3];
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(sx * blades[i][4] * 0.35f));
            int shade = 255 - i * 4;
            box(pose, buffers, RT_WING, x0, y0, -0.044f, x1, y1, 0.044f, light, overlay, shade, shade - 2, shade - 5);
            pose.popPose();
        }
        pose.popPose();
    }

    private static void renderRuneInlay(StatueType type, StatueRune rune, float time, PoseStack pose, MultiBufferSource buffers) {
        float pulse = 0.76f + 0.24f * Mth.sin(time * 0.09f);
        int rgb = rune.rgb();
        int r = (int) (ARGB.red(rgb) * pulse);
        int g = (int) (ARGB.green(rgb) * pulse);
        int b = (int) (ARGB.blue(rgb) * pulse);

        if (!type.wallMounted) {
            float w = type == StatueType.STAG_KNIGHT ? 0.58f : 0.42f;
            float d = type == StatueType.STAG_KNIGHT ? 0.70f : 0.42f;
            box(pose, buffers, RT_GLOW, -w - 0.01f, 0.15f, -d - 0.01f, w + 0.01f, 0.20f, -d + 0.01f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
            box(pose, buffers, RT_GLOW, -w - 0.01f, 0.15f, d - 0.01f, w + 0.01f, 0.20f, d + 0.01f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
            box(pose, buffers, RT_GLOW, -w - 0.01f, 0.15f, -d, -w + 0.01f, 0.20f, d, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
            box(pose, buffers, RT_GLOW, w - 0.01f, 0.15f, -d, w + 0.01f, 0.20f, d, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
        }

        switch (type) {
            case DAWN_GUARDIAN -> box(pose, buffers, RT_GLOW, -0.06f, 1.48f, 0.26f, 0.06f, 1.62f, 0.29f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
            case STAG_KNIGHT -> {
                pose.pushPose();
                pose.translate(0.0f, RIDER_SEAT_Y, RIDER_SEAT_Z);
                pose.mulPose(Axis.XP.rotationDegrees(RIDER_LEAN));
                box(pose, buffers, RT_GLOW, -0.05f, 0.24f, 0.175f, 0.05f, 0.40f, 0.195f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
                pose.popPose();
            }
            case TWILIGHT_OWL -> box(pose, buffers, RT_GLOW, -0.10f, 1.16f, 0.12f, 0.10f, 1.34f, 0.36f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
            case CHAINED_PILGRIM -> box(pose, buffers, RT_GLOW, -0.11f, 1.06f, 0.32f, 0.11f, 1.18f, 0.54f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
            case FORGE_COLOSSUS -> box(pose, buffers, RT_GLOW, -0.22f, 0.47f, 0.57f, 0.22f, 0.59f, 0.60f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
            case BELL_SERAPH -> box(pose, buffers, RT_GLOW, -0.08f, 1.10f, 0.52f, 0.08f, 1.28f, 0.56f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
            case WALL_DAWN_SENTINEL -> {
                box(pose, buffers, RT_GLOW, -0.24f, 0.25f, -0.07f, 0.24f, 0.30f, -0.04f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
                box(pose, buffers, RT_GLOW, -0.03f, 0.44f, -0.03f, 0.03f, 0.88f, 0.00f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
            }
            case WALL_GARGOYLE -> {
                box(pose, buffers, RT_GLOW, -0.14f, 1.06f, 0.22f, -0.05f, 1.12f, 0.26f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
                box(pose, buffers, RT_GLOW, 0.05f, 1.06f, 0.22f, 0.14f, 1.12f, 0.26f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
            }
            case WALL_STAG_HERALD -> {
                box(pose, buffers, RT_GLOW, -0.07f, 1.02f, 0.11f, 0.07f, 1.08f, 0.15f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
                box(pose, buffers, RT_GLOW, -0.26f, 0.36f, -0.38f, 0.26f, 0.42f, -0.35f, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b);
            }
        }
    }

    private static void box(PoseStack pose, MultiBufferSource buffers, RenderType rt,
                            float x0, float y0, float z0, float x1, float y1, float z1,
                            int light, int overlay, int r, int g, int b) {
        VertexConsumer vc = buffers.getBuffer(rt);
        PoseStack.Pose p = pose.last();
        Matrix4f m = p.pose();
        float w = Math.max(0.05f, x1 - x0), h = Math.max(0.05f, y1 - y0), d = Math.max(0.05f, z1 - z0);
        float size = (float) Math.cbrt(Math.abs((x1 - x0) * (y1 - y0) * (z1 - z0)));
        float eps = 0.0008f + 0.004f * Mth.clamp(1f - size / 0.4f, 0f, 1f);
        x0 -= eps;
        y0 -= eps;
        z0 -= eps;
        x1 += eps;
        y1 += eps;
        z1 += eps;
        quad(m, p, vc, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, 0, 0, w, d, light, overlay, r, g, b, 1.0f, 0, 1, 0);
        quad(m, p, vc, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, 0, 0, w, d, light, overlay, r, g, b, 0.64f, 0, -1, 0);
        quad(m, p, vc, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, 0, 0, w, h, light, overlay, r, g, b, 0.94f, 0, 0, 1);
        quad(m, p, vc, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, 0, 0, w, h, light, overlay, r, g, b, 0.84f, 0, 0, -1);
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

    public static final class ItemRenderer implements SpecialModelRenderer<StatueType> {
        private final ItemDisplayContext ctx;

        private ItemRenderer(ItemDisplayContext ctx) {
            this.ctx = ctx;
        }

        public record Unbaked(ItemDisplayContext display) implements SpecialModelRenderer.Unbaked<StatueType> {
            public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                    ItemDisplayContext.CODEC.fieldOf("display").forGetter(Unbaked::display)
            ).apply(i, Unbaked::new));

            @Override
            public SpecialModelRenderer<StatueType> bake(SpecialModelRenderer.BakingContext context) {
                return new ItemRenderer(display);
            }

            @Override
            public MapCodec<Unbaked> type() {
                return CODEC;
            }
        }

        @Override
        @Nullable
        public StatueType extractArgument(ItemStack stack) {
            return stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof CastleStatueBlock statue ? statue.statueType() : null;
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            for (int i = 0; i < 8; i++) {
                output.accept(new Vector3f(i & 1, i >> 1 & 1, i >> 2 & 1));
            }
        }

        @Override
        public void submit(@Nullable StatueType type, PoseStack pose, SubmitNodeCollector collector, int light, int overlay,
                           boolean hasFoil, int outlineColor) {
            if (type == null) {
                return;
            }
            RecordedGeometry buffers = new RecordedGeometry();
            draw(type, pose, buffers, light, overlay);
            buffers.submit(collector);
        }

        private void draw(StatueType type, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            float s = type == StatueType.STAG_KNIGHT ? 0.27f : (type.wallMounted ? 0.44f : 0.34f);
            pose.pushPose();
            if (ctx == ItemDisplayContext.GUI) {
                pose.translate(0.5, type.wallMounted ? 0.14 : 0.08, 0.5);
                pose.mulPose(Axis.XP.rotationDegrees(18f));
                pose.mulPose(Axis.YP.rotationDegrees(-35f));
                pose.scale(s, s, s);
                if (type.wallMounted) {
                    pose.translate(0.0, 0.0, 0.22);
                }
            } else if (ctx == ItemDisplayContext.GROUND) {
                pose.translate(0.5, 0.1, 0.5);
                pose.scale(s * 0.7f, s * 0.7f, s * 0.7f);
            } else {
                pose.translate(0.5, 0.1, 0.5);
                pose.mulPose(Axis.YP.rotationDegrees(180f));
                pose.scale(s * 0.85f, s * 0.85f, s * 0.85f);
            }
            renderStatue(type, StatueRune.NONE, 0f, pose, buffers, light, overlay);
            pose.popPose();
        }
    }
}
