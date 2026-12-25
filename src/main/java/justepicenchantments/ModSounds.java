package justepicenchantments;

import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// own sound events reusing vanilla files so the client config can mute these alone
public final class ModSounds {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, JustEpicEnchantments.ID);

    // a cat hiss
    public static final DeferredHolder<SoundEvent, SoundEvent> SCAREDY_CAT_HISS = register("scaredy_cat_hiss");
    // the heavy ground slam of the mace
    public static final DeferredHolder<SoundEvent, SoundEvent> SHOCKWAVE = register("shockwave");

    // switch order in the client config where new ones go at the end
    public static final List<DeferredHolder<SoundEvent, SoundEvent>> ALL = List.of(SCAREDY_CAT_HISS, SHOCKWAVE);

    static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(JustEpicEnchantments.id(name)));
    }

    private ModSounds() {}
}
