package xyz.jpenilla.wanderingtrades.gui;

import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.Messages;
import xyz.jpenilla.wanderingtrades.config.PlayerHeadConfig;

@NullMarked
public final class PlayerHeadConfigDialog {
    private final WanderingTrades plugin;

    public PlayerHeadConfigDialog(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    public void open(final Player player) {
        final PlayerHeadConfig config = this.plugin.configManager().playerHeadConfig();
        final Form form = Form.titled(Messages.GUI_PH_CONFIG_TITLE, config.fileName())
            .toggle(
                Messages.GUI_PH_CONFIG_ENABLED,
                Messages.GUI_PH_CONFIG_ENABLED_TOOLTIP,
                config.playerHeadsFromServer(),
                config::playerHeadsFromServer
            )
            .toggle(
                Messages.GUI_PH_CONFIG_PWL_ENABLED,
                Messages.GUI_PH_CONFIG_PWL_ENABLED_TOOLTIP,
                config.permissionWhitelist(),
                config::permissionWhitelist
            )
            // Which heads are offered
            .percentage(Messages.GUI_PH_CONFIG_CHANCE, config.playerHeadsFromServerChance(), config::playerHeadsFromServerChance)
            .text(
                Messages.GUI_PH_CONFIG_AMOUNT,
                Messages.GUI_PH_CONFIG_AMOUNT_TOOLTIP,
                config.playerHeadsFromServerAmount(),
                Parsers.randomAmount(),
                config::playerHeadsFromServerAmount
            )
            .text(
                Messages.GUI_PH_CONFIG_DAYS,
                Messages.GUI_PH_CONFIG_DAYS_TOOLTIP,
                config.days(),
                Parsers.intAtLeastNegativeOne(),
                config::days
            )
            .lines(
                Messages.GUI_PH_CONFIG_BLACKLIST,
                Messages.GUI_PH_CONFIG_BLACKLIST_TOOLTIP,
                config.usernameBlacklist(),
                Parsers.names(),
                config::usernameBlacklist
            )
            // The trade for each head
            .slider(Messages.GUI_PH_CONFIG_AMOUNT_HEADS, config.headsPerTrade(), 1, 64, config::headsPerTrade)
            .text(
                Messages.GUI_TRADE_MAX_USES,
                Messages.GUI_TRADE_MAX_USES_TOOLTIP,
                config.maxUses(),
                Parsers.positiveInt(),
                config::maxUses
            )
            .toggle(
                Messages.GUI_TRADE_EXP_REWARD,
                Messages.GUI_TRADE_EXP_REWARD_TOOLTIP,
                config.experienceReward(),
                config::experienceReward
            )
            .text(
                Messages.GUI_TC_EDIT_CUSTOM_NAME,
                Messages.GUI_PH_CONFIG_CUSTOM_NAME_TOOLTIP,
                config.name(),
                input -> input,
                config::name,
                true
            )
            .lines(
                Messages.GUI_PH_CONFIG_RESULT_LORE,
                Messages.GUI_PH_CONFIG_RESULT_LORE_TOOLTIP,
                config.lore(),
                Parsers.lines(),
                config::lore
            )
            .action(
                Icons.label(Icons.INGREDIENTS, Messages.GUI_PH_CONFIG_INGREDIENTS),
                Messages.GUI_PH_CONFIG_INGREDIENTS_TOOLTIP,
                viewer -> new PlayerHeadIngredientsInterface(this.plugin).open(viewer)
            );

        this.plugin.dialogs().form(player,
            form,
            (viewer, changed) -> {
                if (changed) {
                    save(this.plugin);
                }
                viewer.sendMessage(changed ? Messages.MESSAGE_EDIT_SAVED : Messages.MESSAGE_EDIT_UNCHANGED);
            },
            viewer -> viewer.sendMessage(Messages.MESSAGE_EDIT_CANCELLED)
        );
    }

    /**
     * Saves the player head config and rebuilds the trades made from it.
     */
    static void save(final WanderingTrades plugin) {
        plugin.configManager().playerHeadConfig().save();
        plugin.playerHeads().configChanged();
    }
}
