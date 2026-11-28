package xyz.jpenilla.wanderingtrades.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.Messages;
import xyz.jpenilla.wanderingtrades.config.TradeConfig;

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
            Component.textOfChildren(Messages.GUI_TC_EDIT_TITLE, Component.text(this.tradeConfig.configName())),
            this.tradeConfig.fileName()
        );
        // Without multiple sets, the value is only meaningful relative to those of other configs
        if (this.plugin.config().allowMultipleSets()) {
            form.percentage(Messages.GUI_TC_EDIT_CHANCE, this.tradeConfig.chance(), this.tradeConfig::chance);
        } else {
            form.weight(Messages.GUI_TC_EDIT_WEIGHT, this.tradeConfig.chance(), this.tradeConfig::chance);
        }
        form.text(
                Messages.GUI_TC_EDIT_RANDOM_AMOUNT,
                Messages.GUI_TC_EDIT_RANDOM_AMOUNT_TOOLTIP,
                this.tradeConfig.randomAmount(),
                // Without an amount all trades are offered
                Parsers.blankOr(Parsers.randomAmount()),
                this.tradeConfig::randomAmount
            )
            // The remaining settings only affect summoned traders
            .text(
                Messages.GUI_TC_EDIT_CUSTOM_NAME,
                Messages.GUI_TC_EDIT_CUSTOM_NAME_TOOLTIP,
                this.tradeConfig.customName(),
                // Clearing the field removes the value, rather than leaving it blank
                Parsers.blankOr(input -> input),
                this.tradeConfig::customName,
                true
            )
            .toggle(
                Messages.GUI_TC_EDIT_INVINCIBLE,
                Messages.GUI_TC_EDIT_INVINCIBLE_TOOLTIP,
                this.tradeConfig.invincible(),
                this.tradeConfig::invincible
            )
            .toggle(
                Messages.GUI_TC_EDIT_DISABLE_HERO_GIFTS,
                Messages.GUI_TC_EDIT_DISABLE_HERO_GIFTS_TOOLTIP,
                this.tradeConfig.disableHeroOfTheVillageGifts(),
                this.tradeConfig::disableHeroOfTheVillageGifts
            );

        this.plugin.dialogs().form(player,
            form,
            (viewer, changed) -> {
                if (changed) {
                    // Deleted or reloaded while the dialog was open
                    if (this.tradeConfig.detached()) {
                        viewer.sendMessage(Messages.MESSAGE_CONFIG_DELETED.withName(this.tradeConfig.configName()));
                        return;
                    }
                    this.tradeConfig.save();
                }
                viewer.sendMessage(changed ? Messages.MESSAGE_EDIT_SAVED : Messages.MESSAGE_EDIT_UNCHANGED);
                this.returnToList(viewer);
            },
            viewer -> {
                viewer.sendMessage(Messages.MESSAGE_EDIT_CANCELLED);
                this.returnToList(viewer);
            }
        );
    }

    private void returnToList(final Player player) {
        new TradeConfigListDialog(this.plugin).open(player);
    }
}
