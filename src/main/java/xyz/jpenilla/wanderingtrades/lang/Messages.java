package xyz.jpenilla.wanderingtrades.lang;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.minimessage.translation.Argument;
import org.jspecify.annotations.NullMarked;

/**
 * The plugin's messages, translated for each player by the server from the lang files loaded by {@link Translations}.
 */
@NullMarked
public final class Messages {
    public static final TranslatableComponent COMMAND_ABOUT_DESCRIPTION = key("command.about.description");

    public static final TranslatableComponent COMMAND_HELP_DESCRIPTION = key("command.help.description");
    public static final TranslatableComponent COMMAND_HELP_QUERY = key("command.help.query");
    public static final TranslatableComponent COMMAND_HELP_CLICK = key("command.help.click");

    public static final TranslatableComponent COMMAND_RELOAD_DESCRIPTION = key("command.reload.description");
    public static final TranslatableComponent COMMAND_RELOAD_RELOADING = key("command.reload.reloading");
    public static final TranslatableComponent COMMAND_RELOAD_DONE = key("command.reload.done");
    public static final TranslatableComponent COMMAND_RELOAD_FAILED = key("command.reload.failed");

    public static final TranslatableComponent COMMAND_EDIT_MENU_DESCRIPTION = key("command.edit.menu.description");
    public static final TranslatableComponent COMMAND_EDIT_DESCRIPTION = key("command.edit.description");
    public static final TranslatableComponent COMMAND_EDIT_CONFIG_DESCRIPTION = key("command.edit.config.description");
    public static final TranslatableComponent COMMAND_EDIT_PLAYER_HEADS_DESCRIPTION = key("command.edit.player-heads.description");
    public static final TranslatableComponent COMMAND_EDIT_FOLIA = key("command.edit.folia");

    public static final TranslatableComponent COMMAND_SUMMON_DESCRIPTION = key("command.summon.description");

    public static final TranslatableComponent COMMAND_SUMMON_NATURAL_DESCRIPTION = key("command.summon-natural.description");

    public static final TranslatableComponent COMMAND_SUMMON_VILLAGER_DESCRIPTION = key("command.summon-villager.description");

    public static final TranslatableComponent COMMAND_TRADE_IN_USE = key("command.trade.in-use");

    public static final TranslatableComponent COMMAND_HOLD_HEAD = key("command.hold-head");
    public static final TranslatableComponent COMMAND_FREEZE_HEAD_DESCRIPTION = key("command.freeze-head.description");
    public static final TranslatableComponent COMMAND_FREEZE_HEAD_FROZEN = key("command.freeze-head.frozen");
    public static final TranslatableComponent COMMAND_FREEZE_HEAD_NOT_DYNAMIC = key("command.freeze-head.not-dynamic");
    public static final TranslatableComponent COMMAND_FREEZE_HEAD_FAILED = key("command.freeze-head.failed");
    public static final TranslatableComponent COMMAND_FREEZE_HEAD_MOVED = key("command.freeze-head.moved");
    public static final TranslatableComponent COMMAND_UNFREEZE_HEAD_DESCRIPTION = key("command.unfreeze-head.description");
    public static final TranslatableComponent COMMAND_UNFREEZE_HEAD_UNFROZEN = key("command.unfreeze-head.unfrozen");
    public static final TranslatableComponent COMMAND_UNFREEZE_HEAD_NOT_FROZEN = key("command.unfreeze-head.not-frozen");

    public static final TranslatableComponent COMMAND_NO_TRADE_CONFIG = key("command.no-trade-config");

