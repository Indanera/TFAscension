package net.indanera.tfascension.castle;

import net.indanera.tfascension.registry.ModEntities;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.indanera.tfascension.mixin.SpawnPlacementsInvoker;

public final class SpawnRules {

    public static void register() {
        SpawnPlacementsInvoker.tfascension$register(ModEntities.RUNE_SENTINEL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules);
        SpawnPlacementsInvoker.tfascension$register(ModEntities.FIELDWEAVER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules);
        SpawnPlacementsInvoker.tfascension$register(ModEntities.HOLLOW_COURTIER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules);
        SpawnPlacementsInvoker.tfascension$register(ModEntities.GLOAM_WISP, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL);
    }

    private SpawnRules() {}
}
