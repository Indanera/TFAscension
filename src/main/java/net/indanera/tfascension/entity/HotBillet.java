package net.indanera.tfascension.entity;

import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class HotBillet extends ThrowableItemProjectile {
    public static final float DAMAGE = 7;

    public HotBillet(EntityType<? extends HotBillet> type, Level level) {
        super(type, level);
    }

    public HotBillet(Level level, LivingEntity owner) {
        super(ModEntities.HOT_BILLET.get(), owner, level, new ItemStack(ModItems.HOT_BILLET.get()));
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.HOT_BILLET.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0, 0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (hit.getEntity().hurtOrSimulate(damageSources().thrown(this, getOwner()), DAMAGE)) {
            hit.getEntity().igniteForSeconds(4);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide()) {
            if (level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.LAVA, getX(), getY(), getZ(), 4, .1, .1, .1, 0);
            }
            playSound(SoundEvents.FIRE_EXTINGUISH, .5f, 1.6f);
            discard();
        }
    }
}
