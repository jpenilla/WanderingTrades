package xyz.jpenilla.wanderingtrades.gui;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import java.util.Locale;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.interfaces.paper.PlayerViewer;
import org.incendo.interfaces.paper.element.ItemStackElement;
import org.incendo.interfaces.paper.pane.ChestPane;
import org.incendo.interfaces.paper.type.ChestInterface;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.util.Components;

/**
 * A chest interface, for browsing and handling items. Opening one while another is open replaces it, leaving the
 * player's mouse where it was.
 *
 * <p>Only decorations are named in white, so a colored name shows that something can be clicked. A color set in the
 * language file wins over the ones applied here.</p>
 */
@NullMarked
public abstract class BaseInterface {
    protected final WanderingTrades plugin;
    // The viewer's, to translate the text of items
    private Locale locale = Locale.US;

    protected BaseInterface(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    protected abstract ChestInterface buildInterface();

    public final void open(final Player player) {
        this.locale = player.locale();
        this.buildInterface().open(PlayerViewer.of(player));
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

    /**
     * Creates an element which runs an action for the clicking player. The action runs after the click event has been
     * handled, so that it's free to open other interfaces.
     */
    protected final ItemStackElement<ChestPane> button(final ItemStack stack, final Consumer<Player> action) {
        return ItemStackElement.of(Components.translate(stack, this.locale), context -> {
            final Player player = context.viewer().player();
            player.getScheduler().run(this.plugin, _ -> action.accept(player), null);
        });
    }

    @SuppressWarnings("UnstableApiUsage")
    protected static ItemStack filler() {
        final ItemStack filler = ItemStack.of(Material.GRAY_STAINED_GLASS_PANE);
        filler.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay().hideTooltip(true).build());
        return filler;
    }
}
