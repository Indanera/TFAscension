package net.indanera.tfascension.castle;

import net.indanera.tfascension.block.SealedReliquaryBlock;
import net.indanera.tfascension.block.SoulCageBlock;
import net.indanera.tfascension.block.StatueRune;
import net.indanera.tfascension.mixin.StructurePieceInvoker;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import twilightforest.init.TFBlocks;

import static net.indanera.tfascension.castle.CastlePlacer.DUNGEON_LOOT;
import static net.indanera.tfascension.castle.CastlePlacer.hasForgeRoom;
import static net.indanera.tfascension.castle.CastlePlacer.isNearDoor;
import static net.indanera.tfascension.castle.CastlePlacer.isValidWallBacking;
import static net.indanera.tfascension.castle.CastlePlacer.localToWorld;
import static net.indanera.tfascension.castle.CastlePlacer.place;
import static net.indanera.tfascension.castle.CastlePlacer.placeChronicleLectern;
import static net.indanera.tfascension.castle.CastlePlacer.placeCornerColumn;
import static net.indanera.tfascension.castle.CastlePlacer.placeIfAir;
import static net.indanera.tfascension.castle.CastlePlacer.placeIfFloorAndAir;
import static net.indanera.tfascension.castle.CastlePlacer.placeLootChest;
import static net.indanera.tfascension.castle.CastlePlacer.placeReliquary;
import static net.indanera.tfascension.castle.CastlePlacer.placeSconce;
import static net.indanera.tfascension.castle.CastlePlacer.placeStatue;
import static net.indanera.tfascension.castle.CastlePlacer.placeTapestry;
import static net.indanera.tfascension.castle.CastlePlacer.placeWallStatue;
import static net.indanera.tfascension.castle.CastlePlacer.placeWeaponRack;
import static net.indanera.tfascension.castle.CastlePlacer.replaceFloorIfCastleBrick;
import static net.indanera.tfascension.castle.CastlePlacer.replaceFloorIfDeadrock;
import static net.indanera.tfascension.castle.CastlePlacer.roomBuilt;
import static net.indanera.tfascension.castle.CastlePlacer.spawnChainWarden;
import static net.indanera.tfascension.castle.CastlePlacer.spawnGloomCrawler;
import static net.indanera.tfascension.castle.CastlePlacer.spawnShackledWraith;

final class DungeonBuilder {
    private DungeonBuilder() {}

