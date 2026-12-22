package net.indanera.tfascension.castle;

import net.indanera.tfascension.block.SealedReliquaryBlock;
import net.indanera.tfascension.block.StatueRune;
import net.indanera.tfascension.entity.RuneColor;
import net.indanera.tfascension.mixin.StructurePieceInvoker;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import twilightforest.init.TFBlocks;

import static net.indanera.tfascension.castle.Furnish.*;

final class KeepBuilder {
    private KeepBuilder() {}

    static void build(StructurePiece keep, WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        StructurePieceInvoker inv = (StructurePieceInvoker) keep;
        Deco d = new Deco(keep, level, chunkBox);
        buildGroundNave(keep, inv, d, level, chunkBox, random);
        buildAtriumCourt(keep, inv, d, level, chunkBox, random);
        buildLibrary(keep, inv, d, level, chunkBox, random);
        buildCouncilHall(keep, inv, d, level, chunkBox, random);
        buildNorthHallOfRelics(keep, inv, d, level, chunkBox, random);
        buildSouthReliquaryAndBarracks(keep, inv, d, level, chunkBox, random);
        buildEastMezzanine(keep, inv, d, level, chunkBox, random);
        buildUpperGalleries(keep, inv, d, level, chunkBox, random);
        buildRoof(d, inv, level, chunkBox);
        hangPaintings(d);
        CastlePlacer.pruneInvalidPropsInBox(level, keep.getBoundingBox(), chunkBox);
    }

    private static void hangPaintings(Deco d) {
        Direction n = Direction.SOUTH, s = Direction.NORTH, w = Direction.EAST, e = Direction.WEST;
        painting(d, 6, 4, 1, n, "final_castle", true);
        painting(d, 15, 4, 1, n, "stag_knight", true);
        painting(d, 20, 4, 1, n, "dusk_owl", true);
        painting(d, 39, 4, 1, n, "rune_constellation", true);
        painting(d, 6, 4, 47, s, "twilight_canopy", true);
        painting(d, 15, 4, 47, s, "rune_constellation", true);
        painting(d, 20, 4, 47, s, "stag_knight", true);
        painting(d, 40, 4, 47, s, "regent_portrait", true);
        painting(d, 18, 4, 47, e, "dawn_procession", true);
        painting(d, 27, 4, 47, e, "aurora_vigil", true);
        painting(d, 7, 4, 1, w, "dusk_owl", true);
        painting(d, 40, 4, 1, w, "stag_knight", true);
        painting(d, 25, 24, 1, w, "regent_portrait", true);
        painting(d, 19, 24, 47, s, "dusk_owl", true);
        painting(d, 39, 24, 47, s, "dawn_procession", true);
        painting(d, 6, 34, 1, n, "aurora_vigil", true);
        painting(d, 39, 34, 1, n, "dusk_owl", true);
        painting(d, 6, 34, 47, s, "final_castle", true);
        painting(d, 39, 34, 47, s, "twilight_canopy", true);
        painting(d, 7, 34, 1, w, "rune_constellation", true);
        painting(d, 40, 34, 1, w, "dusk_owl", true);
    }


    private static void buildGroundNave(StructurePiece keep, StructurePieceInvoker inv, Deco d, WorldGenLevel level,
                                        BoundingBox chunkBox, RandomSource random) {
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState castleStair = TFBlocks.CASTLE_BRICK_STAIRS.get().defaultBlockState();
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        BlockState wallPost = ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true);
        BlockState yellowRune = TFBlocks.YELLOW_CASTLE_RUNE_BRICK.get().defaultBlockState();
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState candelabra = ModBlocks.GLOAM_CANDELABRA.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();

