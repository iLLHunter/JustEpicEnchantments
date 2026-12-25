package justepicenchantments.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Accessor("lastHurt")
    float justepicenchantments$getLastHurt();

    @Accessor("lastHurt")
    void justepicenchantments$setLastHurt(float lastHurt);

    @Invoker("onEffectAdded")
    void justepicenchantments$onEffectAdded(MobEffectInstance instance, @Nullable Entity source);
}
