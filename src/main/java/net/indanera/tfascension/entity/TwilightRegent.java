package net.indanera.tfascension.entity;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.indanera.tfascension.Config;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.RegentThroneBlockEntity;
import net.indanera.tfascension.castle.AscensionWorldData.Steward;
import net.indanera.tfascension.castle.AscensionWorldData;
import net.indanera.tfascension.castle.TemporaryBlocks;
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import twilightforest.init.TFBlocks;

public class TwilightRegent extends CastleBoss {
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(TwilightRegent.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CAST = SynchedEntityData.defineId(TwilightRegent.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CAST_STYLE = SynchedEntityData.defineId(TwilightRegent.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AWAKEN = SynchedEntityData.defineId(TwilightRegent.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CROWN_FALL = SynchedEntityData.defineId(TwilightRegent.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BREATH = SynchedEntityData.defineId(TwilightRegent.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CHARGE = SynchedEntityData.defineId(TwilightRegent.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TRANSITION = SynchedEntityData.defineId(TwilightRegent.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DECREE = SynchedEntityData.defineId(TwilightRegent.class, EntityDataSerializers.INT);

    public static final int CAST_STYLE_DEFAULT = 0;
    public static final int CAST_STYLE_SKY = 1;
    public static final int CAST_STYLE_WAVE = 2;
    public static final int CAST_STYLE_VOLLEY = 3;

    public static final int AWAKEN_TICKS = 36;
    public static final int TRANSITION_TICKS = 24;
    public static final int CAST_TICKS = 18;
    public static final int DECREE_WARNING_TICKS = 20;
    public static final int DECREE_RECOVERY_TICKS = 12;
    private static final int DECREE_COOLDOWN = 200;
    private static final double DECREE_REACH = 6;
    private static final float DECREE_HALF_ANGLE = 55 * Mth.DEG_TO_RAD;
    private static final double DECREE_MIN_DOT = Math.cos(DECREE_HALF_ANGLE);
    private static final DustParticleOptions DECREE_GOLD = new DustParticleOptions(ARGB.colorFromFloat(1f, 1f, .75f, .22f), 1.35f);
    public static final int RESET_AFTER = 400;
    public static final int RETURN_AFTER = 60;
    public static final double ARENA = 24;
    public static final int CROWN_FALL_WARNING = 60;
    public static final float CROWN_FALL_DAMAGE = 24;
    private static final byte EVENT_SWING = 4;

    @Nullable
    private BlockPos home;
    private final TemporaryBlocks legacyWalls = new TemporaryBlocks();
    private Vec3 decreeOrigin = Vec3.ZERO;
    private Vec3 decreeDirection = Vec3.ZERO;
    private float decreeYaw;
    @Nullable
    private UUID wardId;
    private int decreeCooldown = 80, powerCooldown = 60, echoCooldown = 60, blinkCooldown = 160, darknessCooldown = 0;
    private int summons, idleTicks, swingTicks, echoIndex;
    private boolean crownFallDone;
    private final List<long[]> strikes = new ArrayList<>();
    private int waveRadius = -1;
    private final Set<Integer> waveHit = new HashSet<>();

    public TwilightRegent(EntityType<? extends TwilightRegent> type, Level level) {
        super(type, level, BossEvent.BossBarColor.PURPLE);
        this.xpReward = 300;
        if (!level.isClientSide()) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(Config.regentHealth());
            setHealth(getMaxHealth());
        }
    }

    private static final Identifier HARD_ID = TFAscension.id("hard_mode");

    public void makeHard() {
        makeHard(true);
    }

    private void makeHard(boolean heal) {
        double extra = Config.hardMultiplier() - 1;
        for (var attr : List.of(Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE)) {
            getAttribute(attr).addOrUpdateTransientModifier(new AttributeModifier(HARD_ID, extra,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        if (heal) {
            setHealth(getMaxHealth());
        }
        hard = true;
    }

    private boolean hard;

    public boolean isHard() {
        return hard;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 600)
                .add(Attributes.ARMOR, 14)
                .add(Attributes.ATTACK_DAMAGE, 14)
                .add(Attributes.ATTACK_KNOCKBACK, 1)
                .add(Attributes.MOVEMENT_SPEED, .28)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true) {
            @Override
            public boolean canUse() {
                return phase() == 1 && !isAwakening() && !isTransitioning() && !isPerformingDecree() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return phase() == 1 && !isAwakening() && !isTransitioning() && !isPerformingDecree() && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PHASE, 1);
        builder.define(CAST, 0);
        builder.define(CAST_STYLE, CAST_STYLE_DEFAULT);
        builder.define(AWAKEN, 0);
        builder.define(CROWN_FALL, -1);
        builder.define(BREATH, 0);
        builder.define(CHARGE, 0);
        builder.define(TRANSITION, 0);
        builder.define(DECREE, 0);
    }


    public int phase() {
        return entityData.get(PHASE);
    }

    public void setHome(BlockPos throne) {
        this.home = throne.immutable();
    }

    @Nullable
    public BlockPos home() {
        return home;
    }

    private BlockPos centre() {
        return home != null ? home : blockPosition();
    }

    public void beginAwakening() {
        entityData.set(AWAKEN, AWAKEN_TICKS);
        setNoGravity(true);
    }

    public boolean isAwakening() {
        return entityData.get(AWAKEN) > 0;
    }

    public float awakenProgress(float partial) {
        int a = entityData.get(AWAKEN);
        return a <= 0 ? 1f : Mth.clamp((AWAKEN_TICKS - a + partial) / (float) AWAKEN_TICKS, 0f, 1f);
    }

    public boolean isTransitioning() {
        return entityData.get(TRANSITION) > 0;
    }

    public float transitionProgress(float partial) {
        int t = entityData.get(TRANSITION);
        return t <= 0 ? 0f : Mth.clamp((t - partial) / (float) TRANSITION_TICKS, 0f, 1f);
    }

    public float castProgress(float partial) {
        int c = entityData.get(CAST);
        return c <= 0 ? 0 : Math.max(0, (c - partial) / (float) CAST_TICKS);
    }

    public int castStyle() {
        return entityData.get(CAST_STYLE);
    }

    public boolean isPerformingDecree() {
        return entityData.get(DECREE) > 0;
    }

    public float decreeElapsed(float partial) {
        return DECREE_WARNING_TICKS + DECREE_RECOVERY_TICKS - entityData.get(DECREE) + partial;
    }

    public float swingProgress(float partial) {
        return swingTicks <= 0 ? 0 : Math.max(0, (swingTicks - partial) / 14f);
    }

    public boolean isCrownFalling() {
        return entityData.get(CROWN_FALL) >= 0;
    }

    public float crownFallProgress(float partial) {
        int cf = entityData.get(CROWN_FALL);
        return cf < 0 ? 0f : Mth.clamp((CROWN_FALL_WARNING - cf + partial) / (float) CROWN_FALL_WARNING, 0f, 1f);
    }

    public boolean isBreathing() {
        return entityData.get(BREATH) > 0;
    }

    public boolean isCharging() {
        return entityData.get(CHARGE) > 0;
    }

    private void cast(int style) {
        entityData.set(CAST_STYLE, style);
        entityData.set(CAST, CAST_TICKS);
    }

    private void cast() {
        cast(CAST_STYLE_DEFAULT);
    }

    public EnumSet<RuneColor> livingAnchors() {
        return level() instanceof ServerLevel server ? AscensionWorldData.get(server).livingAnchors(centre()) : EnumSet.noneOf(RuneColor.class);
    }

    public List<Steward> echoes() {
        EnumSet<Steward> silenced = level() instanceof ServerLevel server ? AscensionWorldData.get(server).silenced(centre()) : EnumSet.noneOf(Steward.class);
        List<Steward> out = new ArrayList<>();
        for (Steward s : Steward.values()) {
            if (!silenced.contains(s)) {
                out.add(s);
            }
        }
        return out;
    }

    private List<Player> arenaPlayers() {
        if (home != null && level().getBlockEntity(home) instanceof RegentThroneBlockEntity throne) {
            return level().getEntitiesOfClass(Player.class, throne.arena(), throne::inArena);
        }
        return level().getEntitiesOfClass(Player.class, new AABB(centre()).inflate(ARENA),
                p -> p.isAlive() && !p.isSpectator() && !p.isCreative());
    }

    private boolean challengersNearby() {
        return !level().getEntitiesOfClass(Player.class, new AABB(centre()).inflate(RegentThroneBlockEntity.PRESENCE_RADIUS),
                p -> p.isAlive() && !p.isSpectator() && !p.isCreative()).isEmpty();
    }

    private List<LivingEntity> foesAround(Vec3 at, double radius) {
        return level().getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius),
                e -> e != this && e.isAlive() && !CastleAlliance.isMember(e));
    }

    private void syncBossBarStyle(int phase) {
        ServerBossEvent bar = bossEvent();
        if (bar == null) {
            return;
        }
        bar.setColor(switch (phase) {
            case 2 -> BossEvent.BossBarColor.PINK;
            case 3 -> BossEvent.BossBarColor.RED;
            default -> BossEvent.BossBarColor.PURPLE;
        });
        bar.setDarkenScreen(phase == 3);
    }


    @Override
    public void tick() {
        boolean decreeWasActive = isPerformingDecree();
        super.tick();
        if (swingTicks > 0) swingTicks--;
        if (level() instanceof ServerLevel server) {
            if (entityData.get(CAST) > 0) {
                entityData.set(CAST, entityData.get(CAST) - 1);
            }
            int tr = entityData.get(TRANSITION);
            if (tr > 0) {
                entityData.set(TRANSITION, tr - 1);
                if (tr == 12) {
                    emitRingParticles(server, phase() == 3 ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.END_ROD, 32, 3.0);
                }
            }
            int aw = entityData.get(AWAKEN);
            if (aw > 0) {
                tickAwakening(aw);
            }
            if (legacyWalls.size() > 0) {
                legacyWalls.expire(server, TFBlocks.VIOLET_FORCE_FIELD.get(), false);
            }
            if (decreeWasActive && isPerformingDecree() && isAlive()) {
                tickDecree(server);
            }
        } else {
            spawnClientAmbientParticles();
        }
    }

    private void tickAwakening(int aw) {
        entityData.set(AWAKEN, aw - 1);
        Vec3 forward = Vec3.directionFromRotation(0, getYRot()).scale(.05);
        double vy = aw > 16 ? .055 : -.03;
        setDeltaMovement(forward.x, vy, forward.z);
        if (level() instanceof ServerLevel server && aw % 3 == 0) {
            DustParticleOptions violet = new DustParticleOptions(ARGB.colorFromFloat(1f, .72f, .42f, .96f), 1.3f);
            double a = aw * .45;
            server.sendParticles(violet, getX() + Math.cos(a) * 1.2, getY() + 1.5, getZ() + Math.sin(a) * 1.2, 2, .1, .2, .1, 0);
        }
        if (aw == 1) {
            setNoGravity(phase() >= 2);
            setDeltaMovement(Vec3.ZERO);
            playSound(ModSounds.REGENT_PHASE.get(), 2.2f, 1.15f);
            if (level() instanceof ServerLevel server) {
                emitRingParticles(server, ParticleTypes.END_ROD, 28, 2.2);
            }
        }
    }

    private void spawnClientAmbientParticles() {
        if (isCrownFalling()) {
            double a = tickCount * .55;
            level().addParticle(ParticleTypes.END_ROD, getX() + Math.cos(a) * 1.6, getY() + getBbHeight() + .4,
                    getZ() + Math.sin(a) * 1.6, -Math.cos(a) * .08, .02, -Math.sin(a) * .08);
        } else if (phase() >= 2 && tickCount % 2 == 0) {
            level().addParticle(phase() == 3 ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.END_ROD,
                    getRandomX(.8), getY() + random.nextDouble() * .6, getRandomZ(.8), 0, -.03, 0);
        }
    }

    private void emitRingParticles(ServerLevel server, ParticleOptions type, int count, double radius) {
        for (int i = 0; i < count; i++) {
            double a = i * Math.PI * 2 / count;
            server.sendParticles(type, getX() + Math.cos(a) * radius, getY() + 1.4, getZ() + Math.sin(a) * radius,
                    1, Math.cos(a) * .15, .04, Math.sin(a) * .15, .05);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);
        if (home == null) {
            home = blockPosition();
        }
        if (isAwakening()) {
            return;
        }
        List<Player> players = arenaPlayers();
        if (players.isEmpty()) {
            entityData.set(DECREE, 0);
            if (++idleTicks >= (challengersNearby() ? RESET_AFTER : RETURN_AFTER)) {
                returnToThrone();
            }
            return;
        }
        idleTicks = 0;
        updatePhase();
        LivingEntity target = getTarget();
        tickStrikes();
        tickWave();
        tickCharge();
        tickBreath(target);
        tickCrownFall(players);
        if (isTransitioning()) {
            if (phase() >= 2) hover(target);
            return;
        }
        switch (phase()) {
            case 1 -> phaseOne(target);
            case 2 -> phaseTwo(target);
            default -> phaseThree(target, players);
        }
        if (phase() >= 2 && !isCharging()) {
            hover(target);
        }
    }

    public void updatePhase() {
        float frac = getHealth() / getMaxHealth();
        if (phase() == 1 && frac < 2 / 3f) {
            enterPhase(2);
        } else if (phase() == 2 && frac < 1 / 3f) {
            enterPhase(3);
        }
    }

    public void enterPhase(int phase) {
        entityData.set(PHASE, phase);
        entityData.set(DECREE, 0);
        entityData.set(TRANSITION, TRANSITION_TICKS);
        setNoGravity(phase >= 2);
        getNavigation().stop();
        syncBossBarStyle(phase);
        playSound(ModSounds.REGENT_PHASE.get(), 3f, phase == 3 ? .85f : 1f);
        announce(Component.translatable("message.tfascension.regent_phase" + phase));
        if (level() instanceof ServerLevel server) {
            emitRingParticles(server, ParticleTypes.REVERSE_PORTAL, 36, 2.5);
        }
        if (phase == 2 && livingAnchors().contains(RuneColor.PINK)) {
            raiseWard();
        }
        if (phase == 3) {
            darknessCooldown = 0;
        }
    }

    private void announce(Component message) {
        for (Player p : arenaPlayers()) {
            p.sendSystemMessage(message);
        }
    }

    public void resetFight() {
        idleTicks = 0;
        setHealth(getMaxHealth());
        entityData.set(PHASE, 1);
        entityData.set(AWAKEN, 0);
        entityData.set(CROWN_FALL, -1);
        entityData.set(BREATH, 0);
        entityData.set(CHARGE, 0);
        entityData.set(TRANSITION, 0);
        setNoGravity(false);
        syncBossBarStyle(1);
        legacyWalls.expire(level(), TFBlocks.VIOLET_FORCE_FIELD.get(), true);
        entityData.set(DECREE, 0);
        decreeCooldown = 80;
        discardWard();
        summons = 0;
        crownFallDone = false;
        strikes.clear();
        waveRadius = -1;
        setTarget(null);
        if (home != null) {
            teleportTo(home.getX() + .5, home.getY() + 1, home.getZ() - 1.5);
        }
    }


    public void returnToThrone() {
        resetFight();
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.5, getZ(), 90, .8, 1.8, .8, .08);
        }
        playSound(ModSounds.REGENT_PHASE.get(), 1.5f, .7f);
        discard();
    }

    private void phaseOne(@Nullable LivingEntity target) {
        if (isPerformingDecree()) {
            return;
        }
        float frac = getHealth() / getMaxHealth();
        if (target != null && (summons == 0 || summons == 1 && frac < .83f)) {
            oath();
        }
        if (target != null && --decreeCooldown <= 0) {
            decreeCooldown = startDecree(target) ? DECREE_COOLDOWN - DECREE_WARNING_TICKS - DECREE_RECOVERY_TICKS : 10;
        }
    }

    public void oath() {
        summons++;
        cast(CAST_STYLE_SKY);
        playSound(ModSounds.REGENT_SUMMON.get(), 2f, 1f);
        for (int i = 0; i < 2; i++) {
            RuneSentinel s = ModEntities.RUNE_SENTINEL.get().create(level(), EntitySpawnReason.TRIGGERED);
            if (s == null) {
                continue;
            }
            double a = random.nextDouble() * Math.PI * 2;
            s.snapTo(getX() + Math.cos(a) * 3, getY(), getZ() + Math.sin(a) * 3, getYRot(), 0);
            s.setRuneColor(RuneColor.VIOLET);
            s.setPersistenceRequired();
            level().addFreshEntity(s);
            if (level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.REVERSE_PORTAL, s.getX(), s.getY() + 1, s.getZ(), 30, .4, .8, .4, .05);
            }
        }
    }

    public boolean startDecree(LivingEntity target) {
        Vec3 offset = target.position().subtract(position());
        Vec3 horizontal = offset.multiply(1, 0, 1);
        if (!(level() instanceof ServerLevel server) || phase() != 1 || isAwakening() || isTransitioning()
                || isPerformingDecree() || !onGround() || !target.isAlive() || Math.abs(offset.y) > 1.5
                || horizontal.lengthSqr() > DECREE_REACH * DECREE_REACH || !hasLineOfSight(target)) {
            return false;
        }
        decreeOrigin = position();
        decreeYaw = horizontal.lengthSqr() < 1e-6 ? getYRot() : (float) (Mth.atan2(-horizontal.x, horizontal.z) * Mth.RAD_TO_DEG);
        decreeDirection = Vec3.directionFromRotation(0, decreeYaw);
        entityData.set(DECREE, DECREE_WARNING_TICKS + DECREE_RECOVERY_TICKS);
        getNavigation().stop();
        holdDecreeStance();
        showDecreeFan(server, false);
        playSound(ModSounds.REGENT_DECREE.get(), 1.5f, 1f);
        return true;
    }

    private void holdDecreeStance() {
        setDeltaMovement(0, getDeltaMovement().y, 0);
        setYRot(decreeYaw);
        setYHeadRot(decreeYaw);
        setYBodyRot(decreeYaw);
    }

    private void tickDecree(ServerLevel server) {
        holdDecreeStance();
        int remaining = entityData.get(DECREE) - 1;
        entityData.set(DECREE, remaining);
        if (remaining > DECREE_RECOVERY_TICKS && remaining % 4 == 0) {
            showDecreeFan(server, false);
        } else if (remaining == DECREE_RECOVERY_TICKS) {
            showDecreeFan(server, true);
            playSound(ModSounds.REGENT_SWING.get(), 2f, .8f);
            for (LivingEntity foe : foesAround(decreeOrigin, DECREE_REACH)) {
                Vec3 offset = foe.position().subtract(decreeOrigin);
                Vec3 horizontal = offset.multiply(1, 0, 1);
                double distance = horizontal.length();
                if (Math.abs(offset.y) <= 1.5 && distance <= DECREE_REACH
                        && horizontal.dot(decreeDirection) >= distance * DECREE_MIN_DOT
                        && hasLineOfSight(foe) && foe.hurtOrSimulate(damageSources().mobAttack(this), 10)) {
                    Vec3 push = distance < 1e-3 ? decreeDirection : horizontal;
                    foe.knockback(1.2, -push.x, -push.z);
                }
            }
        }
    }

    private void showDecreeFan(ServerLevel server, boolean impact) {
        for (int ray = -4; ray <= 4; ray++) {
            Vec3 direction = decreeDirection.yRot(ray * DECREE_HALF_ANGLE / 4);
            showDecreeMark(server, decreeOrigin.add(direction.scale(DECREE_REACH)), impact);
            if (Math.abs(ray) == 4) {
                for (double distance = .75; distance < DECREE_REACH; distance += .75) {
                    showDecreeMark(server, decreeOrigin.add(direction.scale(distance)), impact);
                }
            }
        }
        for (int rune = -1; rune <= 1; rune++) {
            Vec3 forward = decreeDirection.yRot(rune * DECREE_HALF_ANGLE / 2);
            Vec3 side = new Vec3(-forward.z, 0, forward.x);
            Vec3 tip = decreeOrigin.add(forward.scale(rune == 0 ? 3 : 4.5));
            showDecreeMark(server, tip, impact);
            for (int pixel = 1; pixel <= 3; pixel++) {
                Vec3 base = tip.subtract(forward.scale(.2 * pixel));
                Vec3 wing = side.scale(.18 * pixel);
                showDecreeMark(server, base.add(wing), impact);
                showDecreeMark(server, base.subtract(wing), impact);
            }
        }
    }

    private void showDecreeMark(ServerLevel server, Vec3 point, boolean impact) {
        BlockHitResult floor = server.clip(new ClipContext(point.add(0, 1.5, 0), point.add(0, -1.55, 0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (floor.getType() == HitResult.Type.BLOCK && floor.getDirection() == Direction.UP) {
            Vec3 mark = floor.getLocation().add(0, .08, 0);
            server.sendParticles(impact ? ParticleTypes.ELECTRIC_SPARK : DECREE_GOLD, mark.x, mark.y, mark.z,
                    impact ? 3 : 1, 0, impact ? .18 : 0, 0, impact ? .035 : 0);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        level().broadcastEntityEvent(this, EVENT_SWING);
        playSound(ModSounds.REGENT_SWING.get(), 1.2f, 1f);
        return super.doHurtTarget(serverLevel, target);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_SWING) {
            swingTicks = 14;
        } else {
            super.handleEntityEvent(id);
        }
    }


    private void phaseTwo(@Nullable LivingEntity target) {
        EnumSet<RuneColor> anchors = livingAnchors();
        mendFromWard();
        if (target != null && --blinkCooldown <= 0) {
            blinkCooldown = blinkBehind(target) ? 180 : 40;
        }
        if (target != null && --powerCooldown <= 0) {
            powerCooldown = 70;
            List<RuneColor> powers = new ArrayList<>();
            if (anchors.contains(RuneColor.YELLOW)) powers.add(RuneColor.YELLOW);
            if (anchors.contains(RuneColor.BLUE)) powers.add(RuneColor.BLUE);
            if (powers.isEmpty()) {
                shootVioletVolley(target);
            } else if (powers.get(random.nextInt(powers.size())) == RuneColor.YELLOW) {
                callLightning();
            } else {
                startWave();
            }
        }
    }

    private void shootVioletVolley(LivingEntity target) {
        cast(CAST_STYLE_VOLLEY);
        playSound(ModSounds.REGENT_SWING.get(), 1.5f, 1.3f);
        for (int i = -1; i <= 1; i++) {
            shoot(new RegentBolt(level(), this, RegentBolt.Kind.VIOLET), target, i * .14, 1.15f);
        }
    }

    public void callLightning() {
        cast(CAST_STYLE_SKY);
        for (Player p : arenaPlayers()) {
            strikes.add(new long[]{p.blockPosition().asLong(), 25});
        }
    }

    private void tickStrikes() {
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        strikes.removeIf(s -> {
            BlockPos pos = BlockPos.of(s[0]);
            if (--s[1] > 0) {
                if (s[1] % 3 == 0) {
                    DustParticleOptions gold = new DustParticleOptions(ARGB.colorFromFloat(1f, .98f, .86f, .35f), 1.3f);
                    for (int i = 0; i < 12; i++) {
                        double a = i * Math.PI / 6;
                        server.sendParticles(gold, pos.getX() + .5 + Math.cos(a) * 1.6, pos.getY() + .15,
                                pos.getZ() + .5 + Math.sin(a) * 1.6, 1, 0, .05, 0, 0);
                    }
                    server.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + .5, pos.getY() + 1.2, pos.getZ() + .5,
                            3, .2, 1.0, .2, .02);
                }
                return false;
            }
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(server, EntitySpawnReason.TRIGGERED);
            if (bolt != null) {
                bolt.snapTo(Vec3.atBottomCenterOf(pos));
                bolt.setVisualOnly(true);
                server.addFreshEntity(bolt);
            }
            playSound(ModSounds.REGENT_LIGHTNING.get(), 2f, 1f);
            for (LivingEntity e : foesAround(Vec3.atBottomCenterOf(pos), 1.8)) {
                e.hurtOrSimulate(damageSources().lightningBolt(), 10);
            }
            return true;
        });
    }

    public void startWave() {
        cast(CAST_STYLE_WAVE);
        waveRadius = 0;
        waveHit.clear();
        playSound(ModSounds.REGENT_WAVE.get(), 2f, 1f);
    }

    public void tickWave() {
        if (waveRadius < 0) {
            return;
        }
        double r = waveRadius * .5;
        Vec3 c = Vec3.atBottomCenterOf(centre());
        if (level() instanceof ServerLevel server && waveRadius % 2 == 0) {
            int n = 10 + waveRadius * 2;
            DustParticleOptions frost = new DustParticleOptions(ARGB.colorFromFloat(1f, .4f, .82f, 1f), 1.3f);
            for (int i = 0; i < n; i++) {
                double a = i * Math.PI * 2 / n;
                double px = c.x + Math.cos(a) * r, pz = c.z + Math.sin(a) * r;
                server.sendParticles(ParticleTypes.SNOWFLAKE, px, c.y + .35, pz, 1, 0, .06, 0, 0);
                if (i % 2 == 0) {
                    server.sendParticles(frost, px, c.y + .2, pz, 1, 0, .03, 0, 0);
                }
            }
        }
        for (LivingEntity e : foesAround(c, r + 1)) {
            double d = Math.sqrt(e.distanceToSqr(c.x, e.getY(), c.z));
            if (Math.abs(d - r) < .9 && Math.abs(e.getY() - c.y) < 3 && waveHit.add(e.getId())) {
                e.hurtOrSimulate(damageSources().freeze(), 8);
                e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2), this);
                e.setTicksFrozen(Math.max(e.getTicksFrozen(), 120));
            }
        }
        if (++waveRadius > 24) {
            waveRadius = -1;
        }
    }

    public boolean waveActive() {
        return waveRadius >= 0;
    }

    public void raiseWard() {
        RuneWard ward = ModEntities.RUNE_WARD.get().create(level(), EntitySpawnReason.TRIGGERED);
        if (ward == null) {
            return;
        }
        BlockPos c = centre();
        ward.snapTo(c.getX() + .5, c.getY(), c.getZ() + 7.5, 0, 0);
        level().addFreshEntity(ward);
        wardId = ward.getUUID();
    }

    @Nullable
    public RuneWard ward() {
        if (wardId == null || !(level() instanceof ServerLevel server)) {
            return null;
        }
        return server.getEntity(wardId) instanceof RuneWard w && w.isAlive() ? w : null;
    }

    private void mendFromWard() {
        RuneWard ward = ward();
        if (ward == null) {
            wardId = null;
            return;
        }
        if (tickCount % 10 == 0) {
            heal(1);
            if (level() instanceof ServerLevel server) {
                Vec3 from = ward.position().add(0, 1.2, 0), to = position().add(0, getBbHeight() * .6, 0);
                DustParticleOptions dust = new DustParticleOptions(ARGB.colorFromFloat(1f, .93f, .47f, .73f), 1.4f);
                for (int i = 0; i <= 12; i++) {
                    Vec3 p = from.lerp(to, i / 12.0);
                    server.sendParticles(dust, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                }
            }
        }
    }

    private void discardWard() {
        RuneWard ward = ward();
        if (ward != null) {
            ward.discard();
        }
        wardId = null;
    }

    public boolean blinkBehind(LivingEntity target) {
        Vec3 back = Vec3.directionFromRotation(0, target.getYRot()).scale(-2.5);
        Vec3 to = target.position().add(back.x, phase() >= 2 ? 2 : 0, back.z);
        if (!level().noCollision(this, getBoundingBox().move(to.subtract(position())))) {
            return false;
        }
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 2, getZ(), 30, .5, 1, .5, .05);
        }
        teleportTo(to.x, to.y, to.z);
        lookAt(target, 360, 360);
        playSound(ModSounds.REGENT_BLINK.get(), 1.5f, 1f);
        return true;
    }

    private void hover(@Nullable LivingEntity target) {
        BlockPos c = centre();
        double t = tickCount * .02;
        Vec3 want = new Vec3(c.getX() + .5 + Math.cos(t) * 5, c.getY() + 3.8, c.getZ() + .5 + Math.sin(t) * 5);
        Vec3 delta = want.subtract(position());
        setDeltaMovement(delta.scale(.08).add(getDeltaMovement().scale(.5)));
        if (target != null) {
            lookAt(target, 30, 30);
            yBodyRot = getYRot();
        }
    }


    private void phaseThree(@Nullable LivingEntity target, List<Player> players) {
        mendFromWard();
        if (--darknessCooldown <= 0) {
            darknessCooldown = 200;
            for (Player p : players) {
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0), this);
            }
        }
        if (!crownFallDone && getHealth() / getMaxHealth() < .12f) {
            startCrownFall();
        }
        if (target == null || isCrownFalling()) {
            return;
        }
        if (--echoCooldown <= 0) {
            echoCooldown = 90;
            List<Steward> echoes = echoes();
            if (echoes.isEmpty()) {
                phaseTwo(target);
            } else {
                echo(echoes.get(echoIndex++ % echoes.size()), target);
            }
        }
        if (--blinkCooldown <= 0) {
            blinkCooldown = blinkBehind(target) ? 220 : 40;
        }
    }

    public void echo(Steward steward, LivingEntity target) {
        cast(steward == Steward.HYDRA || steward == Steward.NAGA ? CAST_STYLE_WAVE : CAST_STYLE_VOLLEY);
        playSound(ModSounds.REGENT_ECHO.get(), 2f, switch (steward) {
            case NAGA -> .7f; case LICH -> 1.2f; case HYDRA -> .8f; case UR_GHAST -> .6f; case SNOW_QUEEN -> 1.4f;
        });
        switch (steward) {
            case NAGA -> entityData.set(CHARGE, 22);
            case LICH -> {
                for (int i = -1; i <= 1; i++) {
                    shoot(new RegentBolt(level(), this, RegentBolt.Kind.LICH), target, i * .15, 1.15f);
                }
            }
            case HYDRA -> entityData.set(BREATH, 32);
            case UR_GHAST -> {
                for (int i = 0; i < 4; i++) {
                    Vec3 d = target.position().subtract(position()).normalize();
                    SmallFireball ball = new SmallFireball(level(), this, d.add(random.nextGaussian() * .1, 0, random.nextGaussian() * .1));
                    ball.setPos(getX(), getEyeY(), getZ());
                    level().addFreshEntity(ball);
                }
            }
            case SNOW_QUEEN -> {
                for (int i = -3; i <= 4; i++) {
                    shoot(new RegentBolt(level(), this, RegentBolt.Kind.ICE), target, i * .12, 1.3f);
                }
            }
        }
    }

    private void shoot(RegentBolt bolt, LivingEntity target, double spread, float speed) {
        bolt.setPos(getX(), getEyeY() - .2, getZ());
        Vec3 d = target.getEyePosition().subtract(bolt.position()).normalize();
        Vec3 side = new Vec3(-d.z, 0, d.x).scale(spread);
        bolt.shoot(d.x + side.x, d.y, d.z + side.z, speed, 0);
        level().addFreshEntity(bolt);
    }

    private void tickCharge() {
        int ch = entityData.get(CHARGE);
        if (ch <= 0) {
            return;
        }
        LivingEntity target = getTarget();
        if (ch == 16 && target != null) {
            Vec3 d = target.position().subtract(position()).multiply(1, .2, 1).normalize();
            setDeltaMovement(d.scale(1.15));
        } else if (ch > 16) {
            setDeltaMovement(getDeltaMovement().scale(.4));
            if (target != null) lookAt(target, 30, 30);
        }
        entityData.set(CHARGE, ch - 1);
        if (level() instanceof ServerLevel server) {
            DustParticleOptions emerald = new DustParticleOptions(ARGB.colorFromFloat(1f, .25f, .88f, .45f), 1.4f);
            server.sendParticles(emerald, getX(), getY() + 1.4, getZ(), 4, .4, .6, .4, .02);
        }
        if (ch <= 16) {
            for (LivingEntity e : foesAround(position().add(0, 1, 0), 1.3)) {
                if (e.invulnerableTime == 0 && e.hurtOrSimulate(damageSources().mobAttack(this), 14)) {
                    e.knockback(1.2, getX() - e.getX(), getZ() - e.getZ());
                }
            }
        }
    }

    private void tickBreath(@Nullable LivingEntity target) {
        int br = entityData.get(BREATH);
        if (br <= 0 || !(level() instanceof ServerLevel server)) {
            return;
        }
        entityData.set(BREATH, br - 1);
        if (target != null) {
            lookAt(target, 10, 10);
        }
        Vec3 eye = getEyePosition(), look = getViewVector(1);
        for (int i = 0; i < 6; i++) {
            Vec3 v = look.add(random.nextGaussian() * .12, random.nextGaussian() * .12, random.nextGaussian() * .12).scale(.65);
            server.sendParticles(i == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, eye.x, eye.y, eye.z, 0, v.x, v.y, v.z, 1);
        }
        if (br % 4 == 0) {
            for (LivingEntity e : foesAround(eye, 9)) {
                Vec3 to = e.getEyePosition().subtract(eye);
                if (to.length() < 9 && to.normalize().dot(look) > .9 && hasLineOfSight(e)) {
                    e.hurtOrSimulate(damageSources().mobAttack(this), 3);
                    e.igniteForSeconds(3);
                }
            }
        }
    }

    public void startCrownFall() {
        crownFallDone = true;
        entityData.set(CROWN_FALL, CROWN_FALL_WARNING);
        cast(CAST_STYLE_SKY);
        playSound(ModSounds.REGENT_CROWN_FALL.get(), 3f, .8f);
        announce(Component.translatable("message.tfascension.crown_fall"));
    }

    private void tickCrownFall(List<Player> players) {
        int cf = entityData.get(CROWN_FALL);
        if (cf < 0) {
            return;
        }
        if (level() instanceof ServerLevel server) {
            double frac = 1.0 - (double) cf / CROWN_FALL_WARNING;
            double ringR = 5.5 * (1.0 - frac * .75);
            if (cf % 2 == 0) {
                DustParticleOptions gold = new DustParticleOptions(ARGB.colorFromFloat(1f, 1f, .86f, .42f), 1.6f);
                for (int i = 0; i < 16; i++) {
                    double a = i * Math.PI / 8 + frac * 4;
                    server.sendParticles(gold, getX() + Math.cos(a) * ringR, getY() + getBbHeight() + .8,
                            getZ() + Math.sin(a) * ringR, 1, 0, -.05, 0, 0);
                }
                server.sendParticles(ParticleTypes.END_ROD, getX(), getY() + getBbHeight() + 1.5, getZ(), 6, .2, 1.5, .2, .02);
            }
        }
        if (cf > 0) {
            entityData.set(CROWN_FALL, cf - 1);
            return;
        }
        entityData.set(CROWN_FALL, -1);
        playSound(ModSounds.REGENT_PHASE.get(), 4f, .6f);
        if (level() instanceof ServerLevel server) {
            emitRingParticles(server, ParticleTypes.END_ROD, 48, 4.5);
            emitRingParticles(server, ParticleTypes.EXPLOSION, 12, 3.0);
        }
        for (Player p : players) {
            if (exposedTo(p)) {
                p.hurtOrSimulate(damageSources().indirectMagic(this, this), CROWN_FALL_DAMAGE);
            }
        }
    }

    public boolean exposedTo(LivingEntity e) {
        Vec3 from = position().add(0, getBbHeight(), 0);
        return level().clip(new ClipContext(from, e.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this))
                .getType() == HitResult.Type.MISS;
    }


    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide() && !isRemoved()) {
            dawn();
        }
        super.die(source);
    }

    private void dawn() {
        entityData.set(DECREE, 0);
        legacyWalls.expire(level(), TFBlocks.VIOLET_FORCE_FIELD.get(), true);
        discardWard();
        BlockPos c = centre();
        if (level().getBlockEntity(c) instanceof RegentThroneBlockEntity throne) {
            throne.markDefeated();
        }
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-11, -2, -11), c.offset(11, 12, 11))) {
            if (level().getBlockState(p).is(TFBlocks.VIOLET_FORCE_FIELD.get())) {
                level().setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        playSound(ModSounds.REGENT_DAWN.get(), 4f, 1f);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 2, getZ(), 200, 3, 6, 3, .2);
            for (Player p : server.getEntitiesOfClass(Player.class, new AABB(c).inflate(64))) {
                p.sendSystemMessage(Component.translatable("message.tfascension.dawn"));
                p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
                p.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
            }
        }
    }


    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (source.getEntity() instanceof TwilightRegent || source.getDirectEntity() instanceof RegentBolt) {
            return false;
        }
        if (isAwakening() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        return super.hurtServer(serverLevel, source, amount);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        if (home != null) {
            tag.store("Home", BlockPos.CODEC, home);
        }
        tag.putInt("Phase", phase());
        tag.putBoolean("Hard", hard);
        tag.putInt("Summons", summons);
        tag.putBoolean("CrownFallDone", crownFallDone);
        if (legacyWalls.size() > 0) {
            tag.store("Walls", TemporaryBlocks.CODEC, legacyWalls.save());
        }
        if (wardId != null) {
            tag.store("Ward", UUIDUtil.CODEC, wardId);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        tag.read("Home", BlockPos.CODEC).ifPresent(p -> home = p);
        int ph = Math.max(1, Math.min(3, tag.getIntOr("Phase", 0)));
        entityData.set(PHASE, ph);
        setNoGravity(ph >= 2);
        syncBossBarStyle(ph);
        summons = tag.getIntOr("Summons", 0);
        if (tag.getBooleanOr("Hard", false) && !hard) {
            makeHard(false);
            setHealth(tag.getFloatOr("Health", 0f));
        }
        crownFallDone = tag.getBooleanOr("CrownFallDone", false);
        legacyWalls.load(tag.read("Walls", TemporaryBlocks.CODEC).orElse(List.of()));
        wardId = tag.read("Ward", UUIDUtil.CODEC).orElse(null);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide() && reason.shouldDestroy()) {
            legacyWalls.expire(level(), TFBlocks.VIOLET_FORCE_FIELD.get(), true);
            if (home != null && level().isLoaded(home) && level().getBlockEntity(home) instanceof RegentThroneBlockEntity throne) {
                throne.setRegentAwake(false);
            }
        }
        super.remove(reason);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.REGENT_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.REGENT_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.REGENT_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return .9f;
    }

    public float headTilt(float partial) {
        return Mth.sin((tickCount + partial) * .05f) * .05f;
    }
}
