package net.indanera.tfascension.world;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.indanera.tfascension.block.GravestoneBlock;
import net.indanera.tfascension.registry.ModEntities;
import net.minecraft.util.random.Weighted;
import net.minecraft.core.BlockPos;
import net.minecraft.util.random.Weighted;
import net.minecraft.core.Holder;
import net.minecraft.util.random.Weighted;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.Weighted;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.Mth;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.Mob;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.level.LightLayer;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.MobDespawnEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class WildFaunaSpawner {
    public static final String WILD_TAG = "tfascension:wild";

    private static final int INTERVAL = 80;
    private static final double COUNT_RADIUS = 48;
    private static final int MIN_DIST = 18, MAX_DIST = 40;
    private static final int GRAVE_SCAN = 36;
    private static final int DESPAWN_FAR = 128, DESPAWN_NEAR = 48;

    private enum Placement {
        CANOPY,
        GROUND,
        LOW_AIR,
        GRAVE
    }

    private record Kind(Supplier<? extends EntityType<? extends Mob>> type, int maxNearby, float chance, Placement placement) {}

    private static final List<Kind> KINDS = List.of(
            new Kind(ModEntities.CARRION_CROW, 7, .55f, Placement.CANOPY),
            new Kind(ModEntities.LOST_SOUL, 3, .45f, Placement.GRAVE),
            new Kind(ModEntities.LANTERN_MOTH, 5, .35f, Placement.LOW_AIR),
            new Kind(ModEntities.SPOREBACK_HEDGEHOG, 3, .28f, Placement.GROUND),
            new Kind(ModEntities.BRAMBLE_STAG, 3, .3f, Placement.GROUND),
            new Kind(ModEntities.CINDER_NEWT, 4, .35f, Placement.GROUND),
            new Kind(ModEntities.GLACIER_OWL, 3, .3f, Placement.CANOPY));

    @Nullable
    private static Map<EntityType<?>, Kind> byType;

    private static Map<EntityType<?>, Kind> kinds() {
        if (byType == null) {
            Map<EntityType<?>, Kind> map = new IdentityHashMap<>();
            for (Kind kind : KINDS) {
                map.put(kind.type().get(), kind);
            }
            byType = map;
        }
        return byType;
    }

    public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || (level.getGameTime() + 23) % INTERVAL != 0
                || !level.getGameRules().get(GameRules.SPAWN_MOBS)) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) {
                continue;
            }
            Holder<Biome> biome = level.getBiome(player.blockPosition());
            for (MobCategory category : new MobCategory[]{MobCategory.CREATURE, MobCategory.AMBIENT}) {
                for (MobSpawnSettings.SpawnerData data : biome.value().getMobSettings().getMobs(category).unwrap().stream().map(Weighted::value).toList()) {
                    Kind kind = kinds().get(data.type());
                    if (kind != null && level.getRandom().nextFloat() < kind.chance()) {
                        topUp(level, player, kind, data);
                    }
                }
            }
        }
    }

    private static void topUp(ServerLevel level, ServerPlayer player, Kind kind, MobSpawnSettings.SpawnerData data) {
        EntityType<? extends Mob> type = kind.type().get();
        AABB area = player.getBoundingBox().inflate(COUNT_RADIUS, 32, COUNT_RADIUS);
        int nearby = level.getEntities(type, area, e -> true).size();
        if (nearby >= kind.maxNearby()) {
            return;
        }
        RandomSource random = level.getRandom();
        BlockPos center = null;
        if (kind.placement() == Placement.GRAVE) {
            center = awaitingGrave(level, player.blockPosition(), random);
        }
        if (center == null) {
            center = ringPos(player.blockPosition(), random);
        }
        if (!level.isLoaded(center) || !lists(level, center, data.type())) {
            return;
        }
        int group = Math.min(kind.maxNearby() - nearby, data.minCount() + random.nextInt(Math.max(1, data.maxCount() - data.minCount() + 1)));
        for (int i = 0; i < group; i++) {
            BlockPos at = place(level, kind.placement(), center.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2), random);
            if (at.distSqr(player.blockPosition()) >= 12 * 12) {
                spawn(level, type, at);
            }
        }
    }

    private static boolean lists(ServerLevel level, BlockPos pos, EntityType<?> type) {
        Biome biome = level.getBiome(pos).value();
        for (MobCategory category : new MobCategory[]{MobCategory.CREATURE, MobCategory.AMBIENT}) {
            for (MobSpawnSettings.SpawnerData data : biome.getMobSettings().getMobs(category).unwrap().stream().map(Weighted::value).toList()) {
                if (data.type() == type) {
                    return true;
                }
            }
        }
        return false;
    }

    private static BlockPos place(ServerLevel level, Placement placement, BlockPos column, RandomSource random) {
        return switch (placement) {
            case CANOPY -> level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
            case GROUND -> level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
            case LOW_AIR -> level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column).above(1 + random.nextInt(3));
            case GRAVE -> {
                BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column).above(random.nextInt(2));
                yield level.getBrightness(LightLayer.BLOCK, ground) < 8 ? ground : column.atY(level.getMinY());
            }
        };
    }

    @Nullable
    private static BlockPos awaitingGrave(ServerLevel level, BlockPos origin, RandomSource random) {
        List<BlockPos> graves = new ArrayList<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -GRAVE_SCAN; dx <= GRAVE_SCAN; dx++) {
            for (int dz = -GRAVE_SCAN; dz <= GRAVE_SCAN; dz++) {
                p.set(origin.getX() + dx, 0, origin.getZ() + dz);
                if (!level.isLoaded(p)) {
                    continue;
                }
                p.setY(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ()) - 1);
                if (GravestoneBlock.isAwaiting(level.getBlockState(p))) {
                    graves.add(p.immutable());
                }
            }
        }
        return graves.isEmpty() ? null : graves.get(random.nextInt(graves.size())).above();
    }

    private static BlockPos ringPos(BlockPos origin, RandomSource random) {
        float angle = random.nextFloat() * Mth.TWO_PI;
        int dist = MIN_DIST + random.nextInt(MAX_DIST - MIN_DIST + 1);
        return origin.offset(Mth.floor(Mth.cos(angle) * dist), 0, Mth.floor(Mth.sin(angle) * dist));
    }

    private static <T extends Mob> void spawn(ServerLevel level, EntityType<T> type, BlockPos at) {
        if (!level.isLoaded(at) || !level.isPositionEntityTicking(at)
                || !SpawnPlacements.checkSpawnRules(type, level, EntitySpawnReason.NATURAL, at, level.getRandom())) {
            return;
        }
        T mob = type.create(level, EntitySpawnReason.STRUCTURE);
        if (mob == null) {
            return;
        }
        mob.snapTo(at.getX() + .5, at.getY(), at.getZ() + .5, level.getRandom().nextFloat() * 360f, 0f);
        if (!level.noCollision(mob) || !EventHooks.checkSpawnPosition(mob, level, EntitySpawnReason.NATURAL)) {
            return;
        }
        EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(at), EntitySpawnReason.NATURAL, null);
        mob.getPersistentData().putBoolean(WILD_TAG, true);
        level.addFreshEntityWithPassengers(mob);
    }

    public static void despawn(MobDespawnEvent event) {
        Mob mob = event.getEntity();
        if (!mob.getPersistentData().getBooleanOr(WILD_TAG, false)) {
            return;
        }
        if (mob.isPersistenceRequired() || mob.requiresCustomPersistence() || mob.isLeashed()
                || mob instanceof Animal animal && (animal.isInLove() || animal.getAge() != 0)) {
            mob.getPersistentData().remove(WILD_TAG);
            return;
        }
        Player nearest = mob.level().getNearestPlayer(mob, -1);
        if (nearest == null) {
            return;
        }
        double d = nearest.distanceToSqr(mob);
        if (d > DESPAWN_FAR * DESPAWN_FAR || d > DESPAWN_NEAR * DESPAWN_NEAR && mob.getRandom().nextInt(800) == 0) {
            event.setResult(MobDespawnEvent.Result.ALLOW);
        }
    }

    private WildFaunaSpawner() {}
}
