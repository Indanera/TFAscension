package net.indanera.tfascension.entity;

import net.indanera.tfascension.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

public class RuneWard extends Mob {
    public RuneWard(EntityType<? extends RuneWard> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.ARMOR, 4);
    }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(0, getDeltaMovement().y, 0);
        if (level().isClientSide() && tickCount % 3 == 0) {
            level().addParticle(ParticleTypes.END_ROD, getRandomX(.6), getY() + random.nextDouble() * 2, getRandomZ(.6), 0, .02, 0);
        }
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
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.RUNE_SENTINEL_BLOCK.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GLOAM_WISP_BURST.get();
    }
}
