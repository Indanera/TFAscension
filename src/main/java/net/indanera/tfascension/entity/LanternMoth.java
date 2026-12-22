package net.indanera.tfascension.entity;

import java.util.EnumSet;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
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
import net.minecraft.world.phys.Vec3;
import twilightforest.init.TFItems;

public class LanternMoth extends Animal implements FlyingAnimal {
    private static final EntityDataAccessor<Boolean> HAS_NECTAR =
            SynchedEntityData.defineId(LanternMoth.class, EntityDataSerializers.BOOLEAN);
    private static final int NECTAR_RECHARGE_TICKS = 20 * 60;

    private int nectarCooldown;

    public LanternMoth(EntityType<? extends LanternMoth> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.FLYING_SPEED, 0.55)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    public static boolean checkMothSpawnRules(EntityType<LanternMoth> type, LevelAccessor level,
                                              EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        if (pos.getY() < SpawnRules.seaLevel(level) - 10) return false;
        BlockState below = level.getBlockState(pos.below());
        return below.isAir() || below.isSolid();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAS_NECTAR, true);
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
        goalSelector.addGoal(1, new BreedGoal(this, 1.15));
        goalSelector.addGoal(2, new TemptGoal(this, 1.15, this::isFood, false));
        goalSelector.addGoal(3, new FollowParentGoal(this, 1.05));
        goalSelector.addGoal(4, new FlutterGoal(this));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0f));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Nullable
    private Vec3 findFlutterSpot() {
        RandomSource r = getRandom();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int attempt = 0; attempt < 12; attempt++) {
            int x = Mth.floor(getX()) + r.nextInt(17) - 8;
            int z = Mth.floor(getZ()) + r.nextInt(17) - 8;
            int top = Mth.floor(getY()) + 5;
            int ground = Integer.MIN_VALUE;
            for (int y = top; y > top - 16; y--) {
                p.set(x, y, z);
                BlockState state = level().getBlockState(p);
                if (!state.getCollisionShape(level(), p).isEmpty() || !state.getFluidState().isEmpty()) {
                    ground = y;
                    break;
                }
            }
            if (ground == Integer.MIN_VALUE) {
                continue;
            }
            int target = ground + 2 + r.nextInt(4);
            boolean open = true;
            for (int y = ground + 1; y <= target + 1 && open; y++) {
                open = level().isEmptyBlock(p.set(x, y, z));
            }
            if (open) {
                return new Vec3(x + .5, target + .2, z + .5);
            }
        }
        return null;
    }

    private static final class FlutterGoal extends Goal {
        private final LanternMoth moth;

        FlutterGoal(LanternMoth moth) {
            this.moth = moth;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return moth.getNavigation().isDone() && moth.getRandom().nextInt(12) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return moth.getNavigation().isInProgress();
        }

        @Override
        public void start() {
            Vec3 spot = moth.findFlutterSpot();
            if (spot != null) {
                moth.getNavigation().moveTo(spot.x, spot.y, spot.z, 0.95);
            }
        }
    }

    public boolean hasNectar() {
        return entityData.get(HAS_NECTAR);
    }

    public void setHasNectar(boolean ready) {
        entityData.set(HAS_NECTAR, ready);
    }

    @Override
    public boolean isFlying() {
        return !this.onGround();
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.SWEET_BERRIES)
                || stack.is(Items.GLOW_BERRIES)
                || stack.is(TFItems.TORCHBERRIES.get());
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide()) {
            if (nectarCooldown > 0) {
                nectarCooldown--;
                if (nectarCooldown == 0) {
                    setHasNectar(true);
                }
            }
            if (onGround() && random.nextInt(30) == 0) {
                setDeltaMovement(getDeltaMovement().add(0.0, 0.22, 0.0));
            }
            Vec3 dm = getDeltaMovement();
            if (dm.y < -0.18) {
                setDeltaMovement(dm.x, -0.18, dm.z);
            }
        } else if (random.nextInt(hasNectar() ? 5 : 14) == 0) {
            double ox = (random.nextDouble() - 0.5) * 0.45;
            double oy = random.nextDouble() * 0.35;
            double oz = (random.nextDouble() - 0.5) * 0.45;
            level().addParticle(hasNectar() ? ParticleTypes.END_ROD : ParticleTypes.GLOW,
                    getX() + ox, getY() + 0.15 + oy, getZ() + oz, 0.0, -0.01, 0.0);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isBaby() && hasNectar() && (isFood(stack) || stack.is(Items.GLASS_BOTTLE))) {
            if (!level().isClientSide()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ItemStack gift = new ItemStack(ModItems.GLIMMER_NECTAR.get());
                if (!player.getInventory().add(gift)) {
                    player.drop(gift, false);
                }
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 15, 0, true, false));
                setHasNectar(false);
                nectarCooldown = NECTAR_RECHARGE_TICKS;
                heal(4.0f);
                playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.85f, 1.45f);
                if (level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.3, getZ(), 14, 0.35, 0.25, 0.35, 0.05);
                    sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.35, getZ(), 6, 0.3, 0.2, 0.3, 0.02);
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
        LanternMoth baby = ModEntities.LANTERN_MOTH.get().create(level, EntitySpawnReason.TRIGGERED);
        if (baby != null) {
            baby.setHasNectar(false);
            baby.nectarCooldown = NECTAR_RECHARGE_TICKS;
        }
        return baby;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("HasNectar", hasNectar());
        tag.putInt("NectarCooldown", nectarCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        if (tag.keySet().contains("HasNectar")) {
            setHasNectar(tag.getBooleanOr("HasNectar", false));
        }
        nectarCooldown = tag.getIntOr("NectarCooldown", 0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BAT_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.35f;
    }

    @Override
    public float getVoicePitch() {
        return Mth.lerp(random.nextFloat(), 1.55f, 1.95f);
    }
}
