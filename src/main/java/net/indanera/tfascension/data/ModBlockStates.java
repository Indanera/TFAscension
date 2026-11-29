package net.indanera.tfascension.data;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.EmberBrazierBlock;
import net.indanera.tfascension.block.MothLanternBlock;
import net.indanera.tfascension.block.PedestalOfAscensionBlock;
import net.indanera.tfascension.block.SentryFloorboardBlock;
import net.indanera.tfascension.block.StarAtlasBlock;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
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
        var trophy = models().getExistingFile(modLoc("block/regent_trophy"));
        horizontalBlock(ModBlocks.REGENT_TROPHY.get(), trophy);
        simpleBlockItem(ModBlocks.REGENT_TROPHY.get(), trophy);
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
    }

    private void cube(DeferredBlock<? extends Block> block) {
        simpleBlockWithItem(block.get(), cubeAll(block.get()));
    }

    private void pylon(DeferredBlock<? extends Block> block) {
        var model = models().withExistingParent(block.getId().getPath(), modLoc("block/rune_pylon"))
                .texture("crystal", blockTexture(block.get()));
        simpleBlockWithItem(block.get(), model);
    }
}
