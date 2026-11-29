package net.indanera.tfascension.entity;

import net.minecraft.util.RandomSource;

public enum RuneColor {
    YELLOW(0xF6D65C), BLUE(0x60AAF0), PINK(0xEC78BA), VIOLET(0xB26EEC);

    private final int rgb;

    RuneColor(int rgb) {
        this.rgb = rgb;
    }

    public int rgb() {
        return rgb;
    }

    public static RuneColor byId(int id) {
        RuneColor[] all = values();
        return all[Math.floorMod(id, all.length)];
    }

    public static RuneColor random(RandomSource random) {
        return values()[random.nextInt(values().length)];
    }
}
