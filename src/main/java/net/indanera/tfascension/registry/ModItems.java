package net.indanera.tfascension.registry;

import java.util.List;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.item.BellHammerItem;
import net.indanera.tfascension.item.ChroniclePageItem;
import net.indanera.tfascension.item.DawnArmorItem;
import net.indanera.tfascension.item.EclipseBladeItem;
import net.indanera.tfascension.item.GloamsteelTier;
import net.indanera.tfascension.item.RegentKeyItem;
import net.indanera.tfascension.item.RegentScepterItem;
import net.indanera.tfascension.item.RegentTalismanItem;
import net.indanera.tfascension.item.RuneBowItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TFAscension.MOD_ID);

    public static final DeferredItem<Item> GLOAMSTEEL_FRAGMENT = ITEMS.registerSimpleItem("gloamsteel_fragment");
    public static final DeferredItem<Item> GLOAMSTEEL_INGOT = ITEMS.registerSimpleItem("gloamsteel_ingot", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> BELL_BRONZE_INGOT = ITEMS.registerSimpleItem("bell_bronze_ingot");
    public static final DeferredItem<Item> YELLOW_RUNE_SHARD = ITEMS.registerSimpleItem("yellow_rune_shard");
    public static final DeferredItem<Item> BLUE_RUNE_SHARD = ITEMS.registerSimpleItem("blue_rune_shard");
    public static final DeferredItem<Item> PINK_RUNE_SHARD = ITEMS.registerSimpleItem("pink_rune_shard");
    public static final DeferredItem<ChroniclePageItem> CHRONICLE_PAGE = ITEMS.registerItem("chronicle_page", ChroniclePageItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<RegentTalismanItem> REGENT_TALISMAN = ITEMS.registerItem("regent_talisman", RegentTalismanItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());

    public static final DeferredItem<DeferredSpawnEggItem> RUNE_SENTINEL_SPAWN_EGG = ITEMS.register("rune_sentinel_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.RUNE_SENTINEL, 0xD8D0CC, 0x5C3A76, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> TWILIGHT_REGENT_SPAWN_EGG = ITEMS.register("twilight_regent_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.TWILIGHT_REGENT, 0x3E2E5C, 0xB26EEC, new Item.Properties()));
    public static final DeferredItem<ArmorItem> DAWN_HELMET = armor("dawn_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<ArmorItem> DAWN_CHESTPLATE = armor("dawn_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<ArmorItem> DAWN_LEGGINGS = armor("dawn_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<ArmorItem> DAWN_BOOTS = armor("dawn_boots", ArmorItem.Type.BOOTS);
    public static final DeferredItem<ArmorItem> REGENT_CROWN = ITEMS.register("regent_crown", () -> new ArmorItem(ModArmorMaterials.REGENT_CROWN,
            ArmorItem.Type.HELMET, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant().durability(ArmorItem.Type.HELMET.getDurability(40))));
    public static final DeferredItem<RegentScepterItem> REGENT_SCEPTER = ITEMS.register("regent_scepter", () -> new RegentScepterItem(
            new Item.Properties().rarity(Rarity.EPIC).fireResistant().attributes(SwordItem.createAttributes(GloamsteelTier.INSTANCE, 3, -2.8f))));
    public static final DeferredItem<EclipseBladeItem> ECLIPSE_BLADE = ITEMS.register("eclipse_blade", () -> new EclipseBladeItem(
            new Item.Properties().rarity(Rarity.RARE).fireResistant().attributes(SwordItem.createAttributes(GloamsteelTier.INSTANCE, 4, -2.4f))));
    public static final DeferredItem<BellHammerItem> BELL_HAMMER = ITEMS.register("bell_hammer", () -> new BellHammerItem(
            new Item.Properties().rarity(Rarity.UNCOMMON).attributes(SwordItem.createAttributes(Tiers.DIAMOND, 6, -3.1f))));
    public static final DeferredItem<RuneBowItem> RUNE_BOW = ITEMS.register("rune_bow",
            () -> new RuneBowItem(new Item.Properties().durability(800).rarity(Rarity.RARE)));
    public static final DeferredItem<RegentKeyItem> REGENT_KEY = ITEMS.register("regent_key",
            () -> new RegentKeyItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final DeferredItem<SmithingTemplateItem> DAWN_UPGRADE_TEMPLATE = ITEMS.register("dawn_upgrade_template", ModItems::template);

    private static DeferredItem<ArmorItem> armor(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new DawnArmorItem(type,
                new Item.Properties().rarity(Rarity.RARE).fireResistant().durability(type.getDurability(42))));
    }

    private static SmithingTemplateItem template() {
        var gray = ChatFormatting.GRAY;
        var blue = ChatFormatting.BLUE;
        return new SmithingTemplateItem(
                Component.translatable("item.tfascension.dawn_upgrade_template.applies_to").withStyle(blue),
                Component.translatable("item.tfascension.dawn_upgrade_template.ingredients").withStyle(blue),
                Component.translatable("item.tfascension.dawn_upgrade_template.upgrade").withStyle(gray),
                Component.translatable("item.tfascension.dawn_upgrade_template.base_slot"),
                Component.translatable("item.tfascension.dawn_upgrade_template.addition_slot"),
                List.of(ResourceLocation.withDefaultNamespace("item/empty_armor_slot_helmet"),
                        ResourceLocation.withDefaultNamespace("item/empty_armor_slot_chestplate"),
                        ResourceLocation.withDefaultNamespace("item/empty_armor_slot_leggings"),
                        ResourceLocation.withDefaultNamespace("item/empty_armor_slot_boots"),
                        ResourceLocation.withDefaultNamespace("item/empty_slot_sword")),
                List.of(ResourceLocation.withDefaultNamespace("item/empty_slot_ingot")));
    }

    public static final DeferredItem<Item> HOT_BILLET = ITEMS.registerSimpleItem("hot_billet", new Item.Properties().fireResistant());
    public static final DeferredItem<DeferredSpawnEggItem> FIELDWEAVER_SPAWN_EGG = ITEMS.register("fieldweaver_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.FIELDWEAVER, 0xC8C0D0, 0x5C3A76, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> GLOAM_WISP_SPAWN_EGG = ITEMS.register("gloam_wisp_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.GLOAM_WISP, 0x3A3450, 0xFFD58A, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HOLLOW_COURTIER_SPAWN_EGG = ITEMS.register("hollow_courtier_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.HOLLOW_COURTIER, 0xB8D4EC, 0x3E2E5C, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> BELLWARDEN_SPAWN_EGG = ITEMS.register("bellwarden_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.BELLWARDEN, 0xB0884E, 0xD8D0CC, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> GLOAMSMITH_SPAWN_EGG = ITEMS.register("gloamsmith_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.GLOAMSMITH, 0x4A424A, 0xFF8C3C, new Item.Properties()));

    static {
        for (var block : ModBlocks.BLOCKS.getEntries()) {
            if (block != ModBlocks.DISSOLVED_FIELD && block != ModBlocks.RUNE_BARRIER) {
                ITEMS.registerSimpleBlockItem(block);
            }
        }
    }

    private ModItems() {}
}
