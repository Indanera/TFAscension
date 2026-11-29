package net.indanera.tfascension.item;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import twilightforest.init.TFBlocks;

public class RegentTalismanItem extends Item {
    public static final int OPEN_RADIUS = 3;
    public static final int OPEN_TICKS = 200;
    public static final int MAX_BLOCKS = 64;

    public RegentTalismanItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos origin = context.getClickedPos();
        if (!level.getBlockState(origin).is(TFBlocks.VIOLET_FORCE_FIELD.get())) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            int opened = open(level, origin);
            level.playSound(null, origin, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.5f, .6f);
            if (context.getPlayer() != null) {
                context.getPlayer().getCooldowns().addCooldown(context.getItemInHand(), 40);
                context.getPlayer().sendOverlayMessage(Component.translatable("message.tfascension.talisman_opened", opened));
            }
        }
        return InteractionResult.SUCCESS;
    }

    public static int open(Level level, BlockPos origin) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        List<BlockPos> found = new ArrayList<>();
        queue.add(origin);
        seen.add(origin);
        while (!queue.isEmpty() && found.size() < MAX_BLOCKS) {
            BlockPos p = queue.poll();
            if (!level.getBlockState(p).is(TFBlocks.VIOLET_FORCE_FIELD.get())) {
                continue;
            }
            found.add(p);
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (n.distManhattan(origin) <= OPEN_RADIUS && seen.add(n)) {
                    queue.add(n);
                }
            }
        }
        for (BlockPos p : found) {
            level.setBlock(p, ModBlocks.DISSOLVED_FIELD.get().defaultBlockState(), Block.UPDATE_ALL);
            level.scheduleTick(p, ModBlocks.DISSOLVED_FIELD.get(), OPEN_TICKS);
        }
        return found.size();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.tfascension.regent_talisman.desc").withStyle(ChatFormatting.GRAY));
    }
}
