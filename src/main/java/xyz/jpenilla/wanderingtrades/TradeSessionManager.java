package xyz.jpenilla.wanderingtrades;

import com.destroystokyo.paper.event.server.ServerTickEndEvent;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Merchant;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class TradeSessionManager implements Listener {
    private final WanderingTrades plugin;
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    private record Session(CompletableFuture<TradeMenu> menu, long expiresAtTick) {}

    /**
     * A merchant and the title to show it with, as the title belongs to the view rather than the merchant.
     */
    public record TradeMenu(Merchant merchant, Component title) {}

    TradeSessionManager(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    public CompletableFuture<TradeMenu> getOrCreateSession(final String sessionId, final long lifetimeTicks, final Supplier<CompletableFuture<TradeMenu>> menu) {
        final long expiresAtTick = this.plugin.getServer().getCurrentTick() + lifetimeTicks;
        return this.sessions.computeIfAbsent(sessionId, _ -> new Session(menu.get(), expiresAtTick)).menu();
    }

    @EventHandler
    public void onTick(final ServerTickEndEvent event) {
        this.sessions.values().removeIf(session -> session.expiresAtTick() <= event.getTickNumber());
    }
}
