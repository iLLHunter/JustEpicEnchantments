package justepicenchantments;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class Webcleaver {
    public static final TagKey<Block> CUTS = TagKey.create(Registries.BLOCK, JustEpicEnchantments.id("webcleaver_cuts"));
    // past the 4.5 block interaction range so any web the wielder can click is cut
    public static final double REACH = 5.0;
    // client thread while the crosshair pick runs again past webs
    private static final ThreadLocal<Boolean> SEEING_THROUGH = ThreadLocal.withInitial(() -> false);

    public static boolean holds(Player player) {
        return ModEnchantments.on(player, ModEnchantments.WEBCLEAVER, player.getMainHandItem());
    }

    public static int swing(ServerPlayer player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || player.isSpectator() || !holds(player)) return 0;
        var level = player.serverLevel();
        var gameMode = player.gameMode.getGameModeForPlayer();
        var box = player.getBoundingBox().inflate(REACH);
        int cut = 0;
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                Mth.floor(box.maxX - 1.0E-7), Mth.floor(box.maxY - 1.0E-7), Mth.floor(box.maxZ - 1.0E-7))) {
            BlockState state = level.getBlockState(pos);
            if (!state.is(CUTS) || player.blockActionRestricted(level, pos, gameMode) || !level.mayInteract(player, pos)) continue;
            if (CommonHooks.fireBlockBreak(level, gameMode, player, pos, state).isCanceled()) continue;
            if (level.destroyBlock(pos.immutable(), false, player)) cut++;
        }
        return cut;
    }

    // reach mods can put a web past the swing area and mining it would drop string
    @SubscribeEvent
    static void onDrops(BlockDropsEvent event) {
        if (event.getState().is(CUTS) && event.getBreaker() instanceof Player player && holds(player)) event.getDrops().clear();
    }

    public static boolean seeingThrough() {
        return SEEING_THROUGH.get();
    }

    public static void seeThrough(boolean on) {
        SEEING_THROUGH.set(on);
    }

    private Webcleaver() {}
}
