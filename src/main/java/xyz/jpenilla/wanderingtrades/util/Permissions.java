package xyz.jpenilla.wanderingtrades.util;

import org.jspecify.annotations.NullMarked;

@NullMarked
public final class Permissions {
    private Permissions() {
    }

    public static final String HEAD_AVAILABLE = "wanderingtrades.headavailable";
    public static final String TRADER_SPAWN_NOTIFICATIONS = "wanderingtrades.trader-spawn-notifications";
    public static final String RELOAD = "wanderingtrades.reload";
    public static final String FREEZE_HEAD = "wanderingtrades.freezehead";
    public static final String UNFREEZE_HEAD = "wanderingtrades.unfreezehead";
    public static final String EDIT = "wanderingtrades.edit";
    public static final String NAME_HAND = "wanderingtrades.namehand";
    public static final String SUMMON = "wanderingtrades.summon";
    public static final String SUMMON_NATURAL = "wanderingtrades.summonnatural";
    public static final String SUMMON_VILLAGER = "wanderingtrades.villager";
    public static final String NAME_ENTITY = "wanderingtrades.name";
    public static final String TRADE_CONFIG = "wanderingtrades.tradecommand";
    public static final String TRADE_CONFIG_OTHERS = "wanderingtrades.tradecommand.others";
    public static final String TRADE_NATURAL = "wanderingtrades.tradenaturalcommand";
    public static final String TRADE_NATURAL_OTHERS = "wanderingtrades.tradenaturalcommand.others";
    public static final String DAMAGE_PROTECTED = "wanderingtrades.damage";
}
