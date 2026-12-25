package justepicenchantments;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class HatchetFury {
    public static final int MAX_LEVEL = 3;
    public static final float CHANCE_PER_LEVEL = 0.10f;
    // the vanilla charge threshold for crits and sprint knockback
    public static final float CHARGED = 0.9f;
    public static final float CRIT_MULTIPLIER = 1.5f;
    public static final ResourceLocation APOTHIC_CRIT_CHANCE = ResourceLocation.fromNamespaceAndPath("apothic_attributes", "crit_chance");
    public static final ResourceLocation MODIFIER = JustEpicEnchantments.id("hatchet_fury");

    public static float bonus(Player player) {
        if (player.getAttackStrengthScale(0.5f) <= CHARGED) return 0;
        return ModEnchantments.level(player.registryAccess(), ModEnchantments.HATCHET_FURY, player.getMainHandItem(), MAX_LEVEL)
                * CHANCE_PER_LEVEL;
    }

    @SubscribeEvent
    static void onCriticalHit(CriticalHitEvent event) {
        var player = event.getEntity();
        if (player.level().isClientSide) return;
        var apothic = apothicCritChance(player);
        if (apothic != null) apothic.removeModifier(MODIFIER);
        float bonus = bonus(player);
        if (bonus == 0 || !(event.getTarget() instanceof LivingEntity)) return;
        if (apothic != null) {
            apothic.addTransientModifier(new AttributeModifier(MODIFIER, bonus, AttributeModifier.Operation.ADD_VALUE));
        } else if (!event.isCriticalHit() && player.getRandom().nextFloat() < bonus) {
            event.setCriticalHit(true);
            event.setDamageMultiplier(Math.max(event.getDamageMultiplier(), CRIT_MULTIPLIER));
        }
    }

    // apothic rolls crit chance on any hit so the bonus lasts only from the crit check to the next tick
    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Pre event) {
        var player = event.getEntity();
        if (player.level().isClientSide) return;
        var apothic = apothicCritChance(player);
        if (apothic != null) apothic.removeModifier(MODIFIER);
    }

    public static @Nullable AttributeInstance apothicCritChance(Player player) {
        return BuiltInRegistries.ATTRIBUTE.getHolder(APOTHIC_CRIT_CHANCE).map(player::getAttribute).orElse(null);
    }

    private HatchetFury() {}
}
