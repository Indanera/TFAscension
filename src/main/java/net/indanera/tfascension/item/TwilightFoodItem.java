package net.indanera.tfascension.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class TwilightFoodItem extends Item {
    private final String tooltipKey;
    private final boolean drinkable;
    private final boolean curePoison;
    private final boolean extinguishFire;

    public TwilightFoodItem(Properties properties, String tooltipKey, boolean drinkable) {
        this(properties, tooltipKey, drinkable, false, false);
    }

    public TwilightFoodItem(Properties properties, String tooltipKey,
                            boolean drinkable, boolean curePoison, boolean extinguishFire) {
        super(properties);
        this.tooltipKey = tooltipKey;
        this.drinkable = drinkable;
        this.curePoison = curePoison;
        this.extinguishFire = extinguishFire;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide) {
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
    public UseAnim getUseAnimation(ItemStack stack) {
        return drinkable ? UseAnim.DRINK : UseAnim.EAT;
    }

    @Override
    public SoundEvent getDrinkingSound() {
        return drinkable ? SoundEvents.HONEY_DRINK : super.getDrinkingSound();
    }

    @Override
    public SoundEvent getEatingSound() {
        return drinkable ? SoundEvents.HONEY_DRINK : super.getEatingSound();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (tooltipKey != null && !tooltipKey.isEmpty()) {
            tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY));
        }
    }
}
