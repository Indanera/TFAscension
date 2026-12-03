package net.indanera.tfascension.castle;

import net.indanera.tfascension.entity.AscensionEntityData;
import net.indanera.tfascension.registry.ModDataComponents;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class Chronicle {
    public static final int PAGES = 7;
    private static final String ROOT = "tfascension", KEY = "ChroniclePages";

    public static int mask(Player player) {
        return AscensionEntityData.get(player).getCompoundOrEmpty(ROOT).getIntOr(KEY, 0);
    }

    public static boolean has(Player player, int page) {
        return (mask(player) & 1 << page - 1) != 0;
    }

    public static boolean collect(Player player, int page) {
        if (has(player, page)) {
            return false;
        }
        CompoundTag data = AscensionEntityData.get(player).getCompoundOrEmpty(ROOT);
        int mask = data.getIntOr(KEY, 0) | 1 << page - 1;
        data.putInt(KEY, mask);
        AscensionEntityData.get(player).put(ROOT, data);
        ItemStack stack = page(page);
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
        if (mask == (1 << PAGES) - 1) {
            Awards.award(player, Awards.CHRONICLE);
        }
        return true;
    }

    public static ItemStack page(int page) {
        ItemStack stack = new ItemStack(ModItems.CHRONICLE_PAGE);
        stack.set(ModDataComponents.CHRONICLE_PAGE, page);
        return stack;
    }

    private Chronicle() {}
}
