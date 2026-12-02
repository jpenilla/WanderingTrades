package xyz.jpenilla.wanderingtrades.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.WanderingTrades;

@NullMarked
public final class TradeConfig extends PluginConfig {
    private static final String TRADES = "trades";

    private final String configName;
    private boolean randomized;
    private boolean enabled;
    /** Set if randomized, and otherwise only kept to be written back. */
    private @Nullable RandomAmount randomAmount;
    /** Replaced rather than changed, so that it can be read from any thread. */
    private volatile Trades trades;
    private double chance;
    private boolean invincible;
    private @Nullable String customName;
    private boolean disableHeroOfTheVillageGifts;
    private volatile boolean detached;

    private TradeConfig(
        final WanderingTrades plugin,
        final Path file
    ) {
        super(plugin, file);
        this.configName = file.getFileName().toString().replaceFirst("\\.yml$", "");
        this.trades = this.readTrades();
        this.randomized = this.config.getBoolean(Fields.randomized);
        this.randomAmount = this.readRandomAmount();
        this.enabled = this.config.getBoolean(Fields.enabled);
        this.chance = this.config.getDouble(Fields.chance);
        this.invincible = this.config.getBoolean(Fields.invincible, false);
        this.customName = this.config.getString(Fields.customName, null);
        this.disableHeroOfTheVillageGifts = this.config.getBoolean(Fields.disableHeroOfTheVillageGifts, false);
    }

    /**
     * Saves, unless {@linkplain #detached() detached}.
     */
    @Override
    public synchronized void save() {
        if (this.detached) {
            return;
        }
        super.save();
    }

    /**
     * Writes the settings and the trades modified since the last save, and removes trades which no longer exist. The
     * rest are left as they are in the file, as they may be written by hand.
     */
    @Override
    protected void write() {
        final ConfigurationSection section = this.getTradeSection();
        final Map<String, StoredTrade> stored = this.trades.stored();
        for (final String name : section.getKeys(false)) {
            if (!stored.containsKey(name)) {
                section.set(name, null);
            }
        }
        final Map<String, StoredTrade> saved = new HashMap<>();
        stored.forEach((name, trade) -> {
            if (trade.modified()) {
                this.writeTrade(name, Objects.requireNonNull(trade.recipe()));
            }
            saved.put(name, new StoredTrade(trade.recipe(), false));
        });
        this.trades = Trades.of(saved);

        this.config.set(Fields.enabled, this.enabled);
        this.config.set(Fields.randomized, this.randomized);
        this.config.set(Fields.invincible, this.invincible);
        // An amount which wasn't valid stays as it was
        if (this.randomAmount != null) {
            this.config.set(Fields.randomAmount, this.randomAmount.toString());
        }
        this.config.set(Fields.chance, this.chance);
        this.config.set(Fields.customName, this.customName);
        this.config.set(Fields.disableHeroOfTheVillageGifts, this.disableHeroOfTheVillageGifts);
    }

    /**
     * Whether this config was deleted or reloaded, after which it no longer saves. Screens opened before then have to
     * check for this.
     */
    public boolean detached() {
        return this.detached;
    }

    /**
     * Stops this config from saving, as its file now belongs to another instance or to nothing.
     */
    void detach() {
        this.detached = true;
    }

    /**
     * Deletes this config's file, then {@linkplain #detach() detaches} it so that screens still showing it can't bring
     * it back.
     */
    void delete() throws IOException {
        Files.deleteIfExists(this.file());
        this.detach();
    }

    public synchronized void deleteTrade(final String tradeName) {
        final Map<String, StoredTrade> stored = new HashMap<>(this.trades.stored());
        stored.remove(tradeName);
        this.trades = Trades.of(stored);
        this.save();
    }

    /**
     * Adds or updates a trade. A trade being renamed is removed from its old name in the same save.
     */
    public synchronized void setTrade(
        final String tradeName,
        final @Nullable String oldName,
        final int maxUses,
        final boolean experienceReward,
        final ItemStack i1,
        final @Nullable ItemStack i2,
        final ItemStack result
    ) {
        final Map<String, StoredTrade> stored = new HashMap<>(this.trades.stored());
        if (oldName != null) {
            stored.remove(oldName);
        }
        final MerchantRecipe trade = trade(result.clone(), maxUses, experienceReward, i1.clone(), i2 == null ? null : i2.clone());
        stored.put(tradeName, new StoredTrade(trade, true));
        this.trades = Trades.of(stored);
        this.save();
    }

