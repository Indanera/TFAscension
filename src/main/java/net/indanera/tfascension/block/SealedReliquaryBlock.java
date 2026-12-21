package net.indanera.tfascension.block;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SealedReliquaryBlock extends Block {
    public enum Seal implements StringRepresentable {
        WARDEN("warden"),
        TOWER("tower"),
        OPEN("open");

        private final String name;
        Seal(String name) { this.name = name; }

        @Override
        public String getSerializedName() { return name; }
    }

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<Seal> SEAL = EnumProperty.create("seal", Seal.class);
    public static final ResourceKey<LootTable> DUNGEON_VAULT_LOOT = ResourceKey.create(Registries.LOOT_TABLE,
            TFAscension.id("chests/final_castle/dungeon_vault"));
    public static final ResourceKey<LootTable> TOWER_VAULT_LOOT = ResourceKey.create(Registries.LOOT_TABLE,
            TFAscension.id("chests/final_castle/tower_vault"));

    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14, 15);

    public SealedReliquaryBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(SEAL, Seal.OPEN));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(SEAL, Seal.OPEN);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        Seal seal = state.getValue(SEAL);
        if (seal == Seal.OPEN) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        boolean matches = (seal == Seal.WARDEN && (stack.is(ModItems.WARDEN_KEY.get()) || stack.is(ModItems.SOUL_SPARK.get())))
                || (seal == Seal.TOWER && stack.is(ModItems.TOWER_SIGIL.get()));
        if (!matches) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && level instanceof ServerLevel server) {
            stack.consume(1, player);
            unlock(server, pos, state, player, seal == Seal.WARDEN ? DUNGEON_VAULT_LOOT : TOWER_VAULT_LOOT);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        Seal seal = state.getValue(SEAL);
        if (seal == Seal.OPEN) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            String key = seal == Seal.WARDEN ? "message.tfascension.reliquary_locked_warden"
                    : "message.tfascension.reliquary_locked_tower";
            player.displayClientMessage(Component.translatable(key), true);
            level.playSound(null, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 0.8f, 0.9f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void unlock(ServerLevel server, BlockPos pos, BlockState state, Player player, ResourceKey<LootTable> tableKey) {
        server.setBlock(pos, state.setValue(SEAL, Seal.OPEN), Block.UPDATE_ALL);
        server.playSound(null, pos, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.BLOCKS, 1.0f, 1.0f);
        server.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0f, 1.1f);
        server.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
                24, 0.4, 0.3, 0.4, 0.05);
        LootTable table = server.getServer().reloadableRegistries().getLootTable(tableKey);
        LootParams params = new LootParams.Builder(server)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withLuck(player.getLuck())
                .create(LootContextParamSets.CHEST);
        table.getRandomItems(params, drop -> Block.popResource(server, pos.above(), drop));
        player.displayClientMessage(Component.translatable("message.tfascension.reliquary_opened"), true);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SEAL);
    }
}
