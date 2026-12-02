package xyz.jpenilla.wanderingtrades.gui.dialog;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.RandomAmount;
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
        final Form.Input<Double> chance = this.plugin.config().allowMultipleSets()
            ? form.percentage(Messages.TRADE_CONFIG_SETTINGS_CHANCE, this.tradeConfig.chance())
            : form.weight(Messages.TRADE_CONFIG_SETTINGS_WEIGHT, this.tradeConfig.chance());
        final Form.Input<@Nullable RandomAmount> randomAmount = form.text(
            Messages.TRADE_CONFIG_SETTINGS_RANDOM_AMOUNT,
            Messages.TRADE_CONFIG_SETTINGS_RANDOM_AMOUNT_TOOLTIP,
            this.tradeConfig.randomAmount(),
            // Without an amount all trades are offered
            FieldParsers.blankOr(FieldParsers.randomAmount())
        );
        // The remaining settings only affect summoned traders
        final Form.Input<@Nullable String> customName = form.text(
            Messages.TRADE_CONFIG_SETTINGS_CUSTOM_NAME,
            Messages.TRADE_CONFIG_SETTINGS_CUSTOM_NAME_TOOLTIP,
            this.tradeConfig.customName(),
            // Clearing the field removes the value, rather than leaving it blank
            FieldParsers.blankOr(input -> input),
            true
        );
        final Form.Input<Boolean> invincible = form.toggle(
            Messages.TRADE_CONFIG_SETTINGS_INVINCIBLE,
            Messages.TRADE_CONFIG_SETTINGS_INVINCIBLE_TOOLTIP,
            this.tradeConfig.invincible()
        );
        final Form.Input<Boolean> disableHeroGifts = form.toggle(
            Messages.TRADE_CONFIG_SETTINGS_DISABLE_HERO_GIFTS,
            Messages.TRADE_CONFIG_SETTINGS_DISABLE_HERO_GIFTS_TOOLTIP,
            this.tradeConfig.disableHeroOfTheVillageGifts()
        );

        this.plugin.dialogs().form(player,
            form,
            (viewer, values) -> {
                if (values.changed()) {
                    // Deleted or reloaded while the dialog was open
                    if (this.tradeConfig.detached()) {
                        viewer.sendMessage(Components.prefixed(Messages.TRADE_CONFIG_DELETED.arguments(Messages.name(this.tradeConfig.configName()))));
                        return;
                    }
                    values.ifChanged(chance, this.tradeConfig::chance);
                    values.ifChanged(randomAmount, this.tradeConfig::randomAmount);
                    values.ifChanged(customName, this.tradeConfig::customName);
                    values.ifChanged(invincible, this.tradeConfig::invincible);
                    values.ifChanged(disableHeroGifts, this.tradeConfig::disableHeroOfTheVillageGifts);
                    this.tradeConfig.save();
                }
                viewer.sendMessage(Components.prefixed(values.changed() ? Messages.EDIT_SAVED : Messages.EDIT_UNCHANGED));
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
