package net.indanera.tfascension.registry;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.EchoBellBlockEntity;
import net.indanera.tfascension.block.GreatBellBlockEntity;
import net.indanera.tfascension.block.RegentThroneBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TFAscension.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GreatBellBlockEntity>> GREAT_BELL = BLOCK_ENTITIES.register("great_bell",
            () -> BlockEntityType.Builder.of(GreatBellBlockEntity::new, ModBlocks.GREAT_BELL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EchoBellBlockEntity>> ECHO_BELL = BLOCK_ENTITIES.register("echo_bell",
            () -> BlockEntityType.Builder.of(EchoBellBlockEntity::new, ModBlocks.ECHO_BELL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RegentThroneBlockEntity>> REGENT_THRONE =
            BLOCK_ENTITIES.register("regent_throne", () -> BlockEntityType.Builder.of(RegentThroneBlockEntity::new,
                    ModBlocks.REGENT_THRONE.get()).build(null));

    private ModBlockEntities() {}
}
