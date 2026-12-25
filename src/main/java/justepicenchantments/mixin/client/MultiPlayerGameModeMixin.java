package justepicenchantments.mixin.client;

import justepicenchantments.PrecisionHewing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin {
    @Shadow @Final private Minecraft minecraft;

    // client side prediction of the half break in ServerPlayerGameModeMixin so the kept half stays drawn while the server answers
    @Inject(method = "destroyBlock", cancellable = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;playerWillDestroy(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private void justepicenchantments$precisionHewing(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (PrecisionHewing.hew(minecraft.player, minecraft.level, pos)) cir.setReturnValue(true);
    }
}
