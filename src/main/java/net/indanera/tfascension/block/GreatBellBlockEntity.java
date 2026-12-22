package net.indanera.tfascension.block;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import net.indanera.tfascension.castle.Awards;
import net.indanera.tfascension.entity.Bellwarden;
import net.indanera.tfascension.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

public class GreatBellBlockEntity extends BlockEntity {
    public static final int REVEAL_TICKS = 20 * 60;
    public static final int SHUDDER_TICKS = 24;
    public static final int COOLDOWN_TICKS = 20 * 60 * 10;
    public static final double REVEAL_RADIUS = 64;
    public static final double WARDEN_RADIUS = 40;
    private static final int EVENT_RING = 1;
    private static final int EVENT_SHUDDER = 2;

    private long lastRung = Long.MIN_VALUE / 2;
    private int revealTicks;
    private boolean revealing;
    private long clientRingStart = Long.MIN_VALUE / 2;
    private long clientShudderStart = Long.MIN_VALUE / 2;
    private int clientRingDirection;
    private long clientTicks;
    private final List<BlockPos> beacons = new ArrayList<>();

    public GreatBellBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GREAT_BELL, pos, state);
    }

    public enum Result { RUNG, GUARDED, COOLING_DOWN }

    public boolean isRevealing() {
        return revealing;
    }

    public long clientTicks() {
        return clientTicks;
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, GreatBellBlockEntity bell) {
        bell.clientTicks++;
    }

    public long clientRingStart() {
        return clientRingStart;
    }

    public int clientRingDirection() {
        return clientRingDirection;
    }

    public long clientShudderStart() {
        return clientShudderStart;
    }

    public Result ring(@Nullable Player player) {
        Level level = getLevel();
        if (level == null) {
            return Result.COOLING_DOWN;
        }
        if (!level.getEntitiesOfClass(Bellwarden.class, new AABB(worldPosition).inflate(WARDEN_RADIUS), Bellwarden::isAlive).isEmpty()) {
            level.playSound(null, worldPosition, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 1f, .5f);
            level.blockEvent(worldPosition, getBlockState().getBlock(), EVENT_SHUDDER, 0);
            tell(player, Component.translatable("message.tfascension.bell_guarded"));
            return Result.GUARDED;
        }
        long now = level.getGameTime();
        if (now - lastRung < COOLDOWN_TICKS) {
            level.blockEvent(worldPosition, getBlockState().getBlock(), EVENT_SHUDDER, 0);
            tell(player, Component.translatable("message.tfascension.bell_cooldown", (COOLDOWN_TICKS - (now - lastRung)) / 20 / 60 + 1));
            return Result.COOLING_DOWN;
        }
        lastRung = now;
        revealTicks = REVEAL_TICKS;
        revealing = true;
        level.playSound(null, worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 4f, .5f);
        level.playSound(null, worldPosition, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 2.5f, .75f);
        level.blockEvent(worldPosition, getBlockState().getBlock(), EVENT_RING, level.getRandom().nextInt(256));
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, worldPosition);
        if (level instanceof ServerLevel server) {
            for (int i = 0; i < 36; i++) {
                double a = (Math.PI * 2 * i) / 36.0;
                double vx = Math.cos(a) * 0.28;
                double vz = Math.sin(a) * 0.28;
                server.sendParticles(ParticleTypes.END_ROD, worldPosition.getX() + .5 + Math.cos(a) * 1.1,
                        worldPosition.getY() + 1.35, worldPosition.getZ() + .5 + Math.sin(a) * 1.1,
                        0, vx, 0.03, vz, 1.0);
            }
            server.sendParticles(ParticleTypes.NOTE, worldPosition.getX() + .5, worldPosition.getY() + 2.2,
                    worldPosition.getZ() + .5, 10, 0.9, 0.4, 0.9, 1.0);
        }
        AABB area = new AABB(worldPosition).inflate(REVEAL_RADIUS);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, area, m -> m instanceof Enemy && m.isAlive())) {
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, REVEAL_TICKS, 0, false, false));
        }
        beacons.clear();
        int r = (int) Math.ceil(REVEAL_RADIUS / 16);
        ChunkPos here = new ChunkPos(worldPosition);
        for (int cx = here.x - r; cx <= here.x + r; cx++) {
            for (int cz = here.z - r; cz <= here.z + r; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof RandomizableContainerBlockEntity c && c.getLootTable() != null
                            && be.getBlockPos().distSqr(worldPosition) <= REVEAL_RADIUS * REVEAL_RADIUS) {
                        beacons.add(be.getBlockPos());
                    }
                }
            }
        }
        if (player != null) {
            Awards.award(player, Awards.BELL);
        }
        sync();
        return Result.RUNG;
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (level != null) {
            if (id == EVENT_RING) {
                clientRingStart = clientTicks;
                clientRingDirection = param;
                return true;
            }
            if (id == EVENT_SHUDDER) {
                long now = clientTicks;
                if (now - clientShudderStart >= SHUDDER_TICKS) {
                    clientShudderStart = now;
                }
                return true;
            }
        }
        return super.triggerEvent(id, param);
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public List<BlockPos> beacons() {
        return beacons;
    }

    private static void tell(@Nullable Player player, Component message) {
        if (player != null) {
            player.displayClientMessage(message, true);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GreatBellBlockEntity bell) {
        if (bell.revealTicks <= 0) {
            if (bell.revealing) {
                bell.revealing = false;
                bell.sync();
            }
            return;
        }
        bell.revealTicks--;
        if (bell.revealTicks % 10 == 0 && level instanceof ServerLevel server) {
            for (BlockPos p : bell.beacons) {
                for (int y = 1; y < 8; y += 2) {
                    server.sendParticles(ParticleTypes.END_ROD, p.getX() + .5, p.getY() + y, p.getZ() + .5, 1, .05, .3, .05, 0);
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("LastRung", lastRung);
        tag.putBoolean("Revealing", revealing);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("LastRung")) {
            lastRung = tag.getLong("LastRung");
        }
        revealing = tag.getBoolean("Revealing");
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
    public void clearRemoved() {
        super.clearRemoved();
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
