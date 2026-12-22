package net.indanera.tfascension.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.item.BellHammerItem;
import net.indanera.tfascension.item.BrassTelescopeItem;
import net.indanera.tfascension.item.ChroniclePageItem;
import net.indanera.tfascension.item.DawnArmorItem;
import net.indanera.tfascension.item.DawnDewVialItem;
import net.indanera.tfascension.item.EclipseBladeItem;
import net.indanera.tfascension.item.GloamsteelTier;
import net.indanera.tfascension.item.GraveLanternItem;
import net.indanera.tfascension.item.RegentKeyItem;
import net.indanera.tfascension.item.RegentScepterItem;
import net.indanera.tfascension.item.RegentTalismanItem;
import net.indanera.tfascension.item.RegentTrophyItem;
import net.indanera.tfascension.item.RuneBowItem;
import net.indanera.tfascension.item.SextonSpadeItem;
import net.indanera.tfascension.item.SimpleTooltipItem;
import net.indanera.tfascension.item.TwilightFoodItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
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
    public static final RegentTrophyItem REGENT_TROPHY = register("regent_trophy",
            () -> new RegentTrophyItem(ModBlocks.REGENT_TROPHY, ModBlocks.REGENT_WALL_TROPHY,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final BrassTelescopeItem TELESCOPE = register("telescope",
            () -> new BrassTelescopeItem(ModBlocks.TELESCOPE,
                    new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final Item WARDEN_KEY = register("warden_key",
            () -> new SimpleTooltipItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON),
                    "item.tfascension.warden_key.desc"));
    public static final Item TOWER_SIGIL = register("tower_sigil",
            () -> new SimpleTooltipItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE),
                    "item.tfascension.tower_sigil.desc"));
    public static final Item SOUL_SPARK = register("soul_spark",
            () -> new SimpleTooltipItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE),
                    "item.tfascension.soul_spark.desc"));
    public static final DawnDewVialItem DAWN_DEW_VIAL = register("dawn_dew_vial",
            () -> new DawnDewVialItem(new Item.Properties().stacksTo(8).rarity(Rarity.RARE)));

    public static final TwilightFoodItem GLIMMER_NECTAR = register("glimmer_nectar",
            () -> new TwilightFoodItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.7f).alwaysEdible()
                            .effect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 60, 0), 1.0f)
                            .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 25, 0), 1.0f)
                            .build()),
                    "item.tfascension.glimmer_nectar.desc", true));
    public static final TwilightFoodItem TWILIGHT_MOREL = register("twilight_morel",
            () -> new TwilightFoodItem(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4f).build()),
                    "item.tfascension.twilight_morel.desc", false));
    public static final TwilightFoodItem ROASTED_MOREL = register("roasted_morel",
            () -> new TwilightFoodItem(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.8f).build()),
                    "item.tfascension.roasted_morel.desc", false));
    public static final TwilightFoodItem FOREST_DEW_STEW = register("forest_dew_stew",
            () -> new TwilightFoodItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)
                    .food(new FoodProperties.Builder().nutrition(10).saturationModifier(1.0f)
                            .usingConvertsTo(Items.BOWL)
                            .effect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 12, 0), 1.0f)
                            .effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 30, 0), 1.0f)
                            .build()),
                    "item.tfascension.forest_dew_stew.desc", false));
    public static final TwilightFoodItem HONEYED_MOREL_TART = register("honeyed_morel_tart",
            () -> new TwilightFoodItem(new Item.Properties().rarity(Rarity.UNCOMMON)
                    .food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.9f).fast()
                            .effect(new MobEffectInstance(MobEffects.ABSORPTION, 20 * 40, 0), 1.0f)
                            .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 20, 0), 1.0f)
                            .build()),
                    "item.tfascension.honeyed_morel_tart.desc", false));
    public static final TwilightFoodItem THORNBERRY = register("thornberry",
            () -> new TwilightFoodItem(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).alwaysEdible()
                            .effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 20, 0), 1.0f)
                            .build()),
                    "item.tfascension.thornberry.desc", false, true, false));
    public static final TwilightFoodItem CINDER_PEPPER = register("cinder_pepper",
            () -> new TwilightFoodItem(new Item.Properties().fireResistant()
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).alwaysEdible()
                            .effect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 35, 0), 1.0f)
                            .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 20, 0), 1.0f)
                            .build()),
                    "item.tfascension.cinder_pepper.desc", false));
    public static final TwilightFoodItem FROSTBERRY = register("frostberry",
            () -> new TwilightFoodItem(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).alwaysEdible()
                            .effect(new MobEffectInstance(MobEffects.ABSORPTION, 20 * 30, 0), 1.0f)
                            .build()),
                    "item.tfascension.frostberry.desc", false, false, true));
    public static final TwilightFoodItem TWILIGHT_FEAST_SKEWER = register("twilight_feast_skewer",
            () -> new TwilightFoodItem(new Item.Properties().rarity(Rarity.RARE)
                    .food(new FoodProperties.Builder().nutrition(12).saturationModifier(1.1f)
                            .effect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 15, 0), 1.0f)
                            .effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 45, 0), 1.0f)
                            .effect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 45, 0), 1.0f)
                            .effect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 45, 0), 1.0f)
                            .build()),
                    "item.tfascension.twilight_feast_skewer.desc", false));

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
    public static final SpawnEggItem CHAIN_WARDEN_SPAWN_EGG = register("chain_warden_spawn_egg",
            () -> new SpawnEggItem(ModEntities.CHAIN_WARDEN, 0x2E313C, 0x5CE6E6, new Item.Properties()));
    public static final SpawnEggItem GLOOM_CRAWLER_SPAWN_EGG = register("gloom_crawler_spawn_egg",
            () -> new SpawnEggItem(ModEntities.GLOOM_CRAWLER, 0x22202B, 0xD868C8, new Item.Properties()));
    public static final SpawnEggItem SHACKLED_WRAITH_SPAWN_EGG = register("shackled_wraith_spawn_egg",
            () -> new SpawnEggItem(ModEntities.SHACKLED_WRAITH, 0x203248, 0x9EE8FF, new Item.Properties()));
    public static final SpawnEggItem BELLWARDEN_SPAWN_EGG = register("bellwarden_spawn_egg",
            () -> new SpawnEggItem(ModEntities.BELLWARDEN, 0xB0884E, 0xD8D0CC, new Item.Properties()));
    public static final SpawnEggItem GLOAMSMITH_SPAWN_EGG = register("gloamsmith_spawn_egg",
            () -> new SpawnEggItem(ModEntities.GLOAMSMITH, 0x4A424A, 0xFF8C3C, new Item.Properties()));
    public static final SpawnEggItem LANTERN_MOTH_SPAWN_EGG = register("lantern_moth_spawn_egg",
            () -> new SpawnEggItem(ModEntities.LANTERN_MOTH, 0x3E868C, 0xFFE080, new Item.Properties()));
    public static final SpawnEggItem SPOREBACK_HEDGEHOG_SPAWN_EGG = register("sporeback_hedgehog_spawn_egg",
            () -> new SpawnEggItem(ModEntities.SPOREBACK_HEDGEHOG, 0x52412E, 0x76F4E4, new Item.Properties()));
    public static final SpawnEggItem BRAMBLE_STAG_SPAWN_EGG = register("bramble_stag_spawn_egg",
            () -> new SpawnEggItem(ModEntities.BRAMBLE_STAG, 0x52444C, 0xEC4E86, new Item.Properties()));
    public static final SpawnEggItem CINDER_NEWT_SPAWN_EGG = register("cinder_newt_spawn_egg",
            () -> new SpawnEggItem(ModEntities.CINDER_NEWT, 0x382E36, 0xFF9424, new Item.Properties()));
    public static final SpawnEggItem GLACIER_OWL_SPAWN_EGG = register("glacier_owl_spawn_egg",
            () -> new SpawnEggItem(ModEntities.GLACIER_OWL, 0xDCEAF6, 0x72F8EE, new Item.Properties()));

    public static final SextonSpadeItem SEXTON_SPADE = register("sexton_spade", () -> new SextonSpadeItem(Tiers.DIAMOND,
            new Item.Properties().rarity(Rarity.RARE).durability(1400).attributes(ShovelItem.createAttributes(Tiers.DIAMOND, 5.0f, -2.9f))));
    public static final GraveLanternItem GRAVE_LANTERN = register("grave_lantern",
            () -> new GraveLanternItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final SpawnEggItem CARRION_CROW_SPAWN_EGG = register("carrion_crow_spawn_egg",
            () -> new SpawnEggItem(ModEntities.CARRION_CROW, 0x1E1A24, 0x8C6CB4, new Item.Properties()));
    public static final SpawnEggItem LOST_SOUL_SPAWN_EGG = register("lost_soul_spawn_egg",
            () -> new SpawnEggItem(ModEntities.LOST_SOUL, 0xBCEFF0, 0x3FB6C4, new Item.Properties()));
    public static final SpawnEggItem SCARECROW_SPAWN_EGG = register("scarecrow_spawn_egg",
            () -> new SpawnEggItem(ModEntities.SCARECROW, 0xC9A24C, 0xE2731C, new Item.Properties()));
    public static final SpawnEggItem SEXTON_SPAWN_EGG = register("sexton_spawn_egg",
            () -> new SpawnEggItem(ModEntities.SEXTON, 0x2A2730, 0x5CE0C8, new Item.Properties()));

    static {
        for (var block : ModBlocks.entries()) {
            if (block != ModBlocks.DISSOLVED_FIELD && block != ModBlocks.RUNE_BARRIER
                    && block != ModBlocks.REGENT_TROPHY && block != ModBlocks.REGENT_WALL_TROPHY
                    && block != ModBlocks.TELESCOPE) {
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
