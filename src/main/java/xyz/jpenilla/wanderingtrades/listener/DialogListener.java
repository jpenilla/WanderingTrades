package xyz.jpenilla.wanderingtrades.listener;

import io.papermc.paper.connection.PlayerGameConnection;
import io.papermc.paper.event.player.PlayerCustomClickEvent;
import io.papermc.paper.event.player.PlayerOpenSignEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;

@NullMarked
public final class DialogListener implements Listener {
    private final WanderingTrades plugin;

    public DialogListener(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onCustomClick(final PlayerCustomClickEvent event) {
        // Clicks can also come from the configuration phase, which these dialogs aren't shown in
        if (event.getCommonConnection() instanceof final PlayerGameConnection connection) {
            this.plugin.dialogs().handleClick(connection.getPlayer(), event.getIdentifier(), event.getDialogResponseView());
        }
    }

    @EventHandler
    public void onQuit(final PlayerQuitEvent event) {
        this.plugin.dialogs().forget(event.getPlayer());
    }

    // The client replaces any dialog with the screen the server opens

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryOpen(final InventoryOpenEvent event) {
        if (event.getPlayer() instanceof final Player player) {
            this.plugin.dialogs().forget(player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSignOpen(final PlayerOpenSignEvent event) {
        this.plugin.dialogs().forget(event.getPlayer());
    }

    // Respawning, including changing worlds, always shows a loading screen

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(final PlayerRespawnEvent event) {
        this.plugin.dialogs().forget(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChangedWorld(final PlayerChangedWorldEvent event) {
        this.plugin.dialogs().forget(event.getPlayer());
    }
}
