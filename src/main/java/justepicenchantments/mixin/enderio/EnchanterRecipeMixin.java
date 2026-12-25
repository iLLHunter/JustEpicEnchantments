package justepicenchantments.mixin.enderio;

import com.enderio.enderio.content.enchanter.EnchanterRecipe;
import justepicenchantments.compat.enderio.EnderioEnchanterCosts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// with require 0 a changed ender io version only logs a warning and the ender io game tests catch that
@Pseudo
@Mixin(targets = "com.enderio.enderio.content.enchanter.EnchanterRecipe", remap = false)
public abstract class EnchanterRecipeMixin {
    @Inject(method = "getEnchantmentLevel(I)I", at = @At("HEAD"), cancellable = true, require = 0)
    private void justepicenchantments$level(int ingredientCount, CallbackInfoReturnable<Integer> cir) {
        var table = table();
        if (table != null) cir.setReturnValue(table.level(ingredientCount));
    }

    @Inject(method = "getLapisForLevel(I)I", at = @At("HEAD"), cancellable = true, require = 0)
    private void justepicenchantments$lapis(int level, CallbackInfoReturnable<Integer> cir) {
        var table = table();
        if (table != null) cir.setReturnValue(table.lapis(level));
    }

    @Inject(method = "getInputAmountConsumed", at = @At("HEAD"), cancellable = true, require = 0)
    private void justepicenchantments$consumed(EnchanterRecipe.Input input, CallbackInfoReturnable<Integer> cir) {
        var table = table();
        if (table == null) return;
        int level = table.level(input.getItem(1).getCount());
        cir.setReturnValue(level > 0 ? table.items(level) : 0);
    }

    private EnderioEnchanterCosts.Table table() {
        return EnderioEnchanterCosts.of(((EnchanterRecipe) (Object) this).enchantment());
    }
}
