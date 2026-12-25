package justepicenchantments.config;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import justepicenchantments.ModEnchantments;
import justepicenchantments.compat.Integration;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class JeeConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue DISABLE_WOLF_ARMOR_ANVIL_ENCHANTING;
    public static final Map<Integration, ModConfigSpec.BooleanValue> DISABLE_ALL_RECIPES = new EnumMap<>(Integration.class);
    private static final Map<String, ModConfigSpec.BooleanValue> DISABLE = new LinkedHashMap<>();
    private static final Map<Integration, Map<String, ModConfigSpec.BooleanValue>> DISABLE_RECIPE = new EnumMap<>(Integration.class);

    static {
        var builder = new ModConfigSpec.Builder();
        // other options go here each in its own section since toml writes loose top level options before every section

        builder.comment("Switch off things this mod changes that aren't enchantments. Applies on the next world load or /reload.")
                .push("features");
        DISABLE_WOLF_ARMOR_ANVIL_ENCHANTING = builder
                .comment("Wolf armor stops taking Unbreaking and other enchantments from an anvil, as in vanilla.",
                        "Best Friend and Hexless still go on it; they have their own switches below.")
                .define("disableWolfArmorAnvilEnchanting", false);
        builder.pop();

        builder.comment(
                "Switch enchantments off, grouped by the gear they go on.",
                "A disabled enchantment is removed from the game: no books, loot, trades, recipes or JEI entry, and items that had it",
                "lose it. Applies on the next world load or server restart.").push("enchantments");
        for (ModEnchantments.Gear gear : ModEnchantments.BY_GEAR) {
            for (ResourceKey<Enchantment> key : gear.enchantments()) {
                if (key == gear.enchantments().getFirst()) builder.comment(gear.heading());
                DISABLE.put(name(key), builder.define("disable" + camel(name(key)), false));
            }
        }
        builder.pop();

        for (Integration integration : Integration.values()) {
            builder.comment(
                    integration.displayName() + " recipes for this mod's enchantments. Do nothing unless that mod is installed.",
                    "A disabled recipe only removes that recipe; the enchantment stays. Applies on the next world load or server restart.")
                    .push(integration.id());
            DISABLE_ALL_RECIPES.put(integration, builder
                    .comment("Turns off every recipe below, whatever its own setting says.")
                    .define("disableAllRecipes", false));
            var switches = new LinkedHashMap<String, ModConfigSpec.BooleanValue>();
            for (ModEnchantments.Gear gear : ModEnchantments.BY_GEAR) {
                var made = gear.enchantments().stream().filter(Integration::makes).toList();
                for (ResourceKey<Enchantment> key : made) {
                    if (key == made.getFirst()) builder.comment(gear.heading());
                    switches.put(name(key), builder.define("disable" + camel(name(key)), false));
                }
            }
            DISABLE_RECIPE.put(integration, switches);
            builder.pop();
        }
        SPEC = builder.build();
    }

    private static String name(ResourceKey<Enchantment> key) {
        return key.location().getPath();
    }

    public static boolean enchantmentEnabled(String name) {
        var value = DISABLE.get(name);
        return value == null || !SPEC.isLoaded() || !value.get();
    }

    public static boolean recipeEnabled(Integration integration, String name) {
        if (!enchantmentEnabled(name)) return false;
        var value = DISABLE_RECIPE.get(integration).get(name);
        if (value == null) return false;
        return !SPEC.isLoaded() || !DISABLE_ALL_RECIPES.get(integration).get() && !value.get();
    }

    public static boolean wolfArmorAnvilEnchanting() {
        return !SPEC.isLoaded() || !DISABLE_WOLF_ARMOR_ANVIL_ENCHANTING.get();
    }

    public static String camel(String name) {
        var out = new StringBuilder();
        for (String part : name.split("_")) {
            if (!part.isEmpty()) out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return out.toString();
    }

    private JeeConfig() {}
}
