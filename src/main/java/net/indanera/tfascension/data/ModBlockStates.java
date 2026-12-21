package net.indanera.tfascension.data;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.indanera.tfascension.block.CastleBannerBlock;
import net.indanera.tfascension.block.CastleRugBlock;
import net.indanera.tfascension.block.GravestoneBlock;
import net.indanera.tfascension.block.LayeredPileBlock;
import net.neoforged.neoforge.client.model.generators.ModelFile;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.CastleStatueBlock;
import net.indanera.tfascension.block.CastleTapestryBlock;
import net.indanera.tfascension.block.EmberBrazierBlock;
import net.indanera.tfascension.block.MothLanternBlock;
import net.indanera.tfascension.block.PedestalOfAscensionBlock;
import net.indanera.tfascension.block.SealedReliquaryBlock;
import net.indanera.tfascension.block.SentryFloorboardBlock;
import net.indanera.tfascension.block.SoulCageBlock;
import net.indanera.tfascension.block.StarAtlasBlock;
import net.indanera.tfascension.block.TreasurySealBlock;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

final class ModBlockStates extends BlockStateProvider {
    ModBlockStates(PackOutput out, ExistingFileHelper files) {
        super(out, TFAscension.MOD_ID, files);
    }

    @Override
    protected void registerStatesAndModels() {
        cube(ModBlocks.GLOAM_BRICKS);
        cube(ModBlocks.CRACKED_GLOAM_BRICKS);
        cube(ModBlocks.CHISELED_GLOAM_BRICKS);
        cube(ModBlocks.GLOAMSTEEL_BLOCK);
        cube(ModBlocks.BELL_BRONZE_BLOCK);

        var floorboard = ModBlocks.SENTRY_FLOORBOARD.get();
        getVariantBuilder(floorboard).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc(
                        state.getValue(SentryFloorboardBlock.PRESSED) ? "block/sentry_floorboard_pressed" : "block/sentry_floorboard")))
                .build());
        simpleBlockItem(floorboard, models().getExistingFile(modLoc("block/sentry_floorboard")));

        var atlas = ModBlocks.STAR_ATLAS.get();
        getVariantBuilder(atlas).forAllStates(state -> {
            int page = state.getValue(StarAtlasBlock.PAGE);
            String model = page == 0 ? "star_atlas" : "star_atlas_" + page;
            return ConfiguredModel.builder()
                    .modelFile(models().getExistingFile(modLoc("block/" + model))).build();
        });
        simpleBlockItem(atlas, models().getExistingFile(modLoc("block/star_atlas")));

        var echoBell = ModBlocks.ECHO_BELL.get();
        simpleBlock(echoBell, models().getExistingFile(modLoc("block/echo_bell_frame")));
        simpleBlockItem(echoBell, models().getExistingFile(modLoc("block/echo_bell")));

        var mothLantern = ModBlocks.MOTH_LANTERN.get();
        getVariantBuilder(mothLantern).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc(
                        state.getValue(MothLanternBlock.LIT) ? "block/moth_lantern_lit" : "block/moth_lantern")))
                .build());
        simpleBlockItem(mothLantern, models().getExistingFile(modLoc("block/moth_lantern")));

        var brazier = ModBlocks.EMBER_BRAZIER.get();
        getVariantBuilder(brazier).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc(
                        state.getValue(EmberBrazierBlock.GLOWING) ? "block/ember_brazier_glowing" : "block/ember_brazier")))
                .build());
        simpleBlockItem(brazier, models().getExistingFile(modLoc("block/ember_brazier")));

        gravewood();
        cube(ModBlocks.DAWN_LAMP);
        pylon(ModBlocks.YELLOW_RUNE_ANCHOR);
        pylon(ModBlocks.BLUE_RUNE_ANCHOR);
        pylon(ModBlocks.PINK_RUNE_ANCHOR);

        var bricks = blockTexture(ModBlocks.GLOAM_BRICKS.get());
        stairsBlock(ModBlocks.GLOAM_BRICK_STAIRS.get(), bricks);
        slabBlock(ModBlocks.GLOAM_BRICK_SLAB.get(), bricks, bricks);
        wallBlock(ModBlocks.GLOAM_BRICK_WALL.get(), bricks);

        simpleBlockItem(ModBlocks.GLOAM_BRICK_STAIRS.get(), models().getExistingFile(modLoc("block/gloam_brick_stairs")));
        simpleBlockItem(ModBlocks.GLOAM_BRICK_SLAB.get(), models().getExistingFile(modLoc("block/gloam_brick_slab")));
        itemModels().wallInventory("gloam_brick_wall", bricks);

        var lectern = models().getExistingFile(modLoc("block/chronicle_lectern"));
        horizontalBlock(ModBlocks.CHRONICLE_LECTERN.get(), lectern);
        simpleBlockItem(ModBlocks.CHRONICLE_LECTERN.get(), lectern);
        var bell = models().getExistingFile(modLoc("block/great_bell"));
        simpleBlockWithItem(ModBlocks.GREAT_BELL.get(), bell);
        var throne = models().getExistingFile(modLoc("block/regent_throne"));
        horizontalBlock(ModBlocks.REGENT_THRONE.get(), throne);
        simpleBlockItem(ModBlocks.REGENT_THRONE.get(), throne);

        var trophyParticle = models().getBuilder("regent_trophy").texture("particle", modLoc("block/gloam_bricks"));
        simpleBlock(ModBlocks.REGENT_TROPHY.get(), trophyParticle);
        simpleBlock(ModBlocks.REGENT_WALL_TROPHY.get(), trophyParticle);

        simpleBlock(ModBlocks.RUNE_BARRIER.get(), models().cubeAll("rune_barrier", modLoc("block/rune_barrier")).renderType("translucent"));
        simpleBlock(ModBlocks.DISSOLVED_FIELD.get(), models().getExistingFile(modLoc("block/dissolved_field")));

        var pedestal = models().getExistingFile(modLoc("block/pedestal_of_ascension"));
        var multipart = getMultipartBuilder(ModBlocks.PEDESTAL_OF_ASCENSION.get()).part().modelFile(pedestal).addModel().end();
        for (var slot : PedestalOfAscensionBlock.SLOTS) {
            String name = slot.getName();
            multipart.part().modelFile(models().getExistingFile(modLoc("block/pedestal_gem_" + name + "_on"))).addModel().condition(slot, true).end();
            multipart.part().modelFile(models().getExistingFile(modLoc("block/pedestal_gem_" + name + "_off"))).addModel().condition(slot, false).end();
        }
        simpleBlockItem(ModBlocks.PEDESTAL_OF_ASCENSION.get(), pedestal);

        var statueParticle = models().getBuilder("castle_statue_particle")
                .texture("particle", modLoc("block/castle_statue_stone"));
        for (DeferredBlock<CastleStatueBlock> statue : new DeferredBlock[]{
                ModBlocks.DAWN_GUARDIAN_STATUE, ModBlocks.STAG_KNIGHT_STATUE, ModBlocks.TWILIGHT_OWL_STATUE,
                ModBlocks.CHAINED_PILGRIM_STATUE, ModBlocks.FORGE_COLOSSUS_STATUE, ModBlocks.BELL_SERAPH_STATUE,
                ModBlocks.WALL_DAWN_SENTINEL_STATUE, ModBlocks.WALL_GARGOYLE_STATUE, ModBlocks.WALL_STAG_HERALD_STATUE}) {
            simpleBlock(statue.get(), statueParticle);
        }

        var bookshelfModel = models().cubeColumn("gloam_bookshelf", modLoc("block/gloam_bookshelf"), modLoc("block/gloam_bookshelf_top"));
        simpleBlockWithItem(ModBlocks.GLOAM_BOOKSHELF.get(), bookshelfModel);

        tapestry(ModBlocks.REGENT_TAPESTRY, "regent");
        tapestry(ModBlocks.ECLIPSE_TAPESTRY, "eclipse");
        tapestry(ModBlocks.CONSTELLATION_TAPESTRY, "constellation");
        tapestry(ModBlocks.DAWN_TAPESTRY, "dawn");

        simpleBlockWithItem(ModBlocks.GLOAM_CANDELABRA.get(), models().getExistingFile(modLoc("block/gloam_candelabra")));
        var sconce = models().getExistingFile(modLoc("block/gloam_sconce"));
        horizontalBlock(ModBlocks.GLOAM_SCONCE.get(), sconce);
        simpleBlockItem(ModBlocks.GLOAM_SCONCE.get(), sconce);

        simpleBlockWithItem(ModBlocks.CASTLE_URN.get(), models().getExistingFile(modLoc("block/castle_urn")));

        var cage = ModBlocks.SOUL_CAGE.get();
        getVariantBuilder(cage).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc(
                        state.getValue(SoulCageBlock.HANGING) ? "block/soul_cage_hanging" : "block/soul_cage")))
                .build());
        simpleBlockItem(cage, models().getExistingFile(modLoc("block/soul_cage")));

        var lattice = models().cubeAll("rune_lattice_glass", modLoc("block/rune_lattice_glass")).renderType("translucent");
        simpleBlockWithItem(ModBlocks.RUNE_LATTICE_GLASS.get(), lattice);

        var rack = models().getExistingFile(modLoc("block/castle_weapon_rack"));
        horizontalBlock(ModBlocks.CASTLE_WEAPON_RACK.get(), rack);
        simpleBlockItem(ModBlocks.CASTLE_WEAPON_RACK.get(), rack);

        var reliquary = ModBlocks.SEALED_RELIQUARY.get();
        getVariantBuilder(reliquary).forAllStates(state -> {
            String suffix = state.getValue(SealedReliquaryBlock.SEAL).getSerializedName();
            return ConfiguredModel.builder()
                    .modelFile(models().getExistingFile(modLoc("block/sealed_reliquary_" + suffix)))
                    .rotationY(yRot(state.getValue(SealedReliquaryBlock.FACING)))
                    .build();
        });
        simpleBlockItem(reliquary, models().getExistingFile(modLoc("block/sealed_reliquary_open")));

        var tSealBase = models().getExistingFile(modLoc("block/treasury_seal"));
        var tSealMp = getMultipartBuilder(ModBlocks.TREASURY_SEAL.get()).part().modelFile(tSealBase).addModel().end();
        for (int i = 0; i < 3; i++) {
            int required = i + 1;
            var onPart = tSealMp.part().modelFile(models().getExistingFile(modLoc("block/treasury_seal_gem_" + i + "_on"))).addModel();
            var offPart = tSealMp.part().modelFile(models().getExistingFile(modLoc("block/treasury_seal_gem_" + i + "_off"))).addModel();
            Integer[] onVals = new Integer[4 - required];
            for (int v = required; v <= 3; v++) onVals[v - required] = v;
            Integer[] offVals = new Integer[required];
            for (int v = 0; v < required; v++) offVals[v] = v;
            onPart.condition(TreasurySealBlock.SIGILS, onVals).end();
            offPart.condition(TreasurySealBlock.SIGILS, offVals).end();
        }
        simpleBlockItem(ModBlocks.TREASURY_SEAL.get(), tSealBase);

        standard(ModBlocks.DAWN_STANDARD, "dawn");
        standard(ModBlocks.DUSK_STANDARD, "dusk");
        standard(ModBlocks.ROSE_STANDARD, "rose");
        standard(ModBlocks.REGENT_STANDARD, "regent");
        var vitrine = models().getExistingFile(modLoc("block/display_case"));
        horizontalBlock(ModBlocks.DISPLAY_CASE.get(), vitrine);
        simpleBlockItem(ModBlocks.DISPLAY_CASE.get(), vitrine);
        pile(ModBlocks.TREASURE_PILE, "treasure_pile");
        pile(ModBlocks.CASTLE_RUBBLE, "castle_rubble");
        pile(ModBlocks.DEADROCK_RUBBLE, "deadrock_rubble");
        for (var decor : List.of(ModBlocks.BOOK_STACK, ModBlocks.SCROLL_PILE, ModBlocks.WRITING_SET,
                ModBlocks.ALCHEMY_SET, ModBlocks.BONE_PILE, ModBlocks.TELESCOPE, ModBlocks.GREAT_CHANDELIER)) {
            var m = models().getExistingFile(modLoc("block/" + decor.getId().getPath()));
            horizontalBlock(decor.get(), m);
            simpleBlockItem(decor.get(), m);
        }
        simpleBlockWithItem(ModBlocks.SUPPLY_CRATE.get(), models().cubeBottomTop("supply_crate",
                modLoc("block/supply_crate_side"), modLoc("block/supply_crate_top"), modLoc("block/supply_crate_top")));
        rug(ModBlocks.REGENT_RUG, "regent_rug");
        rug(ModBlocks.DUSK_RUG, "dusk_rug");
    }

    private void standard(DeferredBlock<CastleBannerBlock> block, String theme) {
        Map<CastleBannerBlock.Part, ModelFile> parts = new EnumMap<>(CastleBannerBlock.Part.class);
        for (var part : CastleBannerBlock.Part.values()) {
            String p = part.getSerializedName();
            parts.put(part, models().withExistingParent(theme + "_standard_" + p, modLoc("block/castle_standard_" + p))
                    .texture("cloth", modLoc("block/" + theme + "_standard_" + p))
                    .texture("rod", modLoc("block/castle_standard_rod")));
        }
        getVariantBuilder(block.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(parts.get(state.getValue(CastleBannerBlock.PART)))
                .rotationY(yRot(state.getValue(CastleBannerBlock.FACING)))
                .build());
    }

    private void pile(DeferredBlock<LayeredPileBlock> block, String name) {
        getVariantBuilder(block.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc("block/" + name + "_" + state.getValue(LayeredPileBlock.LAYERS))))
                .build());
        simpleBlockItem(block.get(), models().getExistingFile(modLoc("block/" + name + "_2")));
    }

    private void rug(DeferredBlock<CastleRugBlock> block, String name) {
        getVariantBuilder(block.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc("block/" + name + "_" + state.getValue(CastleRugBlock.PART).getSerializedName())))
                .rotationY(yRot(state.getValue(CastleRugBlock.FACING)))
                .build());
        simpleBlockItem(block.get(), models().getExistingFile(modLoc("block/" + name + "_corner")));
    }

    private void tapestry(DeferredBlock<CastleTapestryBlock> block, String theme) {
        var upper = models().withExistingParent(theme + "_tapestry_upper", modLoc("block/castle_tapestry_upper"))
                .texture("cloth", modLoc("block/" + theme + "_tapestry_upper"));
        var lower = models().withExistingParent(theme + "_tapestry_lower", modLoc("block/castle_tapestry_lower"))
                .texture("cloth", modLoc("block/" + theme + "_tapestry_lower"));
        getVariantBuilder(block.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(CastleTapestryBlock.HALF) == DoubleBlockHalf.UPPER ? upper : lower)
                .rotationY(yRot(state.getValue(CastleTapestryBlock.FACING)))
                .build());
    }

    private static int yRot(Direction dir) {
        return switch (dir) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
    }

    private void cube(DeferredBlock<? extends Block> block) {
        simpleBlockWithItem(block.get(), cubeAll(block.get()));
    }

    private void pylon(DeferredBlock<? extends Block> block) {
        var model = models().withExistingParent(block.getId().getPath(), modLoc("block/rune_pylon"))
                .texture("crystal", blockTexture(block.get()));
        simpleBlockWithItem(block.get(), model);
    }

    private void gravewood() {
        var gravestone = ModBlocks.GRAVESTONE.get();
        ModelFile plain = models().getExistingFile(modLoc("block/gravestone"));
        ModelFile rested = models().getExistingFile(modLoc("block/gravestone_rested"));
        getVariantBuilder(gravestone).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(GravestoneBlock.SOUL)
                        == GravestoneBlock.Soul.RESTED ? rested : plain)
                .rotationY(((int) state.getValue(GravestoneBlock.FACING).toYRot() + 180) % 360)
                .build());
        simpleBlockItem(gravestone, plain);

        ModelFile sac = models().getExistingFile(modLoc("block/spider_egg_sac"));
        simpleBlock(ModBlocks.SPIDER_EGG_SAC.get(), sac);
        simpleBlockItem(ModBlocks.SPIDER_EGG_SAC.get(), sac);

        simpleBlock(ModBlocks.GHOSTCAP.get(), models().cross("ghostcap", modLoc("block/ghostcap")).renderType("cutout"));
    }
}
