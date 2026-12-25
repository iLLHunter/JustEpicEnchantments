package justepicenchantments.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import justepicenchantments.Nightvision;
import justepicenchantments.Webcleaver;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
    // the helmet holds the effect at 160 ticks inside the vanilla running out flicker
    @ModifyReturnValue(method = "getNightVisionScale", at = @At("RETURN"))
    private static float justepicenchantments$steadyWhileWorn(float scale, LivingEntity entity, float partialTicks) {
        return Nightvision.worn(entity) ? 1.0f : scale;
    }

    @Shadow
    private HitResult pick(Entity entity, double blockRange, double entityRange, float partialTick) { throw new AssertionError(); }

    @Inject(method = "pick(Lnet/minecraft/world/entity/Entity;DDF)Lnet/minecraft/world/phys/HitResult;", at = @At("RETURN"), cancellable = true)
    private void justepicenchantments$pastWebs(Entity entity, double blockRange, double entityRange, float partialTick, CallbackInfoReturnable<HitResult> cir) {
        if (Webcleaver.seeingThrough() || !(cir.getReturnValue() instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        if (!(entity instanceof Player player) || !player.level().getBlockState(hit.getBlockPos()).is(Webcleaver.CUTS) || !Webcleaver.holds(player)) return;
        Webcleaver.seeThrough(true);
        try {
            if (pick(entity, blockRange, entityRange, partialTick) instanceof EntityHitResult past) cir.setReturnValue(past);
        } finally {
            Webcleaver.seeThrough(false);
        }
    }
}
