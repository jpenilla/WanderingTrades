package xyz.jpenilla.wanderingtrades.gui;

import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;

/**
 * A set of inputs bound to setters, shown with {@link Dialogs#form(Player, Form, Submit, Consumer)}. Setters only run once the player submits, and only
 * if the input for every field is valid. Only the setters for values the player changed run, which avoids undoing
 * changes made elsewhere while the dialog was open.
 *
 * <p>Values are passed around as strings, so that they can be shown again as the player left them.</p>
 *
 * <p>The client only shows hover text for the labels of toggles and text fields. Sliders and choices need labels
 * which explain themselves.</p>
 *
 * <p>The server limits how much a dialog can send back, so text fields have a limit. A value already over it is left
 * out, with a note naming the file to edit. Fields where players may want to enter more say in their tooltip to edit
 * the file instead.</p>
 */
@NullMarked
public final class Form {
    private static final int INPUT_WIDTH = 300;
    private static final int MULTILINE_HEIGHT = 60;
    private static final int MAX_LENGTH = 1024;
    private static final int MAX_MULTILINE_LENGTH = 4096;

    private final ComponentLike title;
    private final List<Field> fields = new ArrayList<>();
    /** The names of values left out for being too long. */
    private final List<ComponentLike> tooLong = new ArrayList<>();
    private final List<Dialogs.Button> actions = new ArrayList<>();
    private ComponentLike submitLabel = Messages.SAVE;
    /** The file the values are saved in, which is required to point players to it for values which may be long. */
    private final @Nullable String file;

    private Form(final ComponentLike title, final @Nullable String file) {
        this.title = title;
        this.file = file;
    }

    static Form titled(final ComponentLike title) {
        return new Form(title, null);
    }

    static Form titled(final ComponentLike title, final String file) {
        return new Form(title, file);
    }

    Form toggle(
        final ComponentLike label,
        final ComponentLike tooltip,
        final boolean initialValue,
        final Consumer<Boolean> setter
    ) {
        this.fields.add(new ToggleField(withTooltip(label, tooltip), Boolean.toString(initialValue), setter));
        return this;
    }

    <T> Form text(
        final ComponentLike label,
        final ComponentLike tooltip,
        final @Nullable Object initialValue,
        final Parser<T> parser,
        final Consumer<? super T> setter
    ) {
        return this.text(label, tooltip, initialValue, parser, setter, false);
    }

    /**
     * Adds a text field.
     *
     * @param mayBeLong whether players may want to enter more than fits, in which case the tooltip says to edit the
     *     file instead
     */
    <T> Form text(
        final ComponentLike label,
        final ComponentLike tooltip,
        final @Nullable Object initialValue,
        final Parser<T> parser,
        final Consumer<? super T> setter,
        final boolean mayBeLong
    ) {
        return this.textField(label, label, tooltip, Objects.toString(initialValue, ""), false, mayBeLong, parser, setter);
    }

    /**
     * Adds a text field without a tooltip.
     */
    <T> Form text(
        final ComponentLike label,
        final @Nullable Object initialValue,
        final Parser<T> parser,
        final Consumer<? super T> setter
    ) {
        return this.textField(label, label, null, Objects.toString(initialValue, ""), false, false, parser, setter);
    }

    /**
     * Adds a button which cycles through options when clicked, showing the label and the selected option.
     *
     * @throws IllegalArgumentException if the initial value isn't one of the options
     */
    <T> Form choice(
        final ComponentLike label,
        final List<Choice<T>> options,
        final T initialValue,
        final Consumer<? super T> setter
    ) {
        final int initial = options.stream().map(Choice::value).toList().indexOf(initialValue);
        if (initial == -1) {
            throw new IllegalArgumentException("The initial value isn't an option: " + initialValue);
        }
        final List<ComponentLike> labels = options.stream().map(Choice::label).toList();
        final Consumer<Integer> select = index -> setter.accept(options.get(index).value());
        this.fields.add(new ChoiceField(label, labels, Integer.toString(initial), select));
        return this;
    }

    /**
     * Adds a slider for a whole number. An initial value outside the bounds is moved to the nearest one.
     */
    Form slider(
        final ComponentLike label,
        final int initialValue,
        final int min,
        final int max,
        final Consumer<Integer> setter
    ) {
        return this.slider(label, "%s: %s", initialValue, min, max, value -> setter.accept(Math.round(value)));
    }

    /**
     * Adds a slider showing a fraction from 0 to 1 as a percentage.
     */
    Form percentage(final ComponentLike label, final double initialValue, final Consumer<Double> setter) {
        return this.fraction(label, "%s: %s%%", initialValue, setter);
    }

    /**
     * Adds a slider showing a fraction from 0 to 1 as a number from 0 to 100, for values which are relative to others.
     */
    Form weight(final ComponentLike label, final double initialValue, final Consumer<Double> setter) {
        return this.fraction(label, "%s: %s", initialValue, setter);
    }

