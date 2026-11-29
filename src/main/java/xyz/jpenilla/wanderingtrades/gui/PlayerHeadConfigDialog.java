package xyz.jpenilla.wanderingtrades.gui;

import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.PlayerHeadConfig;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;

@NullMarked
public final class PlayerHeadConfigDialog {
    private final WanderingTrades plugin;

    public PlayerHeadConfigDialog(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    public void open(final Player player) {
        final PlayerHeadConfig config = this.plugin.configManager().playerHeadConfig();
        final Dialogs.Button back = HubDialog.backButton(this.plugin);
        final Form form = Form.titled(Messages.PLAYER_HEADS_TITLE, config.fileName())
            .action(back.label(), back.tooltip(), back.onClick())
            .toggle(
                Messages.PLAYER_HEADS_ENABLED,
                Messages.PLAYER_HEADS_ENABLED_TOOLTIP,
                config.playerHeadsFromServer(),
                config::playerHeadsFromServer
            )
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
                Parsers.randomAmount(),
                config::playerHeadsFromServerAmount
            )
            .text(
                Messages.PLAYER_HEADS_MAX_DAYS_OFFLINE,
                Messages.PLAYER_HEADS_MAX_DAYS_OFFLINE_TOOLTIP,
                config.days(),
                Parsers.intAtLeastNegativeOne(),
                config::days
            )
            .lines(
                Messages.PLAYER_HEADS_EXCLUDED_PLAYERS,
                Messages.PLAYER_HEADS_EXCLUDED_PLAYERS_TOOLTIP,
                config.usernameBlacklist(),
                Parsers.names(),
                config::usernameBlacklist
            )
            // The trade for each head
            .slider(Messages.PLAYER_HEADS_HEADS_PER_TRADE, config.headsPerTrade(), 1, 64, config::headsPerTrade)
            .text(
                Messages.TRADE_MAX_USES,
                Messages.TRADE_MAX_USES_TOOLTIP,
                config.maxUses(),
                Parsers.positiveInt(),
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
                input -> input,
                config::name,
                true
            )
            .lines(
                Messages.PLAYER_HEADS_LORE,
                Messages.PLAYER_HEADS_LORE_TOOLTIP,
                config.lore(),
                Parsers.lines(),
                config::lore
            )
            .action(
                Icons.label(Icons.INGREDIENTS, Messages.PLAYER_HEADS_INGREDIENTS),
                Messages.PLAYER_HEADS_INGREDIENTS_TOOLTIP,
                viewer -> new PlayerHeadIngredientsInterface(this.plugin).open(viewer)
            );

        this.plugin.dialogs().form(player,
            form,
            (viewer, changed) -> {
                if (changed) {
                    save(this.plugin);
                }
                viewer.sendMessage(Components.prefixed(changed ? Messages.EDIT_SAVED : Messages.EDIT_UNCHANGED));
            },
            viewer -> viewer.sendMessage(Components.prefixed(Messages.EDIT_CANCELLED))
        );
    }

    /**
     * Saves the player head config and rebuilds the trades made from it.
     */
    static void save(final WanderingTrades plugin) {
        plugin.configManager().playerHeadConfig().save();
        plugin.playerHeads().resetAndInitialize();
    }
}
