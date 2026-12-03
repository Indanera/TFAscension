package net.indanera.tfascension.registry;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.EchoBellBlockEntity;
import net.indanera.tfascension.block.GreatBellBlockEntity;
import net.indanera.tfascension.block.RegentThroneBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {

    public static final BlockEntityType<GreatBellBlockEntity> GREAT_BELL = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, TFAscension.id("great_bell"),
            FabricBlockEntityTypeBuilder.create(GreatBellBlockEntity::new, ModBlocks.GREAT_BELL).build());

    public static final BlockEntityType<EchoBellBlockEntity> ECHO_BELL = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, TFAscension.id("echo_bell"),
            FabricBlockEntityTypeBuilder.create(EchoBellBlockEntity::new, ModBlocks.ECHO_BELL).build());

    public static final BlockEntityType<RegentThroneBlockEntity> REGENT_THRONE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, TFAscension.id("regent_throne"),
            FabricBlockEntityTypeBuilder.create(RegentThroneBlockEntity::new,
                    ModBlocks.REGENT_THRONE).build());

    public static void register() {}

    private ModBlockEntities() {}
}
