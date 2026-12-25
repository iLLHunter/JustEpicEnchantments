package justepicenchantments;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.Nullable;

final class AxeHits {
    @Nullable
    static ServerPlayer claim(PlayerInteractEvent.LeftClickBlock event) {
        var player = event.getEntity();
        var level = event.getLevel();
        var pos = event.getPos();
        // a client cancel stops mining while the click still reaches the server
        if (level.isClientSide) {
            event.setCanceled(true);
            justepicenchantments.client.AxeHitClient.afterHit();
            return null;
        }
        var serverPlayer = (ServerPlayer) player;
        if (player.blockActionRestricted(level, pos, serverPlayer.gameMode.getGameModeForPlayer()) || !level.mayInteract(player, pos)
                || !player.canInteractWithBlock(pos, 1.0)) return null;
        event.setCanceled(true);
        return serverPlayer;
    }

    static boolean starts(PlayerInteractEvent.LeftClickBlock event) {
        return event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START;
    }

    private AxeHits() {}
}
