package justepicenchantments;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Clipless {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, JustEpicEnchantments.ID);
    public static final DeferredHolder<MobEffect, MobEffect> CORPOREAL = EFFECTS.register("corporeal", () -> new MobEffect(MobEffectCategory.HARMFUL, 0x6B6B78) {});

    static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }

    public static boolean corporeal(Entity entity) {
        return entity instanceof LivingEntity living && living.hasEffect(CORPOREAL);
    }

    private Clipless() {}
}
