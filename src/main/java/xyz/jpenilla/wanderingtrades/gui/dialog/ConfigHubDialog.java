package xyz.jpenilla.wanderingtrades.gui.dialog;

import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.gui.Icons;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.Permissions;

/**
 * Links to the editor for each file, and reloads them. The editors don't return here.
 */
@NullMarked
public final class ConfigHubDialog {
    private final WanderingTrades plugin;

    public ConfigHubDialog(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    /**
     * A link back here, for the top of the screens it links to.
     */
    static Dialogs.Button backButton(final WanderingTrades plugin) {
        return new Dialogs.Button(
            Component.textOfChildren(Component.text("← "), Messages.CONFIG_HUB_TITLE),
            Messages.BACK,
            viewer -> new ConfigHubDialog(plugin).open(viewer)
        );
    }

    public void open(final Player player) {
        final List<List<Dialogs.Button>> editors = List.of(
            List.of(new Dialogs.Button(
                Icons.label(Icons.TRADES, Messages.TRADE_CONFIG_LIST_TITLE),
                Component.text("trades/"),
                viewer -> new TradeConfigListDialog(this.plugin).open(viewer)
            )),
            List.of(new Dialogs.Button(
                Icons.label(Icons.SETTINGS, Messages.CONFIG_TITLE),
                Component.text(this.plugin.configManager().config().fileName()),
                viewer -> new MainConfigDialog(this.plugin).open(viewer)
            )),
            List.of(new Dialogs.Button(
                Icons.label(Icons.PLAYER_HEADS, Messages.PLAYER_HEADS_TITLE),
                Component.text(this.plugin.configManager().playerHeadConfig().fileName()),
                viewer -> new PlayerHeadConfigDialog(this.plugin).open(viewer)
            ))
        );
        if (player.hasPermission(Permissions.RELOAD)) {
            this.plugin.dialogs().menu(player, Messages.CONFIG_HUB_TITLE, editors, Icons.label(Icons.RELOAD, Messages.CONFIG_HUB_RELOAD), this::reload);
        } else {
            this.plugin.dialogs().menu(player, Messages.CONFIG_HUB_TITLE, editors);
        }
    }

    private void reload(final Player player) {
        // Permissions may have changed since the menu was shown
        if (!player.hasPermission(Permissions.RELOAD)) {
            return;
        }
        player.sendMessage(Components.prefixed(Messages.COMMAND_RELOAD_RELOADING));
        try {
            this.plugin.reload();
            player.sendMessage(Components.prefixed(Messages.COMMAND_RELOAD_DONE));
        } catch (final Exception ex) {
            this.plugin.getSLF4JLogger().error("Failed to reload", ex);
            player.sendMessage(Components.prefixed(Messages.COMMAND_RELOAD_FAILED));
        }
        this.open(player);
    }
}
