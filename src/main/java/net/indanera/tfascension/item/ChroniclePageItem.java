package net.indanera.tfascension.item;

import java.util.List;
import java.util.function.Consumer;
import net.indanera.tfascension.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public class ChroniclePageItem extends Item {
    public static final int LINES = 3;

    public ChroniclePageItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        Integer page = stack.get(ModDataComponents.CHRONICLE_PAGE.get());
        return page == null ? super.getName(stack) : Component.translatable("item.tfascension.chronicle_page.numbered", page);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        Integer page = stack.get(ModDataComponents.CHRONICLE_PAGE.get());
        if (page == null) {
            return;
        }
        tooltip.accept(Component.translatable("chronicle.tfascension.page" + page + ".title").withStyle(ChatFormatting.GRAY));
        for (int i = 1; i <= LINES; i++) {
            tooltip.accept(Component.translatable("chronicle.tfascension.page" + page + "." + i).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }
}
