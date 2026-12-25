package justepicenchantments;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class Nightvision {
    // 8 seconds
    public static final int DURATION = 160;

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        var player = event.getEntity();
        if (player.level().isClientSide() || !worn(player)) return;
        var current = player.getEffect(MobEffects.NIGHT_VISION);
        // a longer potion counts down to 8 seconds and then the helmet holds it there
        if (current == null || !current.isInfiniteDuration() && current.getDuration() < DURATION)
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, false, false, true));
    }

    public static boolean holds(LivingEntity entity, MobEffectInstance effect) {
        return effect.is(MobEffects.NIGHT_VISION) && !effect.isInfiniteDuration() && effect.getDuration() <= DURATION
                && worn(entity);
    }

    public static boolean worn(LivingEntity entity) {
        return ModEnchantments.has(entity, ModEnchantments.NIGHTVISION);
    }

    private Nightvision() {}
}
