package net.indanera.tfascension.block;

import javax.annotation.Nullable;
import net.indanera.tfascension.entity.TwilightRegent;
import net.indanera.tfascension.registry.ModBlockEntities;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import twilightforest.init.TFBlocks;

public class RegentThroneBlockEntity extends BlockEntity {
    public static final double WAKE_RADIUS = 9;
    public static final double PRESENCE_RADIUS = 40;
    private static final int ARENA_REACH = 16;
    private boolean defeated, hard;
    private boolean regentAwake;
    @Nullable
    private AABB arena;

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
        sync();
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
        return player.isAlive() && !player.isSpectator() && !player.isCreative() && arena().contains(player.position());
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
        return new AABB(worldPosition.getX() - reach[0] + 1, worldPosition.getY() - 2, worldPosition.getZ() - reach[2] + 1,
                worldPosition.getX() + reach[1], worldPosition.getY() + 10, worldPosition.getZ() + reach[3]);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RegentThroneBlockEntity throne) {
        if (level.getGameTime() % 20 == 0) {
            if (throne.regentAwake && level instanceof ServerLevel server) {
                boolean alive = !server.getEntitiesOfClass(TwilightRegent.class, new AABB(pos).inflate(PRESENCE_RADIUS), TwilightRegent::isAlive).isEmpty();
                if (!alive) {
                    throne.setRegentAwake(false);
                }
            }
            throne.awaken(false);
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
        if (arena != null) {
            tag.putIntArray("Arena", new int[]{(int) arena.minX, (int) arena.minY, (int) arena.minZ, (int) arena.maxX, (int) arena.maxY, (int) arena.maxZ});
        }
    }

    @Override
    protected void loadAdditional(ValueInput tag) {
        super.loadAdditional(tag);
        defeated = tag.getBooleanOr("Defeated", false);
        hard = tag.getBooleanOr("Hard", false);
        regentAwake = tag.getBooleanOr("Awake", false);
        arena = tag.getIntArray("Arena").filter(a -> a.length == 6)
                .map(a -> new AABB(a[0], a[1], a[2], a[3], a[4], a[5])).orElse(null);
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
}
