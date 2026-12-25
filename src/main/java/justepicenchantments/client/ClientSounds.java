package justepicenchantments.client;

import justepicenchantments.JustEpicEnchantments;
import justepicenchantments.config.JeeClientConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID, value = Dist.CLIENT)
public final class ClientSounds {
    @SubscribeEvent
    static void onPlaySound(PlaySoundEvent event) {
        var sound = event.getSound();
        if (sound == null) return;
        var id = sound.getLocation();
        if (id.getNamespace().equals(JustEpicEnchantments.ID) && !JeeClientConfig.soundEnabled(id.getPath())) event.setSound(null);
    }

    private ClientSounds() {}
}
