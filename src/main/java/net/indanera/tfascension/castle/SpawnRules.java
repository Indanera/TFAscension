package net.indanera.tfascension.castle;

import net.indanera.tfascension.entity.BrambleStag;
import net.indanera.tfascension.entity.CarrionCrow;
import net.indanera.tfascension.entity.CinderNewt;
import net.indanera.tfascension.entity.SporebackHedgehog;
import net.indanera.tfascension.entity.GlacierOwl;
import net.indanera.tfascension.entity.LanternMoth;
import net.indanera.tfascension.entity.LostSoul;
import net.indanera.tfascension.registry.ModEntities;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

public final class SpawnRules {

    public static void register(RegisterSpawnPlacementsEvent event) {
        var op = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        event.register(ModEntities.RUNE_SENTINEL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules, op);
        event.register(ModEntities.FIELDWEAVER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules, op);
        event.register(ModEntities.HOLLOW_COURTIER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules, op);
        event.register(ModEntities.GLOAM_WISP.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL, op);
        event.register(ModEntities.LANTERN_MOTH.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                LanternMoth::checkMothSpawnRules, op);
        event.register(ModEntities.SPOREBACK_HEDGEHOG.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                SporebackHedgehog::checkHedgehogSpawnRules, op);
        event.register(ModEntities.BRAMBLE_STAG.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BrambleStag::checkStagSpawnRules, op);
        event.register(ModEntities.CINDER_NEWT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                CinderNewt::checkNewtSpawnRules, op);
        event.register(ModEntities.GLACIER_OWL.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                GlacierOwl::checkOwlSpawnRules, op);
        event.register(ModEntities.CARRION_CROW.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                CarrionCrow::checkCrowSpawnRules, op);
        event.register(ModEntities.LOST_SOUL.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                LostSoul::checkSoulSpawnRules, op);
        event.register(ModEntities.SCARECROW.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, op);
    }

    public static int seaLevel(LevelAccessor level) {
        if (level instanceof ServerLevelAccessor server) {
            return server.getLevel().getChunkSource().getGenerator().getSeaLevel();
        }
        return level.getSeaLevel();
    }

    private SpawnRules() {}
}
