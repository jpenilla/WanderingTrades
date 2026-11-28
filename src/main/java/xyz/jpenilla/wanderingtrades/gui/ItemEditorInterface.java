package xyz.jpenilla.wanderingtrades.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.interfaces.core.Interface;
import org.incendo.interfaces.paper.PlayerViewer;
import org.incendo.interfaces.paper.element.ItemStackElement;
import org.incendo.interfaces.paper.pane.ChestPane;
import org.incendo.interfaces.paper.type.ChestInterface;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.gui.transform.SlotTransform;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.HeadBuilder;
import xyz.jpenilla.wanderingtrades.util.ItemBuilder;

import static org.incendo.interfaces.paper.transform.PaperTransform.chestFill;
import static org.incendo.interfaces.paper.transform.PaperTransform.chestItem;

/**
 * A chest interface for choosing the items of a trade, which requires access to the player's inventory. Other values
 * are edited with dialogs, and as in those, save is to the left of cancel, here in the bottom right corner.
 */
@NullMarked
abstract class ItemEditorInterface extends BaseInterface {
    protected static final int ITEM_ROW = 1;
    protected static final int BUTTON_ROW = 2;
    protected static final int RESULT_COLUMN = 5;

    protected final SlotTransform ingredientOne = new SlotTransform(
        emptySlot(Messages.TRADE_INGREDIENT_1, Messages.TRADE_SLOT_REQUIRED),
        1,
        ITEM_ROW
    );
    protected final SlotTransform ingredientTwo = new SlotTransform(
        emptySlot(Messages.TRADE_INGREDIENT_2, Messages.TRADE_SLOT_OPTIONAL),
        3,
        ITEM_ROW
    );

    protected ItemEditorInterface(final WanderingTrades plugin) {
        super(plugin);
    }

    protected abstract Component title();

    /**
     * Describes the items needed before saving does anything.
     */
    protected abstract ComponentLike saveRequirement();

    /**
     * Adds everything specific to this interface, including whatever shows the result.
     */
    protected abstract Interface.Builder<ChestPane, PlayerViewer, ChestInterface> addContents(
        Interface.Builder<ChestPane, PlayerViewer, ChestInterface> builder
    );

    protected abstract void save(Player player);

    protected abstract void cancel(Player player);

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
    protected final ChestInterface buildInterface() {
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
            .lore(detail(this.saveRequirement()))
            .build();

        final Interface.Builder<ChestPane, PlayerViewer, ChestInterface> builder = ChestInterface.builder()
            .rows(3)
            .title(Components.title(this.title()))
            .addTransform(chestFill(ItemStackElement.of(filler())))
            .addReactiveTransform(this.ingredientOne)
            .addTransform(chestItem(() -> ItemStackElement.of(plus), 2, ITEM_ROW))
            .addReactiveTransform(this.ingredientTwo)
            .addTransform(chestItem(() -> ItemStackElement.of(equals), 4, ITEM_ROW))
            .addTransform(chestItem(() -> this.button(save, this::save), 7, BUTTON_ROW))
            .addTransform(chestItem(() -> this.button(cancel, this::cancel), 8, BUTTON_ROW));

        return this.addContents(builder).build();
    }
}
