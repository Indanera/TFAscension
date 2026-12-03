package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.ToIntFunction;
import org.jetbrains.annotations.Nullable;
import net.indanera.tfascension.TFAscension;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public class AscensionMobRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {
    private final ResourceLocation texture;
    private final boolean translucent, fullBright;
    private float scale = 1;

    public AscensionMobRenderer(EntityRendererProvider.Context context, M model, float shadow, String name,
                                @Nullable ToIntFunction<T> glow, boolean translucent, boolean fullBright) {
        super(context, model, shadow);
        this.texture = TFAscension.id("textures/entity/" + name + ".png");
        this.translucent = translucent;
        this.fullBright = fullBright;
        if (glow != null) {
            addLayer(new GlowLayer<>(this, RenderType.eyes(TFAscension.id("textures/entity/" + name + "_glow.png")), glow));
        }
    }

    public AscensionMobRenderer<T, M> scaled(float scale) {
        this.scale = scale;
        return this;
    }

    @Override
    protected void scale(T entity, PoseStack pose, float partial) {
        if (scale != 1) {
            pose.scale(scale, scale, scale);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }

    @Nullable
    @Override
    protected RenderType getRenderType(T entity, boolean bodyVisible, boolean translucentFlag, boolean glowing) {
        if (translucent && bodyVisible) {
            return RenderType.entityTranslucent(texture);
        }
        return super.getRenderType(entity, bodyVisible, translucentFlag, glowing);
    }

    @Override
    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return fullBright ? 15 : super.getBlockLightLevel(entity, pos);
    }

    public static int scaled(int rgb, float k) {
        k = Math.max(0, Math.min(1, k));
        return 0xFF000000 | (int) ((rgb >> 16 & 255) * k) << 16 | (int) ((rgb >> 8 & 255) * k) << 8 | (int) ((rgb & 255) * k);
    }

    private static final class GlowLayer<T extends Mob, M extends EntityModel<T>> extends RenderLayer<T, M> {
        private final RenderType type;
        private final ToIntFunction<T> colour;

        GlowLayer(RenderLayerParent<T, M> parent, RenderType type, ToIntFunction<T> colour) {
            super(parent);
            this.type = type;
            this.colour = colour;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, T e, float swing, float amount,
                           float partial, float age, float yaw, float pitch) {
            int c = colour.applyAsInt(e);
            if (c != 0) {
                getParentModel().renderToBuffer(pose, buffers.getBuffer(type), 0xF000F0, OverlayTexture.NO_OVERLAY, c);
            }
        }
    }
}
