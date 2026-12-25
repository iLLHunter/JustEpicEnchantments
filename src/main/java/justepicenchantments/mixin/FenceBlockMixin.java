package justepicenchantments.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import justepicenchantments.Jointless;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FenceBlock.class)
abstract class FenceBlockMixin {
    @ModifyReturnValue(method = "updateShape", at = @At("RETURN"))
    private BlockState justepicenchantments$jointless(BlockState updated, BlockState state, Direction side, BlockState neighbor,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return Jointless.keepCut(state, updated, side, neighbor, level, pos);
    }
}
