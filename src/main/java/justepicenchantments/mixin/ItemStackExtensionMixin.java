package justepicenchantments.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import justepicenchantments.WolfArmor;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(IItemStackExtension.class)
interface ItemStackExtensionMixin {
    // the anvil the enchant command and loot all ask here before adding an enchantment
    @ModifyReturnValue(method = "supportsEnchantment", at = @At("RETURN"))
    private boolean justepicenchantments$notOnWolfArmor(boolean supported, Holder<Enchantment> enchantment) {
        return supported && !(WolfArmor.isWolfArmor((ItemStack) (Object) this) && enchantment.is(WolfArmor.NOT_ON_WOLF_ARMOR));
    }
}
