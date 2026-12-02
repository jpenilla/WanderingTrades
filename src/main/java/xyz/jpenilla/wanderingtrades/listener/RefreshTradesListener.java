package xyz.jpenilla.wanderingtrades.listener;

import org.bukkit.entity.AbstractVillager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.integration.WorldGuardHook;

@NullMarked
public final class RefreshTradesListener implements Listener {
    private final WanderingTrades plugin;

    public RefreshTradesListener(final WanderingTrades instance) {
        this.plugin = instance;
    }

    @EventHandler
    public void onClick(final PlayerInteractEntityEvent event) {
        if (!this.plugin.config().refreshCommandTraders() || !(event.getRightClicked() instanceof AbstractVillager abstractVillager)) {
            return;
        }

        final WorldGuardHook worldGuard = this.plugin.worldGuardHook();
        if (worldGuard == null || worldGuard.passesWhiteBlackList(abstractVillager.getLocation())) {
            this.plugin.tradeApplicator().maybeRefreshTrades(abstractVillager);
        }
    }
}
