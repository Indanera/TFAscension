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
            () -> BlockEntityType.Builder.of(GreatBellBlockEntity::new, ModBlocks.GREAT_BELL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EchoBellBlockEntity>> ECHO_BELL = BLOCK_ENTITIES.register("echo_bell",
            () -> BlockEntityType.Builder.of(EchoBellBlockEntity::new, ModBlocks.ECHO_BELL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RegentThroneBlockEntity>> REGENT_THRONE =
            BLOCK_ENTITIES.register("regent_throne", () -> BlockEntityType.Builder.of(RegentThroneBlockEntity::new,
                    ModBlocks.REGENT_THRONE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RegentTrophyBlockEntity>> REGENT_TROPHY =
            BLOCK_ENTITIES.register("regent_trophy", () -> BlockEntityType.Builder.of(RegentTrophyBlockEntity::new,
                    ModBlocks.REGENT_TROPHY.get(), ModBlocks.REGENT_WALL_TROPHY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastleStatueBlockEntity>> CASTLE_STATUE =
            BLOCK_ENTITIES.register("castle_statue", () -> BlockEntityType.Builder.of(CastleStatueBlockEntity::new,
                    ModBlocks.DAWN_GUARDIAN_STATUE.get(), ModBlocks.STAG_KNIGHT_STATUE.get(),
                    ModBlocks.TWILIGHT_OWL_STATUE.get(), ModBlocks.CHAINED_PILGRIM_STATUE.get(),
                    ModBlocks.FORGE_COLOSSUS_STATUE.get(), ModBlocks.BELL_SERAPH_STATUE.get(),
                    ModBlocks.WALL_DAWN_SENTINEL_STATUE.get(), ModBlocks.WALL_GARGOYLE_STATUE.get(),
                    ModBlocks.WALL_STAG_HERALD_STATUE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DisplayCaseBlockEntity>> DISPLAY_CASE =
            BLOCK_ENTITIES.register("display_case", () -> BlockEntityType.Builder.of(DisplayCaseBlockEntity::new,
                    ModBlocks.DISPLAY_CASE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastleWeaponRackBlockEntity>> CASTLE_WEAPON_RACK =
            BLOCK_ENTITIES.register("castle_weapon_rack", () -> BlockEntityType.Builder.of(CastleWeaponRackBlockEntity::new,
                    ModBlocks.CASTLE_WEAPON_RACK.get()).build(null));

    private ModBlockEntities() {}
}
