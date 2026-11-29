package net.indanera.tfascension.item;

import net.indanera.tfascension.registry.ModTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ToolMaterial;

public final class GloamsteelTier {
    public static final ToolMaterial MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 1800, 9f, 3.5f, 18,
            ModTags.GLOAMSTEEL_TOOL_MATERIALS);

    private GloamsteelTier() {}
}
