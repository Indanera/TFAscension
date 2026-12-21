package net.indanera.tfascension.block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class OversizedBlocks {
    public static final double REACH_XZ = 2.1, REACH_UP = 5.05;

    private static final Map<Level, Set<BlockPos>> BY_LEVEL = Collections.synchronizedMap(new WeakHashMap<>());
    private static final AtomicInteger TOTAL = new AtomicInteger();

    private OversizedBlocks() {}

    public static void add(Level level, BlockPos pos) {
        Set<BlockPos> set;
        synchronized (BY_LEVEL) {
            set = BY_LEVEL.computeIfAbsent(level, l -> ConcurrentHashMap.newKeySet());
        }
        if (set.add(pos.immutable())) {
            TOTAL.incrementAndGet();
        }
    }

    public static void remove(Level level, BlockPos pos) {
        Set<BlockPos> set = BY_LEVEL.get(level);
        if (set != null && set.remove(pos)) {
            TOTAL.decrementAndGet();
        }
    }

    public static List<BlockPos> near(Level level, AABB box) {
        if (TOTAL.get() <= 0) {
            return List.of();
        }
        Set<BlockPos> set = BY_LEVEL.get(level);
        if (set == null || set.isEmpty()) {
            return List.of();
        }
        List<BlockPos> out = null;
        for (BlockPos p : set) {
            if (p.getX() + 1 + REACH_XZ < box.minX || p.getX() - REACH_XZ > box.maxX
                    || p.getZ() + 1 + REACH_XZ < box.minZ || p.getZ() - REACH_XZ > box.maxZ
                    || p.getY() + REACH_UP < box.minY || p.getY() > box.maxY) {
                continue;
            }
            if (out == null) {
                out = new ArrayList<>(4);
            }
            out.add(p);
        }
        return out == null ? List.of() : out;
    }
}
