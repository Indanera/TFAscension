package net.indanera.tfascension.registry;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.BrassTelescopeBlock;
import net.indanera.tfascension.block.CastleBannerBlock;
import net.indanera.tfascension.block.CastleDecorBlock;
import net.indanera.tfascension.block.CastleRugBlock;
import net.indanera.tfascension.block.CastleStatueBlock;
import net.indanera.tfascension.block.DisplayCaseBlock;
import net.indanera.tfascension.block.LayeredPileBlock;
import net.indanera.tfascension.block.CastleTapestryBlock;
import net.indanera.tfascension.block.CastleUrnBlock;
import net.indanera.tfascension.block.CastleWeaponRackBlock;
import net.indanera.tfascension.block.ChronicleLecternBlock;
import net.indanera.tfascension.block.DissolvedFieldBlock;
import net.indanera.tfascension.block.EchoBellBlock;
import net.indanera.tfascension.block.EmberBrazierBlock;
import net.indanera.tfascension.block.GloamBookshelfBlock;
import net.indanera.tfascension.block.GloamCandelabraBlock;
import net.indanera.tfascension.block.GloamSconceBlock;
import net.indanera.tfascension.block.GhostcapBlock;
import net.indanera.tfascension.block.GravestoneBlock;
import net.indanera.tfascension.block.GreatBellBlock;
import net.indanera.tfascension.block.SpiderEggSacBlock;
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
import net.indanera.tfascension.block.StarAtlasBlock;
import net.indanera.tfascension.block.StatueType;
import net.indanera.tfascension.block.TreasurySealBlock;
import net.indanera.tfascension.entity.RuneColor;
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
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TFAscension.MOD_ID);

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

    public static final DeferredBlock<Block> GLOAM_BRICKS = BLOCKS.registerSimpleBlock("gloam_bricks", () -> gloamStone());
    public static final DeferredBlock<Block> CRACKED_GLOAM_BRICKS = BLOCKS.registerSimpleBlock("cracked_gloam_bricks", () -> gloamStone());
    public static final DeferredBlock<Block> CHISELED_GLOAM_BRICKS = BLOCKS.registerSimpleBlock("chiseled_gloam_bricks", () -> gloamStone());
    public static final DeferredBlock<StairBlock> GLOAM_BRICK_STAIRS = BLOCKS.registerBlock("gloam_brick_stairs", p -> new StairBlock(GLOAM_BRICKS.get().defaultBlockState(), p),
            () -> gloamStone());
    public static final DeferredBlock<SlabBlock> GLOAM_BRICK_SLAB = BLOCKS.registerBlock("gloam_brick_slab", SlabBlock::new,
            () -> gloamStone());
    public static final DeferredBlock<WallBlock> GLOAM_BRICK_WALL = BLOCKS.registerBlock("gloam_brick_wall", WallBlock::new,
            () -> gloamStone().forceSolidOn());

    public static final DeferredBlock<Block> GLOAMSTEEL_BLOCK = BLOCKS.registerSimpleBlock("gloamsteel_block", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(8f, 12f).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<Block> BELL_BRONZE_BLOCK = BLOCKS.registerSimpleBlock("bell_bronze_block", () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(6f, 10f).requiresCorrectToolForDrops().sound(SoundType.METAL));
    public static final DeferredBlock<Block> DAWN_LAMP = BLOCKS.registerSimpleBlock("dawn_lamp", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2f).lightLevel(s -> 15).sound(SoundType.GLASS));

    public static final DeferredBlock<Block> YELLOW_RUNE_ANCHOR = anchor(DyeColor.YELLOW);
    public static final DeferredBlock<Block> BLUE_RUNE_ANCHOR = anchor(DyeColor.LIGHT_BLUE);
    public static final DeferredBlock<Block> PINK_RUNE_ANCHOR = anchor(DyeColor.PINK);

    public static final DeferredBlock<ChronicleLecternBlock> CHRONICLE_LECTERN = BLOCKS.registerBlock("chronicle_lectern", ChronicleLecternBlock::new,
            () -> gloamStone().noOcclusion().strength(-1, 3600000).noLootTable());
    public static final DeferredBlock<PedestalOfAscensionBlock> PEDESTAL_OF_ASCENSION = BLOCKS.registerBlock("pedestal_of_ascension", PedestalOfAscensionBlock::new,
            () -> gloamStone().noOcclusion().strength(-1, 3600000).noLootTable().lightLevel(s ->
                    (int) PedestalOfAscensionBlock.SLOTS.stream().filter(s::getValue).count() * 3));
    public static final DeferredBlock<GreatBellBlock> GREAT_BELL = BLOCKS.registerBlock("great_bell", GreatBellBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(-1, 3600000).noOcclusion()
                    .lightLevel(s -> 9).sound(SoundType.ANVIL).pushReaction(PushReaction.BLOCK).noLootTable());
    public static final DeferredBlock<RegentThroneBlock> REGENT_THRONE = BLOCKS.registerBlock("regent_throne", RegentThroneBlock::new,
            () -> gloamStone().noOcclusion().strength(-1, 3600000).lightLevel(s -> 6).noLootTable());
    public static final DeferredBlock<RegentTrophyBlock> REGENT_TROPHY = BLOCKS.registerBlock("regent_trophy", RegentTrophyBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
                    .instabreak().noOcclusion().lightLevel(s -> 8).sound(SoundType.METAL).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<RegentWallTrophyBlock> REGENT_WALL_TROPHY = BLOCKS.registerBlock("regent_wall_trophy", RegentWallTrophyBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).overrideDescription("block.tfascension.regent_trophy")
                    .instabreak().noOcclusion().lightLevel(s -> 8).sound(SoundType.METAL).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<RuneBarrierBlock> RUNE_BARRIER = BLOCKS.registerBlock("rune_barrier", RuneBarrierBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE)
                    .strength(-1, 3600000).noOcclusion().noLootTable().lightLevel(s -> 6).sound(SoundType.AMETHYST)
                    .pushReaction(PushReaction.BLOCK).isViewBlocking((s, l, p) -> false));
    public static final DeferredBlock<DissolvedFieldBlock> DISSOLVED_FIELD = BLOCKS.registerBlock("dissolved_field", DissolvedFieldBlock::new,
            () -> BlockBehaviour.Properties.of().noCollision().noOcclusion().noLootTable()
                    .strength(-1, 3600000).replaceable().pushReaction(PushReaction.BLOCK));

    public static final DeferredBlock<SentryFloorboardBlock> SENTRY_FLOORBOARD = BLOCKS.registerBlock("sentry_floorboard", SentryFloorboardBlock::new,
            () -> BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(SentryFloorboardBlock.PRESSED) ? 7 : 0));

    public static final DeferredBlock<StarAtlasBlock> STAR_ATLAS = BLOCKS.registerBlock("star_atlas", StarAtlasBlock::new,
            () -> BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.WOOD)
                    .lightLevel(state -> 7));

    public static final DeferredBlock<EchoBellBlock> ECHO_BELL = BLOCKS.registerBlock("echo_bell", EchoBellBlock::new,
            () -> BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(EchoBellBlock.RINGING) ? 10 : 3));

    public static final DeferredBlock<MothLanternBlock> MOTH_LANTERN = BLOCKS.registerBlock("moth_lantern", MothLanternBlock::new,
            () -> BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.LANTERN)
                    .lightLevel(state -> state.getValue(MothLanternBlock.LIT) ? 15 : 8));

    public static final DeferredBlock<EmberBrazierBlock> EMBER_BRAZIER = BLOCKS.registerBlock("ember_brazier", EmberBrazierBlock::new,
            () -> BlockBehaviour.Properties.of().strength(1f).noOcclusion().sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(EmberBrazierBlock.GLOWING) ? 15 : 10));

    public static final DeferredBlock<CastleStatueBlock> DAWN_GUARDIAN_STATUE = BLOCKS.registerBlock(StatueType.DAWN_GUARDIAN.id, p -> new CastleStatueBlock(StatueType.DAWN_GUARDIAN, p),
            () -> statueProps());
    public static final DeferredBlock<CastleStatueBlock> STAG_KNIGHT_STATUE = BLOCKS.registerBlock(StatueType.STAG_KNIGHT.id, p -> new CastleStatueBlock(StatueType.STAG_KNIGHT, p),
            () -> statueProps());
    public static final DeferredBlock<CastleStatueBlock> TWILIGHT_OWL_STATUE = BLOCKS.registerBlock(StatueType.TWILIGHT_OWL.id, p -> new CastleStatueBlock(StatueType.TWILIGHT_OWL, p),
            () -> statueProps());
    public static final DeferredBlock<CastleStatueBlock> CHAINED_PILGRIM_STATUE = BLOCKS.registerBlock(StatueType.CHAINED_PILGRIM.id, p -> new CastleStatueBlock(StatueType.CHAINED_PILGRIM, p),
            () -> statueProps());
    public static final DeferredBlock<CastleStatueBlock> FORGE_COLOSSUS_STATUE = BLOCKS.registerBlock(StatueType.FORGE_COLOSSUS.id, p -> new CastleStatueBlock(StatueType.FORGE_COLOSSUS, p),
            () -> statueProps());
    public static final DeferredBlock<CastleStatueBlock> BELL_SERAPH_STATUE = BLOCKS.registerBlock(StatueType.BELL_SERAPH.id, p -> new CastleStatueBlock(StatueType.BELL_SERAPH, p),
            () -> statueProps());
    public static final DeferredBlock<CastleStatueBlock> WALL_DAWN_SENTINEL_STATUE = BLOCKS.registerBlock(StatueType.WALL_DAWN_SENTINEL.id, p -> new CastleStatueBlock(StatueType.WALL_DAWN_SENTINEL, p),
            () -> statueProps());
    public static final DeferredBlock<CastleStatueBlock> WALL_GARGOYLE_STATUE = BLOCKS.registerBlock(StatueType.WALL_GARGOYLE.id, p -> new CastleStatueBlock(StatueType.WALL_GARGOYLE, p),
            () -> statueProps());
    public static final DeferredBlock<CastleStatueBlock> WALL_STAG_HERALD_STATUE = BLOCKS.registerBlock(StatueType.WALL_STAG_HERALD.id, p -> new CastleStatueBlock(StatueType.WALL_STAG_HERALD, p),
            () -> statueProps());

    public static final DeferredBlock<GloamBookshelfBlock> GLOAM_BOOKSHELF = BLOCKS.registerBlock("gloam_bookshelf", GloamBookshelfBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(2.0f, 6f).sound(SoundType.WOOD));
    public static final DeferredBlock<CastleTapestryBlock> REGENT_TAPESTRY = BLOCKS.registerBlock("regent_tapestry", CastleTapestryBlock::new,
            () -> tapestryProps());
    public static final DeferredBlock<CastleTapestryBlock> ECLIPSE_TAPESTRY = BLOCKS.registerBlock("eclipse_tapestry", CastleTapestryBlock::new,
            () -> tapestryProps());
    public static final DeferredBlock<CastleTapestryBlock> CONSTELLATION_TAPESTRY = BLOCKS.registerBlock("constellation_tapestry", CastleTapestryBlock::new,
            () -> tapestryProps());
    public static final DeferredBlock<CastleTapestryBlock> DAWN_TAPESTRY = BLOCKS.registerBlock("dawn_tapestry", CastleTapestryBlock::new,
            () -> tapestryProps());
    public static final DeferredBlock<GloamCandelabraBlock> GLOAM_CANDELABRA = BLOCKS.registerBlock("gloam_candelabra", GloamCandelabraBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5f).noOcclusion()
                    .lightLevel(s -> 14).sound(SoundType.METAL));
    public static final DeferredBlock<GloamSconceBlock> GLOAM_SCONCE = BLOCKS.registerBlock("gloam_sconce", GloamSconceBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.2f).noOcclusion()
                    .lightLevel(s -> 13).sound(SoundType.METAL));
    public static final DeferredBlock<CastleUrnBlock> CASTLE_URN = BLOCKS.registerBlock("castle_urn", CastleUrnBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(0.6f).noOcclusion()
                    .sound(SoundType.DECORATED_POT));
    public static final DeferredBlock<SoulCageBlock> SOUL_CAGE = BLOCKS.registerBlock("soul_cage", SoulCageBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(2.5f).noOcclusion()
                    .lightLevel(s -> 8).sound(SoundType.CHAIN));
    public static final DeferredBlock<TransparentBlock> RUNE_LATTICE_GLASS = BLOCKS.registerBlock("rune_lattice_glass", TransparentBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.5f)
                    .noOcclusion().sound(SoundType.GLASS).lightLevel(s -> 3)
                    .isValidSpawn((s, l, p, t) -> false).isRedstoneConductor((s, l, p) -> false)
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false));
    public static final DeferredBlock<CastleWeaponRackBlock> CASTLE_WEAPON_RACK = BLOCKS.registerBlock("castle_weapon_rack", CastleWeaponRackBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(2.0f)
                    .noOcclusion().sound(SoundType.METAL));
    public static final DeferredBlock<SealedReliquaryBlock> SEALED_RELIQUARY = BLOCKS.registerBlock("sealed_reliquary", SealedReliquaryBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(4.0f, 30f)
                    .noOcclusion().sound(SoundType.NETHERITE_BLOCK)
                    .lightLevel(s -> s.getValue(SealedReliquaryBlock.SEAL) == SealedReliquaryBlock.Seal.OPEN ? 2 : 9));
    public static final DeferredBlock<TreasurySealBlock> TREASURY_SEAL = BLOCKS.registerBlock("treasury_seal", TreasurySealBlock::new,
            () -> gloamStone().noOcclusion().strength(-1, 3600000).noLootTable()
                    .lightLevel(s -> s.getValue(TreasurySealBlock.SIGILS) * 4));

    public static final DeferredBlock<CastleBannerBlock> DAWN_STANDARD = BLOCKS.registerBlock("dawn_standard", CastleBannerBlock::new,
            () -> standardProps(MapColor.COLOR_YELLOW));
    public static final DeferredBlock<CastleBannerBlock> DUSK_STANDARD = BLOCKS.registerBlock("dusk_standard", CastleBannerBlock::new,
            () -> standardProps(MapColor.COLOR_BLUE));
    public static final DeferredBlock<CastleBannerBlock> ROSE_STANDARD = BLOCKS.registerBlock("rose_standard", CastleBannerBlock::new,
            () -> standardProps(MapColor.COLOR_PINK));
    public static final DeferredBlock<CastleBannerBlock> REGENT_STANDARD = BLOCKS.registerBlock("regent_standard", CastleBannerBlock::new,
            () -> standardProps(MapColor.COLOR_PURPLE));
    public static final DeferredBlock<DisplayCaseBlock> DISPLAY_CASE = BLOCKS.registerBlock("display_case", DisplayCaseBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.5f)
                    .noOcclusion().sound(SoundType.GLASS).lightLevel(s -> 4)
                    .isRedstoneConductor((s, l, p) -> false).isViewBlocking((s, l, p) -> false));
    public static final DeferredBlock<LayeredPileBlock> TREASURE_PILE = BLOCKS.registerBlock("treasure_pile", p -> new LayeredPileBlock(p, 2),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(0.8f)
                    .noOcclusion().sound(SoundType.CHAIN).lightLevel(s -> 2));
    public static final DeferredBlock<LayeredPileBlock> CASTLE_RUBBLE = BLOCKS.registerBlock("castle_rubble", p -> new LayeredPileBlock(p, 3),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.8f)
                    .noOcclusion().sound(SoundType.STONE));
    public static final DeferredBlock<LayeredPileBlock> DEADROCK_RUBBLE = BLOCKS.registerBlock("deadrock_rubble", p -> new LayeredPileBlock(p, 3),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(0.8f)
                    .noOcclusion().sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<CastleDecorBlock> BOOK_STACK = BLOCKS.registerBlock("book_stack", p -> new CastleDecorBlock(p, Block.box(2, 0, 3, 14, 9, 13), CastleDecorBlock.Mount.FLOOR),
            () -> clutterProps(SoundType.WOOD));
    public static final DeferredBlock<CastleDecorBlock> SCROLL_PILE = BLOCKS.registerBlock("scroll_pile", p -> new CastleDecorBlock(p, Block.box(1, 0, 2, 15, 6, 14), CastleDecorBlock.Mount.FLOOR),
            () -> clutterProps(SoundType.WOOL));
    public static final DeferredBlock<CastleDecorBlock> WRITING_SET = BLOCKS.registerBlock("writing_set", p -> new CastleDecorBlock(p, Block.box(1, 0, 2, 15, 8, 14), CastleDecorBlock.Mount.FLOOR),
            () -> clutterProps(SoundType.WOOD));
    public static final DeferredBlock<CastleDecorBlock> ALCHEMY_SET = BLOCKS.registerBlock("alchemy_set", p -> new CastleDecorBlock(p, Block.box(1, 0, 3, 15, 11, 13), CastleDecorBlock.Mount.FLOOR),
            () -> clutterProps(SoundType.GLASS).lightLevel(s -> 5));
    public static final DeferredBlock<CastleDecorBlock> BONE_PILE = BLOCKS.registerBlock("bone_pile", p -> new CastleDecorBlock(p, Block.box(1, 0, 1, 15, 4, 15), CastleDecorBlock.Mount.FLOOR),
            () -> clutterProps(SoundType.BONE_BLOCK));
    public static final DeferredBlock<CastleDecorBlock> TELESCOPE = BLOCKS.registerBlock("telescope", p -> new BrassTelescopeBlock(p, Shapes.or(Block.box(4, 0, 4, 12, 9, 12), Block.box(5, 9, 2, 11, 16, 14)), CastleDecorBlock.Mount.FLOOR),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5f).noOcclusion()
                    .sound(SoundType.COPPER));
    public static final DeferredBlock<CastleDecorBlock> GREAT_CHANDELIER = BLOCKS.registerBlock("great_chandelier", p -> new CastleDecorBlock(p, Block.box(4, 0, 4, 12, 16, 12), CastleDecorBlock.Mount.HANGING),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0f).noOcclusion()
                    .noCollision().sound(SoundType.CHAIN).lightLevel(s -> 15));
    public static final DeferredBlock<Block> SUPPLY_CRATE = BLOCKS.registerBlock("supply_crate", Block::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD));
    public static final DeferredBlock<CastleRugBlock> REGENT_RUG = BLOCKS.registerBlock("regent_rug", CastleRugBlock::new,
            () -> rugProps(MapColor.COLOR_PURPLE));
    public static final DeferredBlock<CastleRugBlock> DUSK_RUG = BLOCKS.registerBlock("dusk_rug", CastleRugBlock::new,
            () -> rugProps(MapColor.COLOR_BLUE));

    public static final DeferredBlock<GravestoneBlock> GRAVESTONE = BLOCKS.registerBlock("gravestone", GravestoneBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0f, 6f)
                    .requiresCorrectToolForDrops().noOcclusion().sound(SoundType.STONE)
                    .lightLevel(s -> switch (s.getValue(GravestoneBlock.SOUL)) {
                        case NONE -> 0;
                        case AWAITING -> 3;
                        case RESTED -> 10;
                    }));
    public static final DeferredBlock<SpiderEggSacBlock> SPIDER_EGG_SAC = BLOCKS.registerBlock("spider_egg_sac", SpiderEggSacBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.3f)
                    .noOcclusion().sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<GhostcapBlock> GHOSTCAP = BLOCKS.registerBlock("ghostcap", GhostcapBlock::new,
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

    private static DeferredBlock<Block> anchor(DyeColor color) {
        String name = (color == DyeColor.LIGHT_BLUE ? "blue" : color.getName()) + "_rune_anchor";
        RuneColor rune = color == DyeColor.YELLOW ? RuneColor.YELLOW : color == DyeColor.PINK ? RuneColor.PINK : RuneColor.BLUE;
        return BLOCKS.registerBlock(name, p -> new RuneAnchorBlock(rune, p),
            () -> BlockBehaviour.Properties.of()
                .mapColor(color).noOcclusion().strength(1.2f, 12f).lightLevel(s -> 13).sound(SoundType.AMETHYST));
    }

    private ModBlocks() {}
}
