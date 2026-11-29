package net.indanera.tfascension.registry;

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
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TFAscension.MOD_ID);

    private static BlockBehaviour.Properties gloamStone() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(50f, 1200f)
                .requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_BRICKS);
    }

    public static final DeferredBlock<Block> GLOAM_BRICKS = BLOCKS.registerSimpleBlock("gloam_bricks", ModBlocks::gloamStone);
    public static final DeferredBlock<Block> CRACKED_GLOAM_BRICKS = BLOCKS.registerSimpleBlock("cracked_gloam_bricks", ModBlocks::gloamStone);
    public static final DeferredBlock<Block> CHISELED_GLOAM_BRICKS = BLOCKS.registerSimpleBlock("chiseled_gloam_bricks", ModBlocks::gloamStone);
    public static final DeferredBlock<StairBlock> GLOAM_BRICK_STAIRS = BLOCKS.registerBlock("gloam_brick_stairs", p -> new StairBlock(GLOAM_BRICKS.get().defaultBlockState(), p), ModBlocks::gloamStone);
    public static final DeferredBlock<SlabBlock> GLOAM_BRICK_SLAB = BLOCKS.registerBlock("gloam_brick_slab", SlabBlock::new, ModBlocks::gloamStone);
    public static final DeferredBlock<WallBlock> GLOAM_BRICK_WALL = BLOCKS.registerBlock("gloam_brick_wall", WallBlock::new, () -> gloamStone().forceSolidOn());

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
    public static final DeferredBlock<Block> REGENT_TROPHY = BLOCKS.registerBlock("regent_trophy", TrophyStandBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
                    .strength(1f).noOcclusion().lightLevel(s -> 8).sound(SoundType.METAL));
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

    private static DeferredBlock<Block> anchor(DyeColor color) {
        String name = (color == DyeColor.LIGHT_BLUE ? "blue" : color.getName()) + "_rune_anchor";
        RuneColor rune = color == DyeColor.YELLOW ? RuneColor.YELLOW : color == DyeColor.PINK ? RuneColor.PINK : RuneColor.BLUE;
        return BLOCKS.registerBlock(name, p -> new RuneAnchorBlock(rune, p), () -> BlockBehaviour.Properties.of()
                .mapColor(color).noOcclusion().strength(1.2f, 12f).lightLevel(s -> 13).sound(SoundType.AMETHYST));
    }

    private ModBlocks() {}
}
