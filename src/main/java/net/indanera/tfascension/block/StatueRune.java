package net.indanera.tfascension.block;

import javax.annotation.Nullable;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public enum StatueRune implements StringRepresentable {
    NONE("none", 0x000000),
    YELLOW("yellow", 0xF6D65C),
    BLUE("blue", 0x60AAF0),
    PINK("pink", 0xEC78BA),
    VIOLET("violet", 0xC47CFF);

    private final String name;
    private final int rgb;

    StatueRune(String name, int rgb) {
        this.name = name;
        this.rgb = rgb;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public int rgb() {
        return rgb;
    }

    public boolean active() {
        return this != NONE;
    }

    @Nullable
    public Item shardItem() {
        return switch (this) {
            case YELLOW -> ModItems.YELLOW_RUNE_SHARD.get();
            case BLUE -> ModItems.BLUE_RUNE_SHARD.get();
            case PINK -> ModItems.PINK_RUNE_SHARD.get();
            case VIOLET -> ModItems.SOUL_SPARK.get();
            case NONE -> null;
        };
    }

    @Nullable
    public static StatueRune fromStack(ItemStack stack) {
        if (stack.is(ModItems.YELLOW_RUNE_SHARD.get())) return YELLOW;
        if (stack.is(ModItems.BLUE_RUNE_SHARD.get())) return BLUE;
        if (stack.is(ModItems.PINK_RUNE_SHARD.get())) return PINK;
        if (stack.is(ModItems.SOUL_SPARK.get())) return VIOLET;
        return null;
    }
}
