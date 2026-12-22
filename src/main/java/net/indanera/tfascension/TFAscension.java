package net.indanera.tfascension;

import com.mojang.logging.LogUtils;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.indanera.tfascension.castle.CastleReportCommand;
import net.indanera.tfascension.castle.DungeonDumpCommand;
import net.indanera.tfascension.castle.SpawnRules;
import net.indanera.tfascension.item.GearEffects;
import net.indanera.tfascension.item.GraveLanternItem;
import net.indanera.tfascension.registry.ModArmorMaterials;
import net.indanera.tfascension.registry.ModBlockEntities;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModCreativeTabs;
import net.indanera.tfascension.registry.ModDataComponents;
import net.indanera.tfascension.registry.ModEffects;
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModItems;
import net.indanera.tfascension.registry.ModSounds;
import net.indanera.tfascension.world.ModWorldgen;
import net.indanera.tfascension.world.WildFaunaSpawner;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

public final class TFAscension implements ModInitializer {
    public static final String MOD_ID = "tfascension";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        NeoForgeConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.COMMON, Config.SPEC);
        FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(mod -> ResourceManagerHelper.registerBuiltinResourcePack(
                ResourceLocation.fromNamespaceAndPath("twilightforest_ascension", "overrides"), mod,
                ResourcePackActivationType.ALWAYS_ENABLED));
        ModArmorMaterials.register();
        ModDataComponents.register();
        ModBlocks.register();
        ModEntities.registerAttributes();
        ModItems.register();
        ModSounds.register();
        ModEffects.register();
        ModBlockEntities.register();
        ModCreativeTabs.register();
        SpawnRules.register();
        ModWorldgen.register();
        ServerTickEvents.END_WORLD_TICK.register(WildFaunaSpawner::tick);
        ServerTickEvents.END_WORLD_TICK.register(GraveLanternItem::tickBeacons);
        GearEffects.register();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            CastleReportCommand.register(dispatcher);
            DungeonDumpCommand.register(dispatcher);
        });
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
