package net.indanera.tfascension.client.render;

import net.indanera.tfascension.entity.RuneSentinel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.ARGB;

public final class RuneSentinelRenderer extends AscensionMobRenderer<RuneSentinel, RuneSentinelModel> {
    public RuneSentinelRenderer(EntityRendererProvider.Context context) {
        super(context, new RuneSentinelModel(), .7f, "rune_sentinel", RuneSentinelRenderer::runeGlow, false, false);
    }

    private static int runeGlow(RuneSentinel e) {
        int rgb = e.runeColor().rgb();
        float k = e.isStunned() ? .3f + .15f * (float) Math.sin(e.tickCount * .6f) : 1f;
        return ARGB.color(255, (int) (ARGB.red(rgb) * k), (int) (ARGB.green(rgb) * k), (int) (ARGB.blue(rgb) * k));
    }
}
