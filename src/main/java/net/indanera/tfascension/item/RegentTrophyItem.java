package net.indanera.tfascension.item;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

public class RegentTrophyItem extends StandingAndWallBlockItem {
    public RegentTrophyItem(Block floorBlock, Block wallBlock, Properties properties) {
        super(floorBlock, wallBlock, Direction.DOWN, properties);
    }


    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.tfascension.regent_trophy.desc").withStyle(ChatFormatting.GRAY));
    }
}
