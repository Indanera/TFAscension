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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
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
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class SporebackHedgehog extends Animal {
    private static final EntityDataAccessor<Boolean> HAS_MORELS =
            SynchedEntityData.defineId(SporebackHedgehog.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CURL_TICKS =
            SynchedEntityData.defineId(SporebackHedgehog.class, EntityDataSerializers.INT);

    private static final int MOREL_REGROW_TICKS = 20 * 120;
    private static final int CURL_DURATION = 90;
    private static final byte EVENT_SNIFF = 10;

    private int regrowTimer;
    private int sniffCooldown = 60;
    private float curlAnim, prevCurlAnim;
    private int sniffTicks, prevSniffTicks;

    public SporebackHedgehog(EntityType<? extends SporebackHedgehog> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35);
    }

    public static boolean checkHedgehogSpawnRules(EntityType<SporebackHedgehog> type, LevelAccessor level,
                                                  EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        return below.is(BlockTags.ANIMALS_SPAWNABLE_ON)
                || below.is(Blocks.MOSS_BLOCK)
                || below.is(Blocks.PODZOL)
                || below.is(Blocks.MYCELIUM)
                || below.is(Blocks.MUD);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAS_MORELS, true);
        builder.define(CURL_TICKS, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new BreedGoal(this, 1.0));
        goalSelector.addGoal(2, new TemptGoal(this, 1.15, this::isFood, false));
        goalSelector.addGoal(3, new FollowParentGoal(this, 1.05));
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.92));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 7.0f));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    public boolean hasMorels() {
        return entityData.get(HAS_MORELS);
    }

    public void setHasMorels(boolean grown) {
        entityData.set(HAS_MORELS, grown);
        if (!grown && regrowTimer <= 0) {
            regrowTimer = MOREL_REGROW_TICKS;
        }
    }

    public boolean isCurled() {
        return entityData.get(CURL_TICKS) > 0;
    }

    public void setCurledTicks(int ticks) {
        entityData.set(CURL_TICKS, Math.max(0, ticks));
    }

    public float curlProgress(float partial) {
        return Mth.lerp(partial, prevCurlAnim, curlAnim);
    }

    public float sniffProgress(float partial) {
        float t = Mth.lerp(partial, prevSniffTicks, sniffTicks) / 28.0f;
        return Mth.clamp(Mth.sin(t * Mth.PI), 0f, 1f);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_SNIFF) {
            sniffTicks = 28;
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.BROWN_MUSHROOM)
                || stack.is(Items.RED_MUSHROOM)
                || stack.is(Items.GLOW_BERRIES)
                || stack.is(ModItems.TWILIGHT_MOREL.get());
    }

    @Override
    public void tick() {
        super.tick();
        prevCurlAnim = curlAnim;
        float target = isCurled() ? 1.0f : 0.0f;
        curlAnim += (target - curlAnim) * 0.28f;

        prevSniffTicks = sniffTicks;
        if (sniffTicks > 0) {
            sniffTicks--;
            if (isCurled()) {
                sniffTicks = 0;
            }
        }
    }

    @Override
    public void aiStep() {
        if (isCurled()) {
            getNavigation().stop();
            setDeltaMovement(getDeltaMovement().multiply(0.35, 1.0, 0.35));
        }
        super.aiStep();
        if (!level().isClientSide()) {
            int ct = entityData.get(CURL_TICKS);
            if (ct > 0) {
                entityData.set(CURL_TICKS, ct - 1);
                if (ct == 1) {
                    playSound(SoundEvents.ARMADILLO_UNROLL_FINISH, 0.7f, 1.25f);
                }
            } else if (onGround() && getDeltaMovement().horizontalDistanceSqr() < 0.002) {
                if (sniffCooldown > 0) {
                    sniffCooldown--;
                } else {
                    sniffCooldown = 110 + random.nextInt(140);
                    level().broadcastEntityEvent(this, EVENT_SNIFF);
                    playSound(SoundEvents.FOX_SNIFF, 0.45f, 1.35f + random.nextFloat() * 0.2f);
                }
            }

            if (!hasMorels() && !isBaby()) {
                if (regrowTimer > 0) {
                    regrowTimer--;
                } else {
                    setHasMorels(true);
                    if (level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.GLOW, getX(), getY() + 0.52, getZ(), 10, 0.3, 0.15, 0.3, 0.02);
                    }
                }
            }
        } else if (hasMorels() && !isBaby() && random.nextInt(15) == 0) {
            level().addParticle(ParticleTypes.GLOW,
                    getX() + (random.nextDouble() - 0.5) * 0.5,
                    getY() + 0.48 + random.nextDouble() * 0.18,
                    getZ() + (random.nextDouble() - 0.5) * 0.5,
                    0.0, 0.014, 0.0);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        boolean alreadyCurled = isCurled();
        if (alreadyCurled && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            amount *= 0.30f;
            if (!level().isClientSide()) {
                playSound(SoundEvents.ARMADILLO_HURT_REDUCED, 0.85f, 1.1f);
                if (source.getDirectEntity() instanceof LivingEntity attacker && attacker != this) {
                    attacker.hurtOrSimulate(damageSources().thorns(this), 2.0f);
                    Vec3 push = attacker.position().subtract(position()).multiply(1, 0, 1);
                    if (push.lengthSqr() > 1.0E-4) {
                        push = push.normalize().scale(0.28);
                        attacker.push(push.x, 0.12, push.z);
                    }
                    playSound(SoundEvents.THORNS_HIT, 0.75f, 1.25f);
                }
            }
        }
        boolean hit = super.hurtServer(serverLevel, source, amount);
        if (hit && !level().isClientSide() && source.getEntity() != null) {
            if (!alreadyCurled) {
                playSound(SoundEvents.ARMADILLO_ROLL, 0.8f, 1.2f);
            }
            entityData.set(CURL_TICKS, CURL_DURATION);
            if (level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 0.45, getZ(), 6, 0.25, 0.2, 0.25, 0.02);
            }
        }
        return hit;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isBaby() && hasMorels() && (stack.is(Items.SHEARS) || stack.isEmpty())) {
            if (!level().isClientSide()) {
                boolean shears = stack.is(Items.SHEARS);
                int count = shears ? 2 : (1 + random.nextInt(2));
                if (shears) {
                    stack.hurtAndBreak(1, player, equipmentSlot(hand));
                }
                ItemStack harvest = new ItemStack(ModItems.TWILIGHT_MOREL.get(), count);
                if (!player.getInventory().add(harvest)) {
                    player.drop(harvest, false);
                }
                setHasMorels(false);
                regrowTimer = MOREL_REGROW_TICKS;
                playSound(shears ? SoundEvents.SHEEP_SHEAR : SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 0.9f, 1.1f);
                if (level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.GLOW, getX(), getY() + 0.52, getZ(), 12, 0.3, 0.15, 0.3, 0.04);
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (!isBaby() && !hasMorels() && isFood(stack)) {
            if (!level().isClientSide()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                heal(4.0f);
                regrowTimer = Math.max(0, regrowTimer - MOREL_REGROW_TICKS / 2);
                if (regrowTimer == 0) {
                    setHasMorels(true);
                }
                playSound(SoundEvents.FOX_SNIFF, 0.85f, 1.35f);
                if (level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.5, getZ(), 8, 0.3, 0.2, 0.3, 0.03);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    private static EquipmentSlot equipmentSlot(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        SporebackHedgehog baby = ModEntities.SPOREBACK_HEDGEHOG.get().create(level, EntitySpawnReason.TRIGGERED);
        if (baby != null) {
            baby.setHasMorels(false);
            baby.regrowTimer = MOREL_REGROW_TICKS;
        }
        return baby;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("HasMorels", hasMorels());
        tag.putInt("RegrowTimer", regrowTimer);
        tag.putInt("CurlTicks", entityData.get(CURL_TICKS));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        if (tag.keySet().contains("HasMorels")) {
            setHasMorels(tag.getBooleanOr("HasMorels", false));
        }
        regrowTimer = tag.getIntOr("RegrowTimer", 0);
        entityData.set(CURL_TICKS, tag.getIntOr("CurlTicks", 0));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ARMADILLO_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ARMADILLO_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ARMADILLO_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.ARMADILLO_STEP, 0.16f, 1.25f);
    }

    @Override
    public float getVoicePitch() {
        return isBaby() ? 1.55f + random.nextFloat() * 0.2f : 1.18f + random.nextFloat() * 0.2f;
    }
}
