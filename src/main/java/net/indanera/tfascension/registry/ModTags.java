package net.indanera.tfascension.registry;

import net.indanera.tfascension.TFAscension;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

public final class ModTags {
    public static final TagKey<EntityType<?>> CASTLE_GARRISON = TagKey.create(Registries.ENTITY_TYPE, TFAscension.id("castle_garrison"));
    public static final TagKey<EntityType<?>> DAWN_BLESSING_WARDS = TagKey.create(Registries.ENTITY_TYPE, TFAscension.id("dawn_blessing_wards"));
    public static final TagKey<Item> GLOAMSTEEL_TOOL_MATERIALS = TagKey.create(Registries.ITEM, TFAscension.id("gloamsteel_tool_materials"));

    private ModTags() {}
}
