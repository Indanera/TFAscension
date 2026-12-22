package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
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
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import twilightforest.client.event.ClientGameEvents;
import twilightforest.client.renderer.block.TrophyRenderer;
import twilightforest.config.TFConfig;

public final class RegentTrophyRenderer implements BlockEntityRenderer<RegentTrophyBlockEntity> {
    private static final ResourceLocation TEXTURE = TFAscension.id("textures/entity/twilight_regent.png");
    private static final RenderType GLOW = RenderType.eyes(TFAscension.id("textures/entity/twilight_regent_glow.png"));
    private static final ResourceLocation TF_TROPHY_PLAQUE =
            ResourceLocation.fromNamespaceAndPath("twilightforest", "item/trophy");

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
    public void render(RegentTrophyBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = be.getBlockState();
        boolean wall = state.getBlock() instanceof RegentWallTrophyBlock;
        Direction dir = wall ? state.getValue(RegentWallTrophyBlock.FACING) : null;
        float yaw = wall ? 22.5f * ((2 + dir.get2DDataValue()) * 4) : 22.5f * state.getValue(RegentTrophyBlock.ROTATION);
        renderHead(dir, yaw, be.age(partialTick), be.pulse(partialTick), pose, buffers, light, overlay, ItemDisplayContext.NONE);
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

        sharedRoot.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, overlay, 0xFFFFFFFF);
        int glowColor = AscensionMobRenderer.scaled(0xFFFFFF, 0.72f + 0.18f * Mth.sin(age * 0.08f) + 0.1f * pulse);
        sharedRoot.render(pose, buffers.getBuffer(GLOW), 0xF000F0, OverlayTexture.NO_OVERLAY, glowColor);
        pose.popPose();
    }

    public static final class ItemRenderer extends BlockEntityWithoutLevelRenderer {
        @Nullable
        private static ItemRenderer instance;

        public static ItemRenderer get() {
            if (instance == null) {
                instance = new ItemRenderer();
            }
            return instance;
        }

        private ItemRenderer() {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Minecraft mc = Minecraft.getInstance();
            float age = mc.isPaused() ? 0f : ClientGameEvents.time + mc.getTimer().getRealtimeDeltaTicks();

            if (ctx == ItemDisplayContext.GUI) {
                BakedModel backModel = ((FabricBakedModelManager) mc.getModelManager()).getModel(TF_TROPHY_PLAQUE);
                Lighting.setupForFlatItems();
                MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
                pose.pushPose();
                Lighting.setupForFlatItems();
                pose.translate(0.5f, 0.5f, -1.5f);
                backModel.getTransforms().getTransform(ctx).apply(false, pose);
                mc.getItemRenderer().render(
                        TrophyRenderer.stack,
                        ItemDisplayContext.GUI,
                        false,
                        pose,
                        bufferSource,
                        LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY,
                        backModel);
                pose.popPose();
                bufferSource.endBatch();
                Lighting.setupFor3DItems();

                pose.pushPose();
                pose.translate(0.5f, 0.5f, 0.5f);
                pose.mulPose(Axis.XP.rotationDegrees(30.0f));
                pose.mulPose(Axis.YN.rotationDegrees(TFConfig.rotateTrophyHeadsGui && !mc.isPaused()
                        ? (float) (ClientGameEvents.time % 360)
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
