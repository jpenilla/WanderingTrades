package xyz.jpenilla.wanderingtrades.gui.dialog;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.TranslatableComponent;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.TradeConfig;
import xyz.jpenilla.wanderingtrades.gui.Icons;
import xyz.jpenilla.wanderingtrades.gui.inventory.TradeListMenu;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;

@NullMarked
public final class TradeConfigListDialog {
    private static final int PREVIEW_LIMIT = 10;

    private final WanderingTrades plugin;

    public TradeConfigListDialog(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    public void open(final Player player) {
        final List<List<Dialogs.Button>> rows = new ArrayList<>();
        rows.add(List.of(ConfigHubDialog.backButton(this.plugin)));
        this.plugin.configManager().tradeConfigs().entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entry -> this.configRow(entry.getValue()))
            .forEach(rows::add);

        this.plugin.dialogs().menu(player,
            Messages.TRADE_CONFIG_LIST_TITLE,
            rows,
            Icons.label(Icons.NEW, Messages.TRADE_CONFIG_LIST_NEW),
            this::newConfig
        );
    }

    private void delete(final Player player, final TradeConfig tradeConfig) {
        final boolean deleted;
        try {
            deleted = this.plugin.configManager().deleteTradeConfig(tradeConfig);
        } catch (final IOException ex) {
            this.plugin.getSLF4JLogger().warn("Failed to delete trade config", ex);
            player.sendMessage(Components.prefixed(Messages.TRADE_CONFIG_DELETE_FAILED.arguments(Messages.name(tradeConfig.configName()))));
            return;
        }
        final TranslatableComponent message = deleted ? Messages.TRADE_CONFIG_DELETE_SUCCESS : Messages.TRADE_CONFIG_DELETE_STALE;
        player.sendMessage(Components.prefixed(message.arguments(Messages.name(tradeConfig.configName()))));
        this.open(player);
    }

    private List<Dialogs.Button> configRow(final TradeConfig tradeConfig) {
        final String name = tradeConfig.configName();
        final boolean enabled = tradeConfig.enabled();
        final Dialogs.Button edit = new Dialogs.Button(
            Icons.label(Icons.CONFIG, Component.text(name)),
            tradePreview(tradeConfig),
            this.openTrades(name)
        );
        final Dialogs.Button settings = new Dialogs.Button(
            Icons.SETTINGS,
            Messages.TRADE_CONFIG_LIST_SETTINGS,
            this.withConfig(name, (player, config) -> new TradeConfigSettingsDialog(this.plugin, config).open(player))
        );
        final Dialogs.Button toggle = new Dialogs.Button(
            enabled ? Icons.CHECK : Icons.CROSS,
            enabled ? Messages.TOGGLE_ENABLED : Messages.TOGGLE_DISABLED,
            this.withConfig(name, (player, config) -> {
                config.enabled(!enabled);
                config.save();
                this.open(player);
            })
        );
        final Dialogs.Button delete = new Dialogs.Button(
            Icons.DELETE,
            Messages.DELETE,
            this.withConfig(name, (player, config) ->
                this.plugin.dialogs().confirmDelete(player,
                    Messages.TRADE_CONFIG_DELETE_WARNING.arguments(Messages.name(name)),
                    viewer -> this.delete(viewer, config),
                    this::open
                ))
        );
        return List.of(edit, toggle, settings, delete);
    }

    private Consumer<Player> openTrades(final String name) {
        return this.withConfig(name, (player, config) -> new TradeListMenu(this.plugin, config).open(player));
    }

    private static ComponentLike tradePreview(final TradeConfig tradeConfig) {
        final Set<String> trades = tradeConfig.tradesByName().keySet();
        if (trades.isEmpty()) {
            return Messages.TRADE_CONFIG_LIST_NO_TRADES;
        }
        final List<Component> lines = trades.stream()
            .limit(PREVIEW_LIMIT)
            .map(Component::text)
            .collect(Collectors.toCollection(ArrayList::new));
        if (trades.size() > PREVIEW_LIMIT) {
            lines.add(Messages.TRADE_CONFIG_LIST_AND_MORE.arguments(Messages.argument("value", trades.size() - PREVIEW_LIMIT)));
        }
        return Component.join(JoinConfiguration.newlines(), lines);
    }

    /**
     * Looks up a config when clicked, as it may have been deleted or reloaded since the dialog was shown. Shows the
     * list again if the config is gone.
     */
    private Consumer<Player> withConfig(final String name, final BiConsumer<Player, TradeConfig> action) {
        return player -> {
            final TradeConfig tradeConfig = this.plugin.configManager().tradeConfigs().get(name);
            if (tradeConfig == null) {
                this.open(player);
            } else {
                action.accept(player, tradeConfig);
            }
        };
    }

    private void newConfig(final Player player) {
        final Form form = Form.titled(Messages.TRADE_CONFIG_CREATE_TITLE);
        final Form.Input<String> configName = form.text(
            Messages.TRADE_CONFIG_CREATE_PROMPT,
            "",
            FieldParsers.newConfigName(this.plugin.configManager())
        );

        this.plugin.dialogs().form(player,
            form,
            (viewer, values) -> this.createConfig(viewer, values.get(configName)),
            this::open
        );
    }

    /**
     * Creates a new config and shows its trades, ready for adding some.
     */
    private void createConfig(final Player player, final String name) {
        try {
            this.plugin.configManager().createTradeConfig(name);
        } catch (final IOException ex) {
            this.plugin.getSLF4JLogger().warn("Failed to create trade config", ex);
            player.sendMessage(Components.prefixed(Messages.TRADE_CONFIG_CREATE_FAILED.arguments(Messages.name(name))));
            return;
        }
        this.openTrades(name).accept(player);
    }
}
