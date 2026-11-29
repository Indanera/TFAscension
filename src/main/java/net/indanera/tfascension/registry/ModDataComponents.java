package net.indanera.tfascension.registry;

import com.mojang.serialization.Codec;
import net.indanera.tfascension.TFAscension;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, TFAscension.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CHRONICLE_PAGE =
            COMPONENTS.registerComponentType("chronicle_page", b -> b.persistent(Codec.intRange(1, 7)).networkSynchronized(ByteBufCodecs.VAR_INT));

    private ModDataComponents() {}
}
