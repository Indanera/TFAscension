package net.indanera.tfascension.entity;

import javax.annotation.Nullable;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class CinderNewt extends Animal {
    private static final EntityDataAccessor<Boolean> CHARGED =
            SynchedEntityData.defineId(CinderNewt.class, EntityDataSerializers.BOOLEAN);
    private static final int RECHARGE_TICKS = 20 * 75;

    private int giftCooldown;

    public CinderNewt(EntityType<? extends CinderNewt> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 18.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    public static boolean checkNewtSpawnRules(EntityType<CinderNewt> type, LevelAccessor level,
                                              EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        return below.isSolid();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHARGED, true);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.35));
        goalSelector.addGoal(2, new BreedGoal(this, 1.05));
        goalSelector.addGoal(3, new TemptGoal(this, 1.15, this::isFood, false));
        goalSelector.addGoal(4, new FollowParentGoal(this, 1.05));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    public boolean isEmberCharged() {
        return entityData.get(CHARGED);
    }

    public void setEmberCharged(boolean ready) {
        entityData.set(CHARGED, ready);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COAL)
                || stack.is(Items.CHARCOAL)
                || stack.is(Items.MAGMA_CREAM)
                || stack.is(Items.BLAZE_POWDER)
                || stack.is(ModItems.CINDER_PEPPER.get());
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide()) {
            if (giftCooldown > 0) {
                giftCooldown--;
                if (giftCooldown == 0) {
                    setEmberCharged(true);
                }
            }
        } else if (random.nextInt(isEmberCharged() ? 9 : 22) == 0) {
            level().addParticle(isEmberCharged() ? ParticleTypes.FLAME : ParticleTypes.SMOKE,
                    getX() + (random.nextDouble() - 0.5) * 0.55,
                    getY() + 0.3 + random.nextDouble() * 0.15,
                    getZ() + (random.nextDouble() - 0.5) * 0.55,
                    0.0, 0.02, 0.0);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isBaby() && isEmberCharged() && (stack.is(Items.COAL) || stack.is(Items.CHARCOAL) || stack.is(Items.MAGMA_CREAM) || stack.is(Items.BLAZE_POWDER))) {
            if (!level().isClientSide()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ItemStack gift = new ItemStack(ModItems.CINDER_PEPPER.get(), 1 + random.nextInt(2));
                if (!player.getInventory().add(gift)) {
                    player.drop(gift, false);
                }
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 45, 0));
                setEmberCharged(false);
                giftCooldown = RECHARGE_TICKS;
                heal(5.0f);
                playSound(SoundEvents.FIRECHARGE_USE, 0.65f, 1.45f);
                if (level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.35, getZ(), 14, 0.35, 0.2, 0.35, 0.05);
                    sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.4, getZ(), 6, 0.3, 0.2, 0.3, 0.02);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        CinderNewt baby = ModEntities.CINDER_NEWT.get().create(level, EntitySpawnReason.TRIGGERED);
        if (baby != null) {
            baby.setEmberCharged(false);
            baby.giftCooldown = RECHARGE_TICKS;
        }
        return baby;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Charged", isEmberCharged());
        tag.putInt("GiftCooldown", giftCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        if (tag.keySet().contains("Charged")) {
            setEmberCharged(tag.getBooleanOr("Charged", false));
        }
        giftCooldown = tag.getIntOr("GiftCooldown", 0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AXOLOTL_IDLE_AIR;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.AXOLOTL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.AXOLOTL_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.78f + random.nextFloat() * 0.2f;
    }
}
