package xyz.jpenilla.wanderingtrades.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.incendo.interfaces.core.Interface;
import org.incendo.interfaces.paper.PlayerViewer;
import org.incendo.interfaces.paper.pane.ChestPane;
import org.incendo.interfaces.paper.type.ChestInterface;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.TradeConfig;
import xyz.jpenilla.wanderingtrades.gui.transform.SlotTransform;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.ItemBuilder;

import static org.incendo.interfaces.paper.transform.PaperTransform.chestItem;

/**
 * Edits a trade, or creates one. A new trade is named after its result, unless given a name in its options. An existing
 * trade keeps its name unless changed there.
 */
@NullMarked
final class TradeEditorInterface extends ItemEditorInterface {
    private static final Pattern APOSTROPHES = Pattern.compile("['’]");
    private static final Pattern WORD_SEPARATORS = Pattern.compile("[^\\p{L}\\p{M}\\p{N}-]+");

    private final TradeConfig tradeConfig;
    private final Consumer<Player> returnToTrades;
    /** The name the trade is saved under, or null for a new trade. */
    private final @Nullable String savedName;
    /** The saved trade as it was when editing began, or null for a new trade. */
    private final @Nullable MerchantRecipe original;
    private final SlotTransform result = new SlotTransform(
        emptySlot(Messages.TRADE_RESULT, Messages.TRADE_SLOT_REQUIRED),
        RESULT_COLUMN,
        ITEM_ROW
    );
    /** The chosen name, or null to name the trade after its result. */
    private @Nullable String name;
    private int maxUses = 1;
    private boolean experienceReward = true;

    TradeEditorInterface(
        final WanderingTrades plugin,
        final TradeConfig tradeConfig,
        final @Nullable String savedName,
        final Consumer<Player> returnToTrades
    ) {
        super(plugin);
        this.tradeConfig = tradeConfig;
        this.returnToTrades = returnToTrades;
        this.savedName = savedName;
        this.name = savedName;
        this.original = savedName == null ? null : tradeConfig.getTrade(savedName);
        final MerchantRecipe trade = this.original;
        if (trade == null) {
            return;
        }

        this.ingredientOne.load(trade.getIngredients().get(0));
        if (trade.getIngredients().size() == 2) {
            this.ingredientTwo.load(trade.getIngredients().get(1));
        }
        this.result.load(trade.getResult());
        this.maxUses = trade.getMaxUses();
        this.experienceReward = trade.hasExperienceReward();
    }

    @Override
    protected Component title() {
        return Components.path(
            Component.text(this.tradeConfig.configName()),
            this.savedName != null ? Component.text(this.savedName) : Messages.TRADE_TITLE_NEW
        );
    }

    @Override
    protected ComponentLike saveRequirement() {
        return Messages.TRADE_SAVE_REQUIREMENT;
    }

    @Override
    protected Interface.Builder<ChestPane, PlayerViewer, ChestInterface> addContents(
        final Interface.Builder<ChestPane, PlayerViewer, ChestInterface> builder
    ) {
        final Interface.Builder<ChestPane, PlayerViewer, ChestInterface> contents = builder
            .addReactiveTransform(this.result)
            // The options describe the name, which may follow the result
            .addTransform(
                chestItem(() -> this.button(this.optionsItem(), this::editOptions), 7, ITEM_ROW),
                this.result.properties()
            );
        if (this.savedName == null) {
            return contents;
        }
        final ItemStack delete = ItemBuilder.create(Material.LAVA_BUCKET)
            .customName(exitName(Messages.DELETE))
            .build();
        return contents.addTransform(chestItem(() -> this.button(delete, this::confirmDelete), 0, BUTTON_ROW));
    }

    @Override
    protected void save(final Player player) {
        final ItemStack first = this.ingredientOne.item();
        final ItemStack output = this.result.item();
        if (first == null || output == null || this.closeIfConfigDetached(player)) {
            return;
        }
        // Known now that there's a result
        final String newName = Objects.requireNonNull(this.shownName());
        final ItemStack second = this.ingredientTwo.item();
        final Consumer<Player> write = viewer -> {
            // The config may be deleted while the player is asked about conflicts
            if (this.closeIfConfigDetached(viewer)) {
                return;
            }
            this.tradeConfig.setTrade(
                newName,
                this.savedName,
                this.maxUses,
                this.experienceReward,
                first,
                second,
                output
            );
            this.returnToTrades.accept(viewer);
        };
        final List<Component> conflicts = this.conflicts(newName);
        if (conflicts.isEmpty()) {
            write.accept(player);
        } else {
            this.plugin.dialogs().confirm(
                player,
                Messages.TRADE_CONFLICT_TITLE,
                conflicts,
                Icons.label(Icons.CHECK, Messages.TRADE_CONFLICT_SAVE_ANYWAY),
                write,
                Icons.label(Icons.CROSS, Messages.TRADE_CONFLICT_KEEP_EDITING),
                this::open
            );
        }
    }

    @Override
    protected void cancel(final Player player) {
        this.returnToTrades.accept(player);
    }

