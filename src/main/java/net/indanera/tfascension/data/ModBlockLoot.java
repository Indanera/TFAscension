package net.indanera.tfascension.data;

import java.util.List;
import java.util.Set;
import net.indanera.tfascension.block.CastleTapestryBlock;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;
import twilightforest.init.TFItems;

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
        dropOther(ModBlocks.REGENT_WALL_TROPHY.get(), ModBlocks.REGENT_TROPHY.get());
        add(ModBlocks.YELLOW_RUNE_ANCHOR.get(), createSingleItemTable(ModItems.YELLOW_RUNE_SHARD.get()));
        add(ModBlocks.BLUE_RUNE_ANCHOR.get(), createSingleItemTable(ModItems.BLUE_RUNE_SHARD.get()));
        add(ModBlocks.PINK_RUNE_ANCHOR.get(), createSingleItemTable(ModItems.PINK_RUNE_SHARD.get()));

        dropSelf(ModBlocks.DAWN_GUARDIAN_STATUE.get());
        dropSelf(ModBlocks.STAG_KNIGHT_STATUE.get());
        dropSelf(ModBlocks.TWILIGHT_OWL_STATUE.get());
        dropSelf(ModBlocks.CHAINED_PILGRIM_STATUE.get());
        dropSelf(ModBlocks.FORGE_COLOSSUS_STATUE.get());
        dropSelf(ModBlocks.BELL_SERAPH_STATUE.get());
        dropSelf(ModBlocks.WALL_DAWN_SENTINEL_STATUE.get());
        dropSelf(ModBlocks.WALL_GARGOYLE_STATUE.get());
        dropSelf(ModBlocks.WALL_STAG_HERALD_STATUE.get());

        dropSelf(ModBlocks.GLOAM_BOOKSHELF.get());
        add(ModBlocks.REGENT_TAPESTRY.get(), createSinglePropConditionTable(ModBlocks.REGENT_TAPESTRY.get(), CastleTapestryBlock.HALF, DoubleBlockHalf.UPPER));
        add(ModBlocks.ECLIPSE_TAPESTRY.get(), createSinglePropConditionTable(ModBlocks.ECLIPSE_TAPESTRY.get(), CastleTapestryBlock.HALF, DoubleBlockHalf.UPPER));
        add(ModBlocks.CONSTELLATION_TAPESTRY.get(), createSinglePropConditionTable(ModBlocks.CONSTELLATION_TAPESTRY.get(), CastleTapestryBlock.HALF, DoubleBlockHalf.UPPER));
        add(ModBlocks.DAWN_TAPESTRY.get(), createSinglePropConditionTable(ModBlocks.DAWN_TAPESTRY.get(), CastleTapestryBlock.HALF, DoubleBlockHalf.UPPER));
        dropSelf(ModBlocks.GLOAM_CANDELABRA.get());
        dropSelf(ModBlocks.GLOAM_SCONCE.get());
        dropSelf(ModBlocks.SOUL_CAGE.get());
        dropSelf(ModBlocks.RUNE_LATTICE_GLASS.get());
        dropSelf(ModBlocks.CASTLE_WEAPON_RACK.get());
        for (var b : List.of(ModBlocks.DAWN_STANDARD, ModBlocks.DUSK_STANDARD, ModBlocks.ROSE_STANDARD, ModBlocks.REGENT_STANDARD,
                ModBlocks.DISPLAY_CASE, ModBlocks.BOOK_STACK, ModBlocks.SCROLL_PILE, ModBlocks.WRITING_SET, ModBlocks.ALCHEMY_SET,
                ModBlocks.TELESCOPE, ModBlocks.GREAT_CHANDELIER, ModBlocks.SUPPLY_CRATE, ModBlocks.REGENT_RUG, ModBlocks.DUSK_RUG)) {
            dropSelf(b.get());
        }
        add(ModBlocks.TREASURE_PILE.get(), b -> createSilkTouchDispatchTable(b, applyExplosionDecay(b,
                LootItem.lootTableItem(Items.GOLD_NUGGET)
                        .apply(SetItemCountFunction.setCount(
                                UniformGenerator.between(1, 4))))));
        for (var b : List.of(ModBlocks.CASTLE_RUBBLE, ModBlocks.DEADROCK_RUBBLE, ModBlocks.BONE_PILE)) {
            add(b.get(), noDrop());
        }
        dropSelf(ModBlocks.SEALED_RELIQUARY.get());
        add(ModBlocks.GRAVESTONE.get(), createSingleItemTable(ModBlocks.GRAVESTONE.get()));
        add(ModBlocks.SPIDER_EGG_SAC.get(), createSilkTouchOnlyTable(ModBlocks.SPIDER_EGG_SAC.get()));
        dropSelf(ModBlocks.GHOSTCAP.get());

        add(ModBlocks.CASTLE_URN.get(), createSilkTouchDispatchTable(ModBlocks.CASTLE_URN.get(),
                applyExplosionDecay(ModBlocks.CASTLE_URN.get(),
                        LootItem.lootTableItem(ModItems.GLOAMSTEEL_FRAGMENT.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .when(doesNotHaveSilkTouch())
                        .add(LootItem.lootTableItem(ModItems.YELLOW_RUNE_SHARD.get()).setWeight(5))
                        .add(LootItem.lootTableItem(ModItems.BLUE_RUNE_SHARD.get()).setWeight(5))
                        .add(LootItem.lootTableItem(ModItems.PINK_RUNE_SHARD.get()).setWeight(4))
                        .add(LootItem.lootTableItem(Items.AMETHYST_SHARD).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                        .add(LootItem.lootTableItem(TFItems.ARMOR_SHARD.get()).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 5))))
                        .add(LootItem.lootTableItem(Items.EXPERIENCE_BOTTLE).setWeight(6).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                        .add(LootItem.lootTableItem(ModItems.WARDEN_KEY.get()).setWeight(2))
                        .add(LootItem.lootTableItem(ModItems.DAWN_DEW_VIAL.get()).setWeight(2))));
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().<Block>map(DeferredHolder::get)::iterator;
    }
}
