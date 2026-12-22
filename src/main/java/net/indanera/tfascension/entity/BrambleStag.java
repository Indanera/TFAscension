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
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import twilightforest.init.TFBlocks;

public class BrambleStag extends Animal {
    private static final EntityDataAccessor<Boolean> HAS_BLOOMS =
            SynchedEntityData.defineId(BrambleStag.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CHARGE_ANIM =
            SynchedEntityData.defineId(BrambleStag.class, EntityDataSerializers.INT);
    private static final int REGROW_TICKS = 20 * 100;

    private int regrowTimer;

    public BrambleStag(EntityType<? extends BrambleStag> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 7.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45);
    }

    public static boolean checkStagSpawnRules(EntityType<BrambleStag> type, LevelAccessor level,
                                              EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        boolean ground = below.is(BlockTags.ANIMALS_SPAWNABLE_ON)
                || below.is(BlockTags.DIRT)
                || below.is(TFBlocks.DEADROCK.get())
                || below.is(TFBlocks.CRACKED_DEADROCK.get())
                || below.is(TFBlocks.WEATHERED_DEADROCK.get())
                || below.is(TFBlocks.WISPY_CLOUD.get());
        if (!ground) {
            return false;
        }
        if (reason == EntitySpawnReason.NATURAL && level instanceof ServerLevel server
                && server.structureManager().getStructureWithPieceAt(pos, structure -> true).isValid()) {
            return false;
        }
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAS_BLOOMS, true);
        builder.define(CHARGE_ANIM, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.35, false));
        goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        goalSelector.addGoal(3, new TemptGoal(this, 1.1, this::isFood, false));
        goalSelector.addGoal(4, new FollowParentGoal(this, 1.05));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 9.0f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    public boolean hasBlooms() {
        return entityData.get(HAS_BLOOMS);
    }

    public void setHasBlooms(boolean blooming) {
        entityData.set(HAS_BLOOMS, blooming);
    }

    public float chargeProgress() {
        return entityData.get(CHARGE_ANIM) / 14.0f;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.WHEAT)
                || stack.is(Items.APPLE)
                || stack.is(Items.SWEET_BERRIES)
                || stack.is(ModItems.THORNBERRY.get());
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide()) {
            int ca = entityData.get(CHARGE_ANIM);
            if (ca > 0) {
                entityData.set(CHARGE_ANIM, ca - 1);
            }
            if (!hasBlooms() && !isBaby()) {
                if (regrowTimer > 0) {
                    regrowTimer--;
                } else {
                    setHasBlooms(true);
                    if (level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.CHERRY_LEAVES, getX(), getY() + 1.8, getZ(), 10, 0.4, 0.3, 0.4, 0.03);
                    }
                }
            }
        } else if (hasBlooms() && !isBaby() && random.nextInt(16) == 0) {
            level().addParticle(ParticleTypes.CHERRY_LEAVES,
                    getX() + (random.nextDouble() - 0.5) * 0.9,
                    getY() + 1.65 + random.nextDouble() * 0.45,
                    getZ() + (random.nextDouble() - 0.5) * 0.9,
                    0.0, -0.015, 0.0);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        entityData.set(CHARGE_ANIM, 14);
        boolean hit = super.doHurtTarget(serverLevel, target);
        if (hit && target instanceof LivingEntity living) {
            Vec3 push = living.position().subtract(position()).normalize().scale(0.65);
            living.push(push.x, 0.32, push.z);
            playSound(SoundEvents.GOAT_RAM_IMPACT, 0.95f, 0.85f);
        }
        return hit;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel serverLevel, DamageSource source) {
        if (source.is(DamageTypes.SWEET_BERRY_BUSH)
                || source.is(DamageTypes.CACTUS)
                || source.is(DamageTypes.THORNS)) {
            return true;
        }
        return super.isInvulnerableTo(serverLevel, source);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isBaby() && hasBlooms() && stack.is(Items.SHEARS)) {
            if (!level().isClientSide()) {
                stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                int count = 2 + random.nextInt(2);
                ItemStack berries = new ItemStack(ModItems.THORNBERRY.get(), count);
                if (!player.getInventory().add(berries)) {
                    player.drop(berries, false);
                }
                setHasBlooms(false);
                regrowTimer = REGROW_TICKS;
                playSound(SoundEvents.SHEEP_SHEAR, 0.95f, 1.0f);
                if (level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.CHERRY_LEAVES, getX(), getY() + 1.85, getZ(), 14, 0.45, 0.3, 0.45, 0.05);
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (!isBaby() && !hasBlooms() && isFood(stack)) {
            if (!level().isClientSide()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                heal(6.0f);
                regrowTimer = Math.max(0, regrowTimer - REGROW_TICKS / 2);
                if (regrowTimer == 0) {
                    setHasBlooms(true);
                }
                playSound(SoundEvents.HORSE_EAT, 0.85f, 1.15f);
                if (level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.5, getZ(), 8, 0.35, 0.25, 0.35, 0.03);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        BrambleStag baby = ModEntities.BRAMBLE_STAG.get().create(level, EntitySpawnReason.TRIGGERED);
        if (baby != null) {
            baby.setHasBlooms(false);
            baby.regrowTimer = REGROW_TICKS;
        }
        return baby;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("HasBlooms", hasBlooms());
        tag.putInt("RegrowTimer", regrowTimer);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        if (tag.keySet().contains("HasBlooms")) {
            setHasBlooms(tag.getBooleanOr("HasBlooms", false));
        }
        regrowTimer = tag.getIntOr("RegrowTimer", 0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.GOAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GOAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GOAT_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.GOAT_STEP, 0.22f, 0.85f);
    }
}
