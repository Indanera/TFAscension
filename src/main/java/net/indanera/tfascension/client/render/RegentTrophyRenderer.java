package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.jspecify.annotations.Nullable;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.RegentTrophyBlock;
import net.indanera.tfascension.block.RegentTrophyBlockEntity;
import net.indanera.tfascension.block.RegentWallTrophyBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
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
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import twilightforest.client.listeners.ClientGameEventListeners;
import twilightforest.config.TFConfig;

public final class RegentTrophyRenderer implements BlockEntityRenderer<RegentTrophyBlockEntity, RegentTrophyRenderer.State> {
    public static final Identifier ITEM_TYPE = TFAscension.id("regent_trophy");

    public static final class State extends BlockEntityRenderState {
        @Nullable Direction wallDir;
        float yaw, age, pulse;
    }

    private static final Identifier TEXTURE = TFAscension.id("textures/entity/twilight_regent.png");
    private static final RenderType GLOW = RenderTypes.eyes(TFAscension.id("textures/entity/twilight_regent_glow.png"));

    private static ModelPart sharedRoot;
    private static ModelPart sharedHead;
    private static ModelPart sharedCrown;

    private static void ensureModel() {
        if (sharedRoot != null) {
            return;
        }
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var headDef = root.addOrReplaceChild("Head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5f, -9f, -4.5f, 9, 9, 9)
                        .texOffs(0, 104).addBox(-5.0f, -8.3f, -5.4f, 10, 2, 2, new CubeDeformation(0.05f))
                        .texOffs(24, 104).addBox(-1.0f, -7.8f, -5.6f, 2, 4, 1)
                        .texOffs(60, 104).addBox(-1.0f, -9.2f, -5.8f, 2, 2, 1, new CubeDeformation(0.06f))
                        .texOffs(30, 104).addBox(-5.1f, -6.5f, -5.1f, 2, 6, 5, new CubeDeformation(0.04f))
                        .texOffs(30, 104).mirror().addBox(3.1f, -6.5f, -5.1f, 2, 6, 5, new CubeDeformation(0.04f))
                        .texOffs(44, 104).addBox(-3.0f, -2.8f, -5.2f, 6, 3, 2, new CubeDeformation(0.05f))
                        .texOffs(68, 104).addBox(-4.5f, -9.4f, -3.5f, 9, 2, 8, new CubeDeformation(0.08f)),
                PartPose.ZERO);
        headDef.addOrReplaceChild("HornL", CubeListBuilder.create()
                        .texOffs(94, 0).addBox(-1f, -5.5f, -1f, 2, 6, 2)
                        .texOffs(104, 104).addBox(-0.8f, -10.0f, 0.2f, 2, 5, 2, new CubeDeformation(-0.15f)),
                PartPose.offsetAndRotation(4.6f, -7.8f, -1.0f, -0.35f, -0.18f, 0.42f));
        headDef.addOrReplaceChild("HornR", CubeListBuilder.create()
                        .texOffs(94, 0).mirror().addBox(-1f, -5.5f, -1f, 2, 6, 2)
                        .texOffs(104, 104).mirror().addBox(-1.2f, -10.0f, 0.2f, 2, 5, 2, new CubeDeformation(-0.15f)),
                PartPose.offsetAndRotation(-4.6f, -7.8f, -1.0f, -0.35f, 0.18f, -0.42f));
        var crownDef = headDef.addOrReplaceChild("Crown", CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-4.5f, -1.5f, -4.5f, 9, 2, 9)
                        .texOffs(72, 0).addBox(-1f, -6.5f, -4.9f, 2, 6, 1),
                PartPose.offset(0f, -10.6f, 0f));
        crownDef.addOrReplaceChild("Tine0", CubeListBuilder.create().texOffs(78, 0).addBox(-0.5f, -5f, -0.5f, 1, 5, 1), PartPose.offset(-3.6f, -1.5f, -3.6f));
        crownDef.addOrReplaceChild("Tine1", CubeListBuilder.create().texOffs(82, 0).addBox(-0.5f, -5f, -0.5f, 1, 5, 1), PartPose.offset(3.6f, -1.5f, -3.6f));
        crownDef.addOrReplaceChild("Tine2", CubeListBuilder.create().texOffs(86, 0).addBox(-0.5f, -5f, -0.5f, 1, 5, 1), PartPose.offset(-3.6f, -1.5f, 3.6f));
        crownDef.addOrReplaceChild("Tine3", CubeListBuilder.create().texOffs(90, 0).addBox(-0.5f, -5f, -0.5f, 1, 5, 1), PartPose.offset(3.6f, -1.5f, 3.6f));
        sharedRoot = LayerDefinition.create(mesh, 128, 128).bakeRoot();
        sharedHead = sharedRoot.getChild("Head");
        sharedCrown = sharedHead.getChild("Crown");
    }

    public RegentTrophyRenderer(BlockEntityRendererProvider.Context ctx) {
        ensureModel();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RegentTrophyBlockEntity be, State out, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, out, partialTick, cameraPosition, breakProgress);
        BlockState state = be.getBlockState();
        boolean wall = state.getBlock() instanceof RegentWallTrophyBlock;
        out.wallDir = wall ? state.getValue(RegentWallTrophyBlock.FACING) : null;
        out.yaw = wall ? 22.5f * ((2 + out.wallDir.get2DDataValue()) * 4) : 22.5f * state.getValue(RegentTrophyBlock.ROTATION);
        out.age = be.age(partialTick);
        out.pulse = be.pulse(partialTick);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        RecordedGeometry buffers = new RecordedGeometry();
        renderHead(state.wallDir, state.yaw, state.age, state.pulse, pose, buffers, state.lightCoords, OverlayTexture.NO_OVERLAY,
                ItemDisplayContext.NONE);
        buffers.submit(collector);
    }

    public static void renderHead(@Nullable Direction wallDir, float yawDeg, float age, float pulse,
                                  PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemDisplayContext ctx) {
        ensureModel();
        pose.pushPose();
        if (wallDir != null) {
            pose.translate(0.5f - wallDir.getStepX() * 0.249f, 0.25f, 0.5f - wallDir.getStepZ() * 0.249f);
        } else {
            pose.translate(0.5f, 0.0f, 0.5f);
        }
        float s = ctx == ItemDisplayContext.GUI ? 0.74f : 0.88f;
        pose.scale(-s, -s, s);
        if (ctx == ItemDisplayContext.HEAD) {
            pose.translate(0.0f, 0.02f, 0.0f);
            pose.scale(1.16f, 1.16f, 1.16f);
        }

        sharedHead.yRot = yawDeg * Mth.DEG_TO_RAD;
        sharedHead.xRot = 0f;
        sharedCrown.y = -10.4f + Mth.sin(age * 0.07f) * 0.22f - pulse * 1.4f;
        sharedCrown.yRot = Mth.sin(age * 0.04f) * 0.05f + pulse * Mth.TWO_PI;

        sharedRoot.render(pose, buffers.getBuffer(RenderTypes.entityCutout(TEXTURE)), light, overlay, 0xFFFFFFFF);
        int glowColor = AscensionMobRenderer.scaled(0xFFFFFF, 0.72f + 0.18f * Mth.sin(age * 0.08f) + 0.1f * pulse);
        sharedRoot.render(pose, buffers.getBuffer(GLOW), 0xF000F0, OverlayTexture.NO_OVERLAY, glowColor);
        pose.popPose();
    }

    public static final class ItemRenderer implements SpecialModelRenderer<Void> {
        private final ItemDisplayContext ctx;

        private ItemRenderer(ItemDisplayContext ctx) {
            this.ctx = ctx;
            ensureModel();
        }

        public record Unbaked(ItemDisplayContext display) implements SpecialModelRenderer.Unbaked<Void> {
            public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                    ItemDisplayContext.CODEC.fieldOf("display").forGetter(Unbaked::display)
            ).apply(i, Unbaked::new));

            @Override
            public SpecialModelRenderer<Void> bake(SpecialModelRenderer.BakingContext context) {
                return new ItemRenderer(display);
            }

            @Override
            public MapCodec<Unbaked> type() {
                return CODEC;
            }
        }

        @Override
        @Nullable
        public Void extractArgument(ItemStack stack) {
            return null;
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            for (int i = 0; i < 8; i++) {
                output.accept(new Vector3f(i & 1, i >> 1 & 1, i >> 2 & 1));
            }
        }

        @Override
        public void submit(@Nullable Void unused, PoseStack pose, SubmitNodeCollector collector, int light, int overlay,
                           boolean hasFoil, int outlineColor) {
            RecordedGeometry buffers = new RecordedGeometry();
            draw(pose, buffers, light, overlay);
            buffers.submit(collector);
        }

        private void draw(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Minecraft mc = Minecraft.getInstance();
            float age = mc.isPaused() ? 0f : ClientGameEventListeners.time + mc.getDeltaTracker().getRealtimeDeltaTicks();

            if (ctx == ItemDisplayContext.GUI) {
                pose.pushPose();
                pose.translate(0.5f, 0.5f, 0.5f);
                pose.mulPose(Axis.XP.rotationDegrees(30.0f));
                pose.mulPose(Axis.YN.rotationDegrees(TFConfig.rotateTrophyHeadsGui && !mc.isPaused()
                        ? (float) (ClientGameEventListeners.time % 360)
                        : -45.0f));
                pose.translate(-0.5f, -0.5f, -0.5f);
                pose.translate(0.0f, 0.20f, 0.0f);
                renderHead(null, 180.0f, age, 0f, pose, buffers, light, overlay, ctx);
                pose.popPose();
                return;
            }

            pose.pushPose();
            if (ctx == ItemDisplayContext.GROUND) {
                pose.translate(0.5, 0.2, 0.5);
                pose.scale(0.55f, 0.55f, 0.55f);
                pose.translate(-0.5, -0.2, -0.5);
            } else if (ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
                pose.translate(0.5, 0.25, 0.5);
                pose.scale(0.58f, 0.58f, 0.58f);
                pose.translate(-0.5, -0.25, -0.5);
            } else if (ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
                pose.translate(0.5, 0.22, 0.5);
                pose.scale(0.50f, 0.50f, 0.50f);
                pose.translate(-0.5, -0.22, -0.5);
            } else if (ctx == ItemDisplayContext.FIXED) {
                pose.translate(0.5, 0.26, 0.5);
                pose.scale(0.75f, 0.75f, 0.75f);
                pose.translate(-0.5, -0.26, -0.5);
            }
            renderHead(null, 180.0f, age, 0f, pose, buffers, light, overlay, ctx);
            pose.popPose();
        }
    }
}
