package xyz.jpenilla.wanderingtrades.command.commands;

import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.minecraft.extras.RichDescription;
import org.incendo.cloud.paper.util.sender.Source;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.command.BaseCommand;
import xyz.jpenilla.wanderingtrades.command.Commands;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.Permissions;

@NullMarked
public final class ReloadCommand extends BaseCommand {
    public ReloadCommand(final WanderingTrades plugin, final Commands commands) {
        super(plugin, commands);
    }

    @Override
    public void register() {
        final Command<Source> reload = this.commandManager.commandBuilder("wt")
            .commandDescription(RichDescription.of(Messages.COMMAND_RELOAD_DESCRIPTION))
            .literal("reload")
            .permission(Permissions.RELOAD)
            .handler(this::execute)
            .build();

        this.commandManager.command(reload);
    }

    private void execute(final CommandContext<Source> context) {
        context.sender().source().sendMessage(Components.prefixed(Messages.COMMAND_RELOAD_RELOADING));
        this.plugin.getServer().getGlobalRegionScheduler().execute(this.plugin, () -> {
            try {
                this.plugin.reload();
                context.sender().source().sendMessage(Components.prefixed(Messages.COMMAND_RELOAD_DONE));
            } catch (final Exception ex) {
                this.plugin.getSLF4JLogger().error("Failed to reload", ex);
                context.sender().source().sendMessage(Components.prefixed(Messages.COMMAND_RELOAD_FAILED));
            }
        });
    }
}
