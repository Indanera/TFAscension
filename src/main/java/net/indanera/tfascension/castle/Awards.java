package net.indanera.tfascension.castle;

import net.indanera.tfascension.TFAscension;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class Awards {
    public static final String CHRONICLE = "ascension/chronicle";
    public static final String TROPHIES = "ascension/trophies";
    public static final String FREED_SOUL = "ascension/freed_soul";
    public static final String BELL = "ascension/great_bell";
    public static final String LAID_TO_REST = "ascension/gravewood/laid_to_rest";
    public static final String GRAVEWARDEN = "ascension/gravewood/gravewarden";
    public static final String CRITERION = "done";

    public static void award(Player player, String path) {
        award(player, path, CRITERION);
    }

    public static void award(Player player, String path, String criterion) {
        if (player instanceof ServerPlayer sp && sp.level().getServer() != null) {
            AdvancementHolder holder = sp.level().getServer().getAdvancements().get(TFAscension.id(path));
            if (holder != null) {
                sp.getAdvancements().award(holder, criterion);
            }
        }
    }

    public static final String SHARED_KILL = "shared";
    public static final double SHARED_KILL_RADIUS = 32;

    public static void shareKill(LivingEntity boss, String path) {
        if (boss.level() instanceof ServerLevel server) {
            for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, boss.getBoundingBox().inflate(SHARED_KILL_RADIUS),
                    p -> !p.isSpectator())) {
                award(p, path, SHARED_KILL);
            }
        }
    }

    private Awards() {}
}
