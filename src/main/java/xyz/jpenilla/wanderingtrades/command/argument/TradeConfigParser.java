package xyz.jpenilla.wanderingtrades.command.argument;

import java.io.Serial;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.util.ComponentMessageThrowable;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.paper.util.sender.Source;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.ArgumentParser;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.command.Commands;
import xyz.jpenilla.wanderingtrades.config.TradeConfig;
import xyz.jpenilla.wanderingtrades.lang.Messages;

@NullMarked
public final class TradeConfigParser implements ArgumentParser<Source, TradeConfig>, BlockingSuggestionProvider.Strings<Source> {

    public static ParserDescriptor<Source, TradeConfig> tradeConfigParser() {
        return ParserDescriptor.of(new TradeConfigParser(), TradeConfig.class);
    }

    @Override
    public ArgumentParseResult<TradeConfig> parse(
        final CommandContext<Source> commandContext,
        final CommandInput input
    ) {
        final WanderingTrades plugin = commandContext.get(Commands.PLUGIN);
        final TradeConfig tradeConfig = plugin.configManager().tradeConfigs().get(input.readString());
        if (tradeConfig != null) {
            return ArgumentParseResult.success(tradeConfig);
        }
        return ArgumentParseResult.failure(new NoTradeConfigException());
    }

    private static final class NoTradeConfigException extends IllegalArgumentException implements ComponentMessageThrowable {
        @Serial
        private static final long serialVersionUID = 1L;

        @Override
        public Component componentMessage() {
            return Messages.COMMAND_NO_TRADE_CONFIG;
        }
    }

    @Override
    public Iterable<String> stringSuggestions(
        final CommandContext<Source> commandContext,
        final CommandInput input
    ) {
        return List.copyOf(commandContext.get(Commands.PLUGIN).configManager().tradeConfigs().keySet());
    }
}