    public static final TranslatableComponent BACK = key("gui.common.back");
    public static final TranslatableComponent CLOSE = key("gui.common.close");
    public static final TranslatableComponent DONE = key("gui.common.done");
    public static final TranslatableComponent SAVE = key("gui.common.save");
    public static final TranslatableComponent CANCEL = key("gui.common.cancel");
    public static final TranslatableComponent DELETE = key("gui.common.delete");
    public static final TranslatableComponent DELETE_TITLE = key("gui.common.delete-title");
    public static final TranslatableComponent EDIT_SAVED = key("gui.common.edit.saved");
    public static final TranslatableComponent EDIT_UNCHANGED = key("gui.common.edit.unchanged");
    public static final TranslatableComponent EDIT_CANCELLED = key("gui.common.edit.cancelled");
    public static final TranslatableComponent TOGGLE_ENABLED = key("gui.common.toggle.enabled");
    public static final TranslatableComponent TOGGLE_DISABLED = key("gui.common.toggle.disabled");
    public static final TranslatableComponent PAGE_PREVIOUS = key("gui.common.page.previous");
    public static final TranslatableComponent PAGE_NEXT = key("gui.common.page.next");
    public static final TranslatableComponent PAGE_POSITION = key("gui.common.page.position");
    public static final TranslatableComponent TEXT_ONE_PER_LINE = key("gui.common.text.one-per-line");
    public static final TranslatableComponent TEXT_LONGER = key("gui.common.text.longer");
    public static final TranslatableComponent TEXT_TOO_LONG = key("gui.common.text.too-long");
    public static final TranslatableComponent TEXT_TOO_LONG_MULTIPLE = key("gui.common.text.too-long-multiple");
    public static final TranslatableComponent INPUT_ERROR_EMPTY = key("gui.common.input-error.empty");
    public static final TranslatableComponent INPUT_ERROR_NUMBER = key("gui.common.input-error.number");
    public static final TranslatableComponent INPUT_ERROR_NUMBER_OR_RANGE = key("gui.common.input-error.number-or-range");
    public static final TranslatableComponent INPUT_ERROR_AT_LEAST_0 = key("gui.common.input-error.at-least-0");
    public static final TranslatableComponent INPUT_ERROR_RANGE_AT_LEAST_0 = key("gui.common.input-error.range-at-least-0");
    public static final TranslatableComponent INPUT_ERROR_RANGE_ORDER = key("gui.common.input-error.range-order");
    public static final TranslatableComponent INPUT_ERROR_AT_LEAST_MINUS_1 = key("gui.common.input-error.at-least-minus-1");
    public static final TranslatableComponent INPUT_ERROR_POSITIVE = key("gui.common.input-error.positive");
    public static final TranslatableComponent INPUT_ERROR_NO_DOTS = key("gui.common.input-error.no-dots");
    public static final TranslatableComponent INPUT_ERROR_NO_SLASHES = key("gui.common.input-error.no-slashes");
    public static final TranslatableComponent INPUT_ERROR_NO_SPACES = key("gui.common.input-error.no-spaces");
    public static final TranslatableComponent INPUT_ERROR_NAME_TAKEN = key("gui.common.input-error.name-taken");

