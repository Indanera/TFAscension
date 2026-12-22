package net.indanera.tfascension.item;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

public class BrassTelescopeItem extends BlockItem {
    public BrassTelescopeItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("block.tfascension.telescope.desc.use").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("block.tfascension.telescope.desc.place").withStyle(ChatFormatting.GRAY));
    }
}
