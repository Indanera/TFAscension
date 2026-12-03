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
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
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

    public static final Block GLOAM_BRICKS = registerSimpleBlock("gloam_bricks", ModBlocks::gloamStone);
    public static final Block CRACKED_GLOAM_BRICKS = registerSimpleBlock("cracked_gloam_bricks", ModBlocks::gloamStone);
    public static final Block CHISELED_GLOAM_BRICKS = registerSimpleBlock("chiseled_gloam_bricks", ModBlocks::gloamStone);
    public static final StairBlock GLOAM_BRICK_STAIRS = registerBlock("gloam_brick_stairs", p -> new StairBlock(GLOAM_BRICKS.defaultBlockState(), p), ModBlocks::gloamStone);
    public static final SlabBlock GLOAM_BRICK_SLAB = registerBlock("gloam_brick_slab", SlabBlock::new, ModBlocks::gloamStone);
    public static final WallBlock GLOAM_BRICK_WALL = registerBlock("gloam_brick_wall", WallBlock::new, () -> gloamStone().forceSolidOn());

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
    public static final Block REGENT_TROPHY = registerBlock("regent_trophy", TrophyStandBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
                    .strength(1f).noOcclusion().lightLevel(s -> 8).sound(SoundType.METAL));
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

    private static Block anchor(DyeColor color) {
        String name = (color == DyeColor.LIGHT_BLUE ? "blue" : color.getName()) + "_rune_anchor";
        RuneColor rune = color == DyeColor.YELLOW ? RuneColor.YELLOW : color == DyeColor.PINK ? RuneColor.PINK : RuneColor.BLUE;
        return registerBlock(name, p -> new RuneAnchorBlock(rune, p), () -> BlockBehaviour.Properties.of()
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
