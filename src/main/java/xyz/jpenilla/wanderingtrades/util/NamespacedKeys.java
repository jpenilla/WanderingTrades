package xyz.jpenilla.wanderingtrades.util;

import org.bukkit.NamespacedKey;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;

/**
 * Keys of the data stored on traders and items.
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
    /** On frozen heads: the profile to unfreeze to, as {@code id:<uuid>} or {@code name:<name>}. */
    public static final NamespacedKey FROZEN_HEAD_PROFILE = new NamespacedKey(WanderingTrades.instance(), "frozen_head_profile");
    /** On frozen heads: the date in their lore line, to find it again. */
    public static final NamespacedKey FROZEN_HEAD_DATE = new NamespacedKey(WanderingTrades.instance(), "frozen_head_date");
}
