package xyz.jpenilla.wanderingtrades.gui;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.Config;
import xyz.jpenilla.wanderingtrades.config.Messages;
import xyz.jpenilla.wanderingtrades.config.TraderSpawnNotificationOptions;
import xyz.jpenilla.wanderingtrades.config.TraderSpawnNotificationOptions.Players;
import xyz.jpenilla.wanderingtrades.util.Constants;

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
            section(Messages.GUI_CONFIG_NATURAL, Messages.GUI_CONFIG_NATURAL_TOOLTIP, this::naturalTraders),
            section(Messages.GUI_CONFIG_SUMMONED, Messages.GUI_CONFIG_SUMMONED_TOOLTIP, this::summonedTraders),
            section(Messages.GUI_CONFIG_NOTIFICATIONS, Messages.GUI_CONFIG_NOTIFICATIONS_TOOLTIP, this::notifications)
        );
        if (player.hasPermission(Constants.Permissions.RELOAD)) {
            this.plugin.dialogs().menu(player,
                Messages.GUI_CONFIG_TITLE,
                sections,
                Icons.label(Icons.RELOAD, Messages.GUI_CONFIG_RELOAD),
                this::reload
            );
        } else {
            this.plugin.dialogs().menu(player, Messages.GUI_CONFIG_TITLE, sections);
        }
    }

    private List<Dialogs.Button> section(
        final ComponentLike label,
        final ComponentLike tooltip,
        final BiConsumer<Player, Config> open
    ) {
        // Looked up when clicked, as a reload replaces the config
        final Consumer<Player> onClick = player -> open.accept(player, this.plugin.config());
        return List.of(new Dialogs.Button(Icons.label(Icons.SETTINGS, label), tooltip, onClick));
    }

    private void naturalTraders(final Player player, final Config config) {
        final Form form = Form.titled(Messages.GUI_CONFIG_NATURAL, config.fileName())
            .toggle(Messages.GUI_CONFIG_ENABLED, Messages.GUI_CONFIG_ENABLED_TOOLTIP, config.enabled(), config::enabled)
            .toggle(
                Messages.GUI_CONFIG_REMOVE_ORIGINAL,
                Messages.GUI_CONFIG_REMOVE_ORIGINAL_TOOLTIP,
                config.removeOriginalTrades(),
                config::removeOriginalTrades
            )
            .toggle(
                Messages.GUI_CONFIG_ALLOW_MULTIPLE_SETS,
                Messages.GUI_CONFIG_ALLOW_MULTIPLE_SETS_TOOLTIP,
                config.allowMultipleSets(),
                config::allowMultipleSets
            )
            .choice(
                Messages.GUI_CONFIG_WORLD_MODE,
                List.of(
                    new Form.Choice<>(false, Messages.GUI_CONFIG_WORLD_MODE_EXCEPT),
                    new Form.Choice<>(true, Messages.GUI_CONFIG_WORLD_MODE_ONLY)
                ),
                config.traderWorldWhitelist(),
                config::traderWorldWhitelist
            )
            .lines(
                Messages.GUI_CONFIG_WORLD_LIST,
                Messages.GUI_CONFIG_WORLD_LIST_TOOLTIP,
                config.traderWorldList(),
                Parsers.names(),
                config::traderWorldList
            );
        this.show(player, config, form);
    }

    private void summonedTraders(final Player player, final Config config) {
        final Form form = Form.titled(Messages.GUI_CONFIG_SUMMONED, config.fileName())
            .toggle(
                Messages.GUI_CONFIG_PREVENT_NIGHT_INVISIBILITY,
                Messages.GUI_CONFIG_PREVENT_NIGHT_INVISIBILITY_TOOLTIP,
                config.preventNightInvisibility(),
                config::preventNightInvisibility
            )
            .toggle(
                Messages.GUI_CONFIG_REFRESH,
                Messages.GUI_CONFIG_REFRESH_TOOLTIP,
                config.refreshCommandTraders(),
                config::refreshCommandTraders
            )
            .text(
                Messages.GUI_CONFIG_REFRESH_MINUTES,
                Messages.GUI_CONFIG_REFRESH_MINUTES_TOOLTIP,
                config.refreshCommandTradersMinutes(),
                Parsers.nonNegativeInt(),
                config::refreshCommandTradersMinutes
            );
        if (this.plugin.worldGuardHook() != null) {
            form.choice(
                    Messages.GUI_CONFIG_WG_MODE,
                    List.of(
                        new Form.Choice<>(false, Messages.GUI_CONFIG_WG_MODE_EXCEPT),
                        new Form.Choice<>(true, Messages.GUI_CONFIG_WG_MODE_ONLY)
                    ),
                    config.wgWhitelist(),
                    config::wgWhitelist
                )
                .lines(
                    Messages.GUI_CONFIG_WG_LIST,
                    Messages.GUI_CONFIG_WG_LIST_TOOLTIP,
                    config.wgRegionList(),
                    Parsers.names(),
                    config::wgRegionList
                );
        }
        this.show(player, config, form);
    }

    private void notifications(final Player player, final Config config) {
        final TraderSpawnNotificationOptions options = config.traderSpawnNotificationOptions();
        final Form form = Form.titled(Messages.GUI_CONFIG_NOTIFICATIONS, config.fileName())
            .toggle(
                Messages.GUI_CONFIG_NOTIFY_ENABLED,
                Messages.GUI_CONFIG_NOTIFY_ENABLED_TOOLTIP,
                options.enabled(),
                enabled -> updateNotifications(config, current -> current.withEnabled(enabled))
            )
            .choice(
                Messages.GUI_CONFIG_NOTIFY_MODE,
                List.of(
                    new Form.Choice<>(Players.Mode.ALL, Messages.GUI_CONFIG_NOTIFY_MODE_ALL),
                    new Form.Choice<>(Players.Mode.WORLD, Messages.GUI_CONFIG_NOTIFY_MODE_WORLD),
                    new Form.Choice<>(Players.Mode.NEARBY, Messages.GUI_CONFIG_NOTIFY_MODE_NEARBY)
                ),
                options.notifyPlayers().mode(),
                mode -> updateNotifications(config, current -> current.withNotifyPlayers(current.notifyPlayers().withMode(mode)))
            )
            .text(
                Messages.GUI_CONFIG_NOTIFY_RADIUS,
                Messages.GUI_CONFIG_NOTIFY_RADIUS_TOOLTIP,
                options.notifyPlayers().radius(),
                Parsers.positiveInt(),
                radius -> updateNotifications(config, current -> current.withNotifyPlayers(current.notifyPlayers().withRadius(radius)))
            )
            .choice(
                Messages.GUI_CONFIG_NOTIFY_HEIGHT,
                List.of(
                    new Form.Choice<>(false, Messages.GUI_CONFIG_NOTIFY_HEIGHT_ANY),
                    new Form.Choice<>(true, Messages.GUI_CONFIG_NOTIFY_HEIGHT_WITHIN)
                ),
                options.notifyPlayers().limitHeight(),
                limit -> updateNotifications(config, current -> current.withNotifyPlayers(current.notifyPlayers().withLimitHeight(limit)))
            )
            .lines(
                Messages.GUI_CONFIG_NOTIFY_COMMANDS,
                Messages.GUI_CONFIG_NOTIFY_COMMANDS_TOOLTIP,
                options.commands(),
                Parsers.nonBlankLines(),
                commands -> updateNotifications(config, current -> current.withCommands(commands))
            )
            .lines(
                Messages.GUI_CONFIG_NOTIFY_PLAYER_COMMANDS,
                Messages.GUI_CONFIG_NOTIFY_PLAYER_COMMANDS_TOOLTIP,
                options.perPlayerCommands(),
                Parsers.nonBlankLines(),
                commands -> updateNotifications(config, current -> current.withPerPlayerCommands(commands))
            );
        this.show(player, config, form);
    }

    /**
     * Changes the notification options, which are replaced as a whole. Each field only changes its own part, as only
     * the fields the player changed are applied.
     */
    private static void updateNotifications(final Config config, final UnaryOperator<TraderSpawnNotificationOptions> update) {
        config.traderSpawnNotificationOptions(update.apply(config.traderSpawnNotificationOptions()));
    }

    /**
     * Shows a section's form, saving it if anything changed, then returning to the menu.
     */
    private void show(final Player player, final Config config, final Form form) {
        final boolean wasEnabled = config.enabled();
        final boolean wasRefreshing = config.refreshCommandTraders();
        this.plugin.dialogs().form(player,
            form,
            (viewer, changed) -> {
                if (changed) {
                    config.save();
                    // Which listeners are registered depends only on these
                    if (config.enabled() != wasEnabled || config.refreshCommandTraders() != wasRefreshing) {
                        this.plugin.listeners().reload();
                    }
                }
                viewer.sendMessage(changed ? Messages.MESSAGE_EDIT_SAVED : Messages.MESSAGE_EDIT_UNCHANGED);
                this.open(viewer);
            },
            viewer -> {
                viewer.sendMessage(Messages.MESSAGE_EDIT_CANCELLED);
                this.open(viewer);
            }
        );
    }

    private void reload(final Player player) {
        // Permissions may have changed since the menu was shown
        if (!player.hasPermission(Constants.Permissions.RELOAD)) {
            return;
        }
        player.sendMessage(Messages.COMMAND_RELOAD);
        this.plugin.reload();
        player.sendMessage(Messages.COMMAND_RELOAD_DONE);
        this.open(player);
    }
}
