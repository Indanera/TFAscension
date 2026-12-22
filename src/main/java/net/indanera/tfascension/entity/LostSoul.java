package net.indanera.tfascension.entity;

import java.util.EnumSet;
import java.util.UUID;
import javax.annotation.Nullable;
import net.indanera.tfascension.block.GravestoneBlock;
import net.indanera.tfascension.castle.Awards;
import net.indanera.tfascension.castle.SpawnRules;
import net.indanera.tfascension.item.GraveLanternItem;
import net.indanera.tfascension.registry.ModItems;
import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class LostSoul extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> FOLLOWING = SynchedEntityData.defineId(LostSoul.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> RESTING = SynchedEntityData.defineId(LostSoul.class, EntityDataSerializers.INT);
    public static final int REST_TICKS = 40;
    private static final String RESTED_KEY = "tfascension:souls_rested";

    @Nullable
    private UUID leaderId;
    @Nullable
    private BlockPos restingGrave;
    private int scanCooldown;

    public LostSoul(EntityType<? extends LostSoul> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10)
                .add(Attributes.FLYING_SPEED, .35)
                .add(Attributes.MOVEMENT_SPEED, .2)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    public static boolean checkSoulSpawnRules(EntityType<LostSoul> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return pos.getY() >= SpawnRules.seaLevel(level) - 2 && level.getBrightness(LightLayer.BLOCK, pos) < 8
                && level.getBlockState(pos).isAir();
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        var nav = new FlyingPathNavigation(this, level);
        nav.setCanFloat(true);
        nav.setCanOpenDoors(false);
        nav.getNodeEvaluator().setCanPassDoors(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FollowLeaderGoal());
        goalSelector.addGoal(3, new DriftGoal());
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FOLLOWING, false);
        builder.define(RESTING, 0);
    }

    public boolean isFollowing() {
        return entityData.get(FOLLOWING);
    }

    public boolean isResting() {
        return entityData.get(RESTING) > 0;
    }

    public float restProgress(float partial) {
        int r = entityData.get(RESTING);
        return r <= 0 ? 0 : Math.min(1, (REST_TICKS - r + partial) / REST_TICKS);
    }

    @Nullable
    public Player leader() {
        return leaderId == null ? null : level().getPlayerByUUID(leaderId);
    }

    public boolean isLedBy(Player player) {
        return player.getUUID().equals(leaderId);
    }

    public void setLeader(@Nullable Player player) {
        leaderId = player == null ? null : player.getUUID();
        entityData.set(FOLLOWING, player != null);
        if (player != null) {
            setPersistenceRequired();
        }
    }

    public static int followLimit(Player player) {
        return player.getMainHandItem().getItem() instanceof GraveLanternItem
                || player.getOffhandItem().getItem() instanceof GraveLanternItem ? 3 : 1;
    }

    public static int countLedBy(Player player) {
        return player.level().getEntitiesOfClass(LostSoul.class, player.getBoundingBox().inflate(64), s -> s.isLedBy(player)).size();
    }

    public boolean tryAttach(Player player) {
        if (isResting() || leaderId != null && leader() != null || countLedBy(player) >= followLimit(player)) {
            return false;
        }
        setLeader(player);
        playSound(ModSounds.LOST_SOUL_FOLLOW.get(), 1f, 1f);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SOUL, getX(), getY() + .6, getZ(), 10, .25, .3, .25, .02);
        }
        return true;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (isResting()) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide()) {
            if (isLedBy(player)) {
                setLeader(null);
                player.sendOverlayMessage(Component.translatable("message.tfascension.soul_released"));
            } else if (tryAttach(player)) {
                player.sendOverlayMessage(Component.translatable("message.tfascension.soul_follows"));
            } else if (leader() != null) {
                player.sendOverlayMessage(Component.translatable("message.tfascension.soul_taken"));
            } else {
                player.sendOverlayMessage(Component.translatable("message.tfascension.soul_too_many"));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void tick() {
        super.tick();
        setNoGravity(true);
        if (level().isClientSide()) {
            if (tickCount % (isFollowing() ? 3 : 7) == 0) {
                level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(.3), getY() + .2 + random.nextDouble() * .3,
                        getRandomZ(.3), 0, -.01, 0);
            }
            return;
        }
        int r = entityData.get(RESTING);
        if (r > 0) {
            tickResting(r);
            return;
        }
        Player leader = leader();
        if (leaderId != null && (leader == null || !leader.isAlive() || leader.isSpectator() || leader.distanceToSqr(this) > 48 * 48)) {
            setLeader(null);
            leader = null;
        }
        if (leader != null) {
            if (tickCount % 8 == 0) {
                BlockPos grave = findGrave(blockPosition(), 3, 3);
                if (grave != null) {
                    beginRest(grave);
                    return;
                }
            }
            if (--scanCooldown <= 0) {
                scanCooldown = 80;
                BlockPos grave = findGrave(blockPosition(), 24, 8);
                if (grave != null) {
                    hintTowards(grave);
                }
            }
        }
    }

    private void hintTowards(BlockPos grave) {
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        Vec3 from = position().add(0, .6, 0);
        Vec3 dir = Vec3.atCenterOf(grave).subtract(from).normalize();
        for (int i = 1; i <= 6; i++) {
            Vec3 p = from.add(dir.scale(i * .45));
            server.sendParticles(ParticleTypes.SOUL, p.x, p.y, p.z, 1, .02, .02, .02, 0);
        }
    }

    @Nullable
    private BlockPos findGrave(BlockPos center, int radius, int height) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -height, -radius), center.offset(radius, height, radius))) {
            if (GravestoneBlock.isAwaiting(level().getBlockState(p))) {
                double d = p.distSqr(center);
                if (d < bestDist) {
                    bestDist = d;
                    best = p.immutable();
                }
            }
        }
        return best;
    }

    private void beginRest(BlockPos grave) {
        restingGrave = grave;
        entityData.set(RESTING, REST_TICKS);
        getNavigation().stop();
        playSound(ModSounds.LOST_SOUL_REST.get(), 1.2f, 1f);
    }

    private void tickResting(int r) {
        if (restingGrave == null) {
            entityData.set(RESTING, 0);
            return;
        }
        Vec3 target = Vec3.atBottomCenterOf(restingGrave).add(0, .2, 0);
        Vec3 pos = position();
        setPos(pos.add(target.subtract(pos).scale(.12)));
        setDeltaMovement(Vec3.ZERO);
        entityData.set(RESTING, r - 1);
        if (r - 1 > 0) {
            return;
        }
        Player leader = leader();
        if (GravestoneBlock.rest(level(), restingGrave) && leader != null) {
            reward(leader);
        }
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SOUL, restingGrave.getX() + .5, restingGrave.getY() + .9, restingGrave.getZ() + .5,
                    24, .3, .5, .3, .04);
            server.sendParticles(ParticleTypes.END_ROD, restingGrave.getX() + .5, restingGrave.getY() + 1.1, restingGrave.getZ() + .5,
                    8, .2, .3, .2, .03);
        }
        discard();
    }

    private void reward(Player player) {
        int blessing = DawnBlessing.grant(player) + 1;
        CompoundTag data = player.getPersistentData();
        int rested = data.getIntOr(RESTED_KEY, 0) + 1;
        data.putInt(RESTED_KEY, rested);
        player.sendOverlayMessage(Component.translatable("message.tfascension.soul_rested", blessing));
        Awards.award(player, Awards.LAID_TO_REST);
        if (rested >= 10) {
            Awards.award(player, Awards.GRAVEWARDEN);
        }
        if (random.nextFloat() < .4f) {
            ItemStack spark = new ItemStack(ModItems.SOUL_SPARK.get());
            if (!player.getInventory().add(spark)) {
                player.drop(spark, false);
            }
        }
        if (level() instanceof ServerLevel server && restingGrave != null) {
            ExperienceOrb.award(server, Vec3.atCenterOf(restingGrave), 8 + random.nextInt(6));
        }
    }

    public static int soulsRested(ServerPlayer player) {
        return player.getPersistentData().getIntOr(RESTED_KEY, 0);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(serverLevel, source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return leaderId == null && !isResting();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        if (leaderId != null) {
            tag.store("Leader", UUIDUtil.CODEC, leaderId);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        leaderId = tag.read("Leader", UUIDUtil.CODEC).orElse(null);
        entityData.set(FOLLOWING, leaderId != null);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isResting() ? null : ModSounds.LOST_SOUL_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 220;
    }

    @Override
    protected float getSoundVolume() {
        return .6f;
    }

    private final class FollowLeaderGoal extends Goal {
        FollowLeaderGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            Player leader = leader();
            return leader != null && !isResting() && distanceToSqr(leader) > 3.5 * 3.5;
        }

        @Override
        public boolean canContinueToUse() {
            Player leader = leader();
            return leader != null && !isResting() && distanceToSqr(leader) > 2.2 * 2.2;
        }

        @Override
        public void tick() {
            Player leader = leader();
            if (leader == null) {
                return;
            }
            getLookControl().setLookAt(leader, 10, 10);
            if (distanceToSqr(leader) > 20 * 20) {
                Vec3 behind = leader.position().subtract(leader.getLookAngle().multiply(2, 0, 2)).add(0, 1, 0);
                snapTo(behind.x, behind.y, behind.z, getYRot(), getXRot());
                getNavigation().stop();
            } else if (tickCount % 10 == 0) {
                getNavigation().moveTo(leader.getX(), leader.getY() + 1.2, leader.getZ(), 1.6);
            }
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }
    }

    private final class DriftGoal extends Goal {
        DriftGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return leaderId == null && !isResting() && getNavigation().isDone() && random.nextInt(40) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return leaderId == null && !isResting() && getNavigation().isInProgress();
        }

        @Override
        public void start() {
            int x = getBlockX() + random.nextInt(17) - 8, z = getBlockZ() + random.nextInt(17) - 8;
            int ground = level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            double y = Math.min(ground + 1 + random.nextDouble() * 1.5, getY() + 4);
            getNavigation().moveTo(x + .5, y, z + .5, .7);
        }
    }
}
