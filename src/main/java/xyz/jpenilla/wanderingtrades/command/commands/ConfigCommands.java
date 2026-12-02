package xyz.jpenilla.wanderingtrades.command.commands;

import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.incendo.cloud.Command;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.execution.CommandExecutionHandler;
import org.incendo.cloud.minecraft.extras.RichDescription;
import org.incendo.cloud.paper.util.sender.PlayerSource;
import org.incendo.cloud.paper.util.sender.Source;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.command.BaseCommand;
import xyz.jpenilla.wanderingtrades.command.Commands;
import xyz.jpenilla.wanderingtrades.config.TradeConfig;
import xyz.jpenilla.wanderingtrades.gui.dialog.ConfigHubDialog;
import xyz.jpenilla.wanderingtrades.gui.dialog.MainConfigDialog;
import xyz.jpenilla.wanderingtrades.gui.dialog.PlayerHeadConfigDialog;
import xyz.jpenilla.wanderingtrades.gui.dialog.TradeConfigListDialog;
import xyz.jpenilla.wanderingtrades.gui.inventory.TradeListMenu;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.ItemBuilder;
import xyz.jpenilla.wanderingtrades.util.Permissions;

import static org.incendo.cloud.parser.standard.StringParser.greedyStringParser;
import static xyz.jpenilla.wanderingtrades.command.argument.TradeConfigParser.tradeConfigParser;

@NullMarked
public final class ConfigCommands extends BaseCommand {
    public ConfigCommands(final WanderingTrades plugin, final Commands commands) {
        super(plugin, commands);
    }

    @Override
    public void register() {
        final Command.Builder<Source> wt = this.commandManager.commandBuilder("wt");

        final Command.Builder<PlayerSource> edit = wt
            .literal("edit")
            .permission(Permissions.EDIT)
            .senderType(PlayerSource.class);

        /* Editor Menu Command */
        final Command<PlayerSource> editMenu = edit
            .commandDescription(RichDescription.of(Messages.COMMAND_EDIT_MENU_DESCRIPTION))
            .handler(unlessFolia(context -> new ConfigHubDialog(this.plugin).open(context.sender().source())))
            .build();

        /* Trade Config Edit Command */
        final Command<PlayerSource> editTrades = edit
            .commandDescription(RichDescription.of(Messages.COMMAND_EDIT_DESCRIPTION))
            .literal("trades")
            .optional("trade_config", tradeConfigParser())
            .handler(unlessFolia(context -> {
                final TradeConfig config = context.<TradeConfig>optional("trade_config").orElse(null);
                if (config == null) {
                    new TradeConfigListDialog(this.plugin).open(context.sender().source());
                } else {
                    new TradeListMenu(this.plugin, config).open(context.sender().source());
                }
            }))
            .build();

        /* Plugin Config Edit Command */
        final Command<PlayerSource> editConfig = edit
            .commandDescription(RichDescription.of(Messages.COMMAND_EDIT_CONFIG_DESCRIPTION))
            .literal("config")
            .handler(unlessFolia(context -> new MainConfigDialog(this.plugin).open(context.sender().source())))
            .build();

        /* Player Head Config Edit Command */
        final Command<PlayerSource> editPlayerHeadConfig = edit
            .commandDescription(RichDescription.of(Messages.COMMAND_EDIT_PLAYER_HEADS_DESCRIPTION))
            .literal("playerheads")
            .handler(unlessFolia(context -> new PlayerHeadConfigDialog(this.plugin).open(context.sender().source())))
            .build();

        /* Held ItemStack Rename Command */
        final Command<PlayerSource> nameHeldItem = this.commandManager.commandBuilder("namehelditem")
            .commandDescription(Description.of("Sets the display name of the held ItemStack."))
            .required("name", greedyStringParser(), Description.of("The MiniMessage string to use as a name."))
            .permission(Permissions.NAME_HAND)
            .senderType(PlayerSource.class)
            .handler(context -> {
                final Player player = context.sender().source();
                if (player.getInventory().getItemInMainHand().getType() != Material.AIR) {
                    player.getInventory().setItemInMainHand(
                        ItemBuilder.create(player.getInventory().getItemInMainHand())
                            .miniMessageContext()
                            .customName(context.get("name"))
                            .exitAndBuild()
                    );
                }
            })
            .build();

        this.commands.register(List.of(editMenu, editTrades, editConfig, editPlayerHeadConfig, nameHeldItem));
    }

    /**
     * Runs the handler, unless on Folia, where it says editing in game isn't supported yet. The editing screens change
     * configs that other regions read, but configs edited on a Paper server can be copied over.
     */
    private static CommandExecutionHandler<PlayerSource> unlessFolia(final CommandExecutionHandler<PlayerSource> handler) {
        return context -> {
            if (WanderingTrades.isFolia()) {
                context.sender().source().sendMessage(Components.prefixed(Messages.COMMAND_EDIT_FOLIA));
                return;
            }
            handler.execute(context);
        };
    }
}
