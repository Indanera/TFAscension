package net.indanera.tfascension.world.structure;

import java.util.Locale;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.GravestoneBlock;
import net.indanera.tfascension.entity.Sexton;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.world.ModWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.storage.loot.LootTable;

public class GravewoodPiece extends StructurePiece {
    public static final ResourceKey<LootTable> MAUSOLEUM_LOOT = loot("chests/gravewood/mausoleum");
    public static final ResourceKey<LootTable> CHAPEL_LOOT = loot("chests/gravewood/chapel");
    public static final ResourceKey<LootTable> BELFRY_LOOT = loot("chests/gravewood/belfry");

    private static final Direction FWD = Direction.NORTH, BACK = Direction.SOUTH, RIGHT = Direction.EAST, LEFT = Direction.WEST;

    public static final int PAD = 4;

    private final GravewoodStructure.Layout layout;
    private final long seed;

    public GravewoodPiece(GravewoodStructure.Layout layout, BlockPos center, Direction orientation, long seed) {
        super(ModWorldgen.GRAVEWOOD_PIECE.get(), 0, makeBoundingBox(
                center.getX() - (orientation.getAxis() == Direction.Axis.Z ? layout.width : layout.depth) / 2 - PAD,
                center.getY() - layout.below,
                center.getZ() - (orientation.getAxis() == Direction.Axis.Z ? layout.depth : layout.width) / 2 - PAD,
                orientation, layout.width + 2 * PAD, layout.below + layout.above, layout.depth + 2 * PAD));
        this.layout = layout;
        this.seed = seed;
        setOrientation(orientation);
    }

    public GravewoodPiece(CompoundTag tag) {
        super(ModWorldgen.GRAVEWOOD_PIECE.get(), tag);
        this.layout = GravewoodStructure.Layout.valueOf(tag.getStringOr("Layout", "").toUpperCase(Locale.ROOT));
        this.seed = tag.getLongOr("Seed", 0L);
    }

