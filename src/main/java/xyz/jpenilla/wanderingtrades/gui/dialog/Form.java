package xyz.jpenilla.wanderingtrades.gui.dialog;

import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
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
 * A set of inputs, shown with {@link Dialogs#form(Player, Form, Submit, Consumer)}. Adding a field gives an
 * {@link Input} for getting its value from the {@link Submission}, which is only made once every value is valid.
 *
 * <p>The client only shows hover text for the labels of toggles and text fields. Sliders and choices need labels
 * which explain themselves.</p>
 *
 * <p>The server limits how much a dialog can send back, so text fields have a limit. A value already over it is left
 * out, with a note naming the file to edit. Fields where players may want to enter more say in their tooltip to edit
 * the file instead.</p>
 */
@SuppressWarnings("UnstableApiUsage")
@NullMarked
public final class Form {
    private static final int INPUT_WIDTH = 300;
    private static final int MULTILINE_HEIGHT = 60;
    private static final int MAX_LENGTH = 1024;
    private static final int MAX_MULTILINE_LENGTH = 4096;

    private final ComponentLike title;
    private final List<Field<?, ?>> fields = new ArrayList<>();
    /** The names of values left out for being too long. */
    private final List<ComponentLike> tooLong = new ArrayList<>();
    private ComponentLike submitLabel = Messages.SAVE;
    /** The file the values are saved in, which is required to point players to it for values which may be long. */
    private final @Nullable String file;

    private Form(final ComponentLike title, final @Nullable String file) {
        this.title = title;
        this.file = file;
    }

    public static Form titled(final ComponentLike title) {
        return new Form(title, null);
    }

    public static Form titled(final ComponentLike title, final String file) {
        return new Form(title, file);
    }

    public Input<Boolean> toggle(final ComponentLike label, final ComponentLike tooltip, final boolean initialValue) {
        return this.add(new ToggleField(new Input<>(), withTooltip(label, tooltip), initialValue));
    }

    public <T extends @Nullable Object> Input<T> text(
        final ComponentLike label,
        final ComponentLike tooltip,
        final @Nullable Object initialValue,
        final FieldParser<T> parser
    ) {
        return this.text(label, tooltip, initialValue, parser, false);
    }

    /**
     * Adds a text field.
     *
     * @param mayBeLong whether players may want to enter more than fits, in which case the tooltip says to edit the
     *     file instead
     */
    public <T extends @Nullable Object> Input<T> text(
        final ComponentLike label,
        final ComponentLike tooltip,
        final @Nullable Object initialValue,
        final FieldParser<T> parser,
        final boolean mayBeLong
    ) {
        return this.textField(label, label, tooltip, Objects.toString(initialValue, ""), false, mayBeLong, parser);
    }

    /**
     * Adds a text field without a tooltip.
     */
    public <T extends @Nullable Object> Input<T> text(
        final ComponentLike label,
        final @Nullable Object initialValue,
        final FieldParser<T> parser
    ) {
        return this.textField(label, label, null, Objects.toString(initialValue, ""), false, false, parser);
    }

    /**
     * Adds a button which cycles through options when clicked, showing the label and the selected option.
     *
     * @throws IllegalArgumentException if the initial value isn't one of the options
     */
    public <T> Input<T> choice(final ComponentLike label, final List<Choice<T>> options, final T initialValue) {
        final int initial = options.stream().map(Choice::value).toList().indexOf(initialValue);
        if (initial == -1) {
            throw new IllegalArgumentException("The initial value isn't an option: " + initialValue);
        }
        return this.add(new ChoiceField<>(new Input<>(), label, options, initial));
    }

    /**
     * Adds a slider for a whole number. An initial value outside the bounds is moved to the nearest one.
     */
    public Input<Integer> slider(final ComponentLike label, final int initialValue, final int min, final int max) {
        return this.slider(label, "%s: %s", initialValue, min, max, Math::round);
    }

    /**
     * Adds a slider showing a fraction from 0 to 1 as a percentage.
     */
    public Input<Double> percentage(final ComponentLike label, final double initialValue) {
        return this.fraction(label, "%s: %s%%", initialValue);
    }

    /**
     * Adds a slider showing a fraction from 0 to 1 as a number from 0 to 100, for values which are relative to others.
     */
    public Input<Double> weight(final ComponentLike label, final double initialValue) {
        return this.fraction(label, "%s: %s", initialValue);
    }

    private Input<Double> fraction(final ComponentLike label, final String format, final double initialValue) {
        // Going through the decimal representation avoids values such as 0.3499999940395355
        return this.slider(
            label,
            format,
            (float) (initialValue * 100),
            0,
            100,
            value -> new BigDecimal(Float.toString(value)).movePointLeft(2).doubleValue()
        );
    }

    private <T> Input<T> slider(
        final ComponentLike label,
        final String format,
        final float initialValue,
        final float min,
        final float max,
        final Function<Float, T> convert
    ) {
        return this.add(new SliderField<>(new Input<>(), label, format, Math.clamp(initialValue, min, max), min, max, convert));
    }

    /**
     * Adds a text field spanning multiple lines for a list, initially showing one value per line and saying so in its
     * label.
     */
    public Input<List<String>> lines(
        final ComponentLike label,
        final ComponentLike tooltip,
        final List<String> initialValue,
        final FieldParser<List<String>> parser
    ) {
        final Component inputLabel = Messages.TEXT_ONE_PER_LINE.arguments(Messages.argument("field", label));
        return this.textField(inputLabel, label, tooltip, String.join("\n", initialValue), true, true, parser);
    }

    /**
     * Adds a text field, unless its value is already too long to fit, in which case the note names it instead.
     *
     * @param name what the note calls the field
     */
    private <T extends @Nullable Object> Input<T> textField(
        final @Nullable ComponentLike label,
        final ComponentLike name,
        final @Nullable ComponentLike tooltip,
        final String initialValue,
        final boolean multiline,
        final boolean mayBeLong,
        final FieldParser<T> parser
    ) {
        if (initialValue.length() > maxLength(multiline)) {
            this.tooLong.add(name);
            return new Input<>();
        }
        final ComponentLike fullTooltip = !mayBeLong || tooltip == null ? tooltip : Component.textOfChildren(
            tooltip,
            Component.newline(),
            Messages.TEXT_LONGER.arguments(Messages.argument("file", this.file()))
        );
        final ComponentLike shownLabel = label == null || fullTooltip == null ? label : withTooltip(label, fullTooltip);
        return this.add(new TextField<>(new Input<>(), shownLabel, initialValue, multiline, parser));
    }

    private <T extends @Nullable Object> Input<T> add(final Field<?, T> field) {
        this.fields.add(field);
        return field.input();
    }

    private String file() {
        return Objects.requireNonNull(this.file, "The form needs the file its values are saved in");
    }

    /**
     * Sets the label of the submit button, for forms whose values aren't saved right away.
     */
    public Form submitLabel(final ComponentLike label) {
        this.submitLabel = label;
        return this;
    }

    ComponentLike title() {
        return this.title;
    }

    ComponentLike submitLabel() {
        return this.submitLabel;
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

    List<Value<?>> initialValues() {
        return this.fields.stream().<Value<?>>map(Form::initialValue).toList();
    }

    List<DialogInput> inputs(final List<Value<?>> values, final Locale locale) {
        final List<DialogInput> inputs = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            inputs.add(values.get(i).input(inputKey(i), locale));
        }
        return inputs;
    }

    List<Value<?>> read(final DialogResponseView response) {
        final List<Value<?>> values = new ArrayList<>();
        for (int i = 0; i < this.fields.size(); i++) {
            values.add(read(this.fields.get(i), response, inputKey(i)));
        }
        return values;
    }

    private static <R> Value<R> initialValue(final Field<R, ?> field) {
        return new Value<>(field, field.initialValue());
    }

    private static <R> Value<R> read(final Field<R, ?> field, final DialogResponseView response, final String key) {
        return new Value<>(field, field.read(response, key));
    }

    /**
     * Parses the values, giving either the submission or why values were invalid.
     */
    Parsed parse(final List<Value<?>> values) {
        final Map<Input<?>, @Nullable Object> parsed = new HashMap<>();
        final Set<Input<?>> changed = new HashSet<>();
        final List<ComponentLike> errors = new ArrayList<>();
        for (final Value<?> value : values) {
            try {
                parsed.put(value.field().input(), value.parse());
                if (value.changed()) {
                    changed.add(value.field().input());
                }
            } catch (final FieldParser.InvalidInput ex) {
                final ComponentLike label = value.field().label();
                errors.add(label == null ? ex.error() : Component.textOfChildren(label, Component.text(": "), ex.error()));
            }
        }
        return errors.isEmpty() ? new Parsed.Valid(new Submission(parsed, changed)) : new Parsed.Invalid(errors);
    }

    /**
     * A field's value, as the player left it.
     */
    record Value<R>(Field<R, ?> field, R value) {
        private DialogInput input(final String key, final Locale locale) {
            return this.field.dialogInput(key, this.value, locale);
        }

        private @Nullable Object parse() throws FieldParser.InvalidInput {
            return this.field.parse(this.value);
        }

        private boolean changed() {
            return !this.value.equals(this.field.initialValue());
        }
    }

    /**
     * The result of {@link #parse}.
     */
    sealed interface Parsed {
        record Valid(Submission submission) implements Parsed {}

        /**
         * @param errors why values were invalid
         */
        record Invalid(List<ComponentLike> errors) implements Parsed {}
    }

    /**
     * A field in a form, for getting its value once submitted.
     *
     * @param <T> the type of its value
     */
    @SuppressWarnings("unused")
    public static final class Input<T extends @Nullable Object> {
        private Input() {
        }
    }

    /**
     * The values of a submitted form, all of which are valid.
     */
    public static final class Submission {
        private final Map<Input<?>, @Nullable Object> values;
        private final Set<Input<?>> changed;

        private Submission(final Map<Input<?>, @Nullable Object> values, final Set<Input<?>> changed) {
            this.values = values;
            this.changed = changed;
        }

        /**
         * @throws IllegalArgumentException if the input isn't in the form, such as one left out for being too long
         */
        @SuppressWarnings("unchecked")
        public <T extends @Nullable Object> T get(final Input<T> input) {
            if (!this.values.containsKey(input)) {
                throw new IllegalArgumentException("The input isn't in the form");
            }
            return (T) this.values.get(input);
        }

        public boolean changed(final Input<?> input) {
            return this.changed.contains(input);
        }

        /**
         * Whether the player changed any values, so whether there's anything to save.
         */
        public boolean changed() {
            return !this.changed.isEmpty();
        }

        /**
         * Passes the value to the setter if the player changed it, which avoids undoing changes made elsewhere while
         * the dialog was open.
         */
        public <T extends @Nullable Object> void ifChanged(final Input<T> input, final Consumer<? super T> setter) {
            if (this.changed(input)) {
                setter.accept(this.get(input));
            }
        }
    }

    /**
     * An option for {@link #choice}.
     */
    public record Choice<T>(T value, ComponentLike label) {}

    /**
     * What to do once a form is submitted with valid values.
     */
    @FunctionalInterface
    public interface Submit {
        void submitted(Player player, Submission values);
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

    /**
     * @param <R> the type of the field's input
     * @param <T> the type of its value
     */
    private sealed interface Field<R, T extends @Nullable Object> {
        Input<T> input();

        @Nullable ComponentLike label();

        R initialValue();

        DialogInput dialogInput(String key, R value, Locale locale);

        R read(DialogResponseView response, String key);

        T parse(R value) throws FieldParser.InvalidInput;
    }

    private record ToggleField(Input<Boolean> input, ComponentLike label, Boolean initialValue) implements Field<Boolean, Boolean> {
        @Override
        public DialogInput dialogInput(final String key, final Boolean value, final Locale locale) {
            return DialogInput.bool(key, Components.translate(this.label, locale))
                .initial(value)
                .build();
        }

        @Override
        public Boolean read(final DialogResponseView response, final String key) {
            return Objects.requireNonNullElse(response.getBoolean(key), this.initialValue);
        }

        @Override
        public Boolean parse(final Boolean value) {
            return value;
        }
    }

    /**
     * A field whose input is the index of the selected option, which is also the id the client sends back.
     */
    private record ChoiceField<T>(
        Input<T> input,
        ComponentLike label,
        List<Choice<T>> options,
        Integer initialValue
    ) implements Field<Integer, T> {
        @Override
        public DialogInput dialogInput(final String key, final Integer value, final Locale locale) {
            final List<SingleOptionDialogInput.OptionEntry> entries = new ArrayList<>();
            for (int i = 0; i < this.options.size(); i++) {
                entries.add(SingleOptionDialogInput.OptionEntry.create(Integer.toString(i), Components.translate(this.options.get(i).label(), locale), i == value));
            }
            return DialogInput.singleOption(key, Components.translate(this.label, locale), entries)
                .width(INPUT_WIDTH)
                .build();
        }

        @Override
        public Integer read(final DialogResponseView response, final String key) {
            final String id = response.getText(key);
            // Clients can send any id
            return IntStream.range(0, this.options.size())
                .filter(i -> Integer.toString(i).equals(id))
                .boxed()
                .findFirst()
                .orElse(this.initialValue);
        }

        @Override
        public T parse(final Integer value) {
            return this.options.get(value).value();
        }
    }

    private record SliderField<T>(
        Input<T> input,
        ComponentLike label,
        String format,
        Float initialValue,
        float min,
        float max,
        Function<Float, T> convert
    ) implements Field<Float, T> {
        @Override
        public DialogInput dialogInput(final String key, final Float value, final Locale locale) {
            return DialogInput.numberRange(key, Components.translate(this.label, locale), this.min, this.max)
                .width(INPUT_WIDTH)
                .labelFormat(this.format)
                .initial(value)
                .step(1F)
                .build();
        }

        @Override
        public Float read(final DialogResponseView response, final String key) {
            final Float value = response.getFloat(key);
            // Clients can send any number
            return value != null && value >= this.min && value <= this.max ? value : this.initialValue;
        }

        @Override
        public T parse(final Float value) {
            return this.convert.apply(value);
        }
    }

    private record TextField<T extends @Nullable Object>(
        Input<T> input,
        @Nullable ComponentLike label,
        String initialValue,
        boolean multiline,
        FieldParser<T> parser
    ) implements Field<String, T> {
        @Override
        public DialogInput dialogInput(final String key, final String value, final Locale locale) {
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
        public T parse(final String value) throws FieldParser.InvalidInput {
            return this.parser.parse(value);
        }
    }
}
