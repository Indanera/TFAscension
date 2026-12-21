package net.indanera.tfascension.block;

import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TreasurySealBlock extends Block {
    public static final IntegerProperty SIGILS = IntegerProperty.create("sigils", 0, 3);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 15, 16);

    public TreasurySealBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(SIGILS, 0));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        int count = state.getValue(SIGILS);
        if (!stack.is(ModItems.TOWER_SIGIL.get()) || count >= 3) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && level instanceof ServerLevel server) {
            int next = count + 1;
            stack.consume(1, player);
            server.setBlock(pos, state.setValue(SIGILS, next), Block.UPDATE_ALL);
            server.playSound(null, pos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1.0f, 0.95f + next * 0.1f);
            server.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5,
                    16, 0.35, 0.25, 0.35, 0.04);
            if (next == 3) {
                openVault(server, pos, player);
            } else {
                player.displayClientMessage(Component.translatable("message.tfascension.treasury_sigil_placed", next, 3), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        int count = state.getValue(SIGILS);
        if (!level.isClientSide && count < 3) {
            player.displayClientMessage(Component.translatable("message.tfascension.treasury_locked", count, 3), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void openVault(ServerLevel server, BlockPos origin, Player player) {
        server.playSound(null, origin, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.4f, 1.1f);
        for (BlockPos target : BlockPos.betweenClosed(origin.offset(-6, -1, -6), origin.offset(6, 5, 6))) {
            BlockState s = server.getBlockState(target);
            if (s.is(ModBlocks.RUNE_BARRIER.get()) || s.is(Blocks.IRON_BARS)) {
                server.setBlock(target, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                server.sendParticles(ParticleTypes.END_ROD, target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5,
                        6, 0.25, 0.25, 0.25, 0.03);
            }
        }
        player.displayClientMessage(Component.translatable("message.tfascension.treasury_opened"), false);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SIGILS);
    }
}
