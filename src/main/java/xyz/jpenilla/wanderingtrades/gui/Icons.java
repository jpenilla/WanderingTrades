package xyz.jpenilla.wanderingtrades.gui;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.object.ObjectContents;
import org.jspecify.annotations.NullMarked;

/**
 * Sprites from the vanilla resource pack, for use in text. Chest interfaces use the matching items.
 */
@NullMarked
final class Icons {
    static final Component CHECK = gui("container/beacon/confirm");
    static final Component CROSS = gui("container/beacon/cancel");
    static final Component ERROR = gui("icon/unseen_notification");
    static final Component DELETE = item("lava_bucket");
    static final Component NEW = item("writable_book");
    static final Component SETTINGS = item("comparator");
    static final Component CONFIG = item("paper");
    static final Component INGREDIENTS = item("emerald");
    static final Component RELOAD = item("ender_eye");
    static final Component TRADES = item("emerald");
    /** Heads have no item texture, so it's the default skin's head. */
    static final Component PLAYER_HEADS = Component.object(ObjectContents.playerHead()
        .texture(Key.key("entity/player/wide/steve"))
        .build());

    private Icons() {
    }

    static Component label(final Component icon, final ComponentLike text) {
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
