package justepicenchantments;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class Culling {
    public static boolean spares(Entity holder, @Nullable ItemStack weapon, Entity target) {
        return target instanceof Animal animal && animal.isBaby() && ModEnchantments.on(holder, ModEnchantments.CULLING, weapon);
    }

    @SubscribeEvent
    static void onAttack(AttackEntityEvent event) {
        var player = event.getEntity();
        if (spares(player, player.getMainHandItem(), event.getTarget())) event.setCanceled(true);
    }

    @SubscribeEvent
    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        var source = event.getSource();
        if (source.getEntity() != null && spares(source.getEntity(), ModEnchantments.meleeWeapon(source), event.getEntity()))
            event.setCanceled(true);
    }

    private Culling() {}
}
