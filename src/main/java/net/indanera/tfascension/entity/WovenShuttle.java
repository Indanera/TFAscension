package net.indanera.tfascension.entity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.indanera.tfascension.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class WovenShuttle extends ThrowableProjectile {
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(WovenShuttle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ANCHORED = SynchedEntityData.defineId(WovenShuttle.class, EntityDataSerializers.BOOLEAN);

    public static final float DAMAGE = 4;
    public static final double RADIUS = 1.9;
    public static final int FLIGHT_TICKS = 16;
    public static final int ANCHOR_TICKS = 50;
    public static final float SPEED = 0.62f;
    private static final int SLOW_TICKS = 25;

    private int flightLeft = FLIGHT_TICKS;
    private int anchorLeft = ANCHOR_TICKS;
    private final Set<UUID> caught = new HashSet<>();

    public WovenShuttle(EntityType<? extends WovenShuttle> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public WovenShuttle(Level level, Fieldweaver owner) {
        this(ModEntities.WOVEN_SHUTTLE.get(), level);
        setOwner(owner);
        setRuneColor(owner.runeColor());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(COLOR, RuneColor.VIOLET.ordinal());
        builder.define(ANCHORED, false);
    }

    public RuneColor runeColor() {
        return RuneColor.byId(entityData.get(COLOR));
    }

    public void setRuneColor(RuneColor color) {
        entityData.set(COLOR, color.ordinal());
    }

    public boolean isAnchored() {
        return entityData.get(ANCHORED);
    }

    @Override
    protected double getDefaultGravity() {
        return 0;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        if (isAnchored() || entity instanceof WovenShuttle || !(entity instanceof LivingEntity living) || !isFoe(living)) {
            return false;
        }
        return super.canHitEntity(entity);
    }

    @Override
    public void tick() {
        if (isAnchored()) {
            setDeltaMovement(Vec3.ZERO);
            baseTick();
            if (level() instanceof ServerLevel server) {
                tickAnchor(server);
            }
            return;
        }
        super.tick();
        if (level() instanceof ServerLevel server && !isAnchored()) {
            if (--flightLeft <= 0) {
                unravel();
            } else if (tickCount % 2 == 0) {
                thread(server, 8);
                server.sendParticles(dust(1.1f), getX(), getY(), getZ(), 2, 0.05, 0.05, 0.05, 0);
            }
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        if (isAnchored()) {
            return;
        }
        Vec3 loc = hit.getLocation();
        if (hit instanceof BlockHitResult block) {
            Direction dir = block.getDirection();
            loc = loc.add(dir.getStepX() * 0.3, dir.getStepY() * 0.3, dir.getStepZ() * 0.3);
        }
        anchorAt(loc);
        if (!level().isClientSide() && hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity living) {
            sting(living);
        }
    }

    private void anchorAt(Vec3 loc) {
        setDeltaMovement(Vec3.ZERO);
        setPos(loc.x, loc.y, loc.z);
        entityData.set(ANCHORED, true);
        if (level().isClientSide()) {
            return;
        }
        anchorLeft = ANCHOR_TICKS;
        playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.8f, 1.45f);
        if (getOwner() instanceof Fieldweaver weaver) {
            weaver.shuttleLanded(this);
        }
        if (level() instanceof ServerLevel server) {
            ring(server);
        }
    }

    private void tickAnchor(ServerLevel server) {
        Entity owner = getOwner();
        if (owner instanceof LivingEntity living && !living.isAlive()) {
            unravel();
            return;
        }
        if (owner == null && tickCount > 10) {
            unravel();
            return;
        }
        if (--anchorLeft <= 0) {
            unravel();
            return;
        }
        if (anchorLeft % 3 == 0) {
            ring(server);
            if (owner != null && distanceToSqr(owner) < 16 * 16) {
                thread(server, 5);
            }
        }
        for (LivingEntity foe : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(RADIUS, 1.6, RADIUS), this::isFoe)) {
            if (!clearLine(foe)) {
                continue;
            }
            Vec3 flat = new Vec3(getX() - foe.getX(), 0, getZ() - foe.getZ());
            double dist = flat.length();
            if (dist > 0.3 && dist < RADIUS) {
                Vec3 vel = foe.getDeltaMovement();
                Vec3 inward = flat.scale(0.18 / dist);
                foe.setDeltaMovement(vel.x * 0.86 + inward.x, vel.y, vel.z * 0.86 + inward.z);
                foe.hurtMarked = true;
            }
            if (dist < RADIUS) {
                sting(foe);
            }
        }
    }

    private boolean isFoe(LivingEntity living) {
        if (!living.isAlive() || living.isSpectator() || CastleAlliance.isMember(living) || living instanceof ImprisonedSoul) {
            return false;
        }
        if (living instanceof Player player) {
            return !player.isCreative();
        }
        return living instanceof Enemy;
    }

    private boolean clearLine(LivingEntity foe) {
        Vec3 from = position();
        Vec3 to = foe.getEyePosition();
        return level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
    }

    private void sting(LivingEntity living) {
        if (!caught.add(living.getUUID()) || !(level() instanceof ServerLevel)) {
            return;
        }
        living.hurtOrSimulate(damageSources().thrown(this, getOwner()), DAMAGE);
        living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOW_TICKS, 0), this);
    }

    private void ring(ServerLevel server) {
        DustParticleOptions dust = dust(1.25f);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI * 2 / 12 + tickCount * 0.18;
            double x = getX() + Math.cos(a) * RADIUS;
            double z = getZ() + Math.sin(a) * RADIUS;
            server.sendParticles(dust, x, getY(), z, 1, 0, 0, 0, 0);
        }
    }

    private void thread(ServerLevel server, int steps) {
        if (!(getOwner() instanceof LivingEntity living)) {
            return;
        }
        Vec3 from = living.position().add(0, living.getBbHeight() * 0.75, 0);
        Vec3 to = position().add(0, 0.15, 0);
        DustParticleOptions dust = dust(0.9f);
        for (int i = 0; i <= steps; i++) {
            Vec3 p = from.lerp(to, i / (double) steps);
            server.sendParticles(dust, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
    }

    private DustParticleOptions dust(float scale) {
        int rgb = runeColor().rgb();
        return new DustParticleOptions(ARGB.colorFromFloat(1f, (rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f), scale);
    }

    public void unravel() {
        if (!isAlive()) {
            return;
        }
        if (level() instanceof ServerLevel server) {
            server.sendParticles(dust(1.4f), getX(), getY() + 0.2, getZ(), 18, 0.4, 0.3, 0.4, 0.02);
            playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 0.55f, 1.6f);
        }
        if (getOwner() instanceof Fieldweaver weaver) {
            weaver.onShuttleGone(this);
        }
        discard();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Color", runeColor().ordinal());
        tag.putBoolean("Anchored", isAnchored());
        tag.putInt("Flight", flightLeft);
        tag.putInt("Anchor", anchorLeft);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setRuneColor(RuneColor.byId(tag.getIntOr("Color", RuneColor.VIOLET.ordinal())));
        entityData.set(ANCHORED, tag.getBooleanOr("Anchored", false));
        flightLeft = tag.getIntOr("Flight", FLIGHT_TICKS);
        anchorLeft = tag.getIntOr("Anchor", ANCHOR_TICKS);
    }
}
