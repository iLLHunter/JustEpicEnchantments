package justepicenchantments;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.UseAnim;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class BrutalInterruption {
    private BrutalInterruption() {}

    @SubscribeEvent
    static void onDamaged(LivingDamageEvent.Post event) {
        var target = event.getEntity();
        if (target.level().isClientSide || event.getNewDamage() <= 0) return;
        var weapon = ModEnchantments.meleeWeapon(event.getSource());
        if (weapon == null || !ModEnchantments.on(target, ModEnchantments.BRUTAL_INTERRUPTION, weapon)) return;
        if (preparingRangedAttack(target)) target.stopUsingItem();
    }

    public static boolean preparingRangedAttack(LivingEntity entity) {
        return entity.isUsingItem() && isRanged(entity.getUseItem());
    }

    static boolean isRanged(ItemStack stack) {
        if (stack.getItem() instanceof ProjectileWeaponItem) return true;
        var anim = stack.getUseAnimation();
        return anim == UseAnim.BOW || anim == UseAnim.CROSSBOW || anim == UseAnim.SPEAR;
    }
}
