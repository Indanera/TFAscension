package net.indanera.tfascension.world.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.indanera.tfascension.world.ModWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import twilightforest.world.components.structures.util.DecorationClearance;

public class GravewoodStructure extends Structure implements DecorationClearance {
    public static final MapCodec<GravewoodStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            settingsCodec(i),
            Layout.CODEC.fieldOf("layout").forGetter(s -> s.layout)
    ).apply(i, GravewoodStructure::new));

    private final Layout layout;

    public GravewoodStructure(StructureSettings settings, Layout layout) {
        super(settings);
        this.layout = layout;
    }

    private static final int MAX_SLOPE = 5;

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        ChunkPos chunk = ctx.chunkPos();
        int cx = chunk.getMiddleBlockX(), cz = chunk.getMiddleBlockZ();
        int hx = Math.max(layout.width, layout.depth) / 2 + GravewoodPiece.PAD;
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE, sum = 0, n = 0;
        int sea = ctx.chunkGenerator().getSeaLevel();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int x = cx + dx * hx, z = cz + dz * hx;
                int solid = ctx.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG,
                        ctx.heightAccessor(), ctx.randomState());
                int surface = ctx.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                        ctx.heightAccessor(), ctx.randomState());
                if (surface > solid || solid <= sea + 1) {
                    return Optional.empty();
                }
                min = Math.min(min, solid);
                max = Math.max(max, solid);
                sum += solid;
                n++;
            }
        }
        if (max - min > MAX_SLOPE) {
            return Optional.empty();
        }
        int ground = Math.round(sum / (float) n);
        Direction orientation = Direction.Plane.HORIZONTAL.getRandomDirection(ctx.random());
        long seed = ctx.random().nextLong();
        BlockPos center = new BlockPos(cx, ground, cz);
        return Optional.of(new GenerationStub(center, pieces -> pieces.addPiece(new GravewoodPiece(layout, center, orientation, seed))));
    }

    @Override
    public StructureType<?> type() {
        return ModWorldgen.GRAVEWOOD_STRUCTURE.get();
    }

    @Override
    public float chunkClearanceRadius() {
        return layout.clearance;
    }

    @Override
    public boolean isSurfaceDecorationsAllowed() {
        return false;
    }

    @Override
    public boolean isUndergroundDecoAllowed() {
        return true;
    }

    @Override
    public boolean isGrassDecoAllowed() {
        return true;
    }

    @Override
    public boolean shouldAdjustToTerrain() {
        return false;
    }

    public enum Layout implements StringRepresentable {
        MAUSOLEUM("mausoleum", 13, 16, 12, 8, 1.5f),
        CHAPEL("chapel", 25, 38, 19, 5, 2.5f);

        public static final Codec<Layout> CODEC = StringRepresentable.fromEnum(Layout::values);

        final String name;
        final int width, depth, above, below;
        final float clearance;

        Layout(String name, int width, int depth, int above, int below, float clearance) {
            this.name = name;
            this.width = width;
            this.depth = depth;
            this.above = above;
            this.below = below;
            this.clearance = clearance;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
