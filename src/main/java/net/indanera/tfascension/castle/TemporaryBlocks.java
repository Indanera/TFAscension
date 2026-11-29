package net.indanera.tfascension.castle;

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

    public ListTag save() {
        ListTag list = new ListTag();
        for (long[] e : entries) {
            CompoundTag t = new CompoundTag();
            t.putLong("Pos", e[0]);
            t.putLong("Expiry", e[1]);
            list.add(t);
        }
        return list;
    }

    public void load(ListTag list) {
        entries.clear();
        for (Tag t : list) {
            CompoundTag c = (CompoundTag) t;
            entries.add(new long[]{c.getLong("Pos"), c.getLong("Expiry")});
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
