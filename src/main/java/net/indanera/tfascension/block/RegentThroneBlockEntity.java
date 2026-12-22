package net.indanera.tfascension.block;

import java.util.ArrayDeque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.indanera.tfascension.castle.AscensionWorldData;
import net.indanera.tfascension.entity.RuneColor;
import net.indanera.tfascension.entity.TwilightRegent;
import net.indanera.tfascension.registry.ModBlockEntities;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import twilightforest.init.TFBlocks;

public class RegentThroneBlockEntity extends BlockEntity {
    public static final double WAKE_RADIUS = 9;
    public static final double PRESENCE_RADIUS = 40;
    private static final int ARENA_REACH = 22;
    private static final int ARENA_HEIGHT = 14;
    private static final int SOCKET_REACH = 18;
    private static final int DOME_REACH = 48, DOME_BELOW = 6, DOME_ABOVE = 40, DOME_MAX_BLOCKS = 60_000;
    private boolean defeated, hard;
    private boolean regentAwake;
    private boolean domeCleared;
    @Nullable
    private AABB arena;
    private double arenaRadius = Double.MAX_VALUE;
    @Nullable
    private Map<RuneColor, BlockPos> sockets;

    public RegentThroneBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REGENT_THRONE.get(), pos, state);
    }

    public boolean defeated() {
        return defeated;
    }

    public boolean showsSeatedRegent() {
        return !defeated && !regentAwake;
    }

    public void setRegentAwake(boolean awake) {
        if (this.regentAwake != awake) {
            this.regentAwake = awake;
            sync();
        }
    }

    public void markDefeated() {
        defeated = true;
        regentAwake = false;
        domeCleared = false;
        clearDome();
        sync();
    }

    public boolean clearDome() {
        if (!(level instanceof ServerLevel server)) {
            return false;
        }
        BlockPos c = worldPosition;
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        int seedReach = ARENA_REACH + 2;
        boolean complete = true;
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-seedReach, -3, -seedReach), c.offset(seedReach, 20, seedReach))) {
            if (!server.isLoaded(p)) {
                complete = false;
                continue;
            }
            if (isDome(server.getBlockState(p)) && seen.add(p.immutable())) {
                queue.add(p.immutable());
            }
        }
        int removed = 0;
        while (!queue.isEmpty() && removed < DOME_MAX_BLOCKS) {
            BlockPos p = queue.poll();
            server.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            removed++;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        BlockPos n = p.offset(dx, dy, dz);
                        if (Math.abs(n.getX() - c.getX()) > DOME_REACH || Math.abs(n.getZ() - c.getZ()) > DOME_REACH
                                || n.getY() < c.getY() - DOME_BELOW || n.getY() > c.getY() + DOME_ABOVE || !seen.add(n)) {
                            continue;
                        }
                        if (!server.isLoaded(n)) {
                            complete = false;
                        } else if (isDome(server.getBlockState(n))) {
                            queue.add(n);
                        }
                    }
                }
            }
        }
        complete &= queue.isEmpty();
        if (complete != domeCleared) {
            domeCleared = complete;
            setChanged();
        }
        return complete;
    }

    private static boolean isDome(BlockState state) {
        return state.is(TFBlocks.VIOLET_FORCE_FIELD.get()) || state.is(ModBlocks.DISSOLVED_FIELD.get());
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public void rearm() {
        defeated = false;
        hard = true;
        setChanged();
    }

    public boolean hard() {
        return hard;
    }

    public AABB arena() {
        if (arena == null) {
            arena = scanArena();
            if (arena != null) {
                setChanged();
            }
        }
        return arena != null ? arena : new AABB(worldPosition).inflate(WAKE_RADIUS);
    }

    public boolean inArena(Player player) {
        return player.isAlive() && !player.isSpectator() && !player.isCreative() && within(player.position(), arena());
    }

    public boolean contains(Vec3 pos) {
        AABB box = arena();
        return arena == null || within(pos, box);
    }

    private boolean within(Vec3 pos, AABB box) {
        if (!box.contains(pos)) {
            return false;
        }
        double dx = pos.x - (worldPosition.getX() + .5), dz = pos.z - (worldPosition.getZ() + .5);
        return dx * dx + dz * dz <= arenaRadius * arenaRadius;
    }

    @Nullable
    private AABB scanArena() {
        if (level == null) {
            return null;
        }
        BlockPos base = worldPosition.above();
        int[] reach = new int[4];
        Direction[] dirs = {Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH};
        for (int i = 0; i < dirs.length; i++) {
            for (int d = 1; d <= ARENA_REACH && reach[i] == 0; d++) {
                BlockPos p = base.relative(dirs[i], d);
                if (!level.isLoaded(p)) {
                    return null;
                }
                BlockState s = level.getBlockState(p);
                if (s.is(TFBlocks.VIOLET_FORCE_FIELD.get()) || s.is(ModBlocks.DISSOLVED_FIELD.get())) {
                    reach[i] = d;
                }
            }
            if (reach[i] == 0) {
                return null;
            }
        }
        double widest = Math.max(Math.max(reach[0], reach[1]), Math.max(reach[2], reach[3]));
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int d = 1; d <= ARENA_REACH; d++) {
                    BlockPos p = base.offset(sx * d, 0, sz * d);
                    if (!level.isLoaded(p)) {
                        return null;
                    }
                    BlockState s = level.getBlockState(p);
                    if (s.is(TFBlocks.VIOLET_FORCE_FIELD.get()) || s.is(ModBlocks.DISSOLVED_FIELD.get())) {
                        widest = Math.max(widest, d * Math.sqrt(2));
                        break;
                    }
                }
            }
        }
        arenaRadius = widest;
        return new AABB(worldPosition.getX() - reach[0] + 1, worldPosition.getY() - 2, worldPosition.getZ() - reach[2] + 1,
                worldPosition.getX() + reach[1], worldPosition.getY() + ARENA_HEIGHT, worldPosition.getZ() + reach[3]);
    }

    @Nullable
    public BlockPos socket(RuneColor color) {
        return sockets().get(color);
    }

    private Map<RuneColor, BlockPos> sockets() {
        if (sockets == null) {
            sockets = scanSockets();
        }
        return sockets != null ? sockets : Map.of();
    }

    @Nullable
    private Map<RuneColor, BlockPos> scanSockets() {
        if (level == null) {
            return null;
        }
        BlockPos from = worldPosition.offset(-SOCKET_REACH, 0, -SOCKET_REACH), to = worldPosition.offset(SOCKET_REACH, 0, SOCKET_REACH);
        if (!level.hasChunksAt(from, to)) {
            return null;
        }
        Map<RuneColor, BlockPos> found = new EnumMap<>(RuneColor.class);
        for (BlockPos p : BlockPos.betweenClosed(from, to)) {
            BlockState s = level.getBlockState(p);
            if (s.is(ModBlocks.CHISELED_GLOAM_BRICKS.get()) || s.is(ModBlocks.CRACKED_GLOAM_BRICKS.get())) {
                RuneColor color = socketColor(level.getBlockState(p.below()));
                if (color != null) {
                    found.put(color, p.above().immutable());
                }
            }
        }
        return found;
    }

    @Nullable
    private static RuneColor socketColor(BlockState state) {
        if (state.is(TFBlocks.YELLOW_CASTLE_RUNE_BRICK.get())) return RuneColor.YELLOW;
        if (state.is(TFBlocks.BLUE_CASTLE_RUNE_BRICK.get())) return RuneColor.BLUE;
        if (state.is(TFBlocks.PINK_CASTLE_RUNE_BRICK.get())) return RuneColor.PINK;
        return null;
    }

    private static Block socketCore(RuneColor color) {
        return switch (color) {
            case YELLOW -> TFBlocks.ORANGE_FORCE_FIELD.get();
            case BLUE -> TFBlocks.BLUE_FORCE_FIELD.get();
            default -> TFBlocks.PINK_FORCE_FIELD.get();
        };
    }

    private void refreshSockets(ServerLevel server) {
        Map<RuneColor, BlockPos> found = sockets();
        if (found.isEmpty()) {
            return;
        }
        EnumSet<RuneColor> alive = AscensionWorldData.get(server).livingAnchors(worldPosition);
        found.forEach((color, core) -> {
            if (!server.isLoaded(core)) {
                return;
            }
            boolean lit = alive.contains(color);
            Block field = socketCore(color);
            if (server.getBlockState(core).is(field) == lit) {
                return;
            }
            server.setBlock(core.below(), (lit ? ModBlocks.CHISELED_GLOAM_BRICKS : ModBlocks.CRACKED_GLOAM_BRICKS).get().defaultBlockState(), Block.UPDATE_ALL);
            for (BlockPos p : new BlockPos[]{core, core.above()}) {
                BlockState state = lit ? Block.updateFromNeighbourShapes(field.defaultBlockState(), server, p) : Blocks.AIR.defaultBlockState();
                server.setBlock(p, state, Block.UPDATE_ALL);
            }
            if (!lit) {
                server.sendParticles(ParticleTypes.LARGE_SMOKE, core.getX() + .5, core.getY() + 1, core.getZ() + .5, 12, .2, .5, .2, .02);
                server.playSound(null, core, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 1f, .6f);
            }
        });
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RegentThroneBlockEntity throne) {
        if (throne.defeated && !throne.domeCleared && level.getGameTime() % 100 == 37) {
            throne.clearDome();
        }
        if (level.getGameTime() % 20 == 0) {
            if (throne.regentAwake && level instanceof ServerLevel server) {
                boolean alive = !server.getEntitiesOfClass(TwilightRegent.class, new AABB(pos).inflate(PRESENCE_RADIUS), TwilightRegent::isAlive).isEmpty();
                if (!alive) {
                    throne.setRegentAwake(false);
                }
            }
            throne.awaken(false);
            if (level.getGameTime() % 40 == 0 && level instanceof ServerLevel server) {
                throne.refreshSockets(server);
            }
        }
    }

    @Nullable
    public TwilightRegent awaken(boolean force) {
        if (!(level instanceof ServerLevel server) || defeated) {
            return null;
        }
        if (!server.getEntitiesOfClass(TwilightRegent.class, new AABB(worldPosition).inflate(PRESENCE_RADIUS), TwilightRegent::isAlive).isEmpty()) {
            setRegentAwake(true);
            return null;
        }
        boolean challenger = !server.getEntitiesOfClass(Player.class, arena(), this::inArena).isEmpty();
        if (!force && !challenger) {
            return null;
        }
        TwilightRegent regent = ModEntities.TWILIGHT_REGENT.get().create(server, EntitySpawnReason.TRIGGERED);
        if (regent == null) {
            return null;
        }
        Direction facing = getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)
                ? getBlockState().getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
        double sx = worldPosition.getX() + .5 + facing.getStepX() * .35;
        double sy = worldPosition.getY() + .55;
        double sz = worldPosition.getZ() + .5 + facing.getStepZ() * .35;
        regent.snapTo(sx, sy, sz, facing.toYRot(), 0);
        regent.setYBodyRot(facing.toYRot());
        regent.setYHeadRot(facing.toYRot());
        regent.setHome(worldPosition);
        if (hard) {
            regent.makeHard();
        }
        regent.setPersistenceRequired();
        regent.beginAwakening();
        setRegentAwake(true);
        server.addFreshEntity(regent);
        server.sendParticles(ParticleTypes.REVERSE_PORTAL, sx, sy + 1.8, sz, 90, .8, 1.8, .8, .08);
        for (Player p : server.getEntitiesOfClass(Player.class, new AABB(worldPosition).inflate(32))) {
            p.sendSystemMessage(Component.translatable("message.tfascension.regent_awakens"));
        }
        return regent;
    }

    @Override
    protected void saveAdditional(ValueOutput tag) {
        super.saveAdditional(tag);
        tag.putBoolean("Defeated", defeated);
        tag.putBoolean("Hard", hard);
        tag.putBoolean("Awake", regentAwake);
        tag.putBoolean("DomeCleared", domeCleared);
        if (arena != null) {
            tag.putIntArray("Arena", new int[]{(int) arena.minX, (int) arena.minY, (int) arena.minZ, (int) arena.maxX, (int) arena.maxY, (int) arena.maxZ});
            if (arenaRadius < Double.MAX_VALUE) {
                tag.putDouble("ArenaRadius", arenaRadius);
            }
        }
    }

    @Override
    protected void loadAdditional(ValueInput tag) {
        super.loadAdditional(tag);
        defeated = tag.getBooleanOr("Defeated", false);
        hard = tag.getBooleanOr("Hard", false);
        regentAwake = tag.getBooleanOr("Awake", false);
        domeCleared = tag.getBooleanOr("DomeCleared", false);
        arena = tag.getIntArray("Arena").filter(a -> a.length == 6)
                .map(a -> new AABB(a[0], a[1], a[2], a[3], a[4], a[5])).orElse(null);
        arenaRadius = tag.getDoubleOr("ArenaRadius", Double.MAX_VALUE);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null) {
            OversizedBlocks.add(level, worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level != null) {
            OversizedBlocks.remove(level, worldPosition);
        }
        super.setRemoved();
    }
}
