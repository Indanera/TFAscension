package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.ToIntFunction;
import org.jspecify.annotations.Nullable;
import net.indanera.tfascension.TFAscension;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

public class AscensionMobRenderer<T extends Mob, M extends EntityModel<AscensionRenderState<T>>>
        extends MobRenderer<T, AscensionRenderState<T>, M> {
    private final Identifier texture;
    private final boolean translucent, fullBright;
    @Nullable private final ToIntFunction<T> glow;
    private float scale = 1;

    public AscensionMobRenderer(EntityRendererProvider.Context context, M model, float shadow, String name,
                                @Nullable ToIntFunction<T> glow, boolean translucent, boolean fullBright) {
        super(context, model, shadow);
        this.texture = TFAscension.id("textures/entity/" + name + ".png");
        this.translucent = translucent;
        this.fullBright = fullBright;
        this.glow = glow;
        if (glow != null) {
            addLayer(new GlowLayer<>(this, RenderTypes.eyes(TFAscension.id("textures/entity/" + name + "_glow.png"))));
        }
    }

    public AscensionMobRenderer<T, M> scaled(float scale) {
        this.scale = scale;
        return this;
    }

    @Override
    public AscensionRenderState<T> createRenderState() {
        return new AscensionRenderState<>();
    }

    @Override
    public void extractRenderState(T entity, AscensionRenderState<T> state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.glow = glow == null ? 0 : glow.applyAsInt(entity);
    }

    @Override
    protected void scale(AscensionRenderState<T> state, PoseStack pose) {
        if (scale != 1) {
            pose.scale(scale, scale, scale);
        }
    }

    @Override
    public Identifier getTextureLocation(AscensionRenderState<T> state) {
        return texture;
    }

    @Nullable
    @Override
    protected RenderType getRenderType(AscensionRenderState<T> state, boolean bodyVisible, boolean translucentFlag, boolean glowing) {
        if (translucent && bodyVisible) {
            return RenderTypes.entityTranslucent(texture);
        }
        return super.getRenderType(state, bodyVisible, translucentFlag, glowing);
    }

    @Override
    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return fullBright ? 15 : super.getBlockLightLevel(entity, pos);
    }

    public static int scaled(int rgb, float k) {
        k = Math.max(0, Math.min(1, k));
        return 0xFF000000 | (int) ((rgb >> 16 & 255) * k) << 16 | (int) ((rgb >> 8 & 255) * k) << 8 | (int) ((rgb & 255) * k);
    }

    static final class GlowLayer<T extends Mob, M extends EntityModel<AscensionRenderState<T>>>
            extends RenderLayer<AscensionRenderState<T>, M> {
        private final RenderType type;

        GlowLayer(RenderLayerParent<AscensionRenderState<T>, M> parent, RenderType type) {
            super(parent);
            this.type = type;
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AscensionRenderState<T> state, float yRot, float xRot) {
            if (state.glow != 0) {
                collector.order(1).submitModel(getParentModel(), state, pose, type, 0xF000F0, OverlayTexture.NO_OVERLAY, state.glow,
                        null, state.outlineColor, null);
            }
        }
    }
}
