package justepicenchantments;

import justepicenchantments.mixin.ShulkerAccessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.monster.Shulker;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class ShellStrike {
    // an entry in the tag needs its own opening code in PriedOpenEffect
    public static final TagKey<EntityType<?>> OPENS = TagKey.create(Registries.ENTITY_TYPE, JustEpicEnchantments.id("pried_open_by_shell_strike"));
    // the fully open peek amount of a shulker
    public static final int OPEN = 100;

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, JustEpicEnchantments.ID);
    public static final DeferredHolder<MobEffect, MobEffect> PRIED_OPEN = EFFECTS.register("pried_open", () -> new PriedOpenEffect());

    static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }

    public static boolean priedOpen(LivingEntity entity) {
        return entity.hasEffect(PRIED_OPEN);
    }

    @SubscribeEvent
    static void onApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().is(PRIED_OPEN) && !event.getEntity().getType().is(OPENS))
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    static final class PriedOpenEffect extends MobEffect {
        PriedOpenEffect() { super(MobEffectCategory.HARMFUL, 0x9A6FA0); }

        @Override
        public void onEffectStarted(LivingEntity entity, int amplifier) {
            if (entity instanceof Shulker shulker) ((ShulkerAccessor) shulker).justepicenchantments$setRawPeekAmount(OPEN);
            if (entity instanceof Armadillo armadillo) armadillo.rollOut();
        }
    }

    private ShellStrike() {}
}
