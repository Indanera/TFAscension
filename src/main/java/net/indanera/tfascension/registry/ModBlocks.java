package net.indanera.tfascension.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.ChronicleLecternBlock;
import net.indanera.tfascension.block.DissolvedFieldBlock;
import net.indanera.tfascension.block.EchoBellBlock;
import net.indanera.tfascension.block.EmberBrazierBlock;
import net.indanera.tfascension.block.GreatBellBlock;
import net.indanera.tfascension.block.MothLanternBlock;
import net.indanera.tfascension.block.PedestalOfAscensionBlock;
import net.indanera.tfascension.block.RegentThroneBlock;
import net.indanera.tfascension.block.RuneAnchorBlock;
import net.indanera.tfascension.block.RuneBarrierBlock;
import net.indanera.tfascension.block.SentryFloorboardBlock;
import net.indanera.tfascension.block.StarAtlasBlock;
import net.indanera.tfascension.block.TrophyStandBlock;
import net.indanera.tfascension.entity.RuneColor;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
    private static final List<Block> ENTRIES = new ArrayList<>();

    private static BlockBehaviour.Properties gloamStone() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(50f, 1200f)
                .requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_BRICKS);
    }

    public static final Block GLOAM_BRICKS = registerSimpleBlock("gloam_bricks", gloamStone());
    public static final Block CRACKED_GLOAM_BRICKS = registerSimpleBlock("cracked_gloam_bricks", gloamStone());
    public static final Block CHISELED_GLOAM_BRICKS = registerSimpleBlock("chiseled_gloam_bricks", gloamStone());
    public static final StairBlock GLOAM_BRICK_STAIRS = register("gloam_brick_stairs", () -> new StairBlock(GLOAM_BRICKS.defaultBlockState(), gloamStone()));
    public static final SlabBlock GLOAM_BRICK_SLAB = register("gloam_brick_slab", () -> new SlabBlock(gloamStone()));
    public static final WallBlock GLOAM_BRICK_WALL = register("gloam_brick_wall", () -> new WallBlock(gloamStone().forceSolidOn()));

    public static final Block GLOAMSTEEL_BLOCK = registerSimpleBlock("gloamsteel_block", BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(8f, 12f).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK));
    public static final Block BELL_BRONZE_BLOCK = registerSimpleBlock("bell_bronze_block", BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(6f, 10f).requiresCorrectToolForDrops().sound(SoundType.METAL));
    public static final Block DAWN_LAMP = registerSimpleBlock("dawn_lamp", BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2f).lightLevel(s -> 15).sound(SoundType.GLASS));

    public static final Block YELLOW_RUNE_ANCHOR = anchor(DyeColor.YELLOW);
    public static final Block BLUE_RUNE_ANCHOR = anchor(DyeColor.LIGHT_BLUE);
    public static final Block PINK_RUNE_ANCHOR = anchor(DyeColor.PINK);

    public static final ChronicleLecternBlock CHRONICLE_LECTERN = register("chronicle_lectern",
            () -> new ChronicleLecternBlock(gloamStone().noOcclusion().strength(-1, 3600000).noLootTable()));
    public static final PedestalOfAscensionBlock PEDESTAL_OF_ASCENSION = register("pedestal_of_ascension",
            () -> new PedestalOfAscensionBlock(gloamStone().noOcclusion().strength(-1, 3600000).noLootTable().lightLevel(s ->
                    (int) PedestalOfAscensionBlock.SLOTS.stream().filter(s::getValue).count() * 3)));
    public static final GreatBellBlock GREAT_BELL = register("great_bell",
            () -> new GreatBellBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(-1, 3600000).noOcclusion()
                    .lightLevel(s -> 9).sound(SoundType.ANVIL).pushReaction(PushReaction.BLOCK).noLootTable()));
    public static final RegentThroneBlock REGENT_THRONE = register("regent_throne",
            () -> new RegentThroneBlock(gloamStone().noOcclusion().strength(-1, 3600000).lightLevel(s -> 6).noLootTable()));
    public static final Block REGENT_TROPHY = register("regent_trophy",
            () -> new TrophyStandBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
                    .strength(1f).noOcclusion().lightLevel(s -> 8).sound(SoundType.METAL)));
    public static final RuneBarrierBlock RUNE_BARRIER = register("rune_barrier",
            () -> new RuneBarrierBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE)
                    .strength(-1, 3600000).noOcclusion().noLootTable().lightLevel(s -> 6).sound(SoundType.AMETHYST)
                    .pushReaction(PushReaction.BLOCK).isViewBlocking((s, l, p) -> false)));
    public static final DissolvedFieldBlock DISSOLVED_FIELD = register("dissolved_field",
            () -> new DissolvedFieldBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion().noLootTable()
                    .strength(-1, 3600000).replaceable().pushReaction(PushReaction.BLOCK)));

    public static final SentryFloorboardBlock SENTRY_FLOORBOARD = register("sentry_floorboard",
            () -> new SentryFloorboardBlock(BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(SentryFloorboardBlock.PRESSED) ? 7 : 0)));

    public static final StarAtlasBlock STAR_ATLAS = register("star_atlas",
            () -> new StarAtlasBlock(BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.WOOD)
                    .lightLevel(state -> 7)));

    public static final EchoBellBlock ECHO_BELL = register("echo_bell",
            () -> new EchoBellBlock(BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(EchoBellBlock.RINGING) ? 10 : 3)));

    public static final MothLanternBlock MOTH_LANTERN = register("moth_lantern",
            () -> new MothLanternBlock(BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.LANTERN)
                    .lightLevel(state -> state.getValue(MothLanternBlock.LIT) ? 15 : 8)));

    public static final EmberBrazierBlock EMBER_BRAZIER = register("ember_brazier",
            () -> new EmberBrazierBlock(BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(EmberBrazierBlock.GLOWING) ? 15 : 10)));

    private static Block anchor(DyeColor color) {
        String name = (color == DyeColor.LIGHT_BLUE ? "blue" : color.getName()) + "_rune_anchor";
        RuneColor rune = color == DyeColor.YELLOW ? RuneColor.YELLOW : color == DyeColor.PINK ? RuneColor.PINK : RuneColor.BLUE;
        return register(name, () -> new RuneAnchorBlock(rune, BlockBehaviour.Properties.of()
                .mapColor(color).noOcclusion().strength(1.2f, 12f).lightLevel(s -> 13).sound(SoundType.AMETHYST)));
    }

    static List<Block> entries() {
        return List.copyOf(ENTRIES);
    }

    private static <T extends Block> T registerBlock(String name, Function<BlockBehaviour.Properties, T> factory,
                                                       BlockBehaviour.Properties properties) {
        T value = Registry.register(BuiltInRegistries.BLOCK, TFAscension.id(name),
                factory.apply(properties));
        ENTRIES.add(value);
        return value;
    }

    private static Block registerSimpleBlock(String name, BlockBehaviour.Properties properties) {
        return registerBlock(name, Block::new, properties);
    }

    private static <T extends Block> T register(String name, Supplier<T> factory) {
        T value = Registry.register(BuiltInRegistries.BLOCK, TFAscension.id(name), factory.get());
        ENTRIES.add(value);
        return value;
    }

    public static void register() {}

    private ModBlocks() {}
}
