package justepicenchantments.compat.sophisticatedstorage;

import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlockEntity;
import org.jetbrains.annotations.Nullable;

public final class SophisticatedChests {
    private static Method moveMyStacksFromMain;

    public static boolean isChest(BlockState state) {
        return state.getBlock() instanceof ChestBlock;
    }

    // join requirements sophisticated storage itself sets and all synced to clients
    public static boolean matching(BlockGetter level, BlockPos a, BlockPos b) {
        return level.getBlockEntity(a) instanceof ChestBlockEntity x && level.getBlockEntity(b) instanceof ChestBlockEntity y
                && x.isPacked() == y.isPacked() && x.getWoodType().equals(y.getWoodType())
                && x.getStorageWrapper().getMainColor() == y.getStorageWrapper().getMainColor()
                && x.getStorageWrapper().getAccentColor() == y.getStorageWrapper().getAccentColor();
    }

    // the result is a message key suffix
    @Nullable
    public static String refusal(Level level, BlockPos a, BlockPos b, boolean split) {
        if (!(level.getBlockEntity(a) instanceof ChestBlockEntity x) || !(level.getBlockEntity(b) instanceof ChestBlockEntity y)) return "linked";
        if (x.isLinkedStorage() || y.isLinkedStorage() || x.isPacked() || y.isPacked()) return "linked";
        // an open menu would lose or gain slots
        if (x.getOpenersCounter().getOpenerCount() > 0 || y.getOpenersCounter().getOpenerCount() > 0) return "open";
        // a join overwrites the upgrades of the main half with those of the other and sophisticated storage refuses that on placement too
        if (!split && !empty(x.getStorageWrapper().getUpgradeHandler()) && !empty(y.getStorageWrapper().getUpgradeHandler())) return "upgrades";
        return null;
    }

    // a sophisticated double chest keeps the items of the other half in the second slot range of the main half so they go back before the halves turn single
    public static void takeBackItems(Level level, BlockPos a, BlockPos b) {
        if (!(level.getBlockEntity(a) instanceof ChestBlockEntity x) || !(level.getBlockEntity(b) instanceof ChestBlockEntity y)) return;
        var secondary = x.isMainChest() ? y : x;
        try {
            if (moveMyStacksFromMain == null) {
                var method = ChestBlockEntity.class.getDeclaredMethod("moveMyStacksFromMain");
                method.setAccessible(true);
                moveMyStacksFromMain = method;
            }
            moveMyStacksFromMain.invoke(secondary);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Sophisticated Storage's chest no longer has moveMyStacksFromMain", e);
        }
    }

    public static void settle(Level level, BlockPos a, BlockPos b) {
        if (!(level.getBlockEntity(a) instanceof ChestBlockEntity x) || !(level.getBlockEntity(b) instanceof ChestBlockEntity y)) return;
        ChestBlock.normalizeDoubleChestControllerRegistration(level, a, b);
        for (var be : new ChestBlockEntity[] {x, y}) {
            if (be.isMainChest()) {
                be.removeFromController();
                be.tryToAddToController();
                be.getStorageWrapper().getUpgradeHandler().refreshUpgradeWrappers();
            }
            be.setChanged();
            level.sendBlockUpdated(be.getBlockPos(), be.getBlockState(), be.getBlockState(), 3);
        }
    }

    private static boolean empty(ItemStackHandler handler) {
        for (int slot = 0; slot < handler.getSlots(); slot++) if (!handler.getStackInSlot(slot).isEmpty()) return false;
        return true;
    }

    private SophisticatedChests() {}
}
