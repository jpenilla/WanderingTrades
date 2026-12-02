package xyz.jpenilla.wanderingtrades.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.WanderingTrades;

/**
 * A {@link PluginConfig} with a default file in the plugin jar, at the same path as in the data folder. The default
 * supplies missing values, along with their comments.
 */
@NullMarked
public abstract class DefaultedPluginConfig extends PluginConfig {
    protected final YamlConfiguration defaults;

    /**
     * Copies the default file if there isn't one yet, then loads it. Once constructed, saving adds any values it's
     * missing.
     *
     * @throws IllegalStateException if the file can't be read or isn't valid YAML
     */
    protected DefaultedPluginConfig(final WanderingTrades plugin, final String resourcePath) {
        final Path file = plugin.getDataPath().resolve(resourcePath);
        if (!Files.exists(file)) {
            plugin.saveResource(resourcePath, false);
        }
        super(plugin, file);
        this.defaults = loadDefaults(plugin, resourcePath);
        this.config.setDefaults(this.defaults);
    }

    /**
     * Sets a value, copying the default's comments if the value is new.
     */
    @Override
    protected void set(final String path, final @Nullable Object value) {
        final boolean added = value != null && this.config.get(path, null) == null;
        super.set(path, value);
        if (!added) {
            return;
        }
        final List<String> comments = this.defaults.getComments(path);
        if (!comments.isEmpty()) {
            this.config.setComments(path, comments);
        }
        final List<String> inlineComments = this.defaults.getInlineComments(path);
        if (!inlineComments.isEmpty()) {
            this.config.setInlineComments(path, inlineComments);
        }
    }

    private static YamlConfiguration loadDefaults(final WanderingTrades plugin, final String resourcePath) {
        final InputStream stream = Objects.requireNonNull(
            plugin.getResource(resourcePath),
            () -> "Missing default config '" + resourcePath + "' in plugin jar"
        );
        try (final InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return YamlConfiguration.loadConfiguration(reader);
        } catch (final IOException ex) {
            throw new UncheckedIOException("Failed to read default config '" + resourcePath + "'", ex);
        }
    }
}
