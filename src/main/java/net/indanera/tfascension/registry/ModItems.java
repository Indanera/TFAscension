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
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorType;

public final class ModItems {
    private static final List<Item> ENTRIES = new ArrayList<>();

    public static final Item GLOAMSTEEL_FRAGMENT = registerSimpleItem("gloamsteel_fragment");
    public static final Item GLOAMSTEEL_INGOT = registerSimpleItem("gloamsteel_ingot", () -> new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final Item BELL_BRONZE_INGOT = registerSimpleItem("bell_bronze_ingot");
    public static final Item YELLOW_RUNE_SHARD = registerSimpleItem("yellow_rune_shard");
    public static final Item BLUE_RUNE_SHARD = registerSimpleItem("blue_rune_shard");
    public static final Item PINK_RUNE_SHARD = registerSimpleItem("pink_rune_shard");
    public static final ChroniclePageItem CHRONICLE_PAGE = registerItem("chronicle_page", ChroniclePageItem::new,
            () -> new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final RegentTalismanItem REGENT_TALISMAN = registerItem("regent_talisman", RegentTalismanItem::new,
            () -> new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());

    public static final SpawnEggItem RUNE_SENTINEL_SPAWN_EGG = egg("rune_sentinel_spawn_egg", ModEntities.RUNE_SENTINEL);
    public static final SpawnEggItem TWILIGHT_REGENT_SPAWN_EGG = egg("twilight_regent_spawn_egg", ModEntities.TWILIGHT_REGENT);
    public static final DawnArmorItem DAWN_HELMET = armor("dawn_helmet", ArmorType.HELMET);
    public static final DawnArmorItem DAWN_CHESTPLATE = armor("dawn_chestplate", ArmorType.CHESTPLATE);
    public static final DawnArmorItem DAWN_LEGGINGS = armor("dawn_leggings", ArmorType.LEGGINGS);
    public static final DawnArmorItem DAWN_BOOTS = armor("dawn_boots", ArmorType.BOOTS);
    public static final Item REGENT_CROWN = registerSimpleItem("regent_crown", () -> new Item.Properties()
            .humanoidArmor(ModArmorMaterials.REGENT_CROWN, ArmorType.HELMET).stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    public static final RegentScepterItem REGENT_SCEPTER = registerItem("regent_scepter", RegentScepterItem::new,
            () -> new Item.Properties().sword(GloamsteelTier.MATERIAL, 3, -2.8f).rarity(Rarity.EPIC).fireResistant());
    public static final EclipseBladeItem ECLIPSE_BLADE = registerItem("eclipse_blade", EclipseBladeItem::new,
            () -> new Item.Properties().sword(GloamsteelTier.MATERIAL, 4, -2.4f).rarity(Rarity.RARE).fireResistant());
    public static final BellHammerItem BELL_HAMMER = registerItem("bell_hammer", BellHammerItem::new,
            () -> new Item.Properties().sword(ToolMaterial.DIAMOND, 6, -3.1f).rarity(Rarity.UNCOMMON));
    public static final RuneBowItem RUNE_BOW = registerItem("rune_bow", RuneBowItem::new,
            () -> new Item.Properties().durability(800).rarity(Rarity.RARE));
    public static final RegentKeyItem REGENT_KEY = registerItem("regent_key", RegentKeyItem::new,
            () -> new Item.Properties().stacksTo(16).rarity(Rarity.EPIC));
    public static final SmithingTemplateItem DAWN_UPGRADE_TEMPLATE = registerItem("dawn_upgrade_template",
            ModItems::template, () -> new Item.Properties().rarity(Rarity.UNCOMMON));

    private static DawnArmorItem armor(String name, ArmorType type) {
        return registerItem(name, properties -> new DawnArmorItem(type, properties), () -> new Item.Properties()
                .humanoidArmor(ModArmorMaterials.DAWN_REGALIA, type).rarity(Rarity.RARE).fireResistant());
    }

    private static SpawnEggItem egg(String name, EntityType<?> type) {
        return registerItem(name, SpawnEggItem::new, () -> new Item.Properties().spawnEgg(type));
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

    public static final Item HOT_BILLET = registerSimpleItem("hot_billet", () -> new Item.Properties().fireResistant());
    public static final SpawnEggItem FIELDWEAVER_SPAWN_EGG = egg("fieldweaver_spawn_egg", ModEntities.FIELDWEAVER);
    public static final SpawnEggItem GLOAM_WISP_SPAWN_EGG = egg("gloam_wisp_spawn_egg", ModEntities.GLOAM_WISP);
    public static final SpawnEggItem HOLLOW_COURTIER_SPAWN_EGG = egg("hollow_courtier_spawn_egg", ModEntities.HOLLOW_COURTIER);
    public static final SpawnEggItem BELLWARDEN_SPAWN_EGG = egg("bellwarden_spawn_egg", ModEntities.BELLWARDEN);
    public static final SpawnEggItem GLOAMSMITH_SPAWN_EGG = egg("gloamsmith_spawn_egg", ModEntities.GLOAMSMITH);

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
                                                       Supplier<Item.Properties> properties) {
        T value = Registry.register(BuiltInRegistries.ITEM, TFAscension.id(name),
                factory.apply(properties.get().setId(ResourceKey.create(Registries.ITEM, TFAscension.id(name)))));
        ENTRIES.add(value);
        return value;
    }

    private static Item registerSimpleItem(String name, Supplier<Item.Properties> properties) {
        return registerItem(name, Item::new, properties);
    }

    private static Item registerSimpleItem(String name) {
        return registerSimpleItem(name, Item.Properties::new);
    }

    private static void registerBlockItem(net.minecraft.world.level.block.Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        registerItem(name, properties -> new BlockItem(block, properties), () -> new Item.Properties().useBlockDescriptionPrefix());
    }

    public static void register() {}

    private ModItems() {}
}
