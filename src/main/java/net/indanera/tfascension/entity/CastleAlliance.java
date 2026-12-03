package net.indanera.tfascension.entity;

import org.jetbrains.annotations.Nullable;
import net.indanera.tfascension.registry.ModTags;
import net.minecraft.world.entity.Entity;

public final class CastleAlliance {
    private CastleAlliance() {}

    public static boolean isMember(@Nullable Entity entity) {
        return entity != null && (entity.getType().builtInRegistryHolder().is(ModTags.CASTLE_GARRISON)
                || entity instanceof TwilightRegent || entity instanceof RuneWard);
    }
}
