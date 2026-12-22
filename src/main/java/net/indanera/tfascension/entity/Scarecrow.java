package net.indanera.tfascension.entity;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class Scarecrow extends Monster {
    private static final EntityDataAccessor<Boolean> DORMANT = SynchedEntityData.defineId(Scarecrow.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> WATCHED = SynchedEntityData.defineId(Scarecrow.class, EntityDataSerializers.BOOLEAN);
    private static final byte EVENT_SWING = 4;
    private static final double WAKE_RANGE = 4.5;
    private static final int STARE_LIMIT = 70;
    private static final double WATCH_RANGE = 32;

    @Nullable
    private BlockPos post;
    private float postYaw;
    private int stareTicks, idleTicks, swingTicks, prevSwingTicks, lungeTicks;

    public Scarecrow(EntityType<? extends Scarecrow> type, Level level) {
        super(type, level);
        xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 32)
                .add(Attributes.ARMOR, 2)
                .add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.MOVEMENT_SPEED, .34)
                .add(Attributes.FOLLOW_RANGE, 24)
                .add(Attributes.KNOCKBACK_RESISTANCE, .4);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FrozenGoal());
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(5, new ReturnToPostGoal());
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (p, lvl) -> !isDormant()));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DORMANT, true);
        builder.define(WATCHED, false);
    }

    public void setPost(BlockPos pos, float yaw) {
        post = pos.immutable();
        postYaw = yaw;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
        setPersistenceRequired();
    }

    public boolean isDormant() {
        return entityData.get(DORMANT);
    }

    public boolean isWatched() {
        return entityData.get(WATCHED);
    }

    public float swing(float partial) {
        return Mth.lerp(partial, prevSwingTicks, swingTicks) / 10f;
    }

    private void wake() {
        if (isDormant()) {
            entityData.set(DORMANT, false);
            idleTicks = 0;
            playSound(ModSounds.SCARECROW_SHRIEK.get(), 1f, .8f + random.nextFloat() * .2f);
            if (level() instanceof ServerLevel server) {
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()),
                        getX(), getY() + 1.2, getZ(), 20, .3, .6, .3, .1);
            }
        }
    }

    private void sleep() {
        entityData.set(DORMANT, true);
        entityData.set(WATCHED, false);
        setTarget(null);
        getNavigation().stop();
        if (post != null) {
            snapTo(post.getX() + .5, post.getY(), post.getZ() + .5, postYaw, 0);
            yBodyRot = postYaw;
            yHeadRot = postYaw;
        }
    }

    @Override
    public void tick() {
        super.tick();
        prevSwingTicks = swingTicks;
        if (swingTicks > 0) {
            swingTicks--;
        }
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (isDormant()) {
            setDeltaMovement(0, getDeltaMovement().y, 0);
            if (tickCount % 5 == 0) {
                Player near = level().getNearestPlayer(getX(), getY(), getZ(), WAKE_RANGE,
                        p -> p instanceof Player pl && !pl.isCreative() && !pl.isSpectator());
                if (near != null) {
                    wake();
                    setTarget(near);
                }
            }
            return;
        }
        LivingEntity target = getTarget();
        if (lungeTicks > 0) {
            lungeTicks--;
            if (target != null && distanceToSqr(target) < 2.2 * 2.2) {
                lungeTicks = 0;
                strike(serverLevel, target);
            }
        }
        Player watcher = null;
        if (target instanceof Player player && isLookedAtBy(player)) {
            watcher = player;
        } else {
            for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(WATCH_RANGE), this::isLookedAtBy)) {
                watcher = player;
                break;
            }
        }
        boolean watched = watcher != null;
        entityData.set(WATCHED, watched);
        if (watched) {
            if (++stareTicks >= STARE_LIMIT) {
                stareTicks = 0;
                playSound(ModSounds.SCARECROW_SHRIEK.get(), 1.2f, 1.1f);
                setTarget(watcher);
                target = watcher;
                Vec3 leap = target.position().subtract(position()).normalize();
                setDeltaMovement(leap.x * .9, .38, leap.z * .9);
                needsSync = true;
                lungeTicks = 14;
            } else if (stareTicks % 30 == 1) {
                playSound(ModSounds.SCARECROW_CREAK.get(), .8f, .7f + random.nextFloat() * .3f);
            }
        } else {
            stareTicks = Math.max(0, stareTicks - 2);
        }
        if (target == null || !target.isAlive()) {
            if (++idleTicks > 200 && post != null && blockPosition().closerThan(post, 1.5)) {
                sleep();
            }
        } else {
            idleTicks = 0;
        }
    }

    private boolean isLookedAtBy(Player player) {
        if (player.isSpectator() || player.isCreative() || player.hasEffect(MobEffects.BLINDNESS) || player.hasEffect(MobEffects.DARKNESS)) {
            return false;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 toMe = new Vec3(getX(), getY(.6), getZ()).subtract(eye);
        double dist = toMe.length();
        if (dist > 32 || dist < 1.0E-3) {
            return false;
        }
        if (player.getViewVector(1).dot(toMe.scale(1 / dist)) < .76) {
            return false;
        }
        return level().clip(new ClipContext(eye, getEyePosition(), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player))
                .getType() == HitResult.Type.MISS;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FIRE)) {
            amount *= 2;
        }
        boolean hurt = super.hurtServer(serverLevel, source, amount);
        if (hurt && !level().isClientSide()) {
            wake();
        }
        return hurt;
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        return !isWatched() && strike(serverLevel, target);
    }

    private boolean strike(ServerLevel serverLevel, Entity target) {
        level().broadcastEntityEvent(this, EVENT_SWING);
        boolean hit = super.doHurtTarget(serverLevel, target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 20 * 8, 1), this);
        }
        return hit;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_SWING) {
            swingTicks = 10;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return post == null && super.removeWhenFarAway(distance);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Dormant", isDormant());
        if (post != null) {
            tag.store("Post", BlockPos.CODEC, post);
            tag.putFloat("PostYaw", postYaw);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(DORMANT, !tag.keySet().contains("Dormant") || tag.getBooleanOr("Dormant", false));
        post = tag.read("Post", BlockPos.CODEC).orElse(null);
        postYaw = tag.getFloatOr("PostYaw", 0f);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isDormant() ? null : ModSounds.SCARECROW_CREAK.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SCARECROW_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SCARECROW_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.GRASS_STEP, .4f, .6f);
    }

    private final class FrozenGoal extends Goal {
        FrozenGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return isDormant() || isWatched() && lungeTicks <= 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            getNavigation().stop();
            setDeltaMovement(0, getDeltaMovement().y, 0);
            setYRot(yRotO);
            yHeadRot = yHeadRotO;
            yBodyRot = yBodyRotO;
        }
    }

    private final class ReturnToPostGoal extends Goal {
        ReturnToPostGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return post != null && !isDormant() && getTarget() == null && idleTicks > 60 && !blockPosition().closerThan(post, 1.5);
        }

        @Override
        public void tick() {
            if (post != null && getNavigation().isDone()) {
                getNavigation().moveTo(post.getX() + .5, post.getY(), post.getZ() + .5, .8);
            }
        }
    }
}
