package net.indanera.tfascension.data;

import java.util.concurrent.CompletableFuture;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

final class ModBlockTags extends BlockTagsProvider {
    ModBlockTags(PackOutput out, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper files) {
        super(out, lookup, TFAscension.MOD_ID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var pickaxe = tag(BlockTags.MINEABLE_WITH_PICKAXE);
        ModBlocks.BLOCKS.getEntries().forEach(b -> pickaxe.add(b.get()));
        tag(BlockTags.NEEDS_DIAMOND_TOOL).add(ModBlocks.GLOAM_BRICKS.get(), ModBlocks.CRACKED_GLOAM_BRICKS.get(),
                ModBlocks.CHISELED_GLOAM_BRICKS.get(), ModBlocks.GLOAM_BRICK_STAIRS.get(), ModBlocks.GLOAM_BRICK_SLAB.get(),
                ModBlocks.GLOAM_BRICK_WALL.get(), ModBlocks.GLOAMSTEEL_BLOCK.get(), ModBlocks.YELLOW_RUNE_ANCHOR.get(),
                ModBlocks.BLUE_RUNE_ANCHOR.get(), ModBlocks.PINK_RUNE_ANCHOR.get());
        tag(BlockTags.NEEDS_IRON_TOOL).add(ModBlocks.BELL_BRONZE_BLOCK.get());
        tag(BlockTags.STAIRS).add(ModBlocks.GLOAM_BRICK_STAIRS.get());
        tag(BlockTags.SLABS).add(ModBlocks.GLOAM_BRICK_SLAB.get());
        tag(BlockTags.WALLS).add(ModBlocks.GLOAM_BRICK_WALL.get());
        tag(BlockTags.BEACON_BASE_BLOCKS).add(ModBlocks.GLOAMSTEEL_BLOCK.get(), ModBlocks.BELL_BRONZE_BLOCK.get());
    }
}
