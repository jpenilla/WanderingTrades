package xyz.jpenilla.wanderingtrades.gui;

import net.kyori.adventure.text.ComponentLike;
import org.jspecify.annotations.NullMarked;

/**
 * Turns the text of a form field into a value.
 */
@NullMarked
@FunctionalInterface
interface Parser<T> {
    T parse(String input) throws InvalidInput;

    /**
     * Thrown for input which can't be accepted, with a message to show to the player.
     */
    final class InvalidInput extends Exception {
        private static final long serialVersionUID = 1L;

        private final transient ComponentLike error;

        InvalidInput(final ComponentLike error) {
            super(null, null, false, false);
            this.error = error;
        }

        ComponentLike error() {
            return this.error;
        }
    }
}
