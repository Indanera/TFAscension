package net.indanera.tfascension.entity;

import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.phys.Vec3;

public class HollowCourtier extends Monster {
    private static final EntityDataAccessor<Integer> AMBUSH = SynchedEntityData.defineId(HollowCourtier.class, EntityDataSerializers.INT);
    public static final int AMBUSH_TICKS = 40;
    public static final float AMBUSH_BONUS = .5f;
    private static final byte EVENT_THRUST = 4;
    private static final byte EVENT_SLASH = 5;
    private static final byte EVENT_BLINK = 6;

    private int blinkCooldown = 60, thrustTicks, slashTicks, blinkAnimTicks;
    private boolean nextSlash = false;

    public HollowCourtier(EntityType<? extends HollowCourtier> type, Level level) {
        super(type, level);
        this.xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30)
                .add(Attributes.ARMOR, 4)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.MOVEMENT_SPEED, .3)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, .7));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(AMBUSH, 0);
    }

    public boolean isAmbushing() {
        return entityData.get(AMBUSH) > 0;
    }

    public float thrustProgress(float partial) {
        return thrustTicks <= 0 ? 0 : Math.max(0, (thrustTicks - partial) / 12f);
    }

    public float slashProgress(float partial) {
        return slashTicks <= 0 ? 0 : Math.max(0, (slashTicks - partial) / 12f);
    }

    public float blinkProgress(float partial) {
        return blinkAnimTicks <= 0 ? 0 : Math.max(0, (blinkAnimTicks - partial) / 12f);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            int a = entityData.get(AMBUSH);
            if (a > 0) {
                entityData.set(AMBUSH, a - 1);
            }
        }
        if (thrustTicks > 0) {
            thrustTicks--;
        }
        if (slashTicks > 0) {
            slashTicks--;
        }
        if (blinkAnimTicks > 0) {
            blinkAnimTicks--;
        }
        if (level().isClientSide()) {
            if (tickCount % (isAmbushing() ? 2 : 4) == 0) {
                level().addParticle(ParticleTypes.SOUL, getRandomX(.5), getY() + random.nextDouble() * .45, getRandomZ(.5), 0, .025, 0);
            }
            if ((isAmbushing() || thrustTicks > 4 || slashTicks > 4) && tickCount % 2 == 0) {
                Vec3 look = Vec3.directionFromRotation(0, yBodyRot);
                level().addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                        getX() + look.x * 0.6 + (random.nextDouble() - 0.5) * 0.3,
                        getY() + 1.25 + (random.nextDouble() - 0.5) * 0.3,
                        getZ() + look.z * 0.6 + (random.nextDouble() - 0.5) * 0.3,
                        0, 0.01, 0);
            }
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);
        LivingEntity target = getTarget();
        if (--blinkCooldown <= 0 && target != null) {
            double d = distanceToSqr(target);
            blinkCooldown = d > 9 && d < 256 && blinkBehind(target) ? 100 + random.nextInt(40) : 20;
        }
    }

    public boolean blinkBehind(LivingEntity target) {
        Vec3 back = Vec3.directionFromRotation(0, target.getYRot()).scale(-2);
        Vec3 from = position();
        if (!randomTeleport(target.getX() + back.x, target.getY(), target.getZ() + back.z, true)) {
            return false;
        }
        lookAt(target, 360, 360);
        yBodyRot = getYRot();
        yHeadRot = getYRot();
        entityData.set(AMBUSH, AMBUSH_TICKS);
        level().broadcastEntityEvent(this, EVENT_BLINK);
        puff(from);
        puff(position());
        playSound(ModSounds.HOLLOW_COURTIER_BLINK.get(), 1f, 1f);
        return true;
    }

    private void puff(Vec3 at) {
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SOUL, at.x, at.y + 1.2, at.z, 12, .3, .6, .3, .02);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        boolean ambushStrike = isAmbushing();
        if (ambushStrike || !nextSlash) {
            level().broadcastEntityEvent(this, EVENT_THRUST);
        } else {
            level().broadcastEntityEvent(this, EVENT_SLASH);
        }
        nextSlash = !nextSlash;
        boolean hit = super.doHurtTarget(serverLevel, target);
        if (hit && ambushStrike && target instanceof LivingEntity living) {
            living.invulnerableTime = 0;
            living.hurtOrSimulate(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * AMBUSH_BONUS);
            entityData.set(AMBUSH, 0);
        }
        return hit;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_THRUST) {
            thrustTicks = 12;
            slashTicks = 0;
        } else if (id == EVENT_SLASH) {
            slashTicks = 12;
            thrustTicks = 0;
        } else if (id == EVENT_BLINK) {
            blinkAnimTicks = 12;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(serverLevel, source, amount);
        if (hurt && !level().isClientSide() && isAlive() && random.nextFloat() < .3f) {
            Vec3 from = position();
            for (int i = 0; i < 8; i++) {
                if (randomTeleport(getX() + (random.nextDouble() - .5) * 10, getY(), getZ() + (random.nextDouble() - .5) * 10, true)) {
                    level().broadcastEntityEvent(this, EVENT_BLINK);
                    puff(from);
                    puff(position());
                    playSound(ModSounds.HOLLOW_COURTIER_BLINK.get(), 1f, 1.2f);
                    break;
                }
            }
        }
        return hurt;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.HOLLOW_COURTIER_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.HOLLOW_COURTIER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.HOLLOW_COURTIER_DEATH.get();
    }
}
