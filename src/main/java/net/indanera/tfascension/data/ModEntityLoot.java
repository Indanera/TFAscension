package net.indanera.tfascension.data;

import java.util.stream.Stream;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFItems;

final class ModEntityLoot extends EntityLootSubProvider {
    ModEntityLoot(HolderLookup.Provider registries) {
        super(FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    public void generate() {
        add(ModEntities.RUNE_SENTINEL.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(TFBlocks.CASTLE_BRICK.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(0, 2)))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1)))))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .add(LootItem.lootTableItem(ModItems.GLOAMSTEEL_FRAGMENT.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(0, 1)))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1))))));
        add(ModEntities.FIELDWEAVER.get(), LootTable.lootTable()
                .withPool(drop(ModItems.GLOAMSTEEL_FRAGMENT.get(), 0, 1, true, registries))
                .withPool(drop(Items.STRING, 1, 3, false, registries)));
        add(ModEntities.GLOAM_WISP.get(), LootTable.lootTable()
                .withPool(drop(Items.GLOWSTONE_DUST, 0, 2, false, registries)));
        add(ModEntities.HOLLOW_COURTIER.get(), LootTable.lootTable()
                .withPool(drop(ModItems.GLOAMSTEEL_FRAGMENT.get(), 0, 2, true, registries))
                .withPool(drop(Items.GOLD_NUGGET, 1, 4, false, registries)));
        add(ModEntities.CHAIN_WARDEN.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(registries, 0.7f, 0.1f))
                        .add(LootItem.lootTableItem(ModItems.WARDEN_KEY.get())))
                .withPool(drop(ModItems.GLOAMSTEEL_FRAGMENT.get(), 1, 2, true, registries))
                .withPool(drop(Items.IRON_CHAIN, 1, 3, false, registries)));
        add(ModEntities.GLOOM_CRAWLER.get(), LootTable.lootTable()
                .withPool(drop(ModItems.GLOAMSTEEL_FRAGMENT.get(), 0, 1, true, registries))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(registries, 0.35f, 0.08f))
                        .add(LootItem.lootTableItem(ModItems.PINK_RUNE_SHARD.get())))
                .withPool(drop(Items.AMETHYST_SHARD, 1, 2, false, registries)));
        add(ModEntities.SHACKLED_WRAITH.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(registries, 0.4f, 0.1f))
                        .add(LootItem.lootTableItem(ModItems.SOUL_SPARK.get())))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(registries, 0.3f, 0.08f))
                        .add(LootItem.lootTableItem(ModItems.BLUE_RUNE_SHARD.get())))
                .withPool(drop(Items.GLOWSTONE_DUST, 1, 2, false, registries)));
        add(ModEntities.BELLWARDEN.get(), LootTable.lootTable()
                .withPool(drop(ModItems.BELL_BRONZE_INGOT.get(), 4, 8, false, registries))
                .withPool(drop(ModItems.GLOAMSTEEL_FRAGMENT.get(), 2, 4, false, registries)));
        add(ModEntities.GLOAMSMITH.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(ModItems.REGENT_TALISMAN.get())))
                .withPool(drop(ModItems.DAWN_UPGRADE_TEMPLATE.get(), 1, 2, false, registries))
                .withPool(drop(ModItems.GLOAMSTEEL_FRAGMENT.get(), 3, 6, false, registries)));
        add(ModEntities.TWILIGHT_REGENT.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(ModBlocks.REGENT_TROPHY.get())))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(ModItems.REGENT_CROWN.get())))
                .withPool(drop(ModItems.DAWN_UPGRADE_TEMPLATE.get(), 2, 3, false, registries))
                .withPool(drop(ModItems.GLOAMSTEEL_INGOT.get(), 4, 6, false, registries))
                .withPool(drop(Items.DIAMOND, 4, 8, false, registries))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(Items.ENCHANTED_GOLDEN_APPLE))));
        add(ModEntities.LANTERN_MOTH.get(), LootTable.lootTable()
                .withPool(drop(Items.GLOWSTONE_DUST, 0, 2, false, registries))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(registries, 0.45f, 0.12f))
                        .add(LootItem.lootTableItem(ModItems.GLIMMER_NECTAR.get()))));
        add(ModEntities.SPOREBACK_HEDGEHOG.get(), LootTable.lootTable()
                .withPool(drop(ModItems.TWILIGHT_MOREL.get(), 1, 2, false, registries))
                .withPool(drop(Items.MOSS_BLOCK, 0, 1, false, registries)));
        add(ModEntities.BRAMBLE_STAG.get(), LootTable.lootTable()
                .withPool(drop(ModItems.THORNBERRY.get(), 1, 3, false, registries))
                .withPool(drop(Items.LEATHER, 1, 2, false, registries)));
        add(ModEntities.CINDER_NEWT.get(), LootTable.lootTable()
                .withPool(drop(ModItems.CINDER_PEPPER.get(), 1, 2, false, registries))
                .withPool(drop(Items.MAGMA_CREAM, 0, 1, true, registries)));
        add(ModEntities.GLACIER_OWL.get(), LootTable.lootTable()
                .withPool(drop(Items.FEATHER, 1, 3, false, registries))
                .withPool(drop(ModItems.FROSTBERRY.get(), 1, 2, false, registries)));

        add(ModEntities.CARRION_CROW.get(), LootTable.lootTable()
                .withPool(drop(Items.FEATHER, 0, 2, false, registries))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(registries, 0.25f, 0.08f))
                        .add(LootItem.lootTableItem(TFItems.RAVEN_FEATHER.get()))));
        add(ModEntities.LOST_SOUL.get(), LootTable.lootTable());
        add(ModEntities.SCARECROW.get(), LootTable.lootTable()
                .withPool(drop(Items.WHEAT, 1, 3, false, registries))
                .withPool(drop(Items.PUMPKIN_SEEDS, 0, 2, false, registries))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(registries, 0.12f, 0.05f))
                        .add(LootItem.lootTableItem(Items.CARVED_PUMPKIN))));
        add(ModEntities.SEXTON.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(ModItems.SEXTON_SPADE.get())))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(ModItems.GRAVE_LANTERN.get())))
                .withPool(drop(ModItems.SOUL_SPARK.get(), 2, 3, false, registries))
                .withPool(drop(Items.EMERALD, 3, 6, false, registries))
                .withPool(drop(Items.BONE, 3, 6, false, registries)));
    }

    private static LootPool.Builder drop(ItemLike item, float min, float max, boolean playerKill,
                                         HolderLookup.Provider registries) {
        var pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1))));
        return playerKill ? pool.when(LootItemKilledByPlayerCondition.killedByPlayer()) : pool;
    }

    @Override
    protected Stream<EntityType<?>> getKnownEntityTypes() {
        return ModEntities.ENTITIES.getEntries().stream().map(h -> h.get());
    }
}
