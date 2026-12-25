package justepicenchantments.loot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import justepicenchantments.JustEpicEnchantments;
import justepicenchantments.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class DragonBooks {
    private static final Map<EnderDragon, List<ItemStack>> HELD = new WeakHashMap<>();

    // vanilla rolls the drops at the killing blow in mid air where a book would fall into the void or through the exit portal
    @SubscribeEvent
    static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof EnderDragon dragon) || !(dragon.level() instanceof ServerLevel level) || level.getDragonFight() == null) return;
        var held = new ArrayList<ItemStack>();
        event.getDrops().removeIf(item -> isBook(item.getItem()) && held.add(item.getItem()));
        if (!held.isEmpty()) HELD.computeIfAbsent(dragon, d -> new ArrayList<>()).addAll(held);
    }

    // the dragon removes itself at the end of its death animation inside its own tick once the egg is placed
    @SubscribeEvent
    static void onTick(EntityTickEvent.Post event) {
        if (HELD.isEmpty() || !(event.getEntity() instanceof EnderDragon dragon) || dragon.getRemovalReason() != Entity.RemovalReason.KILLED) return;
        var held = HELD.remove(dragon);
        if (held == null || !(dragon.level() instanceof ServerLevel level)) return;
        var top = portalTop(level, dragon);
        for (var stack : held) {
            var item = new ItemEntity(level, top.getX() + 0.5, top.getY(), top.getZ() + 0.5, stack, 0, 0, 0);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }
    }

    public static BlockPos portalTop(ServerLevel level, EnderDragon dragon) {
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, EndPodiumFeature.getLocation(dragon.getFightOrigin()));
    }

    public static boolean isBook(ItemStack stack) {
        return stack.is(Items.ENCHANTED_BOOK) && stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY)
                .keySet().stream().anyMatch(e -> e.is(ModEnchantments.ANTI_ARCANUM_DRACO));
    }

    private DragonBooks() {}
}
