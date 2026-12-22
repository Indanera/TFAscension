package net.indanera.tfascension.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

public class BrassTelescopeItem extends BlockItem {
    public BrassTelescopeItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("block.tfascension.telescope.desc.use").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("block.tfascension.telescope.desc.place").withStyle(ChatFormatting.GRAY));
    }
}
