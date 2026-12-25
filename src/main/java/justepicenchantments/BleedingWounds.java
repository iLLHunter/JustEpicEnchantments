package justepicenchantments;

import justepicenchantments.mixin.LivingEntityAccessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class BleedingWounds {
    public static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, JustEpicEnchantments.id("bleeding"));
    public static final TagKey<EntityType<?>> IMMUNE = TagKey.create(Registries.ENTITY_TYPE, JustEpicEnchantments.id("bleeding_immune"));
    public static final float DAMAGE_PER_LEVEL = 2;
    public static final int INTERVAL = 20;
    // last striker who gets credit for the bleed damage
    static final String FROM = JustEpicEnchantments.ID + ":bleeding_from";

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, JustEpicEnchantments.ID);
    public static final DeferredHolder<MobEffect, MobEffect> BLEEDING = EFFECTS.register("bleeding", () -> new BleedingEffect());

    static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }

    // lowest priority so it overrides a boss refusing the effect
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onApplicable(MobEffectEvent.Applicable event) {
        if (!event.getEffectInstance().is(BLEEDING)) return;
        var type = event.getEntity().getType();
        if (type.is(Tags.EntityTypes.BOSSES)) event.setResult(MobEffectEvent.Applicable.Result.APPLY);
        else if (type.is(IMMUNE)) event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    public static boolean started(LivingEntity target, MobEffectInstance instance, @Nullable Entity attacker, boolean added) {
        // forced onto a boss that refused it like the wither which refuses every effect
        if (!added && target.getType().is(Tags.EntityTypes.BOSSES) && !target.hasEffect(BLEEDING)) {
            target.getActiveEffectsMap().put(instance.getEffect(), instance);
            ((LivingEntityAccessor) target).justepicenchantments$onEffectAdded(instance, attacker);
            added = true;
        }
        if (!added) return false;
        var data = target.getPersistentData();
        if (attacker != null) data.putUUID(FROM, attacker.getUUID());
        else data.remove(FROM);
        return true;
    }

    @SubscribeEvent
    static void onHeal(LivingHealEvent event) {
        if (event.getEntity().hasEffect(BLEEDING)) event.setCanceled(true);
    }

    static void bleed(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        var data = entity.getPersistentData();
        var from = data.hasUUID(FROM) ? level.getEntity(data.getUUID(FROM)) : null;
        var source = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DAMAGE), null, from);
        var cooldown = (LivingEntityAccessor) entity;
        // invulnerability and lastHurt restored so sword hits land as they would without the bleed
        int invulnerable = entity.invulnerableTime;
        float lastHurt = cooldown.justepicenchantments$getLastHurt();
        entity.hurt(source, DAMAGE_PER_LEVEL * (amplifier + 1));
        entity.invulnerableTime = invulnerable;
        cooldown.justepicenchantments$setLastHurt(lastHurt);
    }

    static final class BleedingEffect extends MobEffect {
        BleedingEffect() { super(MobEffectCategory.HARMFUL, 0x8A0303); }

        @Override public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return duration % INTERVAL == 0; }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            bleed(entity, amplifier);
            return true;
        }
    }

    private BleedingWounds() {}
}
