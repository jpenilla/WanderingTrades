package xyz.jpenilla.wanderingtrades.gui.inventory;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.util.Components;

/**
 * A chest menu, for browsing and handling items. Its slots run actions when clicked, and nothing moves in or out
 * of it, while the player's own inventory stays usable for picking items up. Opening one while another is open
 * replaces it, leaving the player's mouse where it was.
 *
 * <p>Only decorations are named in white, so a colored name shows that something can be clicked. A color set in the
 * language file wins over the ones applied here.</p>
 */
@NullMarked
public abstract class ChestMenu implements InventoryHolder {
    protected final WanderingTrades plugin;
    private final int rows;
    private final Map<Integer, Consumer<InventoryClickEvent>> handlers = new HashMap<>();
    // The viewer's, to translate the text of items
    private Locale locale = Locale.US;
    private @Nullable Inventory inventory;

    protected ChestMenu(final WanderingTrades plugin, final int rows) {
        this.plugin = plugin;
        this.rows = rows;
    }

    protected abstract Component title();

    protected abstract void render();

    /**
     * Runs once the player has closed the menu themselves, rather than another screen replacing it.
     */
    protected void closedByPlayer(final Player player) {
    }

    public final void open(final Player player) {
        this.locale = player.locale();
        this.inventory = this.plugin.getServer().createInventory(this, this.rows * 9, Components.title(this.title()));
        this.handlers.clear();
        this.render();
        player.openInventory(this.inventory);
    }

    /**
     * Shows changed state in the open menu.
     */
    protected final void redraw() {
        this.getInventory().clear();
        this.handlers.clear();
        this.render();
    }

    @Override
    public final Inventory getInventory() {
        return Objects.requireNonNull(this.inventory, "Not opened");
    }

    protected final Locale locale() {
        return this.locale;
    }

    protected final void set(final int x, final int y, final ItemStack item) {
        this.getInventory().setItem(y * 9 + x, item);
    }

    protected final void set(final int x, final int y, final ItemStack item, final Consumer<InventoryClickEvent> onClick) {
        this.set(x, y, item);
        this.handlers.put(y * 9 + x, onClick);
    }

    /**
     * Places an item which runs an action for the clicking player. The action runs after the click event has been
     * handled, so that it's free to open other menus or dialogs.
     */
    protected final void button(final int x, final int y, final ItemStack stack, final Consumer<Player> action) {
        this.set(x, y, Components.translate(stack, this.locale), event -> {
            final Player player = (Player) event.getWhoClicked();
            player.getScheduler().run(this.plugin, _ -> {
                // A double click, or clicking again before the action runs, schedules it more than once. The first
                // may have moved the player elsewhere, as saving does, so it only runs while this menu is still open.
                if (player.getOpenInventory().getTopInventory().getHolder(false) == this) {
                    action.accept(player);
                }
            }, null);
        });
    }

    /**
     * Colors the name of something which goes somewhere or does something.
     */
    protected static Component actionName(final ComponentLike name) {
        return name.asComponent().colorIfAbsent(NamedTextColor.GREEN);
    }

    /**
     * Colors the name of something which leaves or destroys.
     */
    protected static Component exitName(final ComponentLike name) {
        return name.asComponent().colorIfAbsent(NamedTextColor.RED);
    }

    /**
     * Colors a line of lore describing something.
     */
    protected static Component detail(final ComponentLike line) {
        return line.asComponent().colorIfAbsent(NamedTextColor.GRAY);
    }

    @SuppressWarnings("UnstableApiUsage")
    protected static ItemStack filler() {
        final ItemStack filler = ItemStack.of(Material.GRAY_STAINED_GLASS_PANE);
        filler.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay().hideTooltip(true).build());
        return filler;
    }

    public static final class Listener implements org.bukkit.event.Listener {
        @EventHandler
        public void onClick(final InventoryClickEvent event) {
            if (!(event.getInventory().getHolder(false) instanceof ChestMenu open)) {
                return;
            }
            if (event.getClickedInventory() != event.getInventory()) {
                // Moving items into the menu, or collecting matching ones out of it
                if (event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY
                    || event.getAction() == InventoryAction.COLLECT_TO_CURSOR) {
                    event.setCancelled(true);
                }
                return;
            }
            event.setCancelled(true);
            final Consumer<InventoryClickEvent> handler = open.handlers.get(event.getSlot());
            if (handler != null) {
                handler.accept(event);
            }
        }

        @EventHandler
        public void onDrag(final InventoryDragEvent event) {
            if (event.getInventory().getHolder(false) instanceof ChestMenu
                && event.getRawSlots().stream().anyMatch(slot -> slot < event.getInventory().getSize())) {
                event.setCancelled(true);
            }
        }

        @EventHandler
        public void onClose(final InventoryCloseEvent event) {
            if (event.getReason() == InventoryCloseEvent.Reason.PLAYER
                && event.getInventory().getHolder(false) instanceof ChestMenu menu
                && event.getPlayer() instanceof Player player) {
                // Screens can't be opened while one is closing
                player.getScheduler().run(menu.plugin, _ -> menu.closedByPlayer(player), null);
            }
        }
    }
}
