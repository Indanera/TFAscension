package net.indanera.tfascension.item;

import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.indanera.tfascension.entity.RuneColor;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public class RuneBowItem extends BowItem {
    public static final String TAG = "tfascension_rune";

    public RuneBowItem(Properties properties) {
        super(properties);
    }

    @Nullable
    public static RuneColor shardColor(ItemStack stack) {
        if (stack.is(ModItems.YELLOW_RUNE_SHARD.get())) return RuneColor.YELLOW;
        if (stack.is(ModItems.BLUE_RUNE_SHARD.get())) return RuneColor.BLUE;
        if (stack.is(ModItems.PINK_RUNE_SHARD.get())) return RuneColor.PINK;
        return null;
    }

    @Override
    public AbstractArrow customArrow(AbstractArrow arrow, ItemStack projectile, ItemStack weapon) {
        if (arrow.getOwner() instanceof Player player) {
            ItemStack off = player.getItemInHand(InteractionHand.OFF_HAND);
            RuneColor color = shardColor(off);
            if (color != null) {
                arrow.getPersistentData().putString(TAG, color.name());
                if (!player.getAbilities().instabuild) {
                    off.shrink(1);
                }
            }
        }
        return arrow;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.tfascension.rune_bow.desc").withStyle(ChatFormatting.GRAY));
    }
}
