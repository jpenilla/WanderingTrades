package xyz.jpenilla.wanderingtrades.gui.dialog;

import java.util.List;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.PlayerHeadConfig;
import xyz.jpenilla.wanderingtrades.config.RandomAmount;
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
        final Form form = Form.titled(Components.path(Messages.PLAYER_HEADS_TITLE, Messages.PLAYER_HEADS_SETTINGS_TITLE), config.fileName());
        final Form.Input<Boolean> requirePermission = form.toggle(
            Messages.PLAYER_HEADS_REQUIRE_PERMISSION,
            Messages.PLAYER_HEADS_REQUIRE_PERMISSION_TOOLTIP,
            config.permissionWhitelist()
        );
        // Which heads are offered
        final Form.Input<Double> chance = form.percentage(Messages.PLAYER_HEADS_CHANCE, config.playerHeadsFromServerChance());
        final Form.Input<RandomAmount> amount = form.text(
            Messages.PLAYER_HEADS_AMOUNT,
            Messages.PLAYER_HEADS_AMOUNT_TOOLTIP,
            config.playerHeadsFromServerAmount(),
            FieldParsers.randomAmount()
        );
        final Form.Input<Integer> maxDaysOffline = form.text(
            Messages.PLAYER_HEADS_MAX_DAYS_OFFLINE,
            Messages.PLAYER_HEADS_MAX_DAYS_OFFLINE_TOOLTIP,
            config.days(),
            FieldParsers.intAtLeastNegativeOne()
        );
        final Form.Input<List<String>> excludedPlayers = form.lines(
            Messages.PLAYER_HEADS_EXCLUDED_PLAYERS,
            Messages.PLAYER_HEADS_EXCLUDED_PLAYERS_TOOLTIP,
            config.usernameBlacklist(),
            FieldParsers.names()
        );
        // The trade for each head
        final Form.Input<Integer> headsPerTrade = form.slider(Messages.PLAYER_HEADS_HEADS_PER_TRADE, config.headsPerTrade(), 1, 64);
        final Form.Input<Integer> maxUses = form.text(
            Messages.TRADE_MAX_USES,
            Messages.TRADE_MAX_USES_TOOLTIP,
            config.maxUses(),
            FieldParsers.positiveInt()
        );
        final Form.Input<Boolean> experienceReward = form.toggle(
            Messages.TRADE_EXP_REWARD,
            Messages.TRADE_EXP_REWARD_TOOLTIP,
            config.experienceReward()
        );
        final Form.Input<String> name = form.text(
            Messages.PLAYER_HEADS_NAME,
            Messages.PLAYER_HEADS_NAME_TOOLTIP,
            config.name(),
            input -> input.isBlank() ? config.defaultName() : input,
            true
        );
        final Form.Input<List<String>> lore = form.lines(
            Messages.PLAYER_HEADS_LORE,
            Messages.PLAYER_HEADS_LORE_TOOLTIP,
            config.lore(),
            FieldParsers.lines()
        );

        this.plugin.dialogs().form(player,
            form,
            (viewer, values) -> {
                if (values.changed()) {
                    values.ifChanged(requirePermission, config::permissionWhitelist);
                    values.ifChanged(chance, config::playerHeadsFromServerChance);
                    values.ifChanged(amount, config::playerHeadsFromServerAmount);
                    values.ifChanged(maxDaysOffline, config::days);
                    values.ifChanged(excludedPlayers, config::usernameBlacklist);
                    values.ifChanged(headsPerTrade, config::headsPerTrade);
                    values.ifChanged(maxUses, config::maxUses);
                    values.ifChanged(experienceReward, config::experienceReward);
                    values.ifChanged(name, config::name);
                    values.ifChanged(lore, config::lore);
                    config.save();
                    this.plugin.playerHeads().resetAndInitialize();
                }
                viewer.sendMessage(Components.prefixed(values.changed() ? Messages.EDIT_SAVED : Messages.EDIT_UNCHANGED));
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
