package net.indanera.tfascension.entity;

import net.indanera.tfascension.castle.Awards;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.phys.Vec3;

public class ChainWarden extends Monster {
    private static final EntityDataAccessor<Integer> HOOK_WINDUP = SynchedEntityData.defineId(ChainWarden.class, EntityDataSerializers.INT);
    private static final byte EVENT_SWING = 4;

    private int hookCooldown = 80;
    private int swingTicks;

    public ChainWarden(EntityType<? extends ChainWarden> type, Level level) {
        super(type, level);
        this.xpReward = 18;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 50)
                .add(Attributes.ARMOR, 8)
                .add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.65)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    public void die(DamageSource source) {
        boolean wasDead = dead;
        super.die(source);
        if (!wasDead && dead && !level().isClientSide()) {
            Awards.shareKill(this, "ascension/chain_warden");
        }
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.65));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HOOK_WINDUP, 0);
    }

    public int hookWindup() {
        return entityData.get(HOOK_WINDUP);
    }

    public float swingProgress(float partial) {
        return swingTicks <= 0 ? 0f : Math.max(0f, (swingTicks - partial) / 12f);
    }

    @Override
    public void tick() {
        super.tick();
        if (swingTicks > 0) {
            swingTicks--;
        }
        if (level().isClientSide() && tickCount % 4 == 0) {
            double rad = Math.toRadians(yBodyRot);
            double lx = getX() - Math.cos(rad) * 0.55;
            double lz = getZ() - Math.sin(rad) * 0.55;
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, lx, getY() + 1.15, lz, 0, 0.02, 0);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);
        LivingEntity target = getTarget();
        int windup = entityData.get(HOOK_WINDUP);
        if (windup > 0) {
            windup--;
            entityData.set(HOOK_WINDUP, windup);
            if (target != null) {
                getLookControl().setLookAt(target, 30f, 30f);
                getNavigation().stop();
                if (windup == 0) {
                    fireChainHook(target);
                }
            }
            return;
        }
        if (--hookCooldown <= 0 && target != null && target.isAlive() && hasLineOfSight(target)) {
            double distSq = distanceToSqr(target);
            if (distSq >= 25.0 && distSq <= 169.0) {
                entityData.set(HOOK_WINDUP, 14);
                hookCooldown = 110 + random.nextInt(40);
                playSound(SoundEvents.CHAIN_BREAK, 1.3f, 0.65f);
            } else {
                hookCooldown = 25;
            }
        }
    }

    private void fireChainHook(LivingEntity target) {
        double distSq = distanceToSqr(target);
        if (distSq > 225.0 || !hasLineOfSight(target)) {
            return;
        }
        Vec3 from = position().add(0, 1.5, 0);
        Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0);
        if (level() instanceof ServerLevel server) {
            int steps = Math.max(8, (int) (from.distanceTo(to) * 2.5));
            for (int i = 0; i <= steps; i++) {
                double t = i / (double) steps;
                Vec3 p = from.lerp(to, t);
                server.sendParticles(i % 2 == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.CRIT,
                        p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.0);
            }
        }
        playSound(SoundEvents.CHAIN_PLACE, 1.4f, 0.7f);
        playSound(SoundEvents.TRIDENT_HIT, 0.9f, 0.65f);
        target.hurtOrSimulate(damageSources().mobAttack(this), 5.0f);
        Vec3 pull = from.subtract(to).normalize().scale(1.15);
        target.setDeltaMovement(target.getDeltaMovement().add(pull.x, 0.32, pull.z));
        target.hurtMarked = true;
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0), this);
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        level().broadcastEntityEvent(this, EVENT_SWING);
        boolean hit = super.doHurtTarget(serverLevel, target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0), this);
            if (level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, living.getX(), living.getY() + 1.0, living.getZ(),
                        12, 0.35, 0.4, 0.35, 0.05);
            }
            playSound(SoundEvents.CHAIN_HIT, 1.1f, 0.75f);
        }
        return hit;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_SWING) {
            swingTicks = 12;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.CHAIN_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.68f + (random.nextFloat() - 0.5f) * 0.12f;
    }
}
