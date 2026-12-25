package justepicenchantments;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class WaxReclamation {
    public static final int MAX_LEVEL = 4;
    public static final float CHANCE_PER_LEVEL = 0.25f;

    private WaxReclamation() {}

    public static float chance(int level) {
        return Math.min(1f, level * CHANCE_PER_LEVEL);
    }

    // lowest so protection mods have had their say first
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onToolUse(BlockEvent.BlockToolModificationEvent event) {
        if (event.isSimulated() || event.getItemAbility() != ItemAbilities.AXE_WAX_OFF || event.getLevel().isClientSide()) return;
        var context = event.getContext();
        var level = context.getLevel();
        int enchantment = ModEnchantments.level(level.registryAccess(), ModEnchantments.WAX_RECLAMATION, event.getHeldItemStack(), Integer.MAX_VALUE);
        if (enchantment <= 0) return;
        // a result from another listener or else from the block itself and either means the scrape happens
        var state = event.getState();
        var result = event.getFinalState() != state ? event.getFinalState()
                : state.getBlock().getToolModifiedState(state, context, ItemAbilities.AXE_WAX_OFF, true);
        if (result == null || result == state) return;
        if (level.getRandom().nextFloat() < chance(enchantment))
            Block.popResourceFromFace(level, event.getPos(), context.getClickedFace(), new ItemStack(Items.HONEYCOMB));
    }
}
