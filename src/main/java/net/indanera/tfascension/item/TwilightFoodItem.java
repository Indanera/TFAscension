package net.indanera.tfascension.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

public class TwilightFoodItem extends Item {
    private final String tooltipKey;
    private final boolean curePoison;
    private final boolean extinguishFire;

    public TwilightFoodItem(Properties properties, String tooltipKey, boolean curePoison, boolean extinguishFire) {
        super(properties);
        this.tooltipKey = tooltipKey;
        this.curePoison = curePoison;
        this.extinguishFire = extinguishFire;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            if (curePoison) {
                entity.removeEffect(MobEffects.POISON);
            }
            if (extinguishFire) {
                entity.clearFire();
            }
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        if (tooltipKey != null && !tooltipKey.isEmpty()) {
            tooltip.accept(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY));
        }
    }
}
