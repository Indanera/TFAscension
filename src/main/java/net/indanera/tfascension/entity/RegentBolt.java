package net.indanera.tfascension.entity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class RegentBolt extends ThrowableItemProjectile {
    public enum Kind { LICH, ICE, VIOLET, GOLD_SPEAR, CRESCENT, ECLIPSE, LOOM }

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(RegentBolt.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RUNE_COLOR = SynchedEntityData.defineId(RegentBolt.class, EntityDataSerializers.INT);

    private final Set<UUID> pierced = new HashSet<>();
    private int homingTargetId = -1;

    public RegentBolt(EntityType<? extends RegentBolt> type, Level level) {
        super(type, level);
    }

    public RegentBolt(Level level, LivingEntity owner, Kind kind) {
        super(ModEntities.REGENT_BOLT.get(), owner, level, new ItemStack(kind == Kind.ICE ? ModItems.BLUE_RUNE_SHARD.get() : Items.AMETHYST_SHARD));
        setKind(kind);
    }

    public RegentBolt(Level level, LivingEntity owner, RuneColor loomColor) {
        this(level, owner, Kind.LOOM);
        setRuneColor(loomColor);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(KIND, Kind.LICH.ordinal());
        builder.define(RUNE_COLOR, RuneColor.VIOLET.ordinal());
    }

    public Kind kind() {
        int id = entityData.get(KIND);
        Kind[] values = Kind.values();
        return id >= 0 && id < values.length ? values[id] : Kind.LICH;
    }

    public void setKind(Kind kind) {
        entityData.set(KIND, kind.ordinal());
    }

    public RuneColor runeColor() {
        return RuneColor.byId(entityData.get(RUNE_COLOR));
    }

    public void setRuneColor(RuneColor color) {
        entityData.set(RUNE_COLOR, color.ordinal());
    }

    public void setHomingTarget(Entity target) {
        this.homingTargetId = target != null ? target.getId() : -1;
    }

    @Override
    protected Item getDefaultItem() {
        return Items.AMETHYST_SHARD;
    }

    @Override
    protected double getDefaultGravity() {
        return 0;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        if (entity == getOwner() || entity instanceof TwilightRegent) {
            return false;
        }
        if (kind() == Kind.LOOM && entity instanceof LivingEntity living && CastleAlliance.isMember(living)) {
            return false;
        }
        if (kind() == Kind.CRESCENT && pierced.contains(entity.getUUID())) {
            return false;
        }
        return super.canHitEntity(entity);
    }

    @Override
    public void tick() {
        Kind k = kind();
        if (!level().isClientSide()) {
            if ((k == Kind.GOLD_SPEAR || k == Kind.ECLIPSE) && homingTargetId >= 0 && tickCount >= 2 && tickCount <= 26) {
                Entity target = level().getEntity(homingTargetId);
                if (target instanceof LivingEntity living && living.isAlive()) {
                    Vec3 vel = getDeltaMovement();
                    double speed = vel.length();
                    if (speed > 0.1) {
                        Vec3 desired = living.getEyePosition().subtract(position()).normalize().scale(speed);
                        double turn = k == Kind.GOLD_SPEAR ? 0.14 : 0.09;
                        setDeltaMovement(vel.lerp(desired, turn).normalize().scale(speed));
                    }
                }
            }
            if (k == Kind.CRESCENT && level() instanceof ServerLevel server) {
                tickCrescentSweep(server);
            }
        }
        super.tick();
        if (level().isClientSide()) {
            spawnClientTrail(k);
        } else {
            int maxLife = k == Kind.CRESCENT ? 38 : k == Kind.LOOM ? 65 : 100;
            if (tickCount > maxLife) {
                discard();
            }
        }
    }

    private void tickCrescentSweep(ServerLevel server) {
        Vec3 vel = getDeltaMovement();
        Vec3 forward = vel.lengthSqr() > 1.0E-4 ? vel.normalize() : Vec3.directionFromRotation(0, getYRot());
        Vec3 side = new Vec3(-forward.z, 0, forward.x);
        if (side.lengthSqr() < 1.0E-4) {
            side = new Vec3(1, 0, 0);
        } else {
            side = side.normalize();
        }
        DustParticleOptions gold = new DustParticleOptions(ARGB.colorFromFloat(1f, 1f, 0.84f, 0.34f), 1.35f);
        DustParticleOptions violet = new DustParticleOptions(ARGB.colorFromFloat(1f, 0.75f, 0.38f, 1f), 1.25f);
        for (int i = -3; i <= 3; i++) {
            double frac = i / 3.0;
            Vec3 pt = position().add(side.scale(frac * 1.45)).subtract(forward.scale(frac * frac * 0.45));
            server.sendParticles(i % 2 == 0 ? gold : violet, pt.x, pt.y + 0.15, pt.z, 1, 0.03, 0.03, 0.03, 0);
        }
        AABB sweepBox = getBoundingBox().inflate(1.45, 0.75, 1.45);
        for (LivingEntity foe : level().getEntitiesOfClass(LivingEntity.class, sweepBox,
                e -> e.isAlive() && e != getOwner() && !(e instanceof TwilightRegent) && !CastleAlliance.isMember(e))) {
            if (foe instanceof Player player && (player.isCreative() || player.isSpectator())) {
                continue;
            }
            if (pierced.add(foe.getUUID())) {
                if (foe.hurtOrSimulate(damageSources().indirectMagic(this, getOwner()), 10f)) {
                    foe.knockback(0.9, -forward.x, -forward.z);
                    server.sendParticles(ParticleTypes.ELECTRIC_SPARK, foe.getX(), foe.getY() + 1.0, foe.getZ(), 10, 0.3, 0.4, 0.3, 0.08);
                }
            }
        }
    }

    private void spawnClientTrail(Kind k) {
        switch (k) {
            case ICE -> level().addParticle(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 0, 0, 0);
            case VIOLET -> level().addParticle(new DustParticleOptions(ARGB.colorFromFloat(1f, .72f, .42f, .96f), 1.15f), getX(), getY(), getZ(), 0, 0, 0);
            case GOLD_SPEAR -> {
                level().addParticle(new DustParticleOptions(ARGB.colorFromFloat(1f, 1f, .86f, .34f), 1.25f), getX(), getY(), getZ(), 0, 0, 0);
                if (tickCount % 2 == 0) {
                    level().addParticle(ParticleTypes.END_ROD, getX(), getY(), getZ(), 0, 0, 0);
                }
            }
            case CRESCENT -> level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.1, getZ(), 0, 0.02, 0);
            case ECLIPSE -> {
                level().addParticle(new DustParticleOptions(ARGB.colorFromFloat(1f, .86f, .24f, .78f), 1.3f), getX(), getY(), getZ(), 0, 0, 0);
                if (tickCount % 2 == 0) {
                    level().addParticle(ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(), 0, 0, 0);
                }
            }
            case LOOM -> {
                int rgb = runeColor().rgb();
                level().addParticle(new DustParticleOptions(0xFF000000 | rgb, 1.25f), getX(), getY(), getZ(), 0, 0, 0);
            }
            default -> {
                level().addParticle(ParticleTypes.WITCH, getX(), getY(), getZ(), 0, 0, 0);
                level().addParticle(new DustParticleOptions(ARGB.colorFromFloat(1f, .45f, .95f, .55f), 0.9f), getX(), getY(), getZ(), 0, 0, 0);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        Entity target = hit.getEntity();
        if (target == getOwner() || target instanceof TwilightRegent) {
            return;
        }
        Kind k = kind();
        if (k == Kind.CRESCENT) {
            if (target instanceof LivingEntity living && !CastleAlliance.isMember(living) && pierced.add(living.getUUID())) {
                living.hurtOrSimulate(damageSources().indirectMagic(this, getOwner()), 10f);
            }
            return;
        }
        switch (k) {
            case LICH -> target.hurtOrSimulate(damageSources().indirectMagic(this, getOwner()), 8);
            case VIOLET -> target.hurtOrSimulate(damageSources().indirectMagic(this, getOwner()), 7);
            case GOLD_SPEAR -> {
                if (target.hurtOrSimulate(damageSources().indirectMagic(this, getOwner()), 9) && target instanceof LivingEntity living) {
                    Vec3 v = getDeltaMovement();
                    living.knockback(0.55, -v.x, -v.z);
                    if (level() instanceof ServerLevel server) {
                        server.sendParticles(ParticleTypes.END_ROD, living.getX(), living.getY() + 1.0, living.getZ(), 10, 0.25, 0.35, 0.25, 0.08);
                    }
                }
            }
            case ECLIPSE -> {
                if (target.hurtOrSimulate(damageSources().indirectMagic(this, getOwner()), 10) && target instanceof LivingEntity living) {
                    living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 45, 0));
                    living.addEffect(new MobEffectInstance(MobEffects.WITHER, 45, 0));
                }
            }
            case LOOM -> {
                if (target instanceof LivingEntity living && CastleAlliance.isMember(living)) {
                    return;
                }
                if (target.hurtOrSimulate(damageSources().thrown(this, getOwner()), 3.5f) && target instanceof LivingEntity living) {
                    switch (runeColor()) {
                        case YELLOW -> {
                            living.igniteForSeconds(2);
                            living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0));
                        }
                        case BLUE -> living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 45, 0));
                        case PINK -> {
                            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 50, 0));
                            if (getOwner() instanceof Fieldweaver weaver && weaver.isAlive()) {
                                weaver.siphonFromShuttle(1.5f, position());
                            }
                        }
                        case VIOLET -> {
                            living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 35, 0));
                            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 0));
                        }
                    }
                }
            }
            case ICE -> {
                if (target.hurtOrSimulate(damageSources().thrown(this, getOwner()), 5) && target instanceof LivingEntity living) {
                    living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
                }
            }
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level().isClientSide()) {
            return;
        }
        if (hit instanceof EntityHitResult e) {
            if (e.getEntity() instanceof TwilightRegent || e.getEntity() == getOwner()) {
                return;
            }
            if (kind() == Kind.CRESCENT) {
                return;
            }
            if (kind() == Kind.LOOM && e.getEntity() instanceof LivingEntity living && CastleAlliance.isMember(living)) {
                return;
            }
        }
        discard();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Kind", kind().name());
        tag.putInt("RuneColor", runeColor().ordinal());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        try {
            setKind(Kind.valueOf(tag.getStringOr("Kind", "LICH")));
        } catch (IllegalArgumentException ignored) {
        }
        if (tag.keySet().contains("RuneColor")) {
            setRuneColor(RuneColor.byId(tag.getIntOr("RuneColor", 0)));
        }
    }
}
