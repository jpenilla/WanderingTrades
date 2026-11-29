package xyz.jpenilla.wanderingtrades.integration;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.milkbowl.vault.permission.Permission;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Checks the permissions of offline players, which only the permission plugin knows, through Vault. Only use this
 * class when Vault is enabled, as it needs Vault's classes.
 */
@NullMarked
public final class VaultHook {
    public static final String PLUGIN_NAME = "Vault";

    private final Permission permission;

    private VaultHook(final Permission permission) {
        this.permission = permission;
    }

    /**
     * The hook, or null if no permission plugin provides permissions through Vault. Permission plugins register once
     * they're enabled, so this is only reliable after startup.
     */
    public static @Nullable VaultHook create(final Server server) {
        final RegisteredServiceProvider<Permission> registration = server.getServicesManager().getRegistration(Permission.class);
        return registration == null ? null : new VaultHook(registration.getProvider());
    }

    /**
     * Checks whether an offline player has a permission. The permission plugin may have to load them from storage, so
     * it's checked off the server's threads, and the result is given on the global thread.
     */
    public void checkAsync(
        final Plugin plugin,
        final OfflinePlayer player,
        final String permission,
        final BooleanConsumer callback
    ) {
        plugin.getServer().getAsyncScheduler().runNow(plugin, _ -> {
            final boolean has = this.permission.playerHas(null, player, permission);
            plugin.getServer().getGlobalRegionScheduler().execute(plugin, () -> callback.accept(has));
        });
    }
}
