package justepicenchantments.client;

import justepicenchantments.JustEpicEnchantments;
import justepicenchantments.mixin.client.MultiPlayerGameModeAccessor;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID, value = Dist.CLIENT)
public final class AxeHitClient {
    // the pause vanilla takes after a block breaks
    private static final int DELAY = 5;
    private static boolean held;

    // a held attack button would otherwise run straight on into mining the block or the one behind it
    public static void afterHit() {
        held = true;
        pause(Minecraft.getInstance());
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Pre event) {
        if (!held) return;
        var mc = Minecraft.getInstance();
        if (mc.options.keyAttack.isDown()) pause(mc);
        else held = false;
    }

    private static void pause(Minecraft mc) {
        if (mc.gameMode instanceof MultiPlayerGameModeAccessor gameMode) gameMode.justepicenchantments$setDestroyDelay(DELAY);
    }

    private AxeHitClient() {}
}