    private Form fraction(
        final ComponentLike label,
        final String format,
        final double initialValue,
        final Consumer<Double> setter
    ) {
        // Going through the decimal representation avoids saving values such as 0.3499999940395355
        return this.slider(
            label,
            format,
            (float) (initialValue * 100),
            0,
            100,
            value -> setter.accept(new BigDecimal(Float.toString(value)).movePointLeft(2).doubleValue())
        );
    }

    private Form slider(
        final ComponentLike label,
        final String format,
        final float initialValue,
        final float min,
        final float max,
        final Consumer<Float> setter
    ) {
        final String initial = Float.toString(Math.clamp(initialValue, min, max));
        this.fields.add(new SliderField(label, format, initial, min, max, setter));
        return this;
    }

    /**
     * Adds a text field spanning multiple lines for a list, initially showing one value per line and saying so in its
     * label.
     */
    Form lines(
        final ComponentLike label,
        final ComponentLike tooltip,
        final List<String> initialValue,
        final Parser<List<String>> parser,
        final Consumer<? super List<String>> setter
    ) {
        final Component inputLabel = Messages.TEXT_ONE_PER_LINE.arguments(Messages.argument("field", label));
        return this.textField(inputLabel, label, tooltip, String.join("\n", initialValue), true, true, parser, setter);
    }

    /**
     * Adds a text field, unless its value is already too long to fit, in which case the note names it instead.
     *
     * @param name what the note calls the field
     */
    private <T> Form textField(
        final @Nullable ComponentLike label,
        final ComponentLike name,
        final @Nullable ComponentLike tooltip,
        final String initialValue,
        final boolean multiline,
        final boolean mayBeLong,
        final Parser<T> parser,
        final Consumer<? super T> setter
    ) {
        if (initialValue.length() > maxLength(multiline)) {
            this.tooLong.add(name);
            return this;
        }
        final ComponentLike fullTooltip = !mayBeLong || tooltip == null ? tooltip : Component.textOfChildren(
            tooltip,
            Component.newline(),
            Messages.TEXT_LONGER.arguments(Messages.argument("file", this.file()))
        );
        final ComponentLike shownLabel = label == null || fullTooltip == null ? label : withTooltip(label, fullTooltip);
        this.fields.add(new TextField<>(shownLabel, initialValue, multiline, parser, setter));
        return this;
    }

    private String file() {
        return Objects.requireNonNull(this.file, "The form needs the file its values are saved in");
    }

    /**
     * Adds a link above the inputs, for an action other than submitting or cancelling. Following it discards the
     * player's input.
     */
    Form action(final ComponentLike label, final ComponentLike tooltip, final Consumer<Player> callback) {
        this.actions.add(new Dialogs.Button(label, tooltip, callback));
        return this;
    }

    /**
     * Sets the label of the submit button, for forms whose values aren't saved right away.
     */
    Form submitLabel(final ComponentLike label) {
        this.submitLabel = label;
        return this;
    }

    ComponentLike title() {
        return this.title;
    }

    ComponentLike submitLabel() {
        return this.submitLabel;
    }

    List<Dialogs.Button> actions() {
        return this.actions;
    }

    /**
     * Text to show above the inputs, naming any values which were too long to be given one.
     */
    @Nullable Component note() {
        if (this.tooLong.isEmpty()) {
            return null;
        }
        final TranslatableComponent message = this.tooLong.size() == 1
            ? Messages.TEXT_TOO_LONG
            : Messages.TEXT_TOO_LONG_MULTIPLE;
        return message.arguments(
            Messages.argument("fields", Component.join(JoinConfiguration.commas(true), this.tooLong)),
            Messages.argument("file", this.file())
        );
    }

    List<String> initialValues() {
        return this.fields.stream().map(Field::initialValue).toList();
    }

    List<DialogInput> inputs(final List<String> values, final Locale locale) {
        final List<DialogInput> inputs = new ArrayList<>();
        for (int i = 0; i < this.fields.size(); i++) {
            inputs.add(this.fields.get(i).input(inputKey(i), values.get(i), locale));
        }
        return inputs;
    }

    List<String> read(final DialogResponseView response) {
        final List<String> values = new ArrayList<>();
        for (int i = 0; i < this.fields.size(); i++) {
            values.add(this.fields.get(i).read(response, inputKey(i)));
        }
        return values;
    }

    /**
     * Applies the changed values if all values are valid. Otherwise, nothing is changed and the errors are returned.
     */
    Applied apply(final List<String> values) {
        final List<Runnable> changes = new ArrayList<>();
        final List<ComponentLike> errors = new ArrayList<>();
        for (int i = 0; i < this.fields.size(); i++) {
            final Field field = this.fields.get(i);
            try {
                final Runnable change = field.parse(values.get(i));
                if (!values.get(i).equals(field.initialValue())) {
                    changes.add(change);
                }
            } catch (final Parser.InvalidInput ex) {
                final ComponentLike label = field.label();
                errors.add(label == null ? ex.error() : Component.textOfChildren(label, Component.text(": "), ex.error()));
            }
        }
        if (errors.isEmpty()) {
            changes.forEach(Runnable::run);
        }
        return new Applied(errors, errors.isEmpty() && !changes.isEmpty());
    }

