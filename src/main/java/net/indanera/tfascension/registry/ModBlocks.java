package net.indanera.tfascension.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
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
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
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
                .noCollision().noOcclusion().sound(SoundType.WOOL);
    }

    public static final Block GLOAM_BRICKS = registerSimpleBlock("gloam_bricks", () -> gloamStone());
    public static final Block CRACKED_GLOAM_BRICKS = registerSimpleBlock("cracked_gloam_bricks", () -> gloamStone());
    public static final Block CHISELED_GLOAM_BRICKS = registerSimpleBlock("chiseled_gloam_bricks", () -> gloamStone());
    public static final StairBlock GLOAM_BRICK_STAIRS = registerBlock("gloam_brick_stairs", p -> new StairBlock(GLOAM_BRICKS.defaultBlockState(), p),
            () -> gloamStone());
    public static final SlabBlock GLOAM_BRICK_SLAB = registerBlock("gloam_brick_slab", SlabBlock::new,
            () -> gloamStone());
    public static final WallBlock GLOAM_BRICK_WALL = registerBlock("gloam_brick_wall", WallBlock::new,
            () -> gloamStone().forceSolidOn());

    public static final Block GLOAMSTEEL_BLOCK = registerSimpleBlock("gloamsteel_block", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(8f, 12f).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK));
    public static final Block BELL_BRONZE_BLOCK = registerSimpleBlock("bell_bronze_block", () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(6f, 10f).requiresCorrectToolForDrops().sound(SoundType.METAL));
    public static final Block DAWN_LAMP = registerSimpleBlock("dawn_lamp", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2f).lightLevel(s -> 15).sound(SoundType.GLASS));

    public static final Block YELLOW_RUNE_ANCHOR = anchor(DyeColor.YELLOW);
    public static final Block BLUE_RUNE_ANCHOR = anchor(DyeColor.LIGHT_BLUE);
    public static final Block PINK_RUNE_ANCHOR = anchor(DyeColor.PINK);

    public static final ChronicleLecternBlock CHRONICLE_LECTERN = registerBlock("chronicle_lectern", ChronicleLecternBlock::new,
            () -> gloamStone().noOcclusion().strength(-1, 3600000).noLootTable());
    public static final PedestalOfAscensionBlock PEDESTAL_OF_ASCENSION = registerBlock("pedestal_of_ascension", PedestalOfAscensionBlock::new,
            () -> gloamStone().noOcclusion().strength(-1, 3600000).noLootTable().lightLevel(s ->
                    (int) PedestalOfAscensionBlock.SLOTS.stream().filter(s::getValue).count() * 3));
    public static final GreatBellBlock GREAT_BELL = registerBlock("great_bell", GreatBellBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(-1, 3600000).noOcclusion()
                    .lightLevel(s -> 9).sound(SoundType.ANVIL).pushReaction(PushReaction.BLOCK).noLootTable());
    public static final RegentThroneBlock REGENT_THRONE = registerBlock("regent_throne", RegentThroneBlock::new,
            () -> gloamStone().noOcclusion().strength(-1, 3600000).lightLevel(s -> 6).noLootTable());
    public static final RegentTrophyBlock REGENT_TROPHY = registerBlock("regent_trophy", RegentTrophyBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
                    .instabreak().noOcclusion().lightLevel(s -> 8).sound(SoundType.METAL).pushReaction(PushReaction.DESTROY));
    public static final RegentWallTrophyBlock REGENT_WALL_TROPHY = registerBlock("regent_wall_trophy", RegentWallTrophyBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).overrideDescription("block.tfascension.regent_trophy")
                    .instabreak().noOcclusion().lightLevel(s -> 8).sound(SoundType.METAL).pushReaction(PushReaction.DESTROY));
    public static final RuneBarrierBlock RUNE_BARRIER = registerBlock("rune_barrier", RuneBarrierBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE)
                    .strength(-1, 3600000).noOcclusion().noLootTable().lightLevel(s -> 6).sound(SoundType.AMETHYST)
                    .pushReaction(PushReaction.BLOCK).isViewBlocking((s, l, p) -> false));
    public static final DissolvedFieldBlock DISSOLVED_FIELD = registerBlock("dissolved_field", DissolvedFieldBlock::new,
            () -> BlockBehaviour.Properties.of().noCollision().noOcclusion().noLootTable()
                    .strength(-1, 3600000).replaceable().pushReaction(PushReaction.BLOCK));

    public static final SentryFloorboardBlock SENTRY_FLOORBOARD = registerBlock("sentry_floorboard", SentryFloorboardBlock::new,
            () -> BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(SentryFloorboardBlock.PRESSED) ? 7 : 0));

    public static final StarAtlasBlock STAR_ATLAS = registerBlock("star_atlas", StarAtlasBlock::new,
            () -> BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.WOOD)
                    .lightLevel(state -> 7));

    public static final EchoBellBlock ECHO_BELL = registerBlock("echo_bell", EchoBellBlock::new,
            () -> BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(EchoBellBlock.RINGING) ? 10 : 3));

    public static final MothLanternBlock MOTH_LANTERN = registerBlock("moth_lantern", MothLanternBlock::new,
            () -> BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.LANTERN)
                    .lightLevel(state -> state.getValue(MothLanternBlock.LIT) ? 15 : 8));

    public static final EmberBrazierBlock EMBER_BRAZIER = registerBlock("ember_brazier", EmberBrazierBlock::new,
            () -> BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(EmberBrazierBlock.GLOWING) ? 15 : 10));

    public static final CastleStatueBlock DAWN_GUARDIAN_STATUE = registerBlock(StatueType.DAWN_GUARDIAN.id, p -> new CastleStatueBlock(StatueType.DAWN_GUARDIAN, p),
            () -> statueProps());
    public static final CastleStatueBlock STAG_KNIGHT_STATUE = registerBlock(StatueType.STAG_KNIGHT.id, p -> new CastleStatueBlock(StatueType.STAG_KNIGHT, p),
            () -> statueProps());
    public static final CastleStatueBlock TWILIGHT_OWL_STATUE = registerBlock(StatueType.TWILIGHT_OWL.id, p -> new CastleStatueBlock(StatueType.TWILIGHT_OWL, p),
            () -> statueProps());
    public static final CastleStatueBlock CHAINED_PILGRIM_STATUE = registerBlock(StatueType.CHAINED_PILGRIM.id, p -> new CastleStatueBlock(StatueType.CHAINED_PILGRIM, p),
            () -> statueProps());
    public static final CastleStatueBlock FORGE_COLOSSUS_STATUE = registerBlock(StatueType.FORGE_COLOSSUS.id, p -> new CastleStatueBlock(StatueType.FORGE_COLOSSUS, p),
            () -> statueProps());
    public static final CastleStatueBlock BELL_SERAPH_STATUE = registerBlock(StatueType.BELL_SERAPH.id, p -> new CastleStatueBlock(StatueType.BELL_SERAPH, p),
            () -> statueProps());
    public static final CastleStatueBlock WALL_DAWN_SENTINEL_STATUE = registerBlock(StatueType.WALL_DAWN_SENTINEL.id, p -> new CastleStatueBlock(StatueType.WALL_DAWN_SENTINEL, p),
            () -> statueProps());
    public static final CastleStatueBlock WALL_GARGOYLE_STATUE = registerBlock(StatueType.WALL_GARGOYLE.id, p -> new CastleStatueBlock(StatueType.WALL_GARGOYLE, p),
            () -> statueProps());
    public static final CastleStatueBlock WALL_STAG_HERALD_STATUE = registerBlock(StatueType.WALL_STAG_HERALD.id, p -> new CastleStatueBlock(StatueType.WALL_STAG_HERALD, p),
            () -> statueProps());

    public static final GloamBookshelfBlock GLOAM_BOOKSHELF = registerBlock("gloam_bookshelf", GloamBookshelfBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(2.0f, 6f).sound(SoundType.WOOD));
    public static final CastleTapestryBlock REGENT_TAPESTRY = registerBlock("regent_tapestry", CastleTapestryBlock::new,
            () -> tapestryProps());
    public static final CastleTapestryBlock ECLIPSE_TAPESTRY = registerBlock("eclipse_tapestry", CastleTapestryBlock::new,
            () -> tapestryProps());
    public static final CastleTapestryBlock CONSTELLATION_TAPESTRY = registerBlock("constellation_tapestry", CastleTapestryBlock::new,
            () -> tapestryProps());
    public static final CastleTapestryBlock DAWN_TAPESTRY = registerBlock("dawn_tapestry", CastleTapestryBlock::new,
            () -> tapestryProps());
    public static final GloamCandelabraBlock GLOAM_CANDELABRA = registerBlock("gloam_candelabra", GloamCandelabraBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5f).noOcclusion()
                    .lightLevel(s -> 14).sound(SoundType.METAL));
    public static final GloamSconceBlock GLOAM_SCONCE = registerBlock("gloam_sconce", GloamSconceBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.2f).noOcclusion()
                    .lightLevel(s -> 13).sound(SoundType.METAL));
    public static final CastleUrnBlock CASTLE_URN = registerBlock("castle_urn", CastleUrnBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(0.6f).noOcclusion()
                    .sound(SoundType.DECORATED_POT));
    public static final SoulCageBlock SOUL_CAGE = registerBlock("soul_cage", SoulCageBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(2.5f).noOcclusion()
                    .lightLevel(s -> 8).sound(SoundType.CHAIN));
    public static final TransparentBlock RUNE_LATTICE_GLASS = registerBlock("rune_lattice_glass", TransparentBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.5f)
                    .noOcclusion().sound(SoundType.GLASS).lightLevel(s -> 3)
                    .isValidSpawn((s, l, p, t) -> false).isRedstoneConductor((s, l, p) -> false)
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false));
    public static final CastleWeaponRackBlock CASTLE_WEAPON_RACK = registerBlock("castle_weapon_rack", CastleWeaponRackBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(2.0f)
                    .noOcclusion().sound(SoundType.METAL));
    public static final SealedReliquaryBlock SEALED_RELIQUARY = registerBlock("sealed_reliquary", SealedReliquaryBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(4.0f, 30f)
                    .noOcclusion().sound(SoundType.NETHERITE_BLOCK)
                    .lightLevel(s -> s.getValue(SealedReliquaryBlock.SEAL) == SealedReliquaryBlock.Seal.OPEN ? 2 : 9));
    public static final TreasurySealBlock TREASURY_SEAL = registerBlock("treasury_seal", TreasurySealBlock::new,
            () -> gloamStone().noOcclusion().strength(-1, 3600000).noLootTable()
                    .lightLevel(s -> s.getValue(TreasurySealBlock.SIGILS) * 4));

    public static final CastleBannerBlock DAWN_STANDARD = registerBlock("dawn_standard", CastleBannerBlock::new,
            () -> standardProps(MapColor.COLOR_YELLOW));
    public static final CastleBannerBlock DUSK_STANDARD = registerBlock("dusk_standard", CastleBannerBlock::new,
            () -> standardProps(MapColor.COLOR_BLUE));
    public static final CastleBannerBlock ROSE_STANDARD = registerBlock("rose_standard", CastleBannerBlock::new,
            () -> standardProps(MapColor.COLOR_PINK));
    public static final CastleBannerBlock REGENT_STANDARD = registerBlock("regent_standard", CastleBannerBlock::new,
            () -> standardProps(MapColor.COLOR_PURPLE));
    public static final DisplayCaseBlock DISPLAY_CASE = registerBlock("display_case", DisplayCaseBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.5f)
                    .noOcclusion().sound(SoundType.GLASS).lightLevel(s -> 4)
                    .isRedstoneConductor((s, l, p) -> false).isViewBlocking((s, l, p) -> false));
    public static final LayeredPileBlock TREASURE_PILE = registerBlock("treasure_pile", p -> new LayeredPileBlock(p, 2),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(0.8f)
                    .noOcclusion().sound(SoundType.CHAIN).lightLevel(s -> 2));
    public static final LayeredPileBlock CASTLE_RUBBLE = registerBlock("castle_rubble", p -> new LayeredPileBlock(p, 3),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.8f)
                    .noOcclusion().sound(SoundType.STONE));
    public static final LayeredPileBlock DEADROCK_RUBBLE = registerBlock("deadrock_rubble", p -> new LayeredPileBlock(p, 3),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(0.8f)
                    .noOcclusion().sound(SoundType.DEEPSLATE));
    public static final CastleDecorBlock BOOK_STACK = registerBlock("book_stack", p -> new CastleDecorBlock(p, Block.box(2, 0, 3, 14, 9, 13), CastleDecorBlock.Mount.FLOOR),
            () -> clutterProps(SoundType.WOOD));
    public static final CastleDecorBlock SCROLL_PILE = registerBlock("scroll_pile", p -> new CastleDecorBlock(p, Block.box(1, 0, 2, 15, 6, 14), CastleDecorBlock.Mount.FLOOR),
            () -> clutterProps(SoundType.WOOL));
    public static final CastleDecorBlock WRITING_SET = registerBlock("writing_set", p -> new CastleDecorBlock(p, Block.box(1, 0, 2, 15, 8, 14), CastleDecorBlock.Mount.FLOOR),
            () -> clutterProps(SoundType.WOOD));
    public static final CastleDecorBlock ALCHEMY_SET = registerBlock("alchemy_set", p -> new CastleDecorBlock(p, Block.box(1, 0, 3, 15, 11, 13), CastleDecorBlock.Mount.FLOOR),
            () -> clutterProps(SoundType.GLASS).lightLevel(s -> 5));
    public static final CastleDecorBlock BONE_PILE = registerBlock("bone_pile", p -> new CastleDecorBlock(p, Block.box(1, 0, 1, 15, 4, 15), CastleDecorBlock.Mount.FLOOR),
            () -> clutterProps(SoundType.BONE_BLOCK));
    public static final CastleDecorBlock TELESCOPE = registerBlock("telescope", p -> new BrassTelescopeBlock(p, Shapes.or(Block.box(4, 0, 4, 12, 9, 12), Block.box(5, 9, 2, 11, 16, 14)), CastleDecorBlock.Mount.FLOOR),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5f).noOcclusion()
                    .sound(SoundType.COPPER));
    public static final CastleDecorBlock GREAT_CHANDELIER = registerBlock("great_chandelier", p -> new CastleDecorBlock(p, Block.box(4, 0, 4, 12, 16, 12), CastleDecorBlock.Mount.HANGING),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0f).noOcclusion()
                    .noCollision().sound(SoundType.CHAIN).lightLevel(s -> 15));
    public static final Block SUPPLY_CRATE = registerBlock("supply_crate", Block::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD));
    public static final CastleRugBlock REGENT_RUG = registerBlock("regent_rug", CastleRugBlock::new,
            () -> rugProps(MapColor.COLOR_PURPLE));
    public static final CastleRugBlock DUSK_RUG = registerBlock("dusk_rug", CastleRugBlock::new,
            () -> rugProps(MapColor.COLOR_BLUE));

    public static final GravestoneBlock GRAVESTONE = registerBlock("gravestone", GravestoneBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0f, 6f)
                    .requiresCorrectToolForDrops().noOcclusion().sound(SoundType.STONE)
                    .lightLevel(s -> switch (s.getValue(GravestoneBlock.SOUL)) {
                        case NONE -> 0;
                        case AWAITING -> 3;
                        case RESTED -> 10;
                    }));
    public static final SpiderEggSacBlock SPIDER_EGG_SAC = registerBlock("spider_egg_sac", SpiderEggSacBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.3f)
                    .noOcclusion().sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY));
    public static final GhostcapBlock GHOSTCAP = registerBlock("ghostcap", GhostcapBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).noCollision().instabreak()
                    .sound(SoundType.FUNGUS).lightLevel(s -> 6).offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(PushReaction.DESTROY));

    private static BlockBehaviour.Properties standardProps(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(0.6f).noOcclusion().noCollision()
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
        return registerBlock(name, p -> new RuneAnchorBlock(rune, p),
            () -> BlockBehaviour.Properties.of()
                .mapColor(color).noOcclusion().strength(1.2f, 12f).lightLevel(s -> 13).sound(SoundType.AMETHYST));
    }

    static List<Block> entries() {
        return List.copyOf(ENTRIES);
    }

    private static <T extends Block> T registerBlock(String name, Function<BlockBehaviour.Properties, T> factory,
                                                       Supplier<BlockBehaviour.Properties> properties) {
        T value = Registry.register(BuiltInRegistries.BLOCK, TFAscension.id(name),
                factory.apply(properties.get().setId(ResourceKey.create(Registries.BLOCK, TFAscension.id(name)))));
        ENTRIES.add(value);
        return value;
    }

    private static Block registerSimpleBlock(String name, Supplier<BlockBehaviour.Properties> properties) {
        return registerBlock(name, Block::new, properties);
    }

    public static void register() {}

    private ModBlocks() {}
}