    /**
     * Describes changes made elsewhere, since editing began, which saving under the given name would overwrite.
     */
    private List<Component> conflicts(final String newName) {
        final List<Component> conflicts = new ArrayList<>();
        if (this.savedName != null) {
            final MerchantRecipe current = this.tradeConfig.tradesByName().get(this.savedName);
            if (current == null) {
                conflicts.add(Messages.TRADE_CONFLICT_DELETED.arguments(Messages.name(this.savedName)));
            } else if (!sameTrade(Objects.requireNonNull(this.original), current)) {
                conflicts.add(Messages.TRADE_CONFLICT_CHANGED.arguments(Messages.name(this.savedName)));
            }
        }
        if (this.usedByAnotherTrade(newName)) {
            conflicts.add(Messages.TRADE_CONFLICT_NAME_TAKEN.arguments(Messages.name(newName)));
        }
        return conflicts;
    }

    private static boolean sameTrade(final MerchantRecipe first, final MerchantRecipe second) {
        return first.getResult().equals(second.getResult())
            && first.getIngredients().equals(second.getIngredients())
            && first.getMaxUses() == second.getMaxUses()
            && first.hasExperienceReward() == second.hasExperienceReward();
    }

    /**
     * A name based on what the result is called, which no other trade is using.
     */
    private String defaultName(final ItemStack output) {
        final String itemName = PlainTextComponentSerializer.plainText().serialize(output.effectiveName());
        String base = WORD_SEPARATORS.matcher(APOSTROPHES.matcher(itemName).replaceAll("")).replaceAll(" ").strip();
        if (base.isEmpty()) {
            base = output.getType().getKey().getKey().replace('_', ' ');
        }
        String candidate = base;
        for (int number = 2; this.usedByAnotherTrade(candidate); number++) {
            candidate = base + " " + number;
        }
        return candidate;
    }

    private boolean usedByAnotherTrade(final String candidate) {
        return !candidate.equals(this.savedName) && this.tradeConfig.tradesByName().containsKey(candidate);
    }

    private ItemStack optionsItem() {
        final List<ComponentLike> lore = new ArrayList<>();
        lore.add(value(Messages.TRADE_NAME, Objects.requireNonNullElse(this.shownName(), "—")));
        lore.add(value(Messages.TRADE_MAX_USES, this.maxUses));
        final ComponentLike reward = this.experienceReward ? Messages.TRADE_EXP_REWARD : Messages.TRADE_NO_EXP_REWARD;
        lore.add(detail(reward));
        return ItemBuilder.create(Material.COMPARATOR)
            .customName(actionName(Messages.TRADE_OPTIONS))
            .lore(lore)
            .build();
    }

    /**
     * The name saving would currently use, if it's known yet.
     */
    private @Nullable String shownName() {
        return this.name != null ? this.name : this.defaultName();
    }

    /**
     * The name to use when not given one, if there's a result yet.
     */
    private @Nullable String defaultName() {
        final ItemStack output = this.result.item();
        return output == null ? null : this.defaultName(output);
    }

    private static Component value(final ComponentLike label, final Object value) {
        return detail(Component.textOfChildren(label, Component.text(": " + value)));
    }

    private void editOptions(final Player player) {
        final String defaultName = this.defaultName();
        final Form form = Form.titled(Components.path(this.title(), Messages.TRADE_OPTIONS_TITLE), this.tradeConfig.fileName())
            .submitLabel(Messages.DONE)
            .text(
                Messages.TRADE_NAME,
                Messages.TRADE_NAME_TOOLTIP,
                this.name != null ? this.name : defaultName,
                // Looked up when submitted, as trades may be added in the meantime
                Parsers.blankOr(Parsers.newTradeName(this::usedByAnotherTrade)),
                entered -> {
                    // For a new trade, leaving the default in place keeps the name following the result
                    final boolean useDefault = entered == null || this.savedName == null && entered.equals(defaultName);
                    this.name = useDefault ? null : entered;
                }
            )
            .text(
                Messages.TRADE_MAX_USES,
                Messages.TRADE_MAX_USES_TOOLTIP,
                this.maxUses,
                Parsers.positiveInt(),
                value -> this.maxUses = value
            )
            .toggle(
                Messages.TRADE_EXP_REWARD,
                Messages.TRADE_EXP_REWARD_TOOLTIP,
                this.experienceReward,
                value -> this.experienceReward = value
            );
        this.plugin.dialogs().form(player, form, (viewer, _) -> this.open(viewer), this::open);
    }

    private void confirmDelete(final Player player) {
        final String trade = Objects.requireNonNull(this.savedName);
        this.plugin.dialogs().confirmDelete(player,
            trade,
            viewer -> {
                if (this.closeIfConfigDetached(viewer)) {
                    return;
                }
                this.tradeConfig.deleteTrade(trade);
                this.returnToTrades.accept(viewer);
            },
            this::open
        );
    }

    /**
     * Closes the editor and says why, if there's no longer a config to save to.
     */
    private boolean closeIfConfigDetached(final Player player) {
        if (!this.tradeConfig.detached()) {
            return false;
        }
        player.sendMessage(Components.prefixed(Messages.TRADE_CONFIG_DELETED.arguments(Messages.name(this.tradeConfig.configName()))));
        player.closeInventory();
        return true;
    }
}
