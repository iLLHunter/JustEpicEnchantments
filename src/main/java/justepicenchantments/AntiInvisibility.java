package justepicenchantments;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class AntiInvisibility {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, JustEpicEnchantments.ID);
    public static final DeferredHolder<MobEffect, MobEffect> REVEALED = EFFECTS.register("revealed", () -> new RevealedEffect());

    static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }

    @SubscribeEvent
    static void onApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().is(MobEffects.INVISIBILITY) && event.getEntity().hasEffect(REVEALED))
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    static final class RevealedEffect extends MobEffect {
        RevealedEffect() { super(MobEffectCategory.HARMFUL, 0xE6D98C); }

        // some modded mobs set the invisible flag without the potion
        @Override
        public void onEffectStarted(LivingEntity entity, int amplifier) {
            entity.removeEffect(MobEffects.INVISIBILITY);
            entity.setInvisible(false);
        }

        @Override public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return true; }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            if (entity.isInvisible()) entity.setInvisible(false);
            return true;
        }
    }

    private AntiInvisibility() {}
}
