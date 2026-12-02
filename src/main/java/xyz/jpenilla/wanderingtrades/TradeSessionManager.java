package xyz.jpenilla.wanderingtrades;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantInventory;
import org.bukkit.inventory.MerchantRecipe;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;

@NullMarked
public final class TradeSessionManager implements Listener {
    private final WanderingTrades plugin;
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    /**
     * Trades, and the title to show them with, as the title belongs to the view rather than the merchant.
     */
    public record TradeMenu(List<MerchantRecipe> recipes, Component title) {
        public Merchant createMerchant(final Server server) {
            final Merchant merchant = server.createMerchant();
            merchant.setRecipes(this.recipes);
            return merchant;
        }

        public void open(final Player player, final Merchant merchant) {
            player.openInventory(MenuType.MERCHANT.builder().merchant(merchant).title(this.title).build(player));
        }
    }

    /**
     * One merchant shared by everyone using the session's id, and so its stock. A merchant has one trader at a time,
     * who may be on any thread, so a player claims the session before opening it and releases it once it's closed.
     * Only the player holding it touches the merchant.
     */
    private static final class Session {
        private final CompletableFuture<TradeMenu> menu;
        /** In {@link System#nanoTime()} time. */
        private final long expiresAt;
        private final AtomicReference<@Nullable UUID> trader = new AtomicReference<>();
        /** Created by the first player to hold the session. */
        private @Nullable Merchant merchant;

        private Session(final CompletableFuture<TradeMenu> menu, final long expiresAt) {
            this.menu = menu;
            this.expiresAt = expiresAt;
        }
    }

    TradeSessionManager(final WanderingTrades plugin) {
        this.plugin = plugin;
        plugin.getServer().getGlobalRegionScheduler().runAtFixedRate(plugin, _ -> this.removeExpired(), 1L, 1L);
    }

    /**
     * Opens a session's merchant for a player, creating the session if there's none with that id.
     */
    public void open(
        final Player player,
        final String sessionId,
        final Duration lifetime,
        final Supplier<CompletableFuture<TradeMenu>> menu
    ) {
        final long expiresAt = System.nanoTime() + lifetime.toNanos();
        // A session whose trades failed counts as absent, so it's replaced rather than waited on until it expires
        final Session session = this.sessions.compute(sessionId, (_, existing) ->
            existing == null || existing.menu.isCompletedExceptionally() ? new Session(menu.get(), expiresAt) : existing
        );
        session.menu.whenComplete((opened, failure) -> {
            if (failure == null) {
                player.getScheduler().run(this.plugin, _ -> this.open(player, session, opened), null);
            } else if (failure instanceof CancellationException) {
                // The player it was made for wasn't in the world to make it, so everyone waiting tries again as if
                // they'd just used the id, and the first to do so makes it for the rest. It doesn't loop, as a retry
                // isn't run for a player who isn't in the world either.
                player.getScheduler().run(this.plugin, _ -> this.open(player, sessionId, lifetime, menu), null);
            }
        });
    }

    private void open(final Player player, final Session session, final TradeMenu menu) {
        if (!session.trader.compareAndSet(null, player.getUniqueId())) {
            player.sendMessage(Components.prefixed(Messages.COMMAND_TRADE_IN_USE));
            return;
        }
        if (session.merchant == null) {
            session.merchant = menu.createMerchant(this.plugin.getServer());
        }
        menu.open(player, session.merchant);
        // Not opened if another plugin canceled it, in which case it's never closed either
        if (!(player.getOpenInventory().getTopInventory() instanceof MerchantInventory inventory) || inventory.getMerchant() != session.merchant) {
            session.trader.set(null);
        }
    }

    @EventHandler
    public void onClose(final InventoryCloseEvent event) {
        if (!(event.getInventory() instanceof MerchantInventory inventory) || !(event.getPlayer() instanceof Player player)) {
            return;
        }
        final UUID uuid = player.getUniqueId();
        for (final Session session : this.sessions.values()) {
            // The merchant is only read once it's known this player holds it
            if (uuid.equals(session.trader.get()) && session.merchant == inventory.getMerchant()) {
                final Runnable release = () -> session.trader.set(null);
                // The merchant finishes closing after this event, so it's released after that
                if (player.getScheduler().run(this.plugin, _ -> release.run(), release) == null) {
                    release.run();
                }
            }
        }
    }

    private void removeExpired() {
        final long now = System.nanoTime();
        this.sessions.values().removeIf(session -> now - session.expiresAt >= 0);
    }
}
