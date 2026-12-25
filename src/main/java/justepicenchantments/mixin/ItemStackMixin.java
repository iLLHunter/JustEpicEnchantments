package justepicenchantments.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import justepicenchantments.WolfArmor;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
abstract class ItemStackMixin {
    // isEnchantable gates the enchanting table while anvils go by the enchantable/durability tag
    @ModifyReturnValue(method = "isEnchantable", at = @At("RETURN"))
    private boolean justepicenchantments$notAtTheTable(boolean enchantable) {
        return enchantable && !WolfArmor.isWolfArmor((ItemStack) (Object) this);
    }
}
