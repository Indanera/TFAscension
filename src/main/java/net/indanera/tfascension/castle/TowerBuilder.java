package net.indanera.tfascension.castle;

import net.indanera.tfascension.block.CastleDecorBlock;
import net.indanera.tfascension.block.SealedReliquaryBlock;
import net.indanera.tfascension.block.StatueRune;
import net.indanera.tfascension.entity.RuneColor;
import net.indanera.tfascension.mixin.StructurePieceInvoker;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.storage.loot.LootTable;
import twilightforest.init.TFBlocks;
import twilightforest.world.components.structures.finalcastle.FinalCastleMazeTower13Component;
import twilightforest.world.components.structures.finalcastle.FinalCastleRoof13ConicalComponent;
import twilightforest.world.components.structures.finalcastle.FinalCastleRoof13CrenellatedComponent;
import twilightforest.world.components.structures.finalcastle.FinalCastleRoof13PeakedComponent;

final class TowerBuilder {
    enum Archetype {
        OBSERVATORY,
        ARMORY,
        ARCHIVE,
        ACOUSTIC_SPIRE,
        BOTANICAL_RUIN,
        TREASURY
    }

    private TowerBuilder() {}

    static Archetype archetypeOf(StructurePiece piece) {
        BlockPos c = piece.getBoundingBox().getCenter();
        int hash = Math.floorMod((c.getX() >> 2) * 31 + (c.getZ() >> 2) * 17, Archetype.values().length);
        return Archetype.values()[hash];
    }

