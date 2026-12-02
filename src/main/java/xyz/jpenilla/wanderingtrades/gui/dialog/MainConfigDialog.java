package xyz.jpenilla.wanderingtrades.gui.dialog;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.MainConfig;
import xyz.jpenilla.wanderingtrades.config.TraderSpawnNotificationOptions.Players;
import xyz.jpenilla.wanderingtrades.config.TraderSpawnNotificationOptions;
import xyz.jpenilla.wanderingtrades.gui.Icons;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;

/**
 * Edits config.yml, split into sections by which traders the settings affect.
 */
@NullMarked
public final class MainConfigDialog {
    private final WanderingTrades plugin;

    public MainConfigDialog(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    public void open(final Player player) {
        final List<List<Dialogs.Button>> sections = List.of(
            List.of(ConfigHubDialog.backButton(this.plugin)),
            section(Messages.CONFIG_NATURAL, Messages.CONFIG_NATURAL_TOOLTIP, this::naturalTraders),
            section(Messages.CONFIG_SUMMONED, Messages.CONFIG_SUMMONED_TOOLTIP, this::summonedTraders),
            section(Messages.CONFIG_NOTIFICATIONS, Messages.CONFIG_NOTIFICATIONS_TOOLTIP, this::notifications)
        );
        this.plugin.dialogs().menu(player, Messages.CONFIG_TITLE, sections);
    }

    private List<Dialogs.Button> section(
        final ComponentLike label,
        final ComponentLike tooltip,
        final BiConsumer<Player, MainConfig> open
    ) {
        // Looked up when clicked, as a reload replaces the config
        final Consumer<Player> onClick = player -> open.accept(player, this.plugin.config());
        return List.of(new Dialogs.Button(Icons.label(Icons.SETTINGS, label), tooltip, onClick));
    }

    private void naturalTraders(final Player player, final MainConfig config) {
        final Form form = Form.titled(Components.path(Messages.CONFIG_TITLE, Messages.CONFIG_NATURAL), config.fileName());
        final Form.Input<Boolean> enabled = form.toggle(
            Messages.CONFIG_NATURAL_ENABLED,
            Messages.CONFIG_NATURAL_ENABLED_TOOLTIP,
            config.enabled()
        );
        final Form.Input<Boolean> removeOriginalTrades = form.toggle(
            Messages.CONFIG_NATURAL_REMOVE_ORIGINAL_TRADES,
            Messages.CONFIG_NATURAL_REMOVE_ORIGINAL_TRADES_TOOLTIP,
            config.removeOriginalTrades()
        );
        final Form.Input<Boolean> allowMultipleSets = form.toggle(
            Messages.CONFIG_NATURAL_ALLOW_MULTIPLE_SETS,
            Messages.CONFIG_NATURAL_ALLOW_MULTIPLE_SETS_TOOLTIP,
            config.allowMultipleSets()
        );
        final Form.Input<Boolean> worldWhitelist = form.choice(
            Messages.CONFIG_NATURAL_WORLD_MODE,
            List.of(
                new Form.Choice<>(false, Messages.CONFIG_NATURAL_WORLD_MODE_EXCEPT),
                new Form.Choice<>(true, Messages.CONFIG_NATURAL_WORLD_MODE_ONLY)
            ),
            config.traderWorldWhitelist()
        );
        final Form.Input<List<String>> worlds = form.lines(
            Messages.CONFIG_NATURAL_WORLDS,
            Messages.CONFIG_NATURAL_WORLDS_TOOLTIP,
            config.traderWorldList(),
            FieldParsers.names()
        );
        this.show(player, config, form, values -> {
            values.ifChanged(enabled, config::enabled);
            values.ifChanged(removeOriginalTrades, config::removeOriginalTrades);
            values.ifChanged(allowMultipleSets, config::allowMultipleSets);
            values.ifChanged(worldWhitelist, config::traderWorldWhitelist);
            values.ifChanged(worlds, config::traderWorldList);
        });
    }

    private void summonedTraders(final Player player, final MainConfig config) {
        final Form form = Form.titled(Components.path(Messages.CONFIG_TITLE, Messages.CONFIG_SUMMONED), config.fileName());
        final Form.Input<Boolean> preventNightInvisibility = form.toggle(
            Messages.CONFIG_SUMMONED_PREVENT_NIGHT_INVISIBILITY,
            Messages.CONFIG_SUMMONED_PREVENT_NIGHT_INVISIBILITY_TOOLTIP,
            config.preventNightInvisibility()
        );
        final Form.Input<Boolean> refresh = form.toggle(
            Messages.CONFIG_SUMMONED_REFRESH,
            Messages.CONFIG_SUMMONED_REFRESH_TOOLTIP,
            config.refreshCommandTraders()
        );
        final Form.Input<Integer> refreshMinutes = form.text(
            Messages.CONFIG_SUMMONED_REFRESH_MINUTES,
            Messages.CONFIG_SUMMONED_REFRESH_MINUTES_TOOLTIP,
            config.refreshCommandTradersMinutes(),
            FieldParsers.nonNegativeInt()
        );
        final Form.Input<Boolean> regionWhitelist = form.choice(
            Messages.CONFIG_SUMMONED_REGION_MODE,
            List.of(
                new Form.Choice<>(false, Messages.CONFIG_SUMMONED_REGION_MODE_EXCEPT),
                new Form.Choice<>(true, Messages.CONFIG_SUMMONED_REGION_MODE_ONLY)
            ),
            config.wgWhitelist()
        );
        final Form.Input<List<String>> regions = form.lines(
            Messages.CONFIG_SUMMONED_REGIONS,
            Messages.CONFIG_SUMMONED_REGIONS_TOOLTIP,
            config.wgRegionList(),
            FieldParsers.names()
        );
        this.show(player, config, form, values -> {
            values.ifChanged(preventNightInvisibility, config::preventNightInvisibility);
            values.ifChanged(refresh, config::refreshCommandTraders);
            values.ifChanged(refreshMinutes, config::refreshCommandTradersMinutes);
            values.ifChanged(regionWhitelist, config::wgWhitelist);
            values.ifChanged(regions, config::wgRegionList);
        });
    }

    private void notifications(final Player player, final MainConfig config) {
        final TraderSpawnNotificationOptions options = config.traderSpawnNotificationOptions();
        final Form form = Form.titled(Components.path(Messages.CONFIG_TITLE, Messages.CONFIG_NOTIFICATIONS), config.fileName());
        final Form.Input<Boolean> enabled = form.toggle(
            Messages.CONFIG_NOTIFICATIONS_ENABLED,
            Messages.CONFIG_NOTIFICATIONS_ENABLED_TOOLTIP,
            options.enabled()
        );
        final Form.Input<Players.Mode> mode = form.choice(
            Messages.CONFIG_NOTIFICATIONS_MODE,
            List.of(
                new Form.Choice<>(Players.Mode.ALL, Messages.CONFIG_NOTIFICATIONS_MODE_ALL),
                new Form.Choice<>(Players.Mode.WORLD, Messages.CONFIG_NOTIFICATIONS_MODE_WORLD),
                new Form.Choice<>(Players.Mode.NEARBY, Messages.CONFIG_NOTIFICATIONS_MODE_NEARBY)
            ),
            options.notifyPlayers().mode()
        );
        final Form.Input<Integer> radius = form.text(
            Messages.CONFIG_NOTIFICATIONS_RADIUS,
            Messages.CONFIG_NOTIFICATIONS_RADIUS_TOOLTIP,
            options.notifyPlayers().radius(),
            FieldParsers.positiveInt()
        );
        final Form.Input<Boolean> limitHeight = form.choice(
            Messages.CONFIG_NOTIFICATIONS_HEIGHT,
            List.of(
                new Form.Choice<>(false, Messages.CONFIG_NOTIFICATIONS_HEIGHT_ANY),
                new Form.Choice<>(true, Messages.CONFIG_NOTIFICATIONS_HEIGHT_WITHIN)
            ),
            options.notifyPlayers().limitHeight()
        );
        final Form.Input<List<String>> commands = form.lines(
            Messages.CONFIG_NOTIFICATIONS_COMMANDS,
            Messages.CONFIG_NOTIFICATIONS_COMMANDS_TOOLTIP,
            options.commands(),
            FieldParsers.nonBlankLines()
        );
        final Form.Input<List<String>> playerCommands = form.lines(
            Messages.CONFIG_NOTIFICATIONS_PLAYER_COMMANDS,
            Messages.CONFIG_NOTIFICATIONS_PLAYER_COMMANDS_TOOLTIP,
            options.perPlayerCommands(),
            FieldParsers.nonBlankLines()
        );
        this.show(player, config, form, values -> {
            values.ifChanged(enabled, updateNotifications(config, TraderSpawnNotificationOptions::withEnabled));
            values.ifChanged(mode, updateNotifications(config, (current, value) -> current.withNotifyPlayers(current.notifyPlayers().withMode(value))));
            values.ifChanged(radius, updateNotifications(config, (current, value) -> current.withNotifyPlayers(current.notifyPlayers().withRadius(value))));
            values.ifChanged(limitHeight, updateNotifications(config, (current, value) -> current.withNotifyPlayers(current.notifyPlayers().withLimitHeight(value))));
            values.ifChanged(commands, updateNotifications(config, TraderSpawnNotificationOptions::withCommands));
            values.ifChanged(playerCommands, updateNotifications(config, TraderSpawnNotificationOptions::withPerPlayerCommands));
        });
    }

    /**
     * Changes the notification options, which are replaced as a whole. Each field only changes its own part, as only
     * the fields the player changed are applied.
     */
    private static <T> Consumer<T> updateNotifications(final MainConfig config, final BiFunction<TraderSpawnNotificationOptions, T, TraderSpawnNotificationOptions> update) {
        return value -> config.traderSpawnNotificationOptions(update.apply(config.traderSpawnNotificationOptions(), value));
    }

    /**
     * Shows a section's form, applying and saving it if anything changed, then returning to the menu.
     */
    private void show(final Player player, final MainConfig config, final Form form, final Consumer<Form.Submission> apply) {
        this.plugin.dialogs().form(player,
            form,
            (viewer, values) -> {
                if (values.changed()) {
                    final boolean wasEnabled = config.enabled();
                    final boolean wasRefreshing = config.refreshCommandTraders();
                    apply.accept(values);
                    config.save();
                    // Which listeners are registered depends only on these
                    if (config.enabled() != wasEnabled || config.refreshCommandTraders() != wasRefreshing) {
                        this.plugin.listeners().reload();
                    }
                }
                viewer.sendMessage(Components.prefixed(values.changed() ? Messages.EDIT_SAVED : Messages.EDIT_UNCHANGED));
                this.open(viewer);
            },
            viewer -> {
                viewer.sendMessage(Components.prefixed(Messages.EDIT_CANCELLED));
                this.open(viewer);
            }
        );
    }
}
