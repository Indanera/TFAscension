package net.indanera.tfascension.entity;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ShackledWraith extends Monster {
    private static final EntityDataAccessor<Integer> CHARGE = SynchedEntityData.defineId(ShackledWraith.class, EntityDataSerializers.INT);
    private int ringCooldown = 70;

    public ShackledWraith(EntityType<? extends ShackledWraith> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 16, true);
        this.xpReward = 14;
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 28)
                .add(Attributes.ARMOR, 2)
                .add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.FLYING_SPEED, 0.42)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        nav.getNodeEvaluator().setCanPassDoors(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHARGE, 0);
    }

    public boolean isCharging() {
        return entityData.get(CHARGE) > 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() && tickCount % 3 == 0) {
            level().addParticle(ParticleTypes.SOUL, getRandomX(0.45), getY() + 0.35 + random.nextDouble() * 0.9, getRandomZ(0.45), 0, 0.02, 0);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);
        LivingEntity target = getTarget();
        int ch = entityData.get(CHARGE);
        if (ch > 0) {
            ch--;
            entityData.set(CHARGE, ch);
            if (level() instanceof ServerLevel server && ch % 3 == 0) {
                server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.0, getZ(), 6, 0.4, 0.5, 0.4, 0.02);
            }
            if (ch == 0) {
                releaseSoulRing();
            }
            return;
        }
        if (--ringCooldown <= 0 && target != null && target.isAlive()) {
            double distSq = distanceToSqr(target);
            if (distSq <= 64.0) {
                entityData.set(CHARGE, 18);
                ringCooldown = 100 + random.nextInt(40);
                playSound(SoundEvents.VEX_CHARGE, 1.0f, 0.6f);
            } else {
                ringCooldown = 25;
            }
        }
    }

    private void releaseSoulRing() {
        double radius = 4.6;
        playSound(SoundEvents.SOUL_ESCAPE.value(), 1.6f, 0.85f);
        playSound(SoundEvents.CHAIN_BREAK, 1.0f, 1.25f);
        if (level() instanceof ServerLevel server) {
            for (int i = 0; i < 28; i++) {
                double a = (Math.PI * 2 * i) / 28.0;
                double px = getX() + Math.cos(a) * radius * 0.65;
                double pz = getZ() + Math.sin(a) * radius * 0.65;
                server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, px, getY() + 0.9, pz, 2,
                        Math.cos(a) * 0.18, 0.04, Math.sin(a) * 0.18, 0.08);
            }
        }
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius),
                e -> e != this && e.isAlive() && !CastleAlliance.isMember(e))) {
            e.hurtOrSimulate(damageSources().indirectMagic(this, this), 6.0f);
            e.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 80, 0), this);
            Vec3 push = e.position().subtract(position()).normalize().scale(0.55);
            e.setDeltaMovement(e.getDeltaMovement().add(push.x, 0.2, push.z));
            e.hurtMarked = true;
        }
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VEX_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VEX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VEX_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.62f + (random.nextFloat() - 0.5f) * 0.1f;
    }
}
