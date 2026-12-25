package justepicenchantments.mixin.enderio;

import com.enderio.enderio.compat.jei_machines_to_merge.util.WrappedEnchanterRecipe;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.List;
import justepicenchantments.compat.enderio.EnderioEnchanterCosts;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

// the ender io jei page multiplies the base ingredient count by the level
@Pseudo
@Mixin(targets = "com.enderio.enderio.compat.jei_machines_to_merge.util.WrappedEnchanterRecipe", remap = false)
public abstract class WrappedEnchanterRecipeMixin {
    @ModifyReturnValue(method = "getInputs", at = @At("RETURN"), require = 0)
    private List<ItemStack> justepicenchantments$inputs(List<ItemStack> inputs) {
        var self = (WrappedEnchanterRecipe) (Object) this;
        var table = EnderioEnchanterCosts.of(self.getEnchantment());
        if (table == null) return inputs;
        int count = table.items(self.getLevel());
        return inputs.stream().map(stack -> stack.copyWithCount(count)).toList();
    }
}
