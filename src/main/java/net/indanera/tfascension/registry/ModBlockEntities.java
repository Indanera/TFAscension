package net.indanera.tfascension.registry;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.CastleStatueBlockEntity;
import net.indanera.tfascension.block.CastleWeaponRackBlockEntity;
import net.indanera.tfascension.block.DisplayCaseBlockEntity;
import net.indanera.tfascension.block.EchoBellBlockEntity;
import net.indanera.tfascension.block.GreatBellBlockEntity;
import net.indanera.tfascension.block.RegentThroneBlockEntity;
import net.indanera.tfascension.block.RegentTrophyBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TFAscension.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GreatBellBlockEntity>> GREAT_BELL = BLOCK_ENTITIES.register("great_bell",
            () -> new BlockEntityType<>(GreatBellBlockEntity::new, ModBlocks.GREAT_BELL.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EchoBellBlockEntity>> ECHO_BELL = BLOCK_ENTITIES.register("echo_bell",
            () -> new BlockEntityType<>(EchoBellBlockEntity::new, ModBlocks.ECHO_BELL.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RegentThroneBlockEntity>> REGENT_THRONE =
            BLOCK_ENTITIES.register("regent_throne", () -> new BlockEntityType<>(RegentThroneBlockEntity::new, ModBlocks.REGENT_THRONE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RegentTrophyBlockEntity>> REGENT_TROPHY =
            BLOCK_ENTITIES.register("regent_trophy", () -> new BlockEntityType<>(RegentTrophyBlockEntity::new,
                    ModBlocks.REGENT_TROPHY.get(), ModBlocks.REGENT_WALL_TROPHY.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastleStatueBlockEntity>> CASTLE_STATUE =
            BLOCK_ENTITIES.register("castle_statue", () -> new BlockEntityType<>(CastleStatueBlockEntity::new,
                    ModBlocks.DAWN_GUARDIAN_STATUE.get(), ModBlocks.STAG_KNIGHT_STATUE.get(),
                    ModBlocks.TWILIGHT_OWL_STATUE.get(), ModBlocks.CHAINED_PILGRIM_STATUE.get(),
                    ModBlocks.FORGE_COLOSSUS_STATUE.get(), ModBlocks.BELL_SERAPH_STATUE.get(),
                    ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), ModBlocks.WALL_GARGOYLE_STATUE.get(),
                    ModBlocks.WALL_STAG_HERALD_STATUE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DisplayCaseBlockEntity>> DISPLAY_CASE =
            BLOCK_ENTITIES.register("display_case", () -> new BlockEntityType<>(DisplayCaseBlockEntity::new,
                    ModBlocks.DISPLAY_CASE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastleWeaponRackBlockEntity>> CASTLE_WEAPON_RACK =
            BLOCK_ENTITIES.register("castle_weapon_rack", () -> new BlockEntityType<>(CastleWeaponRackBlockEntity::new,
                    ModBlocks.CASTLE_WEAPON_RACK.get()));

    private ModBlockEntities() {}
}
