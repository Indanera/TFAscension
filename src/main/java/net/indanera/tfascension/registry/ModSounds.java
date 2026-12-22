package net.indanera.tfascension.registry;

import java.util.HashMap;
import java.util.Map;
import net.indanera.tfascension.TFAscension;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.Nullable;

public final class ModSounds {
    private static final Map<ResourceLocation, Holder<SoundEvent>> LAYERS = new HashMap<>();

    public static final SoundEvent RUNE_SENTINEL_AMBIENT = layered("entity.rune_sentinel.ambient");
    public static final SoundEvent RUNE_SENTINEL_HURT = register("entity.rune_sentinel.hurt");
    public static final SoundEvent RUNE_SENTINEL_DEATH = layered("entity.rune_sentinel.death");
    public static final SoundEvent RUNE_SENTINEL_STEP = register("entity.rune_sentinel.step");
    public static final SoundEvent RUNE_SENTINEL_BLOCK = layered("entity.rune_sentinel.block");
    public static final SoundEvent RUNE_SENTINEL_STUN = register("entity.rune_sentinel.stun");
    public static final SoundEvent RUNE_SENTINEL_SLAM = layered("entity.rune_sentinel.slam");
    public static final SoundEvent FIELDWEAVER_AMBIENT = register("entity.fieldweaver.ambient");
    public static final SoundEvent FIELDWEAVER_HURT = register("entity.fieldweaver.hurt");
    public static final SoundEvent FIELDWEAVER_DEATH = register("entity.fieldweaver.death");
    public static final SoundEvent FIELDWEAVER_HEAL = register("entity.fieldweaver.heal");
    public static final SoundEvent FIELDWEAVER_WEAVE = register("entity.fieldweaver.weave");
    public static final SoundEvent GLOAM_WISP_AMBIENT = register("entity.gloam_wisp.ambient");
    public static final SoundEvent GLOAM_WISP_BURST = layered("entity.gloam_wisp.burst");
    public static final SoundEvent HOLLOW_COURTIER_AMBIENT = register("entity.hollow_courtier.ambient");
    public static final SoundEvent HOLLOW_COURTIER_HURT = register("entity.hollow_courtier.hurt");
    public static final SoundEvent HOLLOW_COURTIER_DEATH = register("entity.hollow_courtier.death");
    public static final SoundEvent HOLLOW_COURTIER_BLINK = register("entity.hollow_courtier.blink");
    public static final SoundEvent IMPRISONED_SOUL_AMBIENT = register("entity.imprisoned_soul.ambient");
    public static final SoundEvent IMPRISONED_SOUL_FREED = layered("entity.imprisoned_soul.freed");
    public static final SoundEvent BELLWARDEN_AMBIENT = register("entity.bellwarden.ambient");
    public static final SoundEvent BELLWARDEN_HURT = register("entity.bellwarden.hurt");
    public static final SoundEvent BELLWARDEN_DEATH = layered("entity.bellwarden.death");
    public static final SoundEvent BELLWARDEN_STEP = register("entity.bellwarden.step");
    public static final SoundEvent BELLWARDEN_PUNCH = register("entity.bellwarden.punch");
    public static final SoundEvent BELLWARDEN_WINDUP = register("entity.bellwarden.windup");
    public static final SoundEvent BELLWARDEN_TOLL = register("entity.bellwarden.toll");
    public static final SoundEvent GLOAMSMITH_AMBIENT = register("entity.gloamsmith.ambient");
    public static final SoundEvent GLOAMSMITH_HURT = register("entity.gloamsmith.hurt");
    public static final SoundEvent GLOAMSMITH_DEATH = register("entity.gloamsmith.death");
    public static final SoundEvent GLOAMSMITH_HAMMER = register("entity.gloamsmith.hammer");
    public static final SoundEvent GLOAMSMITH_THROW = register("entity.gloamsmith.throw");
    public static final SoundEvent GLOAMSMITH_TEMPER = layered("entity.gloamsmith.temper");
    public static final SoundEvent GLOAMSMITH_QUENCH = layered("entity.gloamsmith.quench");
    public static final SoundEvent GLOAMSMITH_CLANG = register("entity.gloamsmith.clang");
    public static final SoundEvent REGENT_AMBIENT = layered("entity.twilight_regent.ambient");
    public static final SoundEvent REGENT_HURT = register("entity.twilight_regent.hurt");
    public static final SoundEvent REGENT_DEATH = layered("entity.twilight_regent.death");
    public static final SoundEvent REGENT_SWING = register("entity.twilight_regent.swing");
    public static final SoundEvent REGENT_DECREE = register("entity.twilight_regent.decree");
    public static final SoundEvent REGENT_SUMMON = register("entity.twilight_regent.summon");
    public static final SoundEvent REGENT_BLINK = register("entity.twilight_regent.blink");
    public static final SoundEvent REGENT_LIGHTNING = layered("entity.twilight_regent.lightning");
    public static final SoundEvent REGENT_WAVE = layered("entity.twilight_regent.wave");
    public static final SoundEvent REGENT_ECHO = register("entity.twilight_regent.echo");
    public static final SoundEvent REGENT_CROWN_FALL = register("entity.twilight_regent.crown_fall");
    public static final SoundEvent REGENT_PHASE = register("entity.twilight_regent.phase");
    public static final SoundEvent REGENT_DAWN = layered("entity.twilight_regent.dawn");
    public static final SoundEvent REGENT_TROPHY_VOICE = layered("block.regent_trophy.voice");

