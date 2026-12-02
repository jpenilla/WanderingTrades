package xyz.jpenilla.wanderingtrades.gui.dialog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import net.kyori.adventure.text.ComponentLike;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.config.ConfigManager;
import xyz.jpenilla.wanderingtrades.config.RandomAmount;
import xyz.jpenilla.wanderingtrades.lang.Messages;

@NullMarked
public final class FieldParsers {
    private FieldParsers() {
    }

    /**
     * Null for blank input, and otherwise whatever the given parser makes of it.
     */
    public static <T> FieldParser<@Nullable T> blankOr(final FieldParser<T> parser) {
        return input -> input.isBlank() ? null : parser.parse(input);
    }

    /**
     * The input as it is, which must not be blank.
     */
    public static FieldParser<String> nonBlank() {
        return input -> {
            if (input.isBlank()) {
                throw new FieldParser.InvalidInput(Messages.INPUT_ERROR_EMPTY);
            }
            return input;
        };
    }

    /**
     * One value per line, keeping blank lines.
     */
    public static FieldParser<List<String>> lines() {
        // The limit of -1 keeps trailing blank lines
        return input -> new ArrayList<>(input.isEmpty() ? List.of() : Arrays.asList(input.split("\n", -1)));
    }

    /**
     * One value per line, stripped of surrounding whitespace. Blank lines are skipped.
     */
    public static FieldParser<List<String>> nonBlankLines() {
        return input -> input.lines().map(String::strip).filter(line -> !line.isEmpty()).toList();
    }

    /**
     * One name per line, none of which contain spaces. Blank lines and repeated names are skipped.
     */
    public static FieldParser<List<String>> names() {
        return input -> {
            final List<String> names = new ArrayList<>();
            for (final String line : input.lines().toList()) {
                final String name = line.strip();
                requireNoSpaces(name);
                if (!name.isEmpty() && names.stream().noneMatch(name::equalsIgnoreCase)) {
                    names.add(name);
                }
            }
            return names;
        };
    }

    public static FieldParser<Integer> positiveInt() {
        return input -> parseInt(input.strip(), 1, Messages.INPUT_ERROR_POSITIVE, Messages.INPUT_ERROR_NUMBER);
    }

    public static FieldParser<Integer> nonNegativeInt() {
        return input -> parseInt(input.strip(), 0, Messages.INPUT_ERROR_AT_LEAST_0, Messages.INPUT_ERROR_NUMBER);
    }

    public static FieldParser<Integer> intAtLeastNegativeOne() {
        return input -> parseInt(input.strip(), -1, Messages.INPUT_ERROR_AT_LEAST_MINUS_1, Messages.INPUT_ERROR_NUMBER);
    }

    /**
     * An amount, following the rules in {@link RandomAmount#parse}.
     */
    public static FieldParser<RandomAmount> randomAmount() {
        return input -> {
            try {
                return RandomAmount.parse(input);
            } catch (final RandomAmount.InvalidAmountException ex) {
                throw new FieldParser.InvalidInput(switch (ex.reason()) {
                    case NOT_AN_AMOUNT -> Messages.INPUT_ERROR_NUMBER_OR_RANGE;
                    case NEGATIVE -> Messages.INPUT_ERROR_AT_LEAST_0;
                    case NEGATIVE_IN_RANGE -> Messages.INPUT_ERROR_RANGE_AT_LEAST_0;
                    case RANGE_ORDER -> Messages.INPUT_ERROR_RANGE_ORDER;
                });
            }
        };
    }

    /**
     * A name, which must not be empty or already be in use.
     */
    public static FieldParser<String> newName(final Predicate<String> inUse) {
        return input -> {
            final String name = nonBlank().parse(input).strip();
            if (inUse.test(name)) {
                throw new FieldParser.InvalidInput(Messages.INPUT_ERROR_NAME_TAKEN);
            }
            return name;
        };
    }

    /**
     * A {@link #newName} for a trade, which also must not contain dots.
     */
    public static FieldParser<String> newTradeName(final Predicate<String> inUse) {
        final FieldParser<String> newName = newName(inUse);
        return input -> {
            final String name = newName.parse(input);
            // Trade names are part of config paths, where dots separate sections
            if (name.contains(".")) {
                throw new FieldParser.InvalidInput(Messages.INPUT_ERROR_NO_DOTS);
            }
            return name;
        };
    }

    /**
     * A name for a new trade config, following the rules in {@link ConfigManager#newTradeConfigNameError}.
     */
    public static FieldParser<String> newConfigName(final ConfigManager configManager) {
        return input -> {
            final String name = input.strip();
            final ComponentLike error = configManager.newTradeConfigNameError(name);
            if (error != null) {
                throw new FieldParser.InvalidInput(error);
            }
            return name;
        };
    }

    private static void requireNoSpaces(final String name) throws FieldParser.InvalidInput {
        if (name.contains(" ")) {
            throw new FieldParser.InvalidInput(Messages.INPUT_ERROR_NO_SPACES);
        }
    }

    private static int parseInt(
        final String input,
        final int min,
        final ComponentLike tooSmall,
        final ComponentLike notANumber
    ) throws FieldParser.InvalidInput {
        final int value;
        try {
            value = Integer.parseInt(input);
        } catch (final NumberFormatException ex) {
            throw new FieldParser.InvalidInput(notANumber);
        }
        if (value < min) {
            throw new FieldParser.InvalidInput(tooSmall);
        }
        return value;
    }
}
