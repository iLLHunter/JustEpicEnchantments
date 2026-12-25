package justepicenchantments.mixin.lootr;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;
import justepicenchantments.Sussy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

// lootr swaps suspicious sand and gravel for its own blocks which roll per player loot here instead of in vanilla's unpack
@Pseudo
@Mixin(targets = "noobanidus.mods.lootr.common.api.data.DefaultBrushableLootFiller", remap = false)
abstract class DefaultBrushableLootFillerMixin {
    @WrapOperation(method = "unpackLootTable", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V"))
    private void justepicenchantments$sussy(LootTable table, LootContext context, Consumer<ItemStack> output,
                                            Operation<Void> original, @Local(argsOnly = true) Player player) {
        Supplier<ObjectArrayList<ItemStack>> roll = () -> {
            var loot = new ObjectArrayList<ItemStack>();
            original.call(table, context, (Consumer<ItemStack>) loot::add);
            return loot;
        };
        Sussy.roll(player, roll.get(), context.getRandom(), roll).forEach(output);
    }
}
