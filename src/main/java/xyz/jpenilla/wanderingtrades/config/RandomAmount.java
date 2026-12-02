package xyz.jpenilla.wanderingtrades.config;

import java.util.concurrent.ThreadLocalRandom;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * An amount which is either fixed, when {@code min} and {@code max} are equal, or picked at random from {@code min}
 * up to, but not including, {@code max}.
 */
@NullMarked
public record RandomAmount(int min, int max) {
    public RandomAmount {
        if (min < 0 || max < min) {
            throw new IllegalArgumentException("Invalid amount: " + min + ":" + max);
        }
    }

    /**
     * Parses a non-negative number, or a range of them in the form {@code min:max} where {@code min} is less than
     * {@code max}.
     *
     * @throws InvalidAmountException if the input isn't either of those
     */
    public static RandomAmount parse(final String input) {
        final String[] parts = input.strip().split(":", -1);
        if (parts.length == 1) {
            final int value = parseInt(input, parts[0]);
            if (value < 0) {
                throw new InvalidAmountException(input, InvalidAmountException.Reason.NEGATIVE, null);
            }
            return new RandomAmount(value, value);
        }
        if (parts.length == 2) {
            final int min = parseInt(input, parts[0]);
            final int max = parseInt(input, parts[1]);
            if (min < 0 || max < 0) {
                throw new InvalidAmountException(input, InvalidAmountException.Reason.NEGATIVE_IN_RANGE, null);
            }
            // Equal bounds would read back as a fixed amount
            if (min >= max) {
                throw new InvalidAmountException(input, InvalidAmountException.Reason.RANGE_ORDER, null);
            }
            return new RandomAmount(min, max);
        }
        throw new InvalidAmountException(input, InvalidAmountException.Reason.NOT_AN_AMOUNT, null);
    }

    private static int parseInt(final String input, final String part) {
        try {
            return Integer.parseInt(part);
        } catch (final NumberFormatException ex) {
            throw new InvalidAmountException(input, InvalidAmountException.Reason.NOT_AN_AMOUNT, ex);
        }
    }

    /**
     * Thrown by {@link #parse}, saying why the input isn't an amount.
     */
    public static final class InvalidAmountException extends IllegalArgumentException {
        private static final long serialVersionUID = 1L;

        private final Reason reason;

        private InvalidAmountException(final String input, final Reason reason, final @Nullable Throwable cause) {
            super("'" + input + "' is not a non-negative number, or a range of them like 0:5", cause);
            this.reason = reason;
        }

        public Reason reason() {
            return this.reason;
        }

        public enum Reason {
            /** Neither a number nor a range. */
            NOT_AN_AMOUNT,
            NEGATIVE,
            /** A range with a negative bound. */
            NEGATIVE_IN_RANGE,
            /** A range whose first number isn't less than its second. */
            RANGE_ORDER
        }
    }

    public int pick() {
        return this.min == this.max ? this.min : ThreadLocalRandom.current().nextInt(this.min, this.max);
    }

    /**
     * The amount in the form {@link #parse} reads.
     */
    @Override
    public String toString() {
        return this.min == this.max ? Integer.toString(this.min) : this.min + ":" + this.max;
    }
}
