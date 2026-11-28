package xyz.jpenilla.wanderingtrades.config;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.WanderingTrades;

/**
 * A YAML file in the plugin's data folder, read into fields and written back from them.
 *
 * <p>The file is loaded on construction, so subclasses read their fields from {@link #config} in their constructors.
 * Reloading means constructing a new instance. Subclasses write their fields back to {@link #config} in
 * {@link #write}.</p>
 */
@NullMarked
public abstract class PluginConfig {
    protected final WanderingTrades plugin;
    protected final YamlConfiguration config = new YamlConfiguration();
    private final Path file;

    /**
     * @throws IllegalStateException if the file can't be read or isn't valid YAML
     */
    protected PluginConfig(final WanderingTrades plugin, final Path file) {
        this.plugin = plugin;
        this.file = file;
        try {
            this.config.load(file.toFile());
        } catch (final IOException | InvalidConfigurationException ex) {
            throw new IllegalStateException("Failed to load config '" + this.fileName() + "'", ex);
        }
    }

    /**
     * Writes the values, then saves the file. Failing to save is logged.
     */
    public void save() {
        this.write();
        try {
            this.config.save(this.file.toFile());
        } catch (final IOException ex) {
            this.plugin.getSLF4JLogger().warn("Failed to save config '{}'", this.fileName(), ex);
        }
    }

    /**
     * Writes the values to {@link #config}.
     */
    protected abstract void write();

    protected void set(final String path, final @Nullable Object value) {
        this.config.set(path, value);
    }

    protected final Path file() {
        return this.file;
    }

    /**
     * The config's file, relative to the plugin's data folder, with forward slashes whatever the operating system.
     */
    public final String fileName() {
        final List<String> parts = new ArrayList<>();
        for (final Path part : this.plugin.getDataPath().relativize(this.file)) {
            parts.add(part.toString());
        }
        return String.join("/", parts);
    }
}
