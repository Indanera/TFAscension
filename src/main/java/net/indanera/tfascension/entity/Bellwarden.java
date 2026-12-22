package net.indanera.tfascension.entity;

import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class Bellwarden extends CastleBoss {
    private static final EntityDataAccessor<Integer> TOLL = SynchedEntityData.defineId(Bellwarden.class, EntityDataSerializers.INT);
    public static final int TOLL_WINDUP = 24;
    public static final double TOLL_RADIUS = 9;
    public static final float TOLL_DAMAGE = 8;
    private static final byte EVENT_PUNCH = 4, EVENT_TOLL = 103;

    private int tollCooldown = 100, punchTicks, ringTicks;
    private boolean punchLeft;

    public Bellwarden(EntityType<? extends Bellwarden> type, Level level) {
        super(type, level, null);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 220)
                .add(Attributes.ARMOR, 12)
                .add(Attributes.ATTACK_DAMAGE, 12)
                .add(Attributes.ATTACK_KNOCKBACK, 1.2)
                .add(Attributes.MOVEMENT_SPEED, .22)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected String killAdvancement() {
        return "ascension/bellwarden";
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
        builder.define(TOLL, 0);
    }

    public float windup(float partial) {
        int t = entityData.get(TOLL);
        return t <= 0 ? 0 : Math.min(1, (TOLL_WINDUP - t + partial) / TOLL_WINDUP);
    }

    public float ring(float partial) {
        return ringTicks <= 0 ? 0 : Math.max(0, (ringTicks - partial) / 40f);
    }

    public float punchProgress(float partial) {
        return punchTicks <= 0 ? 0 : Math.max(0, (punchTicks - partial) / 12f);
    }

    public boolean isPunchLeft() {
        return punchLeft;
    }

    @Override
    public void tick() {
        super.tick();
        if (punchTicks > 0) punchTicks--;
        if (ringTicks > 0) ringTicks--;
        if (!level().isClientSide()) {
            int t = entityData.get(TOLL);
            if (t > 0) {
                getNavigation().stop();
                entityData.set(TOLL, t - 1);
                if (t == 1) {
                    toll();
                }
            }
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);
        if (entityData.get(TOLL) == 0 && !isStunned() && getTarget() != null && --tollCooldown <= 0) {
            startToll();
        }
    }

    public void startToll() {
        entityData.set(TOLL, TOLL_WINDUP);
        tollCooldown = getHealth() < getMaxHealth() / 2 ? 90 : 160;
        playSound(ModSounds.BELLWARDEN_WINDUP.get(), 1.5f, 1f);
    }

    public void toll() {
        level().broadcastEntityEvent(this, EVENT_TOLL);
        playSound(ModSounds.BELLWARDEN_TOLL.get(), 4f, 1f);
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(TOLL_RADIUS),
                e -> e != this && e.isAlive() && !CastleAlliance.isMember(e) && e.distanceToSqr(this) <= TOLL_RADIUS * TOLL_RADIUS)) {
            double d = Math.sqrt(e.distanceToSqr(this));
            float falloff = (float) Math.max(.35, 1 - d / TOLL_RADIUS);
            if (e.hurtOrSimulate(damageSources().sonicBoom(this), TOLL_DAMAGE * falloff)) {
                Vec3 push = e.position().subtract(position()).multiply(1, 0, 1).normalize().scale(1.2 * falloff + .4);
                e.push(push.x, .45, push.z);
                e.hurtMarked = true;
            }
            e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
            e.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 60, 1), this);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        level().broadcastEntityEvent(this, EVENT_PUNCH);
        playSound(ModSounds.BELLWARDEN_PUNCH.get(), 1f, .9f + random.nextFloat() * .2f);
        return super.doHurtTarget(serverLevel, target);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_PUNCH) {
            punchLeft = !punchLeft;
            punchTicks = 12;
        } else if (id == EVENT_TOLL) {
            ringTicks = 40;
            for (int ring = 0; ring < 3; ring++) {
                for (int i = 0; i < 36; i++) {
                    double a = i * Math.PI / 18, r = 1.5 + ring;
                    level().addParticle(ParticleTypes.CLOUD, getX() + Math.cos(a) * r, getY() + .3 + ring * .4, getZ() + Math.sin(a) * r,
                            Math.cos(a) * .35, 0, Math.sin(a) * .35);
                }
            }
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.BELLWARDEN_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.BELLWARDEN_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BELLWARDEN_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(ModSounds.BELLWARDEN_STEP.get(), .8f, 1f);
    }
}
