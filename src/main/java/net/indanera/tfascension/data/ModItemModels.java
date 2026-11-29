package net.indanera.tfascension.data;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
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
        for (var item : new DeferredItem<?>[]{ModItems.DAWN_HELMET, ModItems.DAWN_CHESTPLATE,
                ModItems.DAWN_LEGGINGS, ModItems.DAWN_BOOTS, ModItems.REGENT_CROWN, ModItems.REGENT_KEY, ModItems.DAWN_UPGRADE_TEMPLATE}) {
            basicItem(item.get());
        }
        for (var item : new DeferredItem<?>[]{ModItems.REGENT_SCEPTER, ModItems.ECLIPSE_BLADE, ModItems.BELL_HAMMER}) {
            String name = item.getId().getPath();
            withExistingParent(name, mcLoc("item/handheld")).texture("layer0", modLoc("item/" + name));
        }
        for (var egg : new DeferredItem<?>[]{ModItems.RUNE_SENTINEL_SPAWN_EGG, ModItems.FIELDWEAVER_SPAWN_EGG,
                ModItems.GLOAM_WISP_SPAWN_EGG, ModItems.HOLLOW_COURTIER_SPAWN_EGG, ModItems.BELLWARDEN_SPAWN_EGG, ModItems.GLOAMSMITH_SPAWN_EGG, ModItems.TWILIGHT_REGENT_SPAWN_EGG}) {
            withExistingParent(egg.getId().getPath(), mcLoc("item/template_spawn_egg"));
        }
    }
}
