package net.indanera.tfascension.entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.indanera.tfascension.castle.TemporaryBlocks;
import net.indanera.tfascension.registry.ModSounds;
import net.indanera.tfascension.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.joml.Vector3f;
import twilightforest.block.CastleDoorBlock;
import twilightforest.init.TFBlocks;

public class Fieldweaver extends Monster {
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(Fieldweaver.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CAST = SynchedEntityData.defineId(Fieldweaver.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SHUTTLE_AWAY = SynchedEntityData.defineId(Fieldweaver.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> PULSE = SynchedEntityData.defineId(Fieldweaver.class, EntityDataSerializers.INT);
    public static final double HEAL_RANGE = 12;
    public static final float HEAL_AMOUNT = 6;
    public static final int HEAL_COOLDOWN = 100;
    public static final int SHUTTLE_COOLDOWN = 70;
    public static final double WEAVE_RANGE = 13;
    public static final int CAST_TICKS = 15;
    public static final double RECOIL_RANGE = 4;
    public static final int RECOIL_WINDUP = 6;
    public static final int RECOIL_COOLDOWN = 55;

    private int healCooldown = 40, shuttleCooldown = 50, launchIn, recoilIn, recoilCooldown = 20;
    @Nullable
    private WovenShuttle shuttle;
    @Nullable
    private BlockPos openingDoor;
    private final List<Long> legacyWall = new ArrayList<>();

    public Fieldweaver(EntityType<? extends Fieldweaver> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        getNavigation().setCanOpenDoors(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24)
                .add(Attributes.ARMOR, 2)
                .add(Attributes.MOVEMENT_SPEED, .26)
                .add(Attributes.FOLLOW_RANGE, 20);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new WeaveGoal());
        goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 7, 1.0, 1.25));
        goalSelector.addGoal(3, new OpenDoorGoal(this, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, .8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, RuneColor.VIOLET.ordinal());
        builder.define(CAST, 0);
        builder.define(SHUTTLE_AWAY, false);
        builder.define(PULSE, 0);
    }

    public RuneColor runeColor() {
        return RuneColor.byId(entityData.get(VARIANT));
    }

    public void setRuneColor(RuneColor color) {
        entityData.set(VARIANT, color.ordinal());
    }

    public float castProgress(float partial) {
        int cast = entityData.get(CAST);
        return cast <= 0 ? 0 : Math.max(0, (cast - partial) / CAST_TICKS);
    }

    public boolean shuttleAway() {
        return entityData.get(SHUTTLE_AWAY);
    }

    public float pulseProgress(float partial) {
        int pulse = entityData.get(PULSE);
        return pulse <= 0 ? 0 : Math.max(0, (pulse - partial) / RECOIL_WINDUP);
    }

    public void shuttleLanded(WovenShuttle landed) {
        if (shuttle == landed) {
            entityData.set(SHUTTLE_AWAY, false);
        }
    }

    public void onShuttleGone(WovenShuttle gone) {
        if (shuttle == gone) {
            shuttle = null;
        }
        entityData.set(SHUTTLE_AWAY, false);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData data) {
        setRuneColor(RuneColor.random(level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            return;
        }
        if (entityData.get(CAST) > 0) {
            entityData.set(CAST, entityData.get(CAST) - 1);
        }
        if (entityData.get(PULSE) != recoilIn) {
            entityData.set(PULSE, recoilIn);
        }
        if (recoilIn > 0 && tickCount % 2 == 0 && level() instanceof ServerLevel server) {
            Vec3 p = position().add(0, getBbHeight() * 0.7, 0);
            server.sendParticles(dust(), p.x, p.y, p.z, 6, 0.35, 0.15, 0.35, 0.02);
        }
        if (launchIn > 0 && tickCount % 2 == 0 && level() instanceof ServerLevel server) {
            Vec3 p = position().add(0, getBbHeight() * 0.82, 0);
            server.sendParticles(dust(), p.x, p.y, p.z, 3, 0.22, 0.12, 0.22, 0.01);
        }
        if (!legacyWall.isEmpty() && tickCount % 20 == 0) {
            clearLegacyWalls();
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);
        openCastleDoors();
        if (shuttle != null && !shuttle.isAlive()) {
            shuttle = null;
            entityData.set(SHUTTLE_AWAY, false);
        }
        if (recoilIn > 0) {
            getNavigation().stop();
            LivingEntity focus = closestThreat(RECOIL_RANGE);
            if (focus == null) {
                focus = getTarget();
            }
            if (focus != null) {
                lookAt(focus, 360, 360);
            }
            if (--recoilIn == 0) {
                releasePulse();
                recoilCooldown = RECOIL_COOLDOWN;
            }
            return;
        }
        if (recoilCooldown > 0) {
            recoilCooldown--;
        } else {
            LivingEntity close = closestThreat(RECOIL_RANGE);
            if (close != null) {
                launchIn = 0;
                beginRecoil(close);
                return;
            }
        }
        if (launchIn > 0) {
            getNavigation().stop();
            LivingEntity target = getTarget();
            if (target != null) {
                lookAt(target, 360, 360);
            }
            if (--launchIn == 0 && target != null && target.isAlive()) {
                throwShuttle(target);
            }
            return;
        }
        if (--healCooldown <= 0) {
            healCooldown = tryHeal() != null ? HEAL_COOLDOWN : 20;
        }
        if (--shuttleCooldown <= 0 && shuttle == null) {
            LivingEntity target = getTarget();
            shuttleCooldown = target != null && distanceToSqr(target) < WEAVE_RANGE * WEAVE_RANGE && hasLineOfSight(target)
                    ? beginWeave(target) ? SHUTTLE_COOLDOWN : 20
                    : 15;
        }
    }

    private void openCastleDoors() {
        if (openingDoor != null) {
            BlockState waited = level().getBlockState(openingDoor);
            if (!(waited.getBlock() instanceof CastleDoorBlock) || waited.getValue(CastleDoorBlock.VANISHED)) {
                openingDoor = null;
                if (launchIn <= 0) {
                    getNavigation().stop();
                }
            } else if (!waited.getValue(CastleDoorBlock.ACTIVE)) {
                openingDoor = null;
            }
        }
        LivingEntity threat = getTarget();
        if (!(threat instanceof Player) || distanceToSqr(threat) > 9 * 9) {
            return;
        }
        Vec3 away = position().subtract(threat.position());
        away = new Vec3(away.x, 0, away.z);
        if (away.lengthSqr() < 1.0E-4) {
            return;
        }
        boolean blocked = openAlong(away.normalize());
        Vec3 motion = getDeltaMovement();
        if (motion.horizontalDistanceSqr() > 2.5E-4) {
            blocked |= openAlong(new Vec3(motion.x, 0, motion.z).normalize());
        }
        if (horizontalCollision) {
            AABB box = getBoundingBox().inflate(0.25, 0.05, 0.25);
            for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
                    BlockPos.containing(box.maxX, getY() + 2, box.maxZ))) {
                blocked |= openOne(pos);
            }
        }
        if (blocked && horizontalCollision && launchIn <= 0) {
            getNavigation().stop();
        }
    }

