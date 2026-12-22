package net.indanera.tfascension.castle;

import java.util.Comparator;
import net.indanera.tfascension.mixin.DungeonRoomInvoker;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.util.RandomSource;
import twilightforest.init.TFBiomes;
import twilightforest.util.RotationUtil;
import twilightforest.world.components.structures.finalcastle.FinalCastleDungeonEntranceComponent;
import twilightforest.world.components.structures.finalcastle.FinalCastleDungeonRoom31Component;

public final class DungeonLayout {
    private static final ThreadLocal<Structure.GenerationContext> CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> RELAXED = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<ChunkPos> REACH_CENTRE = new ThreadLocal<>();
    private static final int REACH_CHUNKS = 8;

    public static void begin(Structure.GenerationContext context) {
        CONTEXT.set(context);
        REACH_CENTRE.set(context.chunkPos());
    }

    public static void end() {
        CONTEXT.remove();
        REACH_CENTRE.remove();
    }

    public static void beginReach(ChunkPos startChunk) {
        REACH_CENTRE.set(startChunk);
    }

    public static boolean reachActive() {
        return REACH_CENTRE.get() != null;
    }

    public static boolean outsideReach(BoundingBox box) {
        ChunkPos centre = REACH_CENTRE.get();
        if (centre == null) {
            return false;
        }
        int minX = (centre.x() - REACH_CHUNKS) << 4, maxX = ((centre.x() + REACH_CHUNKS) << 4) + 15;
        int minZ = (centre.z() - REACH_CHUNKS) << 4, maxZ = ((centre.z() + REACH_CHUNKS) << 4) + 15;
        return box.minX() < minX || box.maxX() > maxX || box.minZ() < minZ || box.maxZ() > maxZ;
    }

    public static boolean rejectExit(BoundingBox box) {
        Structure.GenerationContext context = CONTEXT.get();
        if (context == null || RELAXED.get()) {
            return false;
        }
        int qy = QuartPos.fromBlock(box.minY());
        for (int x = box.minX() - 1; x <= box.maxX() + 1; x += 4) {
            for (int z = box.minZ() - 1; z <= box.maxZ() + 1; z += 4) {
                if (!onPlateau(context, x, qy, z)) {
                    return true;
                }
            }
        }
        return !onPlateau(context, box.maxX() + 1, qy, box.maxZ() + 1);
    }

    private static boolean onPlateau(Structure.GenerationContext context, int x, int qy, int z) {
        Holder<Biome> biome = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(x), qy, QuartPos.fromBlock(z), context.randomState().sampler());
        return biome.is(TFBiomes.FINAL_PLATEAU) || biome.is(TFBiomes.THORNLANDS);
    }

    public static void ensureExit(FinalCastleDungeonEntranceComponent entrance, StructurePiecesBuilder builder, RandomSource random) {
        if (entrance.hasExit) {
            return;
        }
        RELAXED.set(true);
        try {
            var rooms = builder.build().pieces().stream()
                    .filter(p -> p.getClass() == FinalCastleDungeonRoom31Component.class || p == entrance)
                    .map(p -> (FinalCastleDungeonRoom31Component) p)
                    .filter(r -> r.level == entrance.level)
                    .sorted(Comparator.comparingInt(StructurePiece::getGenDepth).reversed())
                    .toList();
            for (FinalCastleDungeonRoom31Component room : rooms) {
                for (int i = 0; i < 8 && !entrance.hasExit; i++) {
                    if (((DungeonRoomInvoker) room).tfascension$addDungeonExit(builder, random, RotationUtil.ROTATIONS[i & 3])) {
                        entrance.hasExit = true;
                    }
                }
                if (entrance.hasExit) {
                    return;
                }
            }
        } finally {
            RELAXED.set(false);
        }
    }

    private DungeonLayout() {}
}
