package justepicenchantments.mixin.dragonfight;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Map;
import java.util.function.Function;
import justepicenchantments.AntiArcanumDraco;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.dragonfight.fight.DragonFightManagerCustom", remap = false)
abstract class DragonFightManagerCustomMixin {
    // the only computeIfAbsent in onWorldTick reads the flying count of a player in savage ender dragon 5.1 so a wearer reads as 0 and a changed version only logs a warning
    @WrapOperation(method = "onWorldTick", require = 0, at = @At(value = "INVOKE",
            target = "Ljava/util/Map;computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;"))
    private static Object justepicenchantments$ignoreWearers(Map<Object, Object> counts, Object key, Function<Object, Object> initial,
            Operation<Object> original, @Local(argsOnly = true) Level level) {
        if (!AntiArcanumDraco.wornBy(level, key)) return original.call(counts, key, initial);
        counts.remove(key);
        return 0;
    }
}
