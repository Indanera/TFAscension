package net.indanera.tfascension.entity;

import net.indanera.tfascension.registry.ModEffects;
import net.indanera.tfascension.registry.ModTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public final class DawnBlessing extends MobEffect {
    public static final int MAX_AMPLIFIER = 4;
    public static final int DURATION = 20 * 60 * 20;
    public static final float REDUCTION_PER_LEVEL = .08f;

    public DawnBlessing() {
        super(MobEffectCategory.BENEFICIAL, 0xFFD58A);
    }

    public static int grant(LivingEntity entity) {
        MobEffectInstance current = entity.getEffect(ModEffects.DAWN_BLESSING);
        int amplifier = current == null ? 0 : Math.min(MAX_AMPLIFIER, current.getAmplifier() + 1);
        entity.addEffect(new MobEffectInstance(ModEffects.DAWN_BLESSING, DURATION, amplifier, false, true, true));
        return amplifier;
    }

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        MobEffectInstance blessing = event.getEntity().getEffect(ModEffects.DAWN_BLESSING);
        if (blessing == null || event.getSource().getEntity() == null
                || !event.getSource().getEntity().getType().builtInRegistryHolder().is(ModTags.DAWN_BLESSING_WARDS)) {
            return;
        }
        event.setAmount(event.getAmount() * (1 - REDUCTION_PER_LEVEL * (blessing.getAmplifier() + 1)));
    }
}
