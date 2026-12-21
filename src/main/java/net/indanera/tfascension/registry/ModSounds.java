package net.indanera.tfascension.registry;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.indanera.tfascension.TFAscension;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, TFAscension.MOD_ID);
    private static final Map<ResourceLocation, DeferredHolder<SoundEvent, SoundEvent>> LAYERS = new HashMap<>();

    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_AMBIENT = layered("entity.rune_sentinel.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_HURT = register("entity.rune_sentinel.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_DEATH = layered("entity.rune_sentinel.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_STEP = register("entity.rune_sentinel.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_BLOCK = layered("entity.rune_sentinel.block");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_STUN = register("entity.rune_sentinel.stun");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SENTINEL_SLAM = layered("entity.rune_sentinel.slam");
    public static final DeferredHolder<SoundEvent, SoundEvent> FIELDWEAVER_AMBIENT = register("entity.fieldweaver.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> FIELDWEAVER_HURT = register("entity.fieldweaver.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> FIELDWEAVER_DEATH = register("entity.fieldweaver.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> FIELDWEAVER_HEAL = register("entity.fieldweaver.heal");
    public static final DeferredHolder<SoundEvent, SoundEvent> FIELDWEAVER_WEAVE = register("entity.fieldweaver.weave");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAM_WISP_AMBIENT = register("entity.gloam_wisp.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAM_WISP_BURST = layered("entity.gloam_wisp.burst");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOLLOW_COURTIER_AMBIENT = register("entity.hollow_courtier.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOLLOW_COURTIER_HURT = register("entity.hollow_courtier.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOLLOW_COURTIER_DEATH = register("entity.hollow_courtier.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOLLOW_COURTIER_BLINK = register("entity.hollow_courtier.blink");
    public static final DeferredHolder<SoundEvent, SoundEvent> IMPRISONED_SOUL_AMBIENT = register("entity.imprisoned_soul.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> IMPRISONED_SOUL_FREED = layered("entity.imprisoned_soul.freed");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_AMBIENT = register("entity.bellwarden.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_HURT = register("entity.bellwarden.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_DEATH = layered("entity.bellwarden.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_STEP = register("entity.bellwarden.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_PUNCH = register("entity.bellwarden.punch");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_WINDUP = register("entity.bellwarden.windup");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELLWARDEN_TOLL = register("entity.bellwarden.toll");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_AMBIENT = register("entity.gloamsmith.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_HURT = register("entity.gloamsmith.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_DEATH = register("entity.gloamsmith.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_HAMMER = register("entity.gloamsmith.hammer");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_THROW = register("entity.gloamsmith.throw");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_TEMPER = layered("entity.gloamsmith.temper");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_QUENCH = layered("entity.gloamsmith.quench");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLOAMSMITH_CLANG = register("entity.gloamsmith.clang");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_AMBIENT = layered("entity.twilight_regent.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_HURT = register("entity.twilight_regent.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_DEATH = layered("entity.twilight_regent.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_SWING = register("entity.twilight_regent.swing");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_DECREE = register("entity.twilight_regent.decree");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_SUMMON = register("entity.twilight_regent.summon");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_BLINK = register("entity.twilight_regent.blink");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_LIGHTNING = layered("entity.twilight_regent.lightning");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_WAVE = layered("entity.twilight_regent.wave");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_ECHO = register("entity.twilight_regent.echo");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_CROWN_FALL = register("entity.twilight_regent.crown_fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_PHASE = register("entity.twilight_regent.phase");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_DAWN = layered("entity.twilight_regent.dawn");
    public static final DeferredHolder<SoundEvent, SoundEvent> REGENT_TROPHY_VOICE = layered("block.regent_trophy.voice");

    public static final DeferredHolder<SoundEvent, SoundEvent> GRAVEWOOD_ADDITIONS = register("ambient.gravewood.additions");
    public static final DeferredHolder<SoundEvent, SoundEvent> CROW_AMBIENT = layered("entity.carrion_crow.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> CROW_HURT = register("entity.carrion_crow.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CROW_DEATH = register("entity.carrion_crow.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CROW_STARTLE = layered("entity.carrion_crow.startle");
    public static final DeferredHolder<SoundEvent, SoundEvent> LOST_SOUL_AMBIENT = layered("entity.lost_soul.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> LOST_SOUL_FOLLOW = register("entity.lost_soul.follow");
    public static final DeferredHolder<SoundEvent, SoundEvent> LOST_SOUL_REST = layered("entity.lost_soul.rest");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCARECROW_CREAK = layered("entity.scarecrow.creak");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCARECROW_SHRIEK = layered("entity.scarecrow.shriek");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCARECROW_HURT = register("entity.scarecrow.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCARECROW_DEATH = register("entity.scarecrow.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEXTON_AMBIENT = layered("entity.sexton.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEXTON_HURT = register("entity.sexton.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEXTON_DEATH = layered("entity.sexton.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEXTON_WAKE = register("entity.sexton.wake");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEXTON_SWING = register("entity.sexton.swing");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEXTON_HEAVE = register("entity.sexton.heave");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEXTON_BURROW = register("entity.sexton.burrow");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEXTON_EMERGE = layered("entity.sexton.emerge");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEXTON_RAISE = register("entity.sexton.raise");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEXTON_RING = layered("entity.sexton.ring");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEXTON_PHASE = layered("entity.sexton.phase");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(TFAscension.id(name)));
    }

    private static DeferredHolder<SoundEvent, SoundEvent> layered(String name) {
        DeferredHolder<SoundEvent, SoundEvent> main = register(name);
        LAYERS.put(main.getId(), register(name + ".layer"));
        return main;
    }

    @Nullable
    public static Holder<SoundEvent> layerOf(Holder<SoundEvent> sound) {
        return LAYERS.get(sound.value().getLocation());
    }

    private ModSounds() {}
}
