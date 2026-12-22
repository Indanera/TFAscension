package net.indanera.tfascension.registry;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.CastleStatueBlockEntity;
import net.indanera.tfascension.block.CastleWeaponRackBlockEntity;
import net.indanera.tfascension.block.DisplayCaseBlockEntity;
import net.indanera.tfascension.block.EchoBellBlockEntity;
import net.indanera.tfascension.block.GreatBellBlockEntity;
import net.indanera.tfascension.block.RegentThroneBlockEntity;
import net.indanera.tfascension.block.RegentTrophyBlockEntity;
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
                    FabricBlockEntityTypeBuilder.create(RegentThroneBlockEntity::new, ModBlocks.REGENT_THRONE).build());

    public static final BlockEntityType<RegentTrophyBlockEntity> REGENT_TROPHY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, TFAscension.id("regent_trophy"),
                    FabricBlockEntityTypeBuilder.create(RegentTrophyBlockEntity::new,
                    ModBlocks.REGENT_TROPHY, ModBlocks.REGENT_WALL_TROPHY).build());

    public static final BlockEntityType<CastleStatueBlockEntity> CASTLE_STATUE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, TFAscension.id("castle_statue"),
                    FabricBlockEntityTypeBuilder.create(CastleStatueBlockEntity::new,
                    ModBlocks.DAWN_GUARDIAN_STATUE, ModBlocks.STAG_KNIGHT_STATUE,
                    ModBlocks.TWILIGHT_OWL_STATUE, ModBlocks.CHAINED_PILGRIM_STATUE,
                    ModBlocks.FORGE_COLOSSUS_STATUE, ModBlocks.BELL_SERAPH_STATUE,
                    ModBlocks.WALL_DAWN_SENTINEL_STATUE, ModBlocks.WALL_GARGOYLE_STATUE,
                    ModBlocks.WALL_STAG_HERALD_STATUE).build());

    public static final BlockEntityType<DisplayCaseBlockEntity> DISPLAY_CASE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, TFAscension.id("display_case"),
                    FabricBlockEntityTypeBuilder.create(DisplayCaseBlockEntity::new,
                    ModBlocks.DISPLAY_CASE).build());

    public static final BlockEntityType<CastleWeaponRackBlockEntity> CASTLE_WEAPON_RACK =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, TFAscension.id("castle_weapon_rack"),
                    FabricBlockEntityTypeBuilder.create(CastleWeaponRackBlockEntity::new,
                    ModBlocks.CASTLE_WEAPON_RACK).build());

    public static void register() {}

    private ModBlockEntities() {}
}
