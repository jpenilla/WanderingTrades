package xyz.jpenilla.wanderingtrades.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.Messages;
import xyz.jpenilla.wanderingtrades.config.TradeConfig;
import xyz.jpenilla.wanderingtrades.util.Components;

@NullMarked
public final class TradeConfigListDialog {
    private static final int PREVIEW_LIMIT = 10;

    private final WanderingTrades plugin;

    public TradeConfigListDialog(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    public void open(final Player player) {
        final List<List<Dialogs.Button>> configs = this.plugin.configManager().tradeConfigs().entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entry -> this.configRow(entry.getValue()))
            .toList();

        this.plugin.dialogs().menu(player,
            Messages.GUI_TC_LIST_TITLE,
            configs,
            Icons.label(Icons.NEW, Messages.GUI_TC_LIST_ADD_CONFIG),
            this::newConfig
        );
    }

    private void delete(final Player player, final TradeConfig tradeConfig) {
        try {
            this.plugin.configManager().deleteTradeConfig(tradeConfig);
        } catch (final IOException ex) {
            this.plugin.getSLF4JLogger().warn("Failed to delete trade config", ex);
            player.sendMessage(Messages.MESSAGE_DELETE_CONFIG_FAILED.withName(tradeConfig.configName()));
            return;
        }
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
            Messages.GUI_TC_LIST_SETTINGS,
            this.withConfig(name, (player, config) -> new TradeConfigSettingsDialog(this.plugin, config).open(player))
        );
        final Dialogs.Button toggle = new Dialogs.Button(
            enabled ? Icons.CHECK : Icons.CROSS,
            enabled ? Messages.GUI_TC_LIST_ENABLED : Messages.GUI_TC_LIST_DISABLED,
            this.withConfig(name, (player, config) -> {
                config.enabled(!enabled);
                config.save();
                this.open(player);
            })
        );
        final Dialogs.Button delete = new Dialogs.Button(
            Icons.DELETE,
            Messages.GUI_TRADE_DELETE,
            this.withConfig(name, (player, config) ->
                this.plugin.dialogs().confirmDelete(player, name, viewer -> this.delete(viewer, config), this::open))
        );
        return List.of(edit, toggle, settings, delete);
    }

    private Consumer<Player> openTrades(final String name) {
        return this.withConfig(name, (player, config) -> new ListTradesInterface(this.plugin, config).open(player));
    }

    private static ComponentLike tradePreview(final TradeConfig tradeConfig) {
        final Set<String> trades = tradeConfig.tradesByName().keySet();
        if (trades.isEmpty()) {
            return Messages.GUI_TC_LIST_NO_TRADES;
        }
        final List<Component> lines = trades.stream()
            .limit(PREVIEW_LIMIT)
            .map(Component::text)
            .collect(Collectors.toCollection(ArrayList::new));
        if (trades.size() > PREVIEW_LIMIT) {
            lines.add(Messages.GUI_TC_LIST_AND_MORE.withPlaceholders(Components.placeholder("value", trades.size() - PREVIEW_LIMIT)));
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
        final AtomicReference<String> configName = new AtomicReference<>();
        final Form form = Form.titled(Messages.MESSAGE_CREATE_CONFIG_PROMPT)
            .text(
                "",
                Parsers.newConfigName(this.plugin.configManager()),
                configName::set
            );

        this.plugin.dialogs().form(player,
            form,
            (viewer, _) -> this.createConfig(viewer, configName.get()),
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
            player.sendMessage(Messages.MESSAGE_CREATE_CONFIG_FAILED.withName(name));
            return;
        }
        this.openTrades(name).accept(player);
    }
}
