package net.indanera.tfascension.registry;

import java.util.EnumMap;
import java.util.List;
import net.indanera.tfascension.TFAscension;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public final class ModArmorMaterials {

    public static final Holder<ArmorMaterial> DAWN_REGALIA = Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, TFAscension.id("dawn_regalia"), new ArmorMaterial(
            defense(3, 9, 7, 3), 18, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(ModItems.GLOAMSTEEL_INGOT),
            List.of(new ArmorMaterial.Layer(TFAscension.id("dawn_regalia"))), 3.0f, .1f));
    public static final Holder<ArmorMaterial> REGENT_CROWN = Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, TFAscension.id("regent_crown"), new ArmorMaterial(
            defense(3, 0, 0, 0), 25, SoundEvents.ARMOR_EQUIP_GOLD, () -> Ingredient.of(ModItems.GLOAMSTEEL_INGOT),
            List.of(new ArmorMaterial.Layer(TFAscension.id("regent_crown"))), 2.0f, 0f));

    private static EnumMap<ArmorItem.Type, Integer> defense(int helmet, int chest, int legs, int boots) {
        EnumMap<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
        map.put(ArmorItem.Type.HELMET, helmet);
        map.put(ArmorItem.Type.CHESTPLATE, chest);
        map.put(ArmorItem.Type.LEGGINGS, legs);
        map.put(ArmorItem.Type.BOOTS, boots);
        map.put(ArmorItem.Type.BODY, chest);
        return map;
    }

    public static void register() {}

    private ModArmorMaterials() {}
}
