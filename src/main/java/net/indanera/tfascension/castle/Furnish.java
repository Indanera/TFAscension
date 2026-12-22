package net.indanera.tfascension.castle;

import java.util.Arrays;
import java.util.Comparator;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.CastleBannerBlock;
import net.indanera.tfascension.block.CastleDecorBlock;
import net.indanera.tfascension.block.CastleRugBlock;
import net.indanera.tfascension.block.DisplayCaseBlock;
import net.indanera.tfascension.block.DisplayCaseBlockEntity;
import net.indanera.tfascension.block.LayeredPileBlock;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFItems;

final class Furnish {
    private Furnish() {}

    static BlockState darkPlanks() { return TFBlocks.DARK_PLANKS.get().defaultBlockState(); }
    static BlockState darkSlabTop() { return TFBlocks.DARK_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP); }
    static BlockState darkSlab() { return TFBlocks.DARK_SLAB.get().defaultBlockState(); }
    static BlockState darkStairs() { return TFBlocks.DARK_STAIRS.get().defaultBlockState(); }
    static BlockState darkLog(Direction.Axis axis) { return TFBlocks.DARK_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis); }
    static BlockState strippedDark(Direction.Axis axis) { return TFBlocks.STRIPPED_DARK_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis); }
    static BlockState canopyPlanks() { return TFBlocks.CANOPY_PLANKS.get().defaultBlockState(); }
    static BlockState canopySlabTop() { return TFBlocks.CANOPY_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP); }
    static BlockState canopyStairs() { return TFBlocks.CANOPY_STAIRS.get().defaultBlockState(); }
    static BlockState darkFence() { return TFBlocks.DARK_FENCE.get().defaultBlockState(); }
    static BlockState ironFence() { return TFBlocks.WROUGHT_IRON_FENCE.get().defaultBlockState(); }
    static BlockState chain() { return Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y); }
    static BlockState lanternHanging() { return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true); }
    static BlockState lantern() { return Blocks.LANTERN.defaultBlockState(); }
    static BlockState fireflyJar() { return TFBlocks.FIREFLY_JAR.get().defaultBlockState(); }
    static BlockState candles(int n) {
        return Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, Math.max(1, Math.min(4, n))).setValue(CandleBlock.LIT, true);
    }
    static BlockState stairs(BlockState s, Direction localFacing, boolean top) {
        return s.setValue(StairBlock.FACING, localFacing).setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM);
    }
    static BlockState trapdoor(BlockState s, Direction localFacing, boolean open, boolean top) {
        return s.setValue(TrapDoorBlock.FACING, localFacing).setValue(TrapDoorBlock.OPEN, open)
                .setValue(TrapDoorBlock.HALF, top ? Half.TOP : Half.BOTTOM);
    }

    static RandomSource rng(Deco d, int x, int z, int salt) {
        BlockPos o = d.pos(0, 0, 0);
        long seed = (o.getX() * 341873128712L) ^ (o.getZ() * 132897987541L) ^ (x * 49157L + z * 98317L + salt * 7919L);
        return RandomSource.create(seed);
    }


    static boolean standard(Deco d, int x, int topY, int z, int len, Block banner, Direction localFacing) {
        if (d.isAir(x, topY + 1, z) && d.inside(x, topY + 1, z)) {
            return false;
        }
        for (int i = 0; i < len; i++) {
            if (!d.isAir(x, topY - i, z) && d.inside(x, topY - i, z)) {
                len = i;
                break;
            }
        }
        if (len < 2) {
            return false;
        }
        for (int i = 0; i < len; i++) {
            CastleBannerBlock.Part part = i == 0 ? CastleBannerBlock.Part.TOP : (i == len - 1 ? CastleBannerBlock.Part.BOTTOM : CastleBannerBlock.Part.MIDDLE);
            d.set(x, topY - i, z, banner.defaultBlockState().setValue(CastleBannerBlock.FACING, localFacing).setValue(CastleBannerBlock.PART, part));
        }
        return true;
    }

    static void chainedStandard(Deco d, int x, int ceilingY, int z, int chainLen, int len, Block banner, Direction localFacing) {
        if (d.inside(x, ceilingY, z) && d.isAir(x, ceilingY, z)) {
            return;
        }
        for (int i = 1; i <= chainLen; i++) {
            if (!d.isAir(x, ceilingY - i, z)) return;
        }
        for (int i = 1; i <= chainLen; i++) {
            d.set(x, ceilingY - i, z, chain());
        }
        standard(d, x, ceilingY - chainLen - 1, z, len, banner, localFacing);
    }

    static void chandelier(Deco d, int x, int ceilingY, int z, int chainLen) {
        if (d.inside(x, ceilingY, z) && d.isAir(x, ceilingY, z)) {
            return;
        }
        for (int i = 1; i <= chainLen + 1; i++) {
            if (d.inside(x, ceilingY - i, z) && !d.isAir(x, ceilingY - i, z)) return;
        }
        for (int i = 1; i <= chainLen; i++) {
            d.set(x, ceilingY - i, z, chain());
        }
        d.set(x, ceilingY - chainLen - 1, z, ModBlocks.GREAT_CHANDELIER.get().defaultBlockState());
    }

    static void hangingLantern(Deco d, int x, int ceilingY, int z, int chainLen, BlockState lamp) {
        if (d.inside(x, ceilingY, z) && d.isAir(x, ceilingY, z)) {
            return;
        }
        for (int i = 1; i <= chainLen; i++) {
            if (!d.setIfAir(x, ceilingY - i, z, chain())) return;
        }
        d.setIfAir(x, ceilingY - chainLen - 1, z, lamp);
    }


    static void rug(Deco d, int x0, int z0, int x1, int z1, int floorY, Block rugBlock) {
        int ax = Math.min(x0, x1), bx = Math.max(x0, x1), az = Math.min(z0, z1), bz = Math.max(z0, z1);
        for (int x = ax; x <= bx; x++) {
            for (int z = az; z <= bz; z++) {
                if (!d.inside(x, floorY + 1, z) || !d.floorAndAir(x, floorY, z)) continue;
                boolean n = z == az, s = z == bz, w = x == ax, e = x == bx;
                CastleRugBlock.Part part;
                Direction world;
                if ((n || s) && (w || e)) {
                    part = CastleRugBlock.Part.CORNER;
                    Direction a = d.dir(n ? Direction.NORTH : Direction.SOUTH);
                    Direction b = d.dir(w ? Direction.WEST : Direction.EAST);
                    world = a.getCounterClockWise() == b ? a : b;
                } else if (n || s || w || e) {
                    part = CastleRugBlock.Part.EDGE;
                    world = d.dir(n ? Direction.NORTH : s ? Direction.SOUTH : w ? Direction.WEST : Direction.EAST);
                } else {
                    part = CastleRugBlock.Part.CENTER;
                    world = d.dir(Direction.NORTH);
                }
                d.setWorld(x, floorY + 1, z, rugBlock.defaultBlockState().setValue(CastleRugBlock.PART, part).setValue(CastleRugBlock.FACING, world));
            }
        }
    }


    static void bench(Deco d, int x0, int z0, int x1, int z1, int floorY, BlockState stair, Direction back) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++)
            for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++)
                if (d.floorAndAir(x, floorY, z)) d.set(x, floorY + 1, z, stairs(stair, back, false));
    }

    static void table(Deco d, int x0, int z0, int x1, int z1, int floorY, boolean alongX, int salt) {
        int ax = Math.min(x0, x1), bx = Math.max(x0, x1), az = Math.min(z0, z1), bz = Math.max(z0, z1);
        RandomSource r = rng(d, ax, az, salt);
        for (int x = ax; x <= bx; x++) {
            for (int z = az; z <= bz; z++) {
                boolean end = alongX ? (x == ax || x == bx) : (z == az || z == bz);
                if (end) {
                    Direction out = alongX ? (x == ax ? Direction.WEST : Direction.EAST) : (z == az ? Direction.NORTH : Direction.SOUTH);
                    d.set(x, floorY + 1, z, stairs(darkStairs(), out.getOpposite(), true));
                } else {
                    d.set(x, floorY + 1, z, darkSlabTop());
                }
                int roll = r.nextInt(12);
                BlockState top = switch (roll) {
                    case 0, 1 -> candles(1 + r.nextInt(3));
                    case 2 -> ModBlocks.BOOK_STACK.get().defaultBlockState().setValue(CastleDecorBlock.FACING, r.nextBoolean() ? Direction.NORTH : Direction.EAST);
                    case 3 -> ModBlocks.WRITING_SET.get().defaultBlockState().setValue(CastleDecorBlock.FACING, alongX ? Direction.SOUTH : Direction.EAST);
                    case 4 -> ModBlocks.SCROLL_PILE.get().defaultBlockState().setValue(CastleDecorBlock.FACING, Direction.NORTH);
                    case 5 -> Blocks.FLOWER_POT.defaultBlockState();
                    case 6 -> fireflyJar();
                    default -> null;
                };
                if (top != null) d.setIfAir(x, floorY + 2, z, top);
            }
        }
    }

    static void bookcase(Deco d, int x0, int z0, int x1, int z1, int floorY, int height, boolean cornice, int salt) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
            for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
                if (!d.floorAndAir(x, floorY, z)) continue;
                RandomSource r = rng(d, x, z, salt);
                for (int y = 1; y <= height; y++) {
                    if (!d.isAir(x, floorY + y, z)) break;
                    int roll = r.nextInt(10);
                    BlockState shelf = roll < 4 ? TFBlocks.CANOPY_BOOKSHELF.get().defaultBlockState()
                            : roll < 6 ? ModBlocks.GLOAM_BOOKSHELF.get().defaultBlockState()
                            : roll < 8 ? TFBlocks.CHISELED_CANOPY_BOOKSHELF.get().defaultBlockState()
                            : darkPlanks();
                    d.set(x, floorY + y, z, shelf);
                }
                if (cornice) d.setIfAir(x, floorY + height + 1, z, darkSlab());
            }
        }
    }

    static void post(Deco d, int x, int floorY, int z, int topY) {
        for (int y = floorY + 1; y <= topY; y++) d.setIfAir(x, y, z, darkLog(Direction.Axis.Y));
    }

    static void lampPost(Deco d, int x, int floorY, int z, BlockState lamp) {
        if (!d.floorAndAir(x, floorY, z)) return;
        d.set(x, floorY + 1, z, ModBlocks.GLOAM_BRICK_WALL.get().defaultBlockState());
        d.setIfAir(x, floorY + 2, z, darkFence());
        d.setIfAir(x, floorY + 3, z, lamp);
    }

    static void cargo(Deco d, int x, int floorY, int z, int salt) {
        if (!d.floorAndAir(x, floorY, z)) return;
        RandomSource r = rng(d, x, z, salt);
        int h = 1 + r.nextInt(2);
        for (int y = 1; y <= h; y++) {
            BlockState s = r.nextInt(3) == 0
                    ? Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, r.nextBoolean() ? Direction.UP : Direction.NORTH)
                    : ModBlocks.SUPPLY_CRATE.get().defaultBlockState();
            if (!d.setIfAir(x, floorY + y, z, s)) return;
        }
        if (r.nextInt(3) == 0) d.setIfAir(x, floorY + h + 1, z, r.nextBoolean() ? lantern() : candles(2));
    }

    static void pile(Deco d, int x, int floorY, int z, Block pile, int layers) {
        if (d.floorAndAir(x, floorY, z)) {
            d.set(x, floorY + 1, z, pile.defaultBlockState().setValue(LayeredPileBlock.LAYERS, Math.max(1, Math.min(4, layers))));
        }
    }

    static void decor(Deco d, int x, int floorY, int z, Block block, Direction localFacing) {
        if (d.floorAndAir(x, floorY, z)) {
            d.set(x, floorY + 1, z, block.defaultBlockState().setValue(CastleDecorBlock.FACING, localFacing));
        }
    }

    static void onTop(Deco d, int x, int y, int z, BlockState state) {
        d.setIfAir(x, y, z, state);
    }

    static void displayCase(Deco d, int x, int floorY, int z, Direction localFacing, int salt) {
        if (!d.floorAndAir(x, floorY, z) || !d.set(x, floorY + 1, z,
                ModBlocks.DISPLAY_CASE.get().defaultBlockState().setValue(DisplayCaseBlock.FACING, localFacing))) {
            return;
        }
        if (d.level.getBlockEntity(d.pos(x, floorY + 1, z)) instanceof DisplayCaseBlockEntity vitrine) {
            vitrine.setItem(new ItemStack(relic(rng(d, x, z, salt))));
        }
    }

    private static Item relic(RandomSource r) {
        Item[] relics = {TFItems.NAGA_SCALE.get(), TFItems.CARMINITE.get(), TFItems.FIERY_INGOT.get(), TFItems.KNIGHTMETAL_INGOT.get(),
                TFItems.ARMOR_SHARD_CLUSTER.get(), TFItems.PEACOCK_FEATHER_FAN.get(), TFItems.RAVEN_FEATHER.get(),
                TFItems.TORCHBERRIES.get(), TFItems.IRONWOOD_INGOT.get(), TFItems.STEELEAF_INGOT.get(), TFItems.BORER_ESSENCE.get(),
                Items.GOLDEN_APPLE, Items.EMERALD, Items.DIAMOND, Items.GOLD_INGOT, Items.AMETHYST_SHARD, Items.CLOCK, Items.COMPASS};
        return relics[r.nextInt(relics.length)];
    }

    static void armorStand(Deco d, int x, int floorY, int z, Direction localFacing, int salt) {
        BlockPos p = d.pos(x, floorY + 1, z);
        if (!d.box.isInside(p) || !d.floorAndAir(x, floorY, z) || !d.isAir(x, floorY + 2, z)) return;
        ArmorStand stand = EntityType.ARMOR_STAND.create(d.level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (stand == null) return;
        RandomSource r = rng(d, x, z, salt);
        Item[][] sets = {
                {TFItems.IRONWOOD_HELMET.get(), TFItems.IRONWOOD_CHESTPLATE.get(), TFItems.IRONWOOD_LEGGINGS.get(), TFItems.IRONWOOD_BOOTS.get()},
                {TFItems.STEELEAF_HELMET.get(), TFItems.STEELEAF_CHESTPLATE.get(), TFItems.STEELEAF_LEGGINGS.get(), TFItems.STEELEAF_BOOTS.get()},
                {TFItems.KNIGHTMETAL_HELMET.get(), TFItems.KNIGHTMETAL_CHESTPLATE.get(), TFItems.KNIGHTMETAL_LEGGINGS.get(), TFItems.KNIGHTMETAL_BOOTS.get()},
                {Items.IRON_HELMET, TFItems.NAGA_CHESTPLATE.get(), TFItems.NAGA_LEGGINGS.get(), Items.IRON_BOOTS}};
        Item[] set = sets[r.nextInt(sets.length)];
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) {
            if (r.nextFloat() < (i == 1 ? .65f : .35f)) stand.setItemSlot(slots[i], new ItemStack(set[i]));
        }
        float yaw = d.dir(localFacing).toYRot();
        stand.snapTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, yaw, 0);
        stand.setYHeadRot(yaw);
        stand.setYBodyRot(yaw);
        d.level.addFreshEntity(stand);
    }

    static boolean painting(Deco d, int from, int bottomY, int line, Direction localFacing, String variant, boolean solidShell) {
        var holder = variant(d, variant);
        if (holder == null) return false;
        int w = holder.value().width(), h = holder.value().height();
        boolean alongX = localFacing.getAxis() == Direction.Axis.Z;
        Direction facing = d.dir(localFacing);
        Direction along = facing.getCounterClockWise();
        BlockPos[] columns = new BlockPos[w];
        for (int i = 0; i < w; i++) {
            columns[i] = alongX ? d.pos(from + i, bottomY, line) : d.pos(line, bottomY, from + i);
        }
        Arrays.sort(columns, Comparator.comparingInt(c -> c.getX() * along.getStepX() + c.getZ() * along.getStepZ()));
        BlockPos pos = columns[(w - 1) / 2].above((h - 1) / 2);
        for (BlockPos column : columns) {
            for (int b = 0; b < h; b++) {
                BlockPos cell = column.above(b);
                BlockPos back = cell.relative(facing.getOpposite());
                if (!d.box.isInside(cell) || !d.level.getBlockState(cell).isAir()) return false;
                if (!d.box.isInside(back) && !solidShell) return false;
                if (d.box.isInside(back)) {
                    BlockState wall = d.level.getBlockState(back);
                    if (CastlePlacer.isDoorOrField(wall) || !wall.isFaceSturdy(d.level, back, facing)) return false;
                }
                for (Direction n : Direction.values()) {
                    BlockPos np = cell.relative(n);
                    if (d.box.isInside(np) && CastlePlacer.isDoorOrField(d.level.getBlockState(np))) return false;
                }
            }
        }
        d.level.addFreshEntity(new Painting(d.level.getLevel(), pos, facing, holder));
        return true;
    }

    static boolean paintingPair(Deco d, int spanFrom, int spanTo, int gap, int bottomY, int line, Direction localFacing,
                                String left, String right) {
        var a = variant(d, left);
        var b = variant(d, right);
        if (a == null || b == null || a.value().width() != b.value().width() || a.value().height() != b.value().height()) return false;
        int w = a.value().width(), span = spanTo - spanFrom + 1, margin2 = span - 2 * w - gap;
        if (margin2 < 0 || margin2 % 2 != 0) return false;
        int first = spanFrom + margin2 / 2, second = first + w + gap;
        boolean alongX = localFacing.getAxis() == Direction.Axis.Z;
        for (int i : new int[] {first, second + w - 1}) {
            for (int y : new int[] {bottomY, bottomY + a.value().height() - 1}) {
                if (!d.box.isInside(alongX ? d.pos(i, y, line) : d.pos(line, y, i))) return false;
            }
        }
        if (!canHang(d, first, bottomY, line, localFacing, w, a.value().height())
                || !canHang(d, second, bottomY, line, localFacing, w, a.value().height())) return false;
        Direction out = localFacing;
        for (int i = first - 1; i <= second + w; i++) {
            for (int y = bottomY; y < bottomY + a.value().height(); y++) {
                int fx = alongX ? i : line + out.getStepX(), fz = alongX ? line + out.getStepZ() : i;
                if (!d.inside(fx, y, fz) || !d.isAir(fx, y, fz)) return false;
            }
        }
        return painting(d, first, bottomY, line, localFacing, left, false) & painting(d, second, bottomY, line, localFacing, right, false);
    }

    private static boolean canHang(Deco d, int from, int bottomY, int line, Direction localFacing, int w, int h) {
        boolean alongX = localFacing.getAxis() == Direction.Axis.Z;
        Direction facing = d.dir(localFacing);
        for (int i = 0; i < w; i++) {
            for (int b = 0; b < h; b++) {
                BlockPos cell = alongX ? d.pos(from + i, bottomY + b, line) : d.pos(line, bottomY + b, from + i);
                BlockPos back = cell.relative(facing.getOpposite());
                if (!d.box.isInside(back) || !d.level.getBlockState(cell).isAir()) return false;
                BlockState wall = d.level.getBlockState(back);
                if (CastlePlacer.isDoorOrField(wall) || !wall.isFaceSturdy(d.level, back, facing)) return false;
                for (Direction n : Direction.values()) {
                    if (CastlePlacer.isDoorOrField(d.level.getBlockState(cell.relative(n)))) return false;
                }
            }
        }
        return true;
    }

    private static Holder<PaintingVariant> variant(Deco d, String name) {
        var registry = d.level.registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT);
        return registry.get(ResourceKey.create(
                Registries.PAINTING_VARIANT, TFAscension.id(name))).orElse(null);
    }

    static void cobweb(Deco d, int x, int y, int z) {
        d.setIfAir(x, y, z, Blocks.COBWEB.defaultBlockState());
    }

    static void potted(Deco d, int x, int y, int z, int salt) {
        RandomSource r = rng(d, x, z, salt);
        Block[] pots = {TFBlocks.POTTED_FIDDLEHEAD.get(), TFBlocks.POTTED_MAYAPPLE.get(), TFBlocks.POTTED_TWILIGHT_OAK_SAPLING.get(),
                TFBlocks.POTTED_CANOPY_SAPLING.get(), Blocks.POTTED_FERN};
        d.setIfAir(x, y, z, pots[r.nextInt(pots.length)].defaultBlockState());
    }
}
