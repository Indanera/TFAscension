package net.indanera.tfascension.entity;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class Sexton extends CastleBoss {
    public static final String RISEN_TAG = TFAscension.MOD_ID + ".risen";
    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(Sexton.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DORMANT = SynchedEntityData.defineId(Sexton.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SHIELDED = SynchedEntityData.defineId(Sexton.class, EntityDataSerializers.BOOLEAN);
    private static final byte EVENT_SWING = 4, EVENT_ERUPT = 105;
    private static final double WAKE_RANGE = 9, LEASH = 30;
    public static final float SHIELD_FACTOR = .35f;

    private static final AttributeModifier QUICKEN = new AttributeModifier(TFAscension.id("sexton_quicken"), .25,
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

    private int actionTicks, actionAge;
    private int heaveCooldown = 60, burrowCooldown = 180, raiseCooldown = 100, ringCooldown = 40;
    private int ringTicks, swingTicks, noTargetTicks, shieldNagCooldown;
    private float wakeStartY;
    @Nullable
    private Vec3 eruptAt;
    @Nullable
    private BlockPos home;
    private boolean phaseTwo;
    private final List<UUID> risen = new ArrayList<>();

    public Sexton(EntityType<? extends Sexton> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
        xpReward = 120;
        if (bossEvent() != null) {
            bossEvent().setVisible(false);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 220)
                .add(Attributes.ARMOR, 6)
                .add(Attributes.ATTACK_DAMAGE, 9)
                .add(Attributes.ATTACK_KNOCKBACK, .8)
                .add(Attributes.MOVEMENT_SPEED, .27)
                .add(Attributes.KNOCKBACK_RESISTANCE, .85)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    public static boolean isRisen(@Nullable Entity entity) {
        return entity != null && entity.entityTags().contains(RISEN_TAG);
    }

    @Override
    protected String killAdvancement() {
        return "ascension/gravewood/sexton";
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new BusyGoal());
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(5, new ReturnHomeGoal());
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                (p, lvl) -> !isDormant() && withinLeash(p)));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACTION, Action.NONE.ordinal());
        builder.define(DORMANT, false);
        builder.define(SHIELDED, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ACTION.equals(key)) {
            actionAge = 0;
        }
    }


    public Action action() {
        int i = entityData.get(ACTION);
        return i >= 0 && i < Action.values().length ? Action.values()[i] : Action.NONE;
    }

    public float actionProgress(float partial) {
        Action a = action();
        return a.duration <= 0 ? 0 : Mth.clamp((actionAge + partial) / a.duration, 0, 1);
    }

    public boolean isDormant() {
        return entityData.get(DORMANT);
    }

    public boolean isShielded() {
        return entityData.get(SHIELDED);
    }

    public float swingProgress(float partial) {
        return swingTicks <= 0 ? 0 : Math.max(0, (swingTicks - partial) / 12f);
    }

    public float sinkDepth(float partial) {
        return switch (action()) {
            case SINK -> 3.2f * actionProgress(partial);
            case UNDER, WARN -> 3.2f;
            case EMERGE -> 3.2f * (1 - Math.min(1, actionProgress(partial) * 2.2f));
            default -> 0;
        };
    }

    private boolean isBurrowed() {
        Action a = action();
        return a == Action.UNDER || a == Action.WARN || a == Action.SINK && actionTicks < Action.SINK.duration / 2;
    }


    public void sleepAt(BlockPos graveFloor, BlockPos home) {
        this.home = home.immutable();
        setHomeTo(home, (int) LEASH - 6);
        entityData.set(DORMANT, true);
        snapTo(graveFloor.getX() + .5, graveFloor.getY(), graveFloor.getZ() + .5, random.nextFloat() * 360, 0);
        setPersistenceRequired();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                                                  EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        if (home == null) {
            home = blockPosition();
        }
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    private boolean withinLeash(LivingEntity e) {
        return home == null || e.blockPosition().closerThan(home, LEASH);
    }


    @Override
    public void tick() {
        super.tick();
        actionAge++;
        if (swingTicks > 0) {
            swingTicks--;
        }
        if (level().isClientSide()) {
            clientEffects();
            return;
        }
        if (isDormant()) {
            setDeltaMovement(Vec3.ZERO);
            if (tickCount % 10 == 0) {
                Player near = level().getNearestPlayer(getX(), getY() + 3, getZ(), WAKE_RANGE,
                        p -> p instanceof Player pl && !pl.isCreative() && !pl.isSpectator());
                if (near != null) {
                    wake(near);
                }
            }
            return;
        }
        if (action() != Action.NONE) {
            tickAction();
        }
        if (ringTicks > 0) {
            tickRing();
        }
        if (tickCount % 10 == 0) {
            pruneRisen();
        }
        if (!risen.isEmpty() && tickCount % 4 == 0) {
            drawTethers();
        }
    }

    private void clientEffects() {
        if (isDormant() || isInvisible()) {
            return;
        }
        if (tickCount % 4 == 0) {
            Vec3 lantern = lanternPos();
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, lantern.x, lantern.y, lantern.z, 0, .01, 0);
        }
    }

    private Vec3 lanternPos() {
        float yaw = yBodyRot * Mth.DEG_TO_RAD;
        double side = .62;
        return new Vec3(getX() + Mth.cos(yaw) * side, getY() + 1.25, getZ() + Mth.sin(yaw) * side);
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);
        if (isDormant()) {
            return;
        }
        LivingEntity target = getTarget();
        if (target != null && (!target.isAlive() || !withinLeash(target))) {
            setTarget(null);
            target = null;
        }
        if (target == null) {
            if (++noTargetTicks > 100 && tickCount % 20 == 0 && getHealth() < getMaxHealth()) {
                heal(4);
            }
            return;
        }
        noTargetTicks = 0;
        if (shieldNagCooldown > 0) {
            shieldNagCooldown--;
        }
        heaveCooldown--;
        burrowCooldown--;
        raiseCooldown--;
        ringCooldown--;
        if (!phaseTwo && getHealth() <= getMaxHealth() / 2) {
            beginPhaseTwo();
            return;
        }
        if (action() != Action.NONE) {
            return;
        }
        double dist = distanceTo(target);
        if (raiseCooldown <= 0 && risen.size() < 3) {
            startAction(Action.RAISE);
            playSound(ModSounds.SEXTON_RAISE.get(), 2f, 1f);
        } else if (phaseTwo && ringCooldown <= 0 && dist < 11) {
            startAction(Action.RING);
            playSound(ModSounds.SEXTON_HEAVE.get(), 1.5f, .6f);
        } else if (burrowCooldown <= 0 && dist > 6 && onGround()) {
            startAction(Action.SINK);
            playSound(ModSounds.SEXTON_BURROW.get(), 1.6f, 1f);
        } else if (heaveCooldown <= 0 && dist > 4.5 && dist < 22 && hasLineOfSight(target)) {
            startAction(Action.HEAVE);
            playSound(ModSounds.SEXTON_HEAVE.get(), 1.2f, 1f);
        }
    }

    private void startAction(Action action) {
        entityData.set(ACTION, action.ordinal());
        actionTicks = action.duration;
        actionAge = 0;
    }

    private void tickAction() {
        Action a = action();
        LivingEntity target = getTarget();
        if (target != null && a != Action.UNDER && a != Action.WARN) {
            getLookControl().setLookAt(target, 30, 30);
        }
        switch (a) {
            case WAKE -> setPos(getX(), wakeStartY + 3.05 * (1 - actionTicks / (float) a.duration), getZ());
            case UNDER -> tunnelTowards(target);
            case WARN -> {
                if (eruptAt != null && level() instanceof ServerLevel server) {
                    BlockState ground = level().getBlockState(BlockPos.containing(eruptAt).below());
                    server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), eruptAt.x, eruptAt.y + .1, eruptAt.z,
                            6, .7, .05, .7, .05);
                    if (actionTicks % 6 == 0) {
                        playSound(SoundEvents.ROOTED_DIRT_BREAK, 1.4f, .5f);
                    }
                }
            }
            default -> {
            }
        }
        if (--actionTicks > 0) {
            if (a == Action.HEAVE && actionTicks == 6) {
                heave(target);
            } else if (a == Action.RAISE && actionTicks == 8) {
                raiseDead(target);
            } else if (a == Action.RING && actionTicks == 4) {
                slamRing();
            }
            return;
        }
        switch (a) {
            case WAKE -> {
                noPhysics = false;
                setNoGravity(false);
                startAction(Action.NONE);
            }
            case SINK -> {
                setInvisible(true);
                startAction(Action.UNDER);
            }
            case UNDER -> {
                eruptAt = target != null ? target.position() : position();
                startAction(Action.WARN);
            }
            case WARN -> {
                if (eruptAt != null) {
                    snapTo(eruptAt.x, eruptAt.y, eruptAt.z, getYRot(), getXRot());
                }
                setInvisible(false);
                erupt();
                startAction(Action.EMERGE);
            }
            case EMERGE -> {
                burrowCooldown = phaseTwo ? 150 : 220;
                startAction(Action.NONE);
            }
            case PHASE -> {
                raiseCooldown = 0;
                startAction(Action.NONE);
            }
            default -> startAction(Action.NONE);
        }
    }

    private void wake(Player by) {
        entityData.set(DORMANT, false);
        wakeStartY = (float) getY();
        noPhysics = true;
        setNoGravity(true);
        startAction(Action.WAKE);
        setTarget(by);
        if (bossEvent() != null) {
            bossEvent().setVisible(true);
        }
        playSound(ModSounds.SEXTON_WAKE.get(), 3f, 1f);
        if (level() instanceof ServerLevel server) {
            for (ServerPlayer p : server.getPlayers(p -> p.distanceToSqr(this) < 40 * 40)) {
                p.sendOverlayMessage(Component.translatable("message.tfascension.sexton_wakes"));
            }
        }
    }

    private void tunnelTowards(@Nullable LivingEntity target) {
        if (target == null) {
            actionTicks = Math.min(actionTicks, 1);
            return;
        }
        Vec3 to = target.position().subtract(position()).multiply(1, 0, 1);
        double len = to.length();
        if (len < 1.2) {
            actionTicks = Math.min(actionTicks, 1);
            return;
        }
        Vec3 step = to.scale(Math.min(.42, len) / len);
        double nx = getX() + step.x, nz = getZ() + step.z;
        int ground = level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(nx), Mth.floor(nz));
        if (Math.abs(ground - getY()) > 6) {
            ground = (int) getY();
        }
        setPos(nx, ground, nz);
        if (level() instanceof ServerLevel server) {
            BlockState surface = level().getBlockState(BlockPos.containing(nx, ground - 1, nz));
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, surface), nx, ground + .1, nz, 5, .35, .05, .35, .08);
            if (tickCount % 5 == 0) {
                playSound(SoundEvents.ROOTED_DIRT_STEP, 1.2f, .6f);
            }
        }
    }

    private void erupt() {
        level().broadcastEntityEvent(this, EVENT_ERUPT);
        playSound(ModSounds.SEXTON_EMERGE.get(), 2.5f, 1f);
        double radius = 2.8;
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius, 1.5, radius),
                e -> e != this && e.isAlive() && !isRisen(e))) {
            if (e.hurtOrSimulate(damageSources().mobAttack(this), 12)) {
                Vec3 push = e.position().subtract(position()).multiply(1, 0, 1);
                push = push.lengthSqr() < 1.0E-4 ? Vec3.ZERO : push.normalize().scale(.6);
                e.push(push.x, .85, push.z);
                e.hurtMarked = true;
            }
        }
    }

    private void heave(@Nullable LivingEntity target) {
        if (target == null) {
            return;
        }
        int clods = phaseTwo ? 3 : 1;
        for (int i = 0; i < clods; i++) {
            GraveClod clod = new GraveClod(level(), this);
            clod.setPos(getX(), getY() + 2.1, getZ());
            double dx = target.getX() - getX(), dz = target.getZ() - getZ();
            double dy = target.getY(.4) - clod.getY();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            float spread = clods == 1 ? 0 : (i - 1) * 9f;
            Vec3 dir = new Vec3(dx, 0, dz).yRot(spread * Mth.DEG_TO_RAD);
            clod.shoot(dir.x, dy + horizontal * .22, dir.z, 1.25f, 2f);
            level().addFreshEntity(clod);
        }
        playSound(SoundEvents.SHOVEL_FLATTEN, 1.3f, .7f);
        heaveCooldown = phaseTwo ? 50 : 80;
    }

    private void raiseDead(@Nullable LivingEntity target) {
        raiseCooldown = phaseTwo ? 300 : 420;
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        int count = Math.min(phaseTwo ? 3 : 2, 4 - risen.size());
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2, dist = 3 + random.nextDouble() * 4;
            int x = Mth.floor(getX() + Math.cos(angle) * dist), z = Mth.floor(getZ() + Math.sin(angle) * dist);
            int y = server.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (Math.abs(y - getY()) > 5) {
                x = getBlockX();
                z = getBlockZ();
                y = getBlockY();
            }
            Mob mob = random.nextBoolean() ? EntityType.ZOMBIE.create(server, EntitySpawnReason.TRIGGERED) : EntityType.SKELETON.create(server, EntitySpawnReason.TRIGGERED);
            if (mob == null) {
                continue;
            }
            mob.snapTo(x + .5, y, z + .5, random.nextFloat() * 360, 0);
            mob.finalizeSpawn(server, server.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
            if (mob.getType() == EntityType.ZOMBIE) {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SHOVEL));
            }
            mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                mob.setDropChance(slot, 0);
            }
            mob.addTag(RISEN_TAG);
            mob.setPersistenceRequired();
            if (target != null) {
                mob.setTarget(target);
            }
            server.addFreshEntity(mob);
            risen.add(mob.getUUID());
            BlockState ground = server.getBlockState(mob.blockPosition().below());
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), mob.getX(), mob.getY() + .2, mob.getZ(),
                    30, .4, .3, .4, .1);
            server.sendParticles(ParticleTypes.SOUL, mob.getX(), mob.getY() + 1, mob.getZ(), 8, .3, .5, .3, .02);
        }
        entityData.set(SHIELDED, !risen.isEmpty());
    }

    private void pruneRisen() {
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        risen.removeIf(id -> {
            Entity e = server.getEntity(id);
            return e == null || !e.isAlive();
        });
        entityData.set(SHIELDED, !risen.isEmpty());
    }

    private void drawTethers() {
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        Vec3 from = lanternPos();
        for (UUID id : risen) {
            Entity e = server.getEntity(id);
            if (e == null || e.distanceToSqr(this) > 32 * 32) {
                continue;
            }
            Vec3 to = e.position().add(0, e.getBbHeight() * .6, 0);
            Vec3 d = to.subtract(from);
            int steps = Math.max(2, (int) (d.length() * 1.5));
            for (int i = 0; i <= steps; i += 2) {
                Vec3 p = from.add(d.scale(i / (double) steps));
                server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
        }
    }

    private void beginPhaseTwo() {
        phaseTwo = true;
        var speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && !speed.hasModifier(QUICKEN.id())) {
            speed.addPermanentModifier(QUICKEN);
        }
        startAction(Action.PHASE);
        setInvisible(false);
        playSound(ModSounds.SEXTON_PHASE.get(), 3f, 1f);
        if (level() instanceof ServerLevel server) {
            for (ServerPlayer p : server.getPlayers(p -> p.distanceToSqr(this) < 32 * 32 && !p.isSpectator())) {
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 8, 0), this);
                p.sendOverlayMessage(Component.translatable("message.tfascension.sexton_lights_out"));
            }
            server.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.5, getZ(), 40, 1.2, 1, 1.2, .06);
        }
    }

    private void slamRing() {
        ringTicks = RING_TICKS;
        ringCooldown = 160;
        playSound(ModSounds.SEXTON_RING.get(), 2.5f, 1f);
    }

    private static final int RING_TICKS = 30;
    private static final double RING_MAX = 14;

    public float ringRadius() {
        return (float) (1 + (RING_TICKS - ringTicks) * (RING_MAX - 1) / RING_TICKS);
    }

    private void tickRing() {
        ringTicks--;
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        double r = ringRadius();
        int points = (int) (r * 7);
        for (int i = 0; i < points; i++) {
            double a = i * Math.PI * 2 / points;
            server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX() + Math.cos(a) * r, getY() + .15, getZ() + Math.sin(a) * r,
                    1, 0, .05, 0, 0);
        }
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(r + 1, 2, r + 1),
                e -> e != this && e.isAlive() && !isRisen(e) && e.onGround())) {
            double d = Math.sqrt(e.distanceToSqr(getX(), e.getY(), getZ()));
            if (Math.abs(d - r) < .85 && Math.abs(e.getY() - getY()) < 2) {
                if (e.hurtOrSimulate(damageSources().indirectMagic(this, this), 7)) {
                    e.igniteForSeconds(3);
                }
            }
        }
    }


    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (isDormant()) {
            if (!level().isClientSide() && source.getEntity() instanceof Player player && !player.isCreative()) {
                wake(player);
            }
            return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(serverLevel, source, amount);
        }
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (isBurrowed() || action() == Action.WAKE) {
                return false;
            }
            if (!risen.isEmpty()) {
                amount *= SHIELD_FACTOR;
                if (!level().isClientSide() && source.getEntity() instanceof Player player && shieldNagCooldown <= 0) {
                    shieldNagCooldown = 200;
                    player.sendOverlayMessage(Component.translatable("message.tfascension.sexton_shielded"));
                }
            }
        }
        return super.hurtServer(serverLevel, source, amount);
    }

    @Override
    public boolean isPickable() {
        return super.isPickable() && !isBurrowed();
    }

    @Override
    public boolean isPushable() {
        return !isDormant() && !isBurrowed() && super.isPushable();
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        level().broadcastEntityEvent(this, EVENT_SWING);
        playSound(ModSounds.SEXTON_SWING.get(), 1f, .9f + random.nextFloat() * .2f);
        boolean hit = super.doHurtTarget(serverLevel, target);
        if (hit && target instanceof LivingEntity living && phaseTwo) {
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0), this);
        }
        return hit;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_SWING) {
            swingTicks = 12;
        } else if (id == EVENT_ERUPT) {
            BlockState ground = level().getBlockState(blockPosition().below());
            var particle = new BlockParticleOption(ParticleTypes.BLOCK, ground.isAir() ? Blocks.DIRT.defaultBlockState() : ground);
            for (int i = 0; i < 60; i++) {
                double a = random.nextDouble() * Math.PI * 2, s = random.nextDouble() * .5;
                level().addParticle(particle, getX(), getY() + .3, getZ(), Math.cos(a) * s, .3 + random.nextDouble() * .5, Math.sin(a) * s);
            }
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel server) {
            for (UUID id : risen) {
                Entity e = server.getEntity(id);
                if (e != null) {
                    server.sendParticles(ParticleTypes.SOUL, e.getX(), e.getY() + 1, e.getZ(), 12, .3, .5, .3, .03);
                    e.discard();
                }
            }
            risen.clear();
        }
    }


    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Dormant", isDormant());
        tag.putBoolean("PhaseTwo", phaseTwo);
        if (home != null) {
            tag.store("Home", BlockPos.CODEC, home);
        }
        tag.store("Risen", UUIDUtil.CODEC.listOf(), List.copyOf(risen));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(DORMANT, tag.getBooleanOr("Dormant", false));
        phaseTwo = tag.getBooleanOr("PhaseTwo", false);
        home = tag.read("Home", BlockPos.CODEC).orElse(null);
        if (home != null) {
            setHomeTo(home, (int) LEASH - 6);
        }
        risen.clear();
        risen.addAll(tag.read("Risen", UUIDUtil.CODEC.listOf()).orElse(List.of()));
        if (bossEvent() != null) {
            bossEvent().setVisible(!isDormant());
        }
        setInvisible(false);
        noPhysics = false;
        setNoGravity(false);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isDormant() ? null : ModSounds.SEXTON_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SEXTON_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SEXTON_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.GRAVEL_STEP, .6f, .7f);
    }

    public enum Action {
        NONE(0), WAKE(40), HEAVE(18), SINK(16), UNDER(60), WARN(18), EMERGE(14), RAISE(30), RING(22), PHASE(36);

        public final int duration;

        Action(int duration) {
            this.duration = duration;
        }
    }

    private final class BusyGoal extends Goal {
        BusyGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return isDormant() || action() != Action.NONE;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            getNavigation().stop();
            if (action() != Action.WAKE) {
                setDeltaMovement(0, getDeltaMovement().y, 0);
            }
        }
    }

    private final class ReturnHomeGoal extends Goal {
        ReturnHomeGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return home != null && getTarget() == null && !isDormant() && !blockPosition().closerThan(home, 8);
        }

        @Override
        public void tick() {
            if (home != null && getNavigation().isDone()) {
                getNavigation().moveTo(home.getX() + .5, home.getY(), home.getZ() + .5, .9);
            }
        }
    }
}
