package net.indanera.tfascension.data;

import java.util.List;
import java.util.Set;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class ModDataGen {
    public static void gather(GatherDataEvent.Client event) {
        event.createProvider(ModLang.English::new);
        event.createProvider(ModLang.Russian::new);
        event.createProvider((out, lookup) -> new LootTableProvider(out, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(ModBlockLoot::new, LootContextParamSets.BLOCK),
                        new LootTableProvider.SubProviderEntry(ModEntityLoot::new, LootContextParamSets.ENTITY),
                        new LootTableProvider.SubProviderEntry(ModChestLoot::new, LootContextParamSets.CHEST)), lookup));
        event.createProvider(ModRecipes.Runner::new);
        event.createProvider(ModBlockTags::new);
        event.createProvider(ModItemTags::new);
        event.createProvider(ModEntityTags::new);
    }

    private ModDataGen() {}
}
