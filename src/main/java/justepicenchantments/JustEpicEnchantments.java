package justepicenchantments;

import com.mojang.serialization.MapCodec;
import justepicenchantments.config.ConfigOrder;
import justepicenchantments.config.EnchantmentEnabledCondition;
import justepicenchantments.config.JeeClientConfig;
import justepicenchantments.config.JeeConfig;
import justepicenchantments.config.RecipeEnabledCondition;
import justepicenchantments.loot.FishingModifier;
import justepicenchantments.loot.PoisonPullerModifier;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(JustEpicEnchantments.ID)
public final class JustEpicEnchantments {
    public static final String ID = "justepicenchantments";

    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ID);
    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, ID);

    static {
        LOOT_MODIFIERS.register("fishing", () -> FishingModifier.CODEC);
        LOOT_MODIFIERS.register("poison_puller", () -> PoisonPullerModifier.CODEC);
        CONDITIONS.register("enchantment_enabled", () -> EnchantmentEnabledCondition.CODEC);
        CONDITIONS.register("recipe_enabled", () -> RecipeEnabledCondition.CODEC);
    }

    public JustEpicEnchantments(IEventBus modBus, ModContainer container) {
        LOOT_MODIFIERS.register(modBus);
        CONDITIONS.register(modBus);
        FearMe.register(modBus);
        AntiInvisibility.register(modBus);
        BleedingWounds.register(modBus);
        Clipless.register(modBus);
        ShellStrike.register(modBus);
        Wingless.register(modBus);
        Shockwave.register(modBus);
        Jointless.register(modBus);
        Shieldbreaker.register(modBus);
        ModSounds.register(modBus);
        Threatsense.register(modBus);
        ConfigOrder.register(container, ModConfig.Type.COMMON, JeeConfig.SPEC);
        ConfigOrder.register(container, ModConfig.Type.CLIENT, JeeClientConfig.SPEC);
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(ScuteLooting::registerDispenserBehavior));
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
}
