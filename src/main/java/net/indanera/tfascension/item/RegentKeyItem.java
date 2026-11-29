package net.indanera.tfascension.item;

import java.util.List;
import net.indanera.tfascension.block.RegentThroneBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

public class RegentKeyItem extends Item {
    public RegentKeyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof RegentThroneBlockEntity throne)) {
            return InteractionResult.PASS;
        }
        if (!throne.defeated()) {
            if (context.getPlayer() != null && !context.getLevel().isClientSide) {
                context.getPlayer().displayClientMessage(Component.translatable("message.tfascension.key_not_needed"), true);
            }
            return InteractionResult.FAIL;
        }
        if (!context.getLevel().isClientSide) {
            throne.rearm();
            context.getLevel().playSound(null, context.getClickedPos(), SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1f, 1.2f);
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("message.tfascension.key_used"), false);
                if (!context.getPlayer().getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
            }
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.tfascension.regent_key.desc").withStyle(ChatFormatting.GRAY));
    }
}
