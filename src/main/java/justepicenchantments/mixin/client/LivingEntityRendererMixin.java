package justepicenchantments.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import justepicenchantments.client.KnockedDownClient;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin {
    @Shadow protected abstract float getFlipDegrees(LivingEntity entity);

    @Inject(method = "setupRotations", at = @At("TAIL"))
    private void justepicenchantments$lieDown(LivingEntity entity, PoseStack pose, float bob, float yBodyRot, float partialTick,
                                               float scale, CallbackInfo ci) {
        float progress = KnockedDownClient.progress(entity, partialTick);
        if (progress > 0f) pose.mulPose(Axis.ZP.rotationDegrees(progress * getFlipDegrees(entity)));
    }
}
