package justepicenchantments.mixin;

import justepicenchantments.Junkless;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LootPoolEntryContainer.class)
abstract class LootPoolEntryContainerMixin {
    // a failed canRun drops the entry from the pool weights so the other entries share its chance
    @Inject(method = "canRun", at = @At("HEAD"), cancellable = true)
    private void justepicenchantments$junkless(LootContext context, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof NestedLootTableAccessor nested && Junkless.skips(nested.justepicenchantments$contents(), context))
            cir.setReturnValue(false);
    }
}