    /**
     * Writes a trade, replacing whatever was under its name, but keeping its place in the file.
     */
    private void writeTrade(final String name, final MerchantRecipe trade) {
        final String prefix = TRADES + "." + name + ".";
        this.config.createSection(TRADES + "." + name);
        final List<ItemStack> ingredients = trade.getIngredients();
        this.config.set(prefix + "maxUses", trade.getMaxUses());
        this.config.set(prefix + "experienceReward", trade.hasExperienceReward());
        ItemStackSerialization.writeOrRemove(this.config, prefix + "result", trade.getResult());
        ItemStackSerialization.writeOrRemove(this.config, prefix + "ingredients.1", ingredients.get(0));
        if (ingredients.size() > 1) {
            ItemStackSerialization.writeOrRemove(this.config, prefix + "ingredients.2", ingredients.get(1));
        }
    }

    private static MerchantRecipe trade(
        final ItemStack result,
        final int maxUses,
        final boolean experienceReward,
        final ItemStack ingredientOne,
        final @Nullable ItemStack ingredientTwo
    ) {
        final MerchantRecipe trade = new MerchantRecipe(result, 0, maxUses, experienceReward);
        trade.addIngredient(ingredientOne);
        if (ingredientTwo != null) {
            trade.addIngredient(ingredientTwo);
        }
        return trade;
    }

    private ConfigurationSection getTradeSection() {
        ConfigurationSection section = this.config.getConfigurationSection(TRADES);
        if (section == null) {
            section = this.config.createSection(TRADES);
        }
        return section;
    }

    /**
     * Reads the amount, which is required if randomized, and otherwise ignored if invalid as it's unused.
     */
    private @Nullable RandomAmount readRandomAmount() {
        final String value = this.config.getString(Fields.randomAmount);
        if (value == null) {
            if (this.randomized) {
                throw new IllegalStateException("Missing " + Fields.randomAmount + " in " + this.fileName() + ", which is randomized");
            }
            return null;
        }
        try {
            return RandomAmount.parse(value);
        } catch (final IllegalArgumentException ex) {
            if (this.randomized) {
                throw new IllegalStateException("Invalid " + Fields.randomAmount + " in " + this.fileName(), ex);
            }
            return null;
        }
    }

    private Trades readTrades() {
        final Map<String, StoredTrade> stored = new HashMap<>();
        for (final String key : this.getTradeSection().getKeys(false)) {
            stored.put(key, new StoredTrade(this.readTrade(key), false));
        }
        return Trades.of(stored);
    }

    private @Nullable MerchantRecipe readTrade(final String key) {
        final String prefix = TRADES + "." + key + ".";

        // Missing or 0 means 1, as a trade with no uses could never be made
        int maxUses = 1;
        if (this.config.getInt(prefix + "maxUses") != 0) {
            maxUses = this.config.getInt(prefix + "maxUses");
        }

        final ItemStack result = ItemStackSerialization.read(this.config, prefix + "result", this.plugin.getSLF4JLogger());
        if (result == null) {
            this.plugin.getSLF4JLogger().warn("Failed to read trade '{}', missing/invalid result item", prefix);
            return null;
        }
        final ItemStack ingredientOne = ItemStackSerialization.read(this.config, prefix + "ingredients.1", this.plugin.getSLF4JLogger());
        if (ingredientOne == null) {
            this.plugin.getSLF4JLogger().warn("Failed to read trade '{}', missing/invalid first ingredient", prefix);
            return null;
        }
        return trade(
            result,
            maxUses,
            this.config.getBoolean(prefix + "experienceReward"),
            ingredientOne,
            ItemStackSerialization.read(this.config, prefix + "ingredients.2", this.plugin.getSLF4JLogger())
        );
    }

