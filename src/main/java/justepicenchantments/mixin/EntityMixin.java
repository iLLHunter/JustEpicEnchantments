package justepicenchantments.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import justepicenchantments.Clipless;
import justepicenchantments.ReturnToSender;
import justepicenchantments.Wingless;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @ModifyReturnValue(method = "deflection", at = @At("RETURN"))
    private ProjectileDeflection justepicenchantments$returnToSender(ProjectileDeflection deflection, Projectile projectile) {
        if (deflection != ProjectileDeflection.NONE) return deflection;
        var back = ReturnToSender.of((Entity) (Object) this, projectile);
        return back != null ? back : deflection;
    }

    @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true)
    private Vec3 justepicenchantments$grounded(Vec3 movement, MoverType type) {
        return Wingless.limit((Entity) (Object) this, type, movement);
    }

    @ModifyExpressionValue(method = "move", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/Entity;noPhysics:Z"))
    private boolean justepicenchantments$corporeal(boolean noPhysics) {
        return noPhysics && !Clipless.corporeal((Entity) (Object) this);
    }
}
