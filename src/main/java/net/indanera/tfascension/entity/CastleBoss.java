package net.indanera.tfascension.entity;

import java.util.EnumSet;
import org.jspecify.annotations.Nullable;
import net.indanera.tfascension.castle.Awards;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;

public abstract class CastleBoss extends Monster {
    private static final EntityDataAccessor<Integer> STUN = SynchedEntityData.defineId(CastleBoss.class, EntityDataSerializers.INT);
    @Nullable
    private final ServerBossEvent bossEvent;

    protected CastleBoss(EntityType<? extends CastleBoss> type, Level level, BossEvent.@Nullable BossBarColor color) {
        super(type, level);
        this.bossEvent = color == null ? null : new ServerBossEvent(getUUID(), getDisplayName(), color, BossEvent.BossBarOverlay.NOTCHED_10);
        this.xpReward = 60;
        setPersistenceRequired();
    }

    @Nullable
    protected ServerBossEvent bossEvent() {
        return bossEvent;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STUN, 0);
    }

    public boolean isStunned() {
        return entityData.get(STUN) > 0;
    }

    public void stun(int ticks) {
        entityData.set(STUN, Math.max(ticks, entityData.get(STUN)));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && entityData.get(STUN) > 0) {
            entityData.set(STUN, entityData.get(STUN) - 1);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);
        if (bossEvent != null) {
            bossEvent.setProgress(getHealth() / getMaxHealth());
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (bossEvent != null) {
            bossEvent.addPlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (bossEvent != null) {
            bossEvent.removePlayer(player);
        }
    }

    @Override
    public void setCustomName(Component name) {
        super.setCustomName(name);
        if (bossEvent != null) {
            bossEvent.setName(getDisplayName());
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        if (bossEvent != null && hasCustomName()) {
            bossEvent.setName(getDisplayName());
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Nullable
    protected String killAdvancement() {
        return null;
    }

    @Override
    public void die(DamageSource source) {
        boolean wasDead = dead;
        super.die(source);
        String advancement = killAdvancement();
        if (!wasDead && dead && advancement != null && !level().isClientSide()) {
            Awards.shareKill(this, advancement);
        }
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean ignorePassenger) {
        return false;
    }

    protected final class StunnedGoal extends Goal {
        public StunnedGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return isStunned();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            getNavigation().stop();
        }
    }
}
