package xyz.jpenilla.wanderingtrades.util;

import org.bukkit.NamespacedKey;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;

/**
 * Keys of the data stored on traders.
 */
@NullMarked
public final class NamespacedKeys {
    private NamespacedKeys() {
    }

    public static final NamespacedKey CONFIG_NAME = new NamespacedKey(WanderingTrades.instance(), "wtConfig");
    public static final NamespacedKey PROTECT = new NamespacedKey(WanderingTrades.instance(), "wtProtect");
    public static final NamespacedKey PREVENT_INVISIBILITY = new NamespacedKey(WanderingTrades.instance(), "wtPreventInvisibility");
    public static final NamespacedKey REFRESH_NATURAL = new NamespacedKey(WanderingTrades.instance(), "wtRefreshNatural");
    public static final NamespacedKey LAST_REFRESH = new NamespacedKey(WanderingTrades.instance(), "wt_last_refresh_time");
}
