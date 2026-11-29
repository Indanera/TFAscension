package net.indanera.tfascension.data;

import java.util.Set;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

final class ModBlockLoot extends BlockLootSubProvider {
    ModBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(ModBlocks.GLOAM_BRICKS.get());
        dropSelf(ModBlocks.CRACKED_GLOAM_BRICKS.get());
        dropSelf(ModBlocks.CHISELED_GLOAM_BRICKS.get());
        dropSelf(ModBlocks.GLOAM_BRICK_STAIRS.get());
        add(ModBlocks.GLOAM_BRICK_SLAB.get(), createSlabItemTable(ModBlocks.GLOAM_BRICK_SLAB.get()));
        dropSelf(ModBlocks.GLOAM_BRICK_WALL.get());
        dropSelf(ModBlocks.GLOAMSTEEL_BLOCK.get());
        dropSelf(ModBlocks.BELL_BRONZE_BLOCK.get());
        dropSelf(ModBlocks.SENTRY_FLOORBOARD.get());
        dropSelf(ModBlocks.STAR_ATLAS.get());
        dropSelf(ModBlocks.ECHO_BELL.get());
        dropSelf(ModBlocks.MOTH_LANTERN.get());
        dropSelf(ModBlocks.EMBER_BRAZIER.get());
        dropSelf(ModBlocks.DAWN_LAMP.get());
        dropSelf(ModBlocks.REGENT_TROPHY.get());
        add(ModBlocks.YELLOW_RUNE_ANCHOR.get(), createSingleItemTable(ModItems.YELLOW_RUNE_SHARD.get()));
        add(ModBlocks.BLUE_RUNE_ANCHOR.get(), createSingleItemTable(ModItems.BLUE_RUNE_SHARD.get()));
        add(ModBlocks.PINK_RUNE_ANCHOR.get(), createSingleItemTable(ModItems.PINK_RUNE_SHARD.get()));
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().<Block>map(DeferredHolder::get)::iterator;
    }
}
