package justepicenchantments.client;

import java.util.List;
import justepicenchantments.JustEpicEnchantments;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID, value = Dist.CLIENT)
public final class EnchantmentTooltips {
    @SubscribeEvent
    static void onTooltip(ItemTooltipEvent event) {
        // enchantment descriptions reads the same desc keys so it takes over when installed
        if (ModList.get().isLoaded("enchdesc")) return;
        var stack = event.getItemStack();
        addDescriptions(event.getToolTip(), stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        addDescriptions(event.getToolTip(), stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY));
    }

    private static void addDescriptions(List<Component> lines, ItemEnchantments enchantments) {
        for (var entry : enchantments.entrySet()) {
            Holder<Enchantment> enchantment = entry.getKey();
            var key = enchantment.unwrapKey();
            if (key.isEmpty() || !key.get().location().getNamespace().equals(JustEpicEnchantments.ID)) continue;
            int index = lines.indexOf(Enchantment.getFullname(enchantment, entry.getIntValue()));
            if (index < 0) continue;
            var desc = Util.makeDescriptionId("enchantment", key.get().location()) + ".desc";
            lines.add(index + 1, Component.translatable(desc).withStyle(ChatFormatting.DARK_GRAY));
            if (I18n.exists(desc + ".2")) lines.add(index + 2, Component.translatable(desc + ".2").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private EnchantmentTooltips() {}
}
