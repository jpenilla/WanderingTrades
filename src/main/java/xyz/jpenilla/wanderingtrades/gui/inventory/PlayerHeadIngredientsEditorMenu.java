package xyz.jpenilla.wanderingtrades.gui.inventory;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.config.PlayerHeadConfig;
import xyz.jpenilla.wanderingtrades.gui.HeadSkins;
import xyz.jpenilla.wanderingtrades.gui.dialog.PlayerHeadConfigDialog;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.HeadBuilder;

@NullMarked
public final class PlayerHeadIngredientsEditorMenu extends AbstractTradeEditorMenu {
    public PlayerHeadIngredientsEditorMenu(final WanderingTrades plugin) {
        super(plugin, Messages.PLAYER_HEADS_INGREDIENTS_SAVE_REQUIREMENT);
        this.ingredientOne.load(this.playerHeadConfig().ingredientOne());
        this.ingredientTwo.load(this.playerHeadConfig().ingredientTwo());
    }

    @Override
    protected Component title() {
        return Components.path(Messages.PLAYER_HEADS_TITLE, Messages.PLAYER_HEADS_INGREDIENTS_TITLE);
    }

    @Override
    protected void renderContents() {
        this.set(RESULT_COLUMN, ITEM_ROW, this.resultHead());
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
        config.save();
        this.plugin.playerHeads().resetAndInitialize();
        player.sendMessage(Components.prefixed(Messages.EDIT_SAVED));
        this.back(player);
    }

    @Override
    protected void back(final Player player) {
        new PlayerHeadConfigDialog(this.plugin).open(player);
    }

    private PlayerHeadConfig playerHeadConfig() {
        return this.plugin.configManager().playerHeadConfig();
    }

    private ItemStack resultHead() {
        return this.playerHeadConfig().head(new HeadBuilder(HeadSkins.NOTCH), "Notch");
    }
}
