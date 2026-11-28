package xyz.jpenilla.wanderingtrades.util;

import org.bukkit.entity.Player;
import org.bukkit.entity.WanderingTrader;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.TraderSpawnNotificationOptions;

/**
 * Runs the configured commands when a trader spawns, if notifications are enabled.
 */
@NullMarked
public final class TraderSpawnNotifier {
    private final WanderingTrades plugin;

    public TraderSpawnNotifier(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    /**
     * Notifies players of a trader which is spawning.
     */
    public void traderSpawning(final WanderingTrader trader) {
        if (!this.plugin.config().traderSpawnNotificationOptions().enabled()) {
            return;
        }
        // Delayed by a tick, so that the trader is in the world
        this.plugin.getServer().getScheduler().runTask(this.plugin, () -> {
            if (trader.isValid()) {
                this.notifyPlayers(trader);
            }
        });
    }

    private void notifyPlayers(final WanderingTrader entity) {
        final TraderSpawnNotificationOptions options = this.plugin.config().traderSpawnNotificationOptions();
        if (!options.enabled()) {
            return;
        }
        for (final String command : options.commands()) {
            this.plugin.getServer().dispatchCommand(
                this.plugin.getServer().getConsoleSender(),
                applyNotifyCommandReplacements(entity, null, command)
            );
        }
        for (final Player player : options.notifyPlayers().find(entity)) {
            if (!player.hasPermission(Constants.Permissions.TRADER_SPAWN_NOTIFICATIONS)) {
                continue;
            }
            for (final String command : options.perPlayerCommands()) {
                this.plugin.getServer().dispatchCommand(
                    this.plugin.getServer().getConsoleSender(),
                    applyNotifyCommandReplacements(entity, player, command)
                );
            }
        }
    }

    private static String applyNotifyCommandReplacements(final WanderingTrader entity, final @Nullable Player player, String command) {
        if (player != null) {
            command = command.replace("{player}", player.getName());
            if (player.getWorld().equals(entity.getWorld())) {
                command = command.replace("{distance}", String.valueOf(Math.round(player.getLocation().distance(entity.getLocation()))));
            }
        }
        return command.replace("{world-name}", entity.getWorld().getName())
            .replace("{x-pos}", String.valueOf(entity.getLocation().getBlockX()))
            .replace("{y-pos}", String.valueOf(entity.getLocation().getBlockY()))
            .replace("{z-pos}", String.valueOf(entity.getLocation().getBlockZ()))
            .replace("{trader-uuid}", entity.getUniqueId().toString());
    }
}
