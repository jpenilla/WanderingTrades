package xyz.jpenilla.wanderingtrades.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.interfaces.core.Interface;
import org.incendo.interfaces.paper.PlayerViewer;
import org.incendo.interfaces.paper.element.ItemStackElement;
import org.incendo.interfaces.paper.pane.ChestPane;
import org.incendo.interfaces.paper.type.ChestInterface;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.PlayerHeadConfig;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.HeadBuilder;

import static org.incendo.interfaces.paper.transform.PaperTransform.chestItem;

@NullMarked
final class PlayerHeadIngredientsInterface extends ItemEditorInterface {
    PlayerHeadIngredientsInterface(final WanderingTrades plugin) {
        super(plugin);
        this.ingredientOne.load(this.playerHeadConfig().ingredientOne());
        this.ingredientTwo.load(this.playerHeadConfig().ingredientTwo());
    }

    @Override
    protected Component title() {
        return Components.path(Messages.PLAYER_HEADS_TITLE, Messages.PLAYER_HEADS_INGREDIENTS_TITLE);
    }

    @Override
    protected ComponentLike saveRequirement() {
        return Messages.PLAYER_HEADS_INGREDIENTS_SAVE_REQUIREMENT;
    }

    @Override
    protected Interface.Builder<ChestPane, PlayerViewer, ChestInterface> addContents(
        final Interface.Builder<ChestPane, PlayerViewer, ChestInterface> builder
    ) {
        return builder.addTransform(chestItem(() -> ItemStackElement.of(this.resultHead()), RESULT_COLUMN, ITEM_ROW));
    }

    @Override
    protected void save(final Player player) {
        final ItemStack first = this.ingredientOne.item();
        if (first == null) {
            return;
        }
        final PlayerHeadConfig config = this.playerHeadConfig();
        config.ingredientOne(first);
        config.ingredientTwo(this.ingredientTwo.item());
        PlayerHeadConfigDialog.save(this.plugin);
        this.cancel(player);
    }

    @Override
    protected void cancel(final Player player) {
        new PlayerHeadConfigDialog(this.plugin).open(player);
    }

    private PlayerHeadConfig playerHeadConfig() {
        return this.plugin.configManager().playerHeadConfig();
    }

    private ItemStack resultHead() {
        return this.playerHeadConfig().head(new HeadBuilder(HeadSkins.NOTCH), "Notch");
    }
}
