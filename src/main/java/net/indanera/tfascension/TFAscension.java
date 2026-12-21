package net.indanera.tfascension;

import com.mojang.logging.LogUtils;
import net.indanera.tfascension.castle.CastleReportCommand;
import net.indanera.tfascension.castle.DungeonDumpCommand;
import net.indanera.tfascension.castle.SpawnRules;
import net.indanera.tfascension.data.ModDataGen;
import net.indanera.tfascension.entity.DawnBlessing;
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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(TFAscension.MOD_ID)
public final class TFAscension {
    public static final String MOD_ID = "tfascension";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TFAscension(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        ModArmorMaterials.MATERIALS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModDataComponents.COMPONENTS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModWorldgen.register(modBus);
        NeoForge.EVENT_BUS.addListener(DawnBlessing::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(WildFaunaSpawner::tick);
        NeoForge.EVENT_BUS.addListener(WildFaunaSpawner::despawn);
        NeoForge.EVENT_BUS.addListener(GraveLanternItem::tickBeacons);
        GearEffects.register();
        NeoForge.EVENT_BUS.addListener(CastleReportCommand::register);
        NeoForge.EVENT_BUS.addListener(DungeonDumpCommand::register);
        modBus.addListener(ModEntities::attributes);
        modBus.addListener(SpawnRules::register);
        ModCreativeTabs.TABS.register(modBus);
        modBus.addListener(ModDataGen::gather);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
