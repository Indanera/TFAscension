package net.indanera.tfascension.registry;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.entity.DawnBlessing;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, TFAscension.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> DAWN_BLESSING = EFFECTS.register("dawn_blessing", DawnBlessing::new);

    private ModEffects() {}
}
