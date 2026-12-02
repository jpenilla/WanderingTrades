package xyz.jpenilla.wanderingtrades.gui;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.object.ObjectContents;
import org.jspecify.annotations.NullMarked;

/**
 * Sprites from the vanilla resource pack, for use in text. Chest menus use the matching items.
 */
@NullMarked
public final class Icons {
    public static final Component CHECK = gui("container/beacon/confirm");
    public static final Component CROSS = gui("container/beacon/cancel");
    public static final Component ALERT = gui("icon/unseen_notification");
    public static final Component DELETE = item("lava_bucket");
    public static final Component NEW = item("writable_book");
    public static final Component SETTINGS = item("comparator");
    public static final Component CONFIG = item("paper");
    public static final Component INGREDIENTS = item("emerald");
    public static final Component RELOAD = item("ender_eye");
    public static final Component TRADES = item("emerald");
    /** Heads have no item texture, so it's the default skin's head. */
    public static final Component PLAYER_HEADS = Component.object(ObjectContents.playerHead()
        .texture(Key.key("entity/player/wide/steve"))
        .build());

    private Icons() {
    }

    public static Component label(final Component icon, final ComponentLike text) {
        return Component.textOfChildren(icon, Component.space(), text);
    }

    private static Component gui(final String sprite) {
        return sprite("gui", sprite);
    }

    private static Component item(final String item) {
        return sprite("items", "item/" + item);
    }

    private static Component sprite(final String atlas, final String sprite) {
        // Sprites are tinted by the text color
        return Component.object(ObjectContents.sprite(Key.key(atlas), Key.key(sprite)))
            .color(NamedTextColor.WHITE);
    }
}
