package net.indanera.tfascension.castle;

import net.indanera.tfascension.TFAscension;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class Awards {
    public static final String CHRONICLE = "ascension/chronicle";
    public static final String TROPHIES = "ascension/trophies";
    public static final String FREED_SOUL = "ascension/freed_soul";
    public static final String BELL = "ascension/great_bell";
    public static final String CRITERION = "done";

    public static void award(Player player, String path) {
        if (player instanceof ServerPlayer sp && sp.level().getServer() != null) {
            AdvancementHolder holder = sp.level().getServer().getAdvancements().get(TFAscension.id(path));
            if (holder != null) {
                sp.getAdvancements().award(holder, CRITERION);
            }
        }
    }

    private Awards() {}
}
