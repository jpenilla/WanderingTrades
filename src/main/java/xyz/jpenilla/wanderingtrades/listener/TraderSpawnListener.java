package xyz.jpenilla.wanderingtrades.listener;

import org.bukkit.entity.WanderingTrader;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.persistence.PersistentDataType;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.TraderSpawnNotifier;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.MainConfig;
import xyz.jpenilla.wanderingtrades.util.NamespacedKeys;

/**
 * Gives naturally spawning traders their trades and notifies players of them, each if enabled.
 */
@NullMarked
public final class TraderSpawnListener implements Listener {
    private final WanderingTrades plugin;
    private final TraderSpawnNotifier notifier;

    public TraderSpawnListener(final WanderingTrades plugin) {
        this.plugin = plugin;
        this.notifier = new TraderSpawnNotifier(plugin);
    }

    @EventHandler(ignoreCancelled = true)
    public void onSpawn(final CreatureSpawnEvent event) {
        if (!(event.getEntity() instanceof final WanderingTrader trader) || !countsAsNatural(event, trader)) {
            return;
        }
        this.notifier.traderSpawning(trader);

        final MainConfig config = this.plugin.config();
        final boolean listed = config.traderWorldList().contains(trader.getWorld().getName());
        if (config.enabled() && listed == config.traderWorldWhitelist()) {
            this.plugin.tradeApplicator().addTrades(trader);
        }
    }

    /**
     * Whether a spawn counts as natural. Traders summoned with a config already have its trades, so they don't. Moving
     * to another world doesn't fire the event.
     */
    private static boolean countsAsNatural(final CreatureSpawnEvent event, final WanderingTrader trader) {
        return event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.MOUNT
            && !trader.getPersistentDataContainer().has(NamespacedKeys.CONFIG_NAME, PersistentDataType.STRING);
    }
}
