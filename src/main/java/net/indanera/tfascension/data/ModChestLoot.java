package net.indanera.tfascension.data;

import java.util.function.BiConsumer;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.PedestalOfAscensionBlock;
import net.indanera.tfascension.block.SealedReliquaryBlock;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetNameFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import twilightforest.init.TFItems;

final class ModChestLoot implements LootTableSubProvider {
    public static final ResourceKey<LootTable> KEEP = key("chests/final_castle/keep");
    public static final ResourceKey<LootTable> BELL_TOWER = key("chests/final_castle/bell_tower");
    public static final ResourceKey<LootTable> DUNGEON = key("chests/final_castle/dungeon");
    public static final ResourceKey<LootTable> FORGE = key("chests/final_castle/forge");
    public static final ResourceKey<LootTable> GAZEBO = key("chests/final_castle/gazebo");
    public static final ResourceKey<LootTable> TOWER_OBSERVATORY = key("chests/final_castle/tower_observatory");
    public static final ResourceKey<LootTable> TOWER_ARMORY = key("chests/final_castle/tower_armory");
    public static final ResourceKey<LootTable> TOWER_ARCHIVE = key("chests/final_castle/tower_archive");
    public static final ResourceKey<LootTable> TOWER_TREASURY = key("chests/final_castle/tower_treasury");
    public static final ResourceKey<LootTable> KEEP_TREASURY = key("chests/final_castle/keep_treasury");

    public static final ResourceKey<LootTable> OPEN_GRAVE = key("chests/gravewood/open_grave");
    public static final ResourceKey<LootTable> MAUSOLEUM = key("chests/gravewood/mausoleum");
    public static final ResourceKey<LootTable> CHAPEL = key("chests/gravewood/chapel");
    public static final ResourceKey<LootTable> BELFRY = key("chests/gravewood/belfry");
    public static final ResourceKey<LootTable> CROW_TRINKET = key("gameplay/crow_trinket");

    private final HolderLookup.Provider registries;

    ModChestLoot(HolderLookup.Provider registries) {
        this.registries = registries;
    }

