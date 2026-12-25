package justepicenchantments.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
import justepicenchantments.ScaredyCat;
import net.minecraft.world.entity.monster.Phantom;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.world.entity.monster.Phantom$PhantomSweepAttackGoal")
abstract class PhantomSweepAttackGoalMixin {
    @Shadow @Final Phantom this$0;

    // the isEmpty is the once a second vanilla check for cats within 16 blocks
    @ModifyExpressionValue(method = "canContinueToUse", at = @At(value = "INVOKE", target = "Ljava/util/List;isEmpty()Z"))
    private boolean justepicenchantments$wearerCountsAsCat(boolean noCats) {
        boolean wearers = ScaredyCat.scaresPhantom(this$0);
        return noCats && !wearers;
    }
}
