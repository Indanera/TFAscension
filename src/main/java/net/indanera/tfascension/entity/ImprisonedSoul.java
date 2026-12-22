package net.indanera.tfascension.entity;

import net.indanera.tfascension.castle.Awards;
import net.indanera.tfascension.registry.ModItems;
import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueOutput;

public class ImprisonedSoul extends PathfinderMob {
    private static final EntityDataAccessor<Integer> RISING = SynchedEntityData.defineId(ImprisonedSoul.class, EntityDataSerializers.INT);
    public static final int RISE_TICKS = 40;

    public ImprisonedSoul(EntityType<? extends ImprisonedSoul> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8, 1f));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RISING, 0);
    }

    public boolean isFreed() {
        return entityData.get(RISING) > 0;
    }

    public float riseProgress(float partial) {
        int r = entityData.get(RISING);
        return r <= 0 ? 0 : Math.min(1, (RISE_TICKS - r + partial) / RISE_TICKS);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (isFreed()) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide()) {
            free(player);
        }
        return InteractionResult.SUCCESS;
    }

    public void free(Player player) {
        int level = DawnBlessing.grant(player) + 1;
        Awards.award(player, Awards.FREED_SOUL);
        ItemStack spark = new ItemStack(ModItems.SOUL_SPARK.get());
        if (!player.getInventory().add(spark)) {
            player.drop(spark, false);
        }
        player.sendOverlayMessage(Component.translatable("message.tfascension.soul_freed", level));
        entityData.set(RISING, RISE_TICKS);
        setNoGravity(true);
        playSound(SoundEvents.CHAIN_BREAK, 1.1f, .9f);
        playSound(ModSounds.IMPRISONED_SOUL_FREED.get(), 1f, 1f);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.END_ROD, getX(), getY() + .9, getZ(), 24, .35, .5, .35, .06);
            server.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1.3, getZ(), 10, .35, .2, .35, .1);
        }
    }

    @Override
    public void tick() {
        super.tick();
        int r = entityData.get(RISING);
        if (r > 0) {
            setDeltaMovement(0, .04, 0);
            if (!level().isClientSide()) {
                entityData.set(RISING, r - 1);
                if (r == 1) {
                    discard();
                }
            }
        }
        if (level().isClientSide() && tickCount % 6 == 0) {
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(.35), getY() + 1.0, getRandomZ(.35), 0, .01, 0);
        }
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
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isFreed() ? null : ModSounds.IMPRISONED_SOUL_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }
}
