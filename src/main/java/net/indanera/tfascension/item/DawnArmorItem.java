package net.indanera.tfascension.item;

import java.util.List;
import net.indanera.tfascension.registry.ModArmorMaterials;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class DawnArmorItem extends ArmorItem {
    public DawnArmorItem(Type type, Properties properties) {
        super(ModArmorMaterials.DAWN_REGALIA, type, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);

        String effectKey = getDescriptionId() + ".desc";
        Component effect = switch (getType()) {
            case CHESTPLATE -> Component.translatable(effectKey, GearEffects.WARD_COOLDOWN / 20);
            case LEGGINGS -> Component.translatable(effectKey, Math.round(GearEffects.LEGGINGS_SPEED_BONUS * 100));
            case BOOTS -> Component.translatable(effectKey, Math.round((1 - GearEffects.BOOTS_FALL_DAMAGE_MULTIPLIER) * 100));
            default -> Component.translatable(effectKey);
        };
        tooltip.add(effect.copy().withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.tfascension.dawn_regalia.set_effect").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.tfascension.dawn_regalia.set_ward",
                Math.round(GearEffects.SET_REDUCTION * 100)).withStyle(ChatFormatting.GRAY));
    }
}
