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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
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
    private static final EntityDataAccessor<Float> SHIELD = SynchedEntityData.defineId(Fieldweaver.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> REWEAVE = SynchedEntityData.defineId(Fieldweaver.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BARRAGE = SynchedEntityData.defineId(Fieldweaver.class, EntityDataSerializers.INT);

    public static final float MAX_SHIELD = 12.0f;
    public static final int SHIELD_RECHARGE_COOLDOWN = 180;
    public static final int REWEAVE_TICKS = 24;
    public static final int BARRAGE_TICKS = 22;
    public static final double HEAL_RANGE = 15.0;
    public static final float HEAL_AMOUNT = 7.0f;
    public static final int HEAL_COOLDOWN = 90;
    public static final int SHUTTLE_COOLDOWN = 84;
    public static final int BARRAGE_COOLDOWN = 76;
    public static final int SIGIL_COOLDOWN = 110;
    public static final int SIGIL_DELAY = 28;
    public static final double SIGIL_RADIUS = 2.8;
    public static final float SIGIL_DAMAGE = 3.0f;
    public static final double WEAVE_RANGE = 18.0;
    public static final int CAST_TICKS = 12;
    public static final double RECOIL_RANGE = 4.4;
    public static final float RECOIL_DAMAGE = 3.5f;
    public static final int RECOIL_WINDUP = 8;
    public static final int RECOIL_COOLDOWN = 64;

    private int healCooldown = 36, shuttleCooldown = 22, barrageCooldown = 40, sigilCooldown = 34;
    private int launchIn, recoilIn, recoilCooldown = 20, barrageTicks = 0;
    private int shieldRechargeCooldown = 0, reweaveIn = 0;
    private final List<WovenShuttle> activeShuttles = new ArrayList<>(2);
    @Nullable
    private BlockPos openingDoor;
    @Nullable
    private Vec3 pendingSigilPos;
    private int sigilTicksLeft = 0;

    public Fieldweaver(EntityType<? extends Fieldweaver> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        if (getNavigation() instanceof GroundPathNavigation ground) {
            ground.setCanOpenDoors(true);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 42.0)
                .add(Attributes.ARMOR, 5.0)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.FOLLOW_RANGE, 26.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new WeaveGoal());
        goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 6.5f, 1.0, 1.25));
        goalSelector.addGoal(3, new OpenDoorGoal(this, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.85));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16));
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
        builder.define(SHIELD, MAX_SHIELD);
        builder.define(REWEAVE, 0);
        builder.define(BARRAGE, 0);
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

    public float shieldAmount() {
        return entityData.get(SHIELD);
    }

    public boolean hasRunicWard() {
        return shieldAmount() > 0.01f;
    }

    public float reweaveProgress(float partial) {
        int rw = entityData.get(REWEAVE);
        return rw <= 0 ? 0 : Math.max(0, (rw - partial) / REWEAVE_TICKS);
    }

    public float barrageProgress(float partial) {
        int br = entityData.get(BARRAGE);
        return br <= 0 ? 0 : Math.max(0, (br - partial) / BARRAGE_TICKS);
    }

    public void shuttleLanded(WovenShuttle landed) {
        if (!activeShuttles.contains(landed)) {
            activeShuttles.add(landed);
        }
        updateShuttleAwayFlag();
        linkAnchoredShuttles();
    }

    public void onShuttleGone(WovenShuttle gone) {
        activeShuttles.remove(gone);
        updateShuttleAwayFlag();
        linkAnchoredShuttles();
    }

    private void updateShuttleAwayFlag() {
        boolean anyFlying = activeShuttles.stream().anyMatch(s -> s.isAlive() && !s.isAnchored());
        entityData.set(SHUTTLE_AWAY, anyFlying);
    }

    private void linkAnchoredShuttles() {
        List<WovenShuttle> anchored = activeShuttles.stream()
                .filter(s -> s.isAlive() && s.isAnchored())
                .toList();
        if (anchored.size() >= 2) {
            WovenShuttle a = anchored.get(0);
            WovenShuttle b = anchored.get(1);
            if (a.distanceToSqr(b) <= 22 * 22) {
                a.setLinkedShuttleId(b.getId());
                b.setLinkedShuttleId(a.getId());
            }
        } else {
            for (WovenShuttle s : anchored) {
                s.setLinkedShuttleId(-1);
            }
        }
    }

    public void siphonFromShuttle(float amount, Vec3 from) {
        heal(amount);
        if (hasRunicWard()) {
            entityData.set(SHIELD, Math.min(MAX_SHIELD, shieldAmount() + amount * 0.45f));
        }
        if (level() instanceof ServerLevel server) {
            Vec3 to = position().add(0, getBbHeight() * 0.72, 0);
            DustParticleOptions mote = dust(1.2f);
            for (int i = 0; i <= 10; i++) {
                Vec3 p = from.lerp(to, i / 10.0);
                server.sendParticles(mote, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData data) {
        setRuneColor(RuneColor.random(level.getRandom()));
        entityData.set(SHIELD, MAX_SHIELD);
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (hasRunicWard() && tickCount % 2 == 0) {
                double a = tickCount * 0.28;
                double r = 0.82;
                level().addParticle(dust(1.05f), getX() + Math.cos(a) * r, getY() + 1.05 + Math.sin(tickCount * 0.16) * 0.3,
                        getZ() + Math.sin(a) * r, 0, 0.015, 0);
                level().addParticle(dust(0.95f), getX() - Math.cos(a) * r, getY() + 1.05 - Math.sin(tickCount * 0.16) * 0.3,
                        getZ() - Math.sin(a) * r, 0, 0.015, 0);
            }
            return;
        }
        if (entityData.get(CAST) > 0) {
            entityData.set(CAST, entityData.get(CAST) - 1);
        }
        if (entityData.get(PULSE) != recoilIn) {
            entityData.set(PULSE, recoilIn);
        }
        if (entityData.get(REWEAVE) != reweaveIn) {
            entityData.set(REWEAVE, reweaveIn);
        }
        if (entityData.get(BARRAGE) != barrageTicks) {
            entityData.set(BARRAGE, barrageTicks);
        }
        if (recoilIn > 0 && tickCount % 2 == 0 && level() instanceof ServerLevel server) {
            Vec3 p = position().add(0, getBbHeight() * 0.7, 0);
            server.sendParticles(dust(1.4f), p.x, p.y, p.z, 8, 0.42, 0.18, 0.42, 0.02);
        }
        if (launchIn > 0 && tickCount % 2 == 0 && level() instanceof ServerLevel server) {
            Vec3 p = position().add(0, getBbHeight() * 0.85, 0);
            server.sendParticles(dust(1.25f), p.x, p.y, p.z, 5, 0.28, 0.16, 0.28, 0.01);
        }
        if (barrageTicks > 0 && tickCount % 2 == 0 && level() instanceof ServerLevel server) {
            server.sendParticles(dust(1.3f), getX(), getY() + 1.35, getZ(), 5, 0.38, 0.22, 0.38, 0.02);
        }
        if (reweaveIn > 0 && tickCount % 2 == 0 && level() instanceof ServerLevel server) {
            double progress = 1.0 - (reweaveIn / (double) REWEAVE_TICKS);
            double radius = 1.25 - progress * 0.45;
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI * 2 / 8 + tickCount * 0.38;
                server.sendParticles(dust(1.2f), getX() + Math.cos(a) * radius, getY() + 0.35 + progress * 1.45,
                        getZ() + Math.sin(a) * radius, 1, 0, 0.02, 0, 0);
            }
        }
        if (pendingSigilPos != null && level() instanceof ServerLevel server) {
            tickPendingSigil(server);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);
        openCastleDoors();
        if (activeShuttles.removeIf(s -> s == null || !s.isAlive())) {
            updateShuttleAwayFlag();
            linkAnchoredShuttles();
        } else if (activeShuttles.size() >= 2 && tickCount % 8 == 0) {
            linkAnchoredShuttles();
        }

        if (sigilCooldown > 0) {
            sigilCooldown--;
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
                releasePulse(focus);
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
                reweaveIn = 0;
                barrageTicks = 0;
                beginRecoil(close);
                return;
            }
        }

        if (reweaveIn > 0) {
            getNavigation().stop();
            if (--reweaveIn == 0) {
                completeAegisReweave();
            }
            return;
        }

        if (!hasRunicWard()) {
            if (shieldRechargeCooldown > 0) {
                shieldRechargeCooldown--;
            } else if (launchIn <= 0 && barrageTicks <= 0) {
                beginAegisReweave();
                return;
            }
        }

        if (barrageTicks > 0) {
            getNavigation().stop();
            LivingEntity target = getTarget();
            if (target != null && target.isAlive()) {
                lookAt(target, 360, 360);
                if (barrageTicks == 15 || barrageTicks == 10 || barrageTicks == 5) {
                    fireLoomBolt(target, barrageTicks == 10 ? 0.0f : (barrageTicks == 15 ? -0.13f : 0.13f));
                }
            }
            barrageTicks--;
            return;
        }

        if (launchIn > 0) {
            getNavigation().stop();
            LivingEntity target = getTarget();
            if (target != null) {
                lookAt(target, 360, 360);
            }
            if (--launchIn == 0 && target != null && target.isAlive()) {
                if (activeShuttles.isEmpty()) {
                    throwTwinShuttles(target);
                } else {
                    throwShuttle(target, 16.0f);
                }
            }
            return;
        }

        if (--healCooldown <= 0) {
            healCooldown = tryHeal() != null ? HEAL_COOLDOWN : 24;
        }

        LivingEntity target = getTarget();
        if (target != null && target.isAlive() && distanceToSqr(target) < WEAVE_RANGE * WEAVE_RANGE && hasLineOfSight(target)) {
            if (sigilCooldown <= 0 && pendingSigilPos == null && distanceToSqr(target) < 13.5 * 13.5 && distanceToSqr(target) > 3.2 * 3.2) {
                if (weaveSnareSigil(target)) {
                    sigilCooldown = SIGIL_COOLDOWN;
                } else {
                    sigilCooldown = 30;
                }
            }

            if (--shuttleCooldown <= 0 && activeShuttles.size() < 2) {
                if (beginWeave(target)) {
                    shuttleCooldown = SHUTTLE_COOLDOWN;
                    return;
                }
                shuttleCooldown = 20;
            }

            if (--barrageCooldown <= 0) {
                beginArcaneBarrage(target);
                barrageCooldown = BARRAGE_COOLDOWN;
                return;
            }
        } else {
            if (shuttleCooldown > 18) shuttleCooldown--;
            if (barrageCooldown > 22) barrageCooldown--;
        }
    }

    private void beginArcaneBarrage(LivingEntity target) {
        barrageTicks = BARRAGE_TICKS;
        entityData.set(BARRAGE, BARRAGE_TICKS);
        entityData.set(CAST, BARRAGE_TICKS);
        getNavigation().stop();
        lookAt(target, 360, 360);
        playSound(ModSounds.FIELDWEAVER_WEAVE.get(), 0.95f, 1.45f);
    }

    private void fireLoomBolt(LivingEntity target, float sideOffset) {
        Vec3 from = position().add(0, getBbHeight() * 0.76, 0);
        Vec3 lead = target.getEyePosition().add(target.getDeltaMovement().multiply(1, 0, 1).scale(2.5));
        Vec3 dir = lead.subtract(from);
        if (dir.lengthSqr() < 1.0E-4) {
            return;
        }
        dir = dir.normalize();
        Vec3 side = new Vec3(-dir.z, 0, dir.x);
        if (side.lengthSqr() > 1.0E-4) {
            side = side.normalize();
            from = from.add(side.scale(sideOffset * 3.0));
            dir = dir.add(side.scale(sideOffset)).normalize();
        }
        RegentBolt bolt = new RegentBolt(level(), this, runeColor());
        bolt.setPos(from.x, from.y, from.z);
        bolt.shoot(dir.x, dir.y, dir.z, 0.95f, 0.6f);
        level().addFreshEntity(bolt);
        playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.85f, 1.75f);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(dust(1.3f), from.x, from.y, from.z, 6, 0.14, 0.14, 0.14, 0.03);
        }
    }

    private boolean weaveSnareSigil(LivingEntity target) {
        if (!(level() instanceof ServerLevel server)) {
            return false;
        }
        pendingSigilPos = target.position().add(target.getDeltaMovement().multiply(1, 0, 1).scale(3.0));
        sigilTicksLeft = SIGIL_DELAY;
        entityData.set(CAST, 12);
        playSound(ModSounds.FIELDWEAVER_WEAVE.get(), 0.95f, 0.9f);
        playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.85f, 1.35f);

        Vec3 from = position().add(0, getBbHeight() * 0.78, 0);
        DustParticleOptions mote = dust(1.3f);
        for (int i = 0; i <= 14; i++) {
            Vec3 p = from.lerp(pendingSigilPos.add(0, 0.15, 0), i / 14.0);
            server.sendParticles(mote, p.x, p.y, p.z, 1, 0.04, 0.04, 0.04, 0);
        }

        for (LivingEntity ally : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(12.0),
                e -> e.isAlive() && e != this && e.getType().builtInRegistryHolder().is(ModTags.CASTLE_GARRISON))) {
            ally.addEffect(new MobEffectInstance(MobEffects.SPEED, 70, 0), this);
            ally.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 70, 0), this);
            Vec3 toAlly = ally.position().add(0, ally.getBbHeight() * 0.6, 0);
            for (int i = 0; i <= 10; i++) {
                Vec3 p = from.lerp(toAlly, i / 10.0);
                server.sendParticles(mote, p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0);
            }
        }
        return true;
    }

    private void tickPendingSigil(ServerLevel server) {
        if (pendingSigilPos == null) {
            return;
        }
        sigilTicksLeft--;
        double frac = Math.max(0.0, sigilTicksLeft / (double) SIGIL_DELAY);
        if (sigilTicksLeft > 0) {
            if (sigilTicksLeft % 2 == 0) {
                DustParticleOptions outer = dust(1.35f);
                DustParticleOptions inner = dust(1.1f);
                int pts = 20;
                double spin = (SIGIL_DELAY - sigilTicksLeft) * 0.18;
                double shrinkR = Math.max(0.45, SIGIL_RADIUS * frac);
                for (int i = 0; i < pts; i++) {
                    double a = i * Math.PI * 2 / pts + spin;
                    server.sendParticles(outer,
                            pendingSigilPos.x + Math.cos(a) * SIGIL_RADIUS,
                            pendingSigilPos.y + 0.12,
                            pendingSigilPos.z + Math.sin(a) * SIGIL_RADIUS,
                            1, 0, 0, 0, 0);
                    if (i % 2 == 0) {
                        server.sendParticles(inner,
                                pendingSigilPos.x + Math.cos(-a) * shrinkR,
                                pendingSigilPos.y + 0.18,
                                pendingSigilPos.z + Math.sin(-a) * shrinkR,
                                1, 0, 0.02, 0, 0);
                    }
                }
            }
            if (sigilTicksLeft == 8) {
                playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.9f, 1.9f);
            }
            return;
        }

        Vec3 c = pendingSigilPos;
        pendingSigilPos = null;
        DustParticleOptions burst = dust(1.6f);
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI * 2 / 24;
            server.sendParticles(burst, c.x + Math.cos(a) * SIGIL_RADIUS * 0.75, c.y + 0.25, c.z + Math.sin(a) * SIGIL_RADIUS * 0.75,
                    1, 0, 0.18, 0, 0.04);
        }
        server.sendParticles(ParticleTypes.END_ROD, c.x, c.y + 0.6, c.z, 12, 0.6, 0.5, 0.6, 0.05);
        playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 0.9f, 1.45f);

        AABB box = new AABB(c.x - SIGIL_RADIUS, c.y - 1.0, c.z - SIGIL_RADIUS,
                c.x + SIGIL_RADIUS, c.y + 2.4, c.z + SIGIL_RADIUS);
        for (LivingEntity foe : level().getEntitiesOfClass(LivingEntity.class, box, this::isThreat)) {
            double dx = foe.getX() - c.x;
            double dz = foe.getZ() - c.z;
            if (dx * dx + dz * dz > SIGIL_RADIUS * SIGIL_RADIUS) {
                continue;
            }
            foe.hurtOrSimulate(damageSources().mobAttack(this), SIGIL_DAMAGE);
            foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 1), this);
            foe.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0), this);
            switch (runeColor()) {
                case YELLOW -> foe.igniteForSeconds(2);
                case BLUE -> foe.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 60, 0), this);
                case PINK -> {
                    foe.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0), this);
                    siphonFromShuttle(2.0f, foe.position().add(0, 1.0, 0));
                }
                case VIOLET -> foe.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 14, 0), this);
            }
        }
    }

    private void beginAegisReweave() {
        reweaveIn = REWEAVE_TICKS;
        entityData.set(REWEAVE, REWEAVE_TICKS);
        entityData.set(CAST, REWEAVE_TICKS);
        getNavigation().stop();
        playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0f, 1.25f);
    }

    private void completeAegisReweave() {
        entityData.set(SHIELD, MAX_SHIELD);
        playSound(SoundEvents.BEACON_ACTIVATE, 0.75f, 1.55f);
        if (level() instanceof ServerLevel server) {
            DustParticleOptions mote = dust(1.6f);
            for (int i = 0; i < 22; i++) {
                double a = i * Math.PI * 2 / 22;
                server.sendParticles(mote, getX() + Math.cos(a) * 1.0, getY() + 1.1, getZ() + Math.sin(a) * 1.0, 1, 0, 0.05, 0, 0.02);
            }
            server.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.15, getZ(), 14, 0.45, 0.5, 0.45, 0.06);
        }
    }

    private void openCastleDoors() {
        if (openingDoor != null) {
            BlockState waited = level().getBlockState(openingDoor);
            if (!(waited.getBlock() instanceof CastleDoorBlock) || waited.getValue(CastleDoorBlock.VANISHED)) {
                openingDoor = null;
                if (launchIn <= 0 && barrageTicks <= 0) {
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
        if (blocked && horizontalCollision && launchIn <= 0 && barrageTicks <= 0) {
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
        playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.9f, 1.85f);
    }

    private void releasePulse(@Nullable LivingEntity focus) {
        playSound(SoundEvents.EVOKER_CAST_SPELL, 1.0f, 1.35f);
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        DustParticleOptions mote = dust(1.55f);
        for (int ring = 1; ring <= 3; ring++) {
            double radius = ring * RECOIL_RANGE / 3.0;
            int points = 10 + ring * 4;
            for (int i = 0; i < points; i++) {
                double a = i * Math.PI * 2 / points;
                server.sendParticles(mote, getX() + Math.cos(a) * radius, getY() + 0.95, getZ() + Math.sin(a) * radius, 1, 0, 0.06, 0, 0.02);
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
            foe.hurtOrSimulate(damageSources().mobAttack(this), RECOIL_DAMAGE);
            double near = 1 - Math.min(1, dist / RECOIL_RANGE);
            double strength = 0.85 + near * 0.55;
            foe.push(dir.x * strength, 0.22 + near * 0.22, dir.z * strength);
            foe.hurtMarked = true;
            foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0), this);
        }

        if (focus != null) {
            phaseStepAway(server, focus);
            if (pendingSigilPos == null && sigilCooldown <= 35) {
                weaveSnareSigil(focus);
                sigilCooldown = SIGIL_COOLDOWN;
            }
        }
    }

    private void phaseStepAway(ServerLevel server, LivingEntity threat) {
        Vec3 away = position().subtract(threat.position());
        away = new Vec3(away.x, 0, away.z);
        if (away.lengthSqr() < 1.0E-4) {
            away = Vec3.directionFromRotation(0, getYRot() + 180f);
        } else {
            away = away.normalize();
        }
        Vec3 origin = position();
        for (double dist : new double[]{6.0, 4.8, 3.6}) {
            for (float angleDeg : new float[]{0f, 35f, -35f, 70f, -70f}) {
                Vec3 dir = away.yRot(angleDeg * ((float) Math.PI / 180f));
                double tx = getX() + dir.x * dist;
                double tz = getZ() + dir.z * dist;
                if (randomTeleport(tx, getY(), tz, true)) {
                    DustParticleOptions mote = dust(1.4f);
                    Vec3 dest = position();
                    for (int i = 0; i <= 16; i++) {
                        Vec3 p = origin.add(0, 1.0, 0).lerp(dest.add(0, 1.0, 0), i / 16.0);
                        server.sendParticles(mote, p.x, p.y, p.z, 2, 0.14, 0.28, 0.14, 0.01);
                    }
                    lookAt(threat, 360, 360);
                    playSound(ModSounds.FIELDWEAVER_WEAVE.get(), 0.9f, 1.85f);
                    return;
                }
            }
        }
    }

    private boolean beginWeave(LivingEntity target) {
        launchIn = CAST_TICKS;
        entityData.set(CAST, CAST_TICKS);
        getNavigation().stop();
        lookAt(target, 360, 360);
        playSound(ModSounds.FIELDWEAVER_WEAVE.get(), 0.9f, 1.15f);
        return true;
    }

    private void throwTwinShuttles(LivingEntity target) {
        throwShuttle(target, -18.0f);
        throwShuttle(target, 18.0f);
    }

    private boolean throwShuttle(LivingEntity target, float yawOffsetDeg) {
        Vec3 flat = target.position().subtract(position());
        flat = new Vec3(flat.x, 0, flat.z);
        if (flat.lengthSqr() < 1.0E-4) {
            flat = Vec3.directionFromRotation(0, getYRot());
        } else {
            flat = flat.normalize();
        }
        Vec3 from = position().add(0, getBbHeight() * 0.72, 0).add(flat.scale(0.85));
        Vec3 aim = target.getEyePosition().add(target.getDeltaMovement().multiply(1, 0, 1).scale(3.5));
        Vec3 dir = aim.subtract(from);
        if (dir.lengthSqr() < 1.0E-4) {
            return false;
        }
        if (yawOffsetDeg != 0f) {
            dir = dir.yRot(yawOffsetDeg * ((float) Math.PI / 180f));
        }
        WovenShuttle thrown = new WovenShuttle(level(), this);
        thrown.setPos(from.x, from.y, from.z);
        thrown.shoot(dir.x, dir.y, dir.z, WovenShuttle.SPEED, 0.25f);
        level().addFreshEntity(thrown);
        activeShuttles.add(thrown);
        updateShuttleAwayFlag();
        entityData.set(CAST, 8);
        playSound(ModSounds.FIELDWEAVER_WEAVE.get(), 1f, 1.65f);
        return true;
    }

    @Nullable
    public LivingEntity tryHeal() {
        LivingEntity patient = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(HEAL_RANGE),
                        e -> e.isAlive() && e != this && e.getType().builtInRegistryHolder().is(ModTags.CASTLE_GARRISON) && e.getHealth() < e.getMaxHealth())
                .stream().min(Comparator.comparingDouble(e -> e.getHealth() / e.getMaxHealth())).orElse(null);

        if (patient == null && getHealth() < getMaxHealth() * 0.72f) {
            heal(4.5f);
            entityData.set(CAST, CAST_TICKS);
            playSound(ModSounds.FIELDWEAVER_HEAL.get(), 0.9f, 1.2f);
            if (level() instanceof ServerLevel server) {
                server.sendParticles(dust(1.35f), getX(), getY() + 1.1, getZ(), 16, 0.45, 0.55, 0.45, 0.02);
            }
            return this;
        }
        if (patient == null) {
            return null;
        }
        patient.heal(HEAL_AMOUNT);
        patient.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 80, 0), this);
        patient.addEffect(new MobEffectInstance(MobEffects.SPEED, 70, 0), this);
        if (hasRunicWard()) {
            entityData.set(SHIELD, Math.min(MAX_SHIELD, shieldAmount() + 2.5f));
        }
        entityData.set(CAST, CAST_TICKS);
        playSound(ModSounds.FIELDWEAVER_HEAL.get(), 1.05f, 1.05f);
        if (level() instanceof ServerLevel server) {
            Vec3 from = position().add(0, getBbHeight() * 0.8, 0), to = patient.position().add(0, patient.getBbHeight() * 0.6, 0);
            DustParticleOptions mote = dust(1.3f);
            for (int i = 0; i <= 18; i++) {
                Vec3 p = from.lerp(to, i / 18.0);
                server.sendParticles(mote, p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0);
            }
            server.sendParticles(mote, to.x, to.y, to.z, 12, 0.35, 0.45, 0.35, 0.02);
        }
        return patient;
    }

    private DustParticleOptions dust(float scale) {
        Vector3f colour = colour();
        return new DustParticleOptions(ARGB.colorFromFloat(1f, colour.x(), colour.y(), colour.z()), scale);
    }

    private DeferredBlock<Block> legacyForceField() {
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

    private void interruptFlight() {
        launchIn = 0;
        reweaveIn = 0;
        barrageTicks = 0;
        pendingSigilPos = null;
        sigilTicksLeft = 0;
        entityData.set(CAST, 0);
        entityData.set(REWEAVE, 0);
        entityData.set(BARRAGE, 0);
        for (WovenShuttle s : List.copyOf(activeShuttles)) {
            if (s.isAlive() && !s.isAnchored()) {
                s.unravel();
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (!level().isClientSide() && hasRunicWard() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && amount > 0f) {
            float current = shieldAmount();
            float absorbed = Math.min(current, amount);
            float remainingShield = current - absorbed;
            float overflow = amount - absorbed;
            entityData.set(SHIELD, remainingShield);

            if (level() instanceof ServerLevel server) {
                server.sendParticles(dust(1.45f), getX(), getY() + 1.1, getZ(),
                        remainingShield <= 0.01f ? 32 : 12, 0.5, 0.6, 0.5, 0.05);
            }
            if (remainingShield <= 0.01f) {
                entityData.set(SHIELD, 0f);
                shieldRechargeCooldown = SHIELD_RECHARGE_COOLDOWN;
                playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.1f, 0.85f);
                playSound(SoundEvents.GLASS_BREAK, 0.85f, 1.3f);
                interruptFlight();
                if (overflow > 0.1f) {
                    return super.hurtServer(serverLevel, source, overflow);
                }
                return true;
            } else {
                playSound(SoundEvents.AMETHYST_BLOCK_HIT, 1.0f, 1.5f);
                if (source.getEntity() instanceof LivingEntity attacker && isThreat(attacker)) {
                    setLastHurtByMob(attacker);
                }
                return true;
            }
        }

        boolean hurt = super.hurtServer(serverLevel, source, amount);
        if (hurt && amount >= 4.0f) {
            interruptFlight();
        }
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide()) {
            dropAllShuttles();
        }
        super.die(source);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide() && reason.shouldDestroy()) {
            dropAllShuttles();
        }
        super.remove(reason);
    }

    private void dropAllShuttles() {
        launchIn = 0;
        reweaveIn = 0;
        barrageTicks = 0;
        pendingSigilPos = null;
        sigilTicksLeft = 0;
        for (WovenShuttle s : List.copyOf(activeShuttles)) {
            if (s != null && s.isAlive()) {
                s.unravel();
            }
        }
        activeShuttles.clear();
        entityData.set(SHUTTLE_AWAY, false);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Rune", runeColor().name().toLowerCase());
        tag.putBoolean("Weaving", shuttleAway());
        tag.putFloat("RunicShield", shieldAmount());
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
        entityData.set(SHIELD, Math.min(MAX_SHIELD, tag.getFloatOr("RunicShield", MAX_SHIELD)));
        List<Long> flat = tag.read("Wall", TemporaryBlocks.CODEC).orElse(List.of());
        if (!flat.isEmpty()) {
            Block field = legacyForceField().get();
            for (int i = 0; i + 1 < flat.size(); i += 2) {
                BlockPos pos = BlockPos.of(flat.get(i));
                if (level().isLoaded(pos) && level().getBlockState(pos).is(field)) {
                    level().removeBlock(pos, false);
                }
            }
        }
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
            return launchIn > 0 || recoilIn > 0 || reweaveIn > 0 || barrageTicks > 0;
        }

        @Override
        public boolean canContinueToUse() {
            return launchIn > 0 || recoilIn > 0 || reweaveIn > 0 || barrageTicks > 0;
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
