package justepicenchantments;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class ReturnToSender {
    private ReturnToSender() {}

    public static final ProjectileDeflection DEFLECTION = (projectile, wearer, random) -> {
        Vec3 velocity = projectile.getDeltaMovement();
        double speed = velocity.length();
        Entity owner = projectile.getOwner();
        Vec3 direction = owner != null && owner.isAlive() && owner.level() == projectile.level()
                ? owner.position().add(0, owner.getBbHeight() * 0.5, 0).subtract(projectile.position())
                : velocity.reverse();
        if (direction.lengthSqr() < 1.0E-7) direction = velocity.reverse();
        Vec3 back = direction.normalize().scale(speed);
        projectile.setDeltaMovement(back);
        projectile.setYRot((float) (Mth.atan2(back.x, back.z) * Mth.RAD_TO_DEG));
        projectile.setXRot((float) (Mth.atan2(back.y, back.horizontalDistance()) * Mth.RAD_TO_DEG));
        projectile.yRotO = projectile.getYRot();
        projectile.xRotO = projectile.getXRot();
        projectile.hasImpulse = true;
    };

    public static @Nullable ProjectileDeflection of(Entity target, Projectile projectile) {
        if (!(target instanceof LivingEntity living) || !(projectile instanceof AbstractArrow)) return null;
        var key = projectile instanceof ThrownTrident ? ModEnchantments.FORKLESS : ModEnchantments.PIERCELESS;
        return ModEnchantments.has(living, key) ? DEFLECTION : null;
    }
}