    /**
     * An option for {@link #choice}.
     */
    record Choice<T>(T value, ComponentLike label) {}

    /**
     * The result of {@link #apply}.
     *
     * @param errors why values were invalid, if any were
     * @param changed whether any values were changed
     */
    record Applied(List<ComponentLike> errors, boolean changed) {}

    /**
     * What to do once a form's values are applied.
     */
    @FunctionalInterface
    public interface Submit {
        /**
         * @param changed whether the player changed any values, so whether there's anything to save
         */
        void submitted(Player player, boolean changed);
    }

    private static String inputKey(final int index) {
        return "field" + index;
    }

    private static ComponentLike withTooltip(final ComponentLike label, final ComponentLike tooltip) {
        return label.asComponent().hoverEvent(HoverEvent.showText(tooltip.asComponent()));
    }

    private static int maxLength(final boolean multiline) {
        return multiline ? MAX_MULTILINE_LENGTH : MAX_LENGTH;
    }

    private sealed interface Field {
        @Nullable ComponentLike label();

        String initialValue();

        DialogInput input(String key, String value, Locale locale);

        String read(DialogResponseView response, String key);

        /**
         * Parses a value, returning the change to apply for it.
         */
        Runnable parse(String value) throws Parser.InvalidInput;
    }

    private record ToggleField(ComponentLike label, String initialValue, Consumer<Boolean> setter) implements Field {
        @Override
        public DialogInput input(final String key, final String value, final Locale locale) {
            return DialogInput.bool(key, Components.translate(this.label, locale))
                .initial(Boolean.parseBoolean(value))
                .build();
        }

        @Override
        public String read(final DialogResponseView response, final String key) {
            return Objects.toString(response.getBoolean(key), this.initialValue());
        }

        @Override
        public Runnable parse(final String value) {
            return () -> this.setter.accept(Boolean.parseBoolean(value));
        }
    }

    /**
     * A field whose values are the indexes of its options, which are also the ids the client sends back.
     */
    private record ChoiceField(
        ComponentLike label,
        List<ComponentLike> options,
        String initialValue,
        Consumer<Integer> setter
    ) implements Field {
        @Override
        public DialogInput input(final String key, final String value, final Locale locale) {
            final List<SingleOptionDialogInput.OptionEntry> entries = new ArrayList<>();
            for (int i = 0; i < this.options.size(); i++) {
                final String id = Integer.toString(i);
                entries.add(SingleOptionDialogInput.OptionEntry.create(id, Components.translate(this.options.get(i), locale), id.equals(value)));
            }
            return DialogInput.singleOption(key, Components.translate(this.label, locale), entries)
                .width(INPUT_WIDTH)
                .build();
        }

        @Override
        public String read(final DialogResponseView response, final String key) {
            final String id = response.getText(key);
            // Clients can send any id
            final boolean valid = id != null && IntStream.range(0, this.options.size()).mapToObj(Integer::toString).anyMatch(id::equals);
            return valid ? id : this.initialValue;
        }

        @Override
        public Runnable parse(final String value) {
            return () -> this.setter.accept(Integer.parseInt(value));
        }
    }

    private record SliderField(
        ComponentLike label,
        String format,
        String initialValue,
        float min,
        float max,
        Consumer<Float> setter
    ) implements Field {
        @Override
        public DialogInput input(final String key, final String value, final Locale locale) {
            return DialogInput.numberRange(key, Components.translate(this.label, locale), this.min, this.max)
                .width(INPUT_WIDTH)
                .labelFormat(this.format)
                .initial(Float.parseFloat(value))
                .step(1F)
                .build();
        }

        @Override
        public String read(final DialogResponseView response, final String key) {
            return Objects.toString(response.getFloat(key), this.initialValue());
        }

        @Override
        public Runnable parse(final String value) {
            return () -> this.setter.accept(Float.parseFloat(value));
        }
    }

    private record TextField<T>(
        @Nullable ComponentLike label,
        String initialValue,
        boolean multiline,
        Parser<T> parser,
        Consumer<? super T> setter
    ) implements Field {
        @Override
        public DialogInput input(final String key, final String value, final Locale locale) {
            return DialogInput.text(key, this.label == null ? Component.empty() : Components.translate(this.label, locale))
                .labelVisible(this.label != null)
                .width(INPUT_WIDTH)
                .maxLength(Form.maxLength(this.multiline))
                .multiline(this.multiline ? TextDialogInput.MultilineOptions.create(null, MULTILINE_HEIGHT) : null)
                .initial(value)
                .build();
        }

        @Override
        public String read(final DialogResponseView response, final String key) {
            return Objects.requireNonNullElse(response.getText(key), "");
        }

        @Override
        public Runnable parse(final String value) throws Parser.InvalidInput {
            final T parsed = this.parser.parse(value);
            return () -> this.setter.accept(parsed);
        }
    }
}
