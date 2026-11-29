package net.indanera.tfascension.item;

import net.indanera.tfascension.TFAscension;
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
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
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
        NeoForge.EVENT_BUS.addListener(GearEffects::tick);
        NeoForge.EVENT_BUS.addListener(GearEffects::incoming);
        NeoForge.EVENT_BUS.addListener(GearEffects::fall);
        NeoForge.EVENT_BUS.addListener(GearEffects::arrowImpact);
    }

    public static boolean wearing(LivingEntity e, EquipmentSlot slot, Item item) {
        return e.getItemBySlot(slot).is(item);
    }

    public static boolean fullSet(LivingEntity e) {
        return wearing(e, EquipmentSlot.HEAD, ModItems.DAWN_HELMET.get()) && wearing(e, EquipmentSlot.CHEST, ModItems.DAWN_CHESTPLATE.get())
                && wearing(e, EquipmentSlot.LEGS, ModItems.DAWN_LEGGINGS.get()) && wearing(e, EquipmentSlot.FEET, ModItems.DAWN_BOOTS.get());
    }

    private static void tick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 10 != 0) {
            return;
        }
        apply(player);
    }

    public static void apply(LivingEntity e) {
        if (wearing(e, EquipmentSlot.HEAD, ModItems.DAWN_HELMET.get())) {
            e.removeEffect(MobEffects.DARKNESS);
            e.removeEffect(MobEffects.BLINDNESS);
        }
        if (fullSet(e)) {
            e.removeEffect(TFMobEffects.FROSTY);
            e.removeEffect(MobEffects.SLOWNESS);
        }
        toggle(e.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_ID, LEGGINGS_SPEED_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_BASE,
                wearing(e, EquipmentSlot.LEGS, ModItems.DAWN_LEGGINGS.get()));
        boolean crown = wearing(e, EquipmentSlot.HEAD, ModItems.REGENT_CROWN.get());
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

    private static void incoming(LivingIncomingDamageEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide()) {
            return;
        }
        if (wearing(e, EquipmentSlot.CHEST, ModItems.DAWN_CHESTPLATE.get()) && wardReady(e)) {
            CompoundTag data = e.getPersistentData();
            data.putLong(WARD_KEY, e.level().getGameTime() + WARD_COOLDOWN);
            event.setCanceled(true);
            e.level().playSound(null, e.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1f, 1.4f);
            if (e.level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.END_ROD, e.getX(), e.getY() + 1, e.getZ(), 20, .4, .6, .4, .05);
            }
            return;
        }
        if (fullSet(e) && event.getSource().getEntity() != null && event.getSource().getEntity().getType().builtInRegistryHolder().is(ModTags.DAWN_BLESSING_WARDS)) {
            event.setAmount(event.getAmount() * (1 - SET_REDUCTION));
        }
    }

    public static boolean wardReady(LivingEntity e) {
        return e.level().getGameTime() >= e.getPersistentData().getLongOr(WARD_KEY, 0L);
    }

    private static void fall(LivingFallEvent event) {
        if (wearing(event.getEntity(), EquipmentSlot.FEET, ModItems.DAWN_BOOTS.get())) {
            event.setDamageMultiplier(event.getDamageMultiplier() * BOOTS_FALL_DAMAGE_MULTIPLIER);
        }
    }

    private static void arrowImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow arrow) || !(arrow.level() instanceof ServerLevel server)) {
            return;
        }
        String tag = arrow.getPersistentData().getStringOr(RuneBowItem.TAG, "");
        if (tag.isEmpty()) {
            return;
        }
        arrow.getPersistentData().remove(RuneBowItem.TAG);
        RuneColor color;
        try {
            color = RuneColor.valueOf(tag);
        } catch (IllegalArgumentException ex) {
            return;
        }
        runeImpact(server, arrow, event.getRayTraceResult().getLocation(),
                event.getRayTraceResult() instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity l ? l : null, color);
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
