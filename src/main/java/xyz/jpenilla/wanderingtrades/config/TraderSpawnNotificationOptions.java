package xyz.jpenilla.wanderingtrades.config;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.entity.WanderingTrader;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record TraderSpawnNotificationOptions(
    boolean enabled,
    Players notifyPlayers,
    List<String> commands,
    List<String> perPlayerCommands
) {
    private static final String ENABLED = "enabled";
    private static final String NOTIFY_PLAYERS = "notifyPlayers";
    private static final String COMMANDS = "commands";
    private static final String PER_PLAYER_COMMANDS = "perPlayerCommands";

    public TraderSpawnNotificationOptions withEnabled(final boolean enabled) {
        return new TraderSpawnNotificationOptions(enabled, this.notifyPlayers, this.commands, this.perPlayerCommands);
    }

    public TraderSpawnNotificationOptions withNotifyPlayers(final Players notifyPlayers) {
        return new TraderSpawnNotificationOptions(this.enabled, notifyPlayers, this.commands, this.perPlayerCommands);
    }

    public TraderSpawnNotificationOptions withCommands(final List<String> commands) {
        return new TraderSpawnNotificationOptions(this.enabled, this.notifyPlayers, commands, this.perPlayerCommands);
    }

    public TraderSpawnNotificationOptions withPerPlayerCommands(final List<String> perPlayerCommands) {
        return new TraderSpawnNotificationOptions(this.enabled, this.notifyPlayers, this.commands, perPlayerCommands);
    }

    void setTo(final DefaultedPluginConfig config, final String path) {
        config.set(path + "." + ENABLED, this.enabled);
        config.set(path + "." + NOTIFY_PLAYERS, this.notifyPlayers.input());
        config.set(path + "." + COMMANDS, this.commands);
        config.set(path + "." + PER_PLAYER_COMMANDS, this.perPlayerCommands);
    }

    static TraderSpawnNotificationOptions createFrom(final @Nullable ConfigurationSection section) {
        Objects.requireNonNull(section, "section");
        return new TraderSpawnNotificationOptions(
            section.getBoolean(ENABLED),
            Players.parse(section.getString(NOTIFY_PLAYERS)),
            section.getStringList(COMMANDS),
            section.getStringList(PER_PLAYER_COMMANDS)
        );
    }

    /**
     * Which players to notify. The radius and height limit are only used by {@link Mode#NEARBY}, and the other modes
     * keep them for switching to it.
     *
     * <p>Nearby players are found in a box around the trader, so the radius is measured along each axis, rather than
     * being a distance.</p>
     *
     * @param limitHeight whether nearby players have to be within the radius vertically too, rather than at any height
     */
    public record Players(Mode mode, int radius, boolean limitHeight) {
        private static final int DEFAULT_RADIUS = 500;
        private static final String LIMIT_HEIGHT_SUFFIX = "box";

        public enum Mode {
            /** All online players. */
            ALL,
            /** Players in the trader's world. */
            WORLD,
            /** Players in the trader's world within the radius. */
            NEARBY
        }

        public Players withMode(final Mode mode) {
            return new Players(mode, this.radius, this.limitHeight);
        }

        public Players withRadius(final int radius) {
            return new Players(this.mode, radius, this.limitHeight);
        }

        public Players withLimitHeight(final boolean limitHeight) {
            return new Players(this.mode, this.radius, limitHeight);
        }

        /**
         * The value as written in the config.
         */
        public String input() {
            return switch (this.mode) {
                case ALL -> "all";
                case WORLD -> "world";
                case NEARBY -> this.radius + (this.limitHeight ? LIMIT_HEIGHT_SUFFIX : "");
            };
        }

        public Collection<? extends Player> find(final WanderingTrader trader) {
            return switch (this.mode) {
                case ALL -> trader.getServer().getOnlinePlayers();
                case WORLD -> trader.getWorld().getPlayers();
                // Not a search of the world, which could only see the trader's region
                case NEARBY -> {
                    final World world = trader.getWorld();
                    final Location location = trader.getLocation();
                    final double height = this.limitHeight ? this.radius : world.getMaxHeight() - world.getMinHeight();
                    yield world.getPlayers().stream()
                        .filter(player -> {
                            final Location playerLocation = player.getLocation();
                            return Math.abs(playerLocation.getX() - location.getX()) <= this.radius
                                && Math.abs(playerLocation.getY() - location.getY()) <= height
                                && Math.abs(playerLocation.getZ() - location.getZ()) <= this.radius;
                        })
                        .toList();
                }
            };
        }

        static Players parse(final @Nullable String value) {
            Objects.requireNonNull(value, "value");
            if (value.equalsIgnoreCase("all")) {
                return new Players(Mode.ALL, DEFAULT_RADIUS, false);
            } else if (value.equalsIgnoreCase("world")) {
                return new Players(Mode.WORLD, DEFAULT_RADIUS, false);
            }
            final boolean limitHeight = value.endsWith(LIMIT_HEIGHT_SUFFIX);
            try {
                final int radius = Integer.parseInt(limitHeight ? value.substring(0, value.length() - LIMIT_HEIGHT_SUFFIX.length()) : value);
                if (radius > 0) {
                    return new Players(Mode.NEARBY, radius, limitHeight);
                }
            } catch (final NumberFormatException ignored) {
            }
            throw new IllegalArgumentException("Invalid players option, got '" + value + "', expected 'all', 'world', or a radius more than 0.");
        }
    }
}
