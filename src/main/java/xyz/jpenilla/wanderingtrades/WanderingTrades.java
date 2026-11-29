package xyz.jpenilla.wanderingtrades;

import java.util.Objects;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.incendo.interfaces.core.view.InterfaceView;
import org.incendo.interfaces.paper.PaperInterfaceListeners;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.command.Commands;
import xyz.jpenilla.wanderingtrades.config.Config;
import xyz.jpenilla.wanderingtrades.config.ConfigManager;
import xyz.jpenilla.wanderingtrades.gui.Dialogs;
import xyz.jpenilla.wanderingtrades.integration.VaultHook;
import xyz.jpenilla.wanderingtrades.integration.WorldGuardHook;
import xyz.jpenilla.wanderingtrades.lang.Translations;
import xyz.jpenilla.wanderingtrades.util.Listeners;
import xyz.jpenilla.wanderingtrades.util.PlayerHeads;
import xyz.jpenilla.wanderingtrades.util.TradeApplicator;
import xyz.jpenilla.wanderingtrades.util.UpdateChecker;

@NullMarked
public final class WanderingTrades extends JavaPlugin {
    private static final boolean FOLIA = classExists("io.papermc.paper.threadedregions.RegionizedServer");
    private static @Nullable WanderingTrades instance;

    private @Nullable ConfigManager configManager;
    private @Nullable PlayerHeads playerHeads;
    private @Nullable Listeners listeners;
    private @Nullable TradeApplicator tradeApplicator;
    private @Nullable TradeSessionManager sessionManager;
    private @Nullable Dialogs dialogs;
    private @Nullable WorldGuardHook worldGuard = null;
    private @Nullable VaultHook vault = null;

    @Override
    public void onEnable() {
        instance = this;
        this.dialogs = new Dialogs(this);
        PaperInterfaceListeners.install(this);
        this.setupIntegrations();
        this.configManager = new ConfigManager(this);
        this.configManager().load();
        Translations.load(this);
        this.playerHeads = new PlayerHeads(this);
        this.tradeApplicator = new TradeApplicator(this);
        this.sessionManager = new TradeSessionManager(this);
        this.listeners = Listeners.setup(this);
        if (!this.config().disableCommands()) {
            Commands.setup(this);
        }
        this.updateCheck();
        this.setupMetrics();
    }

    public void serverStarted() {
        if (this.getServer().getPluginManager().isPluginEnabled(VaultHook.PLUGIN_NAME)) {
            this.vault = VaultHook.create(this.getServer());
        }
        this.playerHeads().resetAndInitialize();
    }

    @Override
    public void onDisable() {
        // While shutting down, this thread may change any player
        for (final Player player : this.getServer().getOnlinePlayers()) {
            this.closeInterfaces(player);
        }
        Translations.unload();
    }

    private void setupIntegrations() {
        if (this.getServer().getPluginManager().isPluginEnabled(WorldGuardHook.WORLD_GUARD_PLUGIN_NAME)
            && this.getServer().getPluginManager().isPluginEnabled(WorldGuardHook.WORLD_EDIT_PLUGIN_NAME)) {
            this.worldGuard = new WorldGuardHook(this);
        }
    }

    private void updateCheck() {
        if (this.config().updateChecker()) {
            final UpdateChecker checker = new UpdateChecker(
                this.getSLF4JLogger(),
                this.getPluginMeta().getVersion(),
                this.getServer().getMinecraftVersion()
            );
            Thread.ofVirtual().name("WanderingTrades Update Checker").start(checker::checkVersion);
        }
    }

    private void setupMetrics() {
        final Metrics metrics = new Metrics(this, 7597);
        metrics.addCustomChart(new SimplePie("player_heads", () -> this.configManager().playerHeadConfig().playerHeadsFromServer() ? "On" : "Off"));
        metrics.addCustomChart(new SimplePie("player_heads_per_trader", () -> String.valueOf(this.configManager().playerHeadConfig().playerHeadsFromServerAmount())));
        metrics.addCustomChart(new SimplePie("amount_of_trade_configs", () -> String.valueOf(this.configManager().tradeConfigs().size())));
    }

    /**
     * Only on the global thread, which is the main thread on Paper.
     */
    public void reload() {
        for (final Player player : this.getServer().getOnlinePlayers()) {
            // Closed before reloading where possible, so that open screens can't save over the reloaded files
            if (this.getServer().isOwnedByCurrentRegion(player)) {
                this.closeInterfaces(player);
            } else {
                player.getScheduler().run(this, _ -> this.closeInterfaces(player), null);
            }
        }

        this.configManager().load();
        Translations.load(this);

        this.listeners().reload();
        this.playerHeads().resetAndInitialize();
    }

    private void closeInterfaces(final Player player) {
        if (player.getOpenInventory().getTopInventory().getHolder() instanceof InterfaceView<?, ?>) {
            player.closeInventory();
        }
        this.dialogs().close(player);
    }

    public ConfigManager configManager() {
        return Objects.requireNonNull(this.configManager, "configManager");
    }

    public Dialogs dialogs() {
        return Objects.requireNonNull(this.dialogs, "dialogs");
    }

    public TradeSessionManager sessionManager() {
        return Objects.requireNonNull(this.sessionManager, "sessionManager");
    }

    public Config config() {
        return this.configManager().config();
    }

    public PlayerHeads playerHeads() {
        return Objects.requireNonNull(this.playerHeads, "playerHeads");
    }

    public TradeApplicator tradeApplicator() {
        return Objects.requireNonNull(this.tradeApplicator, "tradeApplicator");
    }

    public Listeners listeners() {
        return Objects.requireNonNull(this.listeners, "listeners");
    }

    public @Nullable WorldGuardHook worldGuardHook() {
        return this.worldGuard;
    }

    /**
     * Vault, if it's enabled and a permission plugin provides permissions through it. Null until startup is done.
     */
    public @Nullable VaultHook vaultHook() {
        return this.vault;
    }

    public static boolean isFolia() {
        return FOLIA;
    }

    private static boolean classExists(final String name) {
        try {
            Class.forName(name);
            return true;
        } catch (final ClassNotFoundException ex) {
            return false;
        }
    }

    public static WanderingTrades instance() {
        return Objects.requireNonNull(instance, "WanderingTrades is not enabled");
    }
}
