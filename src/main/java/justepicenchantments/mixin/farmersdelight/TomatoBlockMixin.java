package justepicenchantments.mixin.farmersdelight;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import justepicenchantments.loot.PoisonPullerModifier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "vectorwing.farmersdelight.common.block.TomatoBlock", remap = false)
abstract class TomatoBlockMixin {
    private static final ResourceLocation ROTTEN_TOMATO = ResourceLocation.fromNamespaceAndPath("farmersdelight", "rotten_tomato");

    // right click picking pops the tomatoes past the loot table and PoisonPullerModifier and a changed farmers delight only logs a warning
    // ordinal 0 is the tomatoes and vanilla calls useWithoutItem for the main hand so that item is the tool
    @WrapOperation(method = "useWithoutItem", require = 0, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lvectorwing/farmersdelight/common/block/TomatoBlock;popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V"))
    private void justepicenchantments$poisonPuller(Level level, BlockPos pos, ItemStack picked, Operation<Void> original,
            @Local(argsOnly = true) Player player) {
        if (!level.isClientSide() && PoisonPullerModifier.pulls(level.registryAccess(), player.getMainHandItem(), level.getRandom())) {
            picked = new ItemStack(BuiltInRegistries.ITEM.get(ROTTEN_TOMATO), picked.getCount());
        }
        original.call(level, pos, picked);
    }
}
