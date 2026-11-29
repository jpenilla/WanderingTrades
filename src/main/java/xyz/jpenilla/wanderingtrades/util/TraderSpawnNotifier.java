package xyz.jpenilla.wanderingtrades.util;

import java.util.ArrayList;
import java.util.List;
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
        trader.getScheduler().run(this.plugin, _ -> {
            if (trader.isValid()) {
                this.notifyPlayers(trader);
            }
        }, null);
    }

    private void notifyPlayers(final WanderingTrader entity) {
        final TraderSpawnNotificationOptions options = this.plugin.config().traderSpawnNotificationOptions();
        if (!options.enabled()) {
            return;
        }
        final List<String> commands = new ArrayList<>();
        for (final String command : options.commands()) {
            commands.add(applyNotifyCommandReplacements(entity, null, command));
        }
        for (final Player player : options.notifyPlayers().find(entity)) {
            if (!player.hasPermission(Permissions.TRADER_SPAWN_NOTIFICATIONS)) {
                continue;
            }
            for (final String command : options.perPlayerCommands()) {
                commands.add(applyNotifyCommandReplacements(entity, player, command));
            }
        }
        if (commands.isEmpty()) {
            return;
        }
        // Console commands run on the global thread
        this.plugin.getServer().getGlobalRegionScheduler().execute(this.plugin, () -> {
            for (final String command : commands) {
                this.plugin.getServer().dispatchCommand(this.plugin.getServer().getConsoleSender(), command);
            }
        });
    }

    private static String applyNotifyCommandReplacements(final WanderingTrader entity, final @Nullable Player player, String command) {
        if (player != null) {
            command = command.replace("{player}", player.getName());
            if (player.getWorld().equals(entity.getWorld())) {
                command = command.replace("{distance}", String.valueOf(Math.round(player.getLocation().distance(entity.getLocation()))));
            }
        }
        return command.replace("{world-name}", entity.getWorld().getName())
            .replace("{dimension}", entity.getWorld().getKey().asString())
            .replace("{x-pos}", String.valueOf(entity.getLocation().getBlockX()))
            .replace("{y-pos}", String.valueOf(entity.getLocation().getBlockY()))
            .replace("{z-pos}", String.valueOf(entity.getLocation().getBlockZ()))
            .replace("{trader-uuid}", entity.getUniqueId().toString());
    }
}
