package justepicenchantments.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import justepicenchantments.client.SensoryDilationClient;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
abstract class EntityRenderDistanceMixin {
    // shouldRender culls small mobs by distance such as a silverfish past about 22 blocks which would hide an outline inside the range
    @ModifyReturnValue(method = "shouldRender", at = @At("RETURN"))
    private boolean justepicenchantments$drawHighlighted(boolean render) {
        return render || SensoryDilationClient.highlights((Entity) (Object) this);
    }
}
