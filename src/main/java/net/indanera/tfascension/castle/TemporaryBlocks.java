package net.indanera.tfascension.castle;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class TemporaryBlocks {
    private final List<long[]> entries = new ArrayList<>();

    public int place(Level level, Iterable<BlockPos> positions, BlockState state, int ticks) {
        long expiry = level.getGameTime() + ticks;
        int placed = 0;
        for (BlockPos pos : positions) {
            if (level.getBlockState(pos).isAir()) {
                level.setBlock(pos, Block.updateFromNeighbourShapes(state, level, pos), Block.UPDATE_ALL);
                entries.add(new long[]{pos.asLong(), expiry});
                placed++;
            }
        }
        return placed;
    }

    public void expire(Level level, Block block, boolean all) {
        long now = level.getGameTime();
        entries.removeIf(e -> {
            if (!all && e[1] > now) {
                return false;
            }
            BlockPos pos = BlockPos.of(e[0]);
            if (level.isLoaded(pos) && level.getBlockState(pos).is(block)) {
                level.removeBlock(pos, false);
            }
            return true;
        });
    }

    public int size() {
        return entries.size();
    }

    public static final Codec<List<Long>> CODEC = Codec.LONG.listOf();

    public List<Long> save() {
        List<Long> out = new ArrayList<>();
        for (long[] e : entries) {
            out.add(e[0]);
            out.add(e[1]);
        }
        return out;
    }

    public void load(List<Long> flat) {
        entries.clear();
        for (int i = 0; i + 1 < flat.size(); i += 2) {
            entries.add(new long[]{flat.get(i), flat.get(i + 1)});
        }
    }

    public static List<BlockPos> wall(BlockPos centre, Vec3 dir, int halfWidth, int height) {
        int sideX = (int) Math.round(-dir.z), sideZ = (int) Math.round(dir.x);
        List<BlockPos> out = new ArrayList<>();
        for (int i = -halfWidth; i <= halfWidth; i++) {
            for (int y = 0; y < height; y++) {
                out.add(centre.offset(sideX * i, y, sideZ * i));
            }
        }
        return out;
    }
}
