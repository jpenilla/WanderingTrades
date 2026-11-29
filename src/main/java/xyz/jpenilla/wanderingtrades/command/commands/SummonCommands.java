package xyz.jpenilla.wanderingtrades.command.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.leangen.geantyref.TypeToken;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.FinePositionResolver;
import io.papermc.paper.registry.RegistryKey;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.bukkit.Keyed;
import org.bukkit.Location;
import org.bukkit.Nameable;
import org.bukkit.World;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.incendo.cloud.Command;
import org.incendo.cloud.brigadier.parser.WrappedBrigadierParser;
import org.incendo.cloud.bukkit.data.SingleEntitySelector;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.minecraft.extras.RichDescription;
import org.incendo.cloud.paper.parser.RegistryEntryParser;
import org.incendo.cloud.paper.util.sender.PlayerSource;
import org.incendo.cloud.paper.util.sender.Source;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.parser.flag.CommandFlag;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.command.BaseCommand;
import xyz.jpenilla.wanderingtrades.command.Commands;
import xyz.jpenilla.wanderingtrades.config.TradeConfig;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.NamespacedKeys;
import xyz.jpenilla.wanderingtrades.util.Permissions;

import static net.kyori.adventure.text.minimessage.MiniMessage.miniMessage;
import static org.incendo.cloud.bukkit.parser.selector.SingleEntitySelectorParser.singleEntitySelectorParser;
import static org.incendo.cloud.paper.parser.KeyedWorldParser.keyedWorldParser;
import static org.incendo.cloud.parser.standard.IntegerParser.integerParser;
import static org.incendo.cloud.parser.standard.StringParser.greedyStringParser;
import static xyz.jpenilla.wanderingtrades.command.argument.TradeConfigParser.tradeConfigParser;

@NullMarked
public final class SummonCommands extends BaseCommand {
    private static final CommandFlag<World> DIMENSION = CommandFlag.<Source>builder("dimension").withComponent(keyedWorldParser()).build();
    private static final CommandFlag<Integer> PITCH = CommandFlag.<Source>builder("pitch").withComponent(integerParser(-90, 90)).build();
    private static final CommandFlag<Integer> YAW = CommandFlag.<Source>builder("yaw").withComponent(integerParser(-180, 180)).build();

    public SummonCommands(
        final WanderingTrades plugin,
        final Commands commands
    ) {
        super(plugin, commands);
    }

    @Override
    public void register() {
        final Command.Builder<Source> wt = this.commandManager.commandBuilder("wt");

        final Command<Source> summonNatural = wt
            .commandDescription(RichDescription.of(Messages.COMMAND_SUMMON_NATURAL_DESCRIPTION))
            .literal("summonnatural")
            .apply(SummonCommands::location)
            .flag(this.commandManager.flagBuilder("noai"))
            .flag(this.commandManager.flagBuilder("protect"))
            .flag(this.commandManager.flagBuilder("refresh"))
            .flag(this.commandManager.flagBuilder("noinvisibility"))
            .permission(Permissions.SUMMON_NATURAL)
            .handler(context -> this.summonNatural(
                resolveLocation(context),
                context.flags().isPresent("refresh"),
                context.flags().isPresent("noai"),
                context.flags().isPresent("protect"),
                context.flags().isPresent("noinvisibility")
            ))
            .build();

        final Command<Source> summon = wt
            .commandDescription(RichDescription.of(Messages.COMMAND_SUMMON_DESCRIPTION))
            .literal("summon")
            .required("trade_config", tradeConfigParser())
            .apply(SummonCommands::location)
            .flag(this.commandManager.flagBuilder("noai"))
            .permission(Permissions.SUMMON)
            .handler(context -> this.summonTrader(
                context.get("trade_config"),
                resolveLocation(context),
                context.flags().isPresent("noai")
            ))
            .build();

        final Command<Source> summonVillager = wt
            .commandDescription(RichDescription.of(Messages.COMMAND_SUMMON_VILLAGER_DESCRIPTION))
            .literal("summonvillager")
            .required("trade_config", tradeConfigParser())
            .required("type", registryValueParser(RegistryKey.VILLAGER_TYPE, Villager.Type.class))
            .required("profession", registryValueParser(RegistryKey.VILLAGER_PROFESSION, Villager.Profession.class))
            .apply(SummonCommands::location)
            .flag(this.commandManager.flagBuilder("noai"))
            .permission(Permissions.SUMMON_VILLAGER)
            .handler(context -> this.summonVillagerTrader(
                context.get("trade_config"),
                resolveLocation(context),
                context.get("type"),
                context.get("profession"),
                context.flags().isPresent("noai")
            ))
            .build();

        /* Entity Rename Command */
        final Command<PlayerSource> nameEntity = this.commandManager.commandBuilder("nameentity")
            .commandDescription(Description.of("Sets the name of an entity."))
            .required("entity", singleEntitySelectorParser())
            .required("name", greedyStringParser(), Description.of("The MiniMessage string to use as a name."))
            .permission(Permissions.NAME_ENTITY)
            .senderType(PlayerSource.class)
            .handler(context -> {
                final Entity entity = context.<SingleEntitySelector>get("entity").single();
                if (entity != null && !(entity instanceof Player)) {
                    final String name = context.get("name");
                    entity.getScheduler().run(this.plugin, _ -> {
                        this.setCustomName(entity, name);
                        entity.setCustomNameVisible(true);
                        context.sender().source().sendMessage(Components.prefixed(miniMessage().deserialize("Named entity<gray>:</gray> " + name)));
                    }, null);
                } else {
                    context.sender().source().sendMessage(Components.prefixed(miniMessage().deserialize("<red>Cannot name player or non-living entity.")));
                }
            })
            .build();

        this.commands.register(List.of(summonNatural, summon, summonVillager, nameEntity));
    }

