package xyz.jpenilla.wanderingtrades.gui.dialog;

import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.PlayerHeadConfig;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;

/**
 * Edits the player head config, apart from the ingredients.
 */
@NullMarked
final class PlayerHeadSettingsDialog {
    private final WanderingTrades plugin;

    PlayerHeadSettingsDialog(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    void open(final Player player) {
        final PlayerHeadConfig config = this.plugin.configManager().playerHeadConfig();
        final Form form = Form.titled(Components.path(Messages.PLAYER_HEADS_TITLE, Messages.PLAYER_HEADS_SETTINGS_TITLE), config.fileName())
            .toggle(
                Messages.PLAYER_HEADS_REQUIRE_PERMISSION,
                Messages.PLAYER_HEADS_REQUIRE_PERMISSION_TOOLTIP,
                config.permissionWhitelist(),
                config::permissionWhitelist
            )
            // Which heads are offered
            .percentage(Messages.PLAYER_HEADS_CHANCE, config.playerHeadsFromServerChance(), config::playerHeadsFromServerChance)
            .text(
                Messages.PLAYER_HEADS_AMOUNT,
                Messages.PLAYER_HEADS_AMOUNT_TOOLTIP,
                config.playerHeadsFromServerAmount(),
                FieldParsers.randomAmount(),
                config::playerHeadsFromServerAmount
            )
            .text(
                Messages.PLAYER_HEADS_MAX_DAYS_OFFLINE,
                Messages.PLAYER_HEADS_MAX_DAYS_OFFLINE_TOOLTIP,
                config.days(),
                FieldParsers.intAtLeastNegativeOne(),
                config::days
            )
            .lines(
                Messages.PLAYER_HEADS_EXCLUDED_PLAYERS,
                Messages.PLAYER_HEADS_EXCLUDED_PLAYERS_TOOLTIP,
                config.usernameBlacklist(),
                FieldParsers.names(),
                config::usernameBlacklist
            )
            // The trade for each head
            .slider(Messages.PLAYER_HEADS_HEADS_PER_TRADE, config.headsPerTrade(), 1, 64, config::headsPerTrade)
            .text(
                Messages.TRADE_MAX_USES,
                Messages.TRADE_MAX_USES_TOOLTIP,
                config.maxUses(),
                FieldParsers.positiveInt(),
                config::maxUses
            )
            .toggle(
                Messages.TRADE_EXP_REWARD,
                Messages.TRADE_EXP_REWARD_TOOLTIP,
                config.experienceReward(),
                config::experienceReward
            )
            .text(
                Messages.PLAYER_HEADS_NAME,
                Messages.PLAYER_HEADS_NAME_TOOLTIP,
                config.name(),
                input -> input.isBlank() ? config.defaultName() : input,
                config::name,
                true
            )
            .lines(
                Messages.PLAYER_HEADS_LORE,
                Messages.PLAYER_HEADS_LORE_TOOLTIP,
                config.lore(),
                FieldParsers.lines(),
                config::lore
            );

        this.plugin.dialogs().form(player,
            form,
            (viewer, changed) -> {
                if (changed) {
                    this.plugin.configManager().playerHeadConfig().save();
                    this.plugin.playerHeads().resetAndInitialize();
                }
                viewer.sendMessage(Components.prefixed(changed ? Messages.EDIT_SAVED : Messages.EDIT_UNCHANGED));
                this.returnToMenu(viewer);
            },
            viewer -> {
                viewer.sendMessage(Components.prefixed(Messages.EDIT_CANCELLED));
                this.returnToMenu(viewer);
            }
        );
    }

    private void returnToMenu(final Player player) {
        new PlayerHeadConfigDialog(this.plugin).open(player);
    }
}
