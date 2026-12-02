package xyz.jpenilla.wanderingtrades.listener;

import org.bukkit.event.Listener;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.gui.inventory.ChestMenu;

@NullMarked
public final class Listeners {
    private Listeners() {
    }

    public static void register(final WanderingTrades plugin) {
        register(plugin, new ServerInitListener(plugin));
        register(plugin, new JoinQuitListener(plugin));
        register(plugin, new DialogListener(plugin));
        register(plugin, new ChestMenu.Listener());
        register(plugin, plugin.sessionManager());
        register(plugin, new TraderSpawnListener(plugin));
        register(plugin, new AcquireTradeListener(plugin));
        register(plugin, new ProtectTradersListener());
        register(plugin, new RefreshTradesListener(plugin));
        register(plugin, new TraderPotionListener(plugin));
        register(plugin, new BrainModificationListener(plugin));
    }

    private static void register(final WanderingTrades plugin, final Listener listener) {
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
    }
}
