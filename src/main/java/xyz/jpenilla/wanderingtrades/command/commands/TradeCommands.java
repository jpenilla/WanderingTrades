package xyz.jpenilla.wanderingtrades.command.commands;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.entity.WanderingTrader;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.data.MultiplePlayerSelector;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.exception.InvalidCommandSenderException;
import org.incendo.cloud.paper.util.sender.PlayerSource;
import org.incendo.cloud.paper.util.sender.Source;
import org.incendo.cloud.parser.flag.CommandFlag;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.TradeSessionManager.TradeMenu;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.command.BaseCommand;
import xyz.jpenilla.wanderingtrades.command.Commands;
import xyz.jpenilla.wanderingtrades.config.TradeConfig;
import xyz.jpenilla.wanderingtrades.util.Permissions;

import static net.kyori.adventure.text.minimessage.MiniMessage.miniMessage;
import static org.incendo.cloud.bukkit.parser.selector.MultiplePlayerSelectorParser.multiplePlayerSelectorParser;
import static org.incendo.cloud.parser.standard.DurationParser.durationParser;
import static org.incendo.cloud.parser.standard.StringParser.stringParser;
import static xyz.jpenilla.wanderingtrades.command.argument.TradeConfigParser.tradeConfigParser;

@NullMarked
public final class TradeCommands extends BaseCommand {
    public TradeCommands(final WanderingTrades plugin, final Commands commands) {
        super(plugin, commands);
    }

    private static final CommandFlag<String> SESSION = CommandFlag.<Source>builder("session").withAliases("s").withComponent(stringParser()).build();
    private static final CommandFlag<Duration> LIFETIME = CommandFlag.<Source>builder("lifetime").withAliases("l").withComponent(durationParser()).build();

    @Override
    public void register() {
        final Command.Builder<Source> trade = this.commandManager
            .commandBuilder("wt")
            .literal("trade");

        final Command.Builder<Source> config = trade
            .literal("config")
            .required("config", tradeConfigParser())
            .permission(Permissions.TRADE_CONFIG)
            .handler(ctx -> {
                final TradeConfig tradeConfig = ctx.get("config");
                this.trade(ctx, _ -> this.tradeConfig(tradeConfig));
            });
        this.commandManager.command(config);
        this.commandManager.command(config
            .permission(Permissions.TRADE_CONFIG_OTHERS)
            .required("players", multiplePlayerSelectorParser())
            .flag(SESSION)
            .flag(LIFETIME));

        final Command.Builder<Source> natural = trade
            .literal("natural")
            .permission(Permissions.TRADE_NATURAL)
            .handler(ctx -> this.trade(ctx, this::tradeNatural));
        this.commandManager.command(natural);
        this.commandManager.command(natural
            .permission(Permissions.TRADE_NATURAL_OTHERS)
            .required("players", multiplePlayerSelectorParser())
            .flag(SESSION)
            .flag(LIFETIME));
    }

    private static final Component WANDERING_TRADER = Component.translatable("entity.minecraft.wandering_trader");
    private static final Duration DEFAULT_SESSION_LIFETIME = Duration.ofHours(1);

    /**
     * Opens a merchant for each target player. With a session, everyone using its id shares one merchant, and so its
     * stock, until it expires.
     */
    private void trade(final CommandContext<Source> ctx, final Function<Player, Supplier<CompletableFuture<TradeMenu>>> menu) {
        final String sessionId = ctx.flags().getValue(SESSION).orElse(null);
        final Duration sessionLifetime = ctx.flags().getValue(LIFETIME).orElse(DEFAULT_SESSION_LIFETIME);
        for (final Player player : players(ctx)) {
            if (sessionId != null) {
                this.plugin.sessionManager().open(player, sessionId, sessionLifetime, menu.apply(player));
                continue;
            }
            menu.apply(player).get().thenAccept(opened -> player.getScheduler().run(
                this.plugin,
                _ -> opened.open(player, opened.createMerchant(this.plugin.getServer())),
                null
            ));
        }
    }

    private Supplier<CompletableFuture<TradeMenu>> tradeConfig(final TradeConfig config) {
        return () -> {
            final String customName = config.displayName();
            return CompletableFuture.completedFuture(new TradeMenu(
                config.getTrades(true),
                customName == null ? WANDERING_TRADER : miniMessage().deserialize(customName)
            ));
        };
    }

    private Supplier<CompletableFuture<TradeMenu>> tradeNatural(final Player player) {
        return () -> {
            final CompletableFuture<TradeMenu> future = new CompletableFuture<>();

            // Generated where the player is. Canceled if they aren't in the world when it runs, such as having left, so a
            // session waiting on it can be made by someone else.
            final ScheduledTask task = player.getScheduler().run(this.plugin, _ -> {
                try {
                    // Never added to the world, but its trades are generated all the same
                    final WanderingTrader trader = player.getWorld().createEntity(player.getLocation(), WanderingTrader.class);
                    this.plugin.tradeApplicator().addTrades(trader);
                    future.complete(new TradeMenu(trader.getRecipes(), WANDERING_TRADER));
                } catch (final Throwable t) {
                    // Rethrown for the scheduler to log
                    future.completeExceptionally(t);
                    throw t;
                }
            }, () -> future.cancel(false));
            if (task == null) {
                future.cancel(false);
            }

            return future;
        };
    }

    private static Collection<Player> players(final CommandContext<Source> ctx) {
        Collection<Player> players = ctx.<MultiplePlayerSelector>optional("players")
            .map(MultiplePlayerSelector::values)
            .orElse(null);
        if (players == null) {
            if (ctx.sender() instanceof PlayerSource player) {
                players = List.of(player.source());
            } else {
                throw new InvalidCommandSenderException(ctx.sender(), Set.of(PlayerSource.class), List.of(), null);
            }
        }
        return players;
    }
}
