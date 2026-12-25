package justepicenchantments.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import justepicenchantments.Nightvision;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MobEffectInstance.class)
abstract class MobEffectInstanceMixin {
    @WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectInstance;tickDownDuration()I"))
    private boolean justepicenchantments$holdNightVision(MobEffectInstance self, @Local(argsOnly = true) LivingEntity entity) {
        return !Nightvision.holds(entity, self);
    }
}
