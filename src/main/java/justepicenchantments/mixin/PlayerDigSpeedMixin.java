package justepicenchantments.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import justepicenchantments.ModEnchantments;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class PlayerDigSpeedMixin {
    // the onGround check behind the vanilla airborne mining penalty of 5 times slower
    @ModifyExpressionValue(method = "getDigSpeed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;onGround()Z"))
    private boolean justepicenchantments$bornToFly(boolean onGround) {
        return onGround || ModEnchantments.has((Player) (Object) this, ModEnchantments.BORN_TO_FLY);
    }

    // submerged mining factor is 0.2 or 1 with aqua affinity and max keeps both at normal speed
    @ModifyExpressionValue(method = "getDigSpeed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/attributes/AttributeInstance;getValue()D"))
    private double justepicenchantments$waterWorker(double submergedFactor) {
        return ModEnchantments.has((Player) (Object) this, ModEnchantments.WATER_WORKER) ? Math.max(submergedFactor, 1.0) : submergedFactor;
    }
}
