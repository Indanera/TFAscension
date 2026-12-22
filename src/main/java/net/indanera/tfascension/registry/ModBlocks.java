package net.indanera.tfascension.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.BrassTelescopeBlock;
import net.indanera.tfascension.block.CastleBannerBlock;
import net.indanera.tfascension.block.CastleDecorBlock;
import net.indanera.tfascension.block.CastleRugBlock;
import net.indanera.tfascension.block.CastleStatueBlock;
import net.indanera.tfascension.block.CastleTapestryBlock;
import net.indanera.tfascension.block.CastleUrnBlock;
import net.indanera.tfascension.block.CastleWeaponRackBlock;
import net.indanera.tfascension.block.ChronicleLecternBlock;
import net.indanera.tfascension.block.DisplayCaseBlock;
import net.indanera.tfascension.block.DissolvedFieldBlock;
import net.indanera.tfascension.block.EchoBellBlock;
import net.indanera.tfascension.block.EmberBrazierBlock;
import net.indanera.tfascension.block.GhostcapBlock;
import net.indanera.tfascension.block.GloamBookshelfBlock;
import net.indanera.tfascension.block.GloamCandelabraBlock;
import net.indanera.tfascension.block.GloamSconceBlock;
import net.indanera.tfascension.block.GravestoneBlock;
import net.indanera.tfascension.block.GreatBellBlock;
import net.indanera.tfascension.block.LayeredPileBlock;
import net.indanera.tfascension.block.MothLanternBlock;
import net.indanera.tfascension.block.PedestalOfAscensionBlock;
import net.indanera.tfascension.block.RegentThroneBlock;
import net.indanera.tfascension.block.RegentTrophyBlock;
import net.indanera.tfascension.block.RegentWallTrophyBlock;
import net.indanera.tfascension.block.RuneAnchorBlock;
import net.indanera.tfascension.block.RuneBarrierBlock;
import net.indanera.tfascension.block.SealedReliquaryBlock;
import net.indanera.tfascension.block.SentryFloorboardBlock;
import net.indanera.tfascension.block.SoulCageBlock;
import net.indanera.tfascension.block.SpiderEggSacBlock;
import net.indanera.tfascension.block.StarAtlasBlock;
import net.indanera.tfascension.block.StatueType;
import net.indanera.tfascension.block.TreasurySealBlock;
import net.indanera.tfascension.entity.RuneColor;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ModBlocks {
    private static final List<Block> ENTRIES = new ArrayList<>();

    private static BlockBehaviour.Properties gloamStone() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(50f, 1200f)
                .requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_BRICKS);
    }

    private static BlockBehaviour.Properties statueProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(2.8f, 12f)
                .requiresCorrectToolForDrops().noOcclusion().sound(SoundType.STONE)
                .lightLevel(s -> s.getValue(CastleStatueBlock.RUNE).active() ? 8 : 0);
    }

    private static BlockBehaviour.Properties tapestryProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(0.8f)
                .noCollission().noOcclusion().sound(SoundType.WOOL);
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
    public static final RegentTrophyBlock REGENT_TROPHY = register("regent_trophy",
            () -> new RegentTrophyBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
                    .instabreak().noOcclusion().lightLevel(s -> 8).sound(SoundType.METAL).pushReaction(PushReaction.DESTROY)));
    public static final RegentWallTrophyBlock REGENT_WALL_TROPHY = register("regent_wall_trophy",
            () -> new RegentWallTrophyBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
                    .instabreak().noOcclusion().lightLevel(s -> 8).sound(SoundType.METAL).pushReaction(PushReaction.DESTROY)));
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

    public static final CastleStatueBlock DAWN_GUARDIAN_STATUE = register(StatueType.DAWN_GUARDIAN.id,
            () -> new CastleStatueBlock(StatueType.DAWN_GUARDIAN, statueProps()));
    public static final CastleStatueBlock STAG_KNIGHT_STATUE = register(StatueType.STAG_KNIGHT.id,
            () -> new CastleStatueBlock(StatueType.STAG_KNIGHT, statueProps()));
    public static final CastleStatueBlock TWILIGHT_OWL_STATUE = register(StatueType.TWILIGHT_OWL.id,
            () -> new CastleStatueBlock(StatueType.TWILIGHT_OWL, statueProps()));
    public static final CastleStatueBlock CHAINED_PILGRIM_STATUE = register(StatueType.CHAINED_PILGRIM.id,
            () -> new CastleStatueBlock(StatueType.CHAINED_PILGRIM, statueProps()));
    public static final CastleStatueBlock FORGE_COLOSSUS_STATUE = register(StatueType.FORGE_COLOSSUS.id,
            () -> new CastleStatueBlock(StatueType.FORGE_COLOSSUS, statueProps()));
    public static final CastleStatueBlock BELL_SERAPH_STATUE = register(StatueType.BELL_SERAPH.id,
            () -> new CastleStatueBlock(StatueType.BELL_SERAPH, statueProps()));
    public static final CastleStatueBlock WALL_DAWN_SENTINEL_STATUE = register(StatueType.WALL_DAWN_SENTINEL.id,
            () -> new CastleStatueBlock(StatueType.WALL_DAWN_SENTINEL, statueProps()));
    public static final CastleStatueBlock WALL_GARGOYLE_STATUE = register(StatueType.WALL_GARGOYLE.id,
            () -> new CastleStatueBlock(StatueType.WALL_GARGOYLE, statueProps()));
    public static final CastleStatueBlock WALL_STAG_HERALD_STATUE = register(StatueType.WALL_STAG_HERALD.id,
            () -> new CastleStatueBlock(StatueType.WALL_STAG_HERALD, statueProps()));

    public static final GloamBookshelfBlock GLOAM_BOOKSHELF = register("gloam_bookshelf",
            () -> new GloamBookshelfBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(2.0f, 6f).sound(SoundType.WOOD)));
    public static final CastleTapestryBlock REGENT_TAPESTRY = register("regent_tapestry",
            () -> new CastleTapestryBlock(tapestryProps()));
    public static final CastleTapestryBlock ECLIPSE_TAPESTRY = register("eclipse_tapestry",
            () -> new CastleTapestryBlock(tapestryProps()));
    public static final CastleTapestryBlock CONSTELLATION_TAPESTRY = register("constellation_tapestry",
            () -> new CastleTapestryBlock(tapestryProps()));
    public static final CastleTapestryBlock DAWN_TAPESTRY = register("dawn_tapestry",
            () -> new CastleTapestryBlock(tapestryProps()));
    public static final GloamCandelabraBlock GLOAM_CANDELABRA = register("gloam_candelabra",
            () -> new GloamCandelabraBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5f).noOcclusion()
                    .lightLevel(s -> 14).sound(SoundType.METAL)));
    public static final GloamSconceBlock GLOAM_SCONCE = register("gloam_sconce",
            () -> new GloamSconceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.2f).noOcclusion()
                    .lightLevel(s -> 13).sound(SoundType.METAL)));
    public static final CastleUrnBlock CASTLE_URN = register("castle_urn",
            () -> new CastleUrnBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(0.6f).noOcclusion()
                    .sound(SoundType.DECORATED_POT)));
    public static final SoulCageBlock SOUL_CAGE = register("soul_cage",
            () -> new SoulCageBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(2.5f).noOcclusion()
                    .lightLevel(s -> 8).sound(SoundType.CHAIN)));
    public static final TransparentBlock RUNE_LATTICE_GLASS = register("rune_lattice_glass",
            () -> new TransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.5f)
                    .noOcclusion().sound(SoundType.GLASS).lightLevel(s -> 3)
                    .isValidSpawn((s, l, p, t) -> false).isRedstoneConductor((s, l, p) -> false)
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final CastleWeaponRackBlock CASTLE_WEAPON_RACK = register("castle_weapon_rack",
            () -> new CastleWeaponRackBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(2.0f)
                    .noOcclusion().sound(SoundType.METAL)));
    public static final SealedReliquaryBlock SEALED_RELIQUARY = register("sealed_reliquary",
            () -> new SealedReliquaryBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(4.0f, 30f)
                    .noOcclusion().sound(SoundType.NETHERITE_BLOCK)
                    .lightLevel(s -> s.getValue(SealedReliquaryBlock.SEAL) == SealedReliquaryBlock.Seal.OPEN ? 2 : 9)));
    public static final TreasurySealBlock TREASURY_SEAL = register("treasury_seal",
            () -> new TreasurySealBlock(gloamStone().noOcclusion().strength(-1, 3600000).noLootTable()
                    .lightLevel(s -> s.getValue(TreasurySealBlock.SIGILS) * 4)));

    public static final CastleBannerBlock DAWN_STANDARD = register("dawn_standard",
            () -> new CastleBannerBlock(standardProps(MapColor.COLOR_YELLOW)));
    public static final CastleBannerBlock DUSK_STANDARD = register("dusk_standard",
            () -> new CastleBannerBlock(standardProps(MapColor.COLOR_BLUE)));
    public static final CastleBannerBlock ROSE_STANDARD = register("rose_standard",
            () -> new CastleBannerBlock(standardProps(MapColor.COLOR_PINK)));
    public static final CastleBannerBlock REGENT_STANDARD = register("regent_standard",
            () -> new CastleBannerBlock(standardProps(MapColor.COLOR_PURPLE)));
    public static final DisplayCaseBlock DISPLAY_CASE = register("display_case",
            () -> new DisplayCaseBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.5f)
                    .noOcclusion().sound(SoundType.GLASS).lightLevel(s -> 4)
                    .isRedstoneConductor((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final LayeredPileBlock TREASURE_PILE = register("treasure_pile",
            () -> new LayeredPileBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(0.8f)
                    .noOcclusion().sound(SoundType.CHAIN).lightLevel(s -> 2), 2));
    public static final LayeredPileBlock CASTLE_RUBBLE = register("castle_rubble",
            () -> new LayeredPileBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.8f)
                    .noOcclusion().sound(SoundType.STONE), 3));
    public static final LayeredPileBlock DEADROCK_RUBBLE = register("deadrock_rubble",
            () -> new LayeredPileBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(0.8f)
                    .noOcclusion().sound(SoundType.DEEPSLATE), 3));
    public static final CastleDecorBlock BOOK_STACK = register("book_stack",
            () -> new CastleDecorBlock(clutterProps(SoundType.WOOD), Block.box(2, 0, 3, 14, 9, 13), CastleDecorBlock.Mount.FLOOR));
    public static final CastleDecorBlock SCROLL_PILE = register("scroll_pile",
            () -> new CastleDecorBlock(clutterProps(SoundType.WOOL), Block.box(1, 0, 2, 15, 6, 14), CastleDecorBlock.Mount.FLOOR));
    public static final CastleDecorBlock WRITING_SET = register("writing_set",
            () -> new CastleDecorBlock(clutterProps(SoundType.WOOD), Block.box(1, 0, 2, 15, 8, 14), CastleDecorBlock.Mount.FLOOR));
    public static final CastleDecorBlock ALCHEMY_SET = register("alchemy_set",
            () -> new CastleDecorBlock(clutterProps(SoundType.GLASS).lightLevel(s -> 5), Block.box(1, 0, 3, 15, 11, 13), CastleDecorBlock.Mount.FLOOR));
    public static final CastleDecorBlock BONE_PILE = register("bone_pile",
            () -> new CastleDecorBlock(clutterProps(SoundType.BONE_BLOCK), Block.box(1, 0, 1, 15, 4, 15), CastleDecorBlock.Mount.FLOOR));
    public static final CastleDecorBlock TELESCOPE = register("telescope",
            () -> new BrassTelescopeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5f).noOcclusion()
                    .sound(SoundType.COPPER), Shapes.or(Block.box(4, 0, 4, 12, 9, 12), Block.box(5, 9, 2, 11, 16, 14)), CastleDecorBlock.Mount.FLOOR));
    public static final CastleDecorBlock GREAT_CHANDELIER = register("great_chandelier",
            () -> new CastleDecorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0f).noOcclusion()
                    .noCollission().sound(SoundType.CHAIN).lightLevel(s -> 15), Block.box(4, 0, 4, 12, 16, 12), CastleDecorBlock.Mount.HANGING));
    public static final Block SUPPLY_CRATE = register("supply_crate",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD)));
    public static final CastleRugBlock REGENT_RUG = register("regent_rug",
            () -> new CastleRugBlock(rugProps(MapColor.COLOR_PURPLE)));
    public static final CastleRugBlock DUSK_RUG = register("dusk_rug",
            () -> new CastleRugBlock(rugProps(MapColor.COLOR_BLUE)));

    public static final GravestoneBlock GRAVESTONE = register("gravestone",
            () -> new GravestoneBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0f, 6f)
                    .requiresCorrectToolForDrops().noOcclusion().sound(SoundType.STONE)
                    .lightLevel(s -> switch (s.getValue(GravestoneBlock.SOUL)) {
                        case NONE -> 0;
                        case AWAITING -> 3;
                        case RESTED -> 10;
                    })));
    public static final SpiderEggSacBlock SPIDER_EGG_SAC = register("spider_egg_sac",
            () -> new SpiderEggSacBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.3f)
                    .noOcclusion().sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY)));
    public static final GhostcapBlock GHOSTCAP = register("ghostcap",
            () -> new GhostcapBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).noCollission().instabreak()
                    .sound(SoundType.FUNGUS).lightLevel(s -> 6).offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(PushReaction.DESTROY)));

    private static BlockBehaviour.Properties standardProps(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(0.6f).noOcclusion().noCollission()
                .sound(SoundType.WOOL).ignitedByLava().pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties clutterProps(SoundType sound) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5f).noOcclusion()
                .sound(sound).pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties rugProps(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(0.2f).sound(SoundType.WOOL).ignitedByLava()
                .pushReaction(PushReaction.DESTROY);
    }

    private static Block anchor(DyeColor color) {
        String name = (color == DyeColor.LIGHT_BLUE ? "blue" : color.getName()) + "_rune_anchor";
        RuneColor rune = color == DyeColor.YELLOW ? RuneColor.YELLOW : color == DyeColor.PINK ? RuneColor.PINK : RuneColor.BLUE;
        return register(name, () -> new RuneAnchorBlock(rune, BlockBehaviour.Properties.of()
                .mapColor(color).noOcclusion().strength(1.2f, 12f).lightLevel(s -> 13).sound(SoundType.AMETHYST)));
    }

    static List<Block> entries() {
        return List.copyOf(ENTRIES);
    }

    private static Block registerSimpleBlock(String name, BlockBehaviour.Properties properties) {
        return register(name, () -> new Block(properties));
    }

    private static <T extends Block> T register(String name, Supplier<T> factory) {
        T value = Registry.register(BuiltInRegistries.BLOCK, TFAscension.id(name), factory.get());
        ENTRIES.add(value);
        return value;
    }

    public static void register() {}

    private ModBlocks() {}
}
