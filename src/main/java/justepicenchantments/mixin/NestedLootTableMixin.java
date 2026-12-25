package justepicenchantments.mixin;

import java.util.function.Consumer;
import justepicenchantments.loot.FishingBooks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NestedLootTable.class)
abstract class NestedLootTableMixin {
    @Inject(method = "createItemStack", at = @At("HEAD"), cancellable = true)
    private void justepicenchantments$fishingBooks(Consumer<ItemStack> output, LootContext context, CallbackInfo ci) {
        if (FishingBooks.replacesTreasure(((NestedLootTableAccessor) this).justepicenchantments$contents(), context, output)) ci.cancel();
    }
}