    private boolean openAlong(Vec3 dir) {
        boolean blocked = false;
        for (int step = 1; step <= 2; step++) {
            double dist = step * 0.75;
            BlockPos pos = BlockPos.containing(getX() + dir.x * dist, getY(), getZ() + dir.z * dist);
            for (int y = 0; y <= 2; y++) {
                blocked |= openOne(pos.above(y));
            }
        }
        return blocked;
    }

    private boolean openOne(BlockPos pos) {
        BlockState state = level().getBlockState(pos);
        if (!(state.getBlock() instanceof CastleDoorBlock door) || state.getValue(CastleDoorBlock.VANISHED)) {
            return false;
        }
        if (!state.getValue(CastleDoorBlock.ACTIVE)) {
            door.checkAndActivateCastleDoor(level(), pos);
            state = level().getBlockState(pos);
            if (state.getValue(CastleDoorBlock.ACTIVE)) {
                openingDoor = pos.immutable();
            }
        }
        return state.getBlock() instanceof CastleDoorBlock && state.getValue(CastleDoorBlock.ACTIVE);
    }

    @Nullable
    private LivingEntity closestThreat(double range) {
        double max = range * range;
        LivingEntity best = null;
        double bestDist = max;
        for (LivingEntity living : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(range), this::isThreat)) {
            double dist = distanceToSqr(living);
            if (dist <= bestDist) {
                bestDist = dist;
                best = living;
            }
        }
        return best;
    }

    private boolean isThreat(LivingEntity living) {
        if (!living.isAlive() || living.isSpectator() || CastleAlliance.isMember(living) || living instanceof ImprisonedSoul) {
            return false;
        }
        if (living instanceof Player player) {
            return !player.isCreative();
        }
        return living instanceof Enemy;
    }

    private void beginRecoil(LivingEntity threat) {
        recoilIn = RECOIL_WINDUP;
        entityData.set(PULSE, RECOIL_WINDUP);
        entityData.set(CAST, RECOIL_WINDUP);
        getNavigation().stop();
        setDeltaMovement(getDeltaMovement().multiply(0.2, 1, 0.2));
        lookAt(threat, 360, 360);
        playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.7f, 1.7f);
    }

    private void releasePulse() {
        playSound(SoundEvents.EVOKER_CAST_SPELL, 0.85f, 1.35f);
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        DustParticleOptions mote = dust();
        for (int ring = 1; ring <= 3; ring++) {
            double radius = ring * RECOIL_RANGE / 3.0;
            int points = 6 + ring * 4;
            for (int i = 0; i < points; i++) {
                double a = i * Math.PI * 2 / points;
                server.sendParticles(mote, getX() + Math.cos(a) * radius, getY() + 0.9, getZ() + Math.sin(a) * radius, 1, 0, 0.04, 0, 0.02);
            }
        }
        double max = RECOIL_RANGE * RECOIL_RANGE;
        for (LivingEntity foe : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(RECOIL_RANGE), this::isThreat)) {
            double distSqr = distanceToSqr(foe);
            if (distSqr > max) {
                continue;
            }
            double dist = Math.sqrt(distSqr);
            Vec3 dir = new Vec3(foe.getX() - getX(), 0, foe.getZ() - getZ());
            if (dir.lengthSqr() < 1.0E-4) {
                dir = Vec3.directionFromRotation(0, getYRot());
            } else {
                dir = dir.normalize();
            }
            double near = 1 - Math.min(1, dist / RECOIL_RANGE);
            double strength = 0.7 + near * 0.6;
            foe.push(dir.x * strength, 0.16 + near * 0.22, dir.z * strength);
            foe.hurtMarked = true;
            foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 25, 0), this);
        }
    }

    private boolean beginWeave(LivingEntity target) {
        launchIn = CAST_TICKS;
        entityData.set(CAST, CAST_TICKS);
        getNavigation().stop();
        lookAt(target, 360, 360);
        playSound(ModSounds.FIELDWEAVER_WEAVE.get(), 0.75f, 1.15f);
        return true;
    }

    private boolean throwShuttle(LivingEntity target) {
        Vec3 flat = target.position().subtract(position());
        flat = new Vec3(flat.x, 0, flat.z);
        if (flat.lengthSqr() < 1.0E-4) {
            flat = Vec3.directionFromRotation(0, getYRot());
        } else {
            flat = flat.normalize();
        }
        Vec3 from = position().add(0, getBbHeight() * 0.72, 0).add(flat.scale(0.85));
        Vec3 aim = target.getEyePosition().add(target.getDeltaMovement().multiply(1, 0, 1).scale(4));
        Vec3 dir = aim.subtract(from);
        if (dir.lengthSqr() < 1.0E-4) {
            return false;
        }
        WovenShuttle thrown = new WovenShuttle(level(), this);
        thrown.setPos(from.x, from.y, from.z);
        thrown.shoot(dir.x, dir.y, dir.z, WovenShuttle.SPEED, 0.45f);
        level().addFreshEntity(thrown);
        shuttle = thrown;
        entityData.set(SHUTTLE_AWAY, true);
        entityData.set(CAST, 8);
        playSound(ModSounds.FIELDWEAVER_WEAVE.get(), 1f, 1.65f);
        return true;
    }

    @Nullable
    public LivingEntity tryHeal() {
        LivingEntity patient = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(HEAL_RANGE),
                        e -> e.isAlive() && e.getType().builtInRegistryHolder().is(ModTags.CASTLE_GARRISON) && e.getHealth() < e.getMaxHealth())
                .stream().min(Comparator.comparingDouble(e -> e.getHealth() / e.getMaxHealth())).orElse(null);
        if (patient == null) {
            return null;
        }
        patient.heal(HEAL_AMOUNT);
        entityData.set(CAST, CAST_TICKS);
        playSound(ModSounds.FIELDWEAVER_HEAL.get(), 1f, 1f);
        if (level() instanceof ServerLevel server) {
            Vec3 from = position().add(0, getBbHeight() * .8, 0), to = patient.position().add(0, patient.getBbHeight() * .6, 0);
            DustParticleOptions dust = dust();
            for (int i = 0; i <= 16; i++) {
                Vec3 p = from.lerp(to, i / 16.0);
                server.sendParticles(dust, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
        }
        return patient;
    }

    private DustParticleOptions dust() {
        Vector3f colour = colour();
        return new DustParticleOptions(ARGB.colorFromFloat(1f, colour.x(), colour.y(), colour.z()), 1.2f);
    }

    private DeferredBlock<Block> forceField() {
        return switch (runeColor()) {
            case YELLOW -> TFBlocks.ORANGE_FORCE_FIELD;
            case BLUE -> TFBlocks.BLUE_FORCE_FIELD;
            case PINK -> TFBlocks.PINK_FORCE_FIELD;
            case VIOLET -> TFBlocks.VIOLET_FORCE_FIELD;
        };
    }

    private Vector3f colour() {
        int rgb = runeColor().rgb();
        return new Vector3f((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f);
    }

    private void clearLegacyWalls() {
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        Block field = forceField().get();
        legacyWall.removeIf(packed -> {
            BlockPos pos = BlockPos.of(packed);
            if (!server.isLoaded(pos)) {
                return false;
            }
            if (server.getBlockState(pos).is(field)) {
                server.removeBlock(pos, false);
            }
            return true;
        });
    }

    private void interruptFlight() {
        launchIn = 0;
        entityData.set(CAST, 0);
        if (shuttle != null && shuttle.isAlive() && !shuttle.isAnchored()) {
            shuttle.unravel();
        }
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(serverLevel, source, amount);
        if (hurt) {
            interruptFlight();
        }
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide()) {
            dropShuttle();
            clearLegacyWalls();
        }
        super.die(source);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide() && reason.shouldDestroy()) {
            dropShuttle();
        }
        super.remove(reason);
    }

    private void dropShuttle() {
        launchIn = 0;
        if (shuttle != null) {
            WovenShuttle flying = shuttle;
            shuttle = null;
            if (flying.isAlive()) {
                flying.unravel();
            }
        }
        entityData.set(SHUTTLE_AWAY, false);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Rune", runeColor().name().toLowerCase());
        tag.putBoolean("Weaving", shuttleAway());
        if (!legacyWall.isEmpty()) {
            List<Long> flat = new ArrayList<>();
            for (long pos : legacyWall) {
                flat.add(pos);
                flat.add(0L);
            }
            tag.store("Wall", TemporaryBlocks.CODEC, flat);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        for (RuneColor color : RuneColor.values()) {
            if (color.name().equalsIgnoreCase(tag.getStringOr("Rune", ""))) {
                setRuneColor(color);
            }
        }
        entityData.set(SHUTTLE_AWAY, tag.getBooleanOr("Weaving", false));
        legacyWall.clear();
        List<Long> flat = tag.read("Wall", TemporaryBlocks.CODEC).orElse(List.of());
        for (int i = 0; i + 1 < flat.size(); i += 2) {
            legacyWall.add(flat.get(i));
        }
        clearLegacyWalls();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.FIELDWEAVER_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.FIELDWEAVER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.FIELDWEAVER_DEATH.get();
    }

    private final class WeaveGoal extends Goal {
        WeaveGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return launchIn > 0 || recoilIn > 0;
        }

        @Override
        public boolean canContinueToUse() {
            return launchIn > 0 || recoilIn > 0;
        }

        @Override
        public void tick() {
            getNavigation().stop();
            setDeltaMovement(getDeltaMovement().multiply(0.35, 1, 0.35));
            LivingEntity target = getTarget();
            if (target != null) {
                lookAt(target, 360, 360);
            }
        }
    }
}