    private static ResourceKey<LootTable> key(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, TFAscension.id(path));
    }

    private static LootItem.Builder<?> item(ItemLike item, int weight, float min, float max) {
        return LootItem.lootTableItem(item).setWeight(weight).apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)));
    }

    private LootItem.Builder<?> book(int weight) {
        return LootItem.lootTableItem(Items.BOOK).setWeight(weight).apply(EnchantRandomlyFunction.randomApplicableEnchantment(registries));
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> out) {
        gravewood(out);
        out.accept(KEEP, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(item(ModItems.GLOAMSTEEL_FRAGMENT.get(), 10, 1, 3))
                        .add(item(TFItems.KNIGHTMETAL_INGOT.get(), 8, 1, 3))
                        .add(item(TFItems.STEELEAF_INGOT.get(), 6, 2, 4))
                        .add(item(Items.GOLDEN_APPLE, 5, 1, 2))
                        .add(item(ModItems.DAWN_DEW_VIAL.get(), 3, 1, 1))
                        .add(item(Items.EXPERIENCE_BOTTLE, 6, 2, 6))
                        .add(book(5))));
        out.accept(BELL_TOWER, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(item(ModItems.BELL_BRONZE_INGOT.get(), 10, 2, 5))
                        .add(item(ModItems.GLOAMSTEEL_FRAGMENT.get(), 8, 1, 3))
                        .add(item(TFItems.FIERY_INGOT.get(), 5, 1, 2))
                        .add(item(Items.AMETHYST_SHARD, 6, 2, 6))
                        .add(item(ModItems.TOWER_SIGIL.get(), 4, 1, 1))
                        .add(book(5))));
        out.accept(DUNGEON, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(item(ModItems.GLOAMSTEEL_FRAGMENT.get(), 10, 2, 4))
                        .add(item(ModItems.GLOAMSTEEL_INGOT.get(), 4, 1, 2))
                        .add(item(ModItems.DAWN_DEW_VIAL.get(), 6, 1, 2))
                        .add(item(ModItems.WARDEN_KEY.get(), 5, 1, 1))
                        .add(item(ModItems.PINK_RUNE_SHARD.get(), 6, 1, 2))
                        .add(item(TFItems.FIERY_INGOT.get(), 5, 1, 2))
                        .add(item(TFItems.KNIGHTMETAL_INGOT.get(), 6, 1, 3))
                        .add(item(Items.DIAMOND, 4, 1, 3))
                        .add(book(6))));
        out.accept(SealedReliquaryBlock.DUNGEON_VAULT_LOOT, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(item(ModItems.GLOAMSTEEL_INGOT.get(), 1, 2, 4)))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(item(ModItems.DAWN_DEW_VIAL.get(), 6, 1, 2))
                        .add(item(ModItems.DAWN_UPGRADE_TEMPLATE.get(), 5, 1, 1))
                        .add(item(ModItems.TOWER_SIGIL.get(), 5, 1, 1)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(2, 3))
                        .add(item(Items.NETHERITE_SCRAP, 4, 1, 2))
                        .add(item(Items.ENCHANTED_GOLDEN_APPLE, 2, 1, 1))
                        .add(item(TFItems.CARMINITE.get(), 6, 2, 5))
                        .add(item(ModBlocks.CHAINED_PILGRIM_STATUE.get(), 3, 1, 1))
                        .add(book(8))));
        out.accept(SealedReliquaryBlock.TOWER_VAULT_LOOT, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(item(ModItems.GLOAMSTEEL_INGOT.get(), 1, 2, 3)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(2, 4))
                        .add(item(ModItems.DAWN_UPGRADE_TEMPLATE.get(), 5, 1, 1))
                        .add(item(ModItems.DAWN_DEW_VIAL.get(), 6, 1, 2))
                        .add(item(Items.DIAMOND, 6, 2, 5))
                        .add(item(Items.ENCHANTED_GOLDEN_APPLE, 3, 1, 1))
                        .add(item(ModBlocks.BELL_SERAPH_STATUE.get(), 3, 1, 1))
                        .add(book(8))));
        out.accept(TOWER_OBSERVATORY, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(item(ModItems.BLUE_RUNE_SHARD.get(), 9, 1, 3))
                        .add(item(ModItems.GLOAMSTEEL_FRAGMENT.get(), 8, 1, 3))
                        .add(item(Items.AMETHYST_SHARD, 7, 2, 6))
                        .add(item(Items.SPYGLASS, 3, 1, 1))
                        .add(item(ModItems.TOWER_SIGIL.get(), 5, 1, 1))
                        .add(item(ModBlocks.CONSTELLATION_TAPESTRY.get(), 4, 1, 2))
                        .add(book(6))));
        out.accept(TOWER_ARMORY, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(item(TFItems.KNIGHTMETAL_INGOT.get(), 10, 2, 4))
                        .add(item(ModItems.GLOAMSTEEL_FRAGMENT.get(), 9, 2, 4))
                        .add(item(ModItems.BELL_BRONZE_INGOT.get(), 7, 2, 4))
                        .add(item(ModItems.DAWN_DEW_VIAL.get(), 4, 1, 1))
                        .add(item(ModItems.TOWER_SIGIL.get(), 4, 1, 1))
                        .add(item(Items.GOLDEN_APPLE, 5, 1, 2))
                        .add(book(4))));
        out.accept(TOWER_ARCHIVE, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(book(12))
                        .add(item(Items.EXPERIENCE_BOTTLE, 9, 4, 10))
                        .add(item(ModItems.YELLOW_RUNE_SHARD.get(), 7, 1, 2))
                        .add(item(ModItems.TOWER_SIGIL.get(), 5, 1, 1))
                        .add(item(ModBlocks.REGENT_TAPESTRY.get(), 4, 1, 2))
                        .add(item(ModItems.GLOAMSTEEL_FRAGMENT.get(), 6, 1, 3))));
        out.accept(TOWER_TREASURY, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(item(ModItems.TOWER_SIGIL.get(), 1, 1, 1)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(item(ModItems.GLOAMSTEEL_INGOT.get(), 8, 1, 2))
                        .add(item(ModItems.DAWN_UPGRADE_TEMPLATE.get(), 5, 1, 1))
                        .add(item(ModItems.DAWN_DEW_VIAL.get(), 6, 1, 2))
                        .add(item(Items.DIAMOND, 6, 2, 4))
                        .add(item(Items.GOLD_BLOCK, 3, 1, 2))
                        .add(book(6))));
        out.accept(KEEP_TREASURY, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(item(ModItems.GLOAMSTEEL_INGOT.get(), 1, 4, 6)))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(item(ModItems.DAWN_UPGRADE_TEMPLATE.get(), 1, 2, 2)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(item(ModItems.DAWN_DEW_VIAL.get(), 8, 2, 3))
                        .add(item(Items.ENCHANTED_GOLDEN_APPLE, 4, 1, 2))
                        .add(item(Items.DIAMOND_BLOCK, 4, 1, 2))
                        .add(item(Items.NETHERITE_INGOT, 2, 1, 1))
                        .add(book(10))));

        out.accept(FORGE, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(item(ModItems.GLOAMSTEEL_FRAGMENT.get(), 10, 2, 4))
                        .add(item(ModItems.GLOAMSTEEL_INGOT.get(), 3, 1, 1))
                        .add(item(TFItems.FIERY_INGOT.get(), 6, 1, 3))
                        .add(item(TFItems.KNIGHTMETAL_INGOT.get(), 8, 2, 4))
                        .add(item(Items.NETHERITE_SCRAP, 2, 1, 1))
                        .add(item(ModItems.DAWN_UPGRADE_TEMPLATE.get(), 3, 1, 1))));
        out.accept(GAZEBO, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(4, 6))
                        .add(item(ModItems.GLOAMSTEEL_INGOT.get(), 8, 1, 3))
                        .add(item(Items.DIAMOND, 6, 2, 4))
                        .add(item(Items.ENCHANTED_GOLDEN_APPLE, 1, 1, 1))
                        .add(item(ModItems.DAWN_UPGRADE_TEMPLATE.get(), 3, 1, 1))
                        .add(book(6))));
        out.accept(PedestalOfAscensionBlock.REWARD, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(item(ModItems.GLOAMSTEEL_INGOT.get(), 1, 2, 3)))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(item(Items.ENCHANTED_GOLDEN_APPLE, 1, 1, 1)))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(2)).add(book(1))));
    }

    public static final TagKey<Structure> ON_SEXTON_MAPS =
            TagKey.create(Registries.STRUCTURE, TFAscension.id("on_sexton_maps"));

    private static LootItem.Builder<?> sextonMap(int weight) {
        return LootItem.lootTableItem(Items.MAP).setWeight(weight)
                .apply(ExplorationMapFunction.makeExplorationMap()
                        .setDestination(ON_SEXTON_MAPS)
                        .setMapDecoration(MapDecorationTypes.RED_X)
                        .setZoom((byte) 1)
                        .setSearchRadius(100)
                        .setSkipKnownStructures(false))
                .apply(SetNameFunction.setName(
                        Component.translatable("item.tfascension.sexton_map"),
                        SetNameFunction.Target.ITEM_NAME));
    }

    private void gravewood(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> out) {
        out.accept(OPEN_GRAVE, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 6))
                        .add(item(Items.BONE, 12, 2, 6))
                        .add(item(Items.ROTTEN_FLESH, 10, 1, 4))
                        .add(item(Items.GOLD_NUGGET, 8, 2, 7))
                        .add(item(Items.IRON_NUGGET, 8, 3, 9))
                        .add(item(Items.EMERALD, 4, 1, 3))
                        .add(item(ModBlocks.GHOSTCAP.get(), 5, 1, 3))
                        .add(item(Items.NAME_TAG, 2, 1, 1))
                        .add(item(ModItems.SOUL_SPARK.get(), 2, 1, 1))
                        .add(book(2)))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(sextonMap(1))
                        .add(EmptyLootItem.emptyItem().setWeight(4))));
        out.accept(MAUSOLEUM, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(4, 7))
                        .add(item(Items.BONE, 10, 3, 8))
                        .add(item(Items.GOLD_INGOT, 8, 1, 4))
                        .add(item(Items.IRON_INGOT, 8, 2, 5))
                        .add(item(Items.EMERALD, 6, 2, 5))
                        .add(item(TFItems.IRONWOOD_INGOT.get(), 6, 1, 3))
                        .add(item(TFItems.TORCHBERRIES.get(), 5, 2, 6))
                        .add(item(ModItems.SOUL_SPARK.get(), 3, 1, 2))
                        .add(item(Items.GOLDEN_APPLE, 3, 1, 1))
                        .add(item(TFItems.CHARM_OF_KEEPING_1.get(), 2, 1, 1))
                        .add(book(5)))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(sextonMap(1))));
        out.accept(CHAPEL, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(5, 8))
                        .add(item(Items.EMERALD, 10, 3, 8))
                        .add(item(Items.GOLD_INGOT, 8, 2, 6))
                        .add(item(Items.DIAMOND, 5, 1, 3))
                        .add(item(TFItems.STEELEAF_INGOT.get(), 6, 2, 4))
                        .add(item(TFItems.IRONWOOD_INGOT.get(), 6, 2, 4))
                        .add(item(ModItems.SOUL_SPARK.get(), 6, 1, 3))
                        .add(item(Items.GOLDEN_APPLE, 5, 1, 2))
                        .add(item(TFItems.CHARM_OF_LIFE_1.get(), 3, 1, 1))
                        .add(item(Items.EXPERIENCE_BOTTLE, 5, 3, 8))
                        .add(book(8))));
        out.accept(BELFRY, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(item(Items.CANDLE, 8, 2, 6))
                        .add(item(Items.EMERALD, 6, 2, 5))
                        .add(item(Items.AMETHYST_SHARD, 6, 2, 6))
                        .add(item(Items.SOUL_LANTERN, 5, 1, 2))
                        .add(item(TFItems.RAVEN_FEATHER.get(), 6, 2, 5))
                        .add(item(ModItems.SOUL_SPARK.get(), 3, 1, 1))
                        .add(book(3))));
        out.accept(CROW_TRINKET, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(item(Items.GOLD_NUGGET, 30, 1, 4))
                        .add(item(Items.IRON_NUGGET, 30, 2, 5))
                        .add(item(Items.BONE_MEAL, 20, 1, 3))
                        .add(item(TFItems.TORCHBERRIES.get(), 10, 1, 3))
                        .add(item(ModBlocks.GHOSTCAP.get(), 10, 1, 2))
                        .add(item(Items.AMETHYST_SHARD, 6, 1, 2))
                        .add(item(Items.EMERALD, 5, 1, 1))
                        .add(item(TFItems.RAVEN_FEATHER.get(), 6, 1, 2))
                        .add(item(ModItems.SOUL_SPARK.get(), 2, 1, 1))));
    }
}
