package net.indanera.tfascension.data;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

final class ModItemModels extends ItemModelProvider {
    ModItemModels(PackOutput out, ExistingFileHelper files) {
        super(out, TFAscension.MOD_ID, files);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.GLOAMSTEEL_FRAGMENT.get());
        basicItem(ModItems.GLOAMSTEEL_INGOT.get());
        basicItem(ModItems.BELL_BRONZE_INGOT.get());
        basicItem(ModItems.YELLOW_RUNE_SHARD.get());
        basicItem(ModItems.BLUE_RUNE_SHARD.get());
        basicItem(ModItems.PINK_RUNE_SHARD.get());
        basicItem(ModItems.CHRONICLE_PAGE.get());
        basicItem(ModItems.REGENT_TALISMAN.get());
        basicItem(ModItems.HOT_BILLET.get());
        basicItem(ModItems.WARDEN_KEY.get());
        basicItem(ModItems.TOWER_SIGIL.get());
        basicItem(ModItems.SOUL_SPARK.get());
        basicItem(ModItems.DAWN_DEW_VIAL.get());
        basicItem(ModItems.GLIMMER_NECTAR.get());
        basicItem(ModItems.TWILIGHT_MOREL.get());
        basicItem(ModItems.ROASTED_MOREL.get());
        basicItem(ModItems.FOREST_DEW_STEW.get());
        basicItem(ModItems.HONEYED_MOREL_TART.get());
        basicItem(ModItems.THORNBERRY.get());
        basicItem(ModItems.CINDER_PEPPER.get());
        basicItem(ModItems.FROSTBERRY.get());
        basicItem(ModItems.TWILIGHT_FEAST_SKEWER.get());

        withExistingParent("sexton_spade", mcLoc("item/handheld")).texture("layer0", modLoc("item/sexton_spade"));
        getBuilder("grave_lantern")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("builtin/entity")))
                .guiLight(BlockModel.GuiLight.FRONT);
        withExistingParent("ghostcap", mcLoc("item/generated")).texture("layer0", modLoc("block/ghostcap"));

        for (String theme : new String[]{"dawn", "dusk", "rose", "regent"}) {
            withExistingParent(theme + "_standard", mcLoc("item/generated")).texture("layer0", modLoc("block/" + theme + "_standard_middle"));
        }

        for (DeferredBlock<?> tap : new DeferredBlock<?>[]{
                ModBlocks.REGENT_TAPESTRY, ModBlocks.ECLIPSE_TAPESTRY,
                ModBlocks.CONSTELLATION_TAPESTRY, ModBlocks.DAWN_TAPESTRY}) {
            basicItem(tap.asItem());
        }

        getBuilder("regent_trophy")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("builtin/entity")))
                .guiLight(BlockModel.GuiLight.FRONT);
        for (DeferredBlock<?> statue : new DeferredBlock<?>[]{
                ModBlocks.DAWN_GUARDIAN_STATUE, ModBlocks.STAG_KNIGHT_STATUE, ModBlocks.TWILIGHT_OWL_STATUE,
                ModBlocks.CHAINED_PILGRIM_STATUE, ModBlocks.FORGE_COLOSSUS_STATUE, ModBlocks.BELL_SERAPH_STATUE,
                ModBlocks.WALL_DAWN_SENTINEL_STATUE, ModBlocks.WALL_GARGOYLE_STATUE, ModBlocks.WALL_STAG_HERALD_STATUE}) {
            getBuilder(statue.getId().getPath())
                    .parent(new ModelFile.UncheckedModelFile(mcLoc("builtin/entity")))
                    .guiLight(BlockModel.GuiLight.FRONT);
        }

        for (var item : new DeferredItem<?>[]{ModItems.DAWN_HELMET, ModItems.DAWN_CHESTPLATE,
                ModItems.DAWN_LEGGINGS, ModItems.DAWN_BOOTS, ModItems.REGENT_CROWN, ModItems.REGENT_KEY, ModItems.DAWN_UPGRADE_TEMPLATE}) {
            basicItem(item.get());
        }
        for (var item : new DeferredItem<?>[]{ModItems.REGENT_SCEPTER, ModItems.ECLIPSE_BLADE, ModItems.BELL_HAMMER}) {
            String name = item.getId().getPath();
            withExistingParent(name, mcLoc("item/handheld")).texture("layer0", modLoc("item/" + name));
        }
        for (var egg : new DeferredItem<?>[]{ModItems.RUNE_SENTINEL_SPAWN_EGG, ModItems.FIELDWEAVER_SPAWN_EGG,
                ModItems.GLOAM_WISP_SPAWN_EGG, ModItems.HOLLOW_COURTIER_SPAWN_EGG,
                ModItems.CHAIN_WARDEN_SPAWN_EGG, ModItems.GLOOM_CRAWLER_SPAWN_EGG, ModItems.SHACKLED_WRAITH_SPAWN_EGG,
                ModItems.BELLWARDEN_SPAWN_EGG, ModItems.GLOAMSMITH_SPAWN_EGG, ModItems.TWILIGHT_REGENT_SPAWN_EGG,
                ModItems.LANTERN_MOTH_SPAWN_EGG, ModItems.SPOREBACK_HEDGEHOG_SPAWN_EGG,
                ModItems.BRAMBLE_STAG_SPAWN_EGG, ModItems.CINDER_NEWT_SPAWN_EGG, ModItems.GLACIER_OWL_SPAWN_EGG,
                ModItems.CARRION_CROW_SPAWN_EGG, ModItems.LOST_SOUL_SPAWN_EGG, ModItems.SCARECROW_SPAWN_EGG, ModItems.SEXTON_SPAWN_EGG}) {
            withExistingParent(egg.getId().getPath(), mcLoc("item/template_spawn_egg"));
        }
    }
}
