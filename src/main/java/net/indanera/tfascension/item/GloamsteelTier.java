package net.indanera.tfascension.item;

import net.indanera.tfascension.registry.ModItems;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

public enum GloamsteelTier implements Tier {
    INSTANCE;

    @Override public int getUses() { return 1800; }
    @Override public float getSpeed() { return 9f; }
    @Override public float getAttackDamageBonus() { return 3.5f; }
    @Override public TagKey<Block> getIncorrectBlocksForDrops() { return BlockTags.INCORRECT_FOR_NETHERITE_TOOL; }
    @Override public int getEnchantmentValue() { return 18; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.of(ModItems.GLOAMSTEEL_INGOT.get()); }
}
