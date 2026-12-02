package xyz.jpenilla.wanderingtrades.gui.dialog;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.TradeConfig;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;

@NullMarked
final class TradeConfigSettingsDialog {
    private final WanderingTrades plugin;
    private final TradeConfig tradeConfig;

    TradeConfigSettingsDialog(final WanderingTrades plugin, final TradeConfig tradeConfig) {
        this.plugin = plugin;
        this.tradeConfig = tradeConfig;
    }

    void open(final Player player) {
        final Form form = Form.titled(
            Components.path(Component.text(this.tradeConfig.configName()), Messages.TRADE_CONFIG_SETTINGS_TITLE),
            this.tradeConfig.fileName()
        );
        // Without multiple sets, the value is only meaningful relative to those of other configs
        if (this.plugin.config().allowMultipleSets()) {
            form.percentage(Messages.TRADE_CONFIG_SETTINGS_CHANCE, this.tradeConfig.chance(), this.tradeConfig::chance);
        } else {
            form.weight(Messages.TRADE_CONFIG_SETTINGS_WEIGHT, this.tradeConfig.chance(), this.tradeConfig::chance);
        }
        form.text(
                Messages.TRADE_CONFIG_SETTINGS_RANDOM_AMOUNT,
                Messages.TRADE_CONFIG_SETTINGS_RANDOM_AMOUNT_TOOLTIP,
                this.tradeConfig.randomAmount(),
                // Without an amount all trades are offered
                FieldParsers.blankOr(FieldParsers.randomAmount()),
                this.tradeConfig::randomAmount
            )
            // The remaining settings only affect summoned traders
            .text(
                Messages.TRADE_CONFIG_SETTINGS_CUSTOM_NAME,
                Messages.TRADE_CONFIG_SETTINGS_CUSTOM_NAME_TOOLTIP,
                this.tradeConfig.customName(),
                // Clearing the field removes the value, rather than leaving it blank
                FieldParsers.blankOr(input -> input),
                this.tradeConfig::customName,
                true
            )
            .toggle(
                Messages.TRADE_CONFIG_SETTINGS_INVINCIBLE,
                Messages.TRADE_CONFIG_SETTINGS_INVINCIBLE_TOOLTIP,
                this.tradeConfig.invincible(),
                this.tradeConfig::invincible
            )
            .toggle(
                Messages.TRADE_CONFIG_SETTINGS_DISABLE_HERO_GIFTS,
                Messages.TRADE_CONFIG_SETTINGS_DISABLE_HERO_GIFTS_TOOLTIP,
                this.tradeConfig.disableHeroOfTheVillageGifts(),
                this.tradeConfig::disableHeroOfTheVillageGifts
            );

        this.plugin.dialogs().form(player,
            form,
            (viewer, changed) -> {
                if (changed) {
                    // Deleted or reloaded while the dialog was open
                    if (this.tradeConfig.detached()) {
                        viewer.sendMessage(Components.prefixed(Messages.TRADE_CONFIG_DELETED.arguments(Messages.name(this.tradeConfig.configName()))));
                        return;
                    }
                    this.tradeConfig.save();
                }
                viewer.sendMessage(Components.prefixed(changed ? Messages.EDIT_SAVED : Messages.EDIT_UNCHANGED));
                this.returnToList(viewer);
            },
            viewer -> {
                viewer.sendMessage(Components.prefixed(Messages.EDIT_CANCELLED));
                this.returnToList(viewer);
            }
        );
    }

    private void returnToList(final Player player) {
        new TradeConfigListDialog(this.plugin).open(player);
    }
}
