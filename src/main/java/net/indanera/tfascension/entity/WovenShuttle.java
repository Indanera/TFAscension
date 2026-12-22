package net.indanera.tfascension.entity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import net.indanera.tfascension.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class WovenShuttle extends ThrowableProjectile {
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(WovenShuttle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ANCHORED = SynchedEntityData.defineId(WovenShuttle.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> LINKED_ID = SynchedEntityData.defineId(WovenShuttle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SNAP_WARNING = SynchedEntityData.defineId(WovenShuttle.class, EntityDataSerializers.BOOLEAN);

    public static final float DAMAGE = 4.0f;
    public static final float PULSE_DAMAGE = 1.5f;
    public static final float SNAP_DAMAGE = 4.5f;
    public static final float BEAM_DAMAGE = 3.0f;
    public static final double RADIUS = 2.5;
    public static final int FLIGHT_TICKS = 22;
    public static final int ANCHOR_TICKS = 72;
    public static final int SNAP_WARN_TICKS = 18;
    public static final float SPEED = 0.85f;
    private static final int PULSE_INTERVAL = 24;

    private int flightLeft = FLIGHT_TICKS;
    private int anchorLeft = ANCHOR_TICKS;
    private int pulseTick = 12;
    private final Set<UUID> directHit = new HashSet<>();
    private final Map<UUID, Integer> beamZapCooldown = new HashMap<>();

    public WovenShuttle(EntityType<? extends WovenShuttle> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public WovenShuttle(Level level, Fieldweaver owner) {
        this(ModEntities.WOVEN_SHUTTLE, level);
        setOwner(owner);
        setRuneColor(owner.runeColor());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(COLOR, RuneColor.VIOLET.ordinal());
        builder.define(ANCHORED, false);
        builder.define(LINKED_ID, -1);
        builder.define(SNAP_WARNING, false);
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

    public int linkedShuttleId() {
        return entityData.get(LINKED_ID);
    }

    public void setLinkedShuttleId(int id) {
        entityData.set(LINKED_ID, id);
    }

    public boolean isSnapWarning() {
        return entityData.get(SNAP_WARNING);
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
                anchorAt(position());
            } else if (tickCount % 2 == 0) {
                thread(server, 8);
                server.sendParticles(dust(1.25f), getX(), getY(), getZ(), 2, 0.06, 0.06, 0.06, 0);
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
            loc = loc.add(dir.getStepX() * 0.35, dir.getStepY() * 0.35, dir.getStepZ() * 0.35);
        }
        anchorAt(loc);
        if (!level().isClientSide() && hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity living) {
            directImpact(living);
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
        pulseTick = 12;
        playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.95f, 1.45f);
        if (getOwner() instanceof Fieldweaver weaver) {
            weaver.shuttleLanded(this);
        }
        if (level() instanceof ServerLevel server) {
            ring(server, RADIUS);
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
            snapDetonate(server);
            return;
        }
        if (anchorLeft == SNAP_WARN_TICKS) {
            entityData.set(SNAP_WARNING, true);
            playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0f, 1.85f);
        }
        if (anchorLeft <= SNAP_WARN_TICKS) {
            double shrink = RADIUS * Math.max(0.2, anchorLeft / (double) SNAP_WARN_TICKS);
            if (anchorLeft % 2 == 0) {
                ring(server, shrink);
                for (int y = 0; y < 5; y++) {
                    server.sendParticles(dust(1.65f), getX(), getY() + 0.3 + y * 0.55, getZ(), 2, 0.12, 0.1, 0.12, 0.02);
                }
            }
        } else if (anchorLeft % 3 == 0) {
            ring(server, RADIUS);
            if (owner != null && distanceToSqr(owner) < 20 * 20) {
                thread(server, 6);
            }
        }

        tickLinkedBeam(server);

        boolean doPulse = --pulseTick <= 0;
        if (doPulse) {
            pulseTick = PULSE_INTERVAL;
        }

        for (LivingEntity foe : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(RADIUS, 1.9, RADIUS), this::isFoe)) {
            if (!clearLine(foe)) {
                continue;
            }
            Vec3 flat = new Vec3(getX() - foe.getX(), 0, getZ() - foe.getZ());
            double dist = flat.length();
            if (dist > 0.35 && dist < RADIUS) {
                Vec3 vel = foe.getDeltaMovement();
                Vec3 inward = flat.scale(0.18 / dist);
                foe.setDeltaMovement(vel.x * 0.85 + inward.x, vel.y, vel.z * 0.85 + inward.z);
                foe.hurtMarked = true;
            }
            if (dist < RADIUS && doPulse) {
                pulseSting(server, foe);
            }
        }
    }

    private void tickLinkedBeam(ServerLevel server) {
        int partnerId = linkedShuttleId();
        if (partnerId < 0) {
            return;
        }
        Entity entity = level().getEntity(partnerId);
        if (entity == null && tickCount < 10) {
            return;
        }
        if (!(entity instanceof WovenShuttle partner) || !partner.isAlive() || !partner.isAnchored()) {
            setLinkedShuttleId(-1);
            return;
        }
        if (getId() > partner.getId()) {
            return;
        }
        Vec3 a = position().add(0, 0.35, 0);
        Vec3 b = partner.position().add(0, 0.35, 0);
        Vec3 ab = b.subtract(a);
        double lenSqr = ab.lengthSqr();
        if (lenSqr < 0.25 || lenSqr > 24 * 24) {
            return;
        }
        if (tickCount % 2 == 0) {
            int steps = Math.max(10, (int) (Math.sqrt(lenSqr) * 4.0));
            DustParticleOptions mote = dust(1.3f);
            for (int i = 1; i < steps; i++) {
                Vec3 p = a.lerp(b, i / (double) steps);
                server.sendParticles(mote, p.x, p.y, p.z, 1, 0.04, 0.05, 0.04, 0);
            }
        }
        beamZapCooldown.entrySet().removeIf(entry -> {
            entry.setValue(entry.getValue() - 1);
            return entry.getValue() <= 0;
        });

        AABB segBox = new AABB(a, b).inflate(1.2, 1.5, 1.2);
        for (LivingEntity foe : level().getEntitiesOfClass(LivingEntity.class, segBox, this::isFoe)) {
            if (beamZapCooldown.containsKey(foe.getUUID())) {
                continue;
            }
            Vec3 p = foe.position().add(0, foe.getBbHeight() * 0.5, 0);
            double t = Math.max(0.0, Math.min(1.0, p.subtract(a).dot(ab) / lenSqr));
            Vec3 closest = a.add(ab.scale(t));
            if (p.distanceToSqr(closest) <= 1.0 * 1.0) {
                beamZapCooldown.put(foe.getUUID(), 20);
                foe.hurtOrSimulate(damageSources().thrown(this, getOwner()), BEAM_DAMAGE);
                Vec3 push = new Vec3(p.x - closest.x, 0, p.z - closest.z);
                if (push.lengthSqr() < 1.0E-4) {
                    push = new Vec3(-ab.z, 0, ab.x);
                }
                push = push.normalize();
                foe.push(push.x * 0.52, 0.22, push.z * 0.52);
                foe.hurtMarked = true;
                foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 35, 0), this);
                applyRuneEffect(server, foe, false);
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, closest.x, closest.y, closest.z, 10, 0.25, 0.25, 0.25, 0.06);
                server.sendParticles(dust(1.5f), closest.x, closest.y, closest.z, 14, 0.25, 0.25, 0.25, 0.04);
                playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.05f, 1.95f);
            }
        }
    }

    private void snapDetonate(ServerLevel server) {
        double blastRadius = RADIUS + 0.45;
        float dmg = runeColor() == RuneColor.YELLOW ? SNAP_DAMAGE + 1.0f : SNAP_DAMAGE;
        DustParticleOptions mote = dust(1.75f);
        for (int i = 0; i < 28; i++) {
            double a = i * Math.PI * 2 / 28;
            server.sendParticles(mote, getX() + Math.cos(a) * blastRadius * 0.85, getY() + 0.4, getZ() + Math.sin(a) * blastRadius * 0.85,
                    1, 0, 0.1, 0, 0.03);
        }
        for (int y = 0; y < 7; y++) {
            server.sendParticles(mote, getX(), getY() + 0.3 + y * 0.5, getZ(), 5, 0.3, 0.15, 0.3, 0.04);
        }
        server.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.0, getZ(), 18, 0.6, 0.9, 0.6, 0.08);
        playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.1f, 1.15f);
        playSound(SoundEvents.EVOKER_CAST_SPELL, 0.8f, 1.55f);

        for (LivingEntity foe : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(blastRadius, 2.2, blastRadius), this::isFoe)) {
            if (distanceToSqr(foe) <= blastRadius * blastRadius && clearLine(foe)) {
                foe.hurtOrSimulate(damageSources().thrown(this, getOwner()), dmg);
                Vec3 flat = new Vec3(getX() - foe.getX(), 0, getZ() - foe.getZ());
                if (flat.lengthSqr() > 1.0E-4) {
                    Vec3 pull = flat.normalize().scale(0.32);
                    foe.push(pull.x, 0.24, pull.z);
                    foe.hurtMarked = true;
                }
                applyRuneEffect(server, foe, true);
            }
        }
        unravel();
    }

    private void directImpact(LivingEntity living) {
        if (!directHit.add(living.getUUID()) || level().isClientSide()) {
            return;
        }
        living.hurtOrSimulate(damageSources().thrown(this, getOwner()), DAMAGE);
        if (level() instanceof ServerLevel server) {
            applyRuneEffect(server, living, false);
        }
    }

    private void pulseSting(ServerLevel server, LivingEntity living) {
        float dmg = runeColor() == RuneColor.VIOLET ? PULSE_DAMAGE + 0.5f : PULSE_DAMAGE;
        living.hurtOrSimulate(damageSources().thrown(this, getOwner()), dmg);
        applyRuneEffect(server, living, false);
    }

    private void applyRuneEffect(ServerLevel server, LivingEntity foe, boolean strong) {
        switch (runeColor()) {
            case YELLOW -> {
                foe.igniteForSeconds(strong ? 3 : 2);
                foe.addEffect(new MobEffectInstance(MobEffects.GLOWING, strong ? 80 : 50, 0), this);
            }
            case BLUE -> {
                foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, strong ? 65 : 45, 0), this);
                foe.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, strong ? 70 : 45, 0), this);
            }
            case PINK -> {
                foe.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, strong ? 70 : 45, 0), this);
                if (getOwner() instanceof Fieldweaver weaver && weaver.isAlive()) {
                    weaver.siphonFromShuttle(strong ? 2.5f : 1.5f, position());
                }
            }
            case VIOLET -> {
                foe.addEffect(new MobEffectInstance(MobEffects.DARKNESS, strong ? 50 : 35, 0), this);
                foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 35, 0), this);
                if (strong) {
                    foe.push(0, 0.26, 0);
                    foe.hurtMarked = true;
                }
            }
        }
        server.sendParticles(dust(1.25f), foe.getX(), foe.getY() + foe.getBbHeight() * 0.5, foe.getZ(), 7, 0.25, 0.3, 0.25, 0.02);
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

    private void ring(ServerLevel server, double radius) {
        DustParticleOptions mote = dust(isSnapWarning() ? 1.65f : 1.3f);
        int points = 18;
        for (int i = 0; i < points; i++) {
            double a = i * Math.PI * 2 / points + tickCount * (isSnapWarning() ? 0.38 : 0.18);
            double x = getX() + Math.cos(a) * radius;
            double z = getZ() + Math.sin(a) * radius;
            server.sendParticles(mote, x, getY() + 0.1, z, 1, 0, 0, 0, 0);
        }
    }

    private void thread(ServerLevel server, int steps) {
        if (!(getOwner() instanceof LivingEntity living)) {
            return;
        }
        Vec3 from = living.position().add(0, living.getBbHeight() * 0.75, 0);
        Vec3 to = position().add(0, 0.25, 0);
        DustParticleOptions mote = dust(1.05f);
        for (int i = 0; i <= steps; i++) {
            Vec3 p = from.lerp(to, i / (double) steps);
            server.sendParticles(mote, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
    }

    private DustParticleOptions dust(float scale) {
        int rgb = runeColor().rgb();
        return new DustParticleOptions(ARGB.colorFromFloat(1f, (rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f), scale);
    }

    @Nullable
    public WovenShuttle findLinkedPartner() {
        int id = linkedShuttleId();
        if (id < 0) {
            return null;
        }
        Entity e = level().getEntity(id);
        return e instanceof WovenShuttle partner && partner.isAlive() && partner.isAnchored() ? partner : null;
    }

    public void unravel() {
        if (!isAlive()) {
            return;
        }
        WovenShuttle partner = findLinkedPartner();
        if (partner != null && partner.linkedShuttleId() == getId()) {
            partner.setLinkedShuttleId(-1);
        }
        if (level() instanceof ServerLevel server) {
            server.sendParticles(dust(1.45f), getX(), getY() + 0.2, getZ(), 18, 0.4, 0.3, 0.4, 0.02);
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