    /**
     * Picks trades at random, offering each once before any is offered again.
     */
    private List<MerchantRecipe> pickTrades(final Collection<MerchantRecipe> trades, final int amount) {
        // There'd be nothing to fill the list with
        if (trades.isEmpty()) {
            return List.of();
        }
        final List<MerchantRecipe> shuffled = new ArrayList<>(trades);
        final List<MerchantRecipe> picked = new ArrayList<>(amount);
        while (picked.size() < amount) {
            Collections.shuffle(shuffled);
            picked.addAll(shuffled.subList(0, Math.min(shuffled.size(), amount - picked.size())));
        }
        return picked;
    }

    public MerchantRecipe getTrade(final String name) {
        return Objects.requireNonNull(this.trades.byName().get(name));
    }

    /**
     * The trades which could be read, by name, sorted.
     */
    public Map<String, MerchantRecipe> tradesByName() {
        return this.trades.byName();
    }

    /**
     * The trades to give a trader, regardless of whether this config is {@linkplain #enabled() enabled}, which only
     * decides whether natural traders can get them.
     */
    public List<MerchantRecipe> getTrades() {
        final Collection<MerchantRecipe> allTrades = this.trades.byName().values();
        final RandomAmount amount = this.randomAmount();
        return new ArrayList<>(amount == null ? allTrades : this.pickTrades(allTrades, amount.pick()));
    }

    public String configName() {
        return this.configName;
    }

    public boolean enabled() {
        return this.enabled;
    }

    /**
     * How many trades to pick, or null if all of them are offered.
     */
    public @Nullable RandomAmount randomAmount() {
        return this.randomized ? this.randomAmount : null;
    }

    public double chance() {
        return this.chance;
    }

    public boolean invincible() {
        return this.invincible;
    }

    /**
     * The custom name as written, which may be one of the values meaning there's none.
     *
     * @see #displayName()
     */
    public @Nullable String customName() {
        return this.customName;
    }

    /**
     * The name for traders and trade menus using this config, or null if there's none. Blank and {@code NONE} mean
     * there's none, as well as there being no value.
     */
    public @Nullable String displayName() {
        final String name = this.customName;
        return name == null || name.isBlank() || name.equalsIgnoreCase("NONE") ? null : name;
    }

    public boolean disableHeroOfTheVillageGifts() {
        return this.disableHeroOfTheVillageGifts;
    }


    public void enabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Sets how many trades to pick, or null to offer all of them, which keeps the previous amount in the file.
     */
    public void randomAmount(final @Nullable RandomAmount randomAmount) {
        this.randomized = randomAmount != null;
        if (randomAmount != null) {
            this.randomAmount = randomAmount;
        }
    }

    public void chance(double chance) {
        this.chance = chance;
    }

    public void invincible(boolean invincible) {
        this.invincible = invincible;
    }

    public void customName(@Nullable String customName) {
        this.customName = customName;
    }

    public void disableHeroOfTheVillageGifts(boolean disableHeroOfTheVillageGifts) {
        this.disableHeroOfTheVillageGifts = disableHeroOfTheVillageGifts;
    }

    /**
     * Loads a trade config.
     *
     * @throws IllegalStateException if the file can't be read or isn't valid YAML
     */
    public static TradeConfig load(final WanderingTrades plugin, final Path file) {
        return new TradeConfig(plugin, file);
    }

    /**
     * A trade in the file.
     *
     * @param recipe the trade, or null if it couldn't be read, in which case it's only kept so that saving doesn't
     *     remove it
     * @param modified whether it was set since the last save, so has to be written
     */
    private record StoredTrade(@Nullable MerchantRecipe recipe, boolean modified) {}

    /**
     * The stored trades, along with those which could be read by name, sorted.
     */
    private record Trades(Map<String, StoredTrade> stored, Map<String, MerchantRecipe> byName) {
        static Trades of(final Map<String, StoredTrade> stored) {
            final Map<String, MerchantRecipe> byName = new TreeMap<>();
            stored.forEach((name, trade) -> {
                if (trade.recipe() != null) {
                    byName.put(name, trade.recipe());
                }
            });
            return new Trades(Map.copyOf(stored), Collections.unmodifiableMap(byName));
        }
    }

    public static final class Fields {
        public static final String randomized = "randomized";
        public static final String enabled = "enabled";
        public static final String randomAmount = "randomAmount";
        public static final String chance = "chance";
        public static final String invincible = "invincible";
        public static final String customName = "customName";
        public static final String disableHeroOfTheVillageGifts = "disableHeroOfTheVillageGifts";
    }
}
