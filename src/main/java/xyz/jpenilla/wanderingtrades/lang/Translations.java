package xyz.jpenilla.wanderingtrades.lang;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.minimessage.translation.MiniMessageTranslationStore;
import net.kyori.adventure.translation.GlobalTranslator;
import net.kyori.adventure.translation.Translator;
import net.kyori.adventure.util.TriState;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Registers the lang files with the server's translator, which translates {@link Messages} for each player.
 *
 * <p>The bundled files are always used as they are. To change messages, a file in {@value #OVERRIDES_DIR} replaces
 * the values of the keys it has, for its locale.</p>
 */
@NullMarked
public final class Translations {
    static final String KEY_PREFIX = "wanderingtrades.";
    private static final Key NAME = Key.key("wanderingtrades", "lang");
    private static final String BUNDLED_DIR = "lang";
    private static final String OVERRIDES_DIR = "lang-overrides";
    // Written by the build, listing the bundled files
    private static final String BUNDLED_LIST = BUNDLED_DIR + "/locales.list";
    private static final Locale FALLBACK = Locale.US;
    private static final ReloadableTranslator TRANSLATOR = new ReloadableTranslator();

    private Translations() {
    }

    /**
     * Loads the translations, replacing any loaded before.
     */
    public static void load(final JavaPlugin plugin) {
        final Map<Locale, Map<String, String>> translations = new HashMap<>();
        for (final String name : bundled(plugin)) {
            final String path = BUNDLED_DIR + "/" + name + ".yml";
            try (InputStream stream = Objects.requireNonNull(plugin.getResource(path), path);
                 Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                read(YamlConfiguration.loadConfiguration(reader), translations.computeIfAbsent(locale(name), _ -> new HashMap<>()));
            } catch (final IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }
        final Path overrides = plugin.getDataPath().resolve(OVERRIDES_DIR);
        if (Files.isDirectory(overrides)) {
            try (Stream<Path> files = Files.list(overrides)) {
                for (final Path file : (Iterable<Path>) files::iterator) {
                    final String fileName = file.getFileName().toString();
                    if (!fileName.endsWith(".yml")) {
                        continue;
                    }
                    final Locale locale = Translator.parseLocale(fileName.substring(0, fileName.length() - ".yml".length()));
                    if (locale == null) {
                        plugin.getSLF4JLogger().warn("Ignoring {}, as its name isn't a locale like en_US", file);
                        continue;
                    }
                    read(YamlConfiguration.loadConfiguration(file.toFile()), translations.computeIfAbsent(locale, _ -> new HashMap<>()));
                }
            } catch (final IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }
        // A player's locale falls back to its language, so de_AT uses de_DE before the fallback
        for (final Map.Entry<Locale, Map<String, String>> entry : List.copyOf(translations.entrySet())) {
            translations.putIfAbsent(Locale.of(entry.getKey().getLanguage()), entry.getValue());
        }

        final MiniMessageTranslationStore store = MiniMessageTranslationStore.create(NAME);
        store.defaultLocale(FALLBACK);
        translations.forEach(store::registerAll);
        TRANSLATOR.store = store;
        // Does nothing if it's already registered
        GlobalTranslator.translator().addSource(TRANSLATOR);
    }

    /**
     * Unregisters the translations, as the server's translator outlives the plugin.
     */
    public static void unload() {
        GlobalTranslator.translator().removeSource(TRANSLATOR);
    }

    private static List<String> bundled(final JavaPlugin plugin) {
        try (InputStream stream = Objects.requireNonNull(plugin.getResource(BUNDLED_LIST), BUNDLED_LIST);
             Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
             BufferedReader lines = new BufferedReader(reader)) {
            return lines.lines().filter(line -> !line.isBlank()).toList();
        } catch (final IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private static Locale locale(final String name) {
        return Objects.requireNonNull(Translator.parseLocale(name), name);
    }

    private static void read(final YamlConfiguration config, final Map<String, String> into) {
        for (final String key : config.getKeys(true)) {
            if (config.isString(key)) {
                into.put(KEY_PREFIX + key, Objects.requireNonNull(config.getString(key)));
            }
        }
    }

    /**
     * Adventure compares translation stores only by name, and the server's translator keeps its sources in a set, so a
     * new store can't be added while the old one is registered. Removing the old one first would leave a moment without
     * translations. Instead, this stays registered while the plugin is enabled, and reloading swaps the store it uses.
     */
    private static final class ReloadableTranslator implements Translator {
        private volatile @Nullable MiniMessageTranslationStore store;

        private MiniMessageTranslationStore store() {
            return Objects.requireNonNull(this.store, "Translations not loaded");
        }

        @Override
        public Key name() {
            return NAME;
        }

        @Override
        public TriState hasAnyTranslations() {
            return this.store().hasAnyTranslations();
        }

        @Override
        public boolean canTranslate(final String key, final Locale locale) {
            return this.store().canTranslate(key, locale);
        }

        @Override
        public @Nullable MessageFormat translate(final String key, final Locale locale) {
            return this.store().translate(key, locale);
        }

        @Override
        public @Nullable Component translate(final TranslatableComponent component, final Locale locale) {
            return this.store().translate(component, locale);
        }
    }
}