    static void mazeTower(FinalCastleMazeTower13Component tower, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) tower;
        int height = tower.getBoundingBox().getYSpan() - 1;
        Archetype type = archetypeOf(tower);
        RuneColor color = tower.color != null && tower.color.is(TFBlocks.YELLOW_CASTLE_RUNE_BRICK.get())
                ? RuneColor.YELLOW : RuneColor.BLUE;
        StatueRune statueRune = color == RuneColor.YELLOW ? StatueRune.YELLOW : StatueRune.BLUE;
        BlockState runeBrick = color == RuneColor.YELLOW
                ? TFBlocks.YELLOW_CASTLE_RUNE_BRICK.get().defaultBlockState()
                : TFBlocks.BLUE_CASTLE_RUNE_BRICK.get().defaultBlockState();
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState encased = TFBlocks.ENCASED_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState mossy = TFBlocks.MOSSY_CASTLE_BRICK.get().defaultBlockState();
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState glass = ModBlocks.RUNE_LATTICE_GLASS.get().defaultBlockState();
        BlockState shelf = ModBlocks.GLOAM_BOOKSHELF.get().defaultBlockState();
        BlockState candelabra = ModBlocks.GLOAM_CANDELABRA.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState moth = ModBlocks.MOTH_LANTERN.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState hangingLantern = Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);

        for (int fy = 0; fy <= height - 6; fy += 8) {
            int floorIdx = fy / 8;

            decorateFloorMosaic(inv, level, chunkBox, fy, type, thick, encased, mossy, worn, runeBrick);

            for (int w : new int[]{3, 9}) {
                CastlePlacer.replaceWallWindow(inv, level, chunkBox, w, fy + 3, 0, glass);
                CastlePlacer.replaceWallWindow(inv, level, chunkBox, w, fy + 4, 0, glass);
                CastlePlacer.replaceWallWindow(inv, level, chunkBox, w, fy + 3, 12, glass);
                CastlePlacer.replaceWallWindow(inv, level, chunkBox, w, fy + 4, 12, glass);
                CastlePlacer.replaceWallWindow(inv, level, chunkBox, 0, fy + 3, w, glass);
                CastlePlacer.replaceWallWindow(inv, level, chunkBox, 12, fy + 3, w, glass);
            }

            CastlePlacer.placeSconce(inv, level, chunkBox, 1, fy + 4, 2, Direction.EAST);
            CastlePlacer.placeSconce(inv, level, chunkBox, 11, fy + 4, 10, Direction.WEST);
            CastlePlacer.placeSconce(inv, level, chunkBox, 2, fy + 4, 11, Direction.NORTH);
            CastlePlacer.placeSconce(inv, level, chunkBox, 10, fy + 4, 1, Direction.SOUTH);

            switch (type) {
                case OBSERVATORY -> {
                    CastlePlacer.placeTapestry(inv, level, chunkBox, 1, fy + 3, 10, ModBlocks.CONSTELLATION_TAPESTRY.get(), Direction.EAST);
                    CastlePlacer.placeTapestry(inv, level, chunkBox, 11, fy + 3, 2, ModBlocks.CONSTELLATION_TAPESTRY.get(), Direction.WEST);
                    if (floorIdx % 2 == 0) {
                        CastlePlacer.placeWallStatue(inv, level, chunkBox, 10, fy + 2, 11, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.NORTH, statueRune);
                    }
                    CastlePlacer.placeTallColumn(inv, level, chunkBox, 1, fy, 1, shelf, shelf, lamp);
                    CastlePlacer.placeCornerColumn(inv, level, chunkBox, 2, fy, 1, shelf, candelabra);
                    CastlePlacer.placeCornerColumn(inv, level, chunkBox, 11, fy, 11, boldTile,
                            floorIdx % 2 == 0 ? ModBlocks.STAR_ATLAS.get().defaultBlockState() : moth);
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 11, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 1, fy, 11, urn);
                    if (floorIdx % 2 == 1) {
                        CastlePlacer.placeLootChest(tower, inv, level, chunkBox, random, 11, fy, 1, Direction.WEST, CastlePlacer.TOWER_OBSERVATORY_LOOT);
                    } else {
                        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 11, fy, 1, candelabra);
                    }
                    if (floorIdx % 2 == 0) {
                        CastlePlacer.spawnWisp(inv, level, chunkBox, random, 2, fy + 2, 10);
                    } else {
                        CastlePlacer.spawnFieldweaver(inv, level, chunkBox, random, 10, fy + 1, 2, color);
                    }
                }
                case ARMORY -> {
                    CastlePlacer.placeTapestry(inv, level, chunkBox, 1, fy + 3, 10, ModBlocks.REGENT_TAPESTRY.get(), Direction.EAST);
                    CastlePlacer.placeTapestry(inv, level, chunkBox, 11, fy + 3, 2, ModBlocks.REGENT_TAPESTRY.get(), Direction.WEST);
                    CastlePlacer.placeWeaponRack(inv, level, chunkBox, random, 1, fy + 2, 2, Direction.EAST);
                    CastlePlacer.placeWeaponRack(inv, level, chunkBox, random, 1, fy + 2, 3, Direction.EAST);
                    CastlePlacer.placeWeaponRack(inv, level, chunkBox, random, 11, fy + 2, 9, Direction.WEST);
                    if (floorIdx % 2 == 1) {
                        CastlePlacer.placeWallStatue(inv, level, chunkBox, 2, fy + 2, 1, ModBlocks.WALL_STAG_HERALD_STATUE.get(), Direction.SOUTH, statueRune);
                    }
                    CastlePlacer.placeCornerColumn(inv, level, chunkBox, 11, fy, 1, boldTile, brazier);
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 1,
                            floorIdx % 2 == 0 ? Blocks.ANVIL.defaultBlockState() : Blocks.SMITHING_TABLE.defaultBlockState());
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 2, fy, 2, ModBlocks.SENTRY_FLOORBOARD.get().defaultBlockState());
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 11, fy, 11, urn);
                    if (floorIdx % 2 == 0) {
                        CastlePlacer.placeLootChest(tower, inv, level, chunkBox, random, 1, fy, 11, Direction.EAST, CastlePlacer.TOWER_ARMORY_LOOT);
                    }
                    CastlePlacer.spawnSentinel(inv, level, chunkBox, random, 2, fy + 1, 10, color);
                }
                case ARCHIVE -> {
                    CastlePlacer.placeTapestry(inv, level, chunkBox, 1, fy + 3, 9, ModBlocks.DAWN_TAPESTRY.get(), Direction.EAST);
                    CastlePlacer.placeTapestry(inv, level, chunkBox, 11, fy + 3, 3, ModBlocks.DAWN_TAPESTRY.get(), Direction.WEST);
                    if (floorIdx % 2 == 0) {
                        CastlePlacer.placeWallStatue(inv, level, chunkBox, 10, fy + 2, 11, ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), Direction.NORTH, statueRune);
                    }
                    for (int x : new int[]{1, 2, 10, 11}) {
                        CastlePlacer.placeTallColumn(inv, level, chunkBox, x, fy, 1, shelf, shelf, x == 1 || x == 11 ? lamp : shelf);
                    }
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 1, fy, 10, Blocks.LECTERN.defaultBlockState());
                    CastlePlacer.placeCornerColumn(inv, level, chunkBox, 1, fy, 11, boldTile, moth);
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 11, fy, 10, candelabra);
                    if (floorIdx % 2 == 1) {
                        CastlePlacer.placeLootChest(tower, inv, level, chunkBox, random, 11, fy, 11, Direction.WEST, CastlePlacer.TOWER_ARCHIVE_LOOT);
                    } else {
                        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 11, fy, 11, urn);
                    }
                    if (floorIdx % 2 == 0) {
                        CastlePlacer.spawnCourtier(inv, level, chunkBox, random, 2, fy + 1, 10);
                    } else {
                        CastlePlacer.spawnWisp(inv, level, chunkBox, random, 10, fy + 2, 10);
                    }
                }
                case ACOUSTIC_SPIRE -> {
                    CastlePlacer.placeTapestry(inv, level, chunkBox, 1, fy + 3, 10, ModBlocks.ECLIPSE_TAPESTRY.get(), Direction.EAST);
                    CastlePlacer.placeWallStatue(inv, level, chunkBox, 11, fy + 2, 2, ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), Direction.WEST, StatueRune.PINK);
                    CastlePlacer.placeCornerColumn(inv, level, chunkBox, 1, fy, 1, boldTile, ModBlocks.ECHO_BELL.get().defaultBlockState());
                    CastlePlacer.placeCornerColumn(inv, level, chunkBox, 11, fy, 11, boldTile, moth);
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 2, ModBlocks.SENTRY_FLOORBOARD.get().defaultBlockState());
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 11, fy, 1, urn);
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 1, urn);
                    if (floorIdx % 2 == 0) {
                        CastlePlacer.placeLootChest(tower, inv, level, chunkBox, random, 1, fy, 11, Direction.EAST, CastlePlacer.KEEP_LOOT);
                    }
                    CastlePlacer.spawnFieldweaver(inv, level, chunkBox, random, 10, fy + 1, 2, color);
                }
                case BOTANICAL_RUIN -> {
                    CastlePlacer.placeTapestry(inv, level, chunkBox, 11, fy + 3, 10, ModBlocks.DAWN_TAPESTRY.get(), Direction.WEST);
                    if (floorIdx % 2 == 0) {
                        CastlePlacer.placeWallStatue(inv, level, chunkBox, 1, fy + 2, 10, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.EAST, StatueRune.BLUE);
                    }
                    CastlePlacer.placeCornerColumn(inv, level, chunkBox, 1, fy, 1, mossy, moth);
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 2, fy, 1, Blocks.MOSS_CARPET.defaultBlockState());
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 1, fy, 2, Blocks.MOSS_CARPET.defaultBlockState());
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 11, Blocks.MOSS_CARPET.defaultBlockState());
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 11, fy, 10, Blocks.MOSS_CARPET.defaultBlockState());
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 11, fy, 1, urn);
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 1, fy, 11, urn);
                    if (floorIdx % 2 == 1) {
                        CastlePlacer.placeLootChest(tower, inv, level, chunkBox, random, 2, fy, 11, Direction.NORTH, CastlePlacer.TOWER_ARCHIVE_LOOT);
                    }
                    BlockPos ceilCenter = inv.tfascension$worldPos(2, fy + 8, 10);
                    if (chunkBox.isInside(ceilCenter) && !level.getBlockState(ceilCenter).isAir()) {
                        CastlePlacer.placeIfAir(inv, level, chunkBox, 2, fy + 7, 10, Blocks.SPORE_BLOSSOM.defaultBlockState());
                    }
                    CastlePlacer.spawnWisp(inv, level, chunkBox, random, 2, fy + 2, 2);
                }
                case TREASURY -> {
                    CastlePlacer.placeTapestry(inv, level, chunkBox, 1, fy + 3, 10, ModBlocks.ECLIPSE_TAPESTRY.get(), Direction.EAST);
                    CastlePlacer.placeTapestry(inv, level, chunkBox, 11, fy + 3, 2, ModBlocks.REGENT_TAPESTRY.get(), Direction.WEST);
                    if (floorIdx % 2 == 0) {
                        CastlePlacer.placeWallStatue(inv, level, chunkBox, 2, fy + 2, 1, ModBlocks.WALL_STAG_HERALD_STATUE.get(), Direction.SOUTH, StatueRune.PINK);
                    }
                    CastlePlacer.placeCornerColumn(inv, level, chunkBox, 1, fy, 1, boldTile, candelabra);
                    CastlePlacer.placeCornerColumn(inv, level, chunkBox, 11, fy, 11, boldTile, candelabra);
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 2, fy, 1, urn);
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 11, urn);
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 2, ModBlocks.SENTRY_FLOORBOARD.get().defaultBlockState());
                    CastlePlacer.placeLootChest(tower, inv, level, chunkBox, random, 11, fy, 1, Direction.WEST,
                            floorIdx == 0 ? CastlePlacer.KEEP_LOOT : CastlePlacer.TOWER_TREASURY_LOOT);
                    if (floorIdx % 2 == 0) {
                        CastlePlacer.spawnSentinel(inv, level, chunkBox, random, 2, fy + 1, 10, color);
                    } else {
                        CastlePlacer.spawnCourtier(inv, level, chunkBox, random, 10, fy + 1, 2);
                    }
                }
            }

            furnishStorey(new Deco(tower, level, chunkBox), tower, inv, level, chunkBox, random, type, fy, floorIdx,
                    fy + 8 > height - 6, color);

            for (int[] c : new int[][]{{2, 2}, {10, 10}}) {
                BlockPos ceiling = inv.tfascension$worldPos(c[0], fy + 8, c[1]);
                if (chunkBox.isInside(ceiling) && !level.getBlockState(ceiling).isAir()
                        && level.getBlockState(ceiling.below()).isAir() && level.getBlockState(ceiling.below(2)).isAir()) {
                    CastlePlacer.placeIfAir(inv, level, chunkBox, c[0], fy + 7, c[1], chain);
                    CastlePlacer.placeIfAir(inv, level, chunkBox, c[0], fy + 6, c[1], hangingLantern);
                }
            }
        }
        CastlePlacer.pruneInvalidPropsInBox(level, tower.getBoundingBox(), chunkBox);
    }

    private static void furnishStorey(Deco d, StructurePiece tower, StructurePieceInvoker inv, WorldGenLevel level,
                                      BoundingBox chunkBox, RandomSource random, Archetype type, int fy, int floorIdx,
                                      boolean top, RuneColor color) {
        int salt = floorIdx * 97;
        Block banner = color == RuneColor.YELLOW ? ModBlocks.DAWN_STANDARD.get() : ModBlocks.DUSK_STANDARD.get();
        if ((floorIdx & 1) == 1) {
            altStorey(d, type, fy, salt);
        } else switch (type) {
            case OBSERVATORY -> {
                for (int x = 5; x <= 7; x++)
                    for (int z = 5; z <= 7; z++)
                        if (d.floorAndAir(x, fy, z)) d.set(x, fy + 1, z, (x == 6 || z == 6) ? Furnish.darkSlabTop()
                                : Furnish.stairs(Furnish.darkStairs(), x < 6 ? Direction.EAST : Direction.WEST, true));
                d.setIfAir(6, fy + 2, 6, ModBlocks.TELESCOPE.get().defaultBlockState()
                        .setValue(CastleDecorBlock.FACING, floorIdx % 2 == 0 ? Direction.NORTH : Direction.EAST));
                d.setIfAir(5, fy + 2, 6, ModBlocks.STAR_ATLAS.get().defaultBlockState());
                d.setIfAir(7, fy + 2, 6, ModBlocks.WRITING_SET.get().defaultBlockState());
                d.setIfAir(6, fy + 2, 5, Furnish.candles(3));
                d.setIfAir(6, fy + 2, 7, ModBlocks.SCROLL_PILE.get().defaultBlockState());
                Furnish.chandelier(d, 6, fy + 8, 6, 2);
                Furnish.bookcase(d, 1, 9, 1, 10, fy, 3, true, salt + 1);
                Furnish.decor(d, 10, fy, 10, ModBlocks.BOOK_STACK.get(), Direction.WEST);
                Furnish.rug(d, 4, 4, 8, 8, fy, ModBlocks.DUSK_RUG.get());
            }
            case ARMORY -> {
                Furnish.armorStand(d, 6, fy, 6, Direction.SOUTH, salt + 2);
                Furnish.cargo(d, 5, fy, 5, salt + 3);
                Furnish.cargo(d, 7, fy, 7, salt + 4);
                if (d.floorAndAir(5, fy, 7)) d.set(5, fy + 1, 7, Blocks.ANVIL.defaultBlockState());
                if (d.floorAndAir(7, fy, 5)) d.set(7, fy + 1, 5, Blocks.GRINDSTONE.defaultBlockState()
                        .setValue(GrindstoneBlock.FACE, AttachFace.FLOOR));
                Furnish.cargo(d, 1, fy, 9, salt + 5);
                Furnish.cargo(d, 11, fy, 3, salt + 6);
                Furnish.armorStand(d, 9, fy, 10, Direction.NORTH, salt + 7);
                Furnish.pile(d, 10, fy, 9, ModBlocks.CASTLE_RUBBLE.get(), 1);
                Furnish.chainedStandard(d, 6, fy + 8, 4, 1, 3, banner, Direction.SOUTH);
            }
            case ARCHIVE -> {
                Furnish.bookcase(d, 5, 6, 7, 6, fy, 2, true, salt + 10);
                d.setIfAir(6, fy + 1, 5, Blocks.LECTERN.defaultBlockState());
                if (d.floorAndAir(6, fy, 7)) {
                    d.set(6, fy + 1, 7, Furnish.darkSlabTop());
                    d.setIfAir(6, fy + 2, 7, ModBlocks.WRITING_SET.get().defaultBlockState()
                            .setValue(CastleDecorBlock.FACING, Direction.SOUTH));
                }
                Furnish.decor(d, 5, fy, 5, ModBlocks.BOOK_STACK.get(), Direction.NORTH);
                Furnish.decor(d, 7, fy, 7, ModBlocks.SCROLL_PILE.get(), Direction.EAST);
                Furnish.bookcase(d, 9, 11, 11, 11, fy, 4, true, salt + 11);
                Furnish.bookcase(d, 11, 9, 11, 10, fy, 4, true, salt + 12);
                Furnish.decor(d, 2, fy, 3, ModBlocks.BOOK_STACK.get(), Direction.EAST);
                Furnish.hangingLantern(d, 6, fy + 8, 6, 2, Furnish.lanternHanging());
            }
            case ACOUSTIC_SPIRE -> {
                Furnish.post(d, 5, fy, 6, fy + 3);
                Furnish.post(d, 7, fy, 6, fy + 3);
                for (int x = 5; x <= 7; x++) d.setIfAir(x, fy + 4, 6, Furnish.darkLog(Direction.Axis.X));
                d.setIfAir(6, fy + 3, 6, Blocks.BELL.defaultBlockState()
                        .setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING)
                        .setValue(BellBlock.FACING, d.dir(Direction.NORTH)));
                for (int[] c : new int[][]{{5, 5}, {7, 5}, {5, 7}, {7, 7}}) {
                    if (d.floorAndAir(c[0], fy, c[1])) d.set(c[0], fy + 1, c[1], Furnish.candles(2 + ((c[0] + c[1]) & 1)));
                }
                Furnish.chainedStandard(d, 2, fy + 8, 10, 0, 4, ModBlocks.ROSE_STANDARD.get(), Direction.EAST);
                Furnish.chainedStandard(d, 10, fy + 8, 2, 0, 4, ModBlocks.ROSE_STANDARD.get(), Direction.WEST);
                Furnish.bench(d, 9, 11, 10, 11, fy, Furnish.darkStairs(), Direction.SOUTH);
            }
            case BOTANICAL_RUIN -> {
                RandomSource r = Furnish.rng(d, 6, 6, salt);
                for (int x = 5; x <= 7; x++) {
                    for (int z = 5; z <= 7; z++) {
                        if (!d.floorAndAir(x, fy, z)) continue;
                        boolean centre = x == 6 && z == 6;
                        d.set(x, fy + 1, z, centre ? Blocks.ROOTED_DIRT.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState());
                        BlockState plant = centre ? Blocks.FLOWERING_AZALEA.defaultBlockState()
                                : switch (r.nextInt(5)) {
                                    case 0 -> TFBlocks.FIDDLEHEAD.get().defaultBlockState();
                                    case 1 -> TFBlocks.MAYAPPLE.get().defaultBlockState();
                                    case 2 -> Blocks.FERN.defaultBlockState();
                                    case 3 -> Blocks.MOSS_CARPET.defaultBlockState();
                                    default -> Blocks.AZALEA.defaultBlockState();
                                };
                        d.setIfAir(x, fy + 2, z, plant);
                    }
                }
                for (int[] c : new int[][]{{4, 9}, {9, 4}, {3, 3}, {9, 9}}) {
                    if (!d.isAir(c[0], fy + 8, c[1])) d.setIfAir(c[0], fy + 7, c[1], TFBlocks.ROOT_STRAND.get().defaultBlockState());
                }
                Furnish.potted(d, 1, fy + 1, 9, salt);
                Furnish.potted(d, 11, fy + 1, 3, salt + 1);
                Furnish.pile(d, 10, fy, 10, ModBlocks.CASTLE_RUBBLE.get(), 2);
                Furnish.pile(d, 9, fy, 11, ModBlocks.CASTLE_RUBBLE.get(), 1);
                Furnish.cobweb(d, 11, fy + 7, 11);
                Furnish.cobweb(d, 1, fy + 7, 1);
                Furnish.hangingLantern(d, 6, fy + 8, 6, 2, Furnish.fireflyJar());
            }
            case TREASURY -> {
                Furnish.displayCase(d, 6, fy, 6, Direction.SOUTH, salt + 20);
                for (int x = 5; x <= 7; x++)
                    for (int z = 5; z <= 7; z++)
                        if (!(x == 6 && z == 6)) Furnish.pile(d, x, fy, z, ModBlocks.TREASURE_PILE.get(), (x + z) % 2 == 0 ? 3 : 1 + floorIdx % 2);
                Furnish.chandelier(d, 6, fy + 8, 6, 2);
                Furnish.displayCase(d, 9, fy, 11, Direction.NORTH, salt + 21);
                Furnish.cargo(d, 1, fy, 3, salt + 22);
                Furnish.rug(d, 9, 1, 11, 3, fy, ModBlocks.REGENT_RUG.get());
                Furnish.chainedStandard(d, 10, fy + 8, 6, 0, 4, ModBlocks.REGENT_STANDARD.get(), Direction.WEST);
            }
        }
        if (!top) wallFurniture(d, type, fy, salt);
        String[] art = switch (type) {
            case OBSERVATORY -> new String[]{"rune_constellation", "dusk_owl"};
            case ARMORY, ACOUSTIC_SPIRE -> new String[]{"stag_knight", "rune_constellation"};
            case ARCHIVE, BOTANICAL_RUIN -> new String[]{"dusk_owl", "stag_knight"};
            case TREASURY -> new String[]{"rune_constellation", "stag_knight"};
        };
        String left = art[floorIdx % 2], right = art[(floorIdx + 1) % 2];
        int gap = (floorIdx & 1) == 0 ? 1 : 3;
        boolean hung = Furnish.paintingPair(d, 1, 11, gap, fy + 5, 11, Direction.NORTH, left, right)
                || Furnish.paintingPair(d, 1, 11, gap, fy + 5, 1, Direction.SOUTH, left, right)
                || Furnish.paintingPair(d, 1, 11, gap, fy + 5, 11, Direction.WEST, left, right);
        if (!hung) Furnish.paintingPair(d, 1, 11, gap, fy + 5, 1, Direction.EAST, left, right);
        Furnish.standard(d, 10, fy + 7, 1, 3, banner, Direction.SOUTH);
        if ((floorIdx & 1) == 1) Furnish.cobweb(d, 11, fy + 7, 1);

        if (top) {
            CastlePlacer.placeLootChest(tower, inv, level, chunkBox, random, 1, fy, 1, Direction.SOUTH, CastlePlacer.TOWER_TREASURY_LOOT);
            Furnish.displayCase(d, 2, fy, 1, Direction.SOUTH, salt + 40);
            Furnish.displayCase(d, 1, fy, 2, Direction.EAST, salt + 41);
            Furnish.pile(d, 3, fy, 1, ModBlocks.TREASURE_PILE.get(), 3);
            Furnish.pile(d, 1, fy, 3, ModBlocks.TREASURE_PILE.get(), 2);
            Furnish.displayCase(d, 11, fy, 11, Direction.NORTH, salt + 42);
            Furnish.pile(d, 10, fy, 11, ModBlocks.TREASURE_PILE.get(), 4);
            Furnish.pile(d, 11, fy, 10, ModBlocks.TREASURE_PILE.get(), 2);
        }
    }

    private static void altStorey(Deco d, Archetype type, int fy, int salt) {
        switch (type) {
            case OBSERVATORY -> {
                if (d.floorAndAir(6, fy, 6)) {
                    d.set(6, fy + 1, 6, TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState());
                    d.setIfAir(6, fy + 2, 6, ModBlocks.TELESCOPE.get().defaultBlockState()
                            .setValue(CastleDecorBlock.FACING, Direction.SOUTH));
                }
                Furnish.bench(d, 5, 5, 7, 5, fy, Furnish.darkStairs(), Direction.NORTH);
                Furnish.bench(d, 5, 7, 7, 7, fy, Furnish.darkStairs(), Direction.SOUTH);
                Furnish.decor(d, 5, fy, 6, ModBlocks.SCROLL_PILE.get(), Direction.EAST);
                Furnish.onTop(d, 7, fy + 1, 6, ModBlocks.STAR_ATLAS.get().defaultBlockState());
                Furnish.chandelier(d, 6, fy + 8, 6, 2);
                Furnish.rug(d, 4, 4, 8, 8, fy, ModBlocks.REGENT_RUG.get());
            }
            case ARMORY -> {
                Furnish.table(d, 5, 6, 7, 6, fy, true, salt + 30);
                Furnish.armorStand(d, 5, fy, 5, Direction.NORTH, salt + 31);
                Furnish.armorStand(d, 7, fy, 7, Direction.SOUTH, salt + 32);
                Furnish.cargo(d, 7, fy, 5, salt + 33);
                if (d.floorAndAir(5, fy, 7)) d.set(5, fy + 1, 7, Blocks.SMITHING_TABLE.defaultBlockState());
                Furnish.rug(d, 4, 4, 8, 8, fy, ModBlocks.DUSK_RUG.get());
            }
            case ARCHIVE -> {
                for (int[] c : new int[][]{{5, 5}, {7, 5}, {5, 7}, {7, 7}}) Furnish.bookcase(d, c[0], c[1], c[0], c[1], fy, 2, true, salt + c[0] * 3 + c[1]);
                d.setIfAir(6, fy + 1, 6, Blocks.LECTERN.defaultBlockState());
                Furnish.decor(d, 6, fy, 5, ModBlocks.BOOK_STACK.get(), Direction.SOUTH);
                Furnish.decor(d, 5, fy, 6, ModBlocks.SCROLL_PILE.get(), Direction.EAST);
                Furnish.decor(d, 7, fy, 6, ModBlocks.WRITING_SET.get(), Direction.WEST);
                Furnish.chandelier(d, 6, fy + 8, 6, 2);
            }
            case ACOUSTIC_SPIRE -> {
                if (d.floorAndAir(6, fy, 6)) {
                    d.set(6, fy + 1, 6, TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState());
                    d.setIfAir(6, fy + 2, 6, ModBlocks.ECHO_BELL.get().defaultBlockState());
                }
                for (int[] c : new int[][]{{5, 5}, {7, 5}, {5, 7}, {7, 7}}) {
                    for (int y = fy + 7; y >= fy + 3; y--) if (!d.setIfAir(c[0], y, c[1], Furnish.chain())) break;
                    if (d.floorAndAir(c[0], fy, c[1])) d.set(c[0], fy + 1, c[1], Furnish.candles(3));
                }
                Furnish.rug(d, 4, 4, 8, 8, fy, ModBlocks.DUSK_RUG.get());
            }
            case BOTANICAL_RUIN -> {
                for (int x = 5; x <= 7; x++) {
                    for (int z = 5; z <= 7; z++) {
                        if (!d.floorAndAir(x, fy, z)) continue;
                        boolean centre = x == 6 && z == 6;
                        d.set(x, fy + 1, z, centre ? Blocks.WATER.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState());
                        d.setIfAir(x, fy + 2, z, centre ? Blocks.LILY_PAD.defaultBlockState()
                                : ((x + z) % 2 == 0 ? TFBlocks.FIDDLEHEAD.get().defaultBlockState() : Blocks.MOSS_CARPET.defaultBlockState()));
                    }
                }
                for (int[] c : new int[][]{{4, 4}, {8, 8}, {4, 8}, {8, 4}}) {
                    if (!d.isAir(c[0], fy + 8, c[1])) d.setIfAir(c[0], fy + 7, c[1], TFBlocks.ROOT_STRAND.get().defaultBlockState());
                }
                Furnish.hangingLantern(d, 6, fy + 8, 6, 3, Furnish.fireflyJar());
            }
            case TREASURY -> {
                Furnish.table(d, 5, 6, 7, 6, fy, true, salt + 50);
                d.setIfAir(6, fy + 2, 6, ModBlocks.WRITING_SET.get().defaultBlockState());
                for (int x = 5; x <= 7; x++) {
                    Furnish.pile(d, x, fy, 5, ModBlocks.TREASURE_PILE.get(), 1 + (x & 1));
                    Furnish.pile(d, x, fy, 7, ModBlocks.TREASURE_PILE.get(), 2 - (x & 1) + 1);
                }
                Furnish.chandelier(d, 6, fy + 8, 6, 2);
                Furnish.rug(d, 4, 4, 8, 8, fy, ModBlocks.REGENT_RUG.get());
            }
        }
    }

    private static void wallFurniture(Deco d, Archetype type, int fy, int salt) {
        int[][] cells = {{1, 1}, {1, 2}, {1, 3}, {2, 1}, {3, 1}, {11, 1}, {11, 2}, {11, 3}, {10, 1}, {9, 1},
                {1, 11}, {1, 10}, {1, 9}, {2, 11}, {3, 11}, {11, 11}, {11, 10}, {11, 9}, {10, 11}, {9, 11}};
        int i = 0;
        for (int[] c : cells) {
            i++;
            int x = c[0], z = c[1];
            if (!d.floorAndAir(x, fy, z) || !d.allAir(x, fy + 1, z, x, fy + 3, z) || d.nearDoor(x, fy + 1, z, x, fy + 2, z, 1)) continue;
            if (((i + salt) % 3) == 0) continue;
            switch (type) {
                case OBSERVATORY, ARCHIVE -> Furnish.bookcase(d, x, z, x, z, fy, 3, true, salt + i);
                case ARMORY, TREASURY -> Furnish.cargo(d, x, fy, z, salt + i);
                case ACOUSTIC_SPIRE -> d.set(x, fy + 1, z, i % 2 == 0 ? ModBlocks.CASTLE_URN.get().defaultBlockState() : Furnish.candles(2));
                case BOTANICAL_RUIN -> {
                    d.set(x, fy + 1, z, Blocks.MOSS_BLOCK.defaultBlockState());
                    Furnish.potted(d, x, fy + 2, z, salt + i);
                }
            }
        }
    }

    static void entranceTower(FinalCastleMazeTower13Component tower, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) tower;
        int height = tower.getBoundingBox().getYSpan() - 1;
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState encased = TFBlocks.ENCASED_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState yellowRune = TFBlocks.YELLOW_CASTLE_RUNE_BRICK.get().defaultBlockState();
        BlockState candelabra = ModBlocks.GLOAM_CANDELABRA.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState moth = ModBlocks.MOTH_LANTERN.get().defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState hangingLantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        BlockState glass = ModBlocks.RUNE_LATTICE_GLASS.get().defaultBlockState();

        for (int fy = 0; fy <= height - 6; fy += 8) {
            int floorIdx = fy / 8;
            decorateFloorMosaic(inv, level, chunkBox, fy, Archetype.ARMORY, thick, encased, worn, worn, yellowRune);
            for (int w : new int[]{3, 9}) {
                CastlePlacer.replaceWallWindow(inv, level, chunkBox, w, fy + 3, 0, glass);
                CastlePlacer.replaceWallWindow(inv, level, chunkBox, w, fy + 3, 12, glass);
            }
            CastlePlacer.placeSconce(inv, level, chunkBox, 1, fy + 4, 2, Direction.EAST);
            CastlePlacer.placeSconce(inv, level, chunkBox, 11, fy + 4, 10, Direction.WEST);
            CastlePlacer.placeSconce(inv, level, chunkBox, 2, fy + 4, 11, Direction.NORTH);
            CastlePlacer.placeSconce(inv, level, chunkBox, 10, fy + 4, 1, Direction.SOUTH);
            CastlePlacer.placeTapestry(inv, level, chunkBox, 1, fy + 3, 10, ModBlocks.DAWN_TAPESTRY.get(), Direction.EAST);
            CastlePlacer.placeTapestry(inv, level, chunkBox, 11, fy + 3, 2, ModBlocks.REGENT_TAPESTRY.get(), Direction.WEST);

            if (floorIdx == 0) {
                CastlePlacer.placeStatue(inv, level, chunkBox, 2, fy, 2, ModBlocks.DAWN_GUARDIAN_STATUE.get(), Direction.EAST, StatueRune.YELLOW);
                CastlePlacer.placeWeaponRack(inv, level, chunkBox, random, 11, fy + 2, 2, Direction.WEST);
                CastlePlacer.placeWeaponRack(inv, level, chunkBox, random, 11, fy + 2, 3, Direction.WEST);
                CastlePlacer.placeWallStatue(inv, level, chunkBox, 10, fy + 2, 11, ModBlocks.WALL_STAG_HERALD_STATUE.get(), Direction.NORTH, StatueRune.YELLOW);
            } else {
                CastlePlacer.placeCornerColumn(inv, level, chunkBox, 1, fy, 1, boldTile, floorIdx % 2 == 0 ? moth : brazier);
                CastlePlacer.placeWeaponRack(inv, level, chunkBox, random, 11, fy + 2, 9, Direction.WEST);
                CastlePlacer.placeWallStatue(inv, level, chunkBox, 2, fy + 2, 1, ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), Direction.SOUTH, StatueRune.YELLOW);
            }
            CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 1, fy, 11, urn);
            CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 11, fy, 11, candelabra);
            if (floorIdx % 2 == 0) {
                CastlePlacer.placeLootChest(tower, inv, level, chunkBox, random, 2, fy, 11, Direction.NORTH, CastlePlacer.TOWER_ARMORY_LOOT);
            }

            for (int[] c : new int[][]{{2, 10}, {10, 2}}) {
                BlockPos ceiling = inv.tfascension$worldPos(c[0], fy + 8, c[1]);
                if (chunkBox.isInside(ceiling) && !level.getBlockState(ceiling).isAir()
                        && level.getBlockState(ceiling.below()).isAir() && level.getBlockState(ceiling.below(2)).isAir()) {
                    CastlePlacer.placeIfAir(inv, level, chunkBox, c[0], fy + 7, c[1], chain);
                    CastlePlacer.placeIfAir(inv, level, chunkBox, c[0], fy + 6, c[1], hangingLantern);
                }
            }

            if (floorIdx % 2 == 1) {
                CastlePlacer.spawnSentinel(inv, level, chunkBox, random, 2, fy + 1, 2, RuneColor.YELLOW);
            } else if (floorIdx > 0) {
                CastlePlacer.spawnCourtier(inv, level, chunkBox, random, 10, fy + 1, 2);
            }
        }
        CastlePlacer.pruneInvalidPropsInBox(level, tower.getBoundingBox(), chunkBox);
    }

    static void damagedTower(StructurePiece piece, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) piece;
        BlockState mossy = TFBlocks.MOSSY_CASTLE_BRICK.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState moth = ModBlocks.MOTH_LANTERN.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();

        int maxY = piece.getBoundingBox().getYSpan() - 2;
        int highestFloorY = 0;

        for (int y = 1; y < maxY; y++) {
            CastlePlacer.placeLadder(inv, level, chunkBox, 2, y, 1, Direction.SOUTH);
        }

        boolean placedChest = false;
        boolean spawnedWisp = false;
        for (int y = 0; y < maxY; y += 8) {
            int floorIdx = y / 8;
            highestFloorY = y;
            CastlePlacer.placeCornerColumn(inv, level, chunkBox, 1, y, 11, mossy, moth);
            CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 11, y, 1, urn);
            CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 10, y, 11, Blocks.MOSS_CARPET.defaultBlockState());
            CastlePlacer.placeSconce(inv, level, chunkBox, 11, y + 3, 2, Direction.WEST);
            CastlePlacer.placeSconce(inv, level, chunkBox, 1, y + 3, 10, Direction.EAST);
            if (!placedChest && floorIdx >= 1
                    && CastlePlacer.placeLootChest(piece, inv, level, chunkBox, random, 10, y, 10, Direction.NORTH, CastlePlacer.TOWER_TREASURY_LOOT)) {
                placedChest = true;
            }
            if (!spawnedWisp && floorIdx >= 1 && CastlePlacer.spawnWisp(inv, level, chunkBox, random, 6, y + 2, 6)) {
                spawnedWisp = true;
            }
        }
        if (!CastlePlacer.placeStatue(inv, level, chunkBox, 6, highestFloorY, 6, ModBlocks.TWILIGHT_OWL_STATUE.get(), Direction.SOUTH, StatueRune.BLUE)) {
            CastlePlacer.placeStatue(inv, level, chunkBox, 4, highestFloorY, 9, ModBlocks.TWILIGHT_OWL_STATUE.get(), Direction.EAST, StatueRune.BLUE);
        }
        CastlePlacer.placeCornerColumn(inv, level, chunkBox, 9, highestFloorY, 9, boldTile, moth);
        CastlePlacer.pruneInvalidPropsInBox(level, piece.getBoundingBox(), chunkBox);
    }

    static void conicalAttic(FinalCastleRoof13ConicalComponent roof, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) roof;
        Archetype type = archetypeOf(roof);
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState encased = TFBlocks.ENCASED_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState shelf = ModBlocks.GLOAM_BOOKSHELF.get().defaultBlockState();
        BlockState candelabra = ModBlocks.GLOAM_CANDELABRA.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState moth = ModBlocks.MOTH_LANTERN.get().defaultBlockState();
        BlockState ember = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();

        int maxScan = Math.min(roof.getBoundingBox().getYSpan() - 2, 16);
        for (int y = maxScan; y >= 6; y--) {
            BlockPos p = inv.tfascension$worldPos(8, y, 8);
            if (chunkBox.isInside(p) && level.getBlockState(p).isAir()) {
                CastlePlacer.hangChandelier(inv, level, chunkBox, 8, 8, y, 6);
                break;
            }
        }

        for (int i = 5; i <= 11; i++) {
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, i, 0, 4, thick);
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, i, 0, 12, thick);
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, 4, 0, i, thick);
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, 12, 0, i, thick);
        }
        for (int[] c : new int[][]{{5, 5}, {11, 5}, {5, 11}, {11, 11}}) {
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, c[0], 0, c[1], boldTile);
        }
        for (int[] c : new int[][]{{4, 4}, {12, 4}, {4, 12}, {12, 12}}) {
            CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, c[0], 0, c[1], candelabra);
        }
        CastlePlacer.placeSconce(inv, level, chunkBox, 3, 3, 8, Direction.EAST);
        CastlePlacer.placeSconce(inv, level, chunkBox, 13, 3, 8, Direction.WEST);
        CastlePlacer.placeSconce(inv, level, chunkBox, 8, 3, 3, Direction.SOUTH);
        CastlePlacer.placeSconce(inv, level, chunkBox, 8, 3, 13, Direction.NORTH);

        switch (type) {
            case OBSERVATORY -> {
                if (!CastlePlacer.placeStatue(inv, level, chunkBox, 8, 0, 5, ModBlocks.TWILIGHT_OWL_STATUE.get(), Direction.SOUTH, StatueRune.BLUE)) {
                    CastlePlacer.placeStatue(inv, level, chunkBox, 5, 0, 8, ModBlocks.TWILIGHT_OWL_STATUE.get(), Direction.EAST, StatueRune.BLUE);
                }
                CastlePlacer.placeCornerColumn(inv, level, chunkBox, 8, 0, 8, boldTile, ModBlocks.STAR_ATLAS.get().defaultBlockState());
                CastlePlacer.placeReliquary(inv, level, chunkBox, 8, 0, 12, Direction.NORTH, SealedReliquaryBlock.Seal.TOWER);
                CastlePlacer.placeLootChest(roof, inv, level, chunkBox, random, 12, 0, 8, Direction.WEST, CastlePlacer.TOWER_OBSERVATORY_LOOT);
                CastlePlacer.placeTallColumn(inv, level, chunkBox, 4, 0, 6, shelf, shelf, lamp);
                CastlePlacer.placeTallColumn(inv, level, chunkBox, 4, 0, 10, shelf, shelf, lamp);
                CastlePlacer.spawnFieldweaver(inv, level, chunkBox, random, 10, 1, 6, RuneColor.BLUE);
                CastlePlacer.spawnWisp(inv, level, chunkBox, random, 6, 3, 10);
            }
            case ARMORY -> {
                if (!CastlePlacer.placeStatue(inv, level, chunkBox, 8, 0, 5, ModBlocks.FORGE_COLOSSUS_STATUE.get(), Direction.SOUTH, StatueRune.YELLOW)) {
                    CastlePlacer.placeStatue(inv, level, chunkBox, 5, 0, 8, ModBlocks.FORGE_COLOSSUS_STATUE.get(), Direction.EAST, StatueRune.YELLOW);
                }
                for (int z : new int[]{7, 9}) {
                    if (!CastlePlacer.placeWeaponRack(inv, level, chunkBox, random, 3, 2, z, Direction.EAST)) {
                        CastlePlacer.placeWeaponRack(inv, level, chunkBox, random, 4, 2, z, Direction.EAST);
                    }
                    if (!CastlePlacer.placeWeaponRack(inv, level, chunkBox, random, 13, 2, z, Direction.WEST)) {
                        CastlePlacer.placeWeaponRack(inv, level, chunkBox, random, 12, 2, z, Direction.WEST);
                    }
                }
                CastlePlacer.placeCornerColumn(inv, level, chunkBox, 8, 0, 8, boldTile, ember);
                CastlePlacer.placeLootChest(roof, inv, level, chunkBox, random, 8, 0, 12, Direction.NORTH, CastlePlacer.TOWER_ARMORY_LOOT);
                CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 6, 0, 12, urn);
                CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 10, 0, 12, urn);
                CastlePlacer.spawnSentinel(inv, level, chunkBox, random, 10, 1, 10, RuneColor.YELLOW);
            }
            case ARCHIVE -> {
                if (!CastlePlacer.placeStatue(inv, level, chunkBox, 8, 0, 5, ModBlocks.DAWN_GUARDIAN_STATUE.get(), Direction.SOUTH, StatueRune.YELLOW)) {
                    CastlePlacer.placeStatue(inv, level, chunkBox, 5, 0, 8, ModBlocks.DAWN_GUARDIAN_STATUE.get(), Direction.EAST, StatueRune.YELLOW);
                }
                for (int z : new int[]{6, 7, 9, 10}) {
                    CastlePlacer.placeTallColumn(inv, level, chunkBox, 4, 0, z, shelf, shelf, lamp);
                    CastlePlacer.placeTallColumn(inv, level, chunkBox, 12, 0, z, shelf, shelf, lamp);
                }
                CastlePlacer.placeReliquary(inv, level, chunkBox, 8, 0, 12, Direction.NORTH, SealedReliquaryBlock.Seal.TOWER);
                CastlePlacer.placeLootChest(roof, inv, level, chunkBox, random, 6, 0, 12, Direction.NORTH, CastlePlacer.TOWER_ARCHIVE_LOOT);
                CastlePlacer.spawnCourtier(inv, level, chunkBox, random, 10, 1, 8);
                CastlePlacer.spawnWisp(inv, level, chunkBox, random, 6, 3, 8);
            }
            case ACOUSTIC_SPIRE -> {
                if (!CastlePlacer.placeStatue(inv, level, chunkBox, 8, 0, 5, ModBlocks.BELL_SERAPH_STATUE.get(), Direction.SOUTH, StatueRune.PINK)) {
                    CastlePlacer.placeStatue(inv, level, chunkBox, 5, 0, 8, ModBlocks.BELL_SERAPH_STATUE.get(), Direction.EAST, StatueRune.PINK);
                }
                CastlePlacer.placeCornerColumn(inv, level, chunkBox, 5, 0, 11, boldTile, ModBlocks.ECHO_BELL.get().defaultBlockState());
                CastlePlacer.placeCornerColumn(inv, level, chunkBox, 11, 0, 11, boldTile, ModBlocks.ECHO_BELL.get().defaultBlockState());
                CastlePlacer.placeLootChest(roof, inv, level, chunkBox, random, 8, 0, 12, Direction.NORTH, CastlePlacer.TOWER_TREASURY_LOOT);
                CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 8, 0, 8, ModBlocks.SENTRY_FLOORBOARD.get().defaultBlockState());
                CastlePlacer.spawnFieldweaver(inv, level, chunkBox, random, 10, 1, 8, RuneColor.BLUE);
            }
            case BOTANICAL_RUIN -> {
                if (!CastlePlacer.placeStatue(inv, level, chunkBox, 8, 0, 5, ModBlocks.STAG_KNIGHT_STATUE.get(), Direction.SOUTH, StatueRune.BLUE)) {
                    CastlePlacer.placeStatue(inv, level, chunkBox, 5, 0, 8, ModBlocks.STAG_KNIGHT_STATUE.get(), Direction.EAST, StatueRune.BLUE);
                }
                for (int[] m : new int[][]{{5, 6}, {11, 6}, {5, 10}, {11, 10}, {7, 11}, {9, 11}}) {
                    CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, m[0], 0, m[1], Blocks.MOSS_CARPET.defaultBlockState());
                }
                CastlePlacer.placeCornerColumn(inv, level, chunkBox, 5, 0, 5, boldTile, moth);
                CastlePlacer.placeCornerColumn(inv, level, chunkBox, 11, 0, 5, boldTile, moth);
                CastlePlacer.placeLootChest(roof, inv, level, chunkBox, random, 8, 0, 12, Direction.NORTH, CastlePlacer.TOWER_TREASURY_LOOT);
                CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 6, 0, 12, urn);
                CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 10, 0, 12, urn);
                CastlePlacer.spawnWisp(inv, level, chunkBox, random, 8, 3, 8);
            }
            case TREASURY -> {
                if (!CastlePlacer.placeStatue(inv, level, chunkBox, 8, 0, 5, ModBlocks.DAWN_GUARDIAN_STATUE.get(), Direction.SOUTH, StatueRune.PINK)) {
                    CastlePlacer.placeStatue(inv, level, chunkBox, 5, 0, 8, ModBlocks.DAWN_GUARDIAN_STATUE.get(), Direction.EAST, StatueRune.PINK);
                }
                CastlePlacer.placeReliquary(inv, level, chunkBox, 8, 0, 12, Direction.NORTH, SealedReliquaryBlock.Seal.TOWER);
                CastlePlacer.placeLootChest(roof, inv, level, chunkBox, random, 5, 0, 11, Direction.EAST, CastlePlacer.TOWER_TREASURY_LOOT);
                CastlePlacer.placeLootChest(roof, inv, level, chunkBox, random, 11, 0, 11, Direction.WEST, CastlePlacer.TOWER_TREASURY_LOOT);
                CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 4, 0, 8, urn);
                CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 12, 0, 8, urn);
                CastlePlacer.spawnSentinel(inv, level, chunkBox, random, 10, 1, 7, RuneColor.BLUE);
                CastlePlacer.spawnCourtier(inv, level, chunkBox, random, 6, 1, 7);
            }
        }
        CastlePlacer.pruneInvalidPropsInBox(level, roof.getBoundingBox(), chunkBox);
    }

    static void peakedAttic(FinalCastleRoof13PeakedComponent roof, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) roof;
        Archetype type = archetypeOf(roof);
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState hangingLantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        BlockState shelf = ModBlocks.GLOAM_BOOKSHELF.get().defaultBlockState();
        BlockState candelabra = ModBlocks.GLOAM_CANDELABRA.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();

        for (int x : new int[]{5, 8, 11}) {
            for (int y = 7; y <= 11; y++) {
                CastlePlacer.placeIfAir(inv, level, chunkBox, x, y, 8, chain);
            }
            CastlePlacer.placeIfAir(inv, level, chunkBox, x, 6, 8, lamp);
            CastlePlacer.placeIfAir(inv, level, chunkBox, x, 5, 8, hangingLantern);
        }

        var statue = switch (type) {
            case OBSERVATORY -> ModBlocks.TWILIGHT_OWL_STATUE.get();
            case ARMORY -> ModBlocks.FORGE_COLOSSUS_STATUE.get();
            case ACOUSTIC_SPIRE -> ModBlocks.BELL_SERAPH_STATUE.get();
            case BOTANICAL_RUIN -> ModBlocks.STAG_KNIGHT_STATUE.get();
            default -> ModBlocks.DAWN_GUARDIAN_STATUE.get();
        };
        ResourceKey<LootTable> loot = switch (type) {
            case OBSERVATORY -> CastlePlacer.TOWER_OBSERVATORY_LOOT;
            case ARMORY -> CastlePlacer.TOWER_ARMORY_LOOT;
            case ARCHIVE, BOTANICAL_RUIN -> CastlePlacer.TOWER_ARCHIVE_LOOT;
            default -> CastlePlacer.TOWER_TREASURY_LOOT;
        };

        if (!CastlePlacer.placeStatue(inv, level, chunkBox, 8, 0, 5, statue, Direction.SOUTH, StatueRune.YELLOW)) {
            CastlePlacer.placeStatue(inv, level, chunkBox, 5, 0, 8, statue, Direction.EAST, StatueRune.YELLOW);
        }
        CastlePlacer.placeReliquary(inv, level, chunkBox, 11, 0, 8, Direction.WEST, SealedReliquaryBlock.Seal.TOWER);
        CastlePlacer.placeCornerColumn(inv, level, chunkBox, 4, 0, 6, boldTile, ModBlocks.MOTH_LANTERN.get().defaultBlockState());
        CastlePlacer.placeCornerColumn(inv, level, chunkBox, 12, 0, 10, boldTile, ModBlocks.MOTH_LANTERN.get().defaultBlockState());
        CastlePlacer.placeTallColumn(inv, level, chunkBox, 4, 0, 10, shelf, shelf, lamp);
        CastlePlacer.placeTallColumn(inv, level, chunkBox, 12, 0, 6, shelf, shelf, lamp);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 6, 0, 5, candelabra);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 10, 0, 5, candelabra);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 3, 0, 8, urn);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 13, 0, 8, urn);
        CastlePlacer.placeLootChest(roof, inv, level, chunkBox, random, 8, 0, 11, Direction.NORTH, loot);
        CastlePlacer.spawnSentinel(inv, level, chunkBox, random, 6, 1, 9, RuneColor.YELLOW);
        CastlePlacer.pruneInvalidPropsInBox(level, roof.getBoundingBox(), chunkBox);
    }

    static void crenellatedRoof(FinalCastleRoof13CrenellatedComponent roof, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) roof;
        int max = roof.getBoundingBox().getXSpan() - 1;
        Archetype type = archetypeOf(roof);
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();

        for (int[] m : new int[][]{{2, 2}, {max - 2, 2}, {2, max - 2}, {max - 2, max - 2}}) {
            CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, m[0], 3, m[1], lamp);
        }
        for (int[] c : new int[][]{{4, 4}, {max - 4, 4}, {4, max - 4}, {max - 4, max - 4}}) {
            CastlePlacer.placeCornerColumn(inv, level, chunkBox, c[0], 0, c[1], boldTile, brazier);
        }

        if (max == 16) {
            var statue = (type == Archetype.ARMORY || type == Archetype.TREASURY)
                    ? ModBlocks.STAG_KNIGHT_STATUE.get()
                    : ModBlocks.TWILIGHT_OWL_STATUE.get();
            CastlePlacer.placeStatue(inv, level, chunkBox, 8, 0, 12, statue, Direction.NORTH, StatueRune.BLUE);
            CastlePlacer.placeCornerColumn(inv, level, chunkBox, 12, 0, 8, boldTile, ModBlocks.ECHO_BELL.get().defaultBlockState());
            CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 6, 0, 4, urn);
            CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 10, 0, 4, urn);
            CastlePlacer.placeLootChest(roof, inv, level, chunkBox, random, 8, 0, 4, Direction.SOUTH, CastlePlacer.TOWER_TREASURY_LOOT);
        }
        CastlePlacer.pruneInvalidPropsInBox(level, roof.getBoundingBox(), chunkBox);
    }

    private static void decorateFloorMosaic(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                            int fy, Archetype type, BlockState thick, BlockState encased,
                                            BlockState mossy, BlockState worn, BlockState runeBrick) {
        BlockState border = switch (type) {
            case BOTANICAL_RUIN -> mossy;
            case TREASURY, ACOUSTIC_SPIRE -> thick;
            case ARMORY -> worn;
            default -> thick;
        };
        for (int i = 2; i <= 10; i++) {
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, i, fy, 1, border);
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, i, fy, 11, border);
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, 1, fy, i, border);
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, 11, fy, i, border);
        }
        for (int[] c : new int[][]{{2, 2}, {10, 2}, {2, 10}, {10, 10}}) {
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, c[0], fy, c[1],
                    type == Archetype.OBSERVATORY || type == Archetype.TREASURY ? runeBrick : worn);
        }
    }
}
