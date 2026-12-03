package net.indanera.tfascension.registry;

import com.mojang.serialization.Codec;
import net.indanera.tfascension.TFAscension;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;

public final class ModDataComponents {

    public static final DataComponentType<Integer> CHRONICLE_PAGE =
            Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, TFAscension.id("chronicle_page"),
                    DataComponentType.<Integer>builder().persistent(Codec.intRange(1, 7))
                            .networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static void register() {}

    private ModDataComponents() {}
}
