package net.indanera.tfascension.entity;

import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.ARGB;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

public class RegentBolt extends ThrowableItemProjectile {
    public enum Kind { LICH, ICE, VIOLET }

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(RegentBolt.class, EntityDataSerializers.INT);

    public RegentBolt(EntityType<? extends RegentBolt> type, Level level) {
        super(type, level);
    }

    public RegentBolt(Level level, LivingEntity owner, Kind kind) {
        super(ModEntities.REGENT_BOLT.get(), owner, level, new ItemStack(kind == Kind.ICE ? ModItems.BLUE_RUNE_SHARD.get() : Items.AMETHYST_SHARD));
        setKind(kind);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(KIND, Kind.LICH.ordinal());
    }

    public Kind kind() {
        int id = entityData.get(KIND);
        Kind[] values = Kind.values();
        return id >= 0 && id < values.length ? values[id] : Kind.LICH;
    }

    public void setKind(Kind kind) {
        entityData.set(KIND, kind.ordinal());
    }

    @Override
    protected Item getDefaultItem() {
        return Items.AMETHYST_SHARD;
    }

    @Override
    protected double getDefaultGravity() {
        return 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            Kind k = kind();
            if (k == Kind.ICE) {
                level().addParticle(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 0, 0, 0);
            } else if (k == Kind.VIOLET) {
                level().addParticle(new DustParticleOptions(ARGB.colorFromFloat(1f, .72f, .42f, .96f), 1.1f), getX(), getY(), getZ(), 0, 0, 0);
            } else {
                level().addParticle(ParticleTypes.WITCH, getX(), getY(), getZ(), 0, 0, 0);
                level().addParticle(new DustParticleOptions(ARGB.colorFromFloat(1f, .45f, .95f, .55f), 0.9f), getX(), getY(), getZ(), 0, 0, 0);
            }
        } else if (tickCount > 100) {
            discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (hit.getEntity() == getOwner() || hit.getEntity() instanceof TwilightRegent) {
            return;
        }
        Kind k = kind();
        if (k == Kind.LICH) {
            hit.getEntity().hurtOrSimulate(damageSources().indirectMagic(this, getOwner()), 8);
        } else if (k == Kind.VIOLET) {
            hit.getEntity().hurtOrSimulate(damageSources().indirectMagic(this, getOwner()), 7);
        } else if (hit.getEntity().hurtOrSimulate(damageSources().thrown(this, getOwner()), 5) && hit.getEntity() instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide() && !(hit instanceof EntityHitResult e && e.getEntity() instanceof TwilightRegent)) {
            discard();
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Kind", kind().name());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        try {
            setKind(Kind.valueOf(tag.getStringOr("Kind", "LICH")));
        } catch (IllegalArgumentException ignored) {
        }
    }
}
