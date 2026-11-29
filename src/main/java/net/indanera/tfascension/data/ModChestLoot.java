package net.indanera.tfascension.data;

import java.util.function.BiConsumer;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.PedestalOfAscensionBlock;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import twilightforest.init.TFItems;

final class ModChestLoot implements LootTableSubProvider {
    public static final ResourceKey<LootTable> KEEP = key("chests/final_castle/keep");
    public static final ResourceKey<LootTable> BELL_TOWER = key("chests/final_castle/bell_tower");
    public static final ResourceKey<LootTable> DUNGEON = key("chests/final_castle/dungeon");
    public static final ResourceKey<LootTable> FORGE = key("chests/final_castle/forge");
    public static final ResourceKey<LootTable> GAZEBO = key("chests/final_castle/gazebo");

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
        out.accept(KEEP, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(item(ModItems.GLOAMSTEEL_FRAGMENT.get(), 10, 1, 3))
                        .add(item(TFItems.KNIGHTMETAL_INGOT.get(), 8, 1, 3))
                        .add(item(TFItems.STEELEAF_INGOT.get(), 8, 2, 4))
                        .add(item(Items.GOLDEN_APPLE, 4, 1, 2))
                        .add(item(Items.EXPERIENCE_BOTTLE, 6, 2, 6))
                        .add(book(4))));
        out.accept(BELL_TOWER, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(item(ModItems.BELL_BRONZE_INGOT.get(), 10, 2, 5))
                        .add(item(ModItems.GLOAMSTEEL_FRAGMENT.get(), 8, 1, 3))
                        .add(item(TFItems.FIERY_INGOT.get(), 5, 1, 2))
                        .add(item(Items.AMETHYST_SHARD, 6, 2, 6))
                        .add(book(5))));
        out.accept(DUNGEON, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(2, 4))
                        .add(item(ModItems.GLOAMSTEEL_FRAGMENT.get(), 10, 1, 2))
                        .add(item(TFItems.ARMOR_SHARD_CLUSTER.get(), 6, 1, 2))
                        .add(item(Items.ENDER_PEARL, 6, 1, 3))
                        .add(item(Items.GOLD_INGOT, 8, 2, 5))
                        .add(item(Items.SOUL_LANTERN, 3, 1, 2))));
        out.accept(FORGE, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(item(ModItems.GLOAMSTEEL_FRAGMENT.get(), 10, 2, 4))
                        .add(item(ModItems.GLOAMSTEEL_INGOT.get(), 3, 1, 1))
                        .add(item(TFItems.FIERY_INGOT.get(), 6, 1, 3))
                        .add(item(TFItems.KNIGHTMETAL_INGOT.get(), 8, 2, 4))
                        .add(item(Items.NETHERITE_SCRAP, 2, 1, 1))
                        .add(item(ModItems.DAWN_UPGRADE_TEMPLATE.get(), 3, 1, 1))))
        ;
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
}
