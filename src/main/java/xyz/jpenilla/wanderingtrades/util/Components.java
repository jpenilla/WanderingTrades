package xyz.jpenilla.wanderingtrades.util;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import java.util.Arrays;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.translation.GlobalTranslator;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.lang.Messages;

@NullMarked
public final class Components {
    private static final Component NAME = MiniMessage.miniMessage().deserialize("<gradient:#6B0BDE:#BA0DFA>WanderingTrades");

    /** Marks the titles of this plugin's screens. */
    private static final Component TITLE_PREFIX = Component.text()
        .append(Component.text("[", NamedTextColor.WHITE))
        .append(Component.text("W", TextColor.color(0x6B0BDE)))
        .append(Component.text("T", TextColor.color(0xBA0DFA)))
        .append(Component.text("]", NamedTextColor.WHITE))
        .hoverEvent(NAME)
        .build();

    /** Marks this plugin's chat messages, linking to its help. */
    private static final Component PREFIX = Component.text()
        .append(TITLE_PREFIX.hoverEvent(null))
        .append(Component.space())
        .clickEvent(ClickEvent.runCommand("/wanderingtrades help"))
        .hoverEvent(Component.textOfChildren(NAME, Component.space(), Messages.COMMAND_HELP_CLICK))
        .build();

    private Components() {
    }

    public static Component disableItalics(final Component component) {
        return component.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    /**
     * A chat message, marked as one of this plugin's.
     */
    public static Component prefixed(final ComponentLike message) {
        return Component.textOfChildren(PREFIX, message);
    }

    /**
     * A screen's title as shown, marked as one of this plugin's.
     */
    public static Component title(final ComponentLike title) {
        return Component.textOfChildren(TITLE_PREFIX, Component.space(), title);
    }

    /**
     * A screen's title, naming where it is from the outermost part in.
     */
    public static Component path(final ComponentLike... parts) {
        return Component.join(JoinConfiguration.separator(Component.text(" › ")), Arrays.asList(parts));
    }

    /**
     * Translates text for a player. Needed where the server doesn't translate text for each player, or where
     * translation arguments are lost before it does, as when a dialog is converted for sending.
     */
    public static Component translate(final ComponentLike component, final Locale locale) {
        return GlobalTranslator.render(component.asComponent(), locale);
    }

    /**
     * Translates an item's name and lore, which the server doesn't translate for each player as it does other text.
     */
    @SuppressWarnings("UnstableApiUsage")
    public static ItemStack translate(final ItemStack stack, final Locale locale) {
        final ItemStack translated = stack.clone();
        final Component name = translated.getData(DataComponentTypes.CUSTOM_NAME);
        if (name != null) {
            translated.setData(DataComponentTypes.CUSTOM_NAME, translate(name, locale));
        }
        final ItemLore lore = translated.getData(DataComponentTypes.LORE);
        if (lore != null) {
            translated.setData(DataComponentTypes.LORE, ItemLore.lore(lore.lines().stream().map(line -> translate(line, locale)).toList()));
        }
        return translated;
    }
}
