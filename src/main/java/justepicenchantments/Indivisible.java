package justepicenchantments;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobSplitEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class Indivisible {
    // the split comes up to a second after death
    public static final String KILLED = JustEpicEnchantments.ID + ":indivisible_kill";

    @SubscribeEvent
    static void onDeath(LivingDeathEvent event) {
        var entity = event.getEntity();
        if (ModEnchantments.on(entity, ModEnchantments.INDIVISIBLE, ModEnchantments.meleeWeapon(event.getSource())))
            entity.getPersistentData().putBoolean(KILLED, true);
    }

    @SubscribeEvent
    static void onSplit(MobSplitEvent event) {
        if (event.getParent().getPersistentData().getBoolean(KILLED)) event.setCanceled(true);
    }

    private Indivisible() {}
}
