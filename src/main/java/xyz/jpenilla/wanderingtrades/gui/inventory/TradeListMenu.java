package xyz.jpenilla.wanderingtrades.gui.inventory;

import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.TradeConfig;
import xyz.jpenilla.wanderingtrades.gui.HeadSkins;
import xyz.jpenilla.wanderingtrades.gui.dialog.TradeConfigListDialog;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.HeadBuilder;
import xyz.jpenilla.wanderingtrades.util.ItemBuilder;

/**
 * The trades of one config, shown as their results.
 */
@NullMarked
public final class TradeListMenu extends ChestMenu {
    private static final int ROWS = 6;
    private static final int BUTTON_ROW = ROWS - 1;
    private static final int PAGE_SIZE = BUTTON_ROW * 9;

    private final TradeConfig tradeConfig;
    private int page;

    public TradeListMenu(final WanderingTrades plugin, final TradeConfig tradeConfig) {
        super(plugin, ROWS);
        this.tradeConfig = tradeConfig;
    }

    @Override
    protected Component title() {
        return Component.text(this.tradeConfig.configName());
    }

    @Override
    protected void render() {
        final ItemStack newTrade = ItemBuilder.create(Material.WRITABLE_BOOK)
            .customName(actionName(Messages.TRADE_CONFIG_TRADES_NEW))
            .build();
        final ItemStack back = new HeadBuilder(HeadSkins.WHITE_ARROW_LEFT_ON_BLACK)
            .customName(exitName(Messages.BACK))
            .build();

        final ItemStack filler = filler();
        for (int x = 0; x < 9; x++) {
            this.set(x, BUTTON_ROW, filler);
        }
        this.button(7, BUTTON_ROW, newTrade, player -> new TradeEditorMenu(this.plugin, this.tradeConfig, null, this::open).open(player));
        this.button(8, BUTTON_ROW, back, player -> new TradeConfigListDialog(this.plugin).open(player));

        final List<Map.Entry<String, MerchantRecipe>> trades = List.copyOf(this.tradeConfig.tradesByName().entrySet());
        final int pages = Math.max(1, (trades.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        // Trades may have been deleted since the page was last shown
        this.page = Math.min(this.page, pages - 1);
        final List<Map.Entry<String, MerchantRecipe>> shown = trades.subList(this.page * PAGE_SIZE, Math.min(trades.size(), (this.page + 1) * PAGE_SIZE));
        for (int i = 0; i < shown.size(); i++) {
            this.placeTrade(i % 9, i / 9, shown.get(i).getKey(), shown.get(i).getValue());
        }
        if (this.page > 0) {
            this.pageButton(3, Material.FEATHER, Messages.PAGE_PREVIOUS, pages, -1);
        }
        if (this.page < pages - 1) {
            this.pageButton(5, Material.ARROW, Messages.PAGE_NEXT, pages, 1);
        }
    }

    private void pageButton(
        final int x,
        final Material material,
        final ComponentLike name,
        final int pages,
        final int step
    ) {
        final Component position = Messages.PAGE_POSITION.arguments(
            Messages.argument("page", this.page + 1),
            Messages.argument("pages", pages)
        );
        final ItemStack stack = ItemBuilder.create(material)
            .customName(actionName(name))
            .lore(detail(position))
            .build();
        final int target = this.page + step;
        this.button(x, BUTTON_ROW, stack, _ -> {
            this.page = target;
            this.redraw();
        });
    }

    private void placeTrade(final int x, final int y, final String name, final MerchantRecipe recipe) {
        final List<Component> ingredients = recipe.getIngredients().stream()
            .map(TradeListMenu::amountAndName)
            .toList();
        final Component cost = Messages.TRADE_CONFIG_TRADES_COST.arguments(Messages.argument(
            "items",
            Component.join(JoinConfiguration.separator(Component.text(" + ")), ingredients)
        ));
        final ItemStack stack = ItemBuilder.create(recipe.getResult())
            .clearEnchants()
            .customName(actionName(Component.text(name)))
            .lore(detail(amountAndName(recipe.getResult())), detail(cost))
            .build();
        this.button(x, y, stack, player -> {
            // The trade may have been deleted since the list was shown
            if (this.tradeConfig.tradesByName().containsKey(name)) {
                new TradeEditorMenu(this.plugin, this.tradeConfig, name, this::open).open(player);
            } else {
                this.redraw();
            }
        });
    }

    private static Component amountAndName(final ItemStack item) {
        return Component.textOfChildren(Component.text(item.getAmount() + "× "), item.effectiveName());
    }
}
