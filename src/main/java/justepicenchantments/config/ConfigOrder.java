package justepicenchantments.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.core.io.ParsingMode;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.slf4j.Logger;

// neoforge appends new options at the end of an existing file so the file is put in order before it loads
// a custom spec could reorder it on load but config screens such as carbon config crash on those
public final class ConfigOrder {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static void register(ModContainer container, ModConfig.Type type, ModConfigSpec spec) {
        var name = container.getModId() + "-" + type.extension() + ".toml";
        restore(FMLPaths.CONFIGDIR.get().resolve(name), spec);
        container.registerConfig(type, spec, name);
    }

    public static void restore(Path file, ModConfigSpec spec) {
        if (!Files.isRegularFile(file)) return;
        var config = CommentedConfig.of(LinkedHashMap::new, TomlFormat.instance());
        try (var reader = Files.newBufferedReader(file)) {
            TomlFormat.instance().createParser().parse(reader, config, ParsingMode.REPLACE);
        } catch (IOException | ParsingException e) {
            // neoforge backs up and recreates a broken file
            return;
        }
        spec.correct(config);
        if (inOrder(spec.getSpec(), config)) return;
        reorder(spec.getSpec(), config);
        try {
            TomlFormat.instance().createWriter().write(config, file, WritingMode.REPLACE_ATOMIC);
        } catch (RuntimeException e) {
            LOGGER.warn("Couldn't put {} in order", file, e);
        }
    }

    // inOrder and reorder expect a corrected config
    private static boolean inOrder(UnmodifiableConfig spec, UnmodifiableConfig config) {
        if (!List.copyOf(config.valueMap().keySet()).equals(List.copyOf(spec.valueMap().keySet()))) return false;
        for (var entry : spec.valueMap().entrySet())
            if (entry.getValue() instanceof UnmodifiableConfig section
                    && !inOrder(section, (UnmodifiableConfig) config.valueMap().get(entry.getKey()))) return false;
        return true;
    }

    private static void reorder(UnmodifiableConfig spec, CommentedConfig config) {
        Map<String, Object> values = new LinkedHashMap<>();
        Map<String, String> comments = new HashMap<>();
        for (var entry : spec.valueMap().entrySet()) {
            var key = entry.getKey();
            var value = config.valueMap().get(key);
            if (entry.getValue() instanceof UnmodifiableConfig section && value instanceof CommentedConfig sub) reorder(section, sub);
            values.put(key, value);
            comments.put(key, config.getComment(key));
        }
        config.clear();
        config.clearComments();
        values.forEach((key, value) -> {
            config.set(List.of(key), value);
            var comment = comments.get(key);
            if (comment != null) config.setComment(List.of(key), comment);
        });
    }

    private ConfigOrder() {}
}