    private static ResourceKey<LootTable> loot(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, TFAscension.id(path));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) {
        tag.putString("Layout", layout.getSerializedName());
        tag.putLong("Seed", seed);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                            BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        new Builder(level, box).build();
    }

    private static final int GRAVE_X = 12, GRAVE_Z = 8;

    private final class Builder {
        private final WorldGenLevel level;
        private final BoundingBox chunkBox;

        Builder(WorldGenLevel level, BoundingBox chunkBox) {
            this.level = level;
            this.chunkBox = chunkBox;
        }

        void build() {
            prepareGround();
            switch (layout) {
                case MAUSOLEUM -> buildMausoleum();
                case CHAPEL -> buildChapel();
            }
        }


        private float roll(int x, int y, int z, int salt) {
            long h = Mth.getSeed(x * 31 + salt, y * 17 - salt, z * 13 + salt * 7) ^ seed;
            h ^= h >>> 33;
            h *= 0xff51afd7ed558ccdL;
            h ^= h >>> 33;
            return (h >>> 40) / (float) (1L << 24);
        }

        private boolean chance(int x, int y, int z, int salt, float p) {
            return roll(x, y, z, salt) < p;
        }

        private int pick(int x, int y, int z, int salt, int n) {
            return Math.min(n - 1, (int) (roll(x, y, z, salt) * n));
        }

        private RandomSource randomAt(int x, int y, int z) {
            return RandomSource.create(seed ^ Mth.getSeed(x, y, z));
        }

        private void set(int x, int y, int z, BlockState state) {
            placeBlock(level, state, x + PAD, y + layout.below, z + PAD, chunkBox);
        }

        private void setShaped(int x, int y, int z, BlockState state) {
            set(x, y, z, state);
            BlockPos pos = world(x, y, z);
            if (chunkBox.isInside(pos)) {
                level.getChunk(pos).markPosForPostprocessing(pos);
            }
        }

        private void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
            for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
                for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                    for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                        set(x, y, z, state);
                    }
                }
            }
        }

        private BlockPos world(int x, int y, int z) {
            return getWorldPos(x + PAD, y + layout.below, z + PAD).immutable();
        }

        private boolean inChunk(int x, int y, int z) {
            return chunkBox.isInside(world(x, y, z));
        }

        private BlockState stoneBrick(int x, int y, int z) {
            int r = pick(x, y, z, 1, 10);
            return r < 5 ? Blocks.STONE_BRICKS.defaultBlockState()
                    : r < 8 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                    : Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        }

        private BlockState deepBrick(int x, int y, int z) {
            int r = pick(x, y, z, 2, 10);
            return r < 4 ? Blocks.DEEPSLATE_BRICKS.defaultBlockState()
                    : r < 7 ? Blocks.COBBLED_DEEPSLATE.defaultBlockState()
                    : r < 9 ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState()
                    : Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        }

        private BlockState yardFloor(int x, int z) {
            int r = pick(x, 0, z, 3, 10);
            return r < 5 ? Blocks.GRASS_BLOCK.defaultBlockState()
                    : r < 7 ? Blocks.PODZOL.defaultBlockState()
                    : r < 9 ? Blocks.COARSE_DIRT.defaultBlockState()
                    : Blocks.ROOTED_DIRT.defaultBlockState();
        }

        private static BlockState stairs(Block block, Direction facing, Half half) {
            return block.defaultBlockState().setValue(StairBlock.FACING, facing).setValue(StairBlock.HALF, half);
        }

        private BlockState candles(int x, int y, int z) {
            BlockState c = switch (pick(x, y, z, 4, 3)) {
                case 0 -> Blocks.WHITE_CANDLE.defaultBlockState();
                case 1 -> Blocks.BLACK_CANDLE.defaultBlockState();
                default -> Blocks.CANDLE.defaultBlockState();
            };
            return c.setValue(CandleBlock.CANDLES, 1 + pick(x, y, z, 5, 4)).setValue(CandleBlock.LIT, true);
        }

        private void chest(int x, int y, int z, Direction facing, ResourceKey<LootTable> loot) {
            if (!inChunk(x, y, z)) {
                return;
            }
            set(x, y, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
            RandomizableContainer.setBlockEntityLootTable(level, randomAt(x, y, z), world(x, y, z), loot);
        }

        private void grave(int x, int z, Direction face, int dz, float awaiting) {
            GravestoneBlock.Soul soul = chance(x, 0, z, 6, awaiting) ? GravestoneBlock.Soul.AWAITING : GravestoneBlock.Soul.NONE;
            set(x, 0, z, ModBlocks.GRAVESTONE.get().defaultBlockState().setValue(GravestoneBlock.FACING, face).setValue(GravestoneBlock.SOUL, soul));
            for (int i = 1; i <= 2; i++) {
                set(x, -1, z + dz * i, pick(x, 0, z + i, 7, 3) == 0 ? Blocks.PODZOL.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
                set(x, 0, z + dz * i, Blocks.AIR.defaultBlockState());
            }
            int r = pick(x, 1, z, 8, 8);
            if (r == 0) {
                set(x, 0, z + dz, candles(x, 0, z));
            } else if (r == 1) {
                set(x, 0, z + dz * 2, Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, pick(x, 2, z, 9, 16)));
            } else if (r == 2) {
                set(x, 0, z + dz * 2, ModBlocks.GHOSTCAP.get().defaultBlockState());
            }
        }

        private void prepareGround() {
            BlockState dirt = Blocks.DIRT.defaultBlockState();
            BlockState air = Blocks.AIR.defaultBlockState();
            for (int x = -PAD; x < layout.width + PAD; x++) {
                for (int z = -PAD; z < layout.depth + PAD; z++) {
                    if (!inChunk(x, -1, z)) {
                        continue;
                    }
                    int ox = Math.max(0, Math.max(-x, x - (layout.width - 1)));
                    int oz = Math.max(0, Math.max(-z, z - (layout.depth - 1)));
                    if (ox == 0 && oz == 0) {
                        fill(x, 0, z, x, layout.above - 1, z, air);
                        set(x, -1, z, yardFloor(x, z));
                        set(x, -2, z, dirt);
                        set(x, -3, z, dirt);
                        fillColumnDown(level, dirt, x + PAD, layout.below - 4, z + PAD, chunkBox);
                        continue;
                    }
                    float t = (float) Math.sqrt(ox * ox + oz * oz) / PAD + (roll(x, 0, z, 40) - .5f) * .35f;
                    if (t >= 1) {
                        continue;
                    }
                    t = Mth.clamp(t, 0, 1);
                    t = t * t * (3 - 2 * t);
                    int terrain = terrainTop(x, z);
                    int target = Math.round(Mth.lerp(t, -1, terrain));
                    if (target > terrain) {
                        fill(x, terrain + 1, z, x, target - 1, z, dirt);
                    } else if (target < terrain) {
                        fill(x, target + 1, z, x, terrain, z, air);
                    }
                    if (target != terrain || !level.getBlockState(world(x, target, z)).is(Blocks.GRASS_BLOCK)) {
                        set(x, target, z, target == terrain ? Blocks.GRASS_BLOCK.defaultBlockState() : yardFloor(x, z));
                    }
                    for (int y = target + 1; y <= target + 3; y++) {
                        BlockState above = level.getBlockState(world(x, y, z));
                        if (!above.isAir() && above.canBeReplaced()) {
                            set(x, y, z, air);
                        }
                    }
                }
            }
        }

        private int terrainTop(int x, int z) {
            for (int y = layout.above - 1; y >= -layout.below; y--) {
                BlockState state = level.getBlockState(world(x, y, z));
                if (!state.isAir() && state.getFluidState().isEmpty() && state.blocksMotion()
                        && !state.is(BlockTags.LOGS) && !state.is(BlockTags.LEAVES)) {
                    return y;
                }
            }
            return -layout.below;
        }


        private void buildMausoleum() {
            for (int z = 0; z <= 4; z++) {
                for (int x = 5; x <= 7; x++) {
                    set(x, -1, z, pick(x, 0, z, 10, 3) == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.GRAVEL.defaultBlockState());
                }
            }
            for (int x : new int[]{1, 3, 9, 11}) {
                if (chance(x, 0, 2, 11, .85f)) {
                    grave(x, 2, BACK, -1, .7f);
                }
            }
            setShaped(0, 0, 0, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
            set(0, 1, 0, Blocks.SOUL_LANTERN.defaultBlockState());
            setShaped(12, 0, 0, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
            set(12, 1, 0, Blocks.SOUL_LANTERN.defaultBlockState());

            for (int x = 2; x <= 10; x++) {
                for (int z = 4; z <= 14; z++) {
                    for (int y = -7; y <= -2; y++) {
                        boolean shell = x == 2 || x == 10 || z == 4 || z == 14 || y == -7;
                        set(x, y, z, shell ? deepBrick(x, y, z) : Blocks.AIR.defaultBlockState());
                    }
                    set(x, -7, z, pick(x, -7, z, 12, 3) == 0 ? Blocks.DEEPSLATE_TILES.defaultBlockState() : Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                }
            }
            for (int x = 2; x <= 10; x++) {
                for (int z = 4; z <= 14; z++) {
                    set(x, -1, z, pick(x, -1, z, 13, 3) == 0 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : stoneBrick(x, -1, z));
                    boolean wall = x == 2 || x == 10 || z == 4 || z == 14;
                    if (!wall) {
                        continue;
                    }
                    boolean corner = (x == 2 || x == 10) && (z == 4 || z == 14);
                    for (int y = 0; y <= 5; y++) {
                        set(x, y, z, corner ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState()
                                : y == 0 ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : stoneBrick(x, y, z));
                    }
                }
            }
            fill(5, 0, 4, 7, 2, 4, Blocks.AIR.defaultBlockState());
            set(5, 3, 4, stairs(Blocks.STONE_BRICK_STAIRS, LEFT, Half.TOP));
            set(7, 3, 4, stairs(Blocks.STONE_BRICK_STAIRS, RIGHT, Half.TOP));
            set(6, 4, 4, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            for (int z : new int[]{8, 11}) {
                for (int y = 2; y <= 3; y++) {
                    set(2, y, z, Blocks.IRON_BARS.defaultBlockState());
                    set(10, y, z, Blocks.IRON_BARS.defaultBlockState());
                }
            }
            for (int l = 0; l <= 4; l++) {
                int y = 6 + l;
                for (int z = 3; z <= 15; z++) {
                    Block step = chance(l, y, z, 14, .35f) ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS;
                    set(1 + l, y, z, stairs(step, RIGHT, Half.BOTTOM));
                    set(11 - l, y, z, stairs(step, LEFT, Half.BOTTOM));
                }
                for (int x = 2 + l; x <= 10 - l; x++) {
                    set(x, y, 4, stoneBrick(x, y, 4));
                    set(x, y, 14, stoneBrick(x, y, 14));
                }
            }
            for (int z = 3; z <= 15; z++) {
                set(6, 10, z, Blocks.STONE_BRICK_SLAB.defaultBlockState());
            }
            set(6, 9, 4, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());

            for (int z = 6; z <= 8; z++) {
                for (int x : new int[]{3, 9}) {
                    set(x, 0, z, z == 7 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState());
                    if (z != 7) {
                        set(x, 1, z, Blocks.SMOOTH_STONE_SLAB.defaultBlockState());
                    }
                }
            }
            set(3, 1, 7, candles(3, 1, 7));
            set(9, 1, 7, candles(9, 1, 7));
            set(4, 0, 13, ModBlocks.BONE_PILE.get().defaultBlockState());
            set(8, 0, 12, candles(8, 0, 12));
            hangLantern(6, 6, 7, 10);
            for (int k = 0; k <= 4; k++) {
                int z = 9 + k, y = -2 - k;
                set(6, -1, z, Blocks.AIR.defaultBlockState());
                set(6, y, z, stairs(Blocks.STONE_BRICK_STAIRS, BACK, Half.BOTTOM));
                for (int below = y - 1; below >= -6; below--) {
                    set(6, below, z, stoneBrick(6, below, z));
                }
                setShaped(5, 0, z, Blocks.STONE_BRICK_WALL.defaultBlockState());
                setShaped(7, 0, z, Blocks.STONE_BRICK_WALL.defaultBlockState());
            }

            chest(3, -6, 6, RIGHT, MAUSOLEUM_LOOT);
            if (chance(9, -6, 11, 15, .5f)) {
                chest(9, -6, 11, LEFT, MAUSOLEUM_LOOT);
            }
            spawner(5, -6, 7, EntityType.SKELETON);
            set(8, -6, 5, ModBlocks.GRAVESTONE.get().defaultBlockState().setValue(GravestoneBlock.FACING, FWD)
                    .setValue(GravestoneBlock.SOUL, GravestoneBlock.Soul.AWAITING));
            set(3, -6, 12, Blocks.SOUL_LANTERN.defaultBlockState());
            set(9, -6, 6, Blocks.SOUL_LANTERN.defaultBlockState());
            for (int x = 3; x <= 9; x++) {
                for (int z = 5; z <= 13; z++) {
                    if (x == 6 && z >= 9) {
                        continue;
                    }
                    if (inChunk(x, -6, z) && level.getBlockState(world(x, -6, z)).isAir()) {
                        int r = pick(x, -6, z, 16, 14);
                        if (r == 0) {
                            set(x, -6, z, ModBlocks.BONE_PILE.get().defaultBlockState());
                        } else if (r == 1) {
                            set(x, -6, z, candles(x, -6, z));
                        }
                    }
                    if (chance(x, -2, z, 17, .12f)) {
                        set(x, -2, z, Blocks.COBWEB.defaultBlockState());
                    }
                }
            }
        }


        private void buildChapel() {
            buildChurchyard();
            buildNave();
            buildBelfry();
            wakeTheSexton();
        }

        private void buildChurchyard() {
            for (int z = 0; z <= 18; z++) {
                yardWall(0, z);
                yardWall(24, z);
            }
            for (int x = 1; x <= 23; x++) {
                if (x < 10 || x > 14) {
                    yardWall(x, 0);
                }
            }
            for (int x : new int[]{9, 15}) {
                for (int y = 0; y <= 2; y++) {
                    set(x, y, 0, y == 2 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : stoneBrick(x, y, 0));
                }
                set(x, 3, 0, Blocks.JACK_O_LANTERN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, BACK));
            }
            for (int z = 0; z <= 18; z++) {
                for (int x = 11; x <= 13; x++) {
                    if (z >= 6 && z <= 11 && x >= 11 && x <= 13) {
                        continue;
                    }
                    set(x, -1, z, pick(x, 0, z, 20, 4) == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.GRAVEL.defaultBlockState());
                }
            }
            for (int row : new int[]{4, 9, 14}) {
                for (int x : new int[]{2, 4, 6, 8, 16, 18, 20, 22}) {
                    if (chance(x, 0, row, 21, .78f)) {
                        grave(x, row, BACK, -1, .6f);
                    }
                }
            }
            for (int x = GRAVE_X - 1; x <= GRAVE_X + 1; x++) {
                for (int z = GRAVE_Z - 2; z <= GRAVE_Z + 2; z++) {
                    for (int y = -5; y <= -1; y++) {
                        set(x, y, z, Blocks.DIRT.defaultBlockState());
                    }
                    set(x, -1, z, Blocks.COARSE_DIRT.defaultBlockState());
                }
            }
            for (int z = GRAVE_Z - 1; z <= GRAVE_Z + 1; z++) {
                for (int y = -3; y <= -1; y++) {
                    set(GRAVE_X, y, z, Blocks.AIR.defaultBlockState());
                }
                set(GRAVE_X, -4, z, Blocks.COARSE_DIRT.defaultBlockState());
                set(GRAVE_X + 2, 0, z, pick(GRAVE_X, 0, z, 22, 2) == 0 ? Blocks.ROOTED_DIRT.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
            }
            set(GRAVE_X, 0, GRAVE_Z + 2, ModBlocks.GRAVESTONE.get().defaultBlockState().setValue(GravestoneBlock.FACING, BACK));
            set(GRAVE_X - 1, 0, GRAVE_Z + 2, candles(GRAVE_X - 1, 0, GRAVE_Z + 2));
            set(GRAVE_X + 1, 0, GRAVE_Z + 2, candles(GRAVE_X + 1, 0, GRAVE_Z + 2));
            set(GRAVE_X + 2, 1, GRAVE_Z, Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, 4));
            for (int[] p : new int[][]{{10, 3}, {14, 3}, {10, 15}, {14, 15}}) {
                for (int y = 0; y <= 1; y++) {
                    setShaped(p[0], y, p[1], Blocks.DARK_OAK_FENCE.defaultBlockState());
                }
                set(p[0], 2, p[1], Blocks.SOUL_LANTERN.defaultBlockState());
            }
        }

        private void yardWall(int x, int z) {
            if (chance(x, 0, z, 23, .22f)) {
                if (chance(x, 0, z, 24, .5f)) {
                    set(x, 0, z, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                }
                return;
            }
            setShaped(x, 0, z, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
            if (chance(x, 1, z, 25, .35f)) {
                setShaped(x, 1, z, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
            }
        }

        private void buildNave() {
            final int x1 = 6, x2 = 18, z1 = 19, z2 = 35;
            for (int x = x1; x <= x2; x++) {
                for (int z = z1; z <= z2; z++) {
                    boolean wall = x == x1 || x == x2 || z == z1 || z == z2;
                    set(x, -1, z, pick(x, -1, z, 30, 4) == 0 ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                            : (x + z) % 2 == 0 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState());
                    if (!wall) {
                        continue;
                    }
                    boolean corner = (x == x1 || x == x2) && (z == z1 || z == z2);
                    for (int y = 0; y <= 6; y++) {
                        if (y == 6 && !corner && chance(x, y, z, 31, .15f)) {
                            continue;
                        }
                        set(x, y, z, corner ? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
                                : y == 0 ? Blocks.DEEPSLATE_TILES.defaultBlockState() : stoneBrick(x, y, z));
                    }
                }
            }
            fill(11, 0, z1, 13, 2, z1, Blocks.AIR.defaultBlockState());
            set(11, 3, z1, stairs(Blocks.STONE_BRICK_STAIRS, LEFT, Half.TOP));
            set(12, 3, z1, Blocks.AIR.defaultBlockState());
            set(13, 3, z1, stairs(Blocks.STONE_BRICK_STAIRS, RIGHT, Half.TOP));
            set(12, 4, z1, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            for (int z : new int[]{22, 26, 30}) {
                for (int y = 2; y <= 4; y++) {
                    set(x1, y, z, Blocks.IRON_BARS.defaultBlockState());
                    set(x2, y, z, Blocks.IRON_BARS.defaultBlockState());
                }
            }
            for (int l = 0; l <= 6; l++) {
                int y = 7 + l;
                for (int z = z1 - 1; z <= z2 + 1; z++) {
                    boolean collapsed = z >= 26 && z <= 29 && l >= 2 || z > z1 && z < z2 && chance(l, y, z, 32, .12f);
                    if (!collapsed) {
                        set(x1 - 1 + l, y, z, stairs(Blocks.DARK_OAK_STAIRS, RIGHT, Half.BOTTOM));
                    }
                    if (!collapsed || chance(l, y, z, 33, .5f)) {
                        set(x2 + 1 - l, y, z, stairs(Blocks.DARK_OAK_STAIRS, LEFT, Half.BOTTOM));
                    }
                }
                for (int x = x1 + l + 1; x <= x2 - l - 1; x++) {
                    set(x, y, z1, stoneBrick(x, y, z1));
                    set(x, y, z2, stoneBrick(x, y, z2));
                }
            }
            for (int z = z1 - 1; z <= z2 + 1; z++) {
                if (z < 26 || z > 29) {
                    set(12, 13, z, Blocks.DARK_OAK_PLANKS.defaultBlockState());
                    set(12, 14, z, Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
                }
            }
            set(12, 9, z1, Blocks.IRON_BARS.defaultBlockState());
            set(12, 10, z1, Blocks.IRON_BARS.defaultBlockState());
            hangLantern(12, 8, 23, 13);
            hangLantern(12, 8, 32, 13);

            for (int z : new int[]{21, 23, 25, 27}) {
                for (int x = 7; x <= 17; x++) {
                    if (x >= 11 && x <= 13 || chance(x, 0, z, 34, .2f)) {
                        continue;
                    }
                    set(x, 0, z, stairs(Blocks.DARK_OAK_STAIRS, BACK, Half.BOTTOM));
                }
            }
            for (int x = 7; x <= 17; x++) {
                for (int z = 26; z <= 29; z++) {
                    int r = pick(x, 0, z, 35, 9);
                    if (r == 0) {
                        set(x, 0, z, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                    } else if (r == 1) {
                        set(x, 0, z, Blocks.DARK_OAK_SLAB.defaultBlockState());
                    } else if (r == 2) {
                        set(x, 0, z, Blocks.COBBLESTONE_SLAB.defaultBlockState());
                    }
                }
            }
            for (int x = 8; x <= 16; x++) {
                set(x, 0, 30, stairs(Blocks.STONE_BRICK_STAIRS, FWD, Half.BOTTOM));
                for (int z = 31; z <= 34; z++) {
                    set(x, 0, z, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                }
            }
            set(11, 1, 33, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            set(12, 1, 33, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            set(13, 1, 33, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            set(11, 2, 33, candles(11, 2, 33));
            set(13, 2, 33, candles(13, 2, 33));
            set(12, 2, 33, Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, 8));
            chest(12, 1, 34, BACK, CHAPEL_LOOT);
            for (int x : new int[]{8, 16}) {
                set(x, 1, 34, ModBlocks.SOUL_CAGE.get().defaultBlockState());
                set(x, 1, 31, candles(x, 1, 31));
            }
            for (int x = 7; x <= 17; x++) {
                for (int z = 20; z <= 34; z++) {
                    if (chance(x, 6, z, 36, .07f)) {
                        set(x, 6, z, Blocks.COBWEB.defaultBlockState());
                    }
                    if ((x == 7 || x == 17) && chance(x, 0, z, 37, .2f)) {
                        set(x, 0, z, chance(x, 0, z, 38, .5f) ? ModBlocks.BONE_PILE.get().defaultBlockState() : candles(x, 0, z));
                    }
                }
            }
        }

        private void buildBelfry() {
            final int x1 = 19, x2 = 23, z1 = 19, z2 = 23, top = 15;
            for (int x = x1; x <= x2; x++) {
                for (int z = z1; z <= z2; z++) {
                    set(x, -1, z, Blocks.STONE_BRICKS.defaultBlockState());
                    boolean wall = x == x1 || x == x2 || z == z1 || z == z2;
                    for (int y = 0; y <= top; y++) {
                        if (wall) {
                            boolean corner = (x == x1 || x == x2) && (z == z1 || z == z2);
                            set(x, y, z, corner ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : stoneBrick(x, y, z));
                        } else {
                            set(x, y, z, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }
            set(21, 0, z1, Blocks.AIR.defaultBlockState());
            set(21, 1, z1, Blocks.AIR.defaultBlockState());
            for (int y = 12; y <= 13; y++) {
                for (int i = 20; i <= 22; i++) {
                    set(i, y, z1, Blocks.AIR.defaultBlockState());
                    set(i, y, z2, Blocks.AIR.defaultBlockState());
                    set(x2, y, i, Blocks.AIR.defaultBlockState());
                }
            }
            for (int x = 20; x <= 22; x++) {
                for (int z = 20; z <= 22; z++) {
                    set(x, 11, z, Blocks.DARK_OAK_PLANKS.defaultBlockState());
                    set(x, 14, z, Blocks.DARK_OAK_PLANKS.defaultBlockState());
                }
            }
            for (int y = 0; y <= 11; y++) {
                set(21, y, 22, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, BACK));
            }
            set(21, 12, 22, Blocks.AIR.defaultBlockState());
            set(21, 13, 21, Blocks.BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING)
                    .setValue(BellBlock.FACING, RIGHT));
            if (inChunk(20, 12, 20)) {
                set(20, 12, 20, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
                RandomizableContainer.setBlockEntityLootTable(level, randomAt(20, 12, 20), world(20, 12, 20), BELFRY_LOOT);
            }
            set(22, 12, 21, Blocks.COBWEB.defaultBlockState());
            set(20, 5, 20, Blocks.COBWEB.defaultBlockState());
            for (int x = x1; x <= x2; x++) {
                for (int z = z1; z <= z2; z++) {
                    boolean edge = x == x1 || x == x2 || z == z1 || z == z2;
                    set(x, top + 1, z, edge ? Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState());
                }
            }
            for (int x = 20; x <= 22; x++) {
                for (int z = 20; z <= 22; z++) {
                    set(x, top + 2, z, x == 21 && z == 21 ? Blocks.DEEPSLATE_TILES.defaultBlockState() : Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState());
                }
            }
            set(21, top + 3, 21, Blocks.LIGHTNING_ROD.defaultBlockState());
        }

        private void hangLantern(int x, int y, int z, int ceiling) {
            for (int c = y + 1; c < ceiling; c++) {
                set(x, c, z, Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y));
            }
            set(x, y, z, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        }

        private void spawner(int x, int y, int z, EntityType<?> type) {
            if (!inChunk(x, y, z)) {
                return;
            }
            set(x, y, z, Blocks.SPAWNER.defaultBlockState());
            if (level.getBlockEntity(world(x, y, z)) instanceof SpawnerBlockEntity spawner) {
                spawner.setEntityId(type, randomAt(x, y, z));
            }
        }

        private void wakeTheSexton() {
            int floor = -3;
            if (!inChunk(GRAVE_X, floor, GRAVE_Z)) {
                return;
            }
            Sexton sexton = ModEntities.SEXTON.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (sexton == null) {
                return;
            }
            BlockPos at = world(GRAVE_X, floor, GRAVE_Z);
            sexton.snapTo(at.getX() + .5, at.getY(), at.getZ() + .5, 0, 0);
            sexton.finalizeSpawn(level, level.getCurrentDifficultyAt(at), EntitySpawnReason.STRUCTURE, null);
            sexton.sleepAt(at, world(GRAVE_X, 0, GRAVE_Z + 1));
            level.addFreshEntityWithPassengers(sexton);
        }
    }

    public int groundY() {
        return boundingBox.minY() + layout.below;
    }
}
