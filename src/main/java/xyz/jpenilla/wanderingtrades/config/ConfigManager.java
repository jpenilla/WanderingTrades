package xyz.jpenilla.wanderingtrades.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.kyori.adventure.text.ComponentLike;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.WanderingTrades;

@NullMarked
public final class ConfigManager {
    private static final String TRADES_DIR = "trades";
    private static final String LANG_DIR = "lang";
    private static final List<String> EXAMPLE_TRADE_CONFIGS = List.of("example", "microblocks", "hermitheads");

    private final WanderingTrades plugin;
    private final Map<String, TradeConfig> tradeConfigs = new ConcurrentHashMap<>();
    private @Nullable Config config;
    private @Nullable PlayerHeadConfig playerHeadConfig;

    public ConfigManager(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    /**
     * Loads every config, replacing any loaded before.
     */
    public void load() {
        this.config = Config.load(this.plugin);
        this.loadMessages();
        this.playerHeadConfig = PlayerHeadConfig.load(this.plugin);
        this.loadTradeConfigs();
    }

    public Config config() {
        return Objects.requireNonNull(this.config, "config");
    }

    public Map<String, TradeConfig> tradeConfigs() {
        return Collections.unmodifiableMap(this.tradeConfigs);
    }

    public PlayerHeadConfig playerHeadConfig() {
        return Objects.requireNonNull(this.playerHeadConfig, "playerHeadConfig");
    }

    /**
     * Why a name can't be used for a new trade config, or null if it can.
     */
    public @Nullable ComponentLike newTradeConfigNameError(final String name) {
        if (name.isEmpty()) {
            return Messages.MESSAGE_EMPTY_INPUT;
        }
        // Commands read a config name as a single word
        if (name.contains(" ")) {
            return Messages.MESSAGE_NO_SPACES;
        }
        // Config names are file names, where slashes separate directories
        if (name.contains("/") || name.contains("\\")) {
            return Messages.MESSAGE_NO_SLASHES;
        }
        // Names differing only in case would share a file on some systems
        if (this.tradeConfigs.keySet().stream().anyMatch(name::equalsIgnoreCase)) {
            return Messages.MESSAGE_CREATE_UNIQUE;
        }
        return null;
    }

    /**
     * Creates and loads a trade config without any trades, leaving other configs as they are.
     *
     * @throws IllegalArgumentException if the name has a {@link #newTradeConfigNameError}
     * @throws IOException if the file can't be created, including when the name isn't valid for the file system
     */
    public void createTradeConfig(final String name) throws IOException {
        if (this.newTradeConfigNameError(name) != null) {
            throw new IllegalArgumentException("Invalid trade config name: " + name);
        }
        final Path path;
        try {
            path = this.plugin.getDataPath().resolve(TRADES_DIR).resolve(name + ".yml");
        } catch (final InvalidPathException ex) {
            throw new IOException(ex);
        }
        try (final InputStream blank = Objects.requireNonNull(this.plugin.getResource(TRADES_DIR + "/blank.yml"))) {
            Files.copy(blank, path);
        }
        this.tradeConfigs.put(name, TradeConfig.load(this.plugin, path));
    }

    /**
     * Deletes a trade config, leaving other configs as they are.
     */
    public void deleteTradeConfig(final TradeConfig tradeConfig) throws IOException {
        // The name may since belong to another instance, after a reload or a new config with the same name
        if (this.tradeConfigs.get(tradeConfig.configName()) != tradeConfig) {
            return;
        }
        tradeConfig.delete();
        this.tradeConfigs.remove(tradeConfig.configName(), tradeConfig);
    }

    private void loadMessages() {
        final Path file = this.plugin.getDataPath().resolve(LANG_DIR).resolve(this.config().language() + ".yml");
        if (this.config().updateLang() || !Files.exists(file)) {
            try {
                this.plugin.saveResource(LANG_DIR + "/" + this.config().language() + ".yml", true);
            } catch (final IllegalArgumentException ex) {
                this.plugin.getSLF4JLogger().warn("Invalid/missing language file name");
            }
        }
        Messages.load(file, this.plugin.getSLF4JLogger());
    }

    private void loadTradeConfigs() {
        // Screens still showing the old instances can't save over the newly loaded files
        this.tradeConfigs.values().forEach(TradeConfig::detach);
        this.tradeConfigs.clear();

        final Path tradeConfigsDir = this.plugin.getDataPath().resolve(TRADES_DIR);
        try {
            Files.createDirectories(tradeConfigsDir);
        } catch (final IOException ex) {
            throw new UncheckedIOException("Failed to create directory '" + tradeConfigsDir + "'", ex);
        }

        if (listFiles(tradeConfigsDir).isEmpty()) {
            this.plugin.getSLF4JLogger().info("No trade configs found, copying example configs");
            for (final String name : EXAMPLE_TRADE_CONFIGS) {
                this.plugin.saveResource(TRADES_DIR + "/" + name + ".yml", false);
            }
        }

        for (final Path file : listFiles(tradeConfigsDir)) {
            // One broken config shouldn't stop the others from loading
            final TradeConfig tradeConfig;
            try {
                tradeConfig = TradeConfig.load(this.plugin, file);
            } catch (final IllegalStateException ex) {
                this.plugin.getSLF4JLogger().warn("Skipping trade config '{}'", file.getFileName(), ex);
                continue;
            }
            this.tradeConfigs.put(tradeConfig.configName(), tradeConfig);
        }
    }

    private static List<Path> listFiles(final Path dir) {
        try (final Stream<Path> files = Files.list(dir)) {
            return files.toList();
        } catch (final IOException ex) {
            throw new UncheckedIOException("Failed to list files in '" + dir + "'", ex);
        }
    }
}
