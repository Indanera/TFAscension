package net.indanera.tfascension.entity;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.castle.SpawnRules;
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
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
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public class CarrionCrow extends Animal implements FlyingAnimal {
    private static final EntityDataAccessor<Boolean> HAS_TRINKET =
            SynchedEntityData.defineId(CarrionCrow.class, EntityDataSerializers.BOOLEAN);
    public static final ResourceKey<LootTable> TRINKET_LOOT = ResourceKey.create(Registries.LOOT_TABLE, TFAscension.id("gameplay/crow_trinket"));
    private static final int TRINKET_COOLDOWN = 20 * 90;
    private static final double STARTLE_RANGE = 5.5;
    private static final byte EVENT_CAW = 10;

    private int trinketTimer;
    private int startleTicks;
    @Nullable
    private Vec3 startleFrom;

    private float wingOpen, prevWingOpen;
    private float flapPhase, prevFlapPhase;
    private float glideFactor, prevGlideFactor;
    private float flightRoll, prevFlightRoll;
    private float flightPitch, prevFlightPitch;
    private int cawTicks, prevCawTicks;
    private double lastTickX, lastTickY, lastTickZ;
    private boolean hasLastTickPos;

    public CarrionCrow(EntityType<? extends CarrionCrow> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 6.0)
                .add(Attributes.FLYING_SPEED, 0.7)
                .add(Attributes.MOVEMENT_SPEED, 0.22);
    }

    public static boolean checkCrowSpawnRules(EntityType<CarrionCrow> type, LevelAccessor level, EntitySpawnReason reason,
                                              BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        return pos.getY() >= SpawnRules.seaLevel(level) - 4 && (below.isSolid() || below.isAir());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAS_TRINKET, true);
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
        goalSelector.addGoal(1, new ScatterGoal());
        goalSelector.addGoal(2, new PanicGoal(this, 1.5));
        goalSelector.addGoal(3, new BreedGoal(this, 1.0));
        goalSelector.addGoal(4, new TemptGoal(this, 1.1, this::isFood, false));
        goalSelector.addGoal(5, new FollowParentGoal(this, 1.05));
        goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 0.9));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public boolean hasTrinket() {
        return entityData.get(HAS_TRINKET);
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

    public float flapPhase(float partial) {
        return Mth.lerp(partial, prevFlapPhase, flapPhase);
    }

    public float glideFactor(float partial) {
        return Mth.lerp(partial, prevGlideFactor, glideFactor);
    }

    public float flightRoll(float partial) {
        return Mth.lerp(partial, prevFlightRoll, flightRoll);
    }

    public float flightPitch(float partial) {
        return Mth.lerp(partial, prevFlightPitch, flightPitch);
    }

    public float cawProgress(float partial) {
        float t = Mth.lerp(partial, prevCawTicks, cawTicks) / 14.0f;
        return Mth.clamp(Mth.sin(t * Mth.PI), 0f, 1f);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_CAW) {
            cawTicks = 14;
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.ROTTEN_FLESH) || stack.is(Items.SPIDER_EYE);
    }

    private boolean isTrinketBait(ItemStack stack) {
        return isFood(stack) || stack.is(Items.BONE);
    }

    @Override
    public void tick() {
        super.tick();
        prevWingOpen = wingOpen;
        prevFlapPhase = flapPhase;
        prevGlideFactor = glideFactor;
        prevFlightRoll = flightRoll;
        prevFlightPitch = flightPitch;
        prevCawTicks = cawTicks;
        if (cawTicks > 0) {
            cawTicks--;
        }

        double dx = hasLastTickPos ? getX() - lastTickX : 0.0;
        double dy = hasLastTickPos ? getY() - lastTickY : 0.0;
        double dz = hasLastTickPos ? getZ() - lastTickZ : 0.0;
        lastTickX = getX();
        lastTickY = getY();
        lastTickZ = getZ();
        hasLastTickPos = true;

        float horizSpeed = (float) Math.hypot(dx, dz);
        float vertSpeed = (float) dy;
        if (!level().isClientSide()) {
            Vec3 vel = getDeltaMovement();
            horizSpeed = Math.max(horizSpeed, (float) vel.horizontalDistance());
            if (Math.abs(vel.y) > Math.abs(vertSpeed)) {
                vertSpeed = (float) vel.y;
            }
        }

        boolean airborne = isFlying();
        wingOpen += ((airborne ? 1f : 0f) - wingOpen) * 0.28f;

        float targetGlide = 0f;
        if (airborne && vertSpeed < 0.04f && horizSpeed > 0.08f) {
            float cycle = Mth.sin((tickCount + getId() * 13) * 0.085f);
            if (cycle > 0.42f) {
                targetGlide = 1.0f;
            }
        }
        glideFactor += (targetGlide - glideFactor) * 0.16f;

        float flapSpeed = airborne
                ? Mth.lerp(glideFactor, 0.78f + Mth.clamp(vertSpeed * 1.8f, -0.15f, 0.35f), 0.16f)
                : 0.12f;
        flapPhase += flapSpeed;

        float yawDelta = Mth.wrapDegrees(yBodyRot - yBodyRotO);
        float targetRoll = airborne ? Mth.clamp(yawDelta * 0.045f, -0.55f, 0.55f) : 0f;
        flightRoll += (targetRoll - flightRoll) * 0.22f;

        float targetPitch = airborne ? Mth.clamp(-vertSpeed * 1.45f, -0.45f, 0.45f) : 0f;
        flightPitch += (targetPitch - flightPitch) * 0.20f;
    }

    @Override
    public void playAmbientSound() {
        super.playAmbientSound();
        if (!level().isClientSide()) {
            level().broadcastEntityEvent(this, EVENT_CAW);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide()) {
            return;
        }
        if (trinketTimer > 0 && --trinketTimer == 0) {
            entityData.set(HAS_TRINKET, true);
        }
        if (startleTicks > 0) {
            startleTicks--;
        } else if (tickCount % 5 == 0 && !isBaby()) {
            Player threat = level().getNearestPlayer(this, STARTLE_RANGE);
            if (threat != null && !threat.isSpectator() && !threat.isCrouching()
                    && !isTrinketBait(threat.getMainHandItem()) && !isTrinketBait(threat.getOffhandItem())) {
                startle(threat.position(), true);
            }
        }
        if (!onGround() && getDeltaMovement().y < -0.18) {
            setDeltaMovement(getDeltaMovement().multiply(1, .7, 1));
        }
    }

    public void startle(Vec3 from, boolean alertFlock) {
        if (startleTicks > 0) {
            return;
        }
        startleTicks = 50 + random.nextInt(30);
        startleFrom = from;
        Vec3 away = position().subtract(from).multiply(1, 0, 1);
        away = away.lengthSqr() < 1.0E-4 ? new Vec3(random.nextGaussian(), 0, random.nextGaussian()) : away;
        away = away.normalize().scale(.35);
        setDeltaMovement(away.x, .55 + random.nextDouble() * .2, away.z);
        playSound(ModSounds.CROW_STARTLE.get(), 1.0f, getVoicePitch());
        level().broadcastEntityEvent(this, EVENT_CAW);
        if (alertFlock) {
            for (CarrionCrow crow : level().getEntitiesOfClass(CarrionCrow.class, getBoundingBox().inflate(10))) {
                if (crow != this) {
                    crow.startle(from, false);
                }
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(serverLevel, source, amount);
        if (hurt && !level().isClientSide() && source.getEntity() != null) {
            startle(source.getEntity().position(), true);
        }
        return hurt;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isBaby() && hasTrinket() && (stack.is(Items.BONE) || (isFood(stack) && (isInLove() || getAge() != 0 || !canFallInLove())))) {
            if (!level().isClientSide()) {
                stack.consume(1, player);
                giveTrinket(player);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    private void giveTrinket(Player player) {
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        LootTable table = server.getServer().reloadableRegistries().getLootTable(TRINKET_LOOT);
        LootParams params = new LootParams.Builder(server)
                .withParameter(LootContextParams.ORIGIN, position())
                .withParameter(LootContextParams.THIS_ENTITY, this)
                .create(LootContextParamSets.GIFT);
        for (ItemStack gift : table.getRandomItems(params)) {
            if (!player.getInventory().add(gift)) {
                player.drop(gift, false);
            }
        }
        entityData.set(HAS_TRINKET, false);
        trinketTimer = TRINKET_COOLDOWN;
        heal(2);
        playSound(ModSounds.CROW_AMBIENT.get(), 1f, 1.25f);
        level().broadcastEntityEvent(this, EVENT_CAW);
        server.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + .4, getZ(), 5, .25, .2, .25, .02);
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
        CarrionCrow baby = ModEntities.CARRION_CROW.get().create(level, EntitySpawnReason.TRIGGERED);
        if (baby != null) {
            baby.entityData.set(HAS_TRINKET, false);
            baby.trinketTimer = TRINKET_COOLDOWN;
        }
        return baby;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("HasTrinket", hasTrinket());
        tag.putInt("TrinketTimer", trinketTimer);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        if (tag.keySet().contains("HasTrinket")) {
            entityData.set(HAS_TRINKET, tag.getBooleanOr("HasTrinket", false));
        }
        trinketTimer = tag.getIntOr("TrinketTimer", 0);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 160;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CROW_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CROW_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CROW_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return isBaby() ? 1.3f + random.nextFloat() * .2f : .85f + random.nextFloat() * .3f;
    }

    private final class ScatterGoal extends Goal {
        ScatterGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return startleTicks > 0 && startleFrom != null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (startleFrom == null) {
                return;
            }
            Vec3 away = position().subtract(startleFrom).multiply(1, 0, 1);
            away = away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize();
            double lift = startleTicks > 25 ? 3.5 : .5;
            getMoveControl().setWantedPosition(getX() + away.x * 6, getY() + lift, getZ() + away.z * 6, 1.6);
        }

        @Override
        public void stop() {
            startleFrom = null;
        }
    }
}