        for (int x = 27; x <= 47; x++) {
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, x, 0, 22, thick);
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, x, 0, 26, thick);
            BlockState center = (x % 6 == 0) ? yellowRune : (x % 4 == 0 ? boldTile : worn);
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, x, 0, 24, center);
        }
        rug(d, 33, 23, 46, 25, 0, ModBlocks.REGENT_RUG.get());

        for (int z : new int[]{21, 27}) {
            CastlePlacer.placeTallColumn(inv, level, chunkBox, 46, 0, z, wallPost, wallPost, lamp);
        }
        CastlePlacer.placeStatue(inv, level, chunkBox, 43, 0, 21, ModBlocks.DAWN_GUARDIAN_STATUE.get(), Direction.SOUTH, StatueRune.YELLOW);
        CastlePlacer.placeStatue(inv, level, chunkBox, 43, 0, 27, ModBlocks.DAWN_GUARDIAN_STATUE.get(), Direction.NORTH, StatueRune.YELLOW);
        CastlePlacer.placeStatue(inv, level, chunkBox, 38, 0, 21, ModBlocks.DAWN_GUARDIAN_STATUE.get(), Direction.SOUTH, StatueRune.YELLOW);
        CastlePlacer.placeStatue(inv, level, chunkBox, 38, 0, 27, ModBlocks.DAWN_GUARDIAN_STATUE.get(), Direction.NORTH, StatueRune.YELLOW);

        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 30, 0, 24, boldTile);
        CastlePlacer.placeStatue(inv, level, chunkBox, 30, 1, 24, ModBlocks.STAG_KNIGHT_STATUE.get(), Direction.EAST, StatueRune.YELLOW);
        CastlePlacer.placeStair(inv, level, chunkBox, 31, 1, 24, castleStair, Direction.WEST);
        CastlePlacer.placeStair(inv, level, chunkBox, 29, 1, 24, castleStair, Direction.EAST);
        CastlePlacer.placeStair(inv, level, chunkBox, 30, 1, 23, castleStair, Direction.SOUTH);
        CastlePlacer.placeStair(inv, level, chunkBox, 30, 1, 25, castleStair, Direction.NORTH);

        for (int x : new int[]{24, 36}) {
            buildVaultArchZ(inv, level, chunkBox, x, 14, 22, 18, thick, boldTile);
            buildVaultArchZ(inv, level, chunkBox, x, 26, 34, 18, thick, boldTile);
        }
        for (int z : new int[]{12, 24, 36}) {
            buildVaultArchX(inv, level, chunkBox, 26, 34, z, 18, thick, boldTile);
            buildVaultArchX(inv, level, chunkBox, 38, 46, z, 18, thick, boldTile);
        }
        for (int z : new int[]{18, 30}) {
            standard(d, 36, 17, z, 6, ModBlocks.DAWN_STANDARD.get(), Direction.EAST);
            standard(d, 24, 17, z, 5, ModBlocks.REGENT_STANDARD.get(), Direction.EAST);
        }
        for (int x : new int[]{30, 42}) {
            standard(d, x, 17, 12, 6, ModBlocks.DAWN_STANDARD.get(), Direction.SOUTH);
            standard(d, x, 17, 36, 6, ModBlocks.DAWN_STANDARD.get(), Direction.NORTH);
        }
        standard(d, 42, 17, 24, 4, ModBlocks.REGENT_STANDARD.get(), Direction.EAST);

        for (int[] ch : new int[][]{{30, 18}, {30, 30}, {42, 18}, {42, 30}, {18, 30}, {30, 6}, {6, 24}, {6, 12}, {6, 36}, {18, 6}, {42, 6}, {42, 42}, {18, 42}}) {
            chandelier(d, ch[0], 20, ch[1], 5);
        }

        for (int pz : new int[]{12, 24, 36}) {
            for (int px : new int[]{24, 36}) {
                var eastWallStatue = (pz == 24) ? ModBlocks.WALL_STAG_HERALD_STATUE.get() : ModBlocks.WALL_DAWN_SENTINEL_STATUE.get();
                var westWallStatue = (pz == 24) ? ModBlocks.WALL_DAWN_SENTINEL_STATUE.get() : ModBlocks.WALL_GARGOYLE_STATUE.get();
                CastlePlacer.placeWallStatue(inv, level, chunkBox, px + 2, 4, pz, eastWallStatue, Direction.EAST, StatueRune.YELLOW);
                CastlePlacer.placeWallStatue(inv, level, chunkBox, px - 2, 4, pz, westWallStatue, Direction.WEST, StatueRune.YELLOW);
                CastlePlacer.placeTapestry(inv, level, chunkBox, px, 5, pz + 2, ModBlocks.REGENT_TAPESTRY.get(), Direction.SOUTH);
                CastlePlacer.placeTapestry(inv, level, chunkBox, px, 5, pz - 2, ModBlocks.DAWN_TAPESTRY.get(), Direction.NORTH);
                CastlePlacer.placeSconce(inv, level, chunkBox, px + 2, 3, pz - 1, Direction.EAST);
                CastlePlacer.placeSconce(inv, level, chunkBox, px + 2, 3, pz + 1, Direction.EAST);
                CastlePlacer.placeSconce(inv, level, chunkBox, px - 2, 3, pz - 1, Direction.WEST);
                CastlePlacer.placeSconce(inv, level, chunkBox, px - 2, 3, pz + 1, Direction.WEST);
            }
        }

        CastlePlacer.place(keep, level, chunkBox, random, "keep_hall", 30, 1, 30);
        CastlePlacer.place(keep, level, chunkBox, random, "keep_anchor", 42, 1, 30);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 27, 0, 27, candelabra);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 33, 0, 27, candelabra);

        table(d, 39, 16, 46, 17, 0, true, 11);
        bench(d, 40, 15, 45, 15, 0, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.NORTH);
        bench(d, 40, 18, 45, 18, 0, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.SOUTH);
        rug(d, 38, 14, 47, 19, 0, ModBlocks.DUSK_RUG.get());
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 47, 0, 14, urn);
        cargo(d, 47, 0, 19, 3);

        inlayChamferedPanel(inv, level, chunkBox, 26, 34, 2, 9, 0, thick, worn);
        CastlePlacer.placeStatue(inv, level, chunkBox, 30, 0, 3, ModBlocks.FORGE_COLOSSUS_STATUE.get(), Direction.SOUTH, StatueRune.YELLOW);
        placeOuterWallStatue(inv, level, chunkBox, 30, 6, 1, ModBlocks.WALL_STAG_HERALD_STATUE.get(), Direction.SOUTH, StatueRune.YELLOW);
        placeOuterTapestry(inv, level, chunkBox, 27, 5, 1, ModBlocks.REGENT_TAPESTRY.get(), Direction.SOUTH);
        placeOuterTapestry(inv, level, chunkBox, 33, 5, 1, ModBlocks.REGENT_TAPESTRY.get(), Direction.SOUTH);
        placeOuterSconce(inv, level, chunkBox, 26, 3, 1, Direction.SOUTH);
        placeOuterSconce(inv, level, chunkBox, 34, 3, 1, Direction.SOUTH);
        for (int x : new int[]{28, 29, 31, 32}) {
            placeOuterWeaponRack(inv, level, chunkBox, random, x, 2, 1, Direction.SOUTH);
            placeOuterWeaponRack(inv, level, chunkBox, random, x, 3, 1, Direction.SOUTH);
        }
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 34, 0, 4, Blocks.ANVIL.defaultBlockState());
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 34, 0, 5, Blocks.SMITHING_TABLE.defaultBlockState());
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 34, 0, 6, Blocks.GRINDSTONE.defaultBlockState());
        CastlePlacer.placeLootChest(keep, inv, level, chunkBox, random, 26, 0, 4, Direction.EAST, CastlePlacer.TOWER_ARMORY_LOOT);
        for (int x : new int[]{27, 33}) {
            armorStand(d, x, 0, 7, Direction.SOUTH, x);
        }
        cargo(d, 26, 0, 6, 1);
        cargo(d, 26, 0, 7, 2);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 34, 0, 8, urn);
        rug(d, 28, 5, 32, 9, 0, ModBlocks.REGENT_RUG.get());
        table(d, 28, 6, 32, 6, 0, true, 12);
        CastlePlacer.placeIfAir(inv, level, chunkBox, 30, 2, 6, Blocks.ANVIL.defaultBlockState());
        CastlePlacer.spawnSentinel(inv, level, chunkBox, random, 29, 1, 8, RuneColor.YELLOW);
        CastlePlacer.spawnSentinel(inv, level, chunkBox, random, 31, 1, 8, RuneColor.YELLOW);

        buildRoyalTreasury(keep, inv, d, level, chunkBox, random);

        rug(d, 15, 27, 21, 33, 0, ModBlocks.DUSK_RUG.get());
        table(d, 17, 29, 19, 31, 0, false, 21);
        CastlePlacer.placeIfAir(inv, level, chunkBox, 18, 2, 30, ModBlocks.STAR_ATLAS.get().defaultBlockState());
        bench(d, 16, 29, 16, 31, 0, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.WEST);
        bench(d, 20, 29, 20, 31, 0, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.EAST);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 15, 0, 27, urn);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 21, 0, 33, urn);
        displayCase(d, 15, 0, 33, Direction.EAST, 7);
        displayCase(d, 21, 0, 27, Direction.WEST, 8);
        CastlePlacer.spawnCourtier(inv, level, chunkBox, random, 18, 1, 28);
        CastlePlacer.spawnSentinel(inv, level, chunkBox, random, 18, 1, 33, RuneColor.YELLOW);

        CastlePlacer.placeStatue(inv, level, chunkBox, 3, 0, 18, ModBlocks.CHAINED_PILGRIM_STATUE.get(), Direction.EAST, StatueRune.PINK);
        CastlePlacer.placeLootChest(keep, inv, level, chunkBox, random, 3, 0, 24, Direction.EAST, CastlePlacer.KEEP_LOOT);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 3, 0, 16, candelabra);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 3, 0, 20, candelabra);
        for (int z : new int[]{27, 29, 31}) {
            bench(d, 4, z, 8, z, 0, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.SOUTH);
        }
        rug(d, 2, 15, 9, 21, 0, ModBlocks.REGENT_RUG.get());
        placeOuterWallStatue(inv, level, chunkBox, 1, 5, 24, ModBlocks.WALL_STAG_HERALD_STATUE.get(), Direction.EAST, StatueRune.PINK);
        placeOuterWallStatue(inv, level, chunkBox, 1, 5, 15, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.EAST, StatueRune.YELLOW);
        placeOuterWallStatue(inv, level, chunkBox, 1, 5, 33, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.EAST, StatueRune.YELLOW);
        placeOuterTapestry(inv, level, chunkBox, 1, 4, 19, ModBlocks.CONSTELLATION_TAPESTRY.get(), Direction.EAST);
        placeOuterTapestry(inv, level, chunkBox, 1, 4, 29, ModBlocks.ECLIPSE_TAPESTRY.get(), Direction.EAST);
        for (int z : new int[]{14, 21, 27, 34}) {
            placeOuterSconce(inv, level, chunkBox, 1, 3, z, Direction.EAST);
        }
        for (int z : new int[]{17, 21, 27, 31}) {
            chainedStandard(d, 7, 20, z, 2, 5, ModBlocks.ROSE_STANDARD.get(), Direction.EAST);
        }
        CastlePlacer.spawnFieldweaver(inv, level, chunkBox, random, 6, 1, 24, RuneColor.YELLOW);

        for (int z : new int[]{16, 20, 28, 32}) {
            placeOuterSconce(inv, level, chunkBox, 47, 3, z, Direction.WEST);
        }
        for (int x : new int[]{16, 20, 40, 44}) {
            placeOuterSconce(inv, level, chunkBox, x, 3, 1, Direction.SOUTH);
            placeOuterSconce(inv, level, chunkBox, x, 3, 47, Direction.NORTH);
        }
        for (int[] p : new int[][]{{2, 11}, {2, 37}, {46, 11}, {46, 37}, {15, 2}, {39, 2}, {15, 46}, {39, 46}}) {
            CastlePlacer.placeCornerColumn(inv, level, chunkBox, p[0], 0, p[1], chiseled, brazier);
        }
        for (int[] bay : new int[][]{{14, 22}, {26, 34}}) {
            balcony(d, Direction.WEST, bay[0], bay[1], 9, ModBlocks.ROSE_STANDARD.get(), true);
            balcony(d, Direction.EAST, bay[0], bay[1], 9, ModBlocks.DAWN_STANDARD.get(), false);
        }
        for (int[] bay : new int[][]{{14, 22}, {26, 34}, {38, 46}}) {
            balcony(d, Direction.NORTH, bay[0], bay[1], 9, ModBlocks.REGENT_STANDARD.get(), bay[0] == 26);
            if (bay[0] != 26) balcony(d, Direction.SOUTH, bay[0], bay[1], 9, ModBlocks.DUSK_STANDARD.get(), false);
        }


        for (int[] c : new int[][]{{39, 44}, {40, 45}, {39, 45}, {44, 44}, {45, 45}, {45, 44}}) {
            cargo(d, c[0], 0, c[1], c[0] * 3 + c[1]);
        }
        armorStand(d, 42, 0, 45, Direction.NORTH, 5);
    }

    private static void buildRoyalTreasury(StructurePiece keep, StructurePieceInvoker inv, Deco d, WorldGenLevel level,
                                           BoundingBox chunkBox, RandomSource random) {
        BlockState brick = TFBlocks.CASTLE_BRICK.get().defaultBlockState();
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState pillar = TFBlocks.BOLD_CASTLE_BRICK_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState encasedPillar = TFBlocks.ENCASED_CASTLE_BRICK_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState pinkRune = TFBlocks.PINK_CASTLE_RUNE_BRICK.get().defaultBlockState();
        BlockState stairs = TFBlocks.BOLD_CASTLE_BRICK_STAIRS.get().defaultBlockState();
        BlockState glass = ModBlocks.RUNE_LATTICE_GLASS.get().defaultBlockState();
        BlockState barrier = ModBlocks.RUNE_BARRIER.get().defaultBlockState();
        BlockState bars = Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true);
        BlockState candelabra = ModBlocks.GLOAM_CANDELABRA.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();
        final int zs = 37;

        inlayChamferedPanel(inv, level, chunkBox, 26, 34, 38, 47, 0, thick, worn);

        for (int x : new int[]{25, 35}) {
            for (int z = zs + 1; z <= 47; z++) {
                boolean pier = (z - zs) % 3 == 0;
                d.fill(x, 1, z, x, 19, z, pier ? pillar : brick);
                if (!pier) d.set(x, 10, z, pinkRune);
            }
            d.fill(x, 13, zs + 1, x, 13, 47, boldTile);
            d.fill(x, 7, zs + 1, x, 7, 47, boldTile);
            Direction face = x == 25 ? Direction.WEST : Direction.EAST;
            int ox = x == 25 ? 24 : 36;
            for (int z : new int[]{39, 42, 45}) {
                CastlePlacer.placeTapestry(inv, level, chunkBox, ox, 8, z, ModBlocks.REGENT_TAPESTRY.get(), face);
                CastlePlacer.placeSconce(inv, level, chunkBox, ox, 5, z, face);
            }
        }

        d.fill(26, 1, zs, 34, 19, zs, brick);
        for (int x : new int[]{26, 34}) d.fill(x, 1, zs, x, 19, zs, pillar);
        for (int x : new int[]{28, 32}) d.fill(x, 1, zs, x, 12, zs, pillar);
        d.fill(29, 1, zs, 31, 5, zs, Blocks.AIR.defaultBlockState());
        d.set(29, 5, zs, stairs(stairs, Direction.WEST, true));
        d.set(31, 5, zs, stairs(stairs, Direction.EAST, true));
        d.fill(29, 1, zs, 31, 4, zs, bars);
        d.fill(30, 1, zs, 30, 4, zs, barrier);
        d.set(29, 1, zs, barrier);
        d.set(31, 1, zs, barrier);
        d.set(30, 6, zs, pinkRune);
        d.fill(27, 7, zs, 33, 7, zs, boldTile);
        d.fill(26, 13, zs, 34, 13, zs, boldTile);
        for (int x = 27; x <= 33; x += 2) d.set(x, 13, zs, pinkRune);
        for (int x = 28; x <= 32; x++) {
            for (int y = 8; y <= 12; y++) {
                int dx = Math.abs(x - 30), dy = Math.abs(y - 10);
                if (dx + dy == 3 || (dx + dy == 1)) d.set(x, y, zs, pinkRune);
                else if (dx + dy == 2) d.set(x, y, zs, thick);
            }
        }
        d.set(30, 10, zs, pinkRune);
        for (int x : new int[]{27, 33}) {
            d.set(x, 6, zs - 1, stairs(stairs, Direction.SOUTH, true));
            d.set(x, 2, zs - 1, stairs(stairs, Direction.SOUTH, false));
        }
        CastlePlacer.placeWallStatue(inv, level, chunkBox, 27, 3, zs - 1, ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), Direction.NORTH, StatueRune.PINK);
        CastlePlacer.placeWallStatue(inv, level, chunkBox, 33, 3, zs - 1, ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), Direction.NORTH, StatueRune.PINK);
        for (int y = 14; y <= 19; y++) {
            int inset = (y - 14);
            for (int x = 26; x <= 34; x++) {
                boolean edge = x == 26 + inset || x == 34 - inset;
                if (x < 26 + inset || x > 34 - inset) continue;
                if (edge && y < 19) d.set(x, y, zs - 1, stairs(stairs, x < 30 ? Direction.EAST : Direction.WEST, false));
            }
        }
        d.set(30, 16, zs - 1, Blocks.AIR.defaultBlockState());
        CastlePlacer.placeWallStatue(inv, level, chunkBox, 30, 15, zs - 1, ModBlocks.WALL_STAG_HERALD_STATUE.get(), Direction.NORTH, StatueRune.PINK);
        for (int x : new int[]{27, 33}) standard(d, x, 12, zs - 1, 4, ModBlocks.ROSE_STANDARD.get(), Direction.NORTH);

        inv.tfascension$placeBlock(level, ModBlocks.TREASURY_SEAL.get().defaultBlockState(), 30, 1, zs - 2, chunkBox);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 28, 0, zs - 2, candelabra);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 32, 0, zs - 2, candelabra);
        rug(d, 28, zs - 4, 32, zs - 1, 0, ModBlocks.REGENT_RUG.get());

        CastlePlacer.placeStatue(inv, level, chunkBox, 30, 0, 46, ModBlocks.BELL_SERAPH_STATUE.get(), Direction.NORTH, StatueRune.PINK);
        for (int x = 28; x <= 32; x++) CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, x, 0, 47, boldTile);
        CastlePlacer.placeReliquary(inv, level, chunkBox, 30, 0, 42, Direction.NORTH, SealedReliquaryBlock.Seal.TOWER);
        CastlePlacer.placeLootChest(keep, inv, level, chunkBox, random, 27, 0, 44, Direction.EAST, CastlePlacer.KEEP_TREASURY_LOOT);
        CastlePlacer.placeLootChest(keep, inv, level, chunkBox, random, 33, 0, 44, Direction.WEST, CastlePlacer.KEEP_TREASURY_LOOT);
        for (int z = 39; z <= 47; z++) {
            int h = (z % 3) + 2;
            pile(d, 27, 0, z, ModBlocks.TREASURE_PILE.get(), h);
            pile(d, 33, 0, z, ModBlocks.TREASURE_PILE.get(), 5 - h + 1);
        }
        pile(d, 29, 0, 45, ModBlocks.TREASURE_PILE.get(), 2);
        pile(d, 31, 0, 45, ModBlocks.TREASURE_PILE.get(), 3);
        displayCase(d, 28, 0, 40, Direction.EAST, 31);
        displayCase(d, 32, 0, 40, Direction.WEST, 32);
        displayCase(d, 28, 0, 43, Direction.EAST, 33);
        displayCase(d, 32, 0, 43, Direction.WEST, 34);
        inv.tfascension$placeBlock(level, ModBlocks.GLOAMSTEEL_BLOCK.get().defaultBlockState(), 27, 1, 46, chunkBox);
        inv.tfascension$placeBlock(level, ModBlocks.BELL_BRONZE_BLOCK.get().defaultBlockState(), 33, 1, 46, chunkBox);
        CastlePlacer.placeTapestry(inv, level, chunkBox, 28, 4, 47, ModBlocks.ECLIPSE_TAPESTRY.get(), Direction.NORTH);
        CastlePlacer.placeTapestry(inv, level, chunkBox, 32, 4, 47, ModBlocks.ECLIPSE_TAPESTRY.get(), Direction.NORTH);
        CastlePlacer.placeSconce(inv, level, chunkBox, 27, 4, 42, Direction.EAST);
        CastlePlacer.placeSconce(inv, level, chunkBox, 33, 4, 42, Direction.WEST);
        chandelier(d, 30, 20, 43, 8);
        for (int z : new int[]{40, 45}) standard(d, 30, 19, z, 5, ModBlocks.ROSE_STANDARD.get(), Direction.NORTH);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 29, 0, 39, urn);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 31, 0, 39, urn);
    }


    private static void buildAtriumCourt(StructurePiece keep, StructurePieceInvoker inv, Deco d, WorldGenLevel level,
                                         BoundingBox chunkBox, RandomSource random) {
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState rimStair = TFBlocks.CASTLE_BRICK_STAIRS.get().defaultBlockState();
        BlockState mossy = TFBlocks.MOSSY_CASTLE_BRICK.get().defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        final int fy = 20;

        for (int x = 18; x <= 30; x++) {
            for (int z = 18; z <= 30; z++) {
                int dx = Math.abs(x - 24), dz = Math.abs(z - 24);
                boolean in = Math.max(dx, dz) <= 5 && dx + dz <= 8;
                if (!in) continue;
                boolean outerNeighbor = false;
                for (int[] o : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    int nx = Math.abs(x + o[0] - 24), nz = Math.abs(z + o[1] - 24);
                    if (!(Math.max(nx, nz) <= 5 && nx + nz <= 8)) outerNeighbor = true;
                }
                if (outerNeighbor) {
                    Direction out = dx >= dz ? (x > 24 ? Direction.EAST : Direction.WEST) : (z > 24 ? Direction.SOUTH : Direction.NORTH);
                    boolean chamfer = dx + dz == 8;
                    d.set(x, fy + 1, z, chamfer ? thick : stairs(rimStair, out.getOpposite(), true));
                } else if (Math.max(dx, dz) >= 3) {
                    d.set(x, fy, z, mossy);
                    d.set(x, fy + 1, z, water);
                }
            }
        }
        for (int[] lp : new int[][]{{21, 19}, {27, 29}, {19, 26}, {29, 22}, {26, 20}}) {
            if (d.get(lp[0], fy + 1, lp[1]).is(Blocks.WATER)) d.setIfAir(lp[0], fy + 2, lp[1], Blocks.LILY_PAD.defaultBlockState());
        }
        for (int[] c : new int[][]{{20, 20}, {28, 20}, {20, 28}, {28, 28}}) {
            int px = c[0] + (c[0] < 24 ? -1 : 1) * 0, pz = c[1];
            if (!d.isAir(px, fy + 1, pz)) potted(d, px, fy + 2, pz, px * 7 + pz);
        }
        for (int x = 15; x <= 32; x++) {
            for (int z = 15; z <= 33; z++) {
                int dx = Math.abs(x - 24), dz = Math.abs(z - 24);
                if (Math.max(dx, dz) == 7 && (x + z) % 2 == 0) {
                    CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, x, fy, z, boldTile);
                } else if (Math.max(dx, dz) == 6) {
                    CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, x, fy, z, worn);
                }
            }
        }
        BlockState pew = TFBlocks.DARK_STAIRS.get().defaultBlockState();
        bench(d, 16, 21, 16, 27, fy, pew, Direction.WEST);
        bench(d, 31, 23, 31, 25, fy, pew, Direction.EAST);
        bench(d, 21, 16, 27, 16, fy, pew, Direction.NORTH);
        bench(d, 21, 32, 27, 32, fy, pew, Direction.SOUTH);
        for (int[] lp : new int[][]{{16, 19}, {16, 29}, {31, 22}, {31, 26}, {19, 16}, {29, 16}, {19, 32}, {29, 32}}) {
            lampPost(d, lp[0], fy, lp[1], fireflyJar());
        }
        for (int[] c : new int[][]{{15, 15}, {30, 15}, {15, 33}, {30, 33}}) {
            if (d.floorAndAir(c[0], fy, c[1])) {
                d.set(c[0], fy + 1, c[1], darkSlabTop());
                potted(d, c[0], fy + 2, c[1], c[0] + c[1]);
            }
        }

        for (int z : new int[]{15, 17, 19, 21, 27, 29, 31, 33}) {
            standard(d, 12, 29, z, 4, (z / 2) % 2 == 0 ? ModBlocks.DUSK_STANDARD.get() : ModBlocks.REGENT_STANDARD.get(), Direction.EAST);
        }
        for (int x : new int[]{15, 17, 19, 21, 27, 29, 31, 33}) {
            standard(d, x, 29, 12, 4, (x / 2) % 2 == 0 ? ModBlocks.DUSK_STANDARD.get() : ModBlocks.REGENT_STANDARD.get(), Direction.SOUTH);
            standard(d, x, 29, 36, 4, (x / 2) % 2 == 0 ? ModBlocks.DUSK_STANDARD.get() : ModBlocks.REGENT_STANDARD.get(), Direction.NORTH);
        }
        standard(d, 24, 39, 18, 8, ModBlocks.REGENT_STANDARD.get(), Direction.EAST);
        standard(d, 24, 39, 30, 8, ModBlocks.REGENT_STANDARD.get(), Direction.EAST);
        standard(d, 18, 39, 24, 8, ModBlocks.DUSK_STANDARD.get(), Direction.SOUTH);
        standard(d, 30, 39, 24, 8, ModBlocks.DUSK_STANDARD.get(), Direction.SOUTH);
        standard(d, 36, 39, 18, 7, ModBlocks.DAWN_STANDARD.get(), Direction.EAST);
        standard(d, 36, 39, 30, 7, ModBlocks.DAWN_STANDARD.get(), Direction.EAST);
        for (int[] ch : new int[][]{{18, 18}, {30, 18}, {18, 30}, {30, 30}}) {
            chandelier(d, ch[0], 40, ch[1], 6);
        }
        for (int pz : new int[]{12, 24, 36}) {
            CastlePlacer.placeSconce(inv, level, chunkBox, 26, 23, pz, Direction.EAST);
            CastlePlacer.placeSconce(inv, level, chunkBox, 22, 23, pz, Direction.WEST);
        }
        CastlePlacer.spawnWisp(inv, level, chunkBox, random, 20, 26, 20);
        CastlePlacer.spawnWisp(inv, level, chunkBox, random, 28, 27, 28);
        CastlePlacer.spawnCourtier(inv, level, chunkBox, random, 24, 21, 15);
    }


    private static void buildLibrary(StructurePiece keep, StructurePieceInvoker inv, Deco d, WorldGenLevel level,
                                     BoundingBox chunkBox, RandomSource random) {
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState glass = ModBlocks.RUNE_LATTICE_GLASS.get().defaultBlockState();
        BlockState candelabra = ModBlocks.GLOAM_CANDELABRA.get().defaultBlockState();
        final int fy = 20;

        inlayChamferedPanel(inv, level, chunkBox, 3, 11, 6, 21, fy, thick, worn);
        inlayChamferedPanel(inv, level, chunkBox, 14, 22, 3, 11, fy, thick, worn);

        for (int x : new int[]{8, 9, 10, 14, 15, 16, 17, 18, 19, 20, 21}) {
            if (!d.nearDoor(x, fy + 1, 1, x, fy + 7, 1, 2)) bookcase(d, x, 1, x, 1, fy, 7, true, 101);
        }
        for (int z : new int[]{8, 9, 10, 14, 15, 16, 17, 18, 19, 20, 21}) {
            if (!d.nearDoor(1, fy + 1, z, 1, fy + 7, z, 2)) bookcase(d, 1, z, 1, z, fy, 7, true, 102);
        }
        for (int z : new int[]{15, 18}) bookcase(d, 3, z, 8, z, fy, 5, true, 103 + z);
        for (int x : new int[]{16, 19}) bookcase(d, x, 3, x, 7, fy, 5, true, 107 + x);
        CastlePlacer.placeLadder(inv, level, chunkBox, 2, fy + 1, 16, Direction.EAST);
        for (int y = fy + 1; y <= fy + 6; y++) {
            CastlePlacer.placeLadder(inv, level, chunkBox, 2, y, 16, Direction.EAST);
            CastlePlacer.placeLadder(inv, level, chunkBox, 17, y, 2, Direction.SOUTH);
        }
        for (int x : new int[]{6, 7, 16, 17, 18}) {
            CastlePlacer.replaceWallWindow(inv, level, chunkBox, x, 28, 0, glass);
        }
        for (int z : new int[]{6, 7, 16, 17, 18}) {
            CastlePlacer.replaceWallWindow(inv, level, chunkBox, 0, 28, z, glass);
        }
        rug(d, 4, 8, 10, 12, fy, ModBlocks.REGENT_RUG.get());
        table(d, 5, 10, 9, 10, fy, true, 120);
        bench(d, 6, 9, 8, 9, fy, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.NORTH);
        bench(d, 6, 11, 8, 11, fy, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.SOUTH);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 10, fy, 8, Blocks.LECTERN.defaultBlockState());
        CastlePlacer.placeCornerColumn(inv, level, chunkBox, 10, fy, 12, TFBlocks.CANOPY_BOOKSHELF.get().defaultBlockState(), ModBlocks.STAR_ATLAS.get().defaultBlockState());
        rug(d, 14, 8, 22, 11, fy, ModBlocks.DUSK_RUG.get());
        table(d, 18, 9, 21, 9, fy, true, 121);
        bench(d, 19, 10, 20, 10, fy, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.SOUTH);
        CastlePlacer.placeStatue(inv, level, chunkBox, 21, fy, 4, ModBlocks.TWILIGHT_OWL_STATUE.get(), Direction.WEST, StatueRune.BLUE);
        decor(d, 22, fy, 7, ModBlocks.SCROLL_PILE.get(), Direction.WEST);
        decor(d, 14, fy, 11, ModBlocks.BOOK_STACK.get(), Direction.NORTH);
        decor(d, 3, fy, 13, ModBlocks.BOOK_STACK.get(), Direction.EAST);
        decor(d, 11, fy, 20, ModBlocks.SCROLL_PILE.get(), Direction.WEST);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 11, fy, 14, candelabra);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 14, fy, 4, candelabra);
        placeOuterWallStatue(inv, level, chunkBox, 12, 25, 1, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.SOUTH, StatueRune.BLUE);
        placeOuterWallStatue(inv, level, chunkBox, 1, 25, 12, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.EAST, StatueRune.BLUE);
        placeOuterSconce(inv, level, chunkBox, 11, 24, 1, Direction.SOUTH);
        placeOuterSconce(inv, level, chunkBox, 13, 24, 1, Direction.SOUTH);
        placeOuterSconce(inv, level, chunkBox, 1, 24, 11, Direction.EAST);
        placeOuterSconce(inv, level, chunkBox, 1, 24, 13, Direction.EAST);
        CastlePlacer.placeLootChest(keep, inv, level, chunkBox, random, 7, fy, 2, Direction.SOUTH, CastlePlacer.TOWER_ARCHIVE_LOOT);
        CastlePlacer.placeLootChest(keep, inv, level, chunkBox, random, 2, fy, 20, Direction.EAST, CastlePlacer.TOWER_ARCHIVE_LOOT);
        for (int[] l : new int[][]{{6, 16}, {6, 19}, {13, 5}, {18, 5}, {7, 7}}) {
            hangingLantern(d, l[0], 30, l[1], 1, lanternHanging());
        }
        chandelier(d, 7, 30, 10, 2);
        chandelier(d, 18, 30, 8, 2);
        CastlePlacer.spawnFieldweaver(inv, level, chunkBox, random, 16, 21, 9, RuneColor.BLUE);
        CastlePlacer.spawnWisp(inv, level, chunkBox, random, 9, 24, 17);
    }


    private static void buildCouncilHall(StructurePiece keep, StructurePieceInvoker inv, Deco d, WorldGenLevel level,
                                         BoundingBox chunkBox, RandomSource random) {
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState boldStairs = TFBlocks.BOLD_CASTLE_BRICK_STAIRS.get().defaultBlockState();
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();
        final int fy = 20;

        inlayChamferedPanel(inv, level, chunkBox, 3, 11, 27, 44, fy, thick, worn);
        rug(d, 4, 28, 10, 42, fy, ModBlocks.REGENT_RUG.get());
        table(d, 6, 30, 8, 39, fy, false, 130);
        for (int z = 31; z <= 38; z += 2) {
            CastlePlacer.placeStair(inv, level, chunkBox, 5, fy + 1, z, boldStairs, Direction.WEST);
            CastlePlacer.placeStair(inv, level, chunkBox, 9, fy + 1, z, boldStairs, Direction.EAST);
        }
        for (int x = 5; x <= 9; x++) CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, x, fy, 42, TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState());
        CastlePlacer.placeStair(inv, level, chunkBox, 7, fy + 2, 42, boldStairs, Direction.SOUTH);
        d.setIfAir(7, fy + 3, 43, TFBlocks.BOLD_CASTLE_BRICK_PILLAR.get().defaultBlockState());
        for (int x : new int[]{5, 9}) standard(d, x, 29, 44, 5, ModBlocks.REGENT_STANDARD.get(), Direction.NORTH);
        standard(d, 7, 29, 45, 3, ModBlocks.REGENT_STANDARD.get(), Direction.NORTH);
        CastlePlacer.placeCornerColumn(inv, level, chunkBox, 4, fy, 43, chiseled, brazier);
        CastlePlacer.placeCornerColumn(inv, level, chunkBox, 10, fy, 43, chiseled, brazier);
        for (int z : new int[]{29, 33, 37}) displayCase(d, 2, fy, z, Direction.EAST, 140 + z);
        bookcase(d, 11, 28, 11, 29, fy, 3, true, 131);
        bookcase(d, 11, 40, 11, 41, fy, 3, true, 132);
        CastlePlacer.placeLootChest(keep, inv, level, chunkBox, random, 2, fy, 31, Direction.EAST, CastlePlacer.KEEP_LOOT);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 2, fy, 27, urn);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 2, fy, 40, urn);
        placeOuterWallStatue(inv, level, chunkBox, 1, 25, 35, ModBlocks.WALL_STAG_HERALD_STATUE.get(), Direction.EAST, StatueRune.BLUE);
        placeOuterTapestry(inv, level, chunkBox, 1, 24, 30, ModBlocks.REGENT_TAPESTRY.get(), Direction.EAST);
        placeOuterTapestry(inv, level, chunkBox, 1, 24, 40, ModBlocks.ECLIPSE_TAPESTRY.get(), Direction.EAST);
        placeOuterTapestry(inv, level, chunkBox, 10, 24, 47, ModBlocks.ECLIPSE_TAPESTRY.get(), Direction.NORTH);
        placeOuterTapestry(inv, level, chunkBox, 16, 24, 47, ModBlocks.REGENT_TAPESTRY.get(), Direction.NORTH);
        placeOuterSconce(inv, level, chunkBox, 1, 23, 28, Direction.EAST);
        placeOuterSconce(inv, level, chunkBox, 1, 23, 33, Direction.EAST);
        placeOuterSconce(inv, level, chunkBox, 1, 23, 38, Direction.EAST);
        placeOuterSconce(inv, level, chunkBox, 13, 23, 47, Direction.NORTH);
        chandelier(d, 7, 30, 32, 2);
        chandelier(d, 7, 30, 38, 2);
        rug(d, 14, 39, 21, 45, fy, ModBlocks.DUSK_RUG.get());
        table(d, 16, 41, 19, 42, fy, true, 133);
        bench(d, 17, 43, 18, 43, fy, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.SOUTH);
        bookcase(d, 14, 46, 21, 46, fy, 6, true, 134);
        armorStand(d, 22, fy, 40, Direction.WEST, 135);
        displayCase(d, 22, fy, 43, Direction.WEST, 136);
        hangingLantern(d, 18, 30, 39, 1, lanternHanging());
        CastlePlacer.spawnCourtier(inv, level, chunkBox, random, 7, 21, 34);
        CastlePlacer.spawnCourtier(inv, level, chunkBox, random, 17, 21, 39);
        CastlePlacer.spawnSentinel(inv, level, chunkBox, random, 4, 21, 36, RuneColor.BLUE);
        for (int[] c : new int[][]{{2, 2}, {2, 45}, {45, 2}, {45, 45}}) {
            CastlePlacer.placeCornerColumn(inv, level, chunkBox, c[0], fy, c[1], chiseled, brazier);
        }
    }


    private static void buildNorthHallOfRelics(StructurePiece keep, StructurePieceInvoker inv, Deco d, WorldGenLevel level,
                                               BoundingBox chunkBox, RandomSource random) {
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState candelabra = ModBlocks.GLOAM_CANDELABRA.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();
        final int fy = 20;

        inlayChamferedPanel(inv, level, chunkBox, 26, 34, 2, 10, fy, thick, worn);
        rug(d, 29, 2, 31, 10, fy, ModBlocks.REGENT_RUG.get());
        CastlePlacer.placeStatue(inv, level, chunkBox, 30, fy, 3, ModBlocks.DAWN_GUARDIAN_STATUE.get(), Direction.SOUTH, StatueRune.BLUE);
        CastlePlacer.placeChronicleLectern(inv, level, chunkBox, 30, 21, 6, Direction.SOUTH, 6);
        for (int z : new int[]{3, 5, 7, 9}) {
            displayCase(d, 27, fy, z, Direction.EAST, 200 + z);
            displayCase(d, 33, fy, z, Direction.WEST, 210 + z);
        }
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 28, fy, 6, candelabra);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 32, fy, 6, candelabra);
        placeOuterTapestry(inv, level, chunkBox, 28, 24, 1, ModBlocks.ECLIPSE_TAPESTRY.get(), Direction.SOUTH);
        placeOuterTapestry(inv, level, chunkBox, 32, 24, 1, ModBlocks.DAWN_TAPESTRY.get(), Direction.SOUTH);
        placeOuterSconce(inv, level, chunkBox, 26, 23, 1, Direction.SOUTH);
        placeOuterSconce(inv, level, chunkBox, 34, 23, 1, Direction.SOUTH);
        for (int x : new int[]{27, 33}) standard(d, x, 29, 2, 4, ModBlocks.DUSK_STANDARD.get(), Direction.SOUTH);
        chandelier(d, 30, 30, 7, 2);
        CastlePlacer.spawnWisp(inv, level, chunkBox, random, 30, 23, 8);

        rug(d, 37, 2, 43, 8, fy, ModBlocks.DUSK_RUG.get());
        for (int z : new int[]{3, 6}) {
            table(d, 38, z, 41, z, fy, true, 220 + z);
            bench(d, 39, z + 1, 40, z + 1, fy, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.SOUTH);
        }
        bookcase(d, 37, 1, 43, 1, fy, 5, true, 225);
        decor(d, 43, fy, 4, ModBlocks.SCROLL_PILE.get(), Direction.WEST);
        decor(d, 43, fy, 7, ModBlocks.BOOK_STACK.get(), Direction.WEST);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 36, fy, 8, urn);
        hangingLantern(d, 40, 30, 5, 2, lanternHanging());
    }


    private static void buildSouthReliquaryAndBarracks(StructurePiece keep, StructurePieceInvoker inv, Deco d, WorldGenLevel level,
                                                       BoundingBox chunkBox, RandomSource random) {
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        final int fy = 20;

        inlayChamferedPanel(inv, level, chunkBox, 26, 34, 39, 46, fy, thick, worn);
        CastlePlacer.placeReliquary(inv, level, chunkBox, 30, fy, 43, Direction.NORTH, SealedReliquaryBlock.Seal.TOWER);
        rug(d, 28, 40, 32, 46, fy, ModBlocks.REGENT_RUG.get());
        placeOuterWeaponRack(inv, level, chunkBox, random, 27, 22, 47, Direction.NORTH);
        placeOuterWeaponRack(inv, level, chunkBox, random, 33, 22, 47, Direction.NORTH);
        placeOuterWallStatue(inv, level, chunkBox, 30, 24, 47, ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), Direction.NORTH, StatueRune.BLUE);
        CastlePlacer.placeCornerColumn(inv, level, chunkBox, 27, fy, 41, chiseled, brazier);
        CastlePlacer.placeCornerColumn(inv, level, chunkBox, 33, fy, 41, chiseled, brazier);
        for (int z : new int[]{43, 45}) {
            displayCase(d, 27, fy, z, Direction.EAST, 300 + z);
            displayCase(d, 33, fy, z, Direction.WEST, 310 + z);
        }
        placeOuterSconce(inv, level, chunkBox, 28, 23, 47, Direction.NORTH);
        placeOuterSconce(inv, level, chunkBox, 32, 23, 47, Direction.NORTH);
        for (int x : new int[]{27, 33}) standard(d, x, 29, 46, 4, ModBlocks.ROSE_STANDARD.get(), Direction.NORTH);
        chandelier(d, 30, 30, 42, 2);
        CastlePlacer.spawnSentinel(inv, level, chunkBox, random, 28, 21, 39, RuneColor.BLUE);
        CastlePlacer.spawnFieldweaver(inv, level, chunkBox, random, 32, 21, 39, RuneColor.BLUE);

        for (int x : new int[]{38, 40, 42}) {
            bed(d, x, fy, 46, Direction.SOUTH, Blocks.BLUE_BED);
            CastlePlacer.placeLootChest(keep, inv, level, chunkBox, random, x, fy, 44, Direction.NORTH, CastlePlacer.TOWER_ARMORY_LOOT);
        }
        for (int x : new int[]{39, 41, 43}) armorStand(d, x, fy, 46, Direction.NORTH, 330 + x);
        cargo(d, 44, fy, 41, 341);
        cargo(d, 44, fy, 42, 342);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 38, fy, 41, Blocks.GRINDSTONE.defaultBlockState());
        rug(d, 38, 40, 43, 43, fy, ModBlocks.DUSK_RUG.get());
        hangingLantern(d, 41, 30, 42, 2, lanternHanging());
    }


    private static void buildEastMezzanine(StructurePiece keep, StructurePieceInvoker inv, Deco d, WorldGenLevel level,
                                           BoundingBox chunkBox, RandomSource random) {
        final int fy = 25;
        rug(d, 40, 16, 45, 32, fy, ModBlocks.DUSK_RUG.get());
        for (int z : new int[]{17, 20, 28, 31}) {
            placeOuterWeaponRack(inv, level, chunkBox, random, 47, 27, z, Direction.WEST);
        }
        for (int z : new int[]{18, 30}) {
            bench(d, 46, z - 1, 46, z + 1, fy, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.EAST);
        }
        for (int z : new int[]{22, 26}) armorStand(d, 46, fy, z, Direction.WEST, 400 + z);
        CastlePlacer.placeWallStatue(inv, level, chunkBox, 47, 27, 24, ModBlocks.WALL_STAG_HERALD_STATUE.get(), Direction.WEST, StatueRune.BLUE);
        for (int[] c : new int[][]{{39, 14}, {39, 34}}) {
            lampPost(d, c[0], fy, c[1], lantern());
        }
        decor(d, 44, fy, 24, ModBlocks.TELESCOPE.get(), Direction.EAST);
        for (int z : new int[]{18, 30}) chandelier(d, 42, 40, z, 9);
        for (int z : new int[]{15, 33}) standard(d, 47, 37, z, 6, ModBlocks.DAWN_STANDARD.get(), Direction.WEST);
        CastlePlacer.spawnSentinel(inv, level, chunkBox, random, 42, 26, 24, RuneColor.BLUE);
    }


    private static void buildUpperGalleries(StructurePiece keep, StructurePieceInvoker inv, Deco d, WorldGenLevel level,
                                            BoundingBox chunkBox, RandomSource random) {
        BlockState thick = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState worn = TFBlocks.WORN_CASTLE_BRICK.get().defaultBlockState();
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState blueRune = TFBlocks.BLUE_CASTLE_RUNE_BRICK.get().defaultBlockState();
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState candelabra = ModBlocks.GLOAM_CANDELABRA.get().defaultBlockState();
        BlockState urn = ModBlocks.CASTLE_URN.get().defaultBlockState();
        BlockState glass = ModBlocks.RUNE_LATTICE_GLASS.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        BlockState chiseled = ModBlocks.CHISELED_GLOAM_BRICKS.get().defaultBlockState();
        final int fy = 30;

        for (int x = 1; x <= 11; x++) {
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, x, fy, 23, thick);
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, x, fy, 25, thick);
            CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, x, fy, 24, (x % 2 == 0) ? blueRune : worn);
        }
        CastlePlacer.place(keep, level, chunkBox, random, "keep_blue_gate", 6, 31, 24);
        CastlePlacer.placeStatue(inv, level, chunkBox, 8, fy, 18, ModBlocks.DAWN_GUARDIAN_STATUE.get(), Direction.WEST, StatueRune.BLUE);
        CastlePlacer.placeStatue(inv, level, chunkBox, 8, fy, 30, ModBlocks.DAWN_GUARDIAN_STATUE.get(), Direction.WEST, StatueRune.BLUE);
        placeOuterWallStatue(inv, level, chunkBox, 1, 34, 18, ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), Direction.EAST, StatueRune.BLUE);
        placeOuterWallStatue(inv, level, chunkBox, 1, 34, 30, ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), Direction.EAST, StatueRune.BLUE);
        for (int z : new int[]{15, 21, 27, 33}) {
            placeOuterTapestry(inv, level, chunkBox, 1, 34, z, ModBlocks.CONSTELLATION_TAPESTRY.get(), Direction.EAST);
            placeOuterSconce(inv, level, chunkBox, 1, 33, z - 1, Direction.EAST);
        }
        for (int z : new int[]{16, 20, 28, 32}) chainedStandard(d, 6, 40, z, 1, 6, ModBlocks.DUSK_STANDARD.get(), Direction.EAST);
        for (int z : new int[]{8, 11}) {
            bed(d, 2, fy, z, Direction.WEST, Blocks.BLUE_BED);
            CastlePlacer.placeLootChest(keep, inv, level, chunkBox, random, 4, fy, z, Direction.EAST, CastlePlacer.TOWER_ARMORY_LOOT);
        }
        for (int z : new int[]{9, 10, 12, 13}) placeOuterWeaponRack(inv, level, chunkBox, random, 1, 32, z, Direction.EAST);
        armorStand(d, 9, fy, 8, Direction.SOUTH, 501);
        armorStand(d, 9, fy, 10, Direction.SOUTH, 502);
        table(d, 6, 14, 9, 14, fy, true, 503);
        bench(d, 7, 13, 8, 13, fy, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.NORTH);
        for (int[] c : new int[][]{{2, 36}, {2, 37}, {3, 36}, {2, 41}, {3, 42}, {2, 42}, {10, 43}, {11, 43}}) {
            cargo(d, c[0], fy, c[1], 510 + c[0] * 3 + c[1]);
        }
        for (int z : new int[]{38, 39, 40}) placeOuterWeaponRack(inv, level, chunkBox, random, 1, 32, z, Direction.EAST);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 6, fy, 40, Blocks.GRINDSTONE.defaultBlockState());
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 7, fy, 40, Blocks.SMITHING_TABLE.defaultBlockState());
        armorStand(d, 9, fy, 38, Direction.NORTH, 520);
        armorStand(d, 9, fy, 40, Direction.NORTH, 521);
        CastlePlacer.placeCornerColumn(inv, level, chunkBox, 6, fy, 36, chiseled, brazier);
        CastlePlacer.placeCornerColumn(inv, level, chunkBox, 6, fy, 12, chiseled, brazier);
        CastlePlacer.spawnSentinel(inv, level, chunkBox, random, 5, 31, 38, RuneColor.BLUE);

        CastlePlacer.placeCornerColumn(inv, level, chunkBox, 24, fy, 5, boldTile, ModBlocks.STAR_ATLAS.get().defaultBlockState());
        CastlePlacer.placeLootChest(keep, inv, level, chunkBox, random, 18, fy, 3, Direction.SOUTH, CastlePlacer.TOWER_OBSERVATORY_LOOT);
        for (int x : new int[]{18, 24, 30}) {
            CastlePlacer.replaceWallWindow(inv, level, chunkBox, x, 35, 0, glass);
            CastlePlacer.replaceWallWindow(inv, level, chunkBox, x, 36, 0, glass);
            CastlePlacer.replaceWallWindow(inv, level, chunkBox, x, 37, 0, glass);
        }
        decor(d, 24, fy, 2, ModBlocks.TELESCOPE.get(), Direction.NORTH);
        for (int x : new int[]{15, 16, 20, 21, 22, 26, 27, 28, 32, 33}) bookcase(d, x, 1, x, 1, fy, 4, true, 600 + x);
        rug(d, 15, 4, 33, 9, fy, ModBlocks.DUSK_RUG.get());
        table(d, 16, 7, 21, 8, fy, true, 610);
        table(d, 27, 7, 32, 8, fy, true, 611);
        bench(d, 17, 9, 20, 9, fy, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.SOUTH);
        bench(d, 28, 9, 31, 9, fy, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.SOUTH);
        d.setIfAir(18, fy + 2, 7, ModBlocks.STAR_ATLAS.get().defaultBlockState());
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 14, fy, 3, urn);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 34, fy, 3, urn);
        placeOuterWallStatue(inv, level, chunkBox, 24, 35, 1, ModBlocks.WALL_GARGOYLE_STATUE.get(), Direction.SOUTH, StatueRune.BLUE);
        placeOuterTapestry(inv, level, chunkBox, 21, 34, 1, ModBlocks.CONSTELLATION_TAPESTRY.get(), Direction.SOUTH);
        placeOuterTapestry(inv, level, chunkBox, 27, 34, 1, ModBlocks.CONSTELLATION_TAPESTRY.get(), Direction.SOUTH);
        placeOuterSconce(inv, level, chunkBox, 17, 33, 1, Direction.SOUTH);
        placeOuterSconce(inv, level, chunkBox, 31, 33, 1, Direction.SOUTH);
        for (int x : new int[]{19, 29}) chandelier(d, x, 40, 6, 3);
        CastlePlacer.spawnWisp(inv, level, chunkBox, random, 24, 34, 6);

        CastlePlacer.placeCornerColumn(inv, level, chunkBox, 24, fy, 45, boldTile, ModBlocks.ECHO_BELL.get().defaultBlockState());
        for (int x = 21; x <= 27; x++) CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, x, fy, 46, boldTile);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 22, fy, 45, candelabra);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 26, fy, 45, candelabra);
        for (int z : new int[]{40, 42}) {
            bench(d, 16, z, 21, z, fy, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.NORTH);
            bench(d, 27, z, 32, z, fy, TFBlocks.DARK_STAIRS.get().defaultBlockState(), Direction.NORTH);
        }
        rug(d, 22, 38, 26, 44, fy, ModBlocks.REGENT_RUG.get());
        d.fillIfAir(15, 39, 39, 33, 39, 39, darkLog(Direction.Axis.X));
        for (int x = 16; x <= 32; x += 4) {
            d.setIfAir(x, 38, 39, chain());
            d.setIfAir(x, 37, 39, Blocks.BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING));
        }
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 15, fy, 45, urn);
        CastlePlacer.placeIfFloorAndAir(inv, level, chunkBox, 33, fy, 45, urn);
        placeOuterWallStatue(inv, level, chunkBox, 24, 35, 47, ModBlocks.WALL_STAG_HERALD_STATUE.get(), Direction.NORTH, StatueRune.BLUE);
        placeOuterTapestry(inv, level, chunkBox, 20, 34, 47, ModBlocks.DAWN_TAPESTRY.get(), Direction.NORTH);
        placeOuterTapestry(inv, level, chunkBox, 28, 34, 47, ModBlocks.DAWN_TAPESTRY.get(), Direction.NORTH);
        placeOuterSconce(inv, level, chunkBox, 17, 33, 47, Direction.NORTH);
        placeOuterSconce(inv, level, chunkBox, 31, 33, 47, Direction.NORTH);
        for (int x : new int[]{18, 30}) standard(d, x, 39, 46, 5, ModBlocks.ROSE_STANDARD.get(), Direction.NORTH);
        CastlePlacer.spawnCourtier(inv, level, chunkBox, random, 24, 31, 41);

        for (int z : new int[]{12, 36}) {
            for (int x : new int[]{18, 30}) {
                CastlePlacer.placeIfAir(inv, level, chunkBox, x, 32, z, lamp);
            }
        }
        for (int z : new int[]{18, 30}) CastlePlacer.placeIfAir(inv, level, chunkBox, 12, 32, z, lamp);
    }


    private static void buildRoof(Deco d, StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox) {
        BlockState boldTile = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState wallPost = ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true);
        BlockState lamp = ModBlocks.DAWN_LAMP.get().defaultBlockState();
        BlockState brazier = ModBlocks.EMBER_BRAZIER.get().defaultBlockState();
        final int fy = 40;
        if (!d.floorAndAir(24, fy, 24) && d.inside(24, fy + 1, 24)) {
            return;
        }
        for (int[] pyre : new int[][]{{8, 8}, {40, 8}, {8, 40}, {40, 40}}) {
            if (CastlePlacer.hasFloorAndAir(inv, level, chunkBox, pyre[0], fy, pyre[1])) {
                CastlePlacer.placeCornerColumn(inv, level, chunkBox, pyre[0], fy, pyre[1], boldTile, brazier);
                for (int[] off : new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
                    CastlePlacer.placeCornerColumn(inv, level, chunkBox, pyre[0] + off[0], fy, pyre[1] + off[1], wallPost, lamp);
                }
            }
        }
    }

    private static void balcony(Deco d, Direction wall, int from, int to, int y, Block banner, boolean standards) {
        Direction in = wall.getOpposite();
        for (int a = from; a <= to; a++) {
            for (int k = 0; k <= 2; k++) {
                int x, z;
                if (wall.getAxis() == Direction.Axis.X) {
                    x = (wall == Direction.WEST ? 1 : 47) + in.getStepX() * k;
                    z = a;
                } else {
                    x = a;
                    z = (wall == Direction.NORTH ? 1 : 47) + in.getStepZ() * k;
                }
                if (!d.isAir(x, y, z) || !d.isAir(x, y + 1, z)) continue;
                d.set(x, y, z, k == 2 ? darkPlanks() : darkSlabTop());
                if (k == 2) {
                    d.setIfAir(x, y + 1, z, darkFence());
                    if (standards && (a - from) % 4 == 2) standard(d, x, y - 1, z, 3, banner, in);
                } else if ((a - from) % 3 == 0) {
                    d.setIfAir(x, y - 1, z, stairs(darkStairs(), wall, true));
                } else if (k == 1 && (a - from) % 3 == 1) {
                    d.setIfAir(x, y - 1, z, lanternHanging());
                }
            }
        }
    }

    static void bed(Deco d, int x, int floorY, int z, Direction headLocal, Block bedBlock) {
        int fx = x - headLocal.getStepX(), fz = z - headLocal.getStepZ();
        if (!d.floorAndAir(x, floorY, z) || !d.floorAndAir(fx, floorY, fz)) return;
        BlockState head = bedBlock.defaultBlockState().setValue(BedBlock.FACING, headLocal).setValue(BedBlock.PART, BedPart.HEAD);
        BlockState foot = bedBlock.defaultBlockState().setValue(BedBlock.FACING, headLocal).setValue(BedBlock.PART, BedPart.FOOT);
        d.set(x, floorY + 1, z, head);
        d.set(fx, floorY + 1, fz, foot);
    }


    private static void placeOuterWallStatue(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                             int lx, int ly, int lz, Block block, Direction localFacing, StatueRune rune) {
        CastlePlacer.placeWallStatue(inv, level, chunkBox, lx, ly, lz, block, localFacing, rune, true);
    }

    private static void placeOuterTapestry(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                           int lx, int lowerY, int lz, Block block, Direction localFacing) {
        CastlePlacer.placeTapestry(inv, level, chunkBox, lx, lowerY, lz, block, localFacing, true);
    }

    private static void placeOuterSconce(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                         int lx, int ly, int lz, Direction localFacing) {
        CastlePlacer.placeSconce(inv, level, chunkBox, lx, ly, lz, localFacing, true);
    }

    private static void placeOuterWeaponRack(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                             RandomSource random, int lx, int ly, int lz, Direction localFacing) {
        CastlePlacer.placeWeaponRack(inv, level, chunkBox, random, lx, ly, lz, localFacing, true);
    }

    private static void inlayChamferedPanel(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                            int minX, int maxX, int minZ, int maxZ, int fy,
                                            BlockState border, BlockState inner) {
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                boolean corner = (x == minX || x == maxX) && (z == minZ || z == maxZ);
                if (corner) continue;
                boolean edge = (x == minX || x == maxX || z == minZ || z == maxZ);
                CastlePlacer.replaceFloorIfCastleBrick(inv, level, chunkBox, x, fy, z, edge ? border : inner);
            }
        }
    }

    private static void buildVaultArchX(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                        int minX, int maxX, int z, int topY, BlockState arch, BlockState keystone) {
        int mid = (minX + maxX) / 2;
        for (int x = minX; x <= maxX; x++) {
            int dd = Math.abs(x - mid);
            int y = (dd <= 1) ? topY : (dd <= 3 ? topY - 1 : topY - 2);
            CastlePlacer.placeIfAir(inv, level, chunkBox, x, y, z, (x == mid) ? keystone : arch);
            if (y < topY) {
                CastlePlacer.placeIfAir(inv, level, chunkBox, x, topY, z, arch);
            }
        }
    }

    private static void buildVaultArchZ(StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                                        int x, int minZ, int maxZ, int topY, BlockState arch, BlockState keystone) {
        int mid = (minZ + maxZ) / 2;
        for (int z = minZ; z <= maxZ; z++) {
            int dd = Math.abs(z - mid);
            int y = (dd <= 1) ? topY : (dd <= 3 ? topY - 1 : topY - 2);
            CastlePlacer.placeIfAir(inv, level, chunkBox, x, y, z, (z == mid) ? keystone : arch);
            if (y < topY) {
                CastlePlacer.placeIfAir(inv, level, chunkBox, x, topY, z, arch);
            }
        }
    }
}
