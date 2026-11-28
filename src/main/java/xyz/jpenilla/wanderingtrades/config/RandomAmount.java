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
     * @throws IllegalArgumentException if the input isn't either of those
     */
    public static RandomAmount parse(final String input) {
        final String[] parts = input.strip().split(":", -1);
        try {
            if (parts.length == 1) {
                final int value = Integer.parseInt(parts[0]);
                return new RandomAmount(value, value);
            }
            if (parts.length == 2) {
                final int min = Integer.parseInt(parts[0]);
                final int max = Integer.parseInt(parts[1]);
                // Equal bounds would read back as a fixed amount
                if (min < max) {
                    return new RandomAmount(min, max);
                }
            }
        } catch (final IllegalArgumentException ex) {
            throw invalid(input, ex);
        }
        throw invalid(input, null);
    }

    private static IllegalArgumentException invalid(final String input, final @Nullable IllegalArgumentException cause) {
        return new IllegalArgumentException(
            "'" + input + "' is not a non-negative number, or a range of them like 0:5",
            cause
        );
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
