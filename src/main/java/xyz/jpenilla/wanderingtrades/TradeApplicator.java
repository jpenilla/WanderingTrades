package xyz.jpenilla.wanderingtrades;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.config.TradeConfig;
import xyz.jpenilla.wanderingtrades.util.NamespacedKeys;

@NullMarked
public final class TradeApplicator {
    private final WanderingTrades plugin;

    public TradeApplicator(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    public void maybeRefreshTrades(final AbstractVillager abstractVillager) {
        final PersistentDataContainer persistentDataContainer = abstractVillager.getPersistentDataContainer();
        final String configName = persistentDataContainer.get(NamespacedKeys.CONFIG_NAME, PersistentDataType.STRING);
        final boolean refreshNatural = persistentDataContainer.has(NamespacedKeys.REFRESH_NATURAL, PersistentDataType.STRING);
        if (configName == null && !refreshNatural) {
            return;
        }

        final long timeAtPreviousRefresh = persistentDataContainer.getOrDefault(NamespacedKeys.LAST_REFRESH, PersistentDataType.LONG, 0L);
        final long nextAllowedRefresh = timeAtPreviousRefresh + TimeUnit.MINUTES.toMillis(this.plugin.config().refreshCommandTradersMinutes());

        if (timeAtPreviousRefresh == 0L || System.currentTimeMillis() > nextAllowedRefresh) {
            if (configName != null) {
                final TradeConfig tradeConfig = this.plugin.configManager().tradeConfigs().get(configName);
                if (tradeConfig != null) {
                    abstractVillager.setRecipes(tradeConfig.getTrades());
                } else {
                    this.plugin.getSLF4JLogger().warn(
                        "Cannot refresh the trades of entity {}, as trade config '{}' does not exist",
                        abstractVillager.getUniqueId(),
                        configName
                    );
                }
            }
            if (refreshNatural && abstractVillager instanceof WanderingTrader wanderingTrader) {
                this.addTrades(wanderingTrader, true);
            }
            persistentDataContainer.set(NamespacedKeys.LAST_REFRESH, PersistentDataType.LONG, System.currentTimeMillis());
        }
    }

    public void addTrades(final WanderingTrader wanderingTrader) {
        this.addTrades(wanderingTrader, false);
    }

    private void addTrades(final WanderingTrader wanderingTrader, final boolean refresh) {
        this.addSelectedTrades(wanderingTrader, refresh, this.selectTrades());
    }

    private List<MerchantRecipe> selectTrades() {
        final List<MerchantRecipe> newTrades = new ArrayList<>();

        if (this.plugin.configManager().playerHeadConfig().playerHeadsFromServer() && randBoolean(this.plugin.configManager().playerHeadConfig().playerHeadsFromServerChance())) {
            newTrades.addAll(this.plugin.playerHeads().randomlySelectPlayerHeads());
        }

        final Collection<TradeConfig> configs = this.plugin.configManager().tradeConfigs().values();
        if (this.plugin.config().allowMultipleSets()) {
            for (final TradeConfig config : configs) {
                if (config.enabled() && randBoolean(config.chance())) {
                    newTrades.addAll(config.getTrades());
                }
            }
        } else {
            // Disabled configs still take part, so that their chance is of getting no custom trades
            final TradeConfig chosen = pickByChance(configs);
            if (chosen != null && chosen.enabled()) {
                newTrades.addAll(chosen.getTrades());
            }
        }

        return newTrades;
    }

    private void addSelectedTrades(
        final WanderingTrader wanderingTrader,
        final boolean refresh,
        final List<MerchantRecipe> newTrades
    ) {
        if (refresh) {
            if (!this.plugin.config().removeOriginalTrades()) {
                wanderingTrader.resetOffers();
                newTrades.addAll(wanderingTrader.getRecipes());
            }
        } else {
            newTrades.addAll(wanderingTrader.getRecipes());
        }
        wanderingTrader.setRecipes(newTrades);
    }

    /**
     * Picks a config, each weighted by its chance. Configs with no chance are never picked.
     */
    private static @Nullable TradeConfig pickByChance(final Collection<TradeConfig> configs) {
        final double total = configs.stream().mapToDouble(config -> Math.max(0, config.chance())).sum();
        if (total <= 0) {
            return null;
        }
        double remaining = ThreadLocalRandom.current().nextDouble(total);
        TradeConfig picked = null;
        for (final TradeConfig config : configs) {
            if (config.chance() <= 0) {
                continue;
            }
            picked = config;
            remaining -= config.chance();
            if (remaining < 0) {
                break;
            }
        }
        return picked;
    }

    private static boolean randBoolean(final double p) {
        return Math.random() < p;
    }
}
