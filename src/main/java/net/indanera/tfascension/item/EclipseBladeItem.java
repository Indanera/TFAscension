package net.indanera.tfascension.item;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

public class EclipseBladeItem extends Item {
    public static final ResourceKey<Level> TWILIGHT = ResourceKey.create(Registries.DIMENSION,
            Identifier.fromNamespaceAndPath("twilightforest", "twilight_forest"));
    public static final float BONUS = .3f;

    public EclipseBladeItem(Properties properties) {
        super(properties);
    }

    public static boolean empowered(Level level) {
        return level.dimension() == TWILIGHT || level.isDarkOutside();
    }

    @Override
    public float getAttackDamageBonus(Entity target, float damage, DamageSource source) {
        return empowered(target.level()) ? damage * BONUS : 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.tfascension.eclipse_blade.desc").withStyle(ChatFormatting.GRAY));
    }
}
