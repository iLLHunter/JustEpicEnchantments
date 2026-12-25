package justepicenchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import justepicenchantments.ScuteLooting;
import justepicenchantments.ShellStrike;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Armadillo.class)
abstract class ArmadilloMixin {
    @WrapOperation(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/armadillo/Armadillo;brushOffScute()Z"))
    private boolean justepicenchantments$extraScute(Armadillo self, Operation<Boolean> original,
                                                     @Local(argsOnly = true) Player player, @Local(argsOnly = true) InteractionHand hand) {
        boolean brushed = original.call(self);
        if (brushed && ScuteLooting.on(player, player.getItemInHand(hand))) ScuteLooting.maybeDropExtra(self, Items.ARMADILLO_SCUTE);
        return brushed;
    }

    @Inject(method = "rollUp", at = @At("HEAD"), cancellable = true)
    private void justepicenchantments$stayUnrolled(CallbackInfo ci) {
        if (ShellStrike.priedOpen((Armadillo) (Object) this)) ci.cancel();
    }
}
