package net.indanera.tfascension.entity;

import javax.annotation.Nullable;
import net.indanera.tfascension.castle.SpawnRules;
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class GlacierOwl extends Animal implements FlyingAnimal {
    private static final EntityDataAccessor<Boolean> HAS_GIFT =
            SynchedEntityData.defineId(GlacierOwl.class, EntityDataSerializers.BOOLEAN);
    private static final int GIFT_COOLDOWN_TICKS = 20 * 75;

    private int giftTimer;
    private float wingOpen;
    private float prevWingOpen;

    public GlacierOwl(EntityType<? extends GlacierOwl> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 18, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.FLYING_SPEED, 0.58)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 5.0);
    }

    public static boolean checkOwlSpawnRules(EntityType<GlacierOwl> type, LevelAccessor level,
                                             EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        if (pos.getY() < SpawnRules.seaLevel(level) - 6) return false;
        BlockState below = level.getBlockState(pos.below());
        return below.isAir() || below.isSolid();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAS_GIFT, true);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        var nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        nav.getNodeEvaluator().setCanPassDoors(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25, false));
        goalSelector.addGoal(2, new BreedGoal(this, 1.1));
        goalSelector.addGoal(3, new TemptGoal(this, 1.15, this::isFood, false));
        goalSelector.addGoal(4, new FollowParentGoal(this, 1.05));
        goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 0.95));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    public boolean hasGift() {
        return entityData.get(HAS_GIFT);
    }

    public void setHasGift(boolean ready) {
        entityData.set(HAS_GIFT, ready);
    }

    @Override
    public boolean isFlying() {
        if (this.onGround()) {
            return false;
        }
        if (this.level().isClientSide() && Math.abs(this.getY() - this.yo) < 0.02) {
            BlockPos below = BlockPos.containing(this.getX(), this.getY() - 0.08, this.getZ());
            if (!this.level().getBlockState(below).getCollisionShape(this.level(), below).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public float wingSpread(float partial) {
        return Mth.lerp(partial, prevWingOpen, wingOpen);
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD)
                || stack.is(Items.SALMON)
                || stack.is(Items.SWEET_BERRIES)
                || stack.is(ModItems.FROSTBERRY.get());
    }

    @Override
    public void tick() {
        super.tick();
        prevWingOpen = wingOpen;
        float target = isFlying() ? 1.0f : 0.0f;
        wingOpen += (target - wingOpen) * 0.25f;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide()) {
            if (giftTimer > 0) {
                giftTimer--;
                if (giftTimer == 0) {
                    setHasGift(true);
                }
            }
            if (!onGround() && getDeltaMovement().y < -0.15) {
                setDeltaMovement(getDeltaMovement().multiply(1.0, 0.65, 1.0));
            }
        } else if (random.nextInt(isFlying() ? 8 : 22) == 0) {
            level().addParticle(ParticleTypes.SNOWFLAKE,
                    getX() + (random.nextDouble() - 0.5) * 0.7,
                    getY() + 0.4 + random.nextDouble() * 0.35,
                    getZ() + (random.nextDouble() - 0.5) * 0.7,
                    0.0, -0.02, 0.0);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        boolean hit = super.doHurtTarget(serverLevel, target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20 * 4, 1));
        }
        return hit;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isBaby() && hasGift() && (stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.SWEET_BERRIES))) {
            if (!level().isClientSide()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ItemStack gift = new ItemStack(ModItems.FROSTBERRY.get(), 1 + random.nextInt(2));
                if (!player.getInventory().add(gift)) {
                    player.drop(gift, false);
                }
                setHasGift(false);
                giftTimer = GIFT_COOLDOWN_TICKS;
                heal(5.0f);
                playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.9f, 1.25f);
                if (level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 0.5, getZ(), 14, 0.4, 0.3, 0.4, 0.04);
                    sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.6, getZ(), 6, 0.3, 0.25, 0.3, 0.02);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        GlacierOwl baby = ModEntities.GLACIER_OWL.get().create(level, EntitySpawnReason.TRIGGERED);
        if (baby != null) {
            baby.setHasGift(false);
            baby.giftTimer = GIFT_COOLDOWN_TICKS;
        }
        return baby;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("HasGift", hasGift());
        tag.putInt("GiftTimer", giftTimer);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        if (tag.keySet().contains("HasGift")) {
            setHasGift(tag.getBooleanOr("HasGift", false));
        }
        giftTimer = tag.getIntOr("GiftTimer", 0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PARROT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PARROT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PARROT_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.52f + random.nextFloat() * 0.14f;
    }
}
