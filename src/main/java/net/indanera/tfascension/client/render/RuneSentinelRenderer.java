package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.entity.RuneSentinel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

public final class RuneSentinelRenderer extends MobRenderer<RuneSentinel, RuneSentinelModel> {
    private static final ResourceLocation TEXTURE = TFAscension.id("textures/entity/rune_sentinel.png");
    private static final RenderType GLOW = RenderType.eyes(TFAscension.id("textures/entity/rune_sentinel_glow.png"));

    public RuneSentinelRenderer(EntityRendererProvider.Context context) {
        super(context, new RuneSentinelModel(), .7f);
        addLayer(new RuneLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(RuneSentinel entity) {
        return TEXTURE;
    }

    private static final class RuneLayer extends RenderLayer<RuneSentinel, RuneSentinelModel> {
        RuneLayer(RenderLayerParent<RuneSentinel, RuneSentinelModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, RuneSentinel e, float swing, float amount,
                           float partial, float age, float yaw, float pitch) {
            int rgb = e.runeColor().rgb();
            float k = e.isStunned() ? .3f + .15f * (float) Math.sin(age * .6f) : 1f;
            int color = FastColor.ARGB32.color(255, (int) (FastColor.ARGB32.red(rgb) * k),
                    (int) (FastColor.ARGB32.green(rgb) * k), (int) (FastColor.ARGB32.blue(rgb) * k));
            getParentModel().renderToBuffer(pose, buffers.getBuffer(GLOW), 0xF000F0, OverlayTexture.NO_OVERLAY, color);
        }
    }
}