    public static final SoundEvent GRAVEWOOD_ADDITIONS = register("ambient.gravewood.additions");
    public static final SoundEvent CROW_AMBIENT = layered("entity.carrion_crow.ambient");
    public static final SoundEvent CROW_HURT = register("entity.carrion_crow.hurt");
    public static final SoundEvent CROW_DEATH = register("entity.carrion_crow.death");
    public static final SoundEvent CROW_STARTLE = layered("entity.carrion_crow.startle");
    public static final SoundEvent LOST_SOUL_AMBIENT = layered("entity.lost_soul.ambient");
    public static final SoundEvent LOST_SOUL_FOLLOW = register("entity.lost_soul.follow");
    public static final SoundEvent LOST_SOUL_REST = layered("entity.lost_soul.rest");
    public static final SoundEvent SCARECROW_CREAK = layered("entity.scarecrow.creak");
    public static final SoundEvent SCARECROW_SHRIEK = layered("entity.scarecrow.shriek");
    public static final SoundEvent SCARECROW_HURT = register("entity.scarecrow.hurt");
    public static final SoundEvent SCARECROW_DEATH = register("entity.scarecrow.death");
    public static final SoundEvent SEXTON_AMBIENT = layered("entity.sexton.ambient");
    public static final SoundEvent SEXTON_HURT = register("entity.sexton.hurt");
    public static final SoundEvent SEXTON_DEATH = layered("entity.sexton.death");
    public static final SoundEvent SEXTON_WAKE = register("entity.sexton.wake");
    public static final SoundEvent SEXTON_SWING = register("entity.sexton.swing");
    public static final SoundEvent SEXTON_HEAVE = register("entity.sexton.heave");
    public static final SoundEvent SEXTON_BURROW = register("entity.sexton.burrow");
    public static final SoundEvent SEXTON_EMERGE = layered("entity.sexton.emerge");
    public static final SoundEvent SEXTON_RAISE = register("entity.sexton.raise");
    public static final SoundEvent SEXTON_RING = layered("entity.sexton.ring");
    public static final SoundEvent SEXTON_PHASE = layered("entity.sexton.phase");

    private static SoundEvent register(String name) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, TFAscension.id(name), SoundEvent.createVariableRangeEvent(TFAscension.id(name)));
    }

    private static SoundEvent layered(String name) {
        SoundEvent main = register(name);
        LAYERS.put(main.getLocation(), BuiltInRegistries.SOUND_EVENT.wrapAsHolder(register(name + ".layer")));
        return main;
    }

    @Nullable
    public static Holder<SoundEvent> layerOf(Holder<SoundEvent> sound) {
        return LAYERS.get(sound.value().getLocation());
    }

    public static void register() {}

    private ModSounds() {}
}
