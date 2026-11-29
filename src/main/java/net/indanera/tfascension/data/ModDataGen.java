package net.indanera.tfascension.data;

import java.util.List;
import java.util.Set;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class ModDataGen {
    public static void gather(GatherDataEvent event) {
        var gen = event.getGenerator();
        var out = gen.getPackOutput();
        var files = event.getExistingFileHelper();
        var lookup = event.getLookupProvider();

        gen.addProvider(event.includeClient(), new ModBlockStates(out, files));
        gen.addProvider(event.includeClient(), new ModItemModels(out, files));
        gen.addProvider(event.includeClient(), new ModLang.English(out));
        gen.addProvider(event.includeClient(), new ModLang.Russian(out));

        gen.addProvider(event.includeServer(), new LootTableProvider(out, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(ModBlockLoot::new, LootContextParamSets.BLOCK),
                        new LootTableProvider.SubProviderEntry(ModEntityLoot::new, LootContextParamSets.ENTITY),
                        new LootTableProvider.SubProviderEntry(ModChestLoot::new, LootContextParamSets.CHEST)), lookup));
        gen.addProvider(event.includeServer(), new ModRecipes(out, lookup));
        var blockTags = gen.addProvider(event.includeServer(), new ModBlockTags(out, lookup, files));
        gen.addProvider(event.includeServer(), new ModItemTags(out, lookup, blockTags.contentsGetter(), files));
        gen.addProvider(event.includeServer(), new ModEntityTags(out, lookup, files));
    }

    private ModDataGen() {}
}
