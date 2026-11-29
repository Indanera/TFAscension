package net.indanera.tfascension.entity;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class RuneSentinel extends Monster {
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(RuneSentinel.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STUN = SynchedEntityData.defineId(RuneSentinel.class, EntityDataSerializers.INT);
    public static final int SWING_TICKS = 12;
    public static final int SLAM_TICKS = 18;
    private static final int STUN_AFTER_SLAM = 50;
    private static final int STUN_FROM_AXE = 70;
    private static final double SHIELD_ARC = .3;
    private static final byte EVENT_SWING = 4;
    private static final byte EVENT_SLAM = 101;
    private static final byte EVENT_BLOCK = 102;

    private int swingTicks, swingLength = SWING_TICKS;
    private int swings;

    public RuneSentinel(EntityType<? extends RuneSentinel> type, Level level) {
        super(type, level);
        this.xpReward = 15;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 50)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.ATTACK_DAMAGE, 9)
                .add(Attributes.ATTACK_KNOCKBACK, .8)
                .add(Attributes.MOVEMENT_SPEED, .23)
                .add(Attributes.KNOCKBACK_RESISTANCE, .7)
                .add(Attributes.FOLLOW_RANGE, 24)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new StunnedGoal());
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, .8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, RuneSentinel.class).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, RuneColor.VIOLET.ordinal());
        builder.define(STUN, 0);
    }

    public RuneColor runeColor() {
        return RuneColor.byId(entityData.get(VARIANT));
    }

    public void setRuneColor(RuneColor color) {
        entityData.set(VARIANT, color.ordinal());
    }

    public boolean isStunned() {
        return entityData.get(STUN) > 0;
    }

    private void stun(int ticks) {
        entityData.set(STUN, Math.max(ticks, entityData.get(STUN)));
    }

    public float swingProgress(float partial) {
        return swingTicks <= 0 ? 0 : Mth.clamp((swingTicks - partial) / swingLength, 0, 1);
    }

    public boolean isSlamming() {
        return swingLength == SLAM_TICKS && swingTicks > 0;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData data) {
        setRuneColor(RuneColor.random(level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    @Override
    public void tick() {
        super.tick();
        if (swingTicks > 0) {
            swingTicks--;
        }
        if (!level().isClientSide()) {
            int stun = entityData.get(STUN);
            if (stun > 0) {
                entityData.set(STUN, stun - 1);
            }
        } else if (isStunned() && tickCount % 4 == 0) {
            double a = tickCount * .5;
            level().addParticle(ParticleTypes.CRIT, getX() + Math.cos(a) * .5, getY() + getBbHeight() + .2, getZ() + Math.sin(a) * .5, 0, .05, 0);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        if (++swings % 3 == 0) {
            slam();
            return true;
        }
        level().broadcastEntityEvent(this, EVENT_SWING);
        return super.doHurtTarget(serverLevel, target);
    }

    private void slam() {
        level().broadcastEntityEvent(this, EVENT_SLAM);
        playSound(ModSounds.RUNE_SENTINEL_SLAM.get(), 1.4f, .8f + random.nextFloat() * .2f);
        float damage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * .8f;
        DamageSource source = damageSources().mobAttack(this);
        for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(3, 1, 3),
                e -> e != this && !CastleAlliance.isMember(e) && e.isAlive())) {
            if (victim.hurtOrSimulate(source, damage)) {
                Vec3 push = victim.position().subtract(position()).multiply(1, 0, 1).normalize().scale(.6);
                victim.push(push.x, .5, push.z);
                victim.hurtMarked = true;
            }
        }
        stun(STUN_AFTER_SLAM);
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EVENT_SWING -> {
                swingLength = SWING_TICKS;
                swingTicks = SWING_TICKS;
            }
            case EVENT_SLAM -> {
                swingLength = SLAM_TICKS;
                swingTicks = SLAM_TICKS;
                for (int i = 0; i < 24; i++) {
                    double a = i * Math.PI / 12;
                    level().addParticle(ParticleTypes.POOF, getX() + Math.cos(a) * 1.5, getY() + .1, getZ() + Math.sin(a) * 1.5,
                            Math.cos(a) * .15, .02, Math.sin(a) * .15);
                }
            }
            case EVENT_BLOCK -> {
                Vec3 front = Vec3.directionFromRotation(0, yBodyRot).scale(.9);
                for (int i = 0; i < 6; i++) {
                    level().addParticle(ParticleTypes.ENCHANTED_HIT, getX() + front.x, getY() + 1.4 + random.nextGaussian() * .3,
                            getZ() + front.z, front.x * .2, .05, front.z * .2);
                }
            }
            default -> super.handleEntityEvent(id);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (level().isClientSide() || isInvulnerableTo(serverLevel, source)) {
            return super.hurtServer(serverLevel, source, amount);
        }
        if (!isStunned() && shieldFaces(source)) {
            Entity attacker = source.getEntity();
            boolean melee = attacker != null && attacker == source.getDirectEntity();
            if (melee && attacker instanceof LivingEntity living && living.getMainHandItem().getItem() instanceof AxeItem) {
                playSound(ModSounds.RUNE_SENTINEL_STUN.get(), 1.2f, 1f);
                stun(STUN_FROM_AXE);
                return super.hurtServer(serverLevel, source, amount * .5f);
            }
            playSound(ModSounds.RUNE_SENTINEL_BLOCK.get(), 1f, .8f + random.nextFloat() * .4f);
            level().broadcastEntityEvent(this, EVENT_BLOCK);
            if (melee && attacker instanceof LivingEntity living) {
                living.knockback(.5, getX() - living.getX(), getZ() - living.getZ());
            }
            return false;
        }
        return super.hurtServer(serverLevel, source, isStunned() ? amount * 1.5f : amount);
    }

    private boolean shieldFaces(DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_SHIELD) || source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            return false;
        }
        Vec3 from = source.getSourcePosition();
        if (from == null) {
            return false;
        }
        Vec3 toSource = from.subtract(position()).multiply(1, 0, 1);
        if (toSource.lengthSqr() < 1.0E-4) {
            return false;
        }
        Vec3 facing = Vec3.directionFromRotation(0, yBodyRot);
        return toSource.normalize().dot(facing) > SHIELD_ARC;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Rune", runeColor().name().toLowerCase());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        for (RuneColor color : RuneColor.values()) {
            if (color.name().equalsIgnoreCase(tag.getStringOr("Rune", ""))) {
                setRuneColor(color);
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.RUNE_SENTINEL_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.RUNE_SENTINEL_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.RUNE_SENTINEL_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(ModSounds.RUNE_SENTINEL_STEP.get(), .6f, 1f);
    }

    private final class StunnedGoal extends Goal {
        StunnedGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return isStunned();
        }

        @Override
        public void start() {
            getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            getNavigation().stop();
        }
    }
}
