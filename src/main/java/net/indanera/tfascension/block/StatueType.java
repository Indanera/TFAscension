package net.indanera.tfascension.block;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

public enum StatueType {
    DAWN_GUARDIAN("dawn_guardian_statue", 2.45, 9, 18, MobEffects.REGENERATION, 0, 100, false),
    STAG_KNIGHT("stag_knight_statue", 3.15, 10, 20, MobEffects.MOVEMENT_SPEED, 0, 120, false),
    TWILIGHT_OWL("twilight_owl_statue", 2.35, 10, 20, MobEffects.NIGHT_VISION, 0, 320, false),
    CHAINED_PILGRIM("chained_pilgrim_statue", 2.05, 9, 18, MobEffects.DAMAGE_RESISTANCE, 0, 100, false),
    FORGE_COLOSSUS("forge_colossus_statue", 2.55, 10, 20, MobEffects.DIG_SPEED, 0, 120, false),
    BELL_SERAPH("bell_seraph_statue", 2.65, 10, 20, MobEffects.JUMP, 0, 120, false),
    WALL_DAWN_SENTINEL("wall_dawn_sentinel_statue", 1.75, 9, 18, MobEffects.ABSORPTION, 0, 120, true),
    WALL_GARGOYLE("wall_gargoyle_statue", 1.50, 10, 20, MobEffects.NIGHT_VISION, 0, 320, true),
    WALL_STAG_HERALD("wall_stag_herald_statue", 1.55, 9, 18, MobEffects.DAMAGE_BOOST, 0, 120, true);

    public final String id;
    public final double height;
    public final int baseRadius;
    public final int inlaidRadius;
    public final Holder<MobEffect> effect;
    public final int amplifier;
    public final int durationTicks;
    public final boolean wallMounted;

    StatueType(String id, double height, int baseRadius, int inlaidRadius,
               Holder<MobEffect> effect, int amplifier, int durationTicks, boolean wallMounted) {
        this.id = id;
        this.height = height;
        this.baseRadius = baseRadius;
        this.inlaidRadius = inlaidRadius;
        this.effect = effect;
        this.amplifier = amplifier;
        this.durationTicks = durationTicks;
        this.wallMounted = wallMounted;
    }

    public String tooltipKey() {
        return "block.tfascension." + id + ".desc";
    }
}
