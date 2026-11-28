package xyz.jpenilla.wanderingtrades.command.commands;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantRecipe;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.data.MultiplePlayerSelector;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.exception.InvalidCommandSenderException;
import org.incendo.cloud.paper.util.sender.PlayerSource;
import org.incendo.cloud.paper.util.sender.Source;
import org.incendo.cloud.parser.flag.CommandFlag;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.TradeSessionManager.TradeMenu;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.command.BaseCommand;
import xyz.jpenilla.wanderingtrades.command.Commands;
import xyz.jpenilla.wanderingtrades.config.TradeConfig;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.Permissions;

import static net.kyori.adventure.text.minimessage.MiniMessage.miniMessage;
import static org.incendo.cloud.bukkit.parser.selector.MultiplePlayerSelectorParser.multiplePlayerSelectorParser;
import static org.incendo.cloud.parser.standard.LongParser.longParser;
import static org.incendo.cloud.parser.standard.StringParser.stringParser;
import static xyz.jpenilla.wanderingtrades.command.argument.TradeConfigParser.tradeConfigParser;

@NullMarked
public final class TradeCommands extends BaseCommand {
    public TradeCommands(final WanderingTrades plugin, final Commands commands) {
        super(plugin, commands);
    }

    private static final CommandFlag<String> SESSION = CommandFlag.<Source>builder("session").withAliases("s").withComponent(stringParser()).build();
    private static final CommandFlag<Long> LIFETIME = CommandFlag.<Source>builder("lifetime").withAliases("l").withComponent(longParser()).build();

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
    private static final long DEFAULT_SESSION_LIFETIME = 20L * 60L * 60L; // 1 hour

    /**
     * Opens a merchant for each target player. With a session, everyone using its id shares one merchant, and so its
     * stock, until it expires.
     */
    private void trade(final CommandContext<Source> ctx, final Function<Player, Supplier<CompletableFuture<TradeMenu>>> menu) {
        final @Nullable String sessionId = ctx.flags().getValue(SESSION).orElse(null);
        final long sessionLifetime = ctx.flags().getValue(LIFETIME).orElse(DEFAULT_SESSION_LIFETIME);
        for (final Player player : players(ctx)) {
            final CompletableFuture<TradeMenu> future = sessionId == null
                ? menu.apply(player).get()
                : this.plugin.sessionManager().getOrCreateSession(sessionId, sessionLifetime, menu.apply(player));
            future.thenAccept(opened -> open(player, opened));
        }
    }

    private static void open(final Player player, final TradeMenu menu) {
        // A merchant has one trader at a time, and opening it for another would close it for the current one
        if (menu.merchant().isTrading()) {
            player.sendMessage(Components.prefixed(Messages.COMMAND_TRADE_IN_USE));
            return;
        }
        player.openInventory(MenuType.MERCHANT.builder().merchant(menu.merchant()).title(menu.title()).build(player));
    }

    private Supplier<CompletableFuture<TradeMenu>> tradeConfig(final TradeConfig config) {
        return () -> {
            final CompletableFuture<TradeMenu> future = new CompletableFuture<>();

            this.plugin.getServer().getScheduler().runTaskAsynchronously(this.plugin, () -> {
                final List<MerchantRecipe> merchantRecipes = config.getTrades(true);

                this.plugin.getServer().getScheduler().runTask(this.plugin, () -> {
                    final String customName = config.displayName();
                    final Merchant merchant = this.plugin.getServer().createMerchant();
                    merchant.setRecipes(merchantRecipes);
                    future.complete(new TradeMenu(merchant, customName == null ? WANDERING_TRADER : miniMessage().deserialize(customName)));
                });
            });

            return future;
        };
    }

    private Supplier<CompletableFuture<TradeMenu>> tradeNatural(final Player player) {
        return () -> {
            final CompletableFuture<TradeMenu> future = new CompletableFuture<>();

            // Never added to the world, but its trades are generated all the same
            final WanderingTrader trader = player.getWorld().createEntity(player.getLocation(), WanderingTrader.class);
            final List<MerchantRecipe> recipes = trader.getRecipes();
            this.plugin.tradeApplicator().selectTrades(trades -> {
                final Merchant merchant = this.plugin.getServer().createMerchant();
                final List<MerchantRecipe> result = new ArrayList<>(trades);
                result.addAll(recipes);
                merchant.setRecipes(result);
                future.complete(new TradeMenu(merchant, WANDERING_TRADER));
            });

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
