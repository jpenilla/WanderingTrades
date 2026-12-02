package xyz.jpenilla.wanderingtrades.command.commands;

import java.util.stream.Stream;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.minecraft.extras.RichDescription;
import org.incendo.cloud.paper.util.sender.Source;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.command.BaseCommand;
import xyz.jpenilla.wanderingtrades.command.Commands;
import xyz.jpenilla.wanderingtrades.lang.Messages;

@NullMarked
public final class AboutCommand extends BaseCommand {
    public AboutCommand(final WanderingTrades plugin, final Commands commands) {
        super(plugin, commands);
    }

    @Override
    public void register() {
        final Command<Source> about = this.commandManager.commandBuilder("wt")
            .commandDescription(RichDescription.of(Messages.COMMAND_ABOUT_DESCRIPTION))
            .literal("about")
            .handler(this::execute)
            .build();

        this.commandManager.command(about);
    }

    private void execute(final CommandContext<Source> context) {
        Stream.of(
            "<strikethrough><gradient:white:blue>-------------</gradient><gradient:blue:white>-------------",
            "<hover:show_text:'<rainbow>click me!'><click:open_url:" + this.plugin.getPluginMeta().getWebsite() + ">" + this.plugin.getName() + " <blue>" + this.plugin.getPluginMeta().getVersion(),
            "<gray>By <blue>jmp",
            "<strikethrough><gradient:white:blue>-------------</gradient><gradient:blue:white>-------------"
        ).forEach(string -> context.sender().source().sendRichMessage(string));
    }
}
