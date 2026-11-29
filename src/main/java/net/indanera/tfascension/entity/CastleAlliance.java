package net.indanera.tfascension.entity;

import javax.annotation.Nullable;
import net.indanera.tfascension.registry.ModTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.indanera.tfascension.TFAscension;

@EventBusSubscriber(modid = TFAscension.MOD_ID)
public final class CastleAlliance {
    private CastleAlliance() {}

    static boolean isMember(@Nullable Entity entity) {
        return entity != null && (entity.getType().builtInRegistryHolder().is(ModTags.CASTLE_GARRISON)
                || entity instanceof TwilightRegent || entity instanceof RuneWard);
    }

    @SubscribeEvent
    public static void onDamageCheck(EntityInvulnerabilityCheckEvent event) {
        if (isMember(event.getSource().getEntity()) && isMember(event.getEntity())) {
            event.setInvulnerable(true);
        }
    }

    @SubscribeEvent
    public static void onTargetChange(LivingChangeTargetEvent event) {
        if (isMember(event.getNewAboutToBeSetTarget()) && isMember(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof EntityHitResult hit
                && isMember(event.getProjectile().getOwner()) && isMember(hit.getEntity())) {
            event.setCanceled(true);
        }
    }
}
