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
import xyz.jpenilla.wanderingtrades.config.TraderSpawnNotificationOptions.Players;
import xyz.jpenilla.wanderingtrades.config.TraderSpawnNotificationOptions;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.Permissions;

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
            section(Messages.CONFIG_NATURAL, Messages.CONFIG_NATURAL_TOOLTIP, this::naturalTraders),
            section(Messages.CONFIG_SUMMONED, Messages.CONFIG_SUMMONED_TOOLTIP, this::summonedTraders),
            section(Messages.CONFIG_NOTIFICATIONS, Messages.CONFIG_NOTIFICATIONS_TOOLTIP, this::notifications)
        );
        if (player.hasPermission(Permissions.RELOAD)) {
            this.plugin.dialogs().menu(player,
                Messages.CONFIG_TITLE,
                sections,
                Icons.label(Icons.RELOAD, Messages.CONFIG_RELOAD),
                this::reload
            );
        } else {
            this.plugin.dialogs().menu(player, Messages.CONFIG_TITLE, sections);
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
        final Form form = Form.titled(Components.path(Messages.CONFIG_TITLE, Messages.CONFIG_NATURAL), config.fileName())
            .toggle(Messages.CONFIG_NATURAL_ENABLED, Messages.CONFIG_NATURAL_ENABLED_TOOLTIP, config.enabled(), config::enabled)
            .toggle(
                Messages.CONFIG_NATURAL_REMOVE_ORIGINAL_TRADES,
                Messages.CONFIG_NATURAL_REMOVE_ORIGINAL_TRADES_TOOLTIP,
                config.removeOriginalTrades(),
                config::removeOriginalTrades
            )
            .toggle(
                Messages.CONFIG_NATURAL_ALLOW_MULTIPLE_SETS,
                Messages.CONFIG_NATURAL_ALLOW_MULTIPLE_SETS_TOOLTIP,
                config.allowMultipleSets(),
                config::allowMultipleSets
            )
            .choice(
                Messages.CONFIG_NATURAL_WORLD_MODE,
                List.of(
                    new Form.Choice<>(false, Messages.CONFIG_NATURAL_WORLD_MODE_EXCEPT),
                    new Form.Choice<>(true, Messages.CONFIG_NATURAL_WORLD_MODE_ONLY)
                ),
                config.traderWorldWhitelist(),
                config::traderWorldWhitelist
            )
            .lines(
                Messages.CONFIG_NATURAL_WORLDS,
                Messages.CONFIG_NATURAL_WORLDS_TOOLTIP,
                config.traderWorldList(),
                Parsers.names(),
                config::traderWorldList
            );
        this.show(player, config, form);
    }

    private void summonedTraders(final Player player, final Config config) {
        final Form form = Form.titled(Components.path(Messages.CONFIG_TITLE, Messages.CONFIG_SUMMONED), config.fileName())
            .toggle(
                Messages.CONFIG_SUMMONED_PREVENT_NIGHT_INVISIBILITY,
                Messages.CONFIG_SUMMONED_PREVENT_NIGHT_INVISIBILITY_TOOLTIP,
                config.preventNightInvisibility(),
                config::preventNightInvisibility
            )
            .toggle(
                Messages.CONFIG_SUMMONED_REFRESH,
                Messages.CONFIG_SUMMONED_REFRESH_TOOLTIP,
                config.refreshCommandTraders(),
                config::refreshCommandTraders
            )
            .text(
                Messages.CONFIG_SUMMONED_REFRESH_MINUTES,
                Messages.CONFIG_SUMMONED_REFRESH_MINUTES_TOOLTIP,
                config.refreshCommandTradersMinutes(),
                Parsers.nonNegativeInt(),
                config::refreshCommandTradersMinutes
            );
        if (this.plugin.worldGuardHook() != null) {
            form.choice(
                    Messages.CONFIG_SUMMONED_REGION_MODE,
                    List.of(
                        new Form.Choice<>(false, Messages.CONFIG_SUMMONED_REGION_MODE_EXCEPT),
                        new Form.Choice<>(true, Messages.CONFIG_SUMMONED_REGION_MODE_ONLY)
                    ),
                    config.wgWhitelist(),
                    config::wgWhitelist
                )
                .lines(
                    Messages.CONFIG_SUMMONED_REGIONS,
                    Messages.CONFIG_SUMMONED_REGIONS_TOOLTIP,
                    config.wgRegionList(),
                    Parsers.names(),
                    config::wgRegionList
                );
        }
        this.show(player, config, form);
    }

    private void notifications(final Player player, final Config config) {
        final TraderSpawnNotificationOptions options = config.traderSpawnNotificationOptions();
        final Form form = Form.titled(Components.path(Messages.CONFIG_TITLE, Messages.CONFIG_NOTIFICATIONS), config.fileName())
            .toggle(
                Messages.CONFIG_NOTIFICATIONS_ENABLED,
                Messages.CONFIG_NOTIFICATIONS_ENABLED_TOOLTIP,
                options.enabled(),
                enabled -> updateNotifications(config, current -> current.withEnabled(enabled))
            )
            .choice(
                Messages.CONFIG_NOTIFICATIONS_MODE,
                List.of(
                    new Form.Choice<>(Players.Mode.ALL, Messages.CONFIG_NOTIFICATIONS_MODE_ALL),
                    new Form.Choice<>(Players.Mode.WORLD, Messages.CONFIG_NOTIFICATIONS_MODE_WORLD),
                    new Form.Choice<>(Players.Mode.NEARBY, Messages.CONFIG_NOTIFICATIONS_MODE_NEARBY)
                ),
                options.notifyPlayers().mode(),
                mode -> updateNotifications(config, current -> current.withNotifyPlayers(current.notifyPlayers().withMode(mode)))
            )
            .text(
                Messages.CONFIG_NOTIFICATIONS_RADIUS,
                Messages.CONFIG_NOTIFICATIONS_RADIUS_TOOLTIP,
                options.notifyPlayers().radius(),
                Parsers.positiveInt(),
                radius -> updateNotifications(config, current -> current.withNotifyPlayers(current.notifyPlayers().withRadius(radius)))
            )
            .choice(
                Messages.CONFIG_NOTIFICATIONS_HEIGHT,
                List.of(
                    new Form.Choice<>(false, Messages.CONFIG_NOTIFICATIONS_HEIGHT_ANY),
                    new Form.Choice<>(true, Messages.CONFIG_NOTIFICATIONS_HEIGHT_WITHIN)
                ),
                options.notifyPlayers().limitHeight(),
                limit -> updateNotifications(config, current -> current.withNotifyPlayers(current.notifyPlayers().withLimitHeight(limit)))
            )
            .lines(
                Messages.CONFIG_NOTIFICATIONS_COMMANDS,
                Messages.CONFIG_NOTIFICATIONS_COMMANDS_TOOLTIP,
                options.commands(),
                Parsers.nonBlankLines(),
                commands -> updateNotifications(config, current -> current.withCommands(commands))
            )
            .lines(
                Messages.CONFIG_NOTIFICATIONS_PLAYER_COMMANDS,
                Messages.CONFIG_NOTIFICATIONS_PLAYER_COMMANDS_TOOLTIP,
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
                viewer.sendMessage(Components.prefixed(changed ? Messages.EDIT_SAVED : Messages.EDIT_UNCHANGED));
                this.open(viewer);
            },
            viewer -> {
                viewer.sendMessage(Components.prefixed(Messages.EDIT_CANCELLED));
                this.open(viewer);
            }
        );
    }

    private void reload(final Player player) {
        // Permissions may have changed since the menu was shown
        if (!player.hasPermission(Permissions.RELOAD)) {
            return;
        }
        player.sendMessage(Components.prefixed(Messages.COMMAND_RELOAD_RELOADING));
        this.plugin.reload();
        player.sendMessage(Components.prefixed(Messages.COMMAND_RELOAD_DONE));
        this.open(player);
    }
}
