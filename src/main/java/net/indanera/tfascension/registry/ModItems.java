package net.indanera.tfascension.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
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
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

public final class ModItems {
    private static final List<Item> ENTRIES = new ArrayList<>();

    public static final Item GLOAMSTEEL_FRAGMENT = registerSimpleItem("gloamsteel_fragment");
    public static final Item GLOAMSTEEL_INGOT = registerSimpleItem("gloamsteel_ingot", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final Item BELL_BRONZE_INGOT = registerSimpleItem("bell_bronze_ingot");
    public static final Item YELLOW_RUNE_SHARD = registerSimpleItem("yellow_rune_shard");
    public static final Item BLUE_RUNE_SHARD = registerSimpleItem("blue_rune_shard");
    public static final Item PINK_RUNE_SHARD = registerSimpleItem("pink_rune_shard");
    public static final ChroniclePageItem CHRONICLE_PAGE = registerItem("chronicle_page", ChroniclePageItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final RegentTalismanItem REGENT_TALISMAN = registerItem("regent_talisman", RegentTalismanItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());

    public static final SpawnEggItem RUNE_SENTINEL_SPAWN_EGG = register("rune_sentinel_spawn_egg",
            () -> new SpawnEggItem(ModEntities.RUNE_SENTINEL, 0xD8D0CC, 0x5C3A76, new Item.Properties()));
    public static final SpawnEggItem TWILIGHT_REGENT_SPAWN_EGG = register("twilight_regent_spawn_egg",
            () -> new SpawnEggItem(ModEntities.TWILIGHT_REGENT, 0x3E2E5C, 0xB26EEC, new Item.Properties()));
    public static final ArmorItem DAWN_HELMET = armor("dawn_helmet", ArmorItem.Type.HELMET);
    public static final ArmorItem DAWN_CHESTPLATE = armor("dawn_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final ArmorItem DAWN_LEGGINGS = armor("dawn_leggings", ArmorItem.Type.LEGGINGS);
    public static final ArmorItem DAWN_BOOTS = armor("dawn_boots", ArmorItem.Type.BOOTS);
    public static final ArmorItem REGENT_CROWN = register("regent_crown", () -> new ArmorItem(ModArmorMaterials.REGENT_CROWN,
            ArmorItem.Type.HELMET, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant().durability(ArmorItem.Type.HELMET.getDurability(40))));
    public static final RegentScepterItem REGENT_SCEPTER = register("regent_scepter", () -> new RegentScepterItem(
            new Item.Properties().rarity(Rarity.EPIC).fireResistant().attributes(SwordItem.createAttributes(GloamsteelTier.INSTANCE, 3, -2.8f))));
    public static final EclipseBladeItem ECLIPSE_BLADE = register("eclipse_blade", () -> new EclipseBladeItem(
            new Item.Properties().rarity(Rarity.RARE).fireResistant().attributes(SwordItem.createAttributes(GloamsteelTier.INSTANCE, 4, -2.4f))));
    public static final BellHammerItem BELL_HAMMER = register("bell_hammer", () -> new BellHammerItem(
            new Item.Properties().rarity(Rarity.UNCOMMON).attributes(SwordItem.createAttributes(Tiers.DIAMOND, 6, -3.1f))));
    public static final RuneBowItem RUNE_BOW = register("rune_bow",
            () -> new RuneBowItem(new Item.Properties().durability(800).rarity(Rarity.RARE)));
    public static final RegentKeyItem REGENT_KEY = register("regent_key",
            () -> new RegentKeyItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final SmithingTemplateItem DAWN_UPGRADE_TEMPLATE = register("dawn_upgrade_template", ModItems::template);

    private static ArmorItem armor(String name, ArmorItem.Type type) {
        return register(name, () -> new DawnArmorItem(type,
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

    public static final Item HOT_BILLET = registerSimpleItem("hot_billet", new Item.Properties().fireResistant());
    public static final SpawnEggItem FIELDWEAVER_SPAWN_EGG = register("fieldweaver_spawn_egg",
            () -> new SpawnEggItem(ModEntities.FIELDWEAVER, 0xC8C0D0, 0x5C3A76, new Item.Properties()));
    public static final SpawnEggItem GLOAM_WISP_SPAWN_EGG = register("gloam_wisp_spawn_egg",
            () -> new SpawnEggItem(ModEntities.GLOAM_WISP, 0x3A3450, 0xFFD58A, new Item.Properties()));
    public static final SpawnEggItem HOLLOW_COURTIER_SPAWN_EGG = register("hollow_courtier_spawn_egg",
            () -> new SpawnEggItem(ModEntities.HOLLOW_COURTIER, 0xB8D4EC, 0x3E2E5C, new Item.Properties()));
    public static final SpawnEggItem BELLWARDEN_SPAWN_EGG = register("bellwarden_spawn_egg",
            () -> new SpawnEggItem(ModEntities.BELLWARDEN, 0xB0884E, 0xD8D0CC, new Item.Properties()));
    public static final SpawnEggItem GLOAMSMITH_SPAWN_EGG = register("gloamsmith_spawn_egg",
            () -> new SpawnEggItem(ModEntities.GLOAMSMITH, 0x4A424A, 0xFF8C3C, new Item.Properties()));

    static {
        for (var block : ModBlocks.entries()) {
            if (block != ModBlocks.DISSOLVED_FIELD && block != ModBlocks.RUNE_BARRIER) {
                registerBlockItem(block);
            }
        }
    }

    static List<Item> entries() {
        return List.copyOf(ENTRIES);
    }

    private static <T extends Item> T registerItem(String name, Function<Item.Properties, T> factory,
                                                       Item.Properties properties) {
        T value = Registry.register(BuiltInRegistries.ITEM, TFAscension.id(name),
                factory.apply(properties));
        ENTRIES.add(value);
        return value;
    }

    private static Item registerSimpleItem(String name, Item.Properties properties) {
        return registerItem(name, Item::new, properties);
    }

    private static Item registerSimpleItem(String name) {
        return registerSimpleItem(name, new Item.Properties());
    }

    private static void registerBlockItem(net.minecraft.world.level.block.Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        registerItem(name, properties -> new BlockItem(block, properties), new Item.Properties());
    }

    private static <T extends Item> T register(String name, Supplier<T> factory) {
        T value = Registry.register(BuiltInRegistries.ITEM, TFAscension.id(name), factory.get());
        ENTRIES.add(value);
        return value;
    }

    public static void register() {}

    private ModItems() {}
}
