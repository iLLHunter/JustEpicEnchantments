package justepicenchantments.mixin;

import justepicenchantments.BarbedHook;
import justepicenchantments.Nightcrawler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHook.class)
abstract class FishingHookMixin {
    // catchingFish sets each timer once and counts it down so a timer at 0 before the call and above 0 after was just rolled
    @Shadow private int nibble;
    @Shadow private int timeUntilLured;
    @Shadow private int timeUntilHooked;

    @Unique private int justepicenchantments$nibbleBefore;
    @Unique private int justepicenchantments$luredBefore;
    @Unique private int justepicenchantments$hookedBefore;

    @Inject(method = "catchingFish", at = @At("HEAD"))
    private void justepicenchantments$beforeCatching(BlockPos pos, CallbackInfo ci) {
        justepicenchantments$nibbleBefore = nibble;
        justepicenchantments$luredBefore = timeUntilLured;
        justepicenchantments$hookedBefore = timeUntilHooked;
    }

    @Inject(method = "catchingFish", at = @At("RETURN"))
    private void justepicenchantments$afterCatching(BlockPos pos, CallbackInfo ci) {
        var hook = (FishingHook) (Object) this;
        var player = hook.getPlayerOwner();
        if (player == null) return;
        if (justepicenchantments$nibbleBefore <= 0 && nibble > 0) nibble = BarbedHook.window(BarbedHook.level(player), nibble);
        boolean waitSet = justepicenchantments$nibbleBefore <= 0 && justepicenchantments$hookedBefore <= 0 && justepicenchantments$luredBefore <= 0;
        boolean approachSet = justepicenchantments$hookedBefore <= 0 && timeUntilHooked > 0;
        if (!waitSet && !approachSet) return;
        int night = Nightcrawler.level(player);
        if (night <= 0 || !Nightcrawler.isNight(hook.level())) return;
        if (waitSet) timeUntilLured = Nightcrawler.wait(timeUntilLured, night);
        if (approachSet) timeUntilHooked = Nightcrawler.approach(timeUntilHooked, night);
    }
}
