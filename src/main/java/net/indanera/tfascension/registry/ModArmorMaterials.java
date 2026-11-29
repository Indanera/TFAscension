package net.indanera.tfascension.registry;

import java.util.Map;
import net.indanera.tfascension.TFAscension;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class ModArmorMaterials {
    public static final ResourceKey<EquipmentAsset> DAWN_REGALIA_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, TFAscension.id("dawn_regalia"));
    public static final ResourceKey<EquipmentAsset> REGENT_CROWN_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, TFAscension.id("regent_crown"));

    public static final ArmorMaterial DAWN_REGALIA = new ArmorMaterial(42, defense(3, 9, 7, 3), 18, SoundEvents.ARMOR_EQUIP_NETHERITE,
            3.0f, .1f, ModTags.GLOAMSTEEL_TOOL_MATERIALS, DAWN_REGALIA_ASSET);
    public static final ArmorMaterial REGENT_CROWN = new ArmorMaterial(40, defense(3, 0, 0, 0), 25, SoundEvents.ARMOR_EQUIP_GOLD,
            2.0f, 0f, ModTags.GLOAMSTEEL_TOOL_MATERIALS, REGENT_CROWN_ASSET);

    private static Map<ArmorType, Integer> defense(int helmet, int chest, int legs, int boots) {
        return Map.of(ArmorType.HELMET, helmet, ArmorType.CHESTPLATE, chest, ArmorType.LEGGINGS, legs, ArmorType.BOOTS, boots,
                ArmorType.BODY, chest);
    }

    private ModArmorMaterials() {}
}
