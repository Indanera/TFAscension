package net.indanera.tfascension.registry;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.entity.DawnBlessing;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {

    public static final Holder<MobEffect> DAWN_BLESSING = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, TFAscension.id("dawn_blessing"), new DawnBlessing());

    public static void register() {}

    private ModEffects() {}
}
