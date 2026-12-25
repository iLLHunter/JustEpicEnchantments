package justepicenchantments;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.living.LivingSwapItemsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class Shieldbreaker {
    public static final int MAX_LEVEL = 3;
    // 10 seconds per level from the disable with the first 5 overlapping the 100 tick vanilla shield cooldown
    public static final int TICKS_PER_LEVEL = 200;

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, JustEpicEnchantments.ID);
    public static final DeferredHolder<MobEffect, MobEffect> EFFECT = EFFECTS.register("shieldbreaker", ShieldbreakerEffect::new);

    private static final Map<Player, Hands> HANDS = new WeakHashMap<>();

    private record Hands(int selected, ItemStack main, ItemStack off) {
        static Hands of(Player player) {
            return new Hands(player.getInventory().selected, player.getMainHandItem(), player.getOffhandItem());
        }
    }

    private Shieldbreaker() {}

    static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }

    public static int durationTicks(int level) {
        return Math.min(level, MAX_LEVEL) * TICKS_PER_LEVEL;
    }

    public static boolean isShield(ItemStack stack) {
        return !stack.isEmpty() && stack.canPerformAction(ItemAbilities.SHIELD_BLOCK);
    }

    public static boolean active(LivingEntity entity) {
        return entity.hasEffect(EFFECT);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    static void onBlockWhileBroken(LivingShieldBlockEvent event) {
        if (event.getBlocked() && active(event.getEntity())) event.setBlocked(false);
    }

    // the vanilla cooldown sits on the one shield item so a swapped in modded shield would block at once
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onBlocked(LivingShieldBlockEvent event) {
        var blocker = event.getEntity();
        var source = event.getDamageSource();
        if (!event.getBlocked() || blocker.level().isClientSide || source.is(DamageTypeTags.IS_PROJECTILE)) return;
        if (!(source.getDirectEntity() instanceof LivingEntity attacker) || !attacker.canDisableShield()) return;
        int level = ModEnchantments.level(attacker.registryAccess(), ModEnchantments.SHIELDBREAKER, attacker.getMainHandItem(), MAX_LEVEL);
        if (level <= 0) return;
        blocker.addEffect(new MobEffectInstance(EFFECT, durationTicks(level), level - 1), attacker);
    }

    @SubscribeEvent
    static void onStartUsing(LivingEntityUseItemEvent.Start event) {
        if (isShield(event.getItem()) && active(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    static void onSwapHands(LivingSwapItemsEvent.Hands event) {
        if (!active(event.getEntity()) || !isShield(event.getItemSwappedToMainHand()) && !isShield(event.getItemSwappedToOffHand())) return;
        event.setCanceled(true);
        if (event.getEntity() instanceof ServerPlayer player) refuse(player);
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!active(player)) {
            HANDS.remove(player);
            return;
        }
        var last = HANDS.get(player);
        if (last == null) {
            HANDS.put(player, Hands.of(player));
            return;
        }
        var inventory = player.getInventory();
        var off = player.getOffhandItem();
        if (isShield(off) && off != last.off()) {
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            stow(player, off, -1);
            refuse(player);
        }
        var main = player.getMainHandItem();
        if (isShield(main) && (inventory.selected != last.selected() || main != last.main())) {
            if (inventory.selected != last.selected() && Inventory.isHotbarSlot(last.selected())) {
                inventory.selected = last.selected();
                player.connection.send(new ClientboundSetCarriedItemPacket(last.selected()));
            } else {
                inventory.setItem(inventory.selected, ItemStack.EMPTY);
                stow(player, main, inventory.selected);
            }
            refuse(player);
        }
        HANDS.put(player, Hands.of(player));
    }

    private static void stow(Player player, ItemStack stack, int not) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.items.size(); slot++) {
            if (slot != not && inventory.items.get(slot).isEmpty()) {
                inventory.items.set(slot, stack);
                return;
            }
        }
        player.drop(stack, false);
    }

    private static void refuse(ServerPlayer player) {
        var effect = player.getEffect(EFFECT);
        player.displayClientMessage(Component.translatable("message.justepicenchantments.shieldbreaker", remaining(effect))
                .withStyle(ChatFormatting.RED), true);
    }

    public static String remaining(@Nullable MobEffectInstance effect) {
        int seconds = effect == null ? 0 : (effect.getDuration() + 19) / 20;
        return seconds >= 60 ? seconds / 60 + "m " + seconds % 60 + "s" : seconds + "s";
    }

    static final class ShieldbreakerEffect extends MobEffect {
        ShieldbreakerEffect() {
            super(MobEffectCategory.HARMFUL, 0x8A5A2B);
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            return true;
        }

        // a mob keeps a raised shield up on its own so the tick lowers it
        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            if (!entity.level().isClientSide && entity.isUsingItem() && isShield(entity.getUseItem())) entity.stopUsingItem();
            return true;
        }
    }
}
