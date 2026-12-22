package net.indanera.tfascension.client.render;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Mob;

public class AscensionRenderState<T extends Mob> extends LivingEntityRenderState {
    public T entity;
    public float partialTick;
    public int glow;
    public boolean seated;
}
