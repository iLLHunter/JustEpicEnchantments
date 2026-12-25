package justepicenchantments.mixin;

import justepicenchantments.ShellStrike;
import net.minecraft.world.entity.monster.Shulker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Shulker.class)
abstract class ShulkerMixin {
    @ModifyVariable(method = "setRawPeekAmount", at = @At("HEAD"), argsOnly = true)
    private int justepicenchantments$stayOpen(int amount) {
        return ShellStrike.priedOpen((Shulker) (Object) this) ? ShellStrike.OPEN : amount;
    }

    @Inject(method = "teleportSomewhere", at = @At("HEAD"), cancellable = true)
    private void justepicenchantments$stayPut(CallbackInfoReturnable<Boolean> cir) {
        if (ShellStrike.priedOpen((Shulker) (Object) this)) cir.setReturnValue(false);
    }
}
