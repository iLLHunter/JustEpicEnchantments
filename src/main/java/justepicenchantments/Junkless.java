package justepicenchantments;

import com.mojang.datafixers.util.Either;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public final class Junkless {
    public static boolean skips(Either<ResourceKey<LootTable>, LootTable> contents, LootContext context) {
        if (!contents.left().filter(BuiltInLootTables.FISHING_JUNK::equals).isPresent()) return false;
        return ModEnchantments.level(context.getLevel().registryAccess(), ModEnchantments.JUNKLESS,
                context.getParamOrNull(LootContextParams.TOOL), 1) > 0;
    }

    private Junkless() {}
}
