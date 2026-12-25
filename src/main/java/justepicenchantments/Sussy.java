package justepicenchantments;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Supplier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;

public final class Sussy {
    // the egg's loot weight is multiplied by this at the designed max so warm ocean ruins give it two times in three
    public static final double EGG_WEIGHT_AT_MAX = 28;
    public static final int DESIGNED_MAX_LEVEL = 6;
    private static final int MAX_ROLLS = 64;

    public static double eggWeightMultiplier(int level) {
        return Math.pow(EGG_WEIGHT_AT_MAX, (double) level / DESIGNED_MAX_LEVEL);
    }

    // egg share once the egg's weight is multiplied, from its share with a plain brush
    public static double expectedEggShare(double plainShare, int level) {
        double eggs = plainShare * eggWeightMultiplier(level);
        return eggs / (eggs + 1 - plainShare);
    }

    public static ObjectArrayList<ItemStack> roll(LootTable table, LootParams params, long seed, Player player) {
        return roll(player, table.getRandomItems(params, seed), params.getLevel().getRandom(), () -> table.getRandomItems(params, params.getLevel().getRandom()));
    }

    // rejection sampling keeps other loot at 1 in multiplier which weighs the egg up by the multiplier in any table
    public static ObjectArrayList<ItemStack> roll(Player player, ObjectArrayList<ItemStack> loot, RandomSource random, Supplier<ObjectArrayList<ItemStack>> reroll) {
        int level = ModEnchantments.level(player.registryAccess(), ModEnchantments.SUSSY, brush(player), Integer.MAX_VALUE);
        if (level <= 0) return loot;
        double keep = 1 / eggWeightMultiplier(level);
        for (int rolls = 1; rolls < MAX_ROLLS && !hasEgg(loot) && random.nextDouble() >= keep; rolls++) loot = reroll.get();
        return loot;
    }

    // lootr looks up the brush in either hand rather than the item in use
    private static ItemStack brush(Player player) {
        if (player.getUseItem().getItem() instanceof BrushItem) return player.getUseItem();
        return player.getMainHandItem().getItem() instanceof BrushItem ? player.getMainHandItem() : player.getOffhandItem();
    }

    public static boolean hasEgg(ObjectArrayList<ItemStack> loot) {
        return loot.stream().anyMatch(stack -> stack.is(Items.SNIFFER_EGG));
    }

    private Sussy() {}
}
