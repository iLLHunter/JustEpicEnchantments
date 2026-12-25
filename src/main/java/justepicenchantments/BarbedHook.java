package justepicenchantments;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbilities;

public final class BarbedHook {
    public static float multiplier(int level) {
        if (level <= 0) return 1f;
        return level == 1 ? 1.5f : level;
    }

    public static int window(int level, int ticks) {
        return Math.round(ticks * multiplier(level));
    }

    public static int level(Player player) {
        return ModEnchantments.level(player.registryAccess(), ModEnchantments.BARBED_HOOK, rod(player), Integer.MAX_VALUE);
    }

    // main hand first as vanilla checks it
    public static ItemStack rod(Player player) {
        if (player.getMainHandItem().canPerformAction(ItemAbilities.FISHING_ROD_CAST)) return player.getMainHandItem();
        if (player.getOffhandItem().canPerformAction(ItemAbilities.FISHING_ROD_CAST)) return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    private BarbedHook() {}
}
