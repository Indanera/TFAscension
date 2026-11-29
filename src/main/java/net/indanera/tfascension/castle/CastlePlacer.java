package net.indanera.tfascension.castle;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.ChronicleLecternBlock;
import net.indanera.tfascension.entity.Fieldweaver;
import net.indanera.tfascension.entity.GloamWisp;
import net.indanera.tfascension.entity.HollowCourtier;
import net.indanera.tfascension.entity.RuneColor;
import net.indanera.tfascension.entity.RuneSentinel;
import net.indanera.tfascension.mixin.StructurePieceInvoker;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootTable;
import twilightforest.init.TFBlocks;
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
    private static final ResourceKey<LootTable> KEEP_LOOT = ResourceKey.create(Registries.LOOT_TABLE,
            TFAscension.id("chests/final_castle/keep"));

    public static void keep(StructurePiece keep, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) keep;
        BlockState slate = ModBlocks.GLOAM_BRICKS.get().defaultBlockState();
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        BlockState blueRune = TFBlocks.BLUE_CASTLE_RUNE_BRICK.get().defaultBlockState();
        BlockState wallPost = ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true);
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();

        inv.tfascension$generateBox(level, chunkBox, 27, 0, 23, 47, 0, 25, slate, slate, false);
        inv.tfascension$generateBox(level, chunkBox, 29, 0, 14, 31, 0, 34, slate, slate, false);
        inv.tfascension$generateBox(level, chunkBox, 17, 0, 25, 19, 0, 34, slate, slate, false);
        for (int x = 28; x <= 46; x += 3) {
            inv.tfascension$placeBlock(level, chiseled, x, 0, 24, chunkBox);
        }
        for (int z : new int[]{21, 27}) {
            inv.tfascension$placeBlock(level, wallPost, 45, 1, z, chunkBox);
            inv.tfascension$placeBlock(level, wallPost, 45, 2, z, chunkBox);
            inv.tfascension$placeBlock(level, lamp, 45, 3, z, chunkBox);
        }
        place(keep, level, chunkBox, random, "keep_hall", 30, 1, 30);
        place(keep, level, chunkBox, random, "keep_anchor", 42, 1, 30);
        place(keep, level, chunkBox, random, "keep_armory", 30, 1, 18);
        place(keep, level, chunkBox, random, "keep_barracks", 18, 1, 30);
        place(keep, level, chunkBox, random, "keep_watch_desk", 6, 1, 24);
        place(keep, level, chunkBox, random, "keep_shield_rack", 18, 1, 6);
        place(keep, level, chunkBox, random, "keep_scribe", 30, 1, 6);
        place(keep, level, chunkBox, random, "keep_supplies", 30, 1, 42);
        place(keep, level, chunkBox, random, "keep_brazier_shrine", 6, 1, 18);
        place(keep, level, chunkBox, random, "keep_chime_nook", 6, 1, 30);
        place(keep, level, chunkBox, random, "keep_reliquary", 18, 1, 42);
        place(keep, level, chunkBox, random, "keep_observatory", 42, 1, 18);
        for (int[] p : new int[][]{{1, 11}, {1, 35}, {46, 11}, {46, 35}, {11, 1}, {35, 1}, {11, 46}, {35, 46}}) {
            placeIfFloorAndAir(inv, level, chunkBox, p[0], 0, p[1], brazier);
        }

        inv.tfascension$generateBox(level, chunkBox, 7, 20, 23, 32, 20, 25, slate, slate, false);
        inv.tfascension$generateBox(level, chunkBox, 17, 20, 14, 19, 20, 34, slate, slate, false);
        inv.tfascension$generateBox(level, chunkBox, 29, 20, 14, 31, 20, 34, slate, slate, false);
        for (int x = 9; x <= 30; x += 3) {
            inv.tfascension$placeBlock(level, chiseled, x, 20, 24, chunkBox);
        }
        place(keep, level, chunkBox, random, "keep_library", 18, 21, 18);
        place(keep, level, chunkBox, random, "keep_council", 18, 21, 30);
        place(keep, level, chunkBox, random, "keep_watch", 30, 21, 18);
        place(keep, level, chunkBox, random, "keep_gallery", 30, 21, 30);
        place(keep, level, chunkBox, random, "keep_alcove", 6, 21, 24);
        place(keep, level, chunkBox, random, "keep_observatory", 18, 21, 6);
        place(keep, level, chunkBox, random, "keep_brazier_shrine", 30, 21, 6);
        place(keep, level, chunkBox, random, "keep_chime_nook", 18, 21, 42);
        place(keep, level, chunkBox, random, "keep_reliquary", 30, 21, 42);
        place(keep, level, chunkBox, random, "keep_scribe", 6, 21, 16);
        place(keep, level, chunkBox, random, "keep_shield_rack", 6, 21, 32);
        place(keep, level, chunkBox, random, "keep_watch_desk", 42, 21, 6);
        place(keep, level, chunkBox, random, "keep_supplies", 42, 21, 42);
        for (int[] c : new int[][]{{2, 2}, {2, 45}, {45, 2}, {45, 45}}) {
            placeCornerColumn(inv, level, chunkBox, c[0], 20, c[1], chiseled, brazier);
        }

        inv.tfascension$generateBox(level, chunkBox, 1, 30, 23, 11, 30, 25, slate, slate, false);
        for (int x = 2; x <= 10; x += 2) {
            inv.tfascension$placeBlock(level, blueRune, x, 30, 24, chunkBox);
        }
        place(keep, level, chunkBox, random, "keep_blue_gate", 6, 31, 24);
        place(keep, level, chunkBox, random, "keep_brazier_shrine", 18, 31, 6);
        place(keep, level, chunkBox, random, "keep_observatory", 30, 31, 6);
        place(keep, level, chunkBox, random, "keep_reliquary", 42, 31, 6);
        place(keep, level, chunkBox, random, "keep_chime_nook", 18, 31, 42);
        place(keep, level, chunkBox, random, "keep_alcove", 30, 31, 42);
        place(keep, level, chunkBox, random, "keep_brazier_shrine", 42, 31, 42);
        place(keep, level, chunkBox, random, "keep_watch_desk", 6, 31, 10);
        place(keep, level, chunkBox, random, "keep_scribe", 6, 31, 38);
        for (int z : new int[]{12, 36}) {
            for (int x : new int[]{18, 30}) {
                inv.tfascension$placeBlock(level, lamp, x, 32, z, chunkBox);
            }
        }
        for (int[] ch : new int[][]{{18, 18}, {30, 18}, {18, 30}, {30, 30}}) {
            hangChandelier(inv, level, chunkBox, ch[0], ch[1], 39, 34);
        }

        for (int[] pyre : new int[][]{{6, 6}, {42, 6}, {6, 42}, {42, 42}}) {
            if (hasFloorAndAir(inv, level, chunkBox, pyre[0], 40, pyre[1])) {
                inv.tfascension$placeBlock(level, chiseled, pyre[0], 41, pyre[1], chunkBox);
                inv.tfascension$placeBlock(level, brazier, pyre[0], 42, pyre[1], chunkBox);
                for (int[] off : new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
                    placeCornerColumn(inv, level, chunkBox, pyre[0] + off[0], 40, pyre[1] + off[1], wallPost, lamp);
                }
            }
        }
        for (int[] walk : new int[][]{{24, 6}, {24, 42}, {6, 24}, {42, 24}}) {
            placeCornerColumn(inv, level, chunkBox, walk[0], 40, walk[1], chiseled, lamp);
        }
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
    }

    public static void dungeonRoom(StructurePiece room, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) room;
        if (!roomBuilt(inv, level, chunkBox)) {
            return;
        }
        BlockPos centre = room.getBoundingBox().getCenter();
        int variant = Math.floorMod(centre.getX() * 31 + centre.getZ() * 17, 5);
        String template = switch (variant) {
            case 0, 1 -> "soul_cell";
            case 2 -> "dungeon_guard";
            case 3 -> "dungeon_shrine";
            default -> "dungeon_ruin";
        };
        place(room, level, chunkBox, random, template, 15, 0, 15);

        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        BlockState wallPost = ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true);
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState moth = ModBlocks.MOTH_LANTERN.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState barrel = Blocks.BARREL.defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);

        int[][] corners = {{9, 9}, {21, 9}, {9, 21}, {21, 21}};
        for (int i = 0; i < corners.length; i++) {
            int cx = corners[i][0], cz = corners[i][1];
            if (variant == 2 && (i == 0 || i == 3)) {
                placeCornerColumn(inv, level, chunkBox, cx, -1, cz, chiseled, brazier);
            } else if (variant == 3 && i % 2 == 0) {
                placeCornerColumn(inv, level, chunkBox, cx, -1, cz, chiseled, moth);
            } else if (i % 2 == 0) {
                placeCornerColumn(inv, level, chunkBox, cx, -1, cz, wallPost, lamp);
            } else {
                placeCornerColumn(inv, level, chunkBox, cx, -1, cz, barrel, Blocks.SOUL_LANTERN.defaultBlockState());
            }
            placeIfAir(inv, level, chunkBox, cx, 5, cz, chain);
            placeIfAir(inv, level, chunkBox, cx, 4, cz, chain);
        }
    }

    public static void dungeonEntrance(StructurePiece entrance, WorldGenLevel level, StructureManager manager, BoundingBox chunkBox,
                                       RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) entrance;
        if (!roomBuilt(inv, level, chunkBox)) {
            return;
        }
        BlockState wallPost = ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true);
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        for (int z : new int[]{9, 21}) {
            inv.tfascension$placeBlock(level, wallPost, 21, 0, z, chunkBox);
            inv.tfascension$placeBlock(level, wallPost, 21, 1, z, chunkBox);
            inv.tfascension$placeBlock(level, lamp, 21, 2, z, chunkBox);
        }
        inv.tfascension$placeBlock(level, ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState(), 20, 0, 10, chunkBox);
        inv.tfascension$placeBlock(level, ModBlocks.MOTH_LANTERN.get().defaultBlockState(), 20, 1, 10, chunkBox);
        BlockPos lecternPos = inv.tfascension$worldPos(18, 0, 15).immutable();
        if (chunkBox.isInside(lecternPos) && level.getBlockState(lecternPos).isAir()) {
            Direction facing = entrance.getRotation().rotate(Direction.WEST);
            BlockState state = ModBlocks.CHRONICLE_LECTERN.get().defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing)
                    .setValue(ChronicleLecternBlock.PAGE, 4);
            level.setBlock(lecternPos, state, Block.UPDATE_CLIENTS);
        }
        if (!hasForgeRoom(entrance, level, manager)) {
            place(entrance, level, chunkBox, random, "forge_alcove", 10, 0, 15);
        }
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

    private static boolean roomBuilt(StructurePieceInvoker piece, WorldGenLevel level, BoundingBox chunkBox) {
        for (int x = 8; x <= 22; x++) {
            for (int z = 8; z <= 22; z++) {
                BlockPos floor = piece.tfascension$worldPos(x, -1, z).immutable();
                if (chunkBox.isInside(floor)) {
                    BlockState state = level.getBlockState(floor);
                    return state.is(TFBlocks.CASTLE_BRICK.get()) || state.is(TFBlocks.THICK_CASTLE_BRICK.get());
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
    }

    public static void decorateDungeonSteps(StructurePiece piece, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) piece;
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        for (int z : new int[]{2, 7, 13}) {
            inv.tfascension$placeBlock(level, lamp, 0, 14 - z, z, chunkBox);
        }
        BoundingBox bounds = piece.getBoundingBox();
        int hash = Math.floorMod(bounds.minX() * 19 + bounds.minZ() * 7 + bounds.minY(), 2);
        if (hash == 0) {
            spawnCourtier(inv, level, chunkBox, random, 2, 0, 17);
        } else {
            spawnSentinel(inv, level, chunkBox, random, 2, 0, 17, RuneColor.PINK);
        }
        spawnWisp(inv, level, chunkBox, random, 2, 10, 7);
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
        StructurePieceInvoker inv = (StructurePieceInvoker) piece;
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        BlockState moth = ModBlocks.MOTH_LANTERN.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState barrel = Blocks.BARREL.defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        boolean placedChest = false;
        boolean spawnedWisp = false;

        for (int y = 0; y < piece.getBoundingBox().getYSpan() - 2; y += 8) {
            int floorIdx = y / 8;
            placeCornerColumn(inv, level, chunkBox, 1, y, 1, chiseled, floorIdx % 2 == 0 ? moth : brazier);
            placeCornerColumn(inv, level, chunkBox, 11, y, 1, barrel, Blocks.SOUL_LANTERN.defaultBlockState());
            placeIfFloorAndAir(inv, level, chunkBox, 11, y, 11, Blocks.SOUL_LANTERN.defaultBlockState());
            if (!placedChest && floorIdx >= 1 && placeLootChest(piece, inv, level, chunkBox, random, 2, y, 10, Direction.EAST)) {
                placedChest = true;
            } else {
                placeIfFloorAndAir(inv, level, chunkBox, 1, y, 11, barrel);
            }
            if (!spawnedWisp && floorIdx >= 1 && spawnWisp(inv, level, chunkBox, random, 6, y + 2, 6)) {
                spawnedWisp = true;
            }
            BlockPos ceil = inv.tfascension$worldPos(6, y + 8, 6);
            if (chunkBox.isInside(ceil) && !level.getBlockState(ceil).isAir()) {
                placeIfAir(inv, level, chunkBox, 6, y + 7, 6, chain);
                placeIfAir(inv, level, chunkBox, 6, y + 6, 6, chain);
            }
        }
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
    }

    public static void mazeTower(FinalCastleMazeTower13Component tower, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) tower;
        int height = tower.getBoundingBox().getYSpan() - 1;
        BlockState wallPost = ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true);
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState lantern = Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false);
        BlockState hangingLantern = Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState shelf = Blocks.BOOKSHELF.defaultBlockState();
        BlockState barrel = Blocks.BARREL.defaultBlockState();
        BlockState moth = ModBlocks.MOTH_LANTERN.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState echoBell = ModBlocks.ECHO_BELL.get().defaultBlockState();
        BlockState starAtlas = ModBlocks.STAR_ATLAS.get().defaultBlockState();
        BlockState sentry = ModBlocks.SENTRY_FLOORBOARD.get().defaultBlockState();

        RuneColor color = tower.color != null && tower.color.is(TFBlocks.YELLOW_CASTLE_RUNE_BRICK.get())
                ? RuneColor.YELLOW : RuneColor.BLUE;
        BlockState runeBrick = color == RuneColor.YELLOW
                ? TFBlocks.YELLOW_CASTLE_RUNE_BRICK.get().defaultBlockState()
                : TFBlocks.BLUE_CASTLE_RUNE_BRICK.get().defaultBlockState();
        BlockState bannerBlock = color == RuneColor.YELLOW
                ? Blocks.YELLOW_WALL_BANNER.defaultBlockState()
                : Blocks.BLUE_WALL_BANNER.defaultBlockState();

        int seed = Math.floorMod(tower.getBoundingBox().minX() * 17 + tower.getBoundingBox().minZ() * 31, 10);

        for (int fy = 0; fy <= height - 6; fy += 8) {
            int floorIdx = fy / 8;
            int theme = (seed + floorIdx) % 5;

            placeCornerColumn(inv, level, chunkBox, 1, fy, 1, wallPost, lamp);
            placeCornerColumn(inv, level, chunkBox, 11, fy, 11, wallPost, lamp);

            switch (theme) {
                case 0 -> {
                    placeCornerColumn(inv, level, chunkBox, 11, fy, 1, barrel, lantern);
                    placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 1, Blocks.ANVIL.defaultBlockState());
                    placeIfFloorAndAir(inv, level, chunkBox, 11, fy, 2, Blocks.SMITHING_TABLE.defaultBlockState());
                    placeIfFloorAndAir(inv, level, chunkBox, 2, fy, 1, barrel);
                    placeIfFloorAndAir(inv, level, chunkBox, 2, fy, 2, sentry);
                    placeLootChest(tower, inv, level, chunkBox, random, 1, fy, 11, Direction.EAST);
                    placeIfAir(inv, level, chunkBox, 1, fy + 3, 2, bannerBlock.setValue(WallBannerBlock.FACING, Direction.EAST));
                    placeIfAir(inv, level, chunkBox, 11, fy + 3, 10, bannerBlock.setValue(WallBannerBlock.FACING, Direction.WEST));
                    spawnSentinel(inv, level, chunkBox, random, 2, fy + 1, 10, color);
                }
                case 1 -> {
                    placeTallColumn(inv, level, chunkBox, 11, fy, 1, shelf, shelf, lamp);
                    placeCornerColumn(inv, level, chunkBox, 10, fy, 1, shelf, shelf);
                    placeCornerColumn(inv, level, chunkBox, 1, fy, 11, chiseled, moth);
                    placeIfFloorAndAir(inv, level, chunkBox, 2, fy, 11, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
                    placeIfFloorAndAir(inv, level, chunkBox, 1, fy, 10, Blocks.LECTERN.defaultBlockState());
                    placeLootChest(tower, inv, level, chunkBox, random, 11, fy, 2, Direction.WEST);
                    spawnWisp(inv, level, chunkBox, random, 10, fy + 2, 2);
                }
                case 2 -> {
                    placeCornerColumn(inv, level, chunkBox, 11, fy, 1, chiseled, brazier);
                    placeCornerColumn(inv, level, chunkBox, 1, fy, 11, runeBrick, lantern);
                    placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 1, Blocks.IRON_BARS.defaultBlockState());
                    placeIfFloorAndAir(inv, level, chunkBox, 11, fy, 2, Blocks.IRON_BARS.defaultBlockState());
                    placeIfFloorAndAir(inv, level, chunkBox, 2, fy, 11, barrel);
                    placeLootChest(tower, inv, level, chunkBox, random, 1, fy, 10, Direction.EAST);
                    spawnFieldweaver(inv, level, chunkBox, random, 10, fy + 1, 2, color);
                }
                case 3 -> {
                    placeCornerColumn(inv, level, chunkBox, 11, fy, 1, chiseled, echoBell);
                    placeCornerColumn(inv, level, chunkBox, 1, fy, 11, chiseled, moth);
                    placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 2, sentry);
                    placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 11, barrel);
                    placeIfFloorAndAir(inv, level, chunkBox, 11, fy, 10, barrel);
                    placeLootChest(tower, inv, level, chunkBox, random, 2, fy, 1, Direction.SOUTH);
                    spawnCourtier(inv, level, chunkBox, random, 2, fy + 1, 10);
                }
                default -> {
                    placeCornerColumn(inv, level, chunkBox, 1, fy, 11, chiseled, floorIdx >= 1 ? starAtlas : moth);
                    placeTallColumn(inv, level, chunkBox, 11, fy, 1, shelf, shelf, lamp);
                    placeIfFloorAndAir(inv, level, chunkBox, 2, fy, 11, Blocks.PURPLE_CARPET.defaultBlockState());
                    placeIfFloorAndAir(inv, level, chunkBox, 1, fy, 10, Blocks.PURPLE_CARPET.defaultBlockState());
                    placeLootChest(tower, inv, level, chunkBox, random, 10, fy, 1, Direction.SOUTH);
                    if (floorIdx % 2 == 0) {
                        spawnWisp(inv, level, chunkBox, random, 2, fy + 2, 2);
                    } else {
                        spawnSentinel(inv, level, chunkBox, random, 10, fy + 1, 2, color);
                    }
                }
            }

            for (int[] c : new int[][]{{2, 2}, {10, 10}}) {
                BlockPos ceiling = inv.tfascension$worldPos(c[0], fy + 8, c[1]);
                if (chunkBox.isInside(ceiling) && !level.getBlockState(ceiling).isAir()
                        && level.getBlockState(ceiling.below()).isAir() && level.getBlockState(ceiling.below(2)).isAir()) {
                    inv.tfascension$placeBlock(level, chain, c[0], fy + 7, c[1], chunkBox);
                    inv.tfascension$placeBlock(level, hangingLantern, c[0], fy + 6, c[1], chunkBox);
                }
            }

            if (fy + 8 >= height - 1) {
                BlockPos topCeil = inv.tfascension$worldPos(6, fy + 8, 6);
                if (chunkBox.isInside(topCeil) && !level.getBlockState(topCeil).isAir()) {
                    placeIfAir(inv, level, chunkBox, 6, fy + 7, 6, chain);
                    placeIfAir(inv, level, chunkBox, 6, fy + 6, 6, lamp);
                }
            }
        }
    }

    public static void entranceTower(FinalCastleMazeTower13Component tower, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) tower;
        int height = tower.getBoundingBox().getYSpan() - 1;
        BlockState wallPost = ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true);
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        BlockState yellowRune = TFBlocks.YELLOW_CASTLE_RUNE_BRICK.get().defaultBlockState();
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState lantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false);
        BlockState hangingLantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState barrel = Blocks.BARREL.defaultBlockState();
        BlockState moth = ModBlocks.MOTH_LANTERN.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState sentry = ModBlocks.SENTRY_FLOORBOARD.get().defaultBlockState();
        BlockState banner = Blocks.YELLOW_WALL_BANNER.defaultBlockState();

        for (int fy = 0; fy <= height - 6; fy += 8) {
            int floorIdx = fy / 8;
            placeCornerColumn(inv, level, chunkBox, 1, fy, 1, wallPost, lamp);
            placeCornerColumn(inv, level, chunkBox, 11, fy, 11, wallPost, lamp);
            placeCornerColumn(inv, level, chunkBox, 11, fy, 1, barrel, lantern);
            placeCornerColumn(inv, level, chunkBox, 1, fy, 11, yellowRune, floorIdx % 2 == 0 ? moth : brazier);

            placeIfFloorAndAir(inv, level, chunkBox, 2, fy, 1, barrel);
            placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 1, floorIdx == 0 ? Blocks.CARTOGRAPHY_TABLE.defaultBlockState() : Blocks.SMITHING_TABLE.defaultBlockState());
            placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 11, barrel);
            if (floorIdx == 0) {
                placeIfFloorAndAir(inv, level, chunkBox, 2, fy, 2, sentry);
            }
            placeIfAir(inv, level, chunkBox, 1, fy + 3, 2, banner.setValue(WallBannerBlock.FACING, Direction.EAST));
            placeIfAir(inv, level, chunkBox, 11, fy + 3, 10, banner.setValue(WallBannerBlock.FACING, Direction.WEST));

            if (floorIdx % 2 == 0) {
                placeLootChest(tower, inv, level, chunkBox, random, 2, fy, 11, Direction.NORTH);
            } else {
                placeCornerColumn(inv, level, chunkBox, 2, fy, 11, chiseled, lantern);
            }

            for (int[] c : new int[][]{{2, 10}, {10, 2}}) {
                BlockPos ceiling = inv.tfascension$worldPos(c[0], fy + 8, c[1]);
                if (chunkBox.isInside(ceiling) && !level.getBlockState(ceiling).isAir()
                        && level.getBlockState(ceiling.below()).isAir() && level.getBlockState(ceiling.below(2)).isAir()) {
                    inv.tfascension$placeBlock(level, chain, c[0], fy + 7, c[1], chunkBox);
                    inv.tfascension$placeBlock(level, hangingLantern, c[0], fy + 6, c[1], chunkBox);
                }
            }

            if (floorIdx % 2 == 1) {
                spawnSentinel(inv, level, chunkBox, random, 2, fy + 1, 2, RuneColor.YELLOW);
            } else if (floorIdx > 0) {
                spawnCourtier(inv, level, chunkBox, random, 10, fy + 1, 2);
            }
        }
    }

    public static void conicalAttic(FinalCastleRoof13ConicalComponent roof, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) roof;
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        BlockState wallPost = ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true);
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState shelf = Blocks.BOOKSHELF.defaultBlockState();
        BlockState barrel = Blocks.BARREL.defaultBlockState();
        BlockState starAtlas = ModBlocks.STAR_ATLAS.get().defaultBlockState();
        BlockState echoBell = ModBlocks.ECHO_BELL.get().defaultBlockState();
        BlockState ember = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState moth = ModBlocks.MOTH_LANTERN.get().defaultBlockState();
        BlockState sentry = ModBlocks.SENTRY_FLOORBOARD.get().defaultBlockState();

        int maxScan = Math.min(roof.getBoundingBox().getYSpan() - 2, 16);
        int topAir = -1;
        for (int y = maxScan; y >= 6; y--) {
            BlockPos p = inv.tfascension$worldPos(8, y, 8);
            if (chunkBox.isInside(p) && level.getBlockState(p).isAir()) {
                topAir = y;
                break;
            }
        }
        if (topAir >= 6) {
            hangChandelier(inv, level, chunkBox, 8, 8, topAir, 5);
        }

        for (int[] c : new int[][]{{3, 3}, {13, 3}, {3, 13}, {13, 13}}) {
            placeIfFloorAndAir(inv, level, chunkBox, c[0], 0, c[1], lamp);
        }

        int seed = Math.floorMod(roof.getBoundingBox().minX() * 23 + roof.getBoundingBox().minZ() * 19, 4);
        switch (seed) {
            case 0 -> {
                if (!placeCornerColumn(inv, level, chunkBox, 8, 0, 8, chiseled, starAtlas)) {
                    placeCornerColumn(inv, level, chunkBox, 6, 0, 6, chiseled, starAtlas);
                }
                for (int[] s : new int[][]{{4, 4}, {12, 4}, {4, 12}, {12, 12}}) {
                    placeTallColumn(inv, level, chunkBox, s[0], 0, s[1], shelf, shelf, lamp);
                }
                placeIfFloorAndAir(inv, level, chunkBox, 4, 0, 8, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
                placeCornerColumn(inv, level, chunkBox, 12, 0, 8, chiseled, moth);
                placeLootChest(roof, inv, level, chunkBox, random, 8, 0, 12, Direction.NORTH);
                spawnWisp(inv, level, chunkBox, random, 8, 3, 6);
            }
            case 1 -> {
                placeCornerColumn(inv, level, chunkBox, 5, 0, 5, chiseled, echoBell);
                placeCornerColumn(inv, level, chunkBox, 11, 0, 11, chiseled, echoBell);
                placeCornerColumn(inv, level, chunkBox, 11, 0, 5, chiseled, moth);
                placeIfFloorAndAir(inv, level, chunkBox, 8, 0, 6, sentry);
                for (int[] p : new int[][]{{4, 4}, {12, 4}, {4, 12}, {12, 12}}) {
                    placeCornerColumn(inv, level, chunkBox, p[0], 0, p[1], wallPost, lamp);
                }
                placeIfFloorAndAir(inv, level, chunkBox, 4, 0, 11, barrel);
                placeLootChest(roof, inv, level, chunkBox, random, 5, 0, 12, Direction.NORTH);
                spawnFieldweaver(inv, level, chunkBox, random, 8, 1, 10, RuneColor.BLUE);
            }
            case 2 -> {
                if (!placeCornerColumn(inv, level, chunkBox, 8, 0, 8, chiseled, ember)) {
                    placeCornerColumn(inv, level, chunkBox, 10, 0, 8, chiseled, ember);
                }
                for (int[] p : new int[][]{{4, 4}, {12, 4}, {4, 12}, {12, 12}}) {
                    placeCornerColumn(inv, level, chunkBox, p[0], 0, p[1], chiseled, lamp);
                }
                placeIfFloorAndAir(inv, level, chunkBox, 4, 0, 8, Blocks.ANVIL.defaultBlockState());
                placeIfFloorAndAir(inv, level, chunkBox, 4, 0, 9, Blocks.SMITHING_TABLE.defaultBlockState());
                placeLootChest(roof, inv, level, chunkBox, random, 12, 0, 8, Direction.WEST);
                spawnSentinel(inv, level, chunkBox, random, 8, 1, 5, RuneColor.BLUE);
            }
            default -> {
                placeTallColumn(inv, level, chunkBox, 4, 0, 4, shelf, shelf, lamp);
                placeIfFloorAndAir(inv, level, chunkBox, 4, 0, 5, Blocks.LECTERN.defaultBlockState());
                placeCornerColumn(inv, level, chunkBox, 12, 0, 4, chiseled, moth);
                placeCornerColumn(inv, level, chunkBox, 4, 0, 12, chiseled, ember);
                placeIfFloorAndAir(inv, level, chunkBox, 11, 0, 12, barrel);
                placeIfFloorAndAir(inv, level, chunkBox, 12, 0, 11, barrel);
                placeIfFloorAndAir(inv, level, chunkBox, 12, 0, 12, barrel);
                placeIfFloorAndAir(inv, level, chunkBox, 8, 0, 10, sentry);
                placeLootChest(roof, inv, level, chunkBox, random, 8, 0, 4, Direction.SOUTH);
                spawnCourtier(inv, level, chunkBox, random, 10, 1, 8);
                spawnWisp(inv, level, chunkBox, random, 6, 3, 8);
            }
        }
    }

    public static void peakedAttic(FinalCastleRoof13PeakedComponent roof, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) roof;
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState hangingLantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        BlockState shelf = Blocks.BOOKSHELF.defaultBlockState();
        BlockState barrel = Blocks.BARREL.defaultBlockState();

        for (int x : new int[]{5, 8, 11}) {
            for (int y = 7; y <= 11; y++) {
                placeIfAir(inv, level, chunkBox, x, y, 8, chain);
            }
            placeIfAir(inv, level, chunkBox, x, 6, 8, lamp);
            placeIfAir(inv, level, chunkBox, x, 5, 8, hangingLantern);
        }

        if (!placeCornerColumn(inv, level, chunkBox, 8, 0, 8, chiseled, ModBlocks.STAR_ATLAS.get().defaultBlockState())) {
            placeCornerColumn(inv, level, chunkBox, 6, 0, 8, chiseled, ModBlocks.STAR_ATLAS.get().defaultBlockState());
        }
        placeIfFloorAndAir(inv, level, chunkBox, 5, 0, 8, ModBlocks.EMBER_BRAZIER.get().defaultBlockState());
        placeIfFloorAndAir(inv, level, chunkBox, 11, 0, 8, ModBlocks.EMBER_BRAZIER.get().defaultBlockState());
        placeCornerColumn(inv, level, chunkBox, 4, 0, 6, chiseled, ModBlocks.MOTH_LANTERN.get().defaultBlockState());
        placeCornerColumn(inv, level, chunkBox, 12, 0, 10, chiseled, ModBlocks.MOTH_LANTERN.get().defaultBlockState());
        placeTallColumn(inv, level, chunkBox, 4, 0, 10, shelf, shelf, lamp);
        placeTallColumn(inv, level, chunkBox, 12, 0, 6, shelf, shelf, lamp);
        placeIfFloorAndAir(inv, level, chunkBox, 8, 0, 6, ModBlocks.SENTRY_FLOORBOARD.get().defaultBlockState());
        for (int z : new int[]{7, 8, 9}) {
            placeIfFloorAndAir(inv, level, chunkBox, 3, 0, z, barrel);
            placeIfFloorAndAir(inv, level, chunkBox, 13, 0, z, barrel);
        }
        placeLootChest(roof, inv, level, chunkBox, random, 8, 0, 11, Direction.NORTH);
        spawnSentinel(inv, level, chunkBox, random, 6, 1, 9, RuneColor.YELLOW);
    }

    public static void crenellatedRoof(FinalCastleRoof13CrenellatedComponent roof, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) roof;
        int max = roof.getBoundingBox().getXSpan() - 1;
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState barrel = Blocks.BARREL.defaultBlockState();

        for (int[] m : new int[][]{{2, 2}, {max - 2, 2}, {2, max - 2}, {max - 2, max - 2}}) {
            placeIfFloorAndAir(inv, level, chunkBox, m[0], 3, m[1], lamp);
        }

        for (int[] c : new int[][]{{4, 4}, {max - 4, 4}, {4, max - 4}, {max - 4, max - 4}}) {
            placeCornerColumn(inv, level, chunkBox, c[0], 0, c[1], chiseled, brazier);
        }

        if (max == 16) {
            placeCornerColumn(inv, level, chunkBox, 8, 0, 12, chiseled, ModBlocks.ECHO_BELL.get().defaultBlockState());
            placeCornerColumn(inv, level, chunkBox, 12, 0, 8, chiseled, ModBlocks.MOTH_LANTERN.get().defaultBlockState());
            placeIfFloorAndAir(inv, level, chunkBox, 6, 0, 4, barrel);
            placeIfFloorAndAir(inv, level, chunkBox, 10, 0, 4, barrel);
            placeLootChest(roof, inv, level, chunkBox, random, 8, 0, 4, Direction.SOUTH);
        }
    }


    private static boolean hasFloorAndAir(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, int lx, int floorY, int lz) {
        BlockPos floorPos = inv.tfascension$worldPos(lx, floorY, lz).immutable();
        return chunkBox.isInside(floorPos)
                && level.getBlockState(floorPos).isFaceSturdy(level, floorPos, Direction.UP)
                && level.getBlockState(floorPos.above()).isAir();
    }

    private static boolean placeIfAir(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, int lx, int ly, int lz, BlockState state) {
        BlockPos pos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        if (chunkBox.isInside(pos) && level.getBlockState(pos).isAir()) {
            inv.tfascension$placeBlock(level, state, lx, ly, lz, chunkBox);
            return true;
        }
        return false;
    }

    private static boolean placeIfFloorAndAir(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                              int lx, int floorY, int lz, BlockState state) {
        if (hasFloorAndAir(inv, level, chunkBox, lx, floorY, lz)) {
            inv.tfascension$placeBlock(level, state, lx, floorY + 1, lz, chunkBox);
            return true;
        }
        return false;
    }

    private static boolean placeCornerColumn(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                             int lx, int floorY, int lz, BlockState base, BlockState top) {
        BlockPos floorPos = inv.tfascension$worldPos(lx, floorY, lz).immutable();
        if (chunkBox.isInside(floorPos)
                && level.getBlockState(floorPos).isFaceSturdy(level, floorPos, Direction.UP)
                && level.getBlockState(floorPos.above()).isAir()
                && level.getBlockState(floorPos.above(2)).isAir()) {
            inv.tfascension$placeBlock(level, base, lx, floorY + 1, lz, chunkBox);
            inv.tfascension$placeBlock(level, top, lx, floorY + 2, lz, chunkBox);
            return true;
        }
        return false;
    }

    private static boolean placeTallColumn(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                           int lx, int floorY, int lz, BlockState b1, BlockState b2, BlockState b3) {
        BlockPos floorPos = inv.tfascension$worldPos(lx, floorY, lz).immutable();
        if (chunkBox.isInside(floorPos)
                && level.getBlockState(floorPos).isFaceSturdy(level, floorPos, Direction.UP)
                && level.getBlockState(floorPos.above()).isAir()
                && level.getBlockState(floorPos.above(2)).isAir()
                && level.getBlockState(floorPos.above(3)).isAir()) {
            inv.tfascension$placeBlock(level, b1, lx, floorY + 1, lz, chunkBox);
            inv.tfascension$placeBlock(level, b2, lx, floorY + 2, lz, chunkBox);
            inv.tfascension$placeBlock(level, b3, lx, floorY + 3, lz, chunkBox);
            return true;
        }
        return false;
    }

    private static void hangChandelier(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                       int lx, int lz, int topY, int hubY) {
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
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

    private static boolean placeLootChest(StructurePiece piece, StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                          RandomSource random, int lx, int floorY, int lz, Direction localFacing) {
        BlockPos chestPos = inv.tfascension$worldPos(lx, floorY + 1, lz).immutable();
        if (chunkBox.isInside(chestPos) && level.getBlockState(chestPos).isAir()
                && level.getBlockState(chestPos.below()).isFaceSturdy(level, chestPos.below(), Direction.UP)) {
            BlockState chest = Blocks.CHEST.defaultBlockState()
                    .setValue(ChestBlock.FACING, piece.getRotation().rotate(localFacing));
            level.setBlock(chestPos, chest, Block.UPDATE_CLIENTS);
            if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity cbe) {
                cbe.setLootTable(KEEP_LOOT, random.nextLong());
            }
            return true;
        }
        return false;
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

    private static boolean spawnSentinel(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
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

    private static boolean spawnFieldweaver(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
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

    private static boolean spawnCourtier(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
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

    private static boolean spawnWisp(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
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
