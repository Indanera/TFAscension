package net.indanera.tfascension.castle;

import net.indanera.tfascension.registry.ModEntities;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.Unit;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import twilightforest.init.TFDataComponents;
import twilightforest.world.components.structures.util.ControlledSpawns.ControlledSpawningConfig;

import java.util.List;
import java.util.Map;

public final class CastleSpawns {
    private static ControlledSpawningConfig config;

    private CastleSpawns() {}

    public static ControlledSpawningConfig config() {
        if (config == null) {
            config = ControlledSpawningConfig.create(Map.of(
                    "0", WeightedList.<SpawnerData>builder()
                            .add(spawn(ModEntities.RUNE_SENTINEL.get(), 1, 2), 10)
                            .add(spawn(ModEntities.GLOAM_WISP.get(), 1, 3), 8)
                            .add(spawn(ModEntities.FIELDWEAVER.get(), 1, 1), 3).build(),
                    "1", WeightedList.<SpawnerData>builder()
                            .add(spawn(ModEntities.RUNE_SENTINEL.get(), 1, 3), 10)
                            .add(spawn(ModEntities.FIELDWEAVER.get(), 1, 1), 6)
                            .add(spawn(ModEntities.GLOAM_WISP.get(), 1, 2), 3).build(),
                    "2", WeightedList.<SpawnerData>builder()
                            .add(spawn(ModEntities.GLOOM_CRAWLER.get(), 1, 2), 10)
                            .add(spawn(ModEntities.SHACKLED_WRAITH.get(), 1, 2), 8)
                            .add(spawn(ModEntities.CHAIN_WARDEN.get(), 1, 1), 5).build(),
                    "3", WeightedList.<SpawnerData>builder()
                            .add(spawn(ModEntities.HOLLOW_COURTIER.get(), 1, 1), 6).build()
            ), WeightedList.of(), WeightedList.of());
        }
        return config;
    }

    public static ItemStackTemplate hintBook() {
        return new ItemStackTemplate(Items.WRITTEN_BOOK, DataComponentPatch.builder()
                .set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
                        Filterable.passThrough("tfascension.book.castle"), "twilightforest.book.author", 3,
                        List.of(Filterable.passThrough(Component.translatable("tfascension.book.castle.1")),
                                Filterable.passThrough(Component.translatable("tfascension.book.castle.2"))),
                        true))
                .set(TFDataComponents.TRANSLATABLE_BOOK.value(), Unit.INSTANCE)
                .build());
    }

    private static SpawnerData spawn(EntityType<?> type, int min, int max) {
        return new SpawnerData(type, min, max);
    }
}
