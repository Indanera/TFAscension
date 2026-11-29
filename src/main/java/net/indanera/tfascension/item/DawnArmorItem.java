package net.indanera.tfascension.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;

public final class DawnArmorItem extends Item {
    private final ArmorType type;

    public DawnArmorItem(ArmorType type, Properties properties) {
        super(properties);
        this.type = type;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        String effectKey = getDescriptionId() + ".desc";
        Component effect = switch (type) {
            case CHESTPLATE -> Component.translatable(effectKey, GearEffects.WARD_COOLDOWN / 20);
            case LEGGINGS -> Component.translatable(effectKey, Math.round(GearEffects.LEGGINGS_SPEED_BONUS * 100));
            case BOOTS -> Component.translatable(effectKey, Math.round((1 - GearEffects.BOOTS_FALL_DAMAGE_MULTIPLIER) * 100));
            default -> Component.translatable(effectKey);
        };
        tooltip.accept(effect.copy().withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("item.tfascension.dawn_regalia.set_effect").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("item.tfascension.dawn_regalia.set_ward",
                Math.round(GearEffects.SET_REDUCTION * 100)).withStyle(ChatFormatting.GRAY));
    }
}
