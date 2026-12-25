package justepicenchantments.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import justepicenchantments.WolfArmor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.Wolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Wolf.class)
abstract class WolfMixin {
    @ModifyReturnValue(method = "canArmorAbsorb", at = @At("RETURN"))
    private boolean justepicenchantments$enchantedArmorAbsorbs(boolean absorbs, DamageSource source) {
        Wolf self = (Wolf) (Object) this;
        return absorbs || self.hasArmor() && WolfArmor.absorbs(self, source);
    }
}
