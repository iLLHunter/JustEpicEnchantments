package justepicenchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import justepicenchantments.BleedingWounds;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.ApplyMobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ApplyMobEffect.class)
abstract class ApplyMobEffectMixin {
    // apply_mob_effect only knows the enchanted item so its owner stands in as the attacker
    @WrapOperation(method = "apply", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
    private boolean justepicenchantments$bleeding(LivingEntity target, MobEffectInstance instance, Operation<Boolean> original,
                                                   @Local(argsOnly = true) EnchantedItemInUse item) {
        boolean added = original.call(target, instance);
        return instance.is(BleedingWounds.BLEEDING) ? BleedingWounds.started(target, instance, item.owner(), added) : added;
    }
}
