package net.indanera.tfascension.registry;

import java.util.List;
import java.util.function.Supplier;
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
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TFAscension.MOD_ID);

    public static final DeferredItem<Item> GLOAMSTEEL_FRAGMENT = ITEMS.registerSimpleItem("gloamsteel_fragment");
    public static final DeferredItem<Item> GLOAMSTEEL_INGOT = ITEMS.registerSimpleItem("gloamsteel_ingot", () -> new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> BELL_BRONZE_INGOT = ITEMS.registerSimpleItem("bell_bronze_ingot");
    public static final DeferredItem<Item> YELLOW_RUNE_SHARD = ITEMS.registerSimpleItem("yellow_rune_shard");
    public static final DeferredItem<Item> BLUE_RUNE_SHARD = ITEMS.registerSimpleItem("blue_rune_shard");
    public static final DeferredItem<Item> PINK_RUNE_SHARD = ITEMS.registerSimpleItem("pink_rune_shard");
    public static final DeferredItem<ChroniclePageItem> CHRONICLE_PAGE = ITEMS.registerItem("chronicle_page", ChroniclePageItem::new,
            () -> new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<RegentTalismanItem> REGENT_TALISMAN = ITEMS.registerItem("regent_talisman", RegentTalismanItem::new,
            () -> new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());

    public static final DeferredItem<SpawnEggItem> RUNE_SENTINEL_SPAWN_EGG = egg("rune_sentinel_spawn_egg", ModEntities.RUNE_SENTINEL);
    public static final DeferredItem<SpawnEggItem> TWILIGHT_REGENT_SPAWN_EGG = egg("twilight_regent_spawn_egg", ModEntities.TWILIGHT_REGENT);
    public static final DeferredItem<DawnArmorItem> DAWN_HELMET = armor("dawn_helmet", ArmorType.HELMET);
    public static final DeferredItem<DawnArmorItem> DAWN_CHESTPLATE = armor("dawn_chestplate", ArmorType.CHESTPLATE);
    public static final DeferredItem<DawnArmorItem> DAWN_LEGGINGS = armor("dawn_leggings", ArmorType.LEGGINGS);
    public static final DeferredItem<DawnArmorItem> DAWN_BOOTS = armor("dawn_boots", ArmorType.BOOTS);
    public static final DeferredItem<Item> REGENT_CROWN = ITEMS.registerSimpleItem("regent_crown", () -> new Item.Properties()
            .humanoidArmor(ModArmorMaterials.REGENT_CROWN, ArmorType.HELMET).stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    public static final DeferredItem<RegentScepterItem> REGENT_SCEPTER = ITEMS.registerItem("regent_scepter", RegentScepterItem::new,
            () -> new Item.Properties().sword(GloamsteelTier.MATERIAL, 3, -2.8f).rarity(Rarity.EPIC).fireResistant());
    public static final DeferredItem<EclipseBladeItem> ECLIPSE_BLADE = ITEMS.registerItem("eclipse_blade", EclipseBladeItem::new,
            () -> new Item.Properties().sword(GloamsteelTier.MATERIAL, 4, -2.4f).rarity(Rarity.RARE).fireResistant());
    public static final DeferredItem<BellHammerItem> BELL_HAMMER = ITEMS.registerItem("bell_hammer", BellHammerItem::new,
            () -> new Item.Properties().sword(ToolMaterial.DIAMOND, 6, -3.1f).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<RuneBowItem> RUNE_BOW = ITEMS.registerItem("rune_bow", RuneBowItem::new,
            () -> new Item.Properties().durability(800).rarity(Rarity.RARE));
    public static final DeferredItem<RegentKeyItem> REGENT_KEY = ITEMS.registerItem("regent_key", RegentKeyItem::new,
            () -> new Item.Properties().stacksTo(16).rarity(Rarity.EPIC));
    public static final DeferredItem<SmithingTemplateItem> DAWN_UPGRADE_TEMPLATE = ITEMS.registerItem("dawn_upgrade_template",
            ModItems::template, () -> new Item.Properties().rarity(Rarity.UNCOMMON));

    private static DeferredItem<DawnArmorItem> armor(String name, ArmorType type) {
        return ITEMS.registerItem(name, properties -> new DawnArmorItem(type, properties), () -> new Item.Properties()
                .humanoidArmor(ModArmorMaterials.DAWN_REGALIA, type).rarity(Rarity.RARE).fireResistant());
    }

    private static DeferredItem<SpawnEggItem> egg(String name, Supplier<? extends EntityType<?>> type) {
        return ITEMS.registerItem(name, SpawnEggItem::new, () -> new Item.Properties().spawnEgg(type.get()));
    }

    private static SmithingTemplateItem template(Item.Properties properties) {
        var gray = ChatFormatting.GRAY;
        var blue = ChatFormatting.BLUE;
        return new SmithingTemplateItem(
                Component.translatable("item.tfascension.dawn_upgrade_template.applies_to").withStyle(blue),
                Component.translatable("item.tfascension.dawn_upgrade_template.ingredients").withStyle(blue),
                Component.translatable("item.tfascension.dawn_upgrade_template.base_slot").withStyle(gray),
                Component.translatable("item.tfascension.dawn_upgrade_template.addition_slot").withStyle(gray),
                List.of(Identifier.withDefaultNamespace("container/slot/helmet"),
                        Identifier.withDefaultNamespace("container/slot/chestplate"),
                        Identifier.withDefaultNamespace("container/slot/leggings"),
                        Identifier.withDefaultNamespace("container/slot/boots"),
                        Identifier.withDefaultNamespace("container/slot/sword")),
                List.of(Identifier.withDefaultNamespace("container/slot/ingot")),
                properties);
    }

    public static final DeferredItem<Item> HOT_BILLET = ITEMS.registerSimpleItem("hot_billet", () -> new Item.Properties().fireResistant());
    public static final DeferredItem<SpawnEggItem> FIELDWEAVER_SPAWN_EGG = egg("fieldweaver_spawn_egg", ModEntities.FIELDWEAVER);
    public static final DeferredItem<SpawnEggItem> GLOAM_WISP_SPAWN_EGG = egg("gloam_wisp_spawn_egg", ModEntities.GLOAM_WISP);
    public static final DeferredItem<SpawnEggItem> HOLLOW_COURTIER_SPAWN_EGG = egg("hollow_courtier_spawn_egg", ModEntities.HOLLOW_COURTIER);
    public static final DeferredItem<SpawnEggItem> BELLWARDEN_SPAWN_EGG = egg("bellwarden_spawn_egg", ModEntities.BELLWARDEN);
    public static final DeferredItem<SpawnEggItem> GLOAMSMITH_SPAWN_EGG = egg("gloamsmith_spawn_egg", ModEntities.GLOAMSMITH);

    static {
        for (var block : ModBlocks.BLOCKS.getEntries()) {
            if (block != ModBlocks.DISSOLVED_FIELD && block != ModBlocks.RUNE_BARRIER) {
                ITEMS.registerSimpleBlockItem(block);
            }
        }
    }

    private ModItems() {}
}
