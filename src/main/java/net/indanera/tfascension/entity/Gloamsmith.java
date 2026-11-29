package net.indanera.tfascension.entity;

import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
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

public class Gloamsmith extends CastleBoss {
    private static final EntityDataAccessor<Integer> TEMPER = SynchedEntityData.defineId(Gloamsmith.class, EntityDataSerializers.INT);
    public static final int TEMPER_TICKS = 200;
    public static final int QUENCH_STUN = 80;
    private static final byte EVENT_HAMMER = 4, EVENT_THROW = 104;

    private int billetCooldown = 60, emberCooldown = 200, hammerTicks, throwTicks;
    private int tempersUsed;

    public Gloamsmith(EntityType<? extends Gloamsmith> type, Level level) {
        super(type, level, null);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 260)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.ATTACK_DAMAGE, 14)
                .add(Attributes.ATTACK_KNOCKBACK, 1)
                .add(Attributes.MOVEMENT_SPEED, .24)
                .add(Attributes.KNOCKBACK_RESISTANCE, .9)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new StunnedGoal());
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, .6));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TEMPER, 0);
    }

    public boolean isTempered() {
        return entityData.get(TEMPER) > 0;
    }

    public void temper() {
        entityData.set(TEMPER, TEMPER_TICKS);
        playSound(ModSounds.GLOAMSMITH_TEMPER.get(), 1.5f, 1f);
    }

    public void quench() {
        entityData.set(TEMPER, 0);
        stun(QUENCH_STUN);
        playSound(ModSounds.GLOAMSMITH_QUENCH.get(), 1.5f, 1f);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.5, getZ(), 40, .6, .8, .6, .05);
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
        } else if (isTempered() && tickCount % 2 == 0) {
            level().addParticle(ParticleTypes.FLAME, getRandomX(.8), getY() + random.nextDouble() * getBbHeight(), getRandomZ(.8), 0, .03, 0);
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
        if (target == null || isStunned()) {
            return;
        }
        if (--billetCooldown <= 0 && distanceToSqr(target) > 16 && hasLineOfSight(target)) {
            throwBillet(target);
            billetCooldown = 50 + random.nextInt(30);
        }
        if (--emberCooldown <= 0) {
            sowEmbers(target);
            emberCooldown = 240 + random.nextInt(80);
        }
    }

    public void throwBillet(LivingEntity target) {
        HotBillet billet = new HotBillet(level(), this);
        double dx = target.getX() - getX(), dz = target.getZ() - getZ();
        double dy = target.getY(.4) - billet.getY();
        billet.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * .15, dz, 1.2f, 3f);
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
            return false;
        }
        return super.hurtServer(serverLevel, source, isStunned() ? amount * 1.25f : amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        level().broadcastEntityEvent(this, EVENT_HAMMER);
        playSound(ModSounds.GLOAMSMITH_HAMMER.get(), 1.2f, .9f + random.nextFloat() * .2f);
        boolean hit = super.doHurtTarget(serverLevel, target);
        if (hit && isTempered()) {
            target.igniteForSeconds(3);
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
