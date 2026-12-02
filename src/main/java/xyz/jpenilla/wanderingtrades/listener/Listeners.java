package xyz.jpenilla.wanderingtrades.listener;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.gui.inventory.ChestMenu;

@NullMarked
public final class Listeners {
    private final WanderingTrades plugin;
    private final List<Listener> listeners = new ArrayList<>();

    private Listeners(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    private void registerListener(final Listener listener) {
        this.listeners.add(listener);
        this.plugin.getServer().getPluginManager().registerEvents(listener, this.plugin);
    }

    private void register() {
        this.registerListener(new ServerInitListener(this.plugin));
        this.registerListener(new JoinQuitListener(this.plugin));
        this.registerListener(new DialogListener(this.plugin));
        this.registerListener(new ChestMenu.Listener());
        this.registerListener(this.plugin.sessionManager());
        this.registerListener(new TraderSpawnListener(this.plugin));

        if (this.plugin.config().enabled()) {
            this.registerListener(new AcquireTradeListener(this.plugin));
            this.registerListener(new ProtectTradersListener());
        }

        if (this.plugin.config().refreshCommandTraders()) {
            this.registerListener(new RefreshTradesListener(this.plugin));
        }

        this.registerListener(new TraderPotionListener(this.plugin));
        this.registerListener(new BrainModificationListener(this.plugin));
    }

    private void unregister() {
        this.listeners.forEach(HandlerList::unregisterAll);
        this.listeners.clear();
    }

    public void reload() {
        this.unregister();
        this.register();
    }

    public static Listeners setup(final WanderingTrades plugin) {
        final Listeners instance = new Listeners(plugin);
        instance.register();
        return instance;
    }
}