    public static final TranslatableComponent CONFIG_HUB_TITLE = key("gui.config-hub.title");
    public static final TranslatableComponent CONFIG_HUB_RELOAD = key("gui.config-hub.reload");
    public static final TranslatableComponent CONFIG_TITLE = key("gui.config.title");
    public static final TranslatableComponent CONFIG_NATURAL = key("gui.config.natural.label");
    public static final TranslatableComponent CONFIG_NATURAL_TOOLTIP = key("gui.config.natural.tooltip");
    public static final TranslatableComponent CONFIG_NATURAL_ENABLED = key("gui.config.natural.enabled.label");
    public static final TranslatableComponent CONFIG_NATURAL_ENABLED_TOOLTIP = key("gui.config.natural.enabled.tooltip");
    public static final TranslatableComponent CONFIG_NATURAL_REMOVE_ORIGINAL_TRADES = key("gui.config.natural.remove-original-trades.label");
    public static final TranslatableComponent CONFIG_NATURAL_REMOVE_ORIGINAL_TRADES_TOOLTIP = key("gui.config.natural.remove-original-trades.tooltip");
    public static final TranslatableComponent CONFIG_NATURAL_ALLOW_MULTIPLE_SETS = key("gui.config.natural.allow-multiple-sets.label");
    public static final TranslatableComponent CONFIG_NATURAL_ALLOW_MULTIPLE_SETS_TOOLTIP = key("gui.config.natural.allow-multiple-sets.tooltip");
    public static final TranslatableComponent CONFIG_NATURAL_WORLD_MODE = key("gui.config.natural.world-mode.label");
    public static final TranslatableComponent CONFIG_NATURAL_WORLD_MODE_EXCEPT = key("gui.config.natural.world-mode.except");
    public static final TranslatableComponent CONFIG_NATURAL_WORLD_MODE_ONLY = key("gui.config.natural.world-mode.only");
    public static final TranslatableComponent CONFIG_NATURAL_WORLDS = key("gui.config.natural.worlds.label");
    public static final TranslatableComponent CONFIG_NATURAL_WORLDS_TOOLTIP = key("gui.config.natural.worlds.tooltip");
    public static final TranslatableComponent CONFIG_SUMMONED = key("gui.config.summoned.label");
    public static final TranslatableComponent CONFIG_SUMMONED_TOOLTIP = key("gui.config.summoned.tooltip");
    public static final TranslatableComponent CONFIG_SUMMONED_PREVENT_NIGHT_INVISIBILITY = key("gui.config.summoned.prevent-night-invisibility.label");
    public static final TranslatableComponent CONFIG_SUMMONED_PREVENT_NIGHT_INVISIBILITY_TOOLTIP = key("gui.config.summoned.prevent-night-invisibility.tooltip");
    public static final TranslatableComponent CONFIG_SUMMONED_REFRESH = key("gui.config.summoned.refresh.label");
    public static final TranslatableComponent CONFIG_SUMMONED_REFRESH_TOOLTIP = key("gui.config.summoned.refresh.tooltip");
    public static final TranslatableComponent CONFIG_SUMMONED_REFRESH_MINUTES = key("gui.config.summoned.refresh-minutes.label");
    public static final TranslatableComponent CONFIG_SUMMONED_REFRESH_MINUTES_TOOLTIP = key("gui.config.summoned.refresh-minutes.tooltip");
    public static final TranslatableComponent CONFIG_SUMMONED_REGION_MODE = key("gui.config.summoned.region-mode.label");
    public static final TranslatableComponent CONFIG_SUMMONED_REGION_MODE_EXCEPT = key("gui.config.summoned.region-mode.except");
    public static final TranslatableComponent CONFIG_SUMMONED_REGION_MODE_ONLY = key("gui.config.summoned.region-mode.only");
    public static final TranslatableComponent CONFIG_SUMMONED_REGIONS = key("gui.config.summoned.regions.label");
    public static final TranslatableComponent CONFIG_SUMMONED_REGIONS_TOOLTIP = key("gui.config.summoned.regions.tooltip");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS = key("gui.config.notifications.label");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_TOOLTIP = key("gui.config.notifications.tooltip");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_ENABLED = key("gui.config.notifications.enabled.label");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_ENABLED_TOOLTIP = key("gui.config.notifications.enabled.tooltip");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_MODE = key("gui.config.notifications.mode.label");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_MODE_ALL = key("gui.config.notifications.mode.all");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_MODE_WORLD = key("gui.config.notifications.mode.world");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_MODE_NEARBY = key("gui.config.notifications.mode.nearby");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_RADIUS = key("gui.config.notifications.radius.label");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_RADIUS_TOOLTIP = key("gui.config.notifications.radius.tooltip");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_HEIGHT = key("gui.config.notifications.height.label");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_HEIGHT_ANY = key("gui.config.notifications.height.any");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_HEIGHT_WITHIN = key("gui.config.notifications.height.within");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_COMMANDS = key("gui.config.notifications.commands.label");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_COMMANDS_TOOLTIP = key("gui.config.notifications.commands.tooltip");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_PLAYER_COMMANDS = key("gui.config.notifications.player-commands.label");
    public static final TranslatableComponent CONFIG_NOTIFICATIONS_PLAYER_COMMANDS_TOOLTIP = key("gui.config.notifications.player-commands.tooltip");

