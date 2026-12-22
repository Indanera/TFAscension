package net.indanera.tfascension.castle;

import net.indanera.tfascension.entity.BrambleStag;
import net.indanera.tfascension.entity.CarrionCrow;
import net.indanera.tfascension.entity.CinderNewt;
import net.indanera.tfascension.entity.GlacierOwl;
import net.indanera.tfascension.entity.LanternMoth;
import net.indanera.tfascension.entity.LostSoul;
import net.indanera.tfascension.entity.SporebackHedgehog;
import net.indanera.tfascension.mixin.SpawnPlacementsInvoker;
import net.indanera.tfascension.registry.ModEntities;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;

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
        SpawnPlacementsInvoker.tfascension$register(ModEntities.LANTERN_MOTH, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                LanternMoth::checkMothSpawnRules);
        SpawnPlacementsInvoker.tfascension$register(ModEntities.SPOREBACK_HEDGEHOG, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                SporebackHedgehog::checkHedgehogSpawnRules);
        SpawnPlacementsInvoker.tfascension$register(ModEntities.BRAMBLE_STAG, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BrambleStag::checkStagSpawnRules);
        SpawnPlacementsInvoker.tfascension$register(ModEntities.CINDER_NEWT, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                CinderNewt::checkNewtSpawnRules);
        SpawnPlacementsInvoker.tfascension$register(ModEntities.GLACIER_OWL, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                GlacierOwl::checkOwlSpawnRules);
        SpawnPlacementsInvoker.tfascension$register(ModEntities.CARRION_CROW, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                CarrionCrow::checkCrowSpawnRules);
        SpawnPlacementsInvoker.tfascension$register(ModEntities.LOST_SOUL, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                LostSoul::checkSoulSpawnRules);
        SpawnPlacementsInvoker.tfascension$register(ModEntities.SCARECROW, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules);
    }

    public static int seaLevel(LevelAccessor level) {
        if (level instanceof ServerLevelAccessor server) {
            return server.getLevel().getChunkSource().getGenerator().getSeaLevel();
        }
        return level.getSeaLevel();
    }

    private SpawnRules() {}
}
