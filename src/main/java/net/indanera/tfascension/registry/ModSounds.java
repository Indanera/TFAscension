package net.indanera.tfascension.registry;

import net.indanera.tfascension.TFAscension;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, TFAscension.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_AMBIENT = register("entity.rune_sentinel.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_HURT = register("entity.rune_sentinel.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_DEATH = register("entity.rune_sentinel.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_STEP = register("entity.rune_sentinel.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_BLOCK = register("entity.rune_sentinel.block");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_STUN = register("entity.rune_sentinel.stun");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_SLAM = register("entity.rune_sentinel.slam");
    public static final DeferredHolder<SoundEvent, SoundEvent> FIELDWEAVER_AMBIENT = register("entity.fieldweaver.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> FIELDWEAVER_HURT = register("entity.fieldweaver.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> FIELDWEAVER_DEATH = register("entity.fieldweaver.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> FIELDWEAVER_HEAL = register("entity.fieldweaver.heal");
    public static final DeferredHolder<SoundEvent, SoundEvent> FIELDWEAVER_WEAVE = register("entity.fieldweaver.weave");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAM_WISP_AMBIENT = register("entity.gloam_wisp.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAM_WISP_BURST = register("entity.gloam_wisp.burst");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOLLOW_COURTIER_AMBIENT = register("entity.hollow_courtier.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOLLOW_COURTIER_HURT = register("entity.hollow_courtier.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOLLOW_COURTIER_DEATH = register("entity.hollow_courtier.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOLLOW_COURTIER_BLINK = register("entity.hollow_courtier.blink");
    public static final DeferredHolder<SoundEvent, SoundEvent> IMPRISONED_SOUL_AMBIENT = register("entity.imprisoned_soul.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> IMPRISONED_SOUL_FREED = register("entity.imprisoned_soul.freed");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_AMBIENT = register("entity.bellwarden.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_HURT = register("entity.bellwarden.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_DEATH = register("entity.bellwarden.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_STEP = register("entity.bellwarden.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_PUNCH = register("entity.bellwarden.punch");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_WINDUP = register("entity.bellwarden.windup");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_TOLL = register("entity.bellwarden.toll");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_AMBIENT = register("entity.gloamsmith.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_HURT = register("entity.gloamsmith.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_DEATH = register("entity.gloamsmith.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_HAMMER = register("entity.gloamsmith.hammer");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_THROW = register("entity.gloamsmith.throw");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_TEMPER = register("entity.gloamsmith.temper");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_QUENCH = register("entity.gloamsmith.quench");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_CLANG = register("entity.gloamsmith.clang");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_AMBIENT = register("entity.twilight_regent.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_HURT = register("entity.twilight_regent.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_DEATH = register("entity.twilight_regent.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_SWING = register("entity.twilight_regent.swing");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_DECREE = register("entity.twilight_regent.decree");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_SUMMON = register("entity.twilight_regent.summon");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_BLINK = register("entity.twilight_regent.blink");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_LIGHTNING = register("entity.twilight_regent.lightning");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_WAVE = register("entity.twilight_regent.wave");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_ECHO = register("entity.twilight_regent.echo");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_CROWN_FALL = register("entity.twilight_regent.crown_fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_PHASE = register("entity.twilight_regent.phase");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_DAWN = register("entity.twilight_regent.dawn");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(TFAscension.id(name)));
    }

    private ModSounds() {}
}
