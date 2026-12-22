package net.indanera.tfascension.entity;

import javax.annotation.Nullable;
import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Gloamsmith extends CastleBoss {
    private static final EntityDataAccessor<Integer> TEMPER = SynchedEntityData.defineId(Gloamsmith.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SLAM = SynchedEntityData.defineId(Gloamsmith.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BELLOWS = SynchedEntityData.defineId(Gloamsmith.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CHARGE = SynchedEntityData.defineId(Gloamsmith.class, EntityDataSerializers.INT);

    public static final int TEMPER_TICKS = 220;
    public static final int QUENCH_STUN = 85;
    public static final int SLAM_TICKS = 28;
    public static final int SLAM_IMPACT_REMAINING = 11;
    public static final int BELLOWS_TICKS = 28;
    public static final int CHARGE_TICKS = 18;
    private static final byte EVENT_HAMMER = 4, EVENT_THROW = 104;

    private static final DustParticleOptions MOLTEN_ORANGE = new DustParticleOptions(ARGB.colorFromFloat(1f, 1f, 0.48f, 0.12f), 1.55f);
    private static final DustParticleOptions WHITE_HEAT = new DustParticleOptions(ARGB.colorFromFloat(1f, 1f, 0.90f, 0.52f), 1.4f);

    private int billetCooldown = 50, emberCooldown = 160, slamCooldown = 75, bellowsCooldown = 120, chargeCooldown = 95;
    private int hammerTicks, throwTicks;
    private int tempersUsed;
    private float lockedYaw;

    public Gloamsmith(EntityType<? extends Gloamsmith> type, Level level) {
        super(type, level, null);
        this.xpReward = 90;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 280)
                .add(Attributes.ARMOR, 12)
                .add(Attributes.ARMOR_TOUGHNESS, 4)
                .add(Attributes.ATTACK_DAMAGE, 15)
                .add(Attributes.ATTACK_KNOCKBACK, 1.3)
                .add(Attributes.MOVEMENT_SPEED, .25)
                .add(Attributes.KNOCKBACK_RESISTANCE, .92)
                .add(Attributes.FOLLOW_RANGE, 34)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected String killAdvancement() {
        return "ascension/gloamsmith";
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new StunnedGoal());
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05, true) {
            @Override
            public boolean canUse() {
                return !isBusySpecial() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !isBusySpecial() && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, .6));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    private boolean isBusySpecial() {
        return isSlamming() || isBellowing() || isCharging();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TEMPER, 0);
        builder.define(SLAM, 0);
        builder.define(BELLOWS, 0);
        builder.define(CHARGE, 0);
    }

    public boolean isTempered() {
        return entityData.get(TEMPER) > 0;
    }

    public boolean isSlamming() {
        return entityData.get(SLAM) > 0;
    }

    public float slamProgress(float partial) {
        int s = entityData.get(SLAM);
        return s <= 0 ? 0f : Mth.clamp((SLAM_TICKS - s + partial) / (float) SLAM_TICKS, 0f, 1f);
    }

    public boolean isBellowing() {
        return entityData.get(BELLOWS) > 0;
    }

    public float bellowsProgress(float partial) {
        int b = entityData.get(BELLOWS);
        return b <= 0 ? 0f : Mth.clamp((BELLOWS_TICKS - b + partial) / (float) BELLOWS_TICKS, 0f, 1f);
    }

    public boolean isCharging() {
        return entityData.get(CHARGE) > 0;
    }

    public void temper() {
        entityData.set(TEMPER, TEMPER_TICKS);
        playSound(ModSounds.GLOAMSMITH_TEMPER.get(), 1.8f, 1f);
        if (level() instanceof ServerLevel server) {
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI * 2 / 24;
                server.sendParticles(ParticleTypes.FLAME, getX() + Math.cos(a) * 1.4, getY() + 1.2, getZ() + Math.sin(a) * 1.4,
                        1, Math.cos(a) * 0.12, 0.08, Math.sin(a) * 0.12, 0.05);
            }
        }
    }

    public void quench() {
        entityData.set(TEMPER, 0);
        entityData.set(SLAM, 0);
        entityData.set(BELLOWS, 0);
        entityData.set(CHARGE, 0);
        stun(QUENCH_STUN);
        playSound(ModSounds.GLOAMSMITH_QUENCH.get(), 1.6f, 1f);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.5, getZ(), 50, .7, .9, .7, .06);
        }
    }

    public float hammerProgress(float partial) {
        return hammerTicks <= 0 ? 0 : Math.max(0, (hammerTicks - partial) / 16f);
    }

    public float throwProgress(float partial) {
        return throwTicks <= 0 ? 0 : Math.max(0, (throwTicks - partial) / 12f);
    }

    @Override
    public void tick() {
        super.tick();
        if (hammerTicks > 0) hammerTicks--;
        if (throwTicks > 0) throwTicks--;
        if (!level().isClientSide()) {
            int t = entityData.get(TEMPER);
            if (t > 0) {
                if (isInWaterOrRain()) {
                    quench();
                } else {
                    entityData.set(TEMPER, t - 1);
                }
            }
        } else {
            if (tickCount % (isTempered() ? 2 : 5) == 0) {
                float rad = yBodyRot * Mth.DEG_TO_RAD;
                double bx = getX() + Math.sin(rad) * 0.55;
                double bz = getZ() - Math.cos(rad) * 0.55;
                level().addParticle(isTempered() ? ParticleTypes.FLAME : ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        bx + (random.nextDouble() - 0.5) * 0.5, getY() + 2.65, bz + (random.nextDouble() - 0.5) * 0.5,
                        0, 0.05, 0);
            }
            if (isTempered() && tickCount % 2 == 0) {
                level().addParticle(ParticleTypes.FLAME, getRandomX(.85), getY() + random.nextDouble() * getBbHeight(), getRandomZ(.85), 0, .035, 0);
                level().addParticle(ParticleTypes.LAVA, getRandomX(.5), getY() + 1.3, getRandomZ(.5), 0, .02, 0);
            }
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);
        float frac = getHealth() / getMaxHealth();
        if (tempersUsed == 0 && frac < 2 / 3f || tempersUsed == 1 && frac < 1 / 3f) {
            tempersUsed++;
            temper();
        }
        LivingEntity target = getTarget();
        if (isStunned()) {
            entityData.set(SLAM, 0);
            entityData.set(BELLOWS, 0);
            entityData.set(CHARGE, 0);
            return;
        }

        if (isSlamming()) {
            tickAnvilSlam();
            return;
        }
        if (isBellowing()) {
            tickBellows(target);
            return;
        }
        if (isCharging()) {
            tickForgeCharge(target);
            return;
        }

        if (target == null) {
            return;
        }

        double distSqr = distanceToSqr(target);

        if (--slamCooldown <= 0 && onGround() && distSqr < 7.5 * 7.5) {
            startAnvilSlam(target);
            slamCooldown = isTempered() ? 95 : 125;
            return;
        }

        if (--bellowsCooldown <= 0 && distSqr < 14 * 14 && hasLineOfSight(target)) {
            startBellows(target);
            bellowsCooldown = isTempered() ? 135 : 175;
            return;
        }

        if (isTempered() && --chargeCooldown <= 0 && onGround() && distSqr > 5.5 * 5.5 && distSqr < 15 * 15 && hasLineOfSight(target)) {
            startForgeCharge(target);
            chargeCooldown = 110;
            return;
        }

        if (--billetCooldown <= 0 && distSqr > 16 && hasLineOfSight(target)) {
            throwBillet(target, 0f);
            if (isTempered()) {
                throwBillet(target, -12f);
                throwBillet(target, 12f);
            }
            billetCooldown = isTempered() ? 45 : 62 + random.nextInt(24);
        }
        if (--emberCooldown <= 0) {
            sowEmbers(target);
            emberCooldown = 200 + random.nextInt(60);
        }
    }

    private void startAnvilSlam(LivingEntity target) {
        Vec3 off = target.position().subtract(position()).multiply(1, 0, 1);
        lockedYaw = off.lengthSqr() < 1e-5 ? getYRot() : (float) (Mth.atan2(-off.x, off.z) * Mth.RAD_TO_DEG);
        setYRot(lockedYaw);
        setYBodyRot(lockedYaw);
        entityData.set(SLAM, SLAM_TICKS);
        getNavigation().stop();
        playSound(ModSounds.GLOAMSMITH_TEMPER.get(), 1.3f, 0.72f);
    }

    private void tickAnvilSlam() {
        int s = entityData.get(SLAM);
        entityData.set(SLAM, s - 1);
        getNavigation().stop();
        setDeltaMovement(0, getDeltaMovement().y, 0);
        setYRot(lockedYaw);
        setYBodyRot(lockedYaw);
        setYHeadRot(lockedYaw);

        if (!(level() instanceof ServerLevel server)) {
            return;
        }

        if (s > SLAM_IMPACT_REMAINING) {
            if (s % 2 == 0) {
                double r = 4.6 * ((SLAM_TICKS - s) / (double) (SLAM_TICKS - SLAM_IMPACT_REMAINING));
                for (int i = 0; i < 14; i++) {
                    double a = i * Math.PI * 2 / 14;
                    server.sendParticles(isTempered() ? WHITE_HEAT : MOLTEN_ORANGE,
                            getX() + Math.cos(a) * r, getY() + 0.15, getZ() + Math.sin(a) * r, 1, 0, 0.04, 0, 0);
                }
            }
        } else if (s == SLAM_IMPACT_REMAINING) {
            playSound(ModSounds.GLOAMSMITH_HAMMER.get(), 2.2f, 0.62f);
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.15f, 0.75f);
            for (int ring = 1; ring <= 3; ring++) {
                double r = ring * 1.85;
                int pts = 12 + ring * 6;
                for (int i = 0; i < pts; i++) {
                    double a = i * Math.PI * 2 / pts;
                    server.sendParticles(ParticleTypes.FLAME, getX() + Math.cos(a) * r, getY() + 0.25, getZ() + Math.sin(a) * r,
                            1, Math.cos(a) * 0.1, 0.16, Math.sin(a) * 0.1, 0.04);
                    server.sendParticles(MOLTEN_ORANGE, getX() + Math.cos(a) * r, getY() + 0.2, getZ() + Math.sin(a) * r,
                            1, 0, 0.08, 0, 0);
                }
            }
            for (LivingEntity foe : level().getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(5.6),
                    e -> e != this && e.isAlive() && !CastleAlliance.isMember(e) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
                if (distanceToSqr(foe) <= 5.6 * 5.6 && foe.hurtOrSimulate(damageSources().mobAttack(this), isTempered() ? 18f : 14f)) {
                    foe.knockback(1.35, getX() - foe.getX(), getZ() - foe.getZ());
                    foe.push(0, 0.38, 0);
                    foe.hurtMarked = true;
                    foe.igniteForSeconds(isTempered() ? 5 : 3);
                }
            }
            if (isTempered()) {
                for (int ray = 0; ray < 4; ray++) {
                    Vec3 dir = Vec3.directionFromRotation(0, lockedYaw + ray * 90f);
                    for (int step = 2; step <= 6; step++) {
                        BlockPos bp = BlockPos.containing(getX() + dir.x * step, getY(), getZ() + dir.z * step);
                        if (server.getBlockState(bp).isAir() && BaseFireBlock.canBePlacedAt(server, bp, Direction.NORTH)) {
                            server.setBlock(bp, BaseFireBlock.getState(server, bp), Block.UPDATE_ALL_IMMEDIATE);
                        }
                        server.sendParticles(ParticleTypes.LAVA, bp.getX() + 0.5, bp.getY() + 0.3, bp.getZ() + 0.5, 3, 0.2, 0.2, 0.2, 0.05);
                    }
                }
            }
        }
    }

    private void startBellows(LivingEntity target) {
        entityData.set(BELLOWS, BELLOWS_TICKS);
        getNavigation().stop();
        lookAt(target, 360, 360);
        playSound(SoundEvents.BLAZE_AMBIENT, 1.4f, 0.65f);
    }

    private void tickBellows(@Nullable LivingEntity target) {
        int b = entityData.get(BELLOWS);
        entityData.set(BELLOWS, b - 1);
        getNavigation().stop();
        if (target != null && target.isAlive()) {
            lookAt(target, 22, 22);
            yBodyRot = getYRot();
        }
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        Vec3 eye = position().add(0, 1.7, 0);
        Vec3 look = getViewVector(1f);
        if (b > 14) {
            if (b % 2 == 0) {
                server.sendParticles(MOLTEN_ORANGE, eye.x + look.x * 1.4, eye.y, eye.z + look.z * 1.4, 6, 0.5, 0.4, 0.5, 0.03);
            }
        } else {
            for (int i = 0; i < 8; i++) {
                Vec3 v = look.add(random.nextGaussian() * 0.16, random.nextGaussian() * 0.12, random.nextGaussian() * 0.16).scale(0.68);
                server.sendParticles(i % 2 == 0 ? ParticleTypes.FLAME : ParticleTypes.SMOKE, eye.x, eye.y, eye.z, 0, v.x, v.y, v.z, 1);
            }
            if (b % 4 == 0) {
                playSound(SoundEvents.BLAZE_SHOOT, 0.9f, 0.78f);
                for (LivingEntity foe : level().getEntitiesOfClass(LivingEntity.class, new AABB(eye, eye).inflate(8.5),
                        e -> e != this && e.isAlive() && !CastleAlliance.isMember(e) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
                    Vec3 to = foe.getEyePosition().subtract(eye);
                    if (to.length() < 8.5 && to.normalize().dot(look) > 0.82 && hasLineOfSight(foe)) {
                        foe.hurtOrSimulate(damageSources().inFire(), isTempered() ? 5.5f : 4f);
                        foe.igniteForSeconds(4);
                    }
                }
            }
            if (b == 10 && target != null && target.isAlive()) {
                throwBillet(target, -14f);
                throwBillet(target, 0f);
                throwBillet(target, 14f);
            }
        }
    }

    private void startForgeCharge(LivingEntity target) {
        entityData.set(CHARGE, CHARGE_TICKS);
        lookAt(target, 360, 360);
        playSound(ModSounds.GLOAMSMITH_TEMPER.get(), 1.5f, 1.2f);
    }

    private void tickForgeCharge(@Nullable LivingEntity target) {
        int c = entityData.get(CHARGE);
        entityData.set(CHARGE, c - 1);
        if (c == CHARGE_TICKS - 4 && target != null) {
            Vec3 d = target.position().subtract(position()).multiply(1, 0, 1);
            if (d.lengthSqr() > 1e-4) {
                d = d.normalize();
                setDeltaMovement(d.x * 1.15, 0.16, d.z * 1.15);
            }
        }
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1.0, getZ(), 6, 0.5, 0.6, 0.5, 0.04);
            server.sendParticles(MOLTEN_ORANGE, getX(), getY() + 0.5, getZ(), 4, 0.4, 0.2, 0.4, 0.02);
        }
        if (c <= CHARGE_TICKS - 4) {
            for (LivingEntity foe : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.85),
                    e -> e != this && e.isAlive() && !CastleAlliance.isMember(e) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
                if (foe.invulnerableTime == 0 && foe.hurtOrSimulate(damageSources().mobAttack(this), 14f)) {
                    foe.knockback(1.4, getX() - foe.getX(), getZ() - foe.getZ());
                    foe.igniteForSeconds(4);
                    playSound(ModSounds.GLOAMSMITH_HAMMER.get(), 1.6f, 0.85f);
                }
            }
        }
    }

    public void throwBillet(LivingEntity target) {
        throwBillet(target, 0f);
    }

    public void throwBillet(LivingEntity target, float yawOffsetDeg) {
        HotBillet billet = new HotBillet(level(), this);
        Vec3 flat = new Vec3(target.getX() - getX(), 0, target.getZ() - getZ());
        double dist = flat.length();
        Vec3 dir = new Vec3(flat.x, target.getY(.4) - billet.getY() + dist * .14, flat.z);
        if (yawOffsetDeg != 0f) {
            dir = dir.yRot(yawOffsetDeg * Mth.DEG_TO_RAD);
        }
        billet.shoot(dir.x, dir.y, dir.z, 1.25f, 2.2f);
        level().addFreshEntity(billet);
        level().broadcastEntityEvent(this, EVENT_THROW);
        playSound(ModSounds.GLOAMSMITH_THROW.get(), 1f, 1f);
    }

    public int sowEmbers(LivingEntity target) {
        int lit = 0;
        for (int i = 0; i < 12 && lit < 5; i++) {
            BlockPos pos = target.blockPosition().offset(random.nextInt(7) - 3, 0, random.nextInt(7) - 3);
            if (level().getBlockState(pos).isAir() && BaseFireBlock.canBePlacedAt(level(), pos, Direction.NORTH)) {
                level().setBlock(pos, BaseFireBlock.getState(level(), pos), Block.UPDATE_ALL_IMMEDIATE);
                lit++;
            }
        }
        if (lit > 0) {
            playSound(ModSounds.GLOAMSMITH_THROW.get(), 1f, .6f);
        }
        return lit;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (!level().isClientSide() && isTempered() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            playSound(ModSounds.GLOAMSMITH_CLANG.get(), 1f, .9f + random.nextFloat() * .2f);
            if (level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1.4, getZ(), 8, 0.5, 0.5, 0.5, 0.12);
            }
            return false;
        }
        return super.hurtServer(serverLevel, source, isStunned() ? amount * 1.25f : amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        level().broadcastEntityEvent(this, EVENT_HAMMER);
        playSound(ModSounds.GLOAMSMITH_HAMMER.get(), 1.3f, .9f + random.nextFloat() * .2f);
        boolean hit = super.doHurtTarget(serverLevel, target);
        if (hit && isTempered()) {
            target.igniteForSeconds(4);
        }
        return hit;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_HAMMER) {
            hammerTicks = 16;
        } else if (id == EVENT_THROW) {
            throwTicks = 12;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("TempersUsed", tempersUsed);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        tempersUsed = tag.getIntOr("TempersUsed", 0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.GLOAMSMITH_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.GLOAMSMITH_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GLOAMSMITH_DEATH.get();
    }
}
