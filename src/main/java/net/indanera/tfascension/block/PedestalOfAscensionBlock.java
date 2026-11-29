package net.indanera.tfascension.block;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.castle.AscensionWorldData;
import net.indanera.tfascension.castle.Awards;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import twilightforest.init.TFBlocks;

public class PedestalOfAscensionBlock extends Block {
    public static final BooleanProperty LICH = BooleanProperty.create("lich");
    public static final BooleanProperty HYDRA = BooleanProperty.create("hydra");
    public static final BooleanProperty UR_GHAST = BooleanProperty.create("ur_ghast");
    public static final BooleanProperty SNOW_QUEEN = BooleanProperty.create("snow_queen");
    public static final BooleanProperty REWARDED = BooleanProperty.create("rewarded");
    public static final List<BooleanProperty> SLOTS = List.of(LICH, HYDRA, UR_GHAST, SNOW_QUEEN);
    public static final ResourceKey<LootTable> REWARD = ResourceKey.create(Registries.LOOT_TABLE, TFAscension.id("gameplay/ascension_pedestal"));
    private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 0, 0, 16, 4, 16), Block.box(4, 4, 4, 12, 12, 12), Block.box(1, 12, 1, 15, 15, 15));

    public PedestalOfAscensionBlock(Properties properties) {
        super(properties);
        BlockState state = stateDefinition.any().setValue(REWARDED, false);
        for (BooleanProperty slot : SLOTS) {
            state = state.setValue(slot, false);
        }
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LICH, HYDRA, UR_GHAST, SNOW_QUEEN, REWARDED);
    }

    public static Item trophy(BooleanProperty slot) {
        if (slot == LICH) return TFBlocks.LICH_TROPHY.get().asItem();
        if (slot == HYDRA) return TFBlocks.HYDRA_TROPHY.get().asItem();
        if (slot == UR_GHAST) return TFBlocks.UR_GHAST_TROPHY.get().asItem();
        return TFBlocks.SNOW_QUEEN_TROPHY.get().asItem();
    }

    public static boolean complete(BlockState state) {
        return SLOTS.stream().allMatch(state::getValue);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        for (BooleanProperty slot : SLOTS) {
            if (stack.is(trophy(slot))) {
                if (state.getValue(slot)) {
                    return ItemInteractionResult.FAIL;
                }
                if (!level.isClientSide) {
                    insert(level, pos, state.setValue(slot, true), player);
                    stack.consume(1, player);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    public static Set<AscensionWorldData.Steward> silenced(BlockState state) {
        var set = EnumSet.noneOf(AscensionWorldData.Steward.class);
        if (state.getValue(LICH)) set.add(AscensionWorldData.Steward.LICH);
        if (state.getValue(HYDRA)) set.add(AscensionWorldData.Steward.HYDRA);
        if (state.getValue(UR_GHAST)) set.add(AscensionWorldData.Steward.UR_GHAST);
        if (state.getValue(SNOW_QUEEN)) set.add(AscensionWorldData.Steward.SNOW_QUEEN);
        return set;
    }

    public static void insert(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel server) {
            AscensionWorldData.get(server).pedestal(pos, silenced(state));
        }
        level.playSound(null, pos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1f, 1f);
        if (complete(state) && !state.getValue(REWARDED)) {
            state = state.setValue(REWARDED, true);
            level.setBlock(pos, state, Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5f, 1.2f);
            if (level instanceof ServerLevel server) {
                LootTable table = server.getServer().reloadableRegistries().getLootTable(REWARD);
                LootParams params = new LootParams.Builder(server).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                        .withLuck(player == null ? 0 : player.getLuck()).create(LootContextParamSets.CHEST);
                table.getRandomItems(params, stack -> Block.popResource(level, pos.above(), stack));
            }
            if (player != null) {
                player.displayClientMessage(Component.translatable("message.tfascension.pedestal_complete"), false);
                Awards.award(player, Awards.TROPHIES);
            }
        } else {
            level.setBlock(pos, state, Block.UPDATE_ALL);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            for (BooleanProperty slot : SLOTS) {
                if (state.getValue(slot)) {
                    Block.popResource(level, pos, new ItemStack(trophy(slot)));
                }
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
