package justepicenchantments.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import justepicenchantments.ModEnchantments;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyReturnValue(method = "canFreeze", at = @At("RETURN"))
    private boolean justepicenchantments$frostproof(boolean canFreeze) {
        return canFreeze && !ModEnchantments.has((LivingEntity) (Object) this, ModEnchantments.FROSTPROOF);
    }
}
