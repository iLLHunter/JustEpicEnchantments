package justepicenchantments;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class HookedEdge {
    // target to game time of the sneaking attack
    // a hit knocks back in up to two steps that tick for damage and then sprint and knockback and each is turned around
    private static final Map<Entity, Long> HOOKED = new WeakHashMap<>();

    private HookedEdge() {}

    @SubscribeEvent
    static void onAttack(AttackEntityEvent event) {
        var player = event.getEntity();
        if (player.level().isClientSide) return;
        if (player.isShiftKeyDown() && ModEnchantments.on(player, ModEnchantments.HOOKED_EDGE, player.getMainHandItem())) {
            HOOKED.put(event.getTarget(), player.level().getGameTime());
        } else {
            HOOKED.remove(event.getTarget());  // a second ordinary attack in the same tick knocks back as usual
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    static void onKnockBack(LivingKnockBackEvent event) {
        var target = event.getEntity();
        var at = HOOKED.get(target);
        if (at == null) return;
        if (at != target.level().getGameTime()) {
            HOOKED.remove(target);
            return;
        }
        event.setRatioX(-event.getRatioX());
        event.setRatioZ(-event.getRatioZ());
    }
}
