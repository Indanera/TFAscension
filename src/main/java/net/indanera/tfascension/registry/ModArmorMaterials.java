package net.indanera.tfascension.registry;

import java.util.EnumMap;
import java.util.List;
import net.indanera.tfascension.TFAscension;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, TFAscension.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DAWN_REGALIA = MATERIALS.register("dawn_regalia", () -> new ArmorMaterial(
            defense(3, 9, 7, 3), 18, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(ModItems.GLOAMSTEEL_INGOT.get()),
            List.of(new ArmorMaterial.Layer(TFAscension.id("dawn_regalia"))), 3.0f, .1f));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> REGENT_CROWN = MATERIALS.register("regent_crown", () -> new ArmorMaterial(
            defense(3, 0, 0, 0), 25, SoundEvents.ARMOR_EQUIP_GOLD, () -> Ingredient.of(ModItems.GLOAMSTEEL_INGOT.get()),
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

    private ModArmorMaterials() {}
}
