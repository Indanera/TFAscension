package net.indanera.tfascension;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue REGENT_HEALTH = BUILDER
            .comment("Maximum health of the Twilight Regent.")
            .defineInRange("regentHealth", 600.0, 50.0, 10000.0);
    public static final ModConfigSpec.DoubleValue HARD_MODE_MULTIPLIER = BUILDER
            .comment("Health and damage multiplier of a Regent rearmed with the Regent's Key.")
            .defineInRange("hardModeMultiplier", 1.5, 1.0, 10.0);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static double regentHealth() {
        return SPEC.isLoaded() ? REGENT_HEALTH.get() : 600.0;
    }

    public static double hardMultiplier() {
        return SPEC.isLoaded() ? HARD_MODE_MULTIPLIER.get() : 1.5;
    }

    private Config() {}
}
