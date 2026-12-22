package net.indanera.tfascension.castle;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.CastleStatueBlock;
import net.indanera.tfascension.block.CastleTapestryBlock;
import net.indanera.tfascension.block.CastleWeaponRackBlock;
import net.indanera.tfascension.block.CastleWeaponRackBlockEntity;
import net.indanera.tfascension.block.ChronicleLecternBlock;
import net.indanera.tfascension.block.GloamSconceBlock;
import net.indanera.tfascension.block.SealedReliquaryBlock;
import net.indanera.tfascension.block.StatueRune;
import net.indanera.tfascension.block.SoulCageBlock;
import net.indanera.tfascension.block.CastleBannerBlock;
import net.indanera.tfascension.block.CastleDecorBlock;
import net.indanera.tfascension.block.CastleRugBlock;
import net.indanera.tfascension.block.DisplayCaseBlock;
import net.indanera.tfascension.block.LayeredPileBlock;
import net.indanera.tfascension.entity.ChainWarden;
import net.indanera.tfascension.entity.Fieldweaver;
import net.indanera.tfascension.entity.GloamWisp;
import net.indanera.tfascension.entity.GloomCrawler;
import net.indanera.tfascension.entity.HollowCourtier;
import net.indanera.tfascension.entity.RuneColor;
import net.indanera.tfascension.entity.RuneSentinel;
import net.indanera.tfascension.entity.ShackledWraith;
import net.indanera.tfascension.mixin.StructurePieceInvoker;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootTable;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFItems;
import twilightforest.world.components.structures.finalcastle.FinalCastleBellTower21Component;
import twilightforest.world.components.structures.finalcastle.FinalCastleDungeonForgeRoomComponent;
import twilightforest.world.components.structures.finalcastle.FinalCastleMazeTower13Component;
import twilightforest.world.components.structures.finalcastle.FinalCastleRoof13ConicalComponent;
import twilightforest.world.components.structures.finalcastle.FinalCastleRoof13CrenellatedComponent;
import twilightforest.world.components.structures.finalcastle.FinalCastleRoof13PeakedComponent;
import twilightforest.world.components.structures.finalcastle.FinalCastleStairTowerComponent;

public final class CastlePlacer {
    private static final int FORGE_REACH = 256;
    private static final ResourceKey<Structure> FINAL_CASTLE = ResourceKey.create(Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath("twilightforest", "final_castle"));
    static final ResourceKey<LootTable> KEEP_LOOT = loot("chests/final_castle/keep");
    static final ResourceKey<LootTable> KEEP_TREASURY_LOOT = loot("chests/final_castle/keep_treasury");
    static final ResourceKey<LootTable> DUNGEON_LOOT = loot("chests/final_castle/dungeon");
    static final ResourceKey<LootTable> TOWER_OBSERVATORY_LOOT = loot("chests/final_castle/tower_observatory");
    static final ResourceKey<LootTable> TOWER_ARMORY_LOOT = loot("chests/final_castle/tower_armory");
    static final ResourceKey<LootTable> TOWER_ARCHIVE_LOOT = loot("chests/final_castle/tower_archive");
    static final ResourceKey<LootTable> TOWER_TREASURY_LOOT = loot("chests/final_castle/tower_treasury");

