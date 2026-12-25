package justepicenchantments.loot;

import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.function.Consumer;
import justepicenchantments.JustEpicEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

public final class FishingBooks {
    // its weights make a book 1 in 7 treasure catches
    public static final ResourceKey<LootTable> TABLE = ResourceKey.create(Registries.LOOT_TABLE, JustEpicEnchantments.id("books/fishing"));
    public static final TagKey<Enchantment> ENCHANTMENTS = TagKey.create(Registries.ENCHANTMENT, JustEpicEnchantments.id("loot/fishing"));

    @SuppressWarnings("deprecation")   // raw roll as vanilla does for nested tables since loot modifiers stay out of a sub table
    public static boolean replacesTreasure(Either<ResourceKey<LootTable>, LootTable> contents, LootContext context, Consumer<ItemStack> output) {
        if (!contents.left().filter(BuiltInLootTables.FISHING_TREASURE::equals).isPresent()) return false;
        var table = context.getResolver().get(Registries.LOOT_TABLE, TABLE);
        if (table.isEmpty()) return false;
        // with every fishing book enchantment disabled the book would come out plain
        var enchantments = context.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(ENCHANTMENTS);
        if (enchantments.isEmpty() || enchantments.get().size() == 0) return false;
        var books = new ArrayList<ItemStack>();
        table.get().value().getRandomItemsRaw(context, books::add);
        books.forEach(output);
        return !books.isEmpty();
    }

    private FishingBooks() {}
}