    public static final TranslatableComponent PLAYER_HEADS_TITLE = key("gui.player-heads.title");
    public static final TranslatableComponent PLAYER_HEADS_ENABLED = key("gui.player-heads.enabled.label");
    public static final TranslatableComponent PLAYER_HEADS_ENABLED_TOOLTIP = key("gui.player-heads.enabled.tooltip");
    public static final TranslatableComponent PLAYER_HEADS_CHANCE = key("gui.player-heads.chance.label");
    public static final TranslatableComponent PLAYER_HEADS_AMOUNT = key("gui.player-heads.amount.label");
    public static final TranslatableComponent PLAYER_HEADS_AMOUNT_TOOLTIP = key("gui.player-heads.amount.tooltip");
    public static final TranslatableComponent PLAYER_HEADS_HEADS_PER_TRADE = key("gui.player-heads.heads-per-trade.label");
    public static final TranslatableComponent PLAYER_HEADS_MAX_DAYS_OFFLINE = key("gui.player-heads.max-days-offline.label");
    public static final TranslatableComponent PLAYER_HEADS_MAX_DAYS_OFFLINE_TOOLTIP = key("gui.player-heads.max-days-offline.tooltip");
    public static final TranslatableComponent PLAYER_HEADS_EXCLUDED_PLAYERS = key("gui.player-heads.excluded-players.label");
    public static final TranslatableComponent PLAYER_HEADS_EXCLUDED_PLAYERS_TOOLTIP = key("gui.player-heads.excluded-players.tooltip");
    public static final TranslatableComponent PLAYER_HEADS_REQUIRE_PERMISSION = key("gui.player-heads.require-permission.label");
    public static final TranslatableComponent PLAYER_HEADS_REQUIRE_PERMISSION_TOOLTIP = key("gui.player-heads.require-permission.tooltip");
    public static final TranslatableComponent PLAYER_HEADS_NAME = key("gui.player-heads.name.label");
    public static final TranslatableComponent PLAYER_HEADS_NAME_TOOLTIP = key("gui.player-heads.name.tooltip");
    public static final TranslatableComponent PLAYER_HEADS_LORE = key("gui.player-heads.lore.label");
    public static final TranslatableComponent PLAYER_HEADS_LORE_TOOLTIP = key("gui.player-heads.lore.tooltip");
    public static final TranslatableComponent PLAYER_HEADS_INGREDIENTS_TOOLTIP = key("gui.player-heads.ingredients.tooltip");
    public static final TranslatableComponent PLAYER_HEADS_INGREDIENTS_TITLE = key("gui.player-heads.ingredients.title");
    public static final TranslatableComponent PLAYER_HEADS_INGREDIENTS_SAVE_REQUIREMENT = key("gui.player-heads.ingredients.save-requirement");
    public static final TranslatableComponent PLAYER_HEADS_SETTINGS_TOOLTIP = key("gui.player-heads.settings.tooltip");
    public static final TranslatableComponent PLAYER_HEADS_SETTINGS_TITLE = key("gui.player-heads.settings.title");

    public static final TranslatableComponent TRADE_CONFIG_LIST_TITLE = key("gui.trade-config.list.title");
    public static final TranslatableComponent TRADE_CONFIG_LIST_NEW = key("gui.trade-config.list.new");
    public static final TranslatableComponent TRADE_CONFIG_LIST_NO_TRADES = key("gui.trade-config.list.no-trades");
    public static final TranslatableComponent TRADE_CONFIG_LIST_AND_MORE = key("gui.trade-config.list.and-more");
    public static final TranslatableComponent TRADE_CONFIG_LIST_SETTINGS = key("gui.trade-config.list.settings");
    public static final TranslatableComponent TRADE_CONFIG_CREATE_TITLE = key("gui.trade-config.create.title");
    public static final TranslatableComponent TRADE_CONFIG_CREATE_PROMPT = key("gui.trade-config.create.prompt");
    public static final TranslatableComponent TRADE_CONFIG_CREATE_FAILED = key("gui.trade-config.create.failed");
    public static final TranslatableComponent TRADE_CONFIG_DELETE_FAILED = key("gui.trade-config.delete.failed");
    public static final TranslatableComponent TRADE_CONFIG_DELETE_WARNING = key("gui.trade-config.delete.warning");
    public static final TranslatableComponent TRADE_CONFIG_DELETE_SUCCESS = key("gui.trade-config.delete.success");
    public static final TranslatableComponent TRADE_CONFIG_DELETE_STALE = key("gui.trade-config.delete.stale");
    public static final TranslatableComponent TRADE_CONFIG_DELETED = key("gui.trade-config.deleted");
    public static final TranslatableComponent TRADE_CONFIG_SETTINGS_TITLE = key("gui.trade-config.settings.title");
    public static final TranslatableComponent TRADE_CONFIG_SETTINGS_CHANCE = key("gui.trade-config.settings.chance.label");
    public static final TranslatableComponent TRADE_CONFIG_SETTINGS_WEIGHT = key("gui.trade-config.settings.weight.label");
    public static final TranslatableComponent TRADE_CONFIG_SETTINGS_CUSTOM_NAME = key("gui.trade-config.settings.custom-name.label");
    public static final TranslatableComponent TRADE_CONFIG_SETTINGS_CUSTOM_NAME_TOOLTIP = key("gui.trade-config.settings.custom-name.tooltip");
    public static final TranslatableComponent TRADE_CONFIG_SETTINGS_INVINCIBLE = key("gui.trade-config.settings.invincible.label");
    public static final TranslatableComponent TRADE_CONFIG_SETTINGS_INVINCIBLE_TOOLTIP = key("gui.trade-config.settings.invincible.tooltip");
    public static final TranslatableComponent TRADE_CONFIG_SETTINGS_DISABLE_HERO_GIFTS = key("gui.trade-config.settings.disable-hero-gifts.label");
    public static final TranslatableComponent TRADE_CONFIG_SETTINGS_DISABLE_HERO_GIFTS_TOOLTIP = key("gui.trade-config.settings.disable-hero-gifts.tooltip");
    public static final TranslatableComponent TRADE_CONFIG_SETTINGS_RANDOM_AMOUNT = key("gui.trade-config.settings.random-amount.label");
    public static final TranslatableComponent TRADE_CONFIG_SETTINGS_RANDOM_AMOUNT_TOOLTIP = key("gui.trade-config.settings.random-amount.tooltip");
    public static final TranslatableComponent TRADE_CONFIG_TRADES_NEW = key("gui.trade-config.trades.new");
    public static final TranslatableComponent TRADE_CONFIG_TRADES_COST = key("gui.trade-config.trades.cost");

