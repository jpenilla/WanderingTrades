package xyz.jpenilla.wanderingtrades.listener;

import io.papermc.paper.threadedregions.RegionizedServerInitEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;

@NullMarked
public final class ServerInitListener implements Listener {
    private final WanderingTrades plugin;

    public ServerInitListener(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onServerInit(final RegionizedServerInitEvent event) {
        this.plugin.serverStarted();
    }
}
