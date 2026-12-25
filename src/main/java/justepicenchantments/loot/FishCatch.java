package justepicenchantments.loot;

import java.util.List;
import justepicenchantments.JustEpicEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class FishCatch {
    // the four vanilla fish and c:foods/raw_fish
    public static final TagKey<Item> FISH = TagKey.create(Registries.ITEM, JustEpicEnchantments.id("fish"));
    public static final int MAX_LEVEL = 6;

    public static boolean isFish(List<ItemStack> loot) {
        return loot.stream().anyMatch(stack -> stack.is(FISH));
    }

    public static float doubleHookChance(int level) {
        return Mth.clamp(level, 0, MAX_LEVEL) * 0.10f;
    }

    public static float abundanceSecondChance(int level) {
        return Math.min(1f, Mth.clamp(level, 0, MAX_LEVEL) * 0.20f);
    }

    public static float abundanceThirdChance(int level) {
        return Math.max(0f, (Mth.clamp(level, 0, MAX_LEVEL) - 2) * 0.20f);
    }

    public static int abundanceExtra(int level, RandomSource random) {
        if (random.nextFloat() >= abundanceSecondChance(level)) return 0;
        return random.nextFloat() < abundanceThirdChance(level) ? 2 : 1;
    }

    private FishCatch() {}
}
