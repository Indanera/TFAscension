package net.indanera.tfascension.entity;

import net.indanera.tfascension.registry.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class GraveClod extends ThrowableItemProjectile {
    public static final float DAMAGE = 6;

    public GraveClod(EntityType<? extends GraveClod> type, Level level) {
        super(type, level);
    }

    public GraveClod(Level level, LivingEntity owner) {
        super(ModEntities.GRAVE_CLOD.get(), owner, level, new ItemStack(Items.COARSE_DIRT));
    }

    @Override
    protected Item getDefaultItem() {
        return Items.COARSE_DIRT;
    }

    @Override
    protected double getDefaultGravity() {
        return .045;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && !Sexton.isRisen(target) && !(target instanceof Sexton);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        Entity target = hit.getEntity();
        if (target.hurtOrSimulate(damageSources().thrown(this, getOwner()), DAMAGE) && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 1), getOwner());
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide()) {
            level().broadcastEntityEvent(this, (byte) 3);
            playSound(SoundEvents.ROOTED_DIRT_BREAK, 1f, .7f);
            discard();
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            var dirt = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState());
            for (int i = 0; i < 14; i++) {
                level().addParticle(dirt, getX(), getY(), getZ(), random.nextGaussian() * .15, random.nextDouble() * .2, random.nextGaussian() * .15);
            }
        } else {
            super.handleEntityEvent(id);
        }
    }
}
