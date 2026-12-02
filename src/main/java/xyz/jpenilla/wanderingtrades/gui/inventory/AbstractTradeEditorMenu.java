package xyz.jpenilla.wanderingtrades.gui.inventory;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.gui.HeadSkins;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.HeadBuilder;
import xyz.jpenilla.wanderingtrades.util.ItemBuilder;

/**
 * A chest menu for choosing the items of a trade, which requires access to the player's inventory. Other values
 * are edited with dialogs, and as in those, save is to the left of cancel, here in the bottom right corner.
 */
@NullMarked
abstract class AbstractTradeEditorMenu extends ChestMenu {
    protected static final int ITEM_ROW = 1;
    protected static final int BUTTON_ROW = 2;
    protected static final int RESULT_COLUMN = 5;

    protected final ItemSlot ingredientOne = new ItemSlot(
        emptySlot(Messages.TRADE_INGREDIENT_1, Messages.TRADE_SLOT_REQUIRED),
        1,
        ITEM_ROW
    );
    protected final ItemSlot ingredientTwo = new ItemSlot(
        emptySlot(Messages.TRADE_INGREDIENT_2, Messages.TRADE_SLOT_OPTIONAL),
        3,
        ITEM_ROW
    );

    /** Describes the items needed before saving does anything. */
    private final ComponentLike saveRequirement;

    protected AbstractTradeEditorMenu(final WanderingTrades plugin, final ComponentLike saveRequirement) {
        super(plugin, 3);
        this.saveRequirement = saveRequirement;
    }

    /**
     * Adds everything specific to this menu, including whatever shows the result.
     */
    protected abstract void renderContents();

    protected abstract void save(Player player);

    /**
     * Returns to where the editor was opened from.
     */
    protected abstract void back(Player player);

    /**
     * The item shown in an empty slot, saying whether an item is needed there.
     */
    protected static ItemStack emptySlot(final ComponentLike name, final ComponentLike requirement) {
        return ItemBuilder.create(Material.STRUCTURE_VOID)
            .customName(actionName(name))
            .lore(requirement, Messages.TRADE_SLOT_CLICK_WITH_ITEM)
            .build();
    }

    @Override
    protected final void render() {
        final ItemStack plus = new HeadBuilder(HeadSkins.LIGHT_BLUE_PLUS)
            .customName(Component.text('+', NamedTextColor.WHITE))
            .build();
        final ItemStack equals = new HeadBuilder(HeadSkins.LIGHT_BLUE_EQUALS)
            .customName(Component.text('=', NamedTextColor.WHITE))
            .build();
        final ItemStack cancel = new HeadBuilder(HeadSkins.RED_X_ON_BLACK)
            .customName(exitName(Messages.CANCEL))
            .build();
        final ItemStack save = new HeadBuilder(HeadSkins.GREEN_CHECK_ON_BLACK)
            .customName(actionName(Messages.SAVE))
            .lore(detail(this.saveRequirement))
            .build();

        final ItemStack filler = filler();
        for (int slot = 0; slot < this.getInventory().getSize(); slot++) {
            this.getInventory().setItem(slot, filler);
        }
        this.ingredientOne.place();
        this.set(2, ITEM_ROW, plus);
        this.ingredientTwo.place();
        this.set(4, ITEM_ROW, equals);
        this.button(7, BUTTON_ROW, save, this::save);
        this.button(8, BUTTON_ROW, cancel, this::cancel);
        this.renderContents();
    }

    @Override
    protected void closedByPlayer(final Player player) {
        this.cancel(player);
    }

    private void cancel(final Player player) {
        player.sendMessage(Components.prefixed(Messages.EDIT_CANCELLED));
        this.back(player);
    }

    /**
     * A slot for choosing an item. It holds a copy of what the player clicks it with, so no items move in or out.
     */
    protected final class ItemSlot {
        private final ItemStack emptyItem;
        private final int x;
        private final int y;
        private @Nullable ItemStack item;
        /** The last item removed by clicking without one, which clicking the empty slot puts back. */
        private @Nullable ItemStack removed;

        ItemSlot(final ItemStack emptyItem, final int x, final int y) {
            this.emptyItem = emptyItem;
            this.x = x;
            this.y = y;
        }

        /**
         * Fills the slot with a saved item.
         */
        void load(final @Nullable ItemStack stack) {
            this.item = stack;
        }

        @Nullable ItemStack item() {
            return this.item;
        }

        private void choose(final @Nullable ItemStack stack) {
            this.item = stack;
            // Other parts may depend on the item too
            AbstractTradeEditorMenu.this.redraw();
        }

        void place() {
            final ItemStack item = this.item;
            if (item == null) {
                this.placeEmpty();
            } else {
                this.placePresent(item);
            }
        }

        private void placeEmpty() {
            final ItemStack removed = this.removed;
            final ItemStack shown = removed == null
                ? this.emptyItem
                : ItemBuilder.create(this.emptyItem)
                    .addLore(Messages.TRADE_SLOT_RESTORE.arguments(Messages.argument("item", removed.effectiveName())))
                    .build();
            AbstractTradeEditorMenu.this.set(this.x, this.y, Components.translate(shown, AbstractTradeEditorMenu.this.locale()), event -> {
                final ItemStack cursor = event.getCursor();
                if (!cursor.isEmpty()) {
                    this.choose(cursor.clone());
                } else if (removed != null && event.getClick() != ClickType.MIDDLE) {
                    this.choose(removed);
                }
            });
        }

        private void placePresent(final ItemStack item) {
            AbstractTradeEditorMenu.this.set(this.x, this.y, item, event -> {
                final ItemStack cursor = event.getCursor();
                final boolean holding = !cursor.isEmpty();
                if (event.getClick() == ClickType.MIDDLE) {
                    // Cloning as in creative mode, which doesn't happen by itself as the click is cancelled
                    final Player player = (Player) event.getWhoClicked();
                    if (!holding && player.getGameMode() == GameMode.CREATIVE) {
                        player.setItemOnCursor(item.asQuantity(item.getMaxStackSize()));
                    }
                    return;
                }
                if (holding) {
                    this.choose(cursor.clone());
                } else {
                    this.removed = item;
                    this.choose(null);
                }
            });
        }
    }
}
