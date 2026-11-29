package net.indanera.tfascension.registry;

import net.indanera.tfascension.TFAscension;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TFAscension.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.tfascension"))
            .icon(() -> ModItems.REGENT_TALISMAN.get().getDefaultInstance())
            .displayItems((params, out) -> ModItems.ITEMS.getEntries().forEach(item -> out.accept(item.get())))
            .build());

    private ModCreativeTabs() {}
}
