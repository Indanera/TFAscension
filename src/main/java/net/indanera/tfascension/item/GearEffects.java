package net.indanera.tfascension.item;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.entity.AscensionEntityData;
import net.indanera.tfascension.entity.RuneColor;
import net.indanera.tfascension.registry.ModItems;
import net.indanera.tfascension.registry.ModTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import twilightforest.init.TFMobEffects;

public final class GearEffects {
    public static final int WARD_COOLDOWN = 600;
    public static final float SET_REDUCTION = .15f;
    public static final double LEGGINGS_SPEED_BONUS = .10;
    public static final float BOOTS_FALL_DAMAGE_MULTIPLIER = .50f;
    public static final int MAX_CROWN_HEARTS = 8;
    private static final Identifier SPEED_ID = TFAscension.id("regalia_speed");
    private static final Identifier CROWN_ID = TFAscension.id("crown_hearts");
    private static final String WARD_KEY = "RegaliaWardReady";

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (Player player : server.getPlayerList().getPlayers()) {
                if (player.tickCount % 10 == 0) {
                    apply(player);
                }
            }
        });
    }

    public static boolean wearing(LivingEntity e, EquipmentSlot slot, Item item) {
        return e.getItemBySlot(slot).is(item);
    }

    public static boolean fullSet(LivingEntity e) {
        return wearing(e, EquipmentSlot.HEAD, ModItems.DAWN_HELMET) && wearing(e, EquipmentSlot.CHEST, ModItems.DAWN_CHESTPLATE)
                && wearing(e, EquipmentSlot.LEGS, ModItems.DAWN_LEGGINGS) && wearing(e, EquipmentSlot.FEET, ModItems.DAWN_BOOTS);
    }

    public static void apply(LivingEntity e) {
        if (wearing(e, EquipmentSlot.HEAD, ModItems.DAWN_HELMET)) {
            e.removeEffect(MobEffects.DARKNESS);
            e.removeEffect(MobEffects.BLINDNESS);
        }
        if (fullSet(e)) {
            e.removeEffect(TFMobEffects.FROSTY);
            e.removeEffect(MobEffects.SLOWNESS);
        }
        toggle(e.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_ID, LEGGINGS_SPEED_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_BASE,
                wearing(e, EquipmentSlot.LEGS, ModItems.DAWN_LEGGINGS));
        boolean crown = wearing(e, EquipmentSlot.HEAD, ModItems.REGENT_CROWN);
        if (crown) {
            e.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false, true));
        }
        int trophies = crown && e instanceof Player p ? Math.min(MAX_CROWN_HEARTS, countTrophies(p)) : 0;
        toggle(e.getAttribute(Attributes.MAX_HEALTH), CROWN_ID, trophies * 2, AttributeModifier.Operation.ADD_VALUE, trophies > 0);
        if (e.getHealth() > e.getMaxHealth()) {
            e.setHealth(e.getMaxHealth());
        }
    }

    private static void toggle(AttributeInstance attr, Identifier id, double amount, AttributeModifier.Operation op, boolean on) {
        if (attr == null) {
            return;
        }
        AttributeModifier current = attr.getModifier(id);
        if (on && (current == null || current.amount() != amount)) {
            attr.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
        } else if (!on && current != null) {
            attr.removeModifier(id);
        }
    }

    public static int countTrophies(Player player) {
        int n = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (id.getNamespace().equals("twilightforest") && id.getPath().endsWith("_trophy") && !id.getPath().endsWith("_wall_trophy")) {
                n += stack.getCount();
            }
        }
        return n;
    }

    public static boolean consumeWard(LivingEntity e) {
        if (wearing(e, EquipmentSlot.CHEST, ModItems.DAWN_CHESTPLATE) && wardReady(e)) {
            CompoundTag data = AscensionEntityData.get(e);
            data.putLong(WARD_KEY, e.level().getGameTime() + WARD_COOLDOWN);
            e.level().playSound(null, e.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1f, 1.4f);
            if (e.level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.END_ROD, e.getX(), e.getY() + 1, e.getZ(), 20, .4, .6, .4, .05);
            }
            return true;
        }
        return false;
    }

    public static float reduceDamage(LivingEntity entity, DamageSource source, float amount) {
        return fullSet(entity) && source.getEntity() != null && source.getEntity().getType().builtInRegistryHolder().is(ModTags.DAWN_BLESSING_WARDS)
                ? amount * (1 - SET_REDUCTION) : amount;
    }

    public static boolean wardReady(LivingEntity e) {
        return e.level().getGameTime() >= AscensionEntityData.get(e).getLongOr(WARD_KEY, 0L);
    }

    public static void arrowImpact(Projectile projectile, HitResult result) {
        if (!(projectile instanceof AbstractArrow arrow) || !(arrow.level() instanceof ServerLevel server)) {
            return;
        }
        String tag = AscensionEntityData.get(arrow).getStringOr(RuneBowItem.TAG, "");
        if (tag.isEmpty()) {
            return;
        }
        AscensionEntityData.get(arrow).remove(RuneBowItem.TAG);
        RuneColor color;
        try {
            color = RuneColor.valueOf(tag);
        } catch (IllegalArgumentException ex) {
            return;
        }
        runeImpact(server, arrow, result.getLocation(),
                result instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity l ? l : null, color);
    }

    public static void runeImpact(ServerLevel level, AbstractArrow arrow, Vec3 at, LivingEntity target, RuneColor color) {
        switch (color) {
            case YELLOW -> {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
                if (bolt != null) {
                    bolt.snapTo(at);
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(2),
                        e -> e != arrow.getOwner() && e.isAlive())) {
                    e.hurtOrSimulate(level.damageSources().lightningBolt(), 6);
                }
            }
            case BLUE -> {
                if (target != null) {
                    target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 2));
                    target.setTicksFrozen(Math.max(target.getTicksFrozen(), 200));
                }
                level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 30, .6, .6, .6, .05);
            }
            case PINK -> {
                for (Player p : level.getEntitiesOfClass(Player.class, new AABB(at, at).inflate(4))) {
                    p.heal(4);
                }
                level.sendParticles(ParticleTypes.HEART, at.x, at.y + .5, at.z, 6, .8, .4, .8, 0);
            }
            default -> {
            }
        }
    }

    private GearEffects() {}
}
