package net.indanera.tfascension.entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.indanera.tfascension.castle.TemporaryBlocks;
import net.indanera.tfascension.registry.ModSounds;
import net.indanera.tfascension.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ARGB;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.joml.Vector3f;
import twilightforest.init.TFBlocks;

public class Fieldweaver extends Monster {
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(Fieldweaver.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CAST = SynchedEntityData.defineId(Fieldweaver.class, EntityDataSerializers.INT);
    public static final double HEAL_RANGE = 12;
    public static final float HEAL_AMOUNT = 6;
    public static final int HEAL_COOLDOWN = 100;
    public static final int WALL_COOLDOWN = 200;
    public static final int WALL_TICKS = 120;
    public static final int CAST_TICKS = 15;

    private int healCooldown = 40, wallCooldown = 60;
    private final List<long[]> wall = new ArrayList<>();

    public Fieldweaver(EntityType<? extends Fieldweaver> type, Level level) {
        super(type, level);
        this.xpReward = 10;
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
        goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 7, 1.0, 1.25));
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

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData data) {
        setRuneColor(RuneColor.random(level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            if (entityData.get(CAST) > 0) {
                entityData.set(CAST, entityData.get(CAST) - 1);
            }
            expireWall(false);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);
        if (--healCooldown <= 0) {
            healCooldown = tryHeal() != null ? HEAL_COOLDOWN : 20;
        }
        LivingEntity target = getTarget();
        if (--wallCooldown <= 0 && target != null && distanceToSqr(target) < 10 * 10 && hasLineOfSight(target)) {
            wallCooldown = weaveWall(target.position()) > 0 ? WALL_COOLDOWN : 40;
        }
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
            DustParticleOptions dust = new DustParticleOptions(ARGB.colorFromFloat(1f, colour().x(), colour().y(), colour().z()), 1.2f);
            for (int i = 0; i <= 16; i++) {
                Vec3 p = from.lerp(to, i / 16.0);
                server.sendParticles(dust, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
        }
        return patient;
    }

    public int weaveWall(Vec3 towards) {
        Vec3 dir = towards.subtract(position()).multiply(1, 0, 1);
        if (dir.lengthSqr() < 1.0E-4) {
            return 0;
        }
        dir = dir.normalize();
        BlockPos centre = BlockPos.containing(position().add(dir.scale(2)));
        int sideX = (int) Math.round(-dir.z), sideZ = (int) Math.round(dir.x);
        long expiry = level().getGameTime() + WALL_TICKS;
        Block field = forceField().get();
        int placed = 0;
        for (int i = -1; i <= 1; i++) {
            for (int y = 0; y <= 1; y++) {
                BlockPos pos = centre.offset(sideX * i, y, sideZ * i);
                if (level().getBlockState(pos).isAir()) {
                    level().setBlock(pos, field.defaultBlockState(), Block.UPDATE_ALL);
                    wall.add(new long[]{pos.asLong(), expiry});
                    placed++;
                }
            }
        }
        if (placed > 0) {
            entityData.set(CAST, CAST_TICKS);
            playSound(ModSounds.FIELDWEAVER_WEAVE.get(), 1f, 1f);
        }
        return placed;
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

    private void expireWall(boolean all) {
        long now = level().getGameTime();
        Block field = forceField().get();
        wall.removeIf(entry -> {
            if (!all && entry[1] > now) {
                return false;
            }
            BlockPos pos = BlockPos.of(entry[0]);
            if (level().isLoaded(pos) && level().getBlockState(pos).is(field)) {
                level().removeBlock(pos, false);
            }
            return true;
        });
    }

    public int wallSize() {
        return wall.size();
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide()) {
            expireWall(true);
        }
        super.die(source);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide() && reason.shouldDestroy()) {
            expireWall(true);
        }
        super.remove(reason);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Rune", runeColor().name().toLowerCase());
        List<Long> flat = new ArrayList<>();
        for (long[] entry : wall) {
            flat.add(entry[0]);
            flat.add(entry[1]);
        }
        tag.store("Wall", TemporaryBlocks.CODEC, flat);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        for (RuneColor color : RuneColor.values()) {
            if (color.name().equalsIgnoreCase(tag.getStringOr("Rune", ""))) {
                setRuneColor(color);
            }
        }
        wall.clear();
        List<Long> flat = tag.read("Wall", TemporaryBlocks.CODEC).orElse(List.of());
        for (int i = 0; i + 1 < flat.size(); i += 2) {
            wall.add(new long[]{flat.get(i), flat.get(i + 1)});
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
}
