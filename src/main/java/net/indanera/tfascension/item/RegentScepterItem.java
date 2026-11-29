package net.indanera.tfascension.item;

import java.util.List;
import net.indanera.tfascension.block.RuneBarrierBlock;
import net.indanera.tfascension.castle.TemporaryBlocks;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

public class RegentScepterItem extends SwordItem {
    public static final int COOLDOWN = 100;

    public RegentScepterItem(Properties properties) {
        super(GloamsteelTier.INSTANCE, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            int placed = raiseBarrier(level, player);
            if (placed > 0) {
                level.playSound(null, player.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 1f, 1.2f);
                player.getCooldowns().addCooldown(this, COOLDOWN);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static int raiseBarrier(Level level, Player player) {
        Vec3 dir = player.getLookAngle().multiply(1, 0, 1);
        if (dir.lengthSqr() < 1.0E-4) {
            return 0;
        }
        dir = dir.normalize();
        BlockPos centre = BlockPos.containing(player.position().add(dir.scale(3)));
        int placed = 0;
        for (BlockPos pos : TemporaryBlocks.wall(centre, dir, 2, 3)) {
            if (level.getBlockState(pos).canBeReplaced()) {
                level.setBlock(pos, ModBlocks.RUNE_BARRIER.get().defaultBlockState(), Block.UPDATE_ALL);
                level.scheduleTick(pos, ModBlocks.RUNE_BARRIER.get(), RuneBarrierBlock.LIFETIME);
                placed++;
            }
        }
        return placed;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.tfascension.regent_scepter.desc").withStyle(ChatFormatting.GRAY));
    }
}
