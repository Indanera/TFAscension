package net.indanera.tfascension.registry;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.indanera.tfascension.TFAscension;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;

public final class ModCreativeTabs {

    public static final CreativeModeTab MAIN = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TFAscension.id("main"), FabricItemGroup.builder()
            .title(Component.translatable("itemGroup.tfascension"))
            .icon(() -> ModItems.REGENT_TALISMAN.getDefaultInstance())
            .displayItems((params, out) -> ModItems.entries().forEach(out::accept))
            .build());

    public static void register() {}

    private ModCreativeTabs() {}
}