    public static final TranslatableComponent TRADE_TITLE_NEW = key("gui.trade.title-new");
    public static final TranslatableComponent TRADE_DELETE_WARNING = key("gui.trade.delete.warning");
    public static final TranslatableComponent TRADE_DELETE_SUCCESS = key("gui.trade.delete.success");
    public static final TranslatableComponent TRADE_INGREDIENT_1 = key("gui.trade.ingredient-1");
    public static final TranslatableComponent TRADE_INGREDIENT_2 = key("gui.trade.ingredient-2");
    public static final TranslatableComponent TRADE_RESULT = key("gui.trade.result");
    public static final TranslatableComponent TRADE_SLOT_REQUIRED = key("gui.trade.slot.required");
    public static final TranslatableComponent TRADE_SLOT_OPTIONAL = key("gui.trade.slot.optional");
    public static final TranslatableComponent TRADE_SLOT_CLICK_WITH_ITEM = key("gui.trade.slot.click-with-item");
    public static final TranslatableComponent TRADE_SLOT_RESTORE = key("gui.trade.slot.restore");
    public static final TranslatableComponent TRADE_SAVE_REQUIREMENT = key("gui.trade.save-requirement");
    public static final TranslatableComponent TRADE_OPTIONS = key("gui.trade.options.label");
    public static final TranslatableComponent TRADE_OPTIONS_TITLE = key("gui.trade.options.title");
    public static final TranslatableComponent TRADE_NAME = key("gui.trade.name.label");
    public static final TranslatableComponent TRADE_NAME_TOOLTIP = key("gui.trade.name.tooltip");
    public static final TranslatableComponent TRADE_MAX_USES = key("gui.trade.max-uses.label");
    public static final TranslatableComponent TRADE_MAX_USES_TOOLTIP = key("gui.trade.max-uses.tooltip");
    public static final TranslatableComponent TRADE_EXP_REWARD = key("gui.trade.exp-reward.label");
    public static final TranslatableComponent TRADE_EXP_REWARD_TOOLTIP = key("gui.trade.exp-reward.tooltip");
    public static final TranslatableComponent TRADE_NO_EXP_REWARD = key("gui.trade.no-exp-reward");
    public static final TranslatableComponent TRADE_CONFLICT_TITLE = key("gui.trade.conflict.title");
    public static final TranslatableComponent TRADE_CONFLICT_CHANGED = key("gui.trade.conflict.changed");
    public static final TranslatableComponent TRADE_CONFLICT_DELETED = key("gui.trade.conflict.deleted");
    public static final TranslatableComponent TRADE_CONFLICT_NAME_TAKEN = key("gui.trade.conflict.name-taken");
    public static final TranslatableComponent TRADE_CONFLICT_KEEP_EDITING = key("gui.trade.conflict.keep-editing");
    public static final TranslatableComponent TRADE_CONFLICT_SAVE_ANYWAY = key("gui.trade.conflict.save-anyway");

    private Messages() {
    }

    private static TranslatableComponent key(final String key) {
        return Component.translatable(Translations.KEY_PREFIX + key);
    }

    /**
     * A placeholder's value, as a message argument.
     */
    public static ComponentLike argument(final String name, final ComponentLike value) {
        return Argument.component(name, value);
    }

    /**
     * A placeholder's value, inserted as plain text.
     */
    public static ComponentLike argument(final String name, final Object value) {
        return Argument.string(name, value.toString());
    }

    /**
     * The {@code <name>} placeholder, used by messages about something named.
     */
    public static ComponentLike name(final String name) {
        return argument("name", name);
    }
}