    static void decorateDungeonSteps(StructurePiece piece, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) piece;
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState encased = TFBlocks.ENCASED_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState wallPost = ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true);
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState soulCage = ModBlocks.SOUL_CAGE.get().defaultBlockState().setValue(SoulCageBlock.HANGING, true);
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();
        BlockState floorboard = ModBlocks.SENTRY_FLOORBOARD.get().defaultBlockState();

        for (int z : new int[]{2, 6, 10, 14}) {
            int sy = 14 - z;
            for (int y = sy + 1; y <= sy + 5; y++) {
                placeIfAir(inv, level, chunkBox, 0, y, z, wallPost);
                placeIfAir(inv, level, chunkBox, 4, y, z, wallPost);
            }
            for (int x = 0; x <= 4; x++) {
                placeIfAir(inv, level, chunkBox, x, sy + 6, z, x == 2 ? encased : thick);
            }
        }

        BlockState warmLantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        for (int z : new int[]{2, 6, 10, 14}) {
            int sy = 14 - z;
            placeIfAir(inv, level, chunkBox, 2, sy + 5, z, chain);
            placeIfAir(inv, level, chunkBox, 2, sy + 4, z, (z == 6 || z == 14) ? soulCage : warmLantern);
        }

        for (int z = 15; z <= 18; z++) {
            replaceFloorIfCastleBrick(inv, level, chunkBox, 2, -1, z, z == 16 ? floorboard : encased);
        }
        placeIfFloorAndAir(inv, level, chunkBox, 0, -1, 16, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 4, -1, 16, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 0, -1, 18, urn);
        placeIfAir(inv, level, chunkBox, 2, 4, 17, chain);
        placeIfAir(inv, level, chunkBox, 2, 3, 17, warmLantern);

        BoundingBox bounds = piece.getBoundingBox();
        int hash = Math.floorMod(bounds.minX() * 19 + bounds.minZ() * 7 + bounds.minY(), 3);
        switch (hash) {
            case 0 -> {
                spawnGloomCrawler(inv, level, chunkBox, random, 2, 0, 17);
                spawnShackledWraith(inv, level, chunkBox, random, 2, 9, 7);
            }
            case 1 -> {
                spawnChainWarden(inv, level, chunkBox, random, 2, 0, 17);
                spawnGloomCrawler(inv, level, chunkBox, random, 2, 8, 8);
            }
            default -> {
                spawnShackledWraith(inv, level, chunkBox, random, 2, 1, 17);
                spawnGloomCrawler(inv, level, chunkBox, random, 2, 9, 6);
            }
        }
        CastlePlacer.pruneInvalidPropsInBox(level, piece.getBoundingBox(), chunkBox);
    }

    static void dungeonEntrance(StructurePiece entrance, WorldGenLevel level, StructureManager manager,
                                BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) entrance;
        decorateOuterDeadrockCorridors(entrance, inv, level, chunkBox, random);
        if (!roomBuilt(inv, level, chunkBox)) {
            CastlePlacer.pruneInvalidPropsInBox(level, entrance.getBoundingBox(), chunkBox);
            return;
        }
        BlockState wallPost = ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true);
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState soulCage = ModBlocks.SOUL_CAGE.get().defaultBlockState().setValue(SoulCageBlock.HANGING, true);
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();

        for (int z : new int[]{9, 21}) {
            placeIfFloorAndAir(inv, level, chunkBox, 21, -1, z, wallPost);
            placeIfAir(inv, level, chunkBox, 21, 1, z, wallPost);
            placeIfAir(inv, level, chunkBox, 21, 2, z, lamp);
        }
        placeCornerColumn(inv, level, chunkBox, 20, -1, 10, boldTile, ModBlocks.MOTH_LANTERN.get().defaultBlockState());

        placeIfFloorAndAir(inv, level, chunkBox, 21, -1, 11, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 21, -1, 19, urn);
        placePerimeterSconces(inv, level, chunkBox);
        placeWallStatue(inv, level, chunkBox, 22, 2, 11, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.WEST, StatueRune.BLUE);
        placeWallStatue(inv, level, chunkBox, 22, 2, 19, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.WEST, StatueRune.BLUE);
        for (int z : new int[]{11, 19}) {
            placeIfAir(inv, level, chunkBox, 19, 6, z, chain);
            placeIfAir(inv, level, chunkBox, 19, 5, z, soulCage);
        }
        placeStatue(inv, level, chunkBox, 20, -1, 20, ModBlocks.CHAINED_PILGRIM_STATUE.get(), Direction.WEST, StatueRune.NONE);

        placeChronicleLectern(inv, level, chunkBox, 18, 0, 15, Direction.WEST, 4);

        if (!hasForgeRoom(entrance, level, manager)) {
            place(entrance, level, chunkBox, random, "forge_alcove", 10, 0, 15);
        }
        CastlePlacer.pruneInvalidPropsInBox(level, entrance.getBoundingBox(), chunkBox);
    }

    static void dungeonExit(StructurePiece exit, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        decorateOuterDeadrockCorridors(exit, (StructurePieceInvoker) exit, level, chunkBox, random);
        CastlePlacer.pruneInvalidPropsInBox(level, exit.getBoundingBox(), chunkBox);
    }

    static void dungeonRoom(StructurePiece room, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) room;
        decorateOuterDeadrockCorridors(room, inv, level, chunkBox, random);

        if (!roomBuilt(inv, level, chunkBox)) {
            CastlePlacer.pruneInvalidPropsInBox(level, room.getBoundingBox(), chunkBox);
            return;
        }
        decorateConnectingTunnels(inv, level, chunkBox);

        BlockPos centre = room.getBoundingBox().getCenter();
        int variant = Math.floorMod(centre.getX() * 31 + centre.getZ() * 17, 8);
        switch (variant) {
            case 0, 1 -> buildPrisonerCellblock(room, inv, level, chunkBox, random);
            case 2 -> buildSealedDungeonVault(room, inv, level, chunkBox, random);
            case 3 -> buildFloodedCistern(room, inv, level, chunkBox, random);
            case 4 -> buildChainInterrogationHall(room, inv, level, chunkBox, random);
            case 5 -> buildShadowShrine(room, inv, level, chunkBox, random);
            case 6 -> buildAlchemicalCasemate(room, inv, level, chunkBox, random);
            default -> buildRootBreachedArmory(room, inv, level, chunkBox, random);
        }
        DungeonDressing.room(new Deco(room, level, chunkBox), room, inv, level, chunkBox, random, variant);
        CastlePlacer.pruneInvalidPropsInBox(level, room.getBoundingBox(), chunkBox);
    }


    private static void decorateOuterDeadrockCorridors(StructurePiece piece, StructurePieceInvoker inv,
                                                       WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState cracked = TFBlocks.CRACKED_CASTLE_BRICK.get().defaultBlockState();
        BlockState mossy = TFBlocks.MOSSY_CASTLE_BRICK.get().defaultBlockState();
        BlockState crackedDeadrock = TFBlocks.CRACKED_DEADROCK.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState soulCage = ModBlocks.SOUL_CAGE.get().defaultBlockState().setValue(SoulCageBlock.HANGING, true);
        BlockState soulLantern = Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        BlockState warmLantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();
        BlockState barrel = Blocks.BARREL.defaultBlockState();

        BlockPos center = piece.getBoundingBox().getCenter();
        int pieceHash = Math.floorMod(center.getX() * 23 + center.getZ() * 41, 12);
        boolean spawnedMob = false;
        boolean placedBonusChest = false;

        for (int lx = 0; lx <= 30; lx++) {
            for (int lz = 0; lz <= 30; lz++) {
                if (lx >= 8 && lx <= 22 && lz >= 8 && lz <= 22) {
                    continue;
                }
                BlockPos floorPos = inv.tfascension$worldPos(lx, -1, lz).immutable();
                if (!chunkBox.isInside(floorPos)) {
                    continue;
                }
                BlockState floorState = level.getBlockState(floorPos);
                boolean isDeadrockFloor = floorState.is(TFBlocks.DEADROCK.get())
                        || floorState.is(TFBlocks.CRACKED_DEADROCK.get())
                        || floorState.is(TFBlocks.WEATHERED_DEADROCK.get());
                boolean isCastleFloor = floorState.is(TFBlocks.CASTLE_BRICK.get())
                        || floorState.is(TFBlocks.THICK_CASTLE_BRICK.get());
                if (!isDeadrockFloor && !isCastleFloor) {
                    continue;
                }
                BlockPos feetPos = floorPos.above();
                if (!level.getBlockState(feetPos).isAir() || !level.getBlockState(feetPos.above()).isAir()) {
                    continue;
                }

                if (isDeadrockFloor) {
                    int pat = Math.floorMod(lx * 7 + lz * 13, 11);
                    if (lx == 3 || lx == 27 || lz == 3 || lz == 27) {
                        BlockState paver = (pat % 3 == 0) ? mossy : (pat % 5 == 0 ? boldTile : worn);
                        replaceFloorIfDeadrock(inv, level, chunkBox, lx, -1, lz, paver);
                    } else if (pat == 0 || pat == 1) {
                        replaceFloorIfDeadrock(inv, level, chunkBox, lx, -1, lz, cracked);
                    } else if (pat == 2 || pat == 3) {
                        replaceFloorIfDeadrock(inv, level, chunkBox, lx, -1, lz, crackedDeadrock);
                    } else if (pat == 4) {
                        replaceFloorIfDeadrock(inv, level, chunkBox, lx, -1, lz, mossy);
                    }
                }

                boolean insideMargin = lx >= 1 && lx <= 29 && lz >= 1 && lz <= 29;
                if (insideMargin && (lx % 5 == 2 || lz % 5 == 2)) {
                    boolean sconcePlaced = false;
                    for (Direction localDir : Direction.Plane.HORIZONTAL) {
                        if (placeSconce(inv, level, chunkBox, lx, 3, lz, localDir)) {
                            sconcePlaced = true;
                            break;
                        }
                    }
                    if (!sconcePlaced && (lx % 5 == 2 && lz % 5 == 2)) {
                        for (Direction localDir : Direction.Plane.HORIZONTAL) {
                            if (placeSconce(inv, level, chunkBox, lx, 2, lz, localDir)) {
                                break;
                            }
                        }
                    }
                }

                if (insideMargin && lx % 4 == 2 && lz % 4 == 2) {
                    boolean useWarm = ((lx / 4 + lz / 4) & 1) == 0;
                    for (int cy = 4; cy <= 7; cy++) {
                        BlockPos ceilPos = inv.tfascension$worldPos(lx, cy, lz).immutable();
                        if (!chunkBox.isInside(ceilPos)) {
                            break;
                        }
                        BlockState ceilState = level.getBlockState(ceilPos);
                        if (!ceilState.isAir() && !CastlePlacer.isDoorOrField(ceilState)) {
                            BlockPos hangPos = ceilPos.below();
                            if (cy >= 6 && level.getBlockState(hangPos).isAir() && level.getBlockState(hangPos.below()).isAir()
                                    && !isNearDoor(level, hangPos.below(), 1)) {
                                placeIfAir(inv, level, chunkBox, lx, cy - 1, lz, chain);
                                placeIfAir(inv, level, chunkBox, lx, cy - 2, lz, useWarm ? warmLantern : (((lx + lz) % 8 == 0) ? soulCage : soulLantern));
                            } else if (level.getBlockState(hangPos).isAir() && !isNearDoor(level, hangPos, 1)) {
                                placeIfAir(inv, level, chunkBox, lx, cy - 1, lz, useWarm ? warmLantern : soulLantern);
                            }
                            break;
                        }
                    }
                }

                if (((lx == 6 || lx == 24) && (lz == 12 || lz == 18))
                        || ((lz == 6 || lz == 24) && (lx == 12 || lx == 18))) {
                    for (Direction localDir : Direction.Plane.HORIZONTAL) {
                        if (placeWallStatue(inv, level, chunkBox, lx, 2, lz,
                                ModBlocks.WALL_GARGOYLE_STATUE.get(), localDir, StatueRune.BLUE)) {
                            break;
                        }
                    }
                }

                int wallAdj = 0;
                Direction openDir = null;
                for (Direction localDir : Direction.Plane.HORIZONTAL) {
                    Direction worldDir = localToWorld(inv, localDir);
                    BlockPos neighbor = feetPos.relative(worldDir);
                    if (isValidWallBacking(level, neighbor, worldDir.getOpposite())) {
                        wallAdj++;
                    } else if (level.getBlockState(neighbor).isAir()) {
                        openDir = localDir;
                    }
                }
                if (wallAdj >= 2 && openDir != null && !isNearDoor(level, feetPos, 2)) {
                    int cornerHash = Math.floorMod(lx * 19 + lz * 37 + pieceHash, 16);
                    if (!placedBonusChest && cornerHash == 0) {
                        if (placeLootChest(piece, inv, level, chunkBox, random, lx, -1, lz, openDir, DUNGEON_LOOT)) {
                            placedBonusChest = true;
                        }
                    } else if (cornerHash == 1 || cornerHash == 2 || cornerHash == 3) {
                        placeIfFloorAndAir(inv, level, chunkBox, lx, -1, lz, urn);
                    } else if (cornerHash == 4) {
                        placeIfFloorAndAir(inv, level, chunkBox, lx, -1, lz, barrel);
                    } else if (cornerHash == 5 || cornerHash == 6) {
                        placeIfFloorAndAir(inv, level, chunkBox, lx, -1, lz, Blocks.MOSS_CARPET.defaultBlockState());
                    }
                }

                if (!spawnedMob && (lx == 3 || lx == 27 || lz == 3 || lz == 27) && (lx + lz) % 10 == 4) {
                    boolean spawned = switch (pieceHash % 3) {
                        case 0 -> spawnGloomCrawler(inv, level, chunkBox, random, lx, 0, lz);
                        case 1 -> spawnChainWarden(inv, level, chunkBox, random, lx, 0, lz);
                        default -> spawnShackledWraith(inv, level, chunkBox, random, lx, 1, lz);
                    };
                    if (spawned) {
                        spawnedMob = true;
                    }
                }
            }
        }
        DungeonDressing.catacombs(new Deco(piece, level, chunkBox));
    }


    private static void decorateConnectingTunnels(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox) {
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState encased = TFBlocks.ENCASED_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState soulCage = ModBlocks.SOUL_CAGE.get().defaultBlockState().setValue(SoulCageBlock.HANGING, true);
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();

        if (isAirAt(inv, level, chunkBox, 15, 1, 7)) {
            for (int z = 1; z <= 7; z++) {
                replaceFloorIfCastleBrick(inv, level, chunkBox, 15, -1, z, z == 4 ? encased : thick);
                replaceFloorIfDeadrock(inv, level, chunkBox, 15, -1, z, z == 4 ? encased : thick);
            }
            placeSconce(inv, level, chunkBox, 13, 3, 5, Direction.EAST);
            placeSconce(inv, level, chunkBox, 17, 3, 5, Direction.WEST);
            placeIfAir(inv, level, chunkBox, 15, 5, 4, chain);
            placeIfAir(inv, level, chunkBox, 15, 4, 4, soulCage);
            placeIfFloorAndAir(inv, level, chunkBox, 13, -1, 7, urn);
        }
        if (isAirAt(inv, level, chunkBox, 15, 1, 23)) {
            for (int z = 23; z <= 29; z++) {
                replaceFloorIfCastleBrick(inv, level, chunkBox, 15, -1, z, z == 26 ? encased : thick);
                replaceFloorIfDeadrock(inv, level, chunkBox, 15, -1, z, z == 26 ? encased : thick);
            }
            placeSconce(inv, level, chunkBox, 13, 3, 25, Direction.EAST);
            placeSconce(inv, level, chunkBox, 17, 3, 25, Direction.WEST);
            placeIfAir(inv, level, chunkBox, 15, 5, 26, chain);
            placeIfAir(inv, level, chunkBox, 15, 4, 26, soulCage);
            placeIfFloorAndAir(inv, level, chunkBox, 17, -1, 23, urn);
        }
        if (isAirAt(inv, level, chunkBox, 7, 1, 15)) {
            for (int x = 1; x <= 7; x++) {
                replaceFloorIfCastleBrick(inv, level, chunkBox, x, -1, 15, x == 4 ? encased : thick);
                replaceFloorIfDeadrock(inv, level, chunkBox, x, -1, 15, x == 4 ? encased : thick);
            }
            placeSconce(inv, level, chunkBox, 5, 3, 13, Direction.SOUTH);
            placeSconce(inv, level, chunkBox, 5, 3, 17, Direction.NORTH);
            placeIfAir(inv, level, chunkBox, 4, 5, 15, chain);
            placeIfAir(inv, level, chunkBox, 4, 4, 15, soulCage);
            placeIfFloorAndAir(inv, level, chunkBox, 7, -1, 17, urn);
        }
        if (isAirAt(inv, level, chunkBox, 23, 1, 15)) {
            for (int x = 23; x <= 29; x++) {
                replaceFloorIfCastleBrick(inv, level, chunkBox, x, -1, 15, x == 26 ? encased : thick);
                replaceFloorIfDeadrock(inv, level, chunkBox, x, -1, 15, x == 26 ? encased : thick);
            }
            placeSconce(inv, level, chunkBox, 25, 3, 13, Direction.SOUTH);
            placeSconce(inv, level, chunkBox, 25, 3, 17, Direction.NORTH);
            placeIfAir(inv, level, chunkBox, 26, 5, 15, chain);
            placeIfAir(inv, level, chunkBox, 26, 4, 15, soulCage);
            placeIfFloorAndAir(inv, level, chunkBox, 23, -1, 13, urn);
        }
    }


    private static void buildPrisonerCellblock(StructurePiece room, StructurePieceInvoker inv, WorldGenLevel level,
                                               BoundingBox chunkBox, RandomSource random) {
        place(room, level, chunkBox, random, "soul_cell", 15, 0, 15);

        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState candelabra = ModBlocks.GLOAM_CANDELABRA.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState soulCage = ModBlocks.SOUL_CAGE.get().defaultBlockState().setValue(SoulCageBlock.HANGING, true);

        inlayChamferedBorder(inv, level, chunkBox, 9, 21, thick, boldTile);

        placeCornerColumn(inv, level, chunkBox, 9, -1, 9, boldTile, candelabra);
        placeLootChest(room, inv, level, chunkBox, random, 9, -1, 10, Direction.EAST, DUNGEON_LOOT);
        placeIfFloorAndAir(inv, level, chunkBox, 10, -1, 9, Blocks.BARREL.defaultBlockState());

        for (int[] c : new int[][]{{10, 10}, {20, 10}, {10, 20}, {20, 20}}) {
            placeIfAir(inv, level, chunkBox, c[0], 6, c[1], chain);
            placeIfAir(inv, level, chunkBox, c[0], 5, c[1], chain);
            placeIfAir(inv, level, chunkBox, c[0], 4, c[1], soulCage);
        }
        placeIfFloorAndAir(inv, level, chunkBox, 21, -1, 9, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 20, -1, 9, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 21, -1, 21, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 9, -1, 21, urn);

        placeTapestry(inv, level, chunkBox, 11, 2, 8, ModBlocks.ECLIPSE_TAPESTRY.get(), Direction.SOUTH);
        placeTapestry(inv, level, chunkBox, 19, 2, 22, ModBlocks.ECLIPSE_TAPESTRY.get(), Direction.NORTH);
        placeWallStatue(inv, level, chunkBox, 8, 2, 19, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.EAST, StatueRune.BLUE);
        placeWallStatue(inv, level, chunkBox, 22, 2, 11, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.WEST, StatueRune.BLUE);
        placePerimeterSconces(inv, level, chunkBox);

        spawnChainWarden(inv, level, chunkBox, random, 11, 0, 19);
        spawnGloomCrawler(inv, level, chunkBox, random, 19, 0, 11);
    }


    private static void buildSealedDungeonVault(StructurePiece room, StructurePieceInvoker inv, WorldGenLevel level,
                                                BoundingBox chunkBox, RandomSource random) {
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState pinkRune = TFBlocks.PINK_CASTLE_RUNE_BRICK.get().defaultBlockState();
        BlockState candelabra = ModBlocks.GLOAM_CANDELABRA.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();
        BlockState floorboard = ModBlocks.SENTRY_FLOORBOARD.get().defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState soulCage = ModBlocks.SOUL_CAGE.get().defaultBlockState().setValue(SoulCageBlock.HANGING, true);

        inlayChamferedBorder(inv, level, chunkBox, 10, 20, thick, worn);
        for (int[] r : new int[][]{{12, 12}, {18, 12}, {12, 18}, {18, 18}}) {
            replaceFloorIfCastleBrick(inv, level, chunkBox, r[0], -1, r[1], pinkRune);
        }
        for (int[] trap : new int[][]{{15, 12}, {15, 18}, {12, 15}, {18, 15}}) {
            replaceFloorIfCastleBrick(inv, level, chunkBox, trap[0], -1, trap[1], floorboard);
        }

        for (int x = 14; x <= 16; x++) {
            for (int z = 14; z <= 16; z++) {
                placeIfFloorAndAir(inv, level, chunkBox, x, -1, z, (x == 15 && z == 15) ? boldTile : thick);
            }
        }
        placeReliquary(inv, level, chunkBox, 15, 0, 15, Direction.SOUTH, SealedReliquaryBlock.Seal.WARDEN);
        placeIfAir(inv, level, chunkBox, 14, 1, 14, candelabra);
        placeIfAir(inv, level, chunkBox, 16, 1, 16, candelabra);

        placeStatue(inv, level, chunkBox, 15, -1, 10, ModBlocks.CHAINED_PILGRIM_STATUE.get(), Direction.SOUTH, StatueRune.PINK);
        placeWallStatue(inv, level, chunkBox, 8, 2, 11, ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), Direction.EAST, StatueRune.PINK);
        placeWallStatue(inv, level, chunkBox, 22, 2, 19, ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), Direction.WEST, StatueRune.PINK);

        placeLootChest(room, inv, level, chunkBox, random, 9, -1, 9, Direction.EAST, DUNGEON_LOOT);
        placeLootChest(room, inv, level, chunkBox, random, 21, -1, 21, Direction.WEST, DUNGEON_LOOT);
        placeIfFloorAndAir(inv, level, chunkBox, 21, -1, 9, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 20, -1, 9, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 9, -1, 21, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 10, -1, 21, urn);

        for (int[] c : new int[][]{{11, 11}, {19, 11}, {11, 19}, {19, 19}}) {
            placeIfAir(inv, level, chunkBox, c[0], 6, c[1], chain);
            placeIfAir(inv, level, chunkBox, c[0], 5, c[1], soulCage);
        }
        placePerimeterSconces(inv, level, chunkBox);

        spawnChainWarden(inv, level, chunkBox, random, 15, 0, 19);
        spawnShackledWraith(inv, level, chunkBox, random, 11, 2, 11);
    }


    private static void buildFloodedCistern(StructurePiece room, StructurePieceInvoker inv, WorldGenLevel level,
                                            BoundingBox chunkBox, RandomSource random) {
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState mossy = TFBlocks.MOSSY_CASTLE_BRICK.get().defaultBlockState();
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState wallPost = ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true);
        BlockState moth = ModBlocks.MOTH_LANTERN.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();

        for (int x = 11; x <= 19; x++) {
            for (int z = 11; z <= 19; z++) {
                boolean walkway = (x == 15 || z == 15) || (x >= 14 && x <= 16 && z >= 14 && z <= 16);
                if (walkway) {
                    replaceFloorIfCastleBrick(inv, level, chunkBox, x, -1, z, ((x + z) % 2 == 0) ? mossy : worn);
                } else {
                    inv.tfascension$placeBlock(level, thick, x, -2, z, chunkBox);
                    replaceFloorIfCastleBrick(inv, level, chunkBox, x, -1, z, water);
                }
            }
        }

        placeLootChest(room, inv, level, chunkBox, random, 15, -1, 15, Direction.SOUTH, DUNGEON_LOOT);
        for (int[] c : new int[][]{{10, 10}, {20, 10}, {10, 20}, {20, 20}}) {
            placeCornerColumn(inv, level, chunkBox, c[0], -1, c[1], wallPost, moth);
        }
        placeWallStatue(inv, level, chunkBox, 8, 2, 11, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.EAST, StatueRune.BLUE);
        placeWallStatue(inv, level, chunkBox, 22, 2, 19, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.WEST, StatueRune.BLUE);
        placeIfFloorAndAir(inv, level, chunkBox, 9, -1, 10, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 21, -1, 20, urn);
        placeIfAir(inv, level, chunkBox, 12, 6, 12, Blocks.SPORE_BLOSSOM.defaultBlockState());
        placeIfAir(inv, level, chunkBox, 18, 6, 18, Blocks.SPORE_BLOSSOM.defaultBlockState());
        placePerimeterSconces(inv, level, chunkBox);

        spawnGloomCrawler(inv, level, chunkBox, random, 9, 0, 11);
        spawnGloomCrawler(inv, level, chunkBox, random, 21, 0, 19);
        spawnShackledWraith(inv, level, chunkBox, random, 15, 2, 12);
    }


    private static void buildChainInterrogationHall(StructurePiece room, StructurePieceInvoker inv, WorldGenLevel level,
                                                    BoundingBox chunkBox, RandomSource random) {
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState soulCage = ModBlocks.SOUL_CAGE.get().defaultBlockState().setValue(SoulCageBlock.HANGING, true);
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();
        BlockState bars = Blocks.IRON_BARS.defaultBlockState();
        BlockState barsNS = bars.setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
        BlockState barsEW = bars.setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true);

        inlayChamferedBorder(inv, level, chunkBox, 9, 21, thick, worn);
        for (int z = 11; z <= 19; z++) {
            replaceFloorIfCastleBrick(inv, level, chunkBox, 12, -1, z, worn);
            replaceFloorIfCastleBrick(inv, level, chunkBox, 18, -1, z, worn);
        }

        for (int y = 0; y <= 3; y++) {
            placeIfAir(inv, level, chunkBox, 12, y, 9, barsNS);
            placeIfAir(inv, level, chunkBox, 12, y, 10, barsNS);
            placeIfAir(inv, level, chunkBox, 9, y, 12, barsEW);
            placeIfAir(inv, level, chunkBox, 10, y, 12, barsEW);
        }
        placeIfFloorAndAir(inv, level, chunkBox, 10, -1, 10, ModBlocks.SOUL_CAGE.get().defaultBlockState());
        placeIfFloorAndAir(inv, level, chunkBox, 9, -1, 9, urn);

        placeCornerColumn(inv, level, chunkBox, 13, -1, 13, boldTile, brazier);
        placeCornerColumn(inv, level, chunkBox, 17, -1, 17, boldTile, brazier);
        for (int[] c : new int[][]{{13, 17}, {17, 13}, {11, 19}, {19, 11}}) {
            placeIfAir(inv, level, chunkBox, c[0], 6, c[1], chain);
            placeIfAir(inv, level, chunkBox, c[0], 5, c[1], chain);
            placeIfAir(inv, level, chunkBox, c[0], 4, c[1], soulCage);
        }

        placeWeaponRack(inv, level, chunkBox, random, 22, 1, 10, Direction.WEST);
        placeWeaponRack(inv, level, chunkBox, random, 22, 1, 12, Direction.WEST);
        placeWeaponRack(inv, level, chunkBox, random, 8, 1, 19, Direction.EAST);
        placeWallStatue(inv, level, chunkBox, 22, 2, 18, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.WEST, StatueRune.PINK);
        placeLootChest(room, inv, level, chunkBox, random, 19, -1, 21, Direction.NORTH, DUNGEON_LOOT);
        placeIfFloorAndAir(inv, level, chunkBox, 21, -1, 21, urn);
        placePerimeterSconces(inv, level, chunkBox);

        spawnChainWarden(inv, level, chunkBox, random, 15, 0, 15);
        spawnGloomCrawler(inv, level, chunkBox, random, 11, 0, 18);
    }


    private static void buildShadowShrine(StructurePiece room, StructurePieceInvoker inv, WorldGenLevel level,
                                          BoundingBox chunkBox, RandomSource random) {
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState blueRune = TFBlocks.BLUE_CASTLE_RUNE_BRICK.get().defaultBlockState();
        BlockState candelabra = ModBlocks.GLOAM_CANDELABRA.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();
        BlockState lantern = Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);

        for (int i = 9; i <= 21; i++) {
            replaceFloorIfCastleBrick(inv, level, chunkBox, 15, -1, i, i % 3 == 0 ? blueRune : thick);
            replaceFloorIfCastleBrick(inv, level, chunkBox, i, -1, 15, i % 3 == 0 ? blueRune : thick);
        }

        for (int x = 13; x <= 17; x++) {
            placeIfFloorAndAir(inv, level, chunkBox, x, -1, 10, x == 15 ? boldTile : thick);
        }
        placeStatue(inv, level, chunkBox, 15, 0, 10, ModBlocks.CHAINED_PILGRIM_STATUE.get(), Direction.SOUTH, StatueRune.BLUE);
        placeIfAir(inv, level, chunkBox, 13, 1, 10, candelabra);
        placeIfAir(inv, level, chunkBox, 17, 1, 10, candelabra);

        placeReliquary(inv, level, chunkBox, 15, -1, 15, Direction.SOUTH, SealedReliquaryBlock.Seal.WARDEN);
        placeLootChest(room, inv, level, chunkBox, random, 21, -1, 10, Direction.WEST, DUNGEON_LOOT);
        placeIfFloorAndAir(inv, level, chunkBox, 9, -1, 10, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 9, -1, 20, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 21, -1, 20, urn);

        placeTapestry(inv, level, chunkBox, 10, 2, 8, ModBlocks.ECLIPSE_TAPESTRY.get(), Direction.SOUTH);
        placeTapestry(inv, level, chunkBox, 20, 2, 8, ModBlocks.ECLIPSE_TAPESTRY.get(), Direction.SOUTH);
        placeWallStatue(inv, level, chunkBox, 8, 2, 18, ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), Direction.EAST, StatueRune.BLUE);
        placeWallStatue(inv, level, chunkBox, 22, 2, 18, ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), Direction.WEST, StatueRune.BLUE);
        for (int[] c : new int[][]{{12, 12}, {18, 12}, {12, 18}, {18, 18}}) {
            placeIfAir(inv, level, chunkBox, c[0], 6, c[1], chain);
            placeIfAir(inv, level, chunkBox, c[0], 5, c[1], lantern);
        }
        placePerimeterSconces(inv, level, chunkBox);

        spawnShackledWraith(inv, level, chunkBox, random, 12, 2, 17);
        spawnShackledWraith(inv, level, chunkBox, random, 18, 2, 17);
    }


    private static void buildAlchemicalCasemate(StructurePiece room, StructurePieceInvoker inv, WorldGenLevel level,
                                                BoundingBox chunkBox, RandomSource random) {
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState shelf = ModBlocks.GLOAM_BOOKSHELF.get().defaultBlockState();
        BlockState cauldron = Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
        BlockState brewing = Blocks.BREWING_STAND.defaultBlockState();
        BlockState moth = ModBlocks.MOTH_LANTERN.get().defaultBlockState();
        BlockState candelabra = ModBlocks.GLOAM_CANDELABRA.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();

        inlayChamferedBorder(inv, level, chunkBox, 10, 20, thick, worn);

        for (int z : new int[]{9, 10, 11}) {
            placeCornerColumn(inv, level, chunkBox, 9, -1, z, shelf, shelf);
        }
        for (int z : new int[]{19, 20, 21}) {
            placeCornerColumn(inv, level, chunkBox, 21, -1, z, shelf, shelf);
        }

        placeCornerColumn(inv, level, chunkBox, 14, -1, 15, boldTile, brewing);
        placeCornerColumn(inv, level, chunkBox, 15, -1, 15, boldTile, candelabra);
        placeCornerColumn(inv, level, chunkBox, 16, -1, 15, boldTile, moth);
        placeIfFloorAndAir(inv, level, chunkBox, 14, -1, 13, cauldron);
        placeIfFloorAndAir(inv, level, chunkBox, 16, -1, 17, cauldron);

        placeLootChest(room, inv, level, chunkBox, random, 9, -1, 20, Direction.EAST, DUNGEON_LOOT);
        placeLootChest(room, inv, level, chunkBox, random, 21, -1, 10, Direction.WEST, DUNGEON_LOOT);
        placeIfFloorAndAir(inv, level, chunkBox, 9, -1, 21, Blocks.BARREL.defaultBlockState());
        placeIfFloorAndAir(inv, level, chunkBox, 21, -1, 9, Blocks.BARREL.defaultBlockState());
        placeIfFloorAndAir(inv, level, chunkBox, 10, -1, 21, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 20, -1, 9, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 11, -1, 9, urn);

        placeTapestry(inv, level, chunkBox, 11, 2, 22, ModBlocks.CONSTELLATION_TAPESTRY.get(), Direction.NORTH);
        placeWallStatue(inv, level, chunkBox, 19, 2, 8, ModBlocks.WALL_STAG_HERALD_STATUE.get(), Direction.SOUTH, StatueRune.BLUE);
        placePerimeterSconces(inv, level, chunkBox);

        spawnGloomCrawler(inv, level, chunkBox, random, 12, 0, 18);
        spawnGloomCrawler(inv, level, chunkBox, random, 18, 0, 12);
        spawnShackledWraith(inv, level, chunkBox, random, 15, 2, 18);
    }


    private static void buildRootBreachedArmory(StructurePiece room, StructurePieceInvoker inv, WorldGenLevel level,
                                                BoundingBox chunkBox, RandomSource random) {
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState cracked = TFBlocks.CRACKED_CASTLE_BRICK.get().defaultBlockState();
        BlockState mossy = TFBlocks.MOSSY_CASTLE_BRICK.get().defaultBlockState();
        BlockState roots = TFBlocks.ROOT_BLOCK.get().defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();

        for (int x = 9; x <= 13; x++) {
            for (int z = 9; z <= 13; z++) {
                if ((x == 13 && z == 13)) continue;
                replaceFloorIfCastleBrick(inv, level, chunkBox, x, -1, z, ((x + z) % 2 == 0) ? moss : mossy);
            }
        }
        placeIfFloorAndAir(inv, level, chunkBox, 10, -1, 9, roots);
        placeIfFloorAndAir(inv, level, chunkBox, 9, -1, 10, roots);
        placeIfAir(inv, level, chunkBox, 10, 1, 9, roots);
        placeIfAir(inv, level, chunkBox, 11, 5, 10, roots);
        placeIfAir(inv, level, chunkBox, 10, 6, 11, roots);
        placeLootChest(room, inv, level, chunkBox, random, 9, -1, 9, Direction.EAST, DUNGEON_LOOT);
        placeIfFloorAndAir(inv, level, chunkBox, 11, -1, 9, urn);
        placeIfFloorAndAir(inv, level, chunkBox, 9, -1, 11, urn);

        for (int x = 17; x <= 21; x++) {
            for (int z = 17; z <= 21; z++) {
                if (x == 17 && z == 17) continue;
                replaceFloorIfCastleBrick(inv, level, chunkBox, x, -1, z, ((x + z) % 3 == 0) ? cracked : worn);
            }
        }
        placeWeaponRack(inv, level, chunkBox, random, 22, 1, 18, Direction.WEST);
        placeWeaponRack(inv, level, chunkBox, random, 22, 1, 19, Direction.WEST);
        placeWeaponRack(inv, level, chunkBox, random, 18, 1, 22, Direction.NORTH);
        placeWallStatue(inv, level, chunkBox, 11, 2, 22, ModBlocks.WALL_STAG_HERALD_STATUE.get(), Direction.NORTH, StatueRune.YELLOW);
        placeIfFloorAndAir(inv, level, chunkBox, 19, -1, 19, Blocks.ANVIL.defaultBlockState());
        placeCornerColumn(inv, level, chunkBox, 17, -1, 17, boldTile, brazier);
        placeLootChest(room, inv, level, chunkBox, random, 21, -1, 21, Direction.WEST, DUNGEON_LOOT);
        placeIfFloorAndAir(inv, level, chunkBox, 20, -1, 21, Blocks.BARREL.defaultBlockState());
        placeIfFloorAndAir(inv, level, chunkBox, 21, -1, 10, urn);

        placeTapestry(inv, level, chunkBox, 19, 2, 22, ModBlocks.DAWN_TAPESTRY.get(), Direction.NORTH);
        placePerimeterSconces(inv, level, chunkBox);

        spawnChainWarden(inv, level, chunkBox, random, 16, 0, 15);
        spawnGloomCrawler(inv, level, chunkBox, random, 12, 0, 12);
    }


    private static boolean isAirAt(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox, int lx, int ly, int lz) {
        BlockPos pos = inv.tfascension$worldPos(lx, ly, lz).immutable();
        return chunkBox.isInside(pos) && level.getBlockState(pos).isAir();
    }

    private static void inlayChamferedBorder(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                             int min, int max, BlockState edge, BlockState corner) {
        for (int i = min + 1; i <= max - 1; i++) {
            replaceFloorIfCastleBrick(inv, level, chunkBox, i, -1, min, edge);
            replaceFloorIfCastleBrick(inv, level, chunkBox, i, -1, max, edge);
            replaceFloorIfCastleBrick(inv, level, chunkBox, min, -1, i, edge);
            replaceFloorIfCastleBrick(inv, level, chunkBox, max, -1, i, edge);
        }
        replaceFloorIfCastleBrick(inv, level, chunkBox, min + 1, -1, min + 1, corner);
        replaceFloorIfCastleBrick(inv, level, chunkBox, max - 1, -1, min + 1, corner);
        replaceFloorIfCastleBrick(inv, level, chunkBox, min + 1, -1, max - 1, corner);
        replaceFloorIfCastleBrick(inv, level, chunkBox, max - 1, -1, max - 1, corner);
    }

    private static void placePerimeterSconces(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox) {
        placeSconce(inv, level, chunkBox, 8, 3, 10, Direction.EAST);
        placeSconce(inv, level, chunkBox, 8, 3, 15, Direction.EAST);
        placeSconce(inv, level, chunkBox, 8, 3, 20, Direction.EAST);
        placeSconce(inv, level, chunkBox, 22, 3, 10, Direction.WEST);
        placeSconce(inv, level, chunkBox, 22, 3, 15, Direction.WEST);
        placeSconce(inv, level, chunkBox, 22, 3, 20, Direction.WEST);
        placeSconce(inv, level, chunkBox, 10, 3, 8, Direction.SOUTH);
        placeSconce(inv, level, chunkBox, 15, 3, 8, Direction.SOUTH);
        placeSconce(inv, level, chunkBox, 20, 3, 8, Direction.SOUTH);
        placeSconce(inv, level, chunkBox, 10, 3, 22, Direction.NORTH);
        placeSconce(inv, level, chunkBox, 15, 3, 22, Direction.NORTH);
        placeSconce(inv, level, chunkBox, 20, 3, 22, Direction.NORTH);
    }
}
