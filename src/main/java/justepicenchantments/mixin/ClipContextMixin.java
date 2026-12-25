package justepicenchantments.mixin;

import justepicenchantments.Webcleaver;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClipContext.class)
abstract class ClipContextMixin {
    @Inject(method = "getBlockShape", at = @At("HEAD"), cancellable = true)
    private void justepicenchantments$pastWebs(BlockState state, BlockGetter level, BlockPos pos, CallbackInfoReturnable<VoxelShape> cir) {
        if (state.is(Webcleaver.CUTS) && Webcleaver.seeingThrough()) cir.setReturnValue(Shapes.empty());
    }
}
