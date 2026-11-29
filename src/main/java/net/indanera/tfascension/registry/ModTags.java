package net.indanera.tfascension.registry;

import net.indanera.tfascension.TFAscension;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public final class ModTags {
    public static final TagKey<EntityType<?>> CASTLE_GARRISON = TagKey.create(Registries.ENTITY_TYPE, TFAscension.id("castle_garrison"));
    public static final TagKey<EntityType<?>> DAWN_BLESSING_WARDS = TagKey.create(Registries.ENTITY_TYPE, TFAscension.id("dawn_blessing_wards"));

    private ModTags() {}
}
