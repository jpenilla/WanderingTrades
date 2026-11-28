package xyz.jpenilla.wanderingtrades.gui.transform;

import java.util.Locale;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.incendo.interfaces.core.transform.InterfaceProperty;
import org.incendo.interfaces.core.transform.ReactiveTransform;
import org.incendo.interfaces.core.view.InterfaceView;
import org.incendo.interfaces.paper.PlayerViewer;
import org.incendo.interfaces.paper.element.ItemStackElement;
import org.incendo.interfaces.paper.pane.ChestPane;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.ItemBuilder;

/**
 * A slot for choosing an item. It holds a copy of what the player clicks it with, so no items move in or out.
 */
@NullMarked
public final class SlotTransform implements ReactiveTransform<ChestPane, PlayerViewer, InterfaceProperty<?>> {
    private final ItemStack emptyItem;
    private final int x;
    private final int y;
    private final InterfaceProperty<@Nullable ItemStack> item;
    private @Nullable ItemStack saved;

    public SlotTransform(
        final ItemStack emptyItem,
        final int x,
        final int y
    ) {
        this.emptyItem = emptyItem;
        this.x = x;
        this.y = y;
        this.item = InterfaceProperty.of(null);
    }

    /**
     * Fills the slot with a saved item, which the player can restore after removing it.
     */
    public void load(final @Nullable ItemStack stack) {
        this.saved = stack;
        this.item.set(stack);
    }

    public @Nullable ItemStack item() {
        return this.item.get();
    }

    @Override
    public InterfaceProperty<?>[] properties() {
        return new InterfaceProperty<?>[]{this.item};
    }

    @Override
    public ChestPane apply(final ChestPane pane, final InterfaceView<ChestPane, PlayerViewer> view) {
        final ItemStack item = this.item.get();
        final ItemStackElement<ChestPane> element = item == null
            ? this.emptyElement(view.viewer().player().locale())
            : this.presentElement(item);
        return pane.element(element, this.x, this.y);
    }

    private ItemStackElement<ChestPane> emptyElement(final Locale locale) {
        final ItemStack saved = this.saved;
        final ItemStack shown = saved == null
            ? this.emptyItem
            : ItemBuilder.create(this.emptyItem)
                .addLore(Messages.TRADE_SLOT_RESTORE.arguments(Messages.argument("item", saved.effectiveName())))
                .build();
        return ItemStackElement.of(Components.translate(shown, locale), context -> {
            final ItemStack cursor = context.cause().getCursor();
            if (cursor != null && !cursor.isEmpty()) {
                this.item.set(cursor.clone());
            } else if (saved != null && context.cause().getClick() != ClickType.MIDDLE) {
                this.item.set(saved);
            }
        });
    }

    private ItemStackElement<ChestPane> presentElement(final ItemStack item) {
        return ItemStackElement.of(item, context -> {
            final ItemStack cursor = context.cause().getCursor();
            final boolean holding = cursor != null && !cursor.isEmpty();
            if (context.cause().getClick() == ClickType.MIDDLE) {
                // Cloning as in creative mode, which doesn't happen by itself as the click is cancelled
                final Player player = context.viewer().player();
                if (!holding && player.getGameMode() == GameMode.CREATIVE) {
                    player.setItemOnCursor(item.asQuantity(item.getMaxStackSize()));
                }
                return;
            }
            this.item.set(holding ? cursor.clone() : null);
        });
    }
}
