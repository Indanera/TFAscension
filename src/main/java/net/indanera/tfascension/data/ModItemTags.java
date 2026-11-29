package net.indanera.tfascension.data;

import java.util.concurrent.CompletableFuture;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.registry.ModItems;
import net.indanera.tfascension.registry.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

final class ModItemTags extends ItemTagsProvider {
    ModItemTags(PackOutput out, CompletableFuture<HolderLookup.Provider> lookup) {
        super(out, lookup, TFAscension.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ItemTags.HEAD_ARMOR).add(ModItems.DAWN_HELMET.get(), ModItems.REGENT_CROWN.get());
        tag(ItemTags.CHEST_ARMOR).add(ModItems.DAWN_CHESTPLATE.get());
        tag(ItemTags.LEG_ARMOR).add(ModItems.DAWN_LEGGINGS.get());
        tag(ItemTags.FOOT_ARMOR).add(ModItems.DAWN_BOOTS.get());
        tag(ItemTags.TRIMMABLE_ARMOR).add(ModItems.DAWN_HELMET.get(), ModItems.DAWN_CHESTPLATE.get(),
                ModItems.DAWN_LEGGINGS.get(), ModItems.DAWN_BOOTS.get());
        tag(ItemTags.SWORDS).add(ModItems.REGENT_SCEPTER.get(), ModItems.ECLIPSE_BLADE.get(), ModItems.BELL_HAMMER.get());
        tag(ModTags.GLOAMSTEEL_TOOL_MATERIALS).add(ModItems.GLOAMSTEEL_INGOT.get());
        tag(ItemTags.BOW_ENCHANTABLE).add(ModItems.RUNE_BOW.get());
        tag(ItemTags.DURABILITY_ENCHANTABLE).add(ModItems.RUNE_BOW.get());
    }
}
