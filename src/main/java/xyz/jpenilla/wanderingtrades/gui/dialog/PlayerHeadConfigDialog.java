package xyz.jpenilla.wanderingtrades.gui.dialog;

import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.gui.Icons;
import xyz.jpenilla.wanderingtrades.gui.inventory.PlayerHeadIngredientsEditorMenu;
import xyz.jpenilla.wanderingtrades.lang.Messages;

/**
 * Turns player heads on and off, and links to the editors for the rest of their config, which return here.
 */
@NullMarked
public final class PlayerHeadConfigDialog {
    private final WanderingTrades plugin;

    public PlayerHeadConfigDialog(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    public void open(final Player player) {
        final boolean enabled = this.plugin.configManager().playerHeadConfig().playerHeadsFromServer();
        final Dialogs.Button toggle = new Dialogs.Button(
            Icons.label(enabled ? Icons.CHECK : Icons.CROSS, Messages.PLAYER_HEADS_ENABLED),
            Component.textOfChildren(
                Messages.PLAYER_HEADS_ENABLED_TOOLTIP,
                Component.newline(),
                enabled ? Messages.TOGGLE_ENABLED : Messages.TOGGLE_DISABLED
            ),
            viewer -> {
                // The config may have been reloaded since the menu was shown
                this.plugin.configManager().playerHeadConfig().playerHeadsFromServer(!enabled);
                this.plugin.configManager().playerHeadConfig().save();
                this.plugin.playerHeads().resetAndInitialize();
                this.open(viewer);
            }
        );
        final Dialogs.Button ingredients = new Dialogs.Button(
            Icons.label(Icons.INGREDIENTS, Messages.PLAYER_HEADS_INGREDIENTS_TITLE),
            Messages.PLAYER_HEADS_INGREDIENTS_TOOLTIP,
            viewer -> new PlayerHeadIngredientsEditorMenu(this.plugin).open(viewer)
        );
        final Dialogs.Button settings = new Dialogs.Button(
            Icons.label(Icons.SETTINGS, Messages.PLAYER_HEADS_SETTINGS_TITLE),
            Messages.PLAYER_HEADS_SETTINGS_TOOLTIP,
            viewer -> new PlayerHeadSettingsDialog(this.plugin).open(viewer)
        );
        this.plugin.dialogs().menu(player, Messages.PLAYER_HEADS_TITLE, List.of(
            List.of(ConfigHubDialog.backButton(this.plugin)),
            List.of(toggle),
            List.of(ingredients),
            List.of(settings)
        ));
    }
}