    private static ResourceKey<LootTable> loot(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, TFAscension.id(path));
    }

    public static void keep(StructurePiece keep, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        KeepBuilder.build(keep, level, chunkBox, random);
    }

    public static void bellTower(FinalCastleBellTower21Component tower, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) tower;
        BlockState slate = ModBlocks.GLOAM_BRICKS.get().defaultBlockState();
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        BlockState pillar = TFBlocks.BOLD_CASTLE_BRICK_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState blueRune = TFBlocks.BLUE_CASTLE_RUNE_BRICK.get().defaultBlockState();
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState hangingLantern = Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);

        int[][] corners = {{2, 2, 1, 1}, {18, 2, -1, 1}, {2, 18, 1, -1}, {18, 18, -1, -1}};
        for (int[] c : corners) {
            int cx = c[0], cz = c[1], dx = c[2], dz = c[3];
            for (int y = 10; y <= 62; y++) {
                boolean rung = (y - 12) >= 0 && (y - 12) % 8 == 0;
                inv.tfascension$placeBlock(level, rung ? blueRune : pillar, cx, y, cz, chunkBox);
                if (rung) {
                    inv.tfascension$placeBlock(level, chiseled, cx + dx, y - 1, cz, chunkBox);
                    inv.tfascension$placeBlock(level, lamp, cx + dx, y, cz, chunkBox);
                    inv.tfascension$placeBlock(level, chiseled, cx, y - 1, cz + dz, chunkBox);
                    inv.tfascension$placeBlock(level, lamp, cx, y, cz + dz, chunkBox);
                }
            }
        }

        int[][] pilasters = {{10, 1}, {10, 19}, {1, 10}, {19, 10}};
        for (int[] p : pilasters) {
            for (int y = 15; y <= 55; y += 8) {
                inv.tfascension$placeBlock(level, chiseled, p[0], y - 1, p[1], chunkBox);
                inv.tfascension$placeBlock(level, lamp, p[0], y, p[1], chunkBox);
            }
        }

        for (int by : new int[]{26, 44, 62}) {
            inv.tfascension$generateBox(level, chunkBox, 2, by, 10, 18, by, 10, slate, slate, false);
            inv.tfascension$generateBox(level, chunkBox, 10, by, 2, 10, by, 18, slate, slate, false);
            for (int i : new int[]{6, 10, 14}) {
                inv.tfascension$placeBlock(level, blueRune, i, by, 10, chunkBox);
                inv.tfascension$placeBlock(level, blueRune, 10, by, i, chunkBox);
            }
        }

        for (int y = 21; y <= 25; y++) {
            inv.tfascension$placeBlock(level, chain, 10, y, 10, chunkBox);
        }
        inv.tfascension$placeBlock(level, chiseled, 10, 20, 10, chunkBox);
        inv.tfascension$placeBlock(level, hangingLantern, 10, 19, 10, chunkBox);
        for (int[] arm : new int[][]{{9, 10}, {11, 10}, {10, 9}, {10, 11}}) {
            inv.tfascension$placeBlock(level, slate, arm[0], 20, arm[1], chunkBox);
        }
        for (int[] tip : new int[][]{{8, 10}, {12, 10}, {10, 8}, {10, 12}}) {
            inv.tfascension$placeBlock(level, lamp, tip[0], 20, tip[1], chunkBox);
        }
        for (int[] diag : new int[][]{{9, 9}, {11, 9}, {9, 11}, {11, 11}}) {
            inv.tfascension$placeBlock(level, lamp, diag[0], 19, diag[1], chunkBox);
        }

        int[][] flank = {{6, 6}, {14, 6}, {6, 14}, {14, 14}};
        for (int[] tier : new int[][]{{25, 16}, {43, 35}, {61, 53}}) {
            for (int[] f : flank) {
                hangChandelier(inv, level, chunkBox, f[0], f[1], tier[0], tier[1]);
            }
        }
        pruneInvalidPropsInBox(level, tower.getBoundingBox(), chunkBox);
    }

    public static void dungeonRoom(StructurePiece room, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        DungeonBuilder.dungeonRoom(room, level, chunkBox, random);
    }

    public static void dungeonExit(StructurePiece exit, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        DungeonBuilder.dungeonExit(exit, level, chunkBox, random);
    }

    public static void dungeonEntrance(StructurePiece entrance, WorldGenLevel level, StructureManager manager, BoundingBox chunkBox,
                                       RandomSource random) {
        DungeonBuilder.dungeonEntrance(entrance, level, manager, chunkBox, random);
    }

    public static boolean hasForgeRoom(StructurePiece piece, WorldGenLevel level, StructureManager manager) {
        Structure castle = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(FINAL_CASTLE);
        if (castle == null) {
            return false;
        }
        BoundingBox box = piece.getBoundingBox();
        StructureStart start = manager.getStructureAt(new BlockPos(box.getCenter()), castle);
        BlockPos here = box.getCenter();
        return start.isValid() && start.getPieces().stream().anyMatch(p -> p instanceof FinalCastleDungeonForgeRoomComponent
                && p.getBoundingBox().getCenter().distSqr(here) < FORGE_REACH * FORGE_REACH);
    }

    static boolean roomBuilt(StructurePieceInvoker piece, WorldGenLevel level, BoundingBox chunkBox) {
        for (int x = 8; x <= 22; x++) {
            for (int z = 8; z <= 22; z++) {
                BlockPos floor = piece.tfascension$worldPos(x, -1, z).immutable();
                if (chunkBox.isInside(floor)) {
                    BlockState state = level.getBlockState(floor);
                    return state.is(TFBlocks.CASTLE_BRICK.get()) || state.is(TFBlocks.THICK_CASTLE_BRICK.get())
                            || state.is(TFBlocks.MOSSY_CASTLE_BRICK.get()) || state.is(ModBlocks.GLOAM_BRICKS.get());
                }
            }
        }
        return false;
    }

    public static void forgeRoom(StructurePiece forge, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) forge;
        int stairX = 15;

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState brick = TFBlocks.CASTLE_BRICK.get().defaultBlockState();
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState pillar = TFBlocks.BOLD_CASTLE_BRICK_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState pinkRune = TFBlocks.PINK_CASTLE_RUNE_BRICK.get().defaultBlockState();
        BlockState slate = ModBlocks.GLOAM_BRICKS.get().defaultBlockState();
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        BlockState wallPost = ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true);
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState moth = ModBlocks.MOTH_LANTERN.get().defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState lava = Blocks.LAVA.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState barsNS = Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
        BlockState barsEW = Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true);
        BlockState barsFlat = Blocks.IRON_BARS.defaultBlockState()
                .setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true)
                .setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true);
        BlockState stairDown = Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);

        inv.tfascension$generateBox(level, chunkBox, 10, 14, 18, 40, 14, 46, thick, thick, false);
        inv.tfascension$generateBox(level, chunkBox, 10, 15, 18, 40, 29, 46, brick, air, false);
        inv.tfascension$generateBox(level, chunkBox, 11, 15, 19, 39, 15, 45, slate, brick, false);

        inv.tfascension$generateBox(level, chunkBox, 24, 15, 19, 26, 15, 45, slate, slate, false);
        inv.tfascension$generateBox(level, chunkBox, 11, 15, 32, 39, 15, 34, slate, slate, false);

        inv.tfascension$generateBox(level, chunkBox, 10, 16, 18, 40, 16, 18, thick, thick, false);
        inv.tfascension$generateBox(level, chunkBox, 10, 16, 46, 40, 16, 46, thick, thick, false);
        inv.tfascension$generateBox(level, chunkBox, 10, 16, 18, 10, 16, 46, thick, thick, false);
        inv.tfascension$generateBox(level, chunkBox, 40, 16, 18, 40, 16, 46, thick, thick, false);
        inv.tfascension$generateBox(level, chunkBox, 10, 21, 18, 40, 21, 18, pinkRune, pinkRune, false);
        inv.tfascension$generateBox(level, chunkBox, 10, 21, 46, 40, 21, 46, pinkRune, pinkRune, false);
        inv.tfascension$generateBox(level, chunkBox, 10, 21, 18, 10, 21, 46, pinkRune, pinkRune, false);
        inv.tfascension$generateBox(level, chunkBox, 40, 21, 18, 40, 21, 46, pinkRune, pinkRune, false);

        inv.tfascension$generateBox(level, chunkBox, 10, 28, 18, 40, 29, 46, slate, slate, false);
        inv.tfascension$generateBox(level, chunkBox, 11, 27, 19, 15, 27, 45, slate, slate, false);
        inv.tfascension$generateBox(level, chunkBox, 35, 27, 19, 39, 27, 45, slate, slate, false);

        for (int z : new int[]{21, 27, 33, 39, 45}) {
            inv.tfascension$generateBox(level, chunkBox, 11, 26, z, 15, 26, z, thick, thick, false);
            inv.tfascension$generateBox(level, chunkBox, 35, 26, z, 39, 26, z, thick, thick, false);
            inv.tfascension$generateBox(level, chunkBox, 16, 27, z, 34, 27, z, thick, thick, false);
            for (int x : new int[]{11, 39}) {
                inv.tfascension$placeBlock(level, chiseled, x, 16, z, chunkBox);
                inv.tfascension$generateBox(level, chunkBox, x, 17, z, x, 25, z, pillar, pillar, false);
            }
        }
        int[][] chandeliers = {{25, 21}, {25, 45}, {18, 27}, {32, 27}, {18, 39}, {32, 39}};
        for (int[] c : chandeliers) {
            inv.tfascension$placeBlock(level, chain, c[0], 26, c[1], chunkBox);
            inv.tfascension$placeBlock(level, chain, c[0], 25, c[1], chunkBox);
            inv.tfascension$placeBlock(level, lamp, c[0], 24, c[1], chunkBox);
        }

        int[][] columns = {{14, 30, 15}, {36, 30, 35}, {14, 39, 15}, {36, 39, 35}};
        for (int[] col : columns) {
            inv.tfascension$placeBlock(level, chiseled, col[0], 16, col[1], chunkBox);
            inv.tfascension$generateBox(level, chunkBox, col[0], 17, col[1], col[0], 25, col[1], pillar, pillar, false);
            inv.tfascension$placeBlock(level, thick, col[0], 26, col[1], chunkBox);
            inv.tfascension$placeBlock(level, lamp, col[2], 20, col[1], chunkBox);
        }

        inv.tfascension$generateBox(level, chunkBox, 21, 15, 47, 29, 24, 47, thick, thick, false);
        inv.tfascension$generateBox(level, chunkBox, 22, 16, 46, 28, 22, 46, lava, lava, false);
        inv.tfascension$generateBox(level, chunkBox, 22, 16, 45, 28, 22, 45, barsEW, barsEW, false);
        inv.tfascension$generateBox(level, chunkBox, 21, 16, 45, 21, 23, 45, pinkRune, pinkRune, false);
        inv.tfascension$generateBox(level, chunkBox, 29, 16, 45, 29, 23, 45, pinkRune, pinkRune, false);
        inv.tfascension$generateBox(level, chunkBox, 21, 23, 45, 29, 23, 45, slate, slate, false);
        inv.tfascension$placeBlock(level, lamp, 21, 24, 45, chunkBox);
        inv.tfascension$placeBlock(level, lamp, 29, 24, 45, chunkBox);

        inv.tfascension$generateBox(level, chunkBox, 9, 15, 31, 9, 23, 35, thick, thick, false);
        inv.tfascension$generateBox(level, chunkBox, 10, 17, 32, 10, 22, 34, lava, lava, false);
        inv.tfascension$generateBox(level, chunkBox, 11, 17, 32, 11, 22, 34, barsNS, barsNS, false);
        inv.tfascension$generateBox(level, chunkBox, 41, 15, 31, 41, 23, 35, thick, thick, false);
        inv.tfascension$generateBox(level, chunkBox, 40, 17, 32, 40, 22, 34, lava, lava, false);
        inv.tfascension$generateBox(level, chunkBox, 39, 17, 32, 39, 22, 34, barsNS, barsNS, false);

        inv.tfascension$generateBox(level, chunkBox, 12, 15, 32, 13, 15, 34, water, water, false);
        inv.tfascension$generateBox(level, chunkBox, 37, 15, 32, 38, 15, 34, water, water, false);
        for (int[] trench : new int[][]{{12, 27, 29}, {38, 27, 29}, {12, 40, 43}, {38, 40, 43}}) {
            inv.tfascension$generateBox(level, chunkBox, trench[0], 14, trench[1], trench[0], 14, trench[2], lava, lava, false);
            inv.tfascension$generateBox(level, chunkBox, trench[0], 15, trench[1], trench[0], 15, trench[2], barsFlat, barsFlat, false);
        }

        inv.tfascension$generateBox(level, chunkBox, stairX - 3, 25, 10, stairX + 3, 30, 10, brick, brick, false);
        inv.tfascension$generateBox(level, chunkBox, stairX - 3, 15, 11, stairX - 3, 30, 18, brick, brick, false);
        inv.tfascension$generateBox(level, chunkBox, stairX + 3, 15, 11, stairX + 3, 30, 18, brick, brick, false);
        inv.tfascension$generateBox(level, chunkBox, stairX - 3, 30, 16, stairX + 3, 30, 18, brick, brick, false);

        for (int z = 11; z <= 25; z++) {
            int sy = 41 - z;
            int headTop = (z <= 15) ? 30 : (z <= 17 ? 29 : (z == 18 ? 27 : 25));
            inv.tfascension$generateBox(level, chunkBox, stairX - 2, 15, z, stairX + 2, sy - 1, z, brick, brick, false);
            inv.tfascension$generateBox(level, chunkBox, stairX - 2, sy, z, stairX + 2, sy, z, stairDown, stairDown, false);
            inv.tfascension$generateBox(level, chunkBox, stairX - 2, sy + 1, z, stairX + 2, headTop, z, air, air, false);

            if (z <= 18) {
                int stripeY = Math.min(29, sy + 2);
                inv.tfascension$placeBlock(level, pinkRune, stairX - 3, stripeY, z, chunkBox);
                inv.tfascension$placeBlock(level, pinkRune, stairX + 3, stripeY, z, chunkBox);
                if (z == 13 || z == 16) {
                    inv.tfascension$placeBlock(level, lamp, stairX - 3, Math.min(29, sy + 3), z, chunkBox);
                    inv.tfascension$placeBlock(level, lamp, stairX + 3, Math.min(29, sy + 3), z, chunkBox);
                }
            } else {
                inv.tfascension$generateBox(level, chunkBox, stairX - 3, 16, z, stairX - 3, sy, z, slate, slate, false);
                inv.tfascension$generateBox(level, chunkBox, stairX + 3, 16, z, stairX + 3, sy, z, slate, slate, false);
                inv.tfascension$placeBlock(level, wallPost, stairX - 3, sy + 1, z, chunkBox);
                inv.tfascension$placeBlock(level, wallPost, stairX + 3, sy + 1, z, chunkBox);
            }
        }

        inv.tfascension$generateBox(level, chunkBox, stairX - 3, 16, 18, stairX - 3, 28, 18, pillar, pillar, false);
        inv.tfascension$generateBox(level, chunkBox, stairX + 3, 16, 18, stairX + 3, 28, 18, pillar, pillar, false);
        inv.tfascension$generateBox(level, chunkBox, stairX - 3, 28, 18, stairX + 3, 28, 18, pinkRune, pinkRune, false);
        inv.tfascension$placeBlock(level, lamp, stairX - 3, 25, 19, chunkBox);
        inv.tfascension$placeBlock(level, lamp, stairX + 3, 25, 19, chunkBox);
        inv.tfascension$placeBlock(level, chiseled, stairX - 3, 16, 25, chunkBox);
        inv.tfascension$placeBlock(level, wallPost, stairX - 3, 17, 25, chunkBox);
        inv.tfascension$placeBlock(level, lamp, stairX - 3, 18, 25, chunkBox);
        inv.tfascension$placeBlock(level, chiseled, stairX + 3, 16, 25, chunkBox);
        inv.tfascension$placeBlock(level, wallPost, stairX + 3, 17, 25, chunkBox);
        inv.tfascension$placeBlock(level, lamp, stairX + 3, 18, 25, chunkBox);

        inv.tfascension$placeBlock(level, Blocks.RAW_IRON_BLOCK.defaultBlockState(), 14, 16, 26, chunkBox);
        inv.tfascension$placeBlock(level, Blocks.BARREL.defaultBlockState(), 13, 16, 26, chunkBox);
        inv.tfascension$placeBlock(level, Blocks.SMITHING_TABLE.defaultBlockState(), 14, 16, 32, chunkBox);
        inv.tfascension$placeBlock(level, Blocks.WATER_CAULDRON.defaultBlockState()
                .setValue(LayeredCauldronBlock.LEVEL, 3), 14, 16, 36, chunkBox);
        inv.tfascension$placeBlock(level, Blocks.RAW_GOLD_BLOCK.defaultBlockState(), 36, 16, 26, chunkBox);
        inv.tfascension$placeBlock(level, Blocks.BARREL.defaultBlockState(), 37, 16, 26, chunkBox);
        inv.tfascension$placeBlock(level, Blocks.ANVIL.defaultBlockState(), 36, 16, 32, chunkBox);
        inv.tfascension$placeBlock(level, Blocks.WATER_CAULDRON.defaultBlockState()
                .setValue(LayeredCauldronBlock.LEVEL, 3), 36, 16, 36, chunkBox);
        int openFrontX = stairX == 35 ? 14 : 36;
        for (int[] br : new int[][]{{14, 43}, {36, 43}, {openFrontX, 21}}) {
            inv.tfascension$placeBlock(level, chiseled, br[0], 16, br[1], chunkBox);
            inv.tfascension$placeBlock(level, brazier, br[0], 17, br[1], chunkBox);
        }
        inv.tfascension$placeBlock(level, chiseled, openFrontX, 16, 23, chunkBox);
        inv.tfascension$placeBlock(level, moth, openFrontX, 17, 23, chunkBox);
        inv.tfascension$placeBlock(level, Blocks.BARREL.defaultBlockState(), openFrontX == 14 ? 12 : 38, 16, 21, chunkBox);
        inv.tfascension$placeBlock(level, Blocks.BARREL.defaultBlockState(), openFrontX == 14 ? 12 : 38, 16, 22, chunkBox);

        place(forge, level, chunkBox, random, "forge", 25, 15, 33);
        for (int[] ch : new int[][]{{24, 32}, {26, 32}, {24, 34}, {26, 34}}) {
            inv.tfascension$generateBox(level, chunkBox, ch[0], 24, ch[1], ch[0], 27, ch[1], chain, chain, false);
        }
        pruneInvalidPropsInBox(level, forge.getBoundingBox(), chunkBox);
    }

    public static void decorateBridge(StructurePiece piece, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) piece;
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BoundingBox bounds = piece.getBoundingBox();
        int length = piece.getOrientation().getAxis() == Direction.Axis.Z ? bounds.getXSpan() : bounds.getZSpan();
        for (int x : new int[]{0, length - 1}) {
            for (int z : new int[]{1, 5}) {
                inv.tfascension$placeBlock(level, lamp, x, 5, z, chunkBox);
            }
        }
        if (length >= 6) {
            int mid = length / 2;
            int hash = Math.floorMod(bounds.minX() * 13 + bounds.minZ() * 29, 3);
            if (hash == 0) {
                spawnCourtier(inv, level, chunkBox, random, mid, 2, 3);
            } else {
                spawnSentinel(inv, level, chunkBox, random, mid, 2, 3, hash == 1 ? RuneColor.BLUE : RuneColor.YELLOW);
            }
            if (length >= 16) {
                spawnWisp(inv, level, chunkBox, random, mid, 4, 3);
                spawnFieldweaver(inv, level, chunkBox, random, Math.max(3, length / 4), 2, 3, RuneColor.BLUE);
            }
        }
        pruneInvalidPropsInBox(level, piece.getBoundingBox(), chunkBox);
    }

    public static void decorateDungeonSteps(StructurePiece piece, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        DungeonBuilder.decorateDungeonSteps(piece, level, chunkBox, random);
    }

    public static void decorateMural(StructurePiece piece, WorldGenLevel level, BoundingBox chunkBox) {
        StructurePieceInvoker inv = (StructurePieceInvoker) piece;
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        int width = Math.max(piece.getBoundingBox().getXSpan(), piece.getBoundingBox().getZSpan());
        for (int side : new int[]{0, width - 1}) {
            for (int y = 2; y < piece.getBoundingBox().getYSpan(); y += 8) {
                inv.tfascension$placeBlock(level, lamp, 1, y, side, chunkBox);
            }
        }
    }

    public static void decorateDamagedTower(StructurePiece piece, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        TowerBuilder.damagedTower(piece, level, chunkBox, random);
    }

    public static void stairTower(FinalCastleStairTowerComponent tower, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) tower;
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState wallPost = ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true);
        BlockState lantern = Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false);

        for (int y = 4; y <= 48; y++) {
            BlockState piece = (y % 6 == 0) ? lamp : chain;
            placeIfAir(inv, level, chunkBox, 4, y, 4, piece);
        }
        placeCornerColumn(inv, level, chunkBox, 1, 17, 3, wallPost, lantern);
        placeCornerColumn(inv, level, chunkBox, 2, 38, 5, wallPost, lantern);

        spawnSentinel(inv, level, chunkBox, random, 5, 1, 5, RuneColor.YELLOW);
        spawnCourtierOnStairLanding(inv, level, chunkBox, random, 9);
        spawnWisp(inv, level, chunkBox, random, 3, 12, 5);
        spawnSentinel(inv, level, chunkBox, random, 2, 18, 2, RuneColor.YELLOW);
        spawnCourtierOnStairLanding(inv, level, chunkBox, random, 23);
        spawnWisp(inv, level, chunkBox, random, 5, 26, 3);
        spawnFieldweaverOnStairLanding(inv, level, chunkBox, random, 32, RuneColor.VIOLET);
        spawnSentinel(inv, level, chunkBox, random, 2, 39, 2, RuneColor.VIOLET);
        spawnWisp(inv, level, chunkBox, random, 5, 37, 5);
        pruneInvalidPropsInBox(level, tower.getBoundingBox(), chunkBox);
    }

    public static void mazeTower(FinalCastleMazeTower13Component tower, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        TowerBuilder.mazeTower(tower, level, chunkBox, random);
    }

    public static void entranceTower(FinalCastleMazeTower13Component tower, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        TowerBuilder.entranceTower(tower, level, chunkBox, random);
    }

    public static void conicalAttic(FinalCastleRoof13ConicalComponent roof, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        TowerBuilder.conicalAttic(roof, level, chunkBox, random);
    }

    public static void peakedAttic(FinalCastleRoof13PeakedComponent roof, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        TowerBuilder.peakedAttic(roof, level, chunkBox, random);
    }

    public static void crenellatedRoof(FinalCastleRoof13CrenellatedComponent roof, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        TowerBuilder.crenellatedRoof(roof, level, chunkBox, random);
    }


    static Direction localToWorld(StructurePieceInvoker inv, Direction localDir) {
        BlockPos origin = inv.tfascension$worldPos(0, 0, 0).immutable();
        BlockPos stepped = inv.tfascension$worldPos(localDir.getStepX(), 0, localDir.getStepZ()).immutable();
        int dx = stepped.getX() - origin.getX();
        int dz = stepped.getZ() - origin.getZ();
        if (dx > 0) return Direction.EAST;
        if (dx < 0) return Direction.WEST;
        if (dz > 0) return Direction.SOUTH;
        return Direction.NORTH;
    }

    static boolean isCastleDoor(BlockState state) {
        return state.is(TFBlocks.YELLOW_CASTLE_DOOR.get())
                || state.is(TFBlocks.BLUE_CASTLE_DOOR.get())
                || state.is(TFBlocks.PINK_CASTLE_DOOR.get())
                || state.is(TFBlocks.VIOLET_CASTLE_DOOR.get());
    }

    static boolean isDoorOrField(BlockState state) {
        return isCastleDoor(state)
                || state.is(TFBlocks.VIOLET_FORCE_FIELD.get())
                || state.is(TFBlocks.PINK_FORCE_FIELD.get())
                || state.is(TFBlocks.BLUE_FORCE_FIELD.get())
                || state.is(TFBlocks.GREEN_FORCE_FIELD.get())
                || state.is(TFBlocks.ORANGE_FORCE_FIELD.get())
                || state.is(ModBlocks.RUNE_BARRIER.get())
                || state.is(ModBlocks.DISSOLVED_FIELD.get());
    }

    static boolean isAdjacentToDoorOrField(WorldGenLevel level, BlockPos pos) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (isDoorOrField(level.getBlockState(pos.relative(dir)))) {
                return true;
            }
        }
        return false;
    }

    static boolean isValidWallBacking(WorldGenLevel level, BlockPos backPos, Direction faceTowardProp) {
        BlockState state = level.getBlockState(backPos);
        if (state.isAir() || isDoorOrField(state)) {
            return false;
        }
        Block block = state.getBlock();
        if (block instanceof StairBlock || block instanceof SlabBlock || block instanceof WallBlock
                || block instanceof IronBarsBlock || state.is(ModBlocks.RUNE_LATTICE_GLASS.get())) {
            return false;
        }
        return state.isFaceSturdy(level, backPos, faceTowardProp);
    }

    static boolean isNearDoor(WorldGenLevel level, BlockPos pos, int radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -2; dy <= 2; dy++) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (isDoorOrField(level.getBlockState(cursor))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    static boolean isNearDoorOrStairs(WorldGenLevel level, BlockPos pos, int radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (isDoorOrField(state) || state.getBlock() instanceof StairBlock) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    static boolean hasFloorAndAir(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, int lx, int floorY, int lz) {
        BlockPos floorPos = inv.tfascension$worldPos(lx, floorY, lz).immutable();
        BlockState floorState = level.getBlockState(floorPos);
        return chunkBox.isInside(floorPos)
                && !(floorState.getBlock() instanceof StairBlock)
                && floorState.isFaceSturdy(level, floorPos, Direction.UP)
                && level.getBlockState(floorPos.above()).isAir();
    }

    static boolean placeIfAir(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, int lx, int ly, int lz, BlockState state) {
        BlockPos pos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (chunkBox.isInside(pos) && level.getBlockState(pos).isAir()) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            return true;
        }
        return false;
    }

    static boolean placeIfFloorAndAir(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                      int lx, int floorY, int lz, BlockState state) {
        if (hasFloorAndAir(inv, level, chunkBox, lx, floorY, lz)) {
            BlockPos pos = inv.tfascension$worldPos(lx, floorY + 1, lz).immutable();
            if (!isNearDoor(level, pos, 1)) {
                level.setBlock(pos, state, Block.UPDATE_CLIENTS);
                return true;
            }
        }
        return false;
    }

    static boolean placeStair(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                              int lx, int ly, int lz, BlockState stairTemplate, Direction localFacing) {
        BlockPos pos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (chunkBox.isInside(pos) && level.getBlockState(pos).isAir()) {
            Direction worldFacing = localToWorld(inv, localFacing);
            level.setBlock(pos, stairTemplate.setValue(StairBlock.FACING, worldFacing), Block.UPDATE_CLIENTS);
            return true;
        }
        return false;
    }

    static boolean placeSafeBookshelfColumn(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                            int lx, int floorY, int lz, int height, BlockState shelf) {
        BlockPos floorPos = inv.tfascension$worldPos(lx, floorY, lz).immutable();
        BlockPos base = floorPos.above();
        if (!chunkBox.isInside(base) || !level.getBlockState(floorPos).isFaceSturdy(level, floorPos, Direction.UP)) {
            return false;
        }
        if (isNearDoorOrStairs(level, base, 2)) {
            return false;
        }
        for (int dy = 0; dy < height; dy++) {
            BlockPos p = base.above(dy);
            if (!chunkBox.isInside(p) || !level.getBlockState(p).isAir() || isNearDoor(level, p, 2)) {
                return false;
            }
        }
        for (int dy = 0; dy < height; dy++) {
            level.setBlock(base.above(dy), shelf, Block.UPDATE_CLIENTS);
        }
        return true;
    }

    static boolean placeStatue(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                               int lx, int floorY, int lz, Block statueBlock, Direction localFacing, StatueRune rune) {
        BlockPos floorPos = inv.tfascension$worldPos(lx, floorY, lz).immutable();
        BlockPos pos = floorPos.above();
        if (!chunkBox.isInside(pos)) {
            return false;
        }
        BlockState floorState = level.getBlockState(floorPos);
        if (floorState.getBlock() instanceof StairBlock || !floorState.isFaceSturdy(level, floorPos, Direction.UP)) {
            return false;
        }
        if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) {
            return false;
        }
        if (isNearDoorOrStairs(level, pos, 2)) {
            return false;
        }
        Direction worldFacing = localToWorld(inv, localFacing);
        if (!level.getBlockState(pos.relative(worldFacing)).isAir()) {
            return false;
        }
        BlockState state = statueBlock.defaultBlockState()
                .setValue(CastleStatueBlock.FACING, worldFacing)
                .setValue(CastleStatueBlock.RUNE, rune);
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        return true;
    }

    static boolean placeWallStatue(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                   int lx, int ly, int lz, Block statueBlock, Direction localFacing, StatueRune rune) {
        return placeWallStatue(inv, level, chunkBox, lx, ly, lz, statueBlock, localFacing, rune, false);
    }

    static boolean placeWallStatue(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                   int lx, int ly, int lz, Block statueBlock, Direction localFacing, StatueRune rune,
                                   boolean allowCrossChunkWall) {
        BlockPos pos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        BlockPos above = pos.above();
        if (!chunkBox.isInside(pos) || !chunkBox.isInside(above)) {
            return false;
        }
        if (!level.getBlockState(pos).isAir() || !level.getBlockState(above).isAir()) {
            return false;
        }
        Direction worldFacing = localToWorld(inv, localFacing);
        BlockPos backPos = pos.relative(worldFacing.getOpposite());
        BlockPos frontPos = pos.relative(worldFacing);
        if (chunkBox.isInside(backPos)) {
            if (!isValidWallBacking(level, backPos, worldFacing) || !isValidWallBacking(level, backPos.above(), worldFacing)) {
                return false;
            }
        } else if (!allowCrossChunkWall) {
            return false;
        }
        if (!level.getBlockState(frontPos).isAir() || !level.getBlockState(frontPos.above()).isAir()) {
            return false;
        }
        if (isNearDoor(level, pos, 1) || isNearDoor(level, backPos, 1)) {
            return false;
        }
        BlockState state = statueBlock.defaultBlockState()
                .setValue(CastleStatueBlock.FACING, worldFacing)
                .setValue(CastleStatueBlock.RUNE, rune);
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        return true;
    }

    static boolean placeTapestry(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                 int lx, int lowerY, int lz, Block tapestryBlock, Direction localFacing) {
        return placeTapestry(inv, level, chunkBox, lx, lowerY, lz, tapestryBlock, localFacing, false);
    }

    static boolean placeTapestry(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                 int lx, int lowerY, int lz, Block tapestryBlock, Direction localFacing,
                                 boolean allowCrossChunkWall) {
        BlockPos low = inv.tfascension$worldPos(lx, lowerY, lz).immutable();
        BlockPos high = low.above();
        if (!chunkBox.isInside(low) || !chunkBox.isInside(high)) {
            return false;
        }
        if (!level.getBlockState(low).isAir() || !level.getBlockState(high).isAir()) {
            return false;
        }
        Direction worldFacing = localToWorld(inv, localFacing);
        Direction opp = worldFacing.getOpposite();
        BlockPos backLow = low.relative(opp);
        if (chunkBox.isInside(backLow)) {
            if (!isValidWallBacking(level, backLow, worldFacing)
                    || !isValidWallBacking(level, high.relative(opp), worldFacing)) {
                return false;
            }
        } else if (!allowCrossChunkWall) {
            return false;
        }
        if (!level.getBlockState(low.relative(worldFacing)).isAir()
                || !level.getBlockState(high.relative(worldFacing)).isAir()) {
            return false;
        }
        if (isNearDoor(level, low, 1) || isNearDoor(level, low.relative(opp), 1)) {
            return false;
        }
        BlockState base = tapestryBlock.defaultBlockState().setValue(CastleTapestryBlock.FACING, worldFacing);
        level.setBlock(low, base.setValue(CastleTapestryBlock.HALF, DoubleBlockHalf.LOWER), Block.UPDATE_CLIENTS);
        level.setBlock(high, base.setValue(CastleTapestryBlock.HALF, DoubleBlockHalf.UPPER), Block.UPDATE_CLIENTS);
        return true;
    }

    static boolean placeSconce(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                               int lx, int ly, int lz, Direction localFacing) {
        return placeSconce(inv, level, chunkBox, lx, ly, lz, localFacing, false);
    }

    static boolean placeSconce(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                               int lx, int ly, int lz, Direction localFacing, boolean allowCrossChunkWall) {
        BlockPos pos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (!chunkBox.isInside(pos) || !level.getBlockState(pos).isAir()) {
            return false;
        }
        Direction worldFacing = localToWorld(inv, localFacing);
        BlockPos backPos = pos.relative(worldFacing.getOpposite());
        if (chunkBox.isInside(backPos)) {
            if (!isValidWallBacking(level, backPos, worldFacing)) {
                return false;
            }
        } else if (!allowCrossChunkWall) {
            return false;
        }
        if (!level.getBlockState(pos.relative(worldFacing)).isAir()) {
            return false;
        }
        if (isNearDoor(level, pos, 1) || isNearDoor(level, backPos, 1)) {
            return false;
        }
        level.setBlock(pos, ModBlocks.GLOAM_SCONCE.get().defaultBlockState()
                .setValue(GloamSconceBlock.FACING, worldFacing), Block.UPDATE_CLIENTS);
        return true;
    }

    static boolean placeWeaponRack(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                   RandomSource random, int lx, int ly, int lz, Direction localFacing) {
        return placeWeaponRack(inv, level, chunkBox, random, lx, ly, lz, localFacing, false);
    }

    static boolean placeWeaponRack(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                   RandomSource random, int lx, int ly, int lz, Direction localFacing,
                                   boolean allowCrossChunkWall) {
        BlockPos pos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (!chunkBox.isInside(pos) || !level.getBlockState(pos).isAir()) {
            return false;
        }
        Direction worldFacing = localToWorld(inv, localFacing);
        BlockPos backPos = pos.relative(worldFacing.getOpposite());
        if (chunkBox.isInside(backPos)) {
            if (!isValidWallBacking(level, backPos, worldFacing)) {
                return false;
            }
        } else if (!allowCrossChunkWall) {
            return false;
        }
        if (!level.getBlockState(pos.relative(worldFacing)).isAir()) {
            return false;
        }
        if (isNearDoorOrStairs(level, pos, 2) || isNearDoor(level, backPos, 1)) {
            return false;
        }
        BlockState state = ModBlocks.CASTLE_WEAPON_RACK.get().defaultBlockState()
                .setValue(CastleWeaponRackBlock.FACING, worldFacing);
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof CastleWeaponRackBlockEntity rack) {
            if (random.nextFloat() < .35f) {
                rack.setItem(0, rollRackWeapon(random));
                if (random.nextFloat() < .3f) {
                    rack.setItem(1, rollRackWeapon(random));
                }
            }
        }
        return true;
    }

    private static ItemStack rollRackWeapon(RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < 22) return new ItemStack(TFItems.IRONWOOD_SWORD.get());
        if (roll < 36) return new ItemStack(TFItems.IRONWOOD_AXE.get());
        if (roll < 52) return new ItemStack(TFItems.STEELEAF_SWORD.get());
        if (roll < 64) return new ItemStack(TFItems.STEELEAF_AXE.get());
        if (roll < 78) return new ItemStack(TFItems.KNIGHTMETAL_SWORD.get());
        if (roll < 86) return new ItemStack(TFItems.KNIGHTMETAL_AXE.get());
        if (roll < 92) return new ItemStack(TFItems.TRIPLE_BOW.get());
        if (roll < 96) return new ItemStack(TFItems.FIERY_SWORD.get());
        if (roll < 99) return new ItemStack(ModItems.BELL_HAMMER.get());
        return new ItemStack(ModItems.ECLIPSE_BLADE.get());
    }

    static boolean placeLadder(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                               int lx, int ly, int lz, Direction localFacing) {
        BlockPos pos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (!chunkBox.isInside(pos) || !level.getBlockState(pos).isAir()) {
            return false;
        }
        Direction worldFacing = localToWorld(inv, localFacing);
        BlockPos backPos = pos.relative(worldFacing.getOpposite());
        if (!chunkBox.isInside(backPos)) {
            return false;
        }
        if (!isValidWallBacking(level, backPos, worldFacing)) {
            return false;
        }
        level.setBlock(pos, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, worldFacing), Block.UPDATE_CLIENTS);
        return true;
    }

    public static void pruneInvalidPropsInBox(WorldGenLevel level, BoundingBox pieceBox, BoundingBox chunkBox) {
        int minX = Math.max(pieceBox.minX() - 1, chunkBox.minX() - 1);
        int maxX = Math.min(pieceBox.maxX() + 1, chunkBox.maxX() + 1);
        int minY = Math.max(pieceBox.minY() - 1, chunkBox.minY());
        int maxY = Math.min(pieceBox.maxY() + 1, chunkBox.maxY());
        int minZ = Math.max(pieceBox.minZ() - 1, chunkBox.minZ() - 1);
        int maxZ = Math.min(pieceBox.maxZ() + 1, chunkBox.maxZ() + 1);
        if (minX > maxX || minY > maxY || minZ > maxZ) {
            return;
        }
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    cursor.set(x, y, z);
                    if (!level.ensureCanWrite(cursor)) {
                        continue;
                    }
                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir()) {
                        continue;
                    }
                    Block b = state.getBlock();
                    if (b instanceof GloamSconceBlock) {
                        Direction facing = state.getValue(GloamSconceBlock.FACING);
                        BlockPos back = cursor.relative(facing.getOpposite());
                        boolean badBacking = isBackingFinalized(level, chunkBox, back)
                                && !isValidWallBacking(level, back, facing);
                        if (badBacking || isAdjacentToDoorOrField(level, cursor)) {
                            level.setBlock(cursor, air, Block.UPDATE_CLIENTS);
                        }
                    } else if (b instanceof CastleTapestryBlock) {
                        Direction facing = state.getValue(CastleTapestryBlock.FACING);
                        BlockPos back = cursor.relative(facing.getOpposite());
                        boolean badBacking = isBackingFinalized(level, chunkBox, back)
                                && !isValidWallBacking(level, back, facing);
                        if (badBacking || isAdjacentToDoorOrField(level, cursor)) {
                            DoubleBlockHalf half = state.getValue(CastleTapestryBlock.HALF);
                            BlockPos other = half == DoubleBlockHalf.LOWER ? cursor.above() : cursor.below();
                            level.setBlock(cursor, air, Block.UPDATE_CLIENTS);
                            if (level.ensureCanWrite(other) && level.getBlockState(other).getBlock() instanceof CastleTapestryBlock) {
                                level.setBlock(other, air, Block.UPDATE_CLIENTS);
                            }
                        }
                    } else if (b instanceof CastleStatueBlock statue) {
                        Direction facing = state.getValue(CastleStatueBlock.FACING);
                        if (statue.statueType().wallMounted) {
                            BlockPos back = cursor.relative(facing.getOpposite());
                            boolean badBacking = isBackingFinalized(level, chunkBox, back)
                                    && (!isValidWallBacking(level, back, facing)
                                    || !isValidWallBacking(level, back.above(), facing));
                            if (badBacking || isAdjacentToDoorOrField(level, cursor)) {
                                level.setBlock(cursor, air, Block.UPDATE_CLIENTS);
                            }
                        } else {
                            BlockPos below = cursor.below();
                            if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                                    || !level.getBlockState(cursor.relative(facing)).isAir()
                                    || isAdjacentToDoorOrField(level, cursor)) {
                                level.setBlock(cursor, air, Block.UPDATE_CLIENTS);
                            }
                        }
                    } else if (b instanceof CastleWeaponRackBlock) {
                        Direction facing = state.getValue(CastleWeaponRackBlock.FACING);
                        BlockPos back = cursor.relative(facing.getOpposite());
                        boolean badBacking = isBackingFinalized(level, chunkBox, back)
                                && !isValidWallBacking(level, back, facing);
                        if (badBacking || isAdjacentToDoorOrField(level, cursor)) {
                            level.setBlock(cursor, air, Block.UPDATE_CLIENTS);
                        }
                    } else if (b instanceof SoulCageBlock) {
                        boolean hanging = state.getValue(SoulCageBlock.HANGING);
                        BlockPos support = hanging ? cursor.above() : cursor.below();
                        if (level.getBlockState(support).isAir() || isAdjacentToDoorOrField(level, cursor)) {
                            level.setBlock(cursor, air, Block.UPDATE_CLIENTS);
                        }
                    } else if (state.is(ModBlocks.CASTLE_URN.get())
                            || state.is(ModBlocks.GLOAM_CANDELABRA.get())
                            || state.is(ModBlocks.EMBER_BRAZIER.get())
                            || state.is(ModBlocks.MOTH_LANTERN.get())
                            || state.is(ModBlocks.GLOAM_BOOKSHELF.get())) {
                        BlockPos below = cursor.below();
                        if (level.getBlockState(below).isAir() || isAdjacentToDoorOrField(level, cursor)) {
                            level.setBlock(cursor, air, Block.UPDATE_CLIENTS);
                        }
                    } else if (b instanceof CastleBannerBlock || b instanceof CastleDecorBlock || b instanceof LayeredPileBlock
                            || b instanceof CastleRugBlock || b instanceof DisplayCaseBlock || state.is(ModBlocks.SUPPLY_CRATE.get())) {
                        if (!state.canSurvive(level, cursor) || isAdjacentToDoorOrField(level, cursor)) {
                            level.setBlock(cursor, air, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
    }

    private static boolean isBackingFinalized(WorldGenLevel level, BoundingBox chunkBox, BlockPos back) {
        if (chunkBox.isInside(back)) {
            return true;
        }
        int cx = back.getX() >> 4;
        int cz = back.getZ() >> 4;
        return level.hasChunk(cx, cz)
                && level.getChunk(cx, cz).getPersistedStatus().isOrAfter(ChunkStatus.FEATURES);
    }

    static boolean placeChronicleLectern(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                         int lx, int ly, int lz, Direction localFacing, int page) {
        BlockPos pos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (!chunkBox.isInside(pos) || !level.getBlockState(pos).isAir()) {
            return false;
        }
        Direction worldFacing = localToWorld(inv, localFacing);
        BlockState state = ModBlocks.CHRONICLE_LECTERN.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, worldFacing)
                .setValue(ChronicleLecternBlock.PAGE, page);
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        return true;
    }

    static boolean placeReliquary(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                  int lx, int floorY, int lz, Direction localFacing, SealedReliquaryBlock.Seal seal) {
        if (!hasFloorAndAir(inv, level, chunkBox, lx, floorY, lz)) {
            return false;
        }
        BlockPos pos = inv.tfascension$worldPos(lx, floorY + 1, lz).immutable();
        if (isNearDoorOrStairs(level, pos, 1)) {
            return false;
        }
        Direction worldFacing = localToWorld(inv, localFacing);
        level.setBlock(pos, ModBlocks.SEALED_RELIQUARY.get().defaultBlockState()
                .setValue(SealedReliquaryBlock.FACING, worldFacing)
                .setValue(SealedReliquaryBlock.SEAL, seal), Block.UPDATE_CLIENTS);
        return true;
    }

    static boolean replaceFloorIfCastleBrick(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                             int lx, int fy, int lz, BlockState replacement) {
        BlockPos pos = inv.tfascension$worldPos(lx, fy, lz).immutable();
        if (!chunkBox.isInside(pos)) {
            return false;
        }
        BlockState existing = level.getBlockState(pos);
        if (existing.is(TFBlocks.CASTLE_BRICK.get()) || existing.is(TFBlocks.THICK_CASTLE_BRICK.get())
                || existing.is(TFBlocks.WORN_CASTLE_BRICK.get()) || existing.is(TFBlocks.CRACKED_CASTLE_BRICK.get())
                || existing.is(TFBlocks.MOSSY_CASTLE_BRICK.get())) {
            level.setBlock(pos, replacement, Block.UPDATE_CLIENTS);
            return true;
        }
        return false;
    }

    static boolean replaceFloorIfDeadrock(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                          int lx, int fy, int lz, BlockState replacement) {
        BlockPos pos = inv.tfascension$worldPos(lx, fy, lz).immutable();
        if (!chunkBox.isInside(pos)) {
            return false;
        }
        BlockState existing = level.getBlockState(pos);
        if (existing.is(TFBlocks.DEADROCK.get()) || existing.is(TFBlocks.CRACKED_DEADROCK.get())
                || existing.is(TFBlocks.WEATHERED_DEADROCK.get())) {
            level.setBlock(pos, replacement, Block.UPDATE_CLIENTS);
            return true;
        }
        return false;
    }

    static boolean replaceWallWindow(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                     int lx, int ly, int lz, BlockState glass) {
        BlockPos pos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (!chunkBox.isInside(pos)) {
            return false;
        }
        BlockState existing = level.getBlockState(pos);
        if (existing.is(TFBlocks.CASTLE_BRICK.get()) || existing.is(TFBlocks.THICK_CASTLE_BRICK.get())) {
            level.setBlock(pos, glass, Block.UPDATE_CLIENTS);
            return true;
        }
        return false;
    }

    static boolean placeCornerColumn(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                     int lx, int floorY, int lz, BlockState base, BlockState top) {
        BlockPos floorPos = inv.tfascension$worldPos(lx, floorY, lz).immutable();
        BlockPos pos = floorPos.above();
        if (chunkBox.isInside(pos)
                && !(level.getBlockState(floorPos).getBlock() instanceof StairBlock)
                && level.getBlockState(floorPos).isFaceSturdy(level, floorPos, Direction.UP)
                && level.getBlockState(pos).isAir()
                && level.getBlockState(pos.above()).isAir()
                && !isNearDoorOrStairs(level, pos, 1)) {
            level.setBlock(pos, base, Block.UPDATE_CLIENTS);
            level.setBlock(pos.above(), top, Block.UPDATE_CLIENTS);
            return true;
        }
        return false;
    }

    static boolean placeTallColumn(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                   int lx, int floorY, int lz, BlockState b1, BlockState b2, BlockState b3) {
        BlockPos floorPos = inv.tfascension$worldPos(lx, floorY, lz).immutable();
        BlockPos pos = floorPos.above();
        if (chunkBox.isInside(pos)
                && !(level.getBlockState(floorPos).getBlock() instanceof StairBlock)
                && level.getBlockState(floorPos).isFaceSturdy(level, floorPos, Direction.UP)
                && level.getBlockState(pos).isAir()
                && level.getBlockState(pos.above()).isAir()
                && level.getBlockState(pos.above(2)).isAir()
                && !isNearDoorOrStairs(level, pos, 2)) {
            level.setBlock(pos, b1, Block.UPDATE_CLIENTS);
            level.setBlock(pos.above(), b2, Block.UPDATE_CLIENTS);
            level.setBlock(pos.above(2), b3, Block.UPDATE_CLIENTS);
            return true;
        }
        return false;
    }

    static void hangChandelier(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                               int lx, int lz, int topY, int hubY) {
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState chiseled = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState hangingLantern = Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        for (int y = topY; y > hubY; y--) {
            placeIfAir(inv, level, chunkBox, lx, y, lz, chain);
        }
        if (placeIfAir(inv, level, chunkBox, lx, hubY, lz, chiseled)) {
            placeIfAir(inv, level, chunkBox, lx - 1, hubY, lz, lamp);
            placeIfAir(inv, level, chunkBox, lx + 1, hubY, lz, lamp);
            placeIfAir(inv, level, chunkBox, lx, hubY, lz - 1, lamp);
            placeIfAir(inv, level, chunkBox, lx, hubY, lz + 1, lamp);
            placeIfAir(inv, level, chunkBox, lx, hubY - 1, lz, hangingLantern);
        }
    }

    static boolean placeLootChest(StructurePiece piece, StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                  RandomSource random, int lx, int floorY, int lz, Direction localFacing) {
        return placeLootChest(piece, inv, level, chunkBox, random, lx, floorY, lz, localFacing, KEEP_LOOT);
    }

    static boolean placeLootChest(StructurePiece piece, StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                  RandomSource random, int lx, int floorY, int lz, Direction localFacing, ResourceKey<LootTable> lootTable) {
        BlockPos chestPos = inv.tfascension$worldPos(lx, floorY + 1, lz).immutable();
        if (!chunkBox.isInside(chestPos) || !level.getBlockState(chestPos).isAir()
                || !level.getBlockState(chestPos.below()).isFaceSturdy(level, chestPos.below(), Direction.UP)) {
            return false;
        }
        if (isNearDoorOrStairs(level, chestPos, 1)) {
            return false;
        }
        Direction worldFacing = localToWorld(inv, localFacing);
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, worldFacing);
        level.setBlock(chestPos, chest, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity cbe) {
            cbe.setLootTable(lootTable, random.nextLong());
        }
        return true;
    }

    private static boolean isFlatLanding(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, int lx, int ly, int lz) {
        BlockPos spawnPos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        BlockState below = level.getBlockState(spawnPos.below());
        return chunkBox.isInside(spawnPos)
                && !(below.getBlock() instanceof StairBlock)
                && below.isFaceSturdy(level, spawnPos.below(), Direction.UP)
                && level.getBlockState(spawnPos).isAir()
                && level.getBlockState(spawnPos.above()).isAir()
                && level.getBlockState(spawnPos.above(2)).isAir();
    }

    private static void spawnCourtierOnStairLanding(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                                    RandomSource random, int landingSlabY) {
        for (int[] c : new int[][]{{2, 2}, {6, 2}, {6, 6}, {2, 6}}) {
            if (isFlatLanding(inv, level, chunkBox, c[0], landingSlabY + 1, c[1])) {
                spawnCourtier(inv, level, chunkBox, random, c[0], landingSlabY + 1, c[1]);
                return;
            }
        }
    }

    private static void spawnFieldweaverOnStairLanding(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                                       RandomSource random, int landingSlabY, RuneColor color) {
        for (int[] c : new int[][]{{2, 2}, {6, 2}, {6, 6}, {2, 6}}) {
            if (isFlatLanding(inv, level, chunkBox, c[0], landingSlabY + 1, c[1])) {
                spawnFieldweaver(inv, level, chunkBox, random, c[0], landingSlabY + 1, c[1], color);
                return;
            }
        }
    }

    static boolean spawnSentinel(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
                                 int lx, int ly, int lz, RuneColor color) {
        BlockPos spawnPos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (chunkBox.isInside(spawnPos) && level.getBlockState(spawnPos).isAir()
                && level.getBlockState(spawnPos.above()).isAir()
                && level.getBlockState(spawnPos.above(2)).isAir()
                && level.getBlockState(spawnPos.below()).isFaceSturdy(level, spawnPos.below(), Direction.UP)) {
            RuneSentinel guard = ModEntities.RUNE_SENTINEL.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (guard != null) {
                guard.setRuneColor(color);
                guard.setPersistenceRequired();
                guard.snapTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, random.nextFloat() * 360f, 0f);
                level.addFreshEntity(guard);
                return true;
            }
        }
        return false;
    }

    static boolean spawnFieldweaver(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
                                    int lx, int ly, int lz, RuneColor color) {
        BlockPos spawnPos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (chunkBox.isInside(spawnPos) && level.getBlockState(spawnPos).isAir()
                && level.getBlockState(spawnPos.above()).isAir()
                && level.getBlockState(spawnPos.above(2)).isAir()
                && level.getBlockState(spawnPos.below()).isFaceSturdy(level, spawnPos.below(), Direction.UP)) {
            Fieldweaver weaver = ModEntities.FIELDWEAVER.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (weaver != null) {
                weaver.setRuneColor(color);
                weaver.setPersistenceRequired();
                weaver.snapTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, random.nextFloat() * 360f, 0f);
                level.addFreshEntity(weaver);
                return true;
            }
        }
        return false;
    }

    static boolean spawnCourtier(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
                                 int lx, int ly, int lz) {
        BlockPos spawnPos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (chunkBox.isInside(spawnPos) && level.getBlockState(spawnPos).isAir()
                && level.getBlockState(spawnPos.above()).isAir()
                && level.getBlockState(spawnPos.above(2)).isAir()
                && level.getBlockState(spawnPos.below()).isFaceSturdy(level, spawnPos.below(), Direction.UP)) {
            HollowCourtier courtier = ModEntities.HOLLOW_COURTIER.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (courtier != null) {
                courtier.setPersistenceRequired();
                courtier.snapTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, random.nextFloat() * 360f, 0f);
                level.addFreshEntity(courtier);
                return true;
            }
        }
        return false;
    }

    static boolean spawnWisp(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
                             int lx, int ly, int lz) {
        BlockPos spawnPos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (chunkBox.isInside(spawnPos) && level.getBlockState(spawnPos).isAir()) {
            GloamWisp wisp = ModEntities.GLOAM_WISP.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (wisp != null) {
                wisp.setPersistenceRequired();
                wisp.snapTo(spawnPos.getX() + 0.5, spawnPos.getY() + 0.2, spawnPos.getZ() + 0.5, random.nextFloat() * 360f, 0f);
                level.addFreshEntity(wisp);
                return true;
            }
        }
        return false;
    }

    static boolean spawnChainWarden(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
                                    int lx, int ly, int lz) {
        BlockPos spawnPos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (chunkBox.isInside(spawnPos) && level.getBlockState(spawnPos).isAir()
                && level.getBlockState(spawnPos.above()).isAir()
                && level.getBlockState(spawnPos.above(2)).isAir()
                && level.getBlockState(spawnPos.below()).isFaceSturdy(level, spawnPos.below(), Direction.UP)) {
            ChainWarden warden = ModEntities.CHAIN_WARDEN.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (warden != null) {
                warden.setPersistenceRequired();
                warden.snapTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, random.nextFloat() * 360f, 0f);
                level.addFreshEntity(warden);
                return true;
            }
        }
        return false;
    }

    static boolean spawnGloomCrawler(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
                                     int lx, int ly, int lz) {
        BlockPos spawnPos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (chunkBox.isInside(spawnPos) && level.getBlockState(spawnPos).isAir()
                && level.getBlockState(spawnPos.below()).isFaceSturdy(level, spawnPos.below(), Direction.UP)) {
            GloomCrawler crawler = ModEntities.GLOOM_CRAWLER.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (crawler != null) {
                crawler.setPersistenceRequired();
                crawler.snapTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, random.nextFloat() * 360f, 0f);
                level.addFreshEntity(crawler);
                return true;
            }
        }
        return false;
    }

    static boolean spawnShackledWraith(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
                                       int lx, int ly, int lz) {
        BlockPos spawnPos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (chunkBox.isInside(spawnPos) && level.getBlockState(spawnPos).isAir()
                && level.getBlockState(spawnPos.above()).isAir()) {
            ShackledWraith wraith = ModEntities.SHACKLED_WRAITH.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (wraith != null) {
                wraith.setPersistenceRequired();
                wraith.snapTo(spawnPos.getX() + 0.5, spawnPos.getY() + 0.3, spawnPos.getZ() + 0.5, random.nextFloat() * 360f, 0f);
                level.addFreshEntity(wraith);
                return true;
            }
        }
        return false;
    }

    public static void place(StructurePiece piece, WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
                             String name, int cx, int y, int cz) {
        StructureTemplate template = level.getLevel().getServer().getStructureManager()
                .get(TFAscension.id("final_castle/" + name)).orElse(null);
        if (template == null) {
            TFAscension.LOGGER.error("Missing castle template {}", name);
            return;
        }
        Vec3i size = template.getSize();
        BlockPos pivot = new BlockPos(size.getX() / 2, 0, size.getZ() / 2);
        BlockPos origin = ((StructurePieceInvoker) piece).tfascension$worldPos(cx, y, cz).immutable().subtract(pivot);
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(piece.getRotation())
                .setMirror(Mirror.NONE)
                .setRotationPivot(pivot)
                .setBoundingBox(chunkBox)
                .setFinalizeEntities(false)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        template.placeInWorld(level, origin, origin, settings, random, Block.UPDATE_CLIENTS);
    }

    private CastlePlacer() {}
}
