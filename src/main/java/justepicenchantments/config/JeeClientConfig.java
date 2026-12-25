package justepicenchantments.config;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import justepicenchantments.ModSounds;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class JeeClientConfig {
    public static final int DEFAULT_BORDER_COLOR = 0xE33310;
    // neoforge probes the list with null which List.of rejects
    public static final List<String> SIDES = Collections.unmodifiableList(Arrays.asList("right", "left"));
    private static final Pattern COLOR = Pattern.compile("#[0-9A-Fa-f]{6}");

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue USE_BORDER_WARNING;
    public static final ModConfigSpec.BooleanValue USE_ICON_WARNING;
    public static final ModConfigSpec.ConfigValue<String> BORDER_WARNING_COLOR;
    public static final ModConfigSpec.ConfigValue<String> ICON_DISPLAY_SIDE;
    public static final ModConfigSpec.IntValue ICON_DISPLAY_POSITION;
    public static final ModConfigSpec.BooleanValue DISABLE_ALL_SOUNDS;
    private static final Map<String, ModConfigSpec.BooleanValue> DISABLE_SOUND = new LinkedHashMap<>();

    static {
        var builder = new ModConfigSpec.Builder();
        builder.comment("Threatsense's warnings while a mob targets you. Applies after a relaunch.").push("threatsense");
        USE_BORDER_WARNING = builder.comment("Glow along the edges of the screen, stronger as the mob gets closer.")
                .define("useBorderWarningForThreatsense", true);
        USE_ICON_WARNING = builder.comment("A warning icon at the side of the screen.")
                .define("useIconWarningForThreatsense", true);
        BORDER_WARNING_COLOR = builder.comment("Color of the glow and the icon, as #RRGGBB.")
                .define("borderWarningColor", "#E33310", value -> value instanceof String s && COLOR.matcher(s).matches());
        ICON_DISPLAY_SIDE = builder.comment("Which side of the screen the icon sits on: right or left.")
                .defineInList("setIconDisplaySide", "right", SIDES);
        ICON_DISPLAY_POSITION = builder.comment("How far up from the bottom of the screen the icon sits, in GUI pixels.")
                .defineInRange("setIconDisplayPosition", 55, 0, 4096);
        builder.pop();

        builder.comment("Sounds from this mod. Only changes what you hear.").push("sounds");
        DISABLE_ALL_SOUNDS = builder.comment("Turns off every sound from this mod, whatever the individual settings below say.")
                .define("disableAllSounds", false);
        for (var sound : ModSounds.ALL) {
            var name = sound.getId().getPath();
            DISABLE_SOUND.put(name, builder.define("disable" + JeeConfig.camel(name) + "Sound", false));
        }
        builder.pop();
        SPEC = builder.build();
    }

    public static ModConfigSpec.BooleanValue soundSwitch(String name) {
        return DISABLE_SOUND.get(name);
    }

    public static boolean soundEnabled(String name) {
        if (!SPEC.isLoaded()) return true;
        var value = DISABLE_SOUND.get(name);
        return !DISABLE_ALL_SOUNDS.get() && (value == null || !value.get());
    }

    public static boolean borderWarning() {
        return !SPEC.isLoaded() || USE_BORDER_WARNING.get();
    }

    public static boolean iconWarning() {
        return !SPEC.isLoaded() || USE_ICON_WARNING.get();
    }

    public static int borderColor() {
        return SPEC.isLoaded() ? parseColor(BORDER_WARNING_COLOR.get()) : DEFAULT_BORDER_COLOR;
    }

    public static boolean iconOnLeft() {
        return SPEC.isLoaded() && "left".equals(ICON_DISPLAY_SIDE.get());
    }

    public static int iconPosition() {
        return SPEC.isLoaded() ? ICON_DISPLAY_POSITION.get() : 55;
    }

    public static int parseColor(String value) {
        return value != null && COLOR.matcher(value).matches() ? Integer.parseInt(value.substring(1), 16) : DEFAULT_BORDER_COLOR;
    }

    private JeeClientConfig() {}
}
