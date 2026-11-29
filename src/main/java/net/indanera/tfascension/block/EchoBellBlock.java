package net.indanera.tfascension.block;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.registry.ModBlockEntities;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.VanillaGameEvent;

@EventBusSubscriber(modid = TFAscension.MOD_ID)
public class EchoBellBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(2, 0, 3, 14, 16, 13);
    private static final int EVENT_SWING = 1;
    public static final int RING_TICKS = 12;
    public static final BooleanProperty RINGING = BooleanProperty.create("ringing");

    public EchoBellBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(RINGING, false));
    }

    @Override
    public EchoBellBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EchoBellBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide && type == ModBlockEntities.ECHO_BELL.get()
                ? (BlockEntityTicker<T>) (BlockEntityTicker<EchoBellBlockEntity>) EchoBellBlockEntity::clientTick
                : null;
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        if (id != EVENT_SWING) {
            return super.triggerEvent(state, level, pos, id, param);
        }
        if (level.isClientSide && level.getChunkAt(pos)
                .getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE) instanceof EchoBellBlockEntity bell) {
            bell.startSwing(param == 0 ? -1 : 1);
        }
        return true;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(RINGING) ? 15 : 0;
    }

    @SubscribeEvent
    public static void onBellEvent(VanillaGameEvent event) {
        if (event.getVanillaEvent() != GameEvent.BLOCK_CHANGE || !(event.getLevel() instanceof ServerLevel server)) return;
        BlockPos source = BlockPos.containing(event.getEventPosition());
        BlockState state = server.getBlockState(source);
        if (!state.is(Blocks.BELL) && !state.is(ModBlocks.GREAT_BELL.get())) return;
        for (int x = (source.getX() - 12) >> 4; x <= (source.getX() + 12) >> 4; x++) {
            for (int z = (source.getZ() - 12) >> 4; z <= (source.getZ() + 12) >> 4; z++) {
                var chunk = server.getChunkSource().getChunkNow(x, z);
                if (chunk != null) {
                    chunk.findBlocks(s -> s.is(ModBlocks.ECHO_BELL.get()), (pos, bell) -> {
                        if (source.distSqr(pos) <= 144) server.scheduleTick(pos.immutable(), bell.getBlock(), 5);
                    });
                }
            }
        }
    }

    private void ring(ServerLevel server, BlockPos pos, BlockState state) {
        float pitch = 1.55f + (Math.floorMod(pos.getX() * 3 + pos.getY() * 5 + pos.getZ() * 7, 7) * 0.08f);
        server.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, .7f, pitch);
        server.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, .45f, pitch * 0.9f);
        if (!state.getValue(RINGING)) {
            server.setBlockAndUpdate(pos, state.setValue(RINGING, true));
            server.updateNeighborsAt(pos, this);
            server.blockEvent(pos, this, EVENT_SWING, server.getRandom().nextInt(2));
        }
        server.scheduleTick(pos, this, RING_TICKS);
        for (int i = 0; i < 16; i++) {
            double a = (Math.PI * 2 * i) / 16.0;
            server.sendParticles(ParticleTypes.END_ROD,
                    pos.getX() + .5 + Math.cos(a) * .35, pos.getY() + .55, pos.getZ() + .5 + Math.sin(a) * .35,
                    0, Math.cos(a) * .12, .01, Math.sin(a) * .12, 1.0);
        }
        server.sendParticles(ParticleTypes.NOTE, pos.getX() + .5, pos.getY() + 1.05, pos.getZ() + .5, 2, .15, .05, .15, pitch - 1.2);
        for (Mob mob : server.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(10), m -> m instanceof Enemy && m.isAlive())) {
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            ring(server, pos, state);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(RINGING)) {
            level.setBlockAndUpdate(pos, state.setValue(RINGING, false));
            level.updateNeighborsAt(pos, this);
        } else {
            ring(level, pos, state);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RINGING);
    }
}
