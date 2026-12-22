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
import net.indanera.tfascension.item.TooltipBlockItem;
import net.indanera.tfascension.item.TwilightFoodItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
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
    public static final RegentTrophyItem REGENT_TROPHY = registerItem("regent_trophy",
            properties -> new RegentTrophyItem(ModBlocks.REGENT_TROPHY, ModBlocks.REGENT_WALL_TROPHY, properties),
            () -> new Item.Properties().rarity(Rarity.EPIC).fireResistant().equippableUnswappable(EquipmentSlot.HEAD)
                    .useBlockDescriptionPrefix());
    public static final BrassTelescopeItem TELESCOPE = registerItem("telescope",
            properties -> new BrassTelescopeItem(ModBlocks.TELESCOPE, properties),
            () -> new Item.Properties().rarity(Rarity.UNCOMMON).useBlockDescriptionPrefix());

    public static final Item WARDEN_KEY = registerItem("warden_key",
            properties -> new SimpleTooltipItem(properties, "item.tfascension.warden_key.desc"),
            () -> new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON));
    public static final Item TOWER_SIGIL = registerItem("tower_sigil",
            properties -> new SimpleTooltipItem(properties, "item.tfascension.tower_sigil.desc"),
            () -> new Item.Properties().stacksTo(16).rarity(Rarity.RARE));
    public static final Item SOUL_SPARK = registerItem("soul_spark",
            properties -> new SimpleTooltipItem(properties, "item.tfascension.soul_spark.desc"),
            () -> new Item.Properties().stacksTo(16).rarity(Rarity.RARE));
    public static final DawnDewVialItem DAWN_DEW_VIAL = registerItem("dawn_dew_vial", DawnDewVialItem::new,
            () -> new Item.Properties().stacksTo(8).rarity(Rarity.RARE));

    public static final TwilightFoodItem GLIMMER_NECTAR = food("glimmer_nectar", false, false,
            () -> new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON),
            new FoodProperties.Builder().nutrition(4).saturationModifier(0.7f).alwaysEdible().build(),
            Consumables.defaultDrink().sound(SoundEvents.HONEY_DRINK),
            new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 60, 0),
            new MobEffectInstance(MobEffects.SPEED, 20 * 25, 0));
    public static final TwilightFoodItem TWILIGHT_MOREL = food("twilight_morel", false, false,
            Item.Properties::new,
            new FoodProperties.Builder().nutrition(3).saturationModifier(0.4f).build(),
            Consumables.defaultFood());
    public static final TwilightFoodItem ROASTED_MOREL = food("roasted_morel", false, false,
            Item.Properties::new,
            new FoodProperties.Builder().nutrition(6).saturationModifier(0.8f).build(),
            Consumables.defaultFood());
    public static final TwilightFoodItem FOREST_DEW_STEW = food("forest_dew_stew", false, false,
            () -> new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON).usingConvertsTo(Items.BOWL),
            new FoodProperties.Builder().nutrition(10).saturationModifier(1.0f).build(),
            Consumables.defaultFood(),
            new MobEffectInstance(MobEffects.REGENERATION, 20 * 12, 0),
            new MobEffectInstance(MobEffects.RESISTANCE, 20 * 30, 0));
    public static final TwilightFoodItem HONEYED_MOREL_TART = food("honeyed_morel_tart", false, false,
            () -> new Item.Properties().rarity(Rarity.UNCOMMON),
            new FoodProperties.Builder().nutrition(8).saturationModifier(0.9f).build(),
            Consumables.defaultFood().consumeSeconds(0.8f),
            new MobEffectInstance(MobEffects.ABSORPTION, 20 * 40, 0),
            new MobEffectInstance(MobEffects.SPEED, 20 * 20, 0));
    public static final TwilightFoodItem THORNBERRY = food("thornberry", true, false,
            Item.Properties::new,
            new FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).alwaysEdible().build(),
            Consumables.defaultFood(),
            new MobEffectInstance(MobEffects.RESISTANCE, 20 * 20, 0));
    public static final TwilightFoodItem CINDER_PEPPER = food("cinder_pepper", false, false,
            () -> new Item.Properties().fireResistant(),
            new FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).alwaysEdible().build(),
            Consumables.defaultFood(),
            new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 35, 0),
            new MobEffectInstance(MobEffects.SPEED, 20 * 20, 0));
    public static final TwilightFoodItem FROSTBERRY = food("frostberry", false, true,
            Item.Properties::new,
            new FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).alwaysEdible().build(),
            Consumables.defaultFood(),
            new MobEffectInstance(MobEffects.ABSORPTION, 20 * 30, 0));
    public static final TwilightFoodItem TWILIGHT_FEAST_SKEWER = food("twilight_feast_skewer", false, false,
            () -> new Item.Properties().rarity(Rarity.RARE),
            new FoodProperties.Builder().nutrition(12).saturationModifier(1.1f).build(),
            Consumables.defaultFood(),
            new MobEffectInstance(MobEffects.REGENERATION, 20 * 15, 0),
            new MobEffectInstance(MobEffects.RESISTANCE, 20 * 45, 0),
            new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 45, 0),
            new MobEffectInstance(MobEffects.STRENGTH, 20 * 45, 0));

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

    private static TwilightFoodItem food(String name, boolean curePoison, boolean extinguishFire,
                                                       Supplier<Item.Properties> base, FoodProperties food,
                                                       Consumable.Builder use, MobEffectInstance... effects) {
        if (effects.length > 0) {
            use.onConsume(new ApplyStatusEffectsConsumeEffect(List.of(effects)));
        }
        Consumable consumable = use.build();
        return registerItem(name,
                properties -> new TwilightFoodItem(properties, "item.tfascension." + name + ".desc", curePoison, extinguishFire),
                () -> base.get().food(food, consumable));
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
    public static final SpawnEggItem CHAIN_WARDEN_SPAWN_EGG = egg("chain_warden_spawn_egg", ModEntities.CHAIN_WARDEN);
    public static final SpawnEggItem GLOOM_CRAWLER_SPAWN_EGG = egg("gloom_crawler_spawn_egg", ModEntities.GLOOM_CRAWLER);
    public static final SpawnEggItem SHACKLED_WRAITH_SPAWN_EGG = egg("shackled_wraith_spawn_egg", ModEntities.SHACKLED_WRAITH);
    public static final SpawnEggItem BELLWARDEN_SPAWN_EGG = egg("bellwarden_spawn_egg", ModEntities.BELLWARDEN);
    public static final SpawnEggItem GLOAMSMITH_SPAWN_EGG = egg("gloamsmith_spawn_egg", ModEntities.GLOAMSMITH);
    public static final SpawnEggItem LANTERN_MOTH_SPAWN_EGG = egg("lantern_moth_spawn_egg", ModEntities.LANTERN_MOTH);
    public static final SpawnEggItem SPOREBACK_HEDGEHOG_SPAWN_EGG = egg("sporeback_hedgehog_spawn_egg", ModEntities.SPOREBACK_HEDGEHOG);
    public static final SpawnEggItem BRAMBLE_STAG_SPAWN_EGG = egg("bramble_stag_spawn_egg", ModEntities.BRAMBLE_STAG);
    public static final SpawnEggItem CINDER_NEWT_SPAWN_EGG = egg("cinder_newt_spawn_egg", ModEntities.CINDER_NEWT);
    public static final SpawnEggItem GLACIER_OWL_SPAWN_EGG = egg("glacier_owl_spawn_egg", ModEntities.GLACIER_OWL);

    public static final SextonSpadeItem SEXTON_SPADE = registerItem("sexton_spade", SextonSpadeItem::new,
            () -> new Item.Properties().rarity(Rarity.RARE));
    public static final GraveLanternItem GRAVE_LANTERN = registerItem("grave_lantern", GraveLanternItem::new,
            () -> new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
    public static final SpawnEggItem CARRION_CROW_SPAWN_EGG = egg("carrion_crow_spawn_egg", ModEntities.CARRION_CROW);
    public static final SpawnEggItem LOST_SOUL_SPAWN_EGG = egg("lost_soul_spawn_egg", ModEntities.LOST_SOUL);
    public static final SpawnEggItem SCARECROW_SPAWN_EGG = egg("scarecrow_spawn_egg", ModEntities.SCARECROW);
    public static final SpawnEggItem SEXTON_SPAWN_EGG = egg("sexton_spawn_egg", ModEntities.SEXTON);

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
        registerItem(name, properties -> new TooltipBlockItem(block, properties), () -> new Item.Properties().useBlockDescriptionPrefix());
    }

    public static void register() {}

    private ModItems() {}
}
