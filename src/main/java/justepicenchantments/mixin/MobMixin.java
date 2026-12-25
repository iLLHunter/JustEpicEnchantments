package justepicenchantments.mixin;

import justepicenchantments.Shockwave;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
abstract class MobMixin {
    // serverAiStep drives goals brains targeting pathing and the move look and jump controls so cancelled the mob stands still
    @Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
    private void justepicenchantments$knockedDown(CallbackInfo ci) {
        var mob = (Mob) (Object) this;
        if (!Shockwave.knockedDown(mob)) return;
        Shockwave.freeze(mob);
        ci.cancel();
    }
}
