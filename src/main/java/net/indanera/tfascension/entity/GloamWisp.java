package net.indanera.tfascension.entity;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

public class GloamWisp extends PathfinderMob implements Enemy {
    public static final double BURST_RADIUS = 4.5;
    public static final int BURST_TICKS = 100;
    private static final int SEEK_RANGE = 16;

    @Nullable
    private BlockPos lure;

    public GloamWisp(EntityType<? extends GloamWisp> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.xpReward = 3;
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 2)
                .add(Attributes.FLYING_SPEED, .5)
                .add(Attributes.MOVEMENT_SPEED, .25)
                .add(Attributes.FOLLOW_RANGE, SEEK_RANGE);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        nav.getNodeEvaluator().setCanPassDoors(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new LureGoal());
        goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, .8));
    }

    @Nullable
    public BlockPos lure() {
        return lure;
    }

    @Nullable
    public BlockPos findLure() {
        BlockPos best = null;
        double bestDist = SEEK_RANGE * SEEK_RANGE;
        ChunkPos here = chunkPosition();
        for (int cx = here.x() - 1; cx <= here.x() + 1; cx++) {
            for (int cz = here.z() - 1; cz <= here.z() + 1; cz++) {
                LevelChunk chunk = level().getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof RandomizableContainerBlockEntity container && container.getLootTable() != null) {
                        double d = be.getBlockPos().distToCenterSqr(position());
                        if (d < bestDist) {
                            bestDist = d;
                            best = be.getBlockPos();
                        }
                    }
                }
            }
        }
        return best;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() && tickCount % 3 == 0) {
            level().addParticle(ParticleTypes.END_ROD, getRandomX(.4), getY() + .1, getRandomZ(.4), 0, -.02, 0);
        }
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide() && !isRemoved()) {
            burst();
        }
        super.die(source);
    }

    public void burst() {
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(BURST_RADIUS),
                e -> e != this && e.isAlive() && !CastleAlliance.isMember(e))) {
            e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BURST_TICKS, 0), this);
        }
        playSound(ModSounds.GLOAM_WISP_BURST.get(), 1.2f, 1f);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ColorParticleOption.create(ParticleTypes.FLASH, -1), getX(), getY() + .3, getZ(), 1, 0, 0, 0, 0);
            server.sendParticles(ParticleTypes.END_ROD, getX(), getY() + .3, getZ(), 30, .3, .3, .3, .15);
        }
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1f;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.GLOAM_WISP_AMBIENT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GLOAM_WISP_BURST.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 160;
    }

    private final class LureGoal extends Goal {
        private int rescan;

        LureGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (--rescan <= 0) {
                rescan = 100;
                lure = findLure();
            }
            return lure != null;
        }

        @Override
        public boolean canContinueToUse() {
            return lure != null && level().getBlockEntity(lure) instanceof RandomizableContainerBlockEntity c && c.getLootTable() != null;
        }

        @Override
        public void stop() {
            lure = null;
        }

        @Override
        public void tick() {
            double x = lure.getX() + .5 + Math.cos(tickCount * .05) * 1.2, z = lure.getZ() + .5 + Math.sin(tickCount * .05) * 1.2;
            getNavigation().moveTo(x, lure.getY() + 1.6, z, .7);
        }
    }
}
