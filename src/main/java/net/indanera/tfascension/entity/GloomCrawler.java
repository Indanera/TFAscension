package net.indanera.tfascension.entity;

import net.minecraft.core.particles.ParticleTypes;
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

public class GloomCrawler extends Monster {
    private int pounceCooldown = 50;

    public GloomCrawler(EntityType<? extends GloomCrawler> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 26)
                .add(Attributes.ARMOR, 4)
                .add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.MOVEMENT_SPEED, 0.33)
                .add(Attributes.FOLLOW_RANGE, 22);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.85));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() && tickCount % 5 == 0) {
            level().addParticle(ParticleTypes.SMOKE, getRandomX(0.5), getY() + 0.25, getRandomZ(0.5), 0, 0.01, 0);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);
        LivingEntity target = getTarget();
        if (--pounceCooldown <= 0 && target != null && target.isAlive() && onGround() && hasLineOfSight(target)) {
            double distSq = distanceToSqr(target);
            if (distSq >= 12.0 && distSq <= 81.0) {
                Vec3 dir = target.position().subtract(position());
                Vec3 horiz = new Vec3(dir.x, 0, dir.z).normalize().scale(0.85);
                setDeltaMovement(horiz.x, 0.44, horiz.z);
                playSound(SoundEvents.SILVERFISH_AMBIENT, 1.0f, 0.55f);
                if (level() instanceof ServerLevel server) {
                    server.sendParticles(ParticleTypes.WITCH, getX(), getY() + 0.35, getZ(), 10, 0.3, 0.2, 0.3, 0.05);
                }
                pounceCooldown = 75 + random.nextInt(30);
            } else {
                pounceCooldown = 20;
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        boolean hit = super.doHurtTarget(serverLevel, target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 55, 0), this);
            if (level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.SQUID_INK, living.getX(), living.getY() + 0.8, living.getZ(),
                        8, 0.3, 0.3, 0.3, 0.04);
            }
        }
        return hit;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.DEEPSLATE_BRICKS_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.65f + (random.nextFloat() - 0.5f) * 0.15f;
    }
}
