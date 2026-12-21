package net.indanera.tfascension.castle;

import net.indanera.tfascension.block.CastleDecorBlock;
import net.indanera.tfascension.block.SoulCageBlock;
import net.indanera.tfascension.mixin.StructurePieceInvoker;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import twilightforest.init.TFBlocks;

import static net.indanera.tfascension.castle.Furnish.*;

final class DungeonDressing {
    private DungeonDressing() {}


    static void catacombs(Deco d) {
        BlockState rib = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        BlockState keystone = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState pilaster = TFBlocks.BOLD_CASTLE_BRICK_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState haunch = TFBlocks.CASTLE_BRICK_STAIRS.get().defaultBlockState();
        boolean guardPost = false;

        for (int lx = 0; lx <= 30; lx++) {
            for (int lz = 0; lz <= 30; lz++) {
                if (lx >= 7 && lx <= 23 && lz >= 7 && lz <= 23) continue;
                if (!d.inside(lx, 0, lz) || !d.floorAndAir(lx, -1, lz) || !d.isAir(lx, 1, lz)) continue;
                boolean alongZ = lx <= 6 || lx >= 24;
                boolean alongX = lz <= 6 || lz >= 24;
                boolean nearDoor = d.nearDoor(lx, 0, lz, lx, 2, lz, 2);

                if (alongZ != alongX && (alongZ ? lz % 5 == 1 : lx % 5 == 1)) {
                    Direction a = alongZ ? Direction.WEST : Direction.NORTH;
                    Direction b = a.getOpposite();
                    boolean ceiling = !d.isAir(lx, 7, lz) && !CastlePlacer.isDoorOrField(d.get(lx, 7, lz));
                    if (ceiling && d.isAir(lx, 6, lz)) {
                        boolean mid = alongZ ? (lx == 3 || lx == 27) : (lz == 3 || lz == 27);
                        d.set(lx, 6, lz, mid ? keystone : rib);
                    }
                    if (!nearDoor) {
                        for (Direction side : new Direction[]{a, b}) {
                            int nx = lx + side.getStepX(), nz = lz + side.getStepZ();
                            BlockState wall = d.get(nx, 1, nz);
                            if (!wall.isAir() && !CastlePlacer.isDoorOrField(wall) && wall.isSolid()
                                    && d.isAir(lx - side.getStepX(), 1, lz - side.getStepZ())) {
                                for (int y = 0; y <= 5; y++) d.setIfAir(lx, y, lz, pilaster);
                                int hx = lx - side.getStepX(), hz = lz - side.getStepZ();
                                d.setIfAir(hx, 5, hz, stairs(haunch, side, true));
                                break;
                            }
                        }
                    }
                    continue;
                }
                if (nearDoor) continue;

                Direction wallDir = null;
                int walls = 0;
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    BlockState n = d.get(lx + dir.getStepX(), 1, lz + dir.getStepZ());
                    if (CastlePlacer.isDoorOrField(n)) {
                        walls = -9;
                        break;
                    }
                    if (n.isSolid()) {
                        walls++;
                        wallDir = dir;
                    }
                }
                if (walls <= 0 || wallDir == null) continue;
                BlockPos w = d.pos(lx, 0, lz);
                int h = Math.floorMod(w.getX() * 73856093 ^ w.getZ() * 19349663, 29);
                boolean ceiling = !d.isAir(lx, 7, lz);
                switch (h) {
                    case 0, 1 -> pile(d, lx, -1, lz, ModBlocks.DEADROCK_RUBBLE.get(), 1 + Math.floorMod(w.getX() + w.getZ(), 3));
                    case 2 -> pile(d, lx, -1, lz, ModBlocks.CASTLE_RUBBLE.get(), 1 + Math.floorMod(w.getX(), 2));
                    case 3, 4 -> decor(d, lx, -1, lz, ModBlocks.BONE_PILE.get(), wallDir.getOpposite());
                    case 5, 6 -> {
                        if (ceiling) {
                            cobweb(d, lx, 6, lz);
                            if (walls >= 2) cobweb(d, lx, 5, lz);
                        }
                    }
                    case 7 -> cargo(d, lx, -1, lz, h);
                    case 8 -> {
                        if (ceiling) for (int y = 6; y >= 3; y--) if (!d.setIfAir(lx, y, lz, chain())) break;
                    }
                    case 9 -> {
                        if (ceiling && d.isAir(lx, 6, lz) && d.isAir(lx, 5, lz)) {
                            d.set(lx, 6, lz, chain());
                            d.set(lx, 5, lz, ModBlocks.SOUL_CAGE.get().defaultBlockState().setValue(SoulCageBlock.HANGING, true));
                        }
                    }
                    case 10 -> {
                        if (d.floorAndAir(lx, -1, lz)) d.set(lx, 0, lz, TFBlocks.SKELETON_SKULL_CANDLE.get().defaultBlockState());
                    }
                    case 11 -> cellAlcove(d, lx, lz, wallDir);
                    case 12 -> {
                        if (!guardPost) guardPost = guardPost(d, lx, lz, wallDir);
                    }
                    default -> {
                    }
                }
            }
        }
    }

    private static void cellAlcove(Deco d, int x, int z, Direction wall) {
        Direction out = wall.getOpposite();
        Direction l1 = wall.getClockWise(), l2 = wall.getCounterClockWise();
        int fx = x + out.getStepX(), fz = z + out.getStepZ();
        if (!d.floorAndAir(fx, -1, fz) || !d.isAir(fx + out.getStepX(), 1, fz + out.getStepZ())) return;
        for (Direction l : new Direction[]{l1, l2}) {
            if (!d.floorAndAir(x + l.getStepX(), -1, z + l.getStepZ())) return;
        }
        BlockState bars = Blocks.IRON_BARS.defaultBlockState();
        for (int y = 0; y <= 2; y++) {
            d.setIfAir(fx, y, fz, bars);
            d.setIfAir(x + l1.getStepX(), y, z + l1.getStepZ(), bars);
            d.setIfAir(x + l2.getStepX(), y, z + l2.getStepZ(), bars);
        }
        decor(d, x, -1, z, ModBlocks.BONE_PILE.get(), out);
        if (!d.isAir(x, 7, z)) for (int y = 6; y >= 2; y--) if (!d.setIfAir(x, y, z, chain())) break;
    }

    private static boolean guardPost(Deco d, int x, int z, Direction wall) {
        Direction out = wall.getOpposite();
        int sx = x + out.getStepX(), sz = z + out.getStepZ();
        if (!d.floorAndAir(sx, -1, sz) || !d.isAir(sx + out.getStepX(), 1, sz + out.getStepZ())) return false;
        d.set(x, 0, z, darkSlabTop());
        d.setIfAir(x, 1, z, lantern());
        d.set(sx, 0, sz, stairs(darkStairs(), out, false));
        Direction side = wall.getClockWise();
        if (d.floorAndAir(x + side.getStepX(), -1, z + side.getStepZ())) {
            d.set(x + side.getStepX(), 0, z + side.getStepZ(), Blocks.BARREL.defaultBlockState());
            d.setIfAir(x + side.getStepX(), 1, z + side.getStepZ(), ModBlocks.WRITING_SET.get().defaultBlockState()
                    .setValue(CastleDecorBlock.FACING, out));
        }
        return true;
    }


    private static boolean approach(int x, int z) {
        return (x >= 13 && x <= 17 && (z <= 11 || z >= 19)) || (z >= 13 && z <= 17 && (x <= 11 || x >= 19));
    }

    private static boolean free(Deco d, int x, int z) {
        return x >= 9 && x <= 21 && z >= 9 && z <= 21 && !approach(x, z) && d.floorAndAir(x, -1, z) && d.isAir(x, 1, z);
    }

    private static void webCorners(Deco d) {
        for (int[] c : new int[][]{{8, 8}, {22, 8}, {8, 22}, {22, 22}, {9, 8}, {8, 9}, {21, 22}, {22, 21}}) {
            cobweb(d, c[0], 6, c[1]);
        }
    }

    private static void rubbleScatter(Deco d, int salt, int count) {
        RandomSource r = rng(d, 15, 15, salt);
        for (int i = 0; i < count * 3 && count > 0; i++) {
            int x = 9 + r.nextInt(13), z = 9 + r.nextInt(13);
            if (!free(d, x, z)) continue;
            int kind = r.nextInt(3);
            if (kind == 0) pile(d, x, -1, z, ModBlocks.CASTLE_RUBBLE.get(), 1 + r.nextInt(2));
            else if (kind == 1) decor(d, x, -1, z, ModBlocks.BONE_PILE.get(), Direction.from2DDataValue(r.nextInt(4)));
            else pile(d, x, -1, z, ModBlocks.DEADROCK_RUBBLE.get(), 1);
            count--;
        }
    }

    static void room(Deco d, StructurePiece room, StructurePieceInvoker inv, WorldGenLevel level, BoundingBox chunkBox,
                     RandomSource random, int variant) {
        switch (variant) {
            case 0, 1 -> prison(d);
            case 2 -> vault(d);
            case 3 -> cistern(d);
            case 4 -> interrogation(d);
            case 5 -> crypt(d);
            case 6 -> laboratory(d);
            default -> forgeStores(d);
        }
        webCorners(d);
    }

    private static void prison(Deco d) {
        BlockState bars = Blocks.IRON_BARS.defaultBlockState();
        for (int[] cell : new int[][]{{9, 12}, {18, 21}}) {
            int z0 = cell[0], z1 = cell[1];
            for (int y = 0; y <= 3; y++) {
                for (int z = z0; z <= z1; z++) {
                    if (z == (z0 + z1) / 2 && y <= 1) continue;
                    d.setIfAir(19, y, z, bars);
                }
                int side = z0 == 9 ? z1 + 1 : z0 - 1;
                d.setIfAir(20, y, side, bars);
                d.setIfAir(21, y, side, bars);
            }
            int cot = z0 == 9 ? z0 : z1;
            if (free(d, 21, cot)) d.set(21, 0, cot, darkSlab());
            if (free(d, 21, cot + (z0 == 9 ? 1 : -1))) d.set(21, 0, cot + (z0 == 9 ? 1 : -1), darkSlab());
            decor(d, 20, -1, (z0 + z1) / 2 + 1, ModBlocks.BONE_PILE.get(), Direction.WEST);
            for (int y = 6; y >= 2; y--) d.setIfAir(21, y, (z0 + z1) / 2, chain());
            pile(d, 20, -1, cot, ModBlocks.CASTLE_RUBBLE.get(), 1);
        }
        table(d, 9, 18, 11, 18, -1, true, 9001);
        bench(d, 10, 19, 10, 19, -1, darkStairs(), Direction.SOUTH);
        cargo(d, 9, -1, 20, 9002);
        decor(d, 11, -1, 20, ModBlocks.SCROLL_PILE.get(), Direction.NORTH);
        rubbleScatter(d, 9003, 4);
    }

    private static void vault(Deco d) {
        for (int x = 12; x <= 18; x++) {
            for (int z = 12; z <= 18; z++) {
                boolean ring = Math.max(Math.abs(x - 15), Math.abs(z - 15)) == 2;
                if (ring && x != 15 && z != 15 && free(d, x, z)) pile(d, x, -1, z, ModBlocks.TREASURE_PILE.get(), 1 + ((x + z) & 1) * 2);
            }
        }
        displayCase(d, 11, -1, 12, Direction.EAST, 9101);
        displayCase(d, 19, -1, 18, Direction.WEST, 9102);
        displayCase(d, 11, -1, 18, Direction.EAST, 9103);
        displayCase(d, 19, -1, 12, Direction.WEST, 9104);
        rug(d, 14, 17, 16, 21, -1, ModBlocks.DUSK_RUG.get());
        for (int[] s : new int[][]{{12, 15}, {18, 15}}) {
            chainedStandard(d, s[0], 7, s[1], 1, 3, ModBlocks.ROSE_STANDARD.get(), Direction.SOUTH);
        }
        chandelier(d, 15, 7, 12, 1);
    }

    private static void cistern(Deco d) {
        for (int x = 11; x <= 19; x++) {
            for (int z = 11; z <= 19; z++) {
                if (d.get(x, -1, z).is(Blocks.WATER) && d.isAir(x, 0, z) && Math.floorMod(x * 7 + z * 3, 5) == 0) {
                    d.set(x, 0, z, Blocks.LILY_PAD.defaultBlockState());
                }
            }
        }
        for (int[] c : new int[][]{{12, 12}, {18, 13}, {13, 18}, {17, 17}, {11, 16}}) {
            if (!d.isAir(c[0], 7, c[1])) {
                d.setIfAir(c[0], 6, c[1], TFBlocks.ROOT_STRAND.get().defaultBlockState());
            }
        }
        for (int[] c : new int[][]{{12, 17}, {18, 11}}) {
            d.setIfAir(c[0], 6, c[1], chain());
            d.setIfAir(c[0], 5, c[1], chain());
            d.setIfAir(c[0], 4, c[1], ModBlocks.SOUL_CAGE.get().defaultBlockState().setValue(SoulCageBlock.HANGING, true));
        }
        for (int[] c : new int[][]{{9, 20}, {10, 21}, {9, 21}, {21, 9}, {20, 9}}) cargo(d, c[0], -1, c[1], c[0] * 31 + c[1]);
        for (int[] c : new int[][]{{21, 12}, {9, 18}}) pile(d, c[0], -1, c[1], ModBlocks.CASTLE_RUBBLE.get(), 3);
        decor(d, 21, -1, 18, ModBlocks.BONE_PILE.get(), Direction.WEST);
        for (int[] c : new int[][]{{10, 11}, {20, 19}}) {
            if (free(d, c[0], c[1])) d.set(c[0], 0, c[1], Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 2));
        }
    }

    private static void interrogation(Deco d) {
        for (int[] c : new int[][]{{13, 12}, {17, 18}}) {
            for (int y = 6; y >= 0; y--) d.setIfAir(c[0], y, c[1], chain());
        }
        table(d, 18, 9, 19, 9, -1, true, 9301);
        bench(d, 18, 10, 19, 10, -1, darkStairs(), Direction.SOUTH);
        for (int z = 18; z <= 20; z++) {
            if (free(d, 20, z)) d.set(20, 0, z, stairs(darkStairs(), Direction.EAST, false));
        }
        for (int[] c : new int[][]{{14, 11}, {12, 18}, {18, 12}, {16, 17}}) {
            decor(d, c[0], -1, c[1], ModBlocks.BONE_PILE.get(), Direction.from2DDataValue((c[0] + c[1]) & 3));
        }
        cargo(d, 21, -1, 16, 9302);
        cargo(d, 21, -1, 14, 9303);
        rubbleScatter(d, 9304, 3);
    }

    private static void crypt(Deco d) {
        BlockState lid = TFBlocks.BOLD_CASTLE_BRICK_TILE.get().defaultBlockState();
        BlockState side = TFBlocks.THICK_CASTLE_BRICK.get().defaultBlockState();
        for (int[] t : new int[][]{{11, 12}, {11, 18}, {19, 12}, {19, 18}}) {
            for (int dz = -1; dz <= 1; dz++) {
                if (free(d, t[0], t[1] + dz)) d.set(t[0], 0, t[1] + dz, dz == 0 ? lid : side);
            }
            d.setIfAir(t[0], 1, t[1] - 1, TFBlocks.SKELETON_SKULL_CANDLE.get().defaultBlockState());
            d.setIfAir(t[0], 1, t[1] + 1, candles(2));
            decor(d, t[0] + (t[0] < 15 ? -1 : 1), -1, t[1], ModBlocks.BONE_PILE.get(), t[0] < 15 ? Direction.EAST : Direction.WEST);
        }
        for (int[] s : new int[][]{{11, 15}, {19, 15}}) {
            standard(d, s[0], 6, s[1], 4, ModBlocks.DUSK_STANDARD.get(), Direction.SOUTH);
        }
        for (int[] c : new int[][]{{13, 20}, {17, 20}, {21, 10}, {9, 10}}) {
            if (free(d, c[0], c[1])) d.set(c[0], 0, c[1], TFBlocks.WITHER_SKELE_SKULL_CANDLE.get().defaultBlockState());
        }
        rubbleScatter(d, 9501, 4);
    }

    private static void laboratory(Deco d) {
        BlockState alchemy = ModBlocks.ALCHEMY_SET.get().defaultBlockState();
        for (int x = 9; x <= 11; x++) {
            if (free(d, x, 21)) {
                d.set(x, 0, 21, darkSlabTop());
                d.setIfAir(x, 1, 21, x == 10 ? alchemy.setValue(CastleDecorBlock.FACING, Direction.NORTH) : candles(1 + (x & 1)));
            }
        }
        for (int z = 18; z <= 20; z++) {
            if (free(d, 9, z)) {
                d.set(9, 0, z, darkSlabTop());
                d.setIfAir(9, 1, z, z == 19 ? alchemy.setValue(CastleDecorBlock.FACING, Direction.EAST) : Blocks.FLOWER_POT.defaultBlockState());
            }
        }
        bookcase(d, 19, 9, 21, 9, -1, 4, true, 9601);
        bookcase(d, 21, 10, 21, 11, -1, 4, true, 9602);
        table(d, 18, 18, 20, 19, -1, true, 9603);
        d.setIfAir(19, 1, 18, alchemy.setValue(CastleDecorBlock.FACING, Direction.SOUTH));
        decor(d, 12, -1, 9, ModBlocks.SCROLL_PILE.get(), Direction.SOUTH);
        decor(d, 18, -1, 21, ModBlocks.BOOK_STACK.get(), Direction.NORTH);
        for (int[] c : new int[][]{{12, 12}, {18, 12}, {12, 18}}) hangingLantern(d, c[0], 7, c[1], 2, fireflyJar());
        rug(d, 12, 12, 18, 18, -1, ModBlocks.DUSK_RUG.get());
    }

    private static void forgeStores(Deco d) {
        for (int[] c : new int[][]{{9, 18}, {9, 19}, {10, 19}, {9, 20}, {10, 20}, {11, 20}, {18, 9}, {19, 9}, {20, 10}, {21, 9}}) {
            cargo(d, c[0], -1, c[1], c[0] * 17 + c[1]);
        }
        armorStand(d, 20, -1, 13, Direction.WEST, 9701);
        armorStand(d, 20, -1, 17, Direction.WEST, 9702);
        if (free(d, 18, 18)) d.set(18, 0, 18, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
        if (free(d, 18, 20)) d.set(18, 0, 20, Blocks.SMITHING_TABLE.defaultBlockState());
        pile(d, 20, -1, 20, ModBlocks.CASTLE_RUBBLE.get(), 2);
        pile(d, 21, -1, 19, ModBlocks.DEADROCK_RUBBLE.get(), 3);
        for (int[] c : new int[][]{{12, 12}, {18, 15}}) hangingLantern(d, c[0], 7, c[1], 1, lanternHanging());
    }
}