    private static <E extends Keyed> ParserDescriptor<Source, E> registryValueParser(final RegistryKey<E> registryKey, final Class<E> type) {
        return RegistryEntryParser.<Source, E>registryEntryParser(registryKey, TypeToken.get(type))
            .mapSuccess(type, (_, entry) -> CompletableFuture.completedFuture(entry.value()));
    }

    private void summonNatural(
        final Location location,
        final boolean refresh,
        final boolean noAI,
        final boolean protect,
        final boolean noInvisibility
    ) {
        this.spawnAt(location, () -> location.getWorld().spawn(location, WanderingTrader.class, wanderingTrader -> {
            final PersistentDataContainer persistentDataContainer = wanderingTrader.getPersistentDataContainer();
            if (refresh) {
                persistentDataContainer.set(NamespacedKeys.REFRESH_NATURAL, PersistentDataType.STRING, "true");
            }
            if (noAI) {
                wanderingTrader.setAI(false);
            }
            if (protect) {
                persistentDataContainer.set(NamespacedKeys.PROTECT, PersistentDataType.STRING, "true");
            }
            if (noInvisibility) {
                wanderingTrader.setCanDrinkPotion(false);
                persistentDataContainer.set(NamespacedKeys.PREVENT_INVISIBILITY, PersistentDataType.STRING, "true");
            }
        }));
    }

    private void summonTrader(
        final TradeConfig tradeConfig,
        final Location loc,
        final boolean disableAI
    ) {
        final List<MerchantRecipe> recipes = tradeConfig.getTrades(true);
        this.spawnAt(loc, () -> loc.getWorld().spawn(loc, WanderingTrader.class, wanderingTrader -> {
            wanderingTrader.setRecipes(recipes);
            if (disableAI) {
                wanderingTrader.setAI(false);
            }

            this.applyConfig(tradeConfig, wanderingTrader);

            if (this.plugin.config().preventNightInvisibility()) {
                wanderingTrader.setCanDrinkPotion(false);
            }
        }));
    }

    private void summonVillagerTrader(
        final TradeConfig tradeConfig,
        final Location loc,
        final Villager.Type type,
        final Villager.Profession profession,
        final boolean disableAI
    ) {
        final List<MerchantRecipe> recipes = tradeConfig.getTrades(true);
        this.spawnAt(loc, () -> {
            final Villager v = loc.getWorld().spawn(loc, Villager.class, villager -> {
                villager.setAI(!disableAI);
                villager.setVillagerType(type);
                villager.setProfession(profession);
                villager.setVillagerLevel(5);

                this.applyConfig(tradeConfig, villager);
            });
            v.setRecipes(recipes);
        });
    }

    /**
     * Spawns on the thread that owns the location, which may not be the sender's.
     */
    private void spawnAt(final Location location, final Runnable spawn) {
        this.plugin.getServer().getRegionScheduler().execute(this.plugin, location, spawn);
    }

    private void applyConfig(
        final TradeConfig config,
        final AbstractVillager trader
    ) {
        final PersistentDataContainer dataContainer = trader.getPersistentDataContainer();
        dataContainer.set(NamespacedKeys.CONFIG_NAME, PersistentDataType.STRING, config.configName());
        final String customName = config.displayName();
        if (customName != null) {
            this.setCustomName(trader, customName);
            trader.setCustomNameVisible(true);
        }
        if (config.invincible()) {
            trader.setInvulnerable(true);
            trader.setRemoveWhenFarAway(false);
            trader.setPersistent(true);
            dataContainer.set(NamespacedKeys.PROTECT, PersistentDataType.STRING, "true");
        }
    }

    private void setCustomName(
        final Nameable entity,
        final @Nullable String miniMessage
    ) {
        if (miniMessage == null || miniMessage.isBlank()) {
            entity.customName(null);
            return;
        }
        entity.customName(miniMessage().deserialize(miniMessage));
    }

    /**
     * Vanilla's position, which puts whole blocks at their centers like its summon does, so that the entity isn't in
     * the blocks around. Relative to the sender, with their facing.
     */
    private static ParserDescriptor<Source, Location> locationParser() {
        return ParserDescriptor.of(
            new WrappedBrigadierParser<Source, FinePositionResolver>(ArgumentTypes.finePosition(true)).flatMapSuccess((ctx, resolver) -> {
                final CommandSourceStack stack = ctx.sender().stack();
                try {
                    return ArgumentParseResult.successFuture(resolver.resolve(stack).toLocation(stack.getLocation().getWorld())
                        .setRotation(stack.getLocation().getYaw(), stack.getLocation().getPitch()));
                } catch (final CommandSyntaxException ex) {
                    return ArgumentParseResult.failureFuture(ex);
                }
            }),
            Location.class
        );
    }

    /**
     * Adds where to summon, read by {@link #resolveLocation}.
     */
    private static Command.Builder<Source> location(final Command.Builder<Source> builder) {
        return builder.required("location", locationParser())
            .flag(DIMENSION)
            .flag(PITCH)
            .flag(YAW);
    }

    private static Location resolveLocation(final CommandContext<Source> ctx) {
        final Location loc = ctx.get("location");
        ctx.flags().getValue(DIMENSION).ifPresent(loc::setWorld);
        ctx.flags().getValue(YAW).ifPresent(loc::setYaw);
        ctx.flags().getValue(PITCH).ifPresent(loc::setPitch);
        return loc;
    }
}
