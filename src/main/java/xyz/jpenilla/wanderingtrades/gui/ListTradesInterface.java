package xyz.jpenilla.wanderingtrades.gui;

import com.google.common.collect.Lists;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.incendo.interfaces.core.transform.Transform;
import org.incendo.interfaces.core.transform.types.PaginatedTransform;
import org.incendo.interfaces.core.util.Vector2;
import org.incendo.interfaces.paper.PlayerViewer;
import org.incendo.interfaces.paper.element.ItemStackElement;
import org.incendo.interfaces.paper.pane.ChestPane;
import org.incendo.interfaces.paper.type.ChestInterface;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.Messages;
import xyz.jpenilla.wanderingtrades.config.TradeConfig;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.HeadBuilder;
import xyz.jpenilla.wanderingtrades.util.ItemBuilder;

import static org.incendo.interfaces.paper.transform.PaperTransform.chestItem;

/**
 * The trades of one config, shown as their results.
 */
@NullMarked
public final class ListTradesInterface extends BaseInterface {
    private static final int ROWS = 6;
    private static final int BUTTON_ROW = ROWS - 1;

    private final TradeConfig tradeConfig;
    private int page;

    public ListTradesInterface(final WanderingTrades plugin, final TradeConfig tradeConfig) {
        super(plugin);
        this.tradeConfig = tradeConfig;
    }

    @Override
    protected ChestInterface buildInterface() {
        final ItemStack newTrade = ItemBuilder.create(Material.WRITABLE_BOOK)
            .customName(actionName(Messages.GUI_TRADE_LIST_NEW_TRADE))
            .build();
        final ItemStack back = new HeadBuilder(HeadSkins.WHITE_ARROW_LEFT_ON_BLACK)
            .customName(exitName(Messages.GUI_BACK))
            .build();

        return ChestInterface.builder()
            .rows(ROWS)
            .title(Component.textOfChildren(Messages.GUI_TRADE_LIST_TITLE, Component.text(this.tradeConfig.configName())))
            .addTransform(fillButtonRow())
            .addTransform(chestItem(
                () -> this.button(newTrade, player -> new TradeEditorInterface(this.plugin, this.tradeConfig, null, this::open).open(player)),
                7,
                BUTTON_ROW
            ))
            .addTransform(chestItem(
                () -> this.button(back, player -> new TradeConfigListDialog(this.plugin).open(player)),
                8,
                BUTTON_ROW
            ))
            .addReactiveTransform(this.pagination())
            .build();
    }

    private static Transform<ChestPane, PlayerViewer> fillButtonRow() {
        final ItemStackElement<ChestPane> element = ItemStackElement.of(filler());
        return (pane, _) -> {
            for (int x = 0; x < 9; x++) {
                pane = pane.element(element, x, BUTTON_ROW);
            }
            return pane;
        };
    }

    private PaginatedTransform<ItemStackElement<ChestPane>, ChestPane, PlayerViewer> pagination() {
        final PaginatedTransform<ItemStackElement<ChestPane>, ChestPane, PlayerViewer> pagination = new PaginatedTransform<>(
            Vector2.at(0, 0),
            Vector2.at(8, BUTTON_ROW - 1),
            // The view is lazy, so counting pages builds nothing, and only the elements on the page are built
            Lists.transform(
                List.copyOf(this.tradeConfig.tradesByName().entrySet()),
                entry -> this.tradeElement(entry.getKey(), entry.getValue())
            )
        );
        pagination.backwardElement(
            Vector2.at(3, BUTTON_ROW),
            transform -> this.pageButton(Material.FEATHER, Messages.GUI_PAGED_LAST, transform, -1)
        );
        pagination.forwardElement(
            Vector2.at(5, BUTTON_ROW),
            transform -> this.pageButton(Material.ARROW, Messages.GUI_PAGED_NEXT, transform, 1)
        );
        // Trades may have been deleted since the page was last shown, and a page past the end is an error
        this.page = Math.min(this.page, pagination.maxPage());
        pagination.pageProperty().set(this.page);
        return pagination;
    }

    private ItemStackElement<ChestPane> pageButton(
        final Material material,
        final ComponentLike name,
        final PaginatedTransform<?, ?, ?> pagination,
        final int step
    ) {
        final Component position = Messages.GUI_PAGED_POSITION.withPlaceholders(
            Components.placeholder("page", pagination.page() + 1),
            Components.placeholder("pages", pagination.pages())
        );
        final ItemStack stack = ItemBuilder.create(material)
            .customName(actionName(name))
            .lore(detail(position))
            .build();
        final int target = pagination.page() + step;
        // Showing the interface again picks up changes to the trades, which may also leave fewer pages
        return this.button(stack, player -> {
            this.page = target;
            this.open(player);
        });
    }

    private ItemStackElement<ChestPane> tradeElement(final String name, final MerchantRecipe recipe) {
        final List<Component> ingredients = recipe.getIngredients().stream()
            .map(ListTradesInterface::amountAndName)
            .toList();
        final Component cost = Messages.GUI_TRADE_LIST_COST.withPlaceholders(Components.placeholder(
            "items",
            Component.join(JoinConfiguration.separator(Component.text(" + ")), ingredients)
        ));
        final ItemStack stack = ItemBuilder.create(recipe.getResult())
            .clearEnchants()
            .customName(actionName(Component.text(name)))
            .lore(detail(amountAndName(recipe.getResult())), detail(cost))
            .build();
        return this.button(stack, player -> {
            // The trade may have been deleted since the list was shown
            if (this.tradeConfig.tradesByName().containsKey(name)) {
                new TradeEditorInterface(this.plugin, this.tradeConfig, name, this::open).open(player);
            } else {
                this.open(player);
            }
        });
    }

    private static Component amountAndName(final ItemStack item) {
        return Component.textOfChildren(Component.text(item.getAmount() + "× "), item.effectiveName());
    }
}
