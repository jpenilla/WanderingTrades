package xyz.jpenilla.wanderingtrades.gui.dialog;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.gui.Icons;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;

/**
 * Shows dialogs. Showing a dialog closes the player's inventory, and clicks run on the player's scheduler.
 *
 * <p>Only the buttons in a dialog's footer stay in place while its content scrolls, and there are at most two of them.
 * Anything else which is clicked, such as list entries and additional actions, is shown as a link in the content.</p>
 *
 * <p>The escape key presses the right button, so that is always the one which cancels or closes.</p>
 *
 * <p>Text is translated here for the player, as converting a dialog for sending loses translation arguments.</p>
 */
@SuppressWarnings("UnstableApiUsage")
@NullMarked
public final class Dialogs {
    private static final int BODY_WIDTH = 300;
    private static final String KEY_PREFIX = "dialog/";
    /** Links have to send a payload, but the key says everything. */
    private static final BinaryTagHolder NO_PAYLOAD = BinaryTagHolder.binaryTagHolder("{}");

    private final WanderingTrades plugin;
    private final AtomicInteger nextId = new AtomicInteger();
    /**
     * The dialog each player may have open, which the server can't ask the client. Clicking anything closes a dialog,
     * so everything clickable has a key, and clicking it removes the dialog.
     */
    private final Map<UUID, Shown> openDialogs = new ConcurrentHashMap<>();

