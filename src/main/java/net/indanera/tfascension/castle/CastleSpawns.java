package net.indanera.tfascension.castle;

import net.indanera.tfascension.registry.ModEntities;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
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
                    "0", List.of(
                            spawn(ModEntities.RUNE_SENTINEL.get(), 10, 1, 2),
                            spawn(ModEntities.GLOAM_WISP.get(), 8, 1, 3),
                            spawn(ModEntities.FIELDWEAVER.get(), 3, 1, 1)),
                    "1", List.of(
                            spawn(ModEntities.RUNE_SENTINEL.get(), 10, 1, 3),
                            spawn(ModEntities.FIELDWEAVER.get(), 6, 1, 1),
                            spawn(ModEntities.GLOAM_WISP.get(), 3, 1, 2)),
                    "2", List.of(
                            spawn(ModEntities.GLOOM_CRAWLER.get(), 10, 1, 2),
                            spawn(ModEntities.SHACKLED_WRAITH.get(), 8, 1, 2),
                            spawn(ModEntities.CHAIN_WARDEN.get(), 5, 1, 1)),
                    "3", List.of(
                            spawn(ModEntities.HOLLOW_COURTIER.get(), 6, 1, 1))
            ), List.of(), List.of());
        }
        return config;
    }

    public static ItemStack hintBook() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
                Filterable.passThrough("tfascension.book.castle"), "twilightforest.book.author", 3,
                List.of(Filterable.passThrough(Component.translatable("tfascension.book.castle.1")),
                        Filterable.passThrough(Component.translatable("tfascension.book.castle.2"))),
                true));
        book.set(TFDataComponents.TRANSLATABLE_BOOK, Unit.INSTANCE);
        return book;
    }

    private static SpawnerData spawn(EntityType<?> type, int weight, int min, int max) {
        return new SpawnerData(type, weight, min, max);
    }
}
