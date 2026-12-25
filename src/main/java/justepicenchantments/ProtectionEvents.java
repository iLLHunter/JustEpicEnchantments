package justepicenchantments;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class ProtectionEvents {
    public static final TagKey<DamageType> FROSTPROOF_IMMUNE =
            TagKey.create(Registries.DAMAGE_TYPE, JustEpicEnchantments.id("frostproof_immune"));

    @SubscribeEvent
    static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (blocks(event.getEntity(), event.getEffectInstance().getEffect()))
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    @SubscribeEvent
    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        var entity = event.getEntity();
        var source = event.getSource();
        if (source.is(DamageTypes.WITHER) && ModEnchantments.has(entity, ModEnchantments.WITHERLESS)) event.setCanceled(true);
        else if ((source.getEntity() instanceof Warden || source.is(DamageTypes.SONIC_BOOM))
                && ModEnchantments.has(entity, ModEnchantments.WARDENLESS)) event.setCanceled(true);
        else if (source.is(FROSTPROOF_IMMUNE) && ModEnchantments.has(entity, ModEnchantments.FROSTPROOF)) event.setCanceled(true);
    }

    @SubscribeEvent
    static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        var entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        clear(entity, MobEffects.WITHER, ModEnchantments.WITHERLESS);
        clear(entity, MobEffects.DARKNESS, ModEnchantments.WARDENLESS);
    }

    private static boolean blocks(LivingEntity entity, Holder<MobEffect> effect) {
        return effect.is(MobEffects.WITHER) && ModEnchantments.has(entity, ModEnchantments.WITHERLESS)
                || effect.is(MobEffects.DARKNESS) && ModEnchantments.has(entity, ModEnchantments.WARDENLESS);
    }

    private static void clear(LivingEntity entity, Holder<MobEffect> effect, ResourceKey<Enchantment> key) {
        if (entity.hasEffect(effect) && ModEnchantments.has(entity, key)) entity.removeEffect(effect);
    }

    private ProtectionEvents() {}
}