    public Dialogs(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    /**
     * Closes the player's dialog, if they may have one of these open.
     */
    public void close(final Player player) {
        if (this.openDialogs.remove(player.getUniqueId()) != null) {
            player.closeDialog();
        }
    }

    /**
     * Forgets the player's dialog, for when something else replaced it or they leave.
     */
    public void forget(final Player player) {
        this.openDialogs.remove(player.getUniqueId());
    }

    /**
     * Asks the player to confirm something, with any further lines below the title.
     */
    public void confirm(
        final Player player,
        final ComponentLike title,
        final List<? extends ComponentLike> body,
        final ComponentLike confirmLabel,
        final Consumer<Player> onConfirm,
        final ComponentLike cancelLabel,
        final Consumer<Player> onCancel
    ) {
        final Shown shown = new Shown(this.nextId.getAndIncrement(), player.locale());
        final List<DialogBody> lines = body.stream()
            .<DialogBody>map(line -> DialogBody.plainMessage(shown.text(line), BODY_WIDTH))
            .toList();
        show(
            player,
            shown,
            DialogBase.builder(shown.text(Components.title(title))).body(lines).build(),
            DialogType.confirmation(button(shown, confirmLabel, onConfirm), button(shown, cancelLabel, onCancel))
        );
    }

    /**
     * Asks whether to delete something, with a warning saying what would be deleted.
     */
    public void confirmDelete(
        final Player player,
        final ComponentLike warning,
        final Consumer<Player> onConfirm,
        final Consumer<Player> onCancel
    ) {
        this.confirm(
            player,
            Messages.DELETE_TITLE,
            List.of(warning),
            Icons.label(Icons.DELETE, Messages.DELETE),
            onConfirm,
            Messages.CANCEL,
            onCancel
        );
    }

    /**
     * Shows rows of links, with buttons to close the dialog or to take another action.
     */
    public void menu(
        final Player player,
        final ComponentLike title,
        final List<List<Button>> rows,
        final ComponentLike actionLabel,
        final Consumer<Player> action
    ) {
        final Shown shown = new Shown(this.nextId.getAndIncrement(), player.locale());
        final DialogBase base = menuBase(shown, title, rows);
        show(player, shown, base, DialogType.confirmation(button(shown, actionLabel, action), closeButton(shown)));
    }

    /**
     * Shows rows of links, with a button to close the dialog.
     */
    public void menu(final Player player, final ComponentLike title, final List<List<Button>> rows) {
        final Shown shown = new Shown(this.nextId.getAndIncrement(), player.locale());
        final DialogBase base = menuBase(shown, title, rows);
        show(player, shown, base, DialogType.notice(closeButton(shown)));
    }

    private static DialogBase menuBase(final Shown shown, final ComponentLike title, final List<List<Button>> rows) {
        final List<DialogBody> body = new ArrayList<>();
        for (final List<Button> row : rows) {
            final List<Component> links = row.stream().map(button -> link(shown, button)).toList();
            body.add(DialogBody.plainMessage(shown.text(Component.join(JoinConfiguration.separator(Component.space()), links)), BODY_WIDTH));
        }
        return DialogBase.builder(shown.text(Components.title(title))).body(body).build();
    }

    /**
     * Shows a form. Submitting invalid input shows it again, along with the errors.
     */
    public void form(
        final Player player,
        final Form form,
        final Form.Submit onSubmit,
        final Consumer<Player> onCancel
    ) {
        form(player, form, form.initialValues(), List.of(), onSubmit, onCancel);
    }

    private void form(
        final Player player,
        final Form form,
        final List<String> values,
        final List<ComponentLike> errors,
        final Form.Submit onSubmit,
        final Consumer<Player> onCancel
    ) {
        final Shown shown = new Shown(this.nextId.getAndIncrement(), player.locale());
        final ComponentLike submitLabel = Icons.label(Icons.CHECK, form.submitLabel());
        final ActionButton submit = responseButton(shown, submitLabel, response -> {
            final List<String> submitted = form.read(response);
            return viewer -> {
                final Form.Applied applied = form.apply(submitted);
                if (applied.errors().isEmpty()) {
                    onSubmit.submitted(viewer, applied.changed());
                } else {
                    form(viewer, form, submitted, applied.errors(), onSubmit, onCancel);
                }
            };
        });
        final ActionButton cancel = cancelButton(shown, onCancel);

        final List<DialogBody> body = new ArrayList<>();
        for (final ComponentLike error : errors) {
            body.add(DialogBody.plainMessage(shown.text(Icons.label(Icons.ALERT, error)), BODY_WIDTH));
        }
        final Component note = form.note();
        if (note != null) {
            body.add(DialogBody.plainMessage(shown.text(note), BODY_WIDTH));
        }

        show(
            player,
            shown,
            DialogBase.builder(shown.text(Components.title(form.title())))
                .body(body)
                .inputs(form.inputs(values, shown.locale))
                .build(),
            DialogType.confirmation(submit, cancel)
        );
    }

    private void show(final Player player, final Shown shown, final DialogBase base, final DialogType type) {
        player.closeInventory();
        // Replaces any previous dialog, whose clicks then do nothing
        this.openDialogs.put(player.getUniqueId(), shown);
        player.showDialog(Dialog.create(factory -> factory.empty().base(base).type(type)));
    }

    private static Component link(final Shown shown, final Button button) {
        return Component.textOfChildren(Component.text('['), button.label(), Component.text(']'))
            .clickEvent(ClickEvent.custom(shown.add(new Handler.Action(button.onClick())), NO_PAYLOAD))
            .hoverEvent(HoverEvent.showText(button.tooltip().asComponent()));
    }

    private static ActionButton closeButton(final Shown shown) {
        return button(shown, Messages.CLOSE, _ -> {});
    }

    private static ActionButton cancelButton(final Shown shown, final Consumer<Player> onCancel) {
        return button(shown, Icons.label(Icons.CROSS, Messages.CANCEL), onCancel);
    }

    private static ActionButton button(final Shown shown, final ComponentLike label, final Consumer<Player> action) {
        return actionButton(shown, label, new Handler.Action(action));
    }

    /**
     * Creates a button. The handler reads the response immediately, and returns the action to schedule for the player.
     */
    private static ActionButton responseButton(
        final Shown shown,
        final ComponentLike label,
        final Function<DialogResponseView, Consumer<Player>> handler
    ) {
        return actionButton(shown, label, new Handler.ReadsResponse(handler));
    }

    private static ActionButton actionButton(final Shown shown, final ComponentLike label, final Handler handler) {
        return ActionButton.builder(shown.text(label))
            .action(DialogAction.customClick(shown.add(handler), null))
            .build();
    }

    /**
     * Handles a custom click, if it's from one of these dialogs and that's still the one the player has open. Clients
     * can send any key, but the dialog's id has to match, so this only does what the player could click anyway.
     *
     * @param response the dialog's response, which only handlers reading it need
     */
    public void handleClick(
        final Player player,
        final Key key,
        final @Nullable DialogResponseView response
    ) {
        if (!key.namespace().equals(this.plugin.namespace()) || !key.value().startsWith(KEY_PREFIX)) {
            return;
        }
        final String[] parts = key.value().substring(KEY_PREFIX.length()).split("/");
        final int id;
        final int index;
        try {
            id = Integer.parseInt(parts[0]);
            index = Integer.parseInt(parts[1]);
        } catch (final NumberFormatException | ArrayIndexOutOfBoundsException ex) {
            return;
        }
        final Shown shown = this.openDialogs.get(player.getUniqueId());
        if (shown == null || shown.id != id || index < 0 || index >= shown.handlers.size() || !this.openDialogs.remove(player.getUniqueId(), shown)) {
            return;
        }
        final Consumer<Player> action = switch (shown.handlers.get(index)) {
            case Handler.Action(final Consumer<Player> run) -> run;
            case Handler.ReadsResponse(final Function<DialogResponseView, Consumer<Player>> read) -> {
                if (response == null) {
                    throw new IllegalArgumentException("Click '" + key.asString() + "' needs the dialog's response, but has none");
                }
                yield read.apply(response);
            }
        };
        player.getScheduler().run(this.plugin, _ -> action.accept(player), null);
    }

    /** A link in the content of a dialog. */
    public record Button(ComponentLike label, ComponentLike tooltip, Consumer<Player> onClick) {}

    /**
     * What clicking a button or link does.
     */
    private sealed interface Handler {
        record Action(Consumer<Player> action) implements Handler {}

        /**
         * Reads the dialog's response, returning the action to take.
         */
        record ReadsResponse(Function<DialogResponseView, Consumer<Player>> read) implements Handler {}
    }

    /**
     * A dialog, holding what clicking each of its buttons and links does.
     */
    private final class Shown {
        private final int id;
        private final Locale locale;
        private final List<Handler> handlers = new ArrayList<>();

        private Shown(final int id, final Locale locale) {
            this.id = id;
            this.locale = locale;
        }

        private Component text(final ComponentLike text) {
            return Components.translate(text, this.locale);
        }

        /**
         * Adds a handler, returning the key which its button or link sends when clicked.
         */
        private Key add(final Handler handler) {
            this.handlers.add(handler);
            return Key.key(Dialogs.this.plugin, KEY_PREFIX + this.id + "/" + (this.handlers.size() - 1));
        }
    }
}
