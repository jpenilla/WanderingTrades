package xyz.jpenilla.wanderingtrades.config;

import com.google.common.base.Suppliers;
import java.io.IOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.file.YamlConfiguration;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.minecraft.extras.RichDescription;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import xyz.jpenilla.wanderingtrades.util.Components;

import static net.kyori.adventure.text.minimessage.MiniMessage.miniMessage;

@NullMarked
@SuppressWarnings("unused") // Command help messages retrieved by key
public final class Messages {
    private static final Map<String, Message> MESSAGES = new HashMap<>();

    @Key("command.about.description")
    public static SingleMessage COMMAND_ABOUT_DESCRIPTION;
    @Key("command.argument.help-query")
    public static SingleMessage COMMAND_ARGUMENT_HELP_QUERY;
    @Key("command.edit.config.description")
    public static SingleMessage COMMAND_EDIT_CONFIG_DESCRIPTION;
    @Key("command.edit.playerheads.description")
    public static SingleMessage COMMAND_EDIT_PLAYERHEADS_DESCRIPTION;
    @Key("command.edit.description")
    public static SingleMessage COMMAND_EDIT_DESCRIPTION;
    @Key("command.help.description")
    public static SingleMessage COMMAND_HELP_DESCRIPTION;
    @Key("command.exception.parse.no-trade-config")
    public static SingleMessage COMMAND_PARSE_EXCEPTION_NO_TRADE_CONFIG;
    @Key("command.trade.in-use")
    public static SingleMessage COMMAND_TRADE_IN_USE;
    @Key("command.reload.message")
    public static SingleMessage COMMAND_RELOAD;
    @Key("command.reload.description")
    public static SingleMessage COMMAND_RELOAD_DESCRIPTION;
    @Key("command.reload.done-message")
    public static SingleMessage COMMAND_RELOAD_DONE;
    @Key("command.summonnatural.description")
    public static SingleMessage COMMAND_SUMMONNATURAL_DESCRIPTION;
    @Key("command.summonvillager.description")
    public static SingleMessage COMMAND_SUMMONVILLAGER_DESCRIPTION;
    @Key("command.summon.description")
    public static SingleMessage COMMAND_SUMMON_DESCRIPTION;
    @Key("gui.back.name")
    public static SingleMessage GUI_BACK;
    @Key("gui.close.name")
    public static SingleMessage GUI_CLOSE;
    @Key("gui.config.allow-multiple-sets")
    public static SingleMessage GUI_CONFIG_ALLOW_MULTIPLE_SETS;
    @Key("gui.config.allow-multiple-sets-tooltip")
    public static SingleMessage GUI_CONFIG_ALLOW_MULTIPLE_SETS_TOOLTIP;
    @Key("gui.config.enabled")
    public static SingleMessage GUI_CONFIG_ENABLED;
    @Key("gui.config.enabled-tooltip")
    public static SingleMessage GUI_CONFIG_ENABLED_TOOLTIP;
    @Key("gui.config.prevent-night-invisibility")
    public static SingleMessage GUI_CONFIG_PREVENT_NIGHT_INVISIBILITY;
    @Key("gui.config.prevent-night-invisibility-tooltip")
    public static SingleMessage GUI_CONFIG_PREVENT_NIGHT_INVISIBILITY_TOOLTIP;
    @Key("gui.config.refresh")
    public static SingleMessage GUI_CONFIG_REFRESH;
    @Key("gui.config.refresh-tooltip")
    public static SingleMessage GUI_CONFIG_REFRESH_TOOLTIP;
    @Key("gui.config.refresh-minutes.name")
    public static SingleMessage GUI_CONFIG_REFRESH_MINUTES;
    @Key("gui.config.refresh-minutes.tooltip")
    public static SingleMessage GUI_CONFIG_REFRESH_MINUTES_TOOLTIP;
    @Key("gui.config.remove-original")
    public static SingleMessage GUI_CONFIG_REMOVE_ORIGINAL;
    @Key("gui.config.remove-original-tooltip")
    public static SingleMessage GUI_CONFIG_REMOVE_ORIGINAL_TOOLTIP;
    @Key("gui.config.title")
    public static SingleMessage GUI_CONFIG_TITLE;
    @Key("gui.config.wg-list.name")
    public static SingleMessage GUI_CONFIG_WG_LIST;
    @Key("gui.config.wg-list.tooltip")
    public static SingleMessage GUI_CONFIG_WG_LIST_TOOLTIP;
    @Key("gui.config.natural.name")
    public static SingleMessage GUI_CONFIG_NATURAL;
    @Key("gui.config.natural.tooltip")
    public static SingleMessage GUI_CONFIG_NATURAL_TOOLTIP;
    @Key("gui.config.summoned.name")
    public static SingleMessage GUI_CONFIG_SUMMONED;
    @Key("gui.config.summoned.tooltip")
    public static SingleMessage GUI_CONFIG_SUMMONED_TOOLTIP;
    @Key("gui.config.notifications.name")
    public static SingleMessage GUI_CONFIG_NOTIFICATIONS;
    @Key("gui.config.notifications.tooltip")
    public static SingleMessage GUI_CONFIG_NOTIFICATIONS_TOOLTIP;
    @Key("gui.config.reload")
    public static SingleMessage GUI_CONFIG_RELOAD;
    @Key("gui.config.world-list.name")
    public static SingleMessage GUI_CONFIG_WORLD_LIST;
    @Key("gui.config.world-list.tooltip")
    public static SingleMessage GUI_CONFIG_WORLD_LIST_TOOLTIP;
    @Key("gui.config.notify-enabled")
    public static SingleMessage GUI_CONFIG_NOTIFY_ENABLED;
    @Key("gui.config.notify-enabled-tooltip")
    public static SingleMessage GUI_CONFIG_NOTIFY_ENABLED_TOOLTIP;
    @Key("gui.config.world-mode.name")
    public static SingleMessage GUI_CONFIG_WORLD_MODE;
    @Key("gui.config.world-mode.except")
    public static SingleMessage GUI_CONFIG_WORLD_MODE_EXCEPT;
    @Key("gui.config.world-mode.only")
    public static SingleMessage GUI_CONFIG_WORLD_MODE_ONLY;
    @Key("gui.config.wg-mode.name")
    public static SingleMessage GUI_CONFIG_WG_MODE;
    @Key("gui.config.wg-mode.except")
    public static SingleMessage GUI_CONFIG_WG_MODE_EXCEPT;
    @Key("gui.config.wg-mode.only")
    public static SingleMessage GUI_CONFIG_WG_MODE_ONLY;
    @Key("gui.config.notify-mode.name")
    public static SingleMessage GUI_CONFIG_NOTIFY_MODE;
    @Key("gui.config.notify-mode.all")
    public static SingleMessage GUI_CONFIG_NOTIFY_MODE_ALL;
    @Key("gui.config.notify-mode.world")
    public static SingleMessage GUI_CONFIG_NOTIFY_MODE_WORLD;
    @Key("gui.config.notify-mode.nearby")
    public static SingleMessage GUI_CONFIG_NOTIFY_MODE_NEARBY;
    @Key("gui.config.notify-radius.name")
    public static SingleMessage GUI_CONFIG_NOTIFY_RADIUS;
    @Key("gui.config.notify-radius.tooltip")
    public static SingleMessage GUI_CONFIG_NOTIFY_RADIUS_TOOLTIP;
    @Key("gui.config.notify-height.name")
    public static SingleMessage GUI_CONFIG_NOTIFY_HEIGHT;
    @Key("gui.config.notify-height.any")
    public static SingleMessage GUI_CONFIG_NOTIFY_HEIGHT_ANY;
    @Key("gui.config.notify-height.within")
    public static SingleMessage GUI_CONFIG_NOTIFY_HEIGHT_WITHIN;
    @Key("gui.config.notify-commands.name")
    public static SingleMessage GUI_CONFIG_NOTIFY_COMMANDS;
    @Key("gui.config.notify-commands.tooltip")
    public static SingleMessage GUI_CONFIG_NOTIFY_COMMANDS_TOOLTIP;
    @Key("gui.config.notify-player-commands.name")
    public static SingleMessage GUI_CONFIG_NOTIFY_PLAYER_COMMANDS;
    @Key("gui.config.notify-player-commands.tooltip")
    public static SingleMessage GUI_CONFIG_NOTIFY_PLAYER_COMMANDS_TOOLTIP;
    @Key("gui.done")
    public static SingleMessage GUI_DONE;
    @Key("gui.too-long")
    public static SingleMessage GUI_TOO_LONG;
    @Key("gui.too-long-multiple")
    public static SingleMessage GUI_TOO_LONG_MULTIPLE;
    @Key("gui.one-per-line")
    public static SingleMessage GUI_ONE_PER_LINE;
    @Key("gui.longer-text")
    public static SingleMessage GUI_LONGER_TEXT;
    @Key("gui.paged.last.name")
    public static SingleMessage GUI_PAGED_LAST;
    @Key("gui.paged.next.name")
    public static SingleMessage GUI_PAGED_NEXT;
    @Key("gui.paged.position")
    public static SingleMessage GUI_PAGED_POSITION;
    @Key("gui.ph-config.amount")
    public static SingleMessage GUI_PH_CONFIG_AMOUNT;
    @Key("gui.ph-config.amount-tooltip")
    public static SingleMessage GUI_PH_CONFIG_AMOUNT_TOOLTIP;
    @Key("gui.ph-config.amount-heads")
    public static SingleMessage GUI_PH_CONFIG_AMOUNT_HEADS;
    @Key("gui.ph-config.blacklist")
    public static SingleMessage GUI_PH_CONFIG_BLACKLIST;
    @Key("gui.ph-config.blacklist-tooltip")
    public static SingleMessage GUI_PH_CONFIG_BLACKLIST_TOOLTIP;
    @Key("gui.ph-config.chance")
    public static SingleMessage GUI_PH_CONFIG_CHANCE;
    @Key("gui.ph-config.custom-name-tooltip")
    public static SingleMessage GUI_PH_CONFIG_CUSTOM_NAME_TOOLTIP;
    @Key("gui.ph-config.days")
    public static SingleMessage GUI_PH_CONFIG_DAYS;
    @Key("gui.ph-config.days-tooltip")
    public static SingleMessage GUI_PH_CONFIG_DAYS_TOOLTIP;
    @Key("gui.ph-config.enabled")
    public static SingleMessage GUI_PH_CONFIG_ENABLED;
    @Key("gui.ph-config.enabled-tooltip")
    public static SingleMessage GUI_PH_CONFIG_ENABLED_TOOLTIP;
    @Key("gui.ph-config.ingredients")
    public static SingleMessage GUI_PH_CONFIG_INGREDIENTS;
    @Key("gui.ph-config.ingredients-tooltip")
    public static SingleMessage GUI_PH_CONFIG_INGREDIENTS_TOOLTIP;
    @Key("gui.ph-config.pwl-enabled")
    public static SingleMessage GUI_PH_CONFIG_PWL_ENABLED;
    @Key("gui.ph-config.pwl-enabled-tooltip")
    public static SingleMessage GUI_PH_CONFIG_PWL_ENABLED_TOOLTIP;
    @Key("gui.ph-config.result-lore")
    public static SingleMessage GUI_PH_CONFIG_RESULT_LORE;
    @Key("gui.ph-config.result-lore-tooltip")
    public static SingleMessage GUI_PH_CONFIG_RESULT_LORE_TOOLTIP;
    @Key("gui.ph-config.save-requirement")
    public static SingleMessage GUI_PH_CONFIG_SAVE_REQUIREMENT;
    @Key("gui.ph-config.title")
    public static SingleMessage GUI_PH_CONFIG_TITLE;
    @Key("gui.tc-edit.chance")
    public static SingleMessage GUI_TC_EDIT_CHANCE;
    @Key("gui.tc-edit.custom-name")
    public static SingleMessage GUI_TC_EDIT_CUSTOM_NAME;
    @Key("gui.tc-edit.custom-name-tooltip")
    public static SingleMessage GUI_TC_EDIT_CUSTOM_NAME_TOOLTIP;
    @Key("gui.tc-edit.invincible")
    public static SingleMessage GUI_TC_EDIT_INVINCIBLE;
    @Key("gui.tc-edit.invincible-tooltip")
    public static SingleMessage GUI_TC_EDIT_INVINCIBLE_TOOLTIP;
    @Key("gui.tc-edit.disable-hero-gifts")
    public static SingleMessage GUI_TC_EDIT_DISABLE_HERO_GIFTS;
    @Key("gui.tc-edit.disable-hero-gifts-tooltip")
    public static SingleMessage GUI_TC_EDIT_DISABLE_HERO_GIFTS_TOOLTIP;
    @Key("gui.tc-edit.random-amount")
    public static SingleMessage GUI_TC_EDIT_RANDOM_AMOUNT;
    @Key("gui.tc-edit.random-amount-tooltip")
    public static SingleMessage GUI_TC_EDIT_RANDOM_AMOUNT_TOOLTIP;
    @Key("gui.tc-edit.weight")
    public static SingleMessage GUI_TC_EDIT_WEIGHT;
    @Key("gui.tc-edit.title")
    public static SingleMessage GUI_TC_EDIT_TITLE;
    @Key("gui.tc-list.add-config.name")
    public static SingleMessage GUI_TC_LIST_ADD_CONFIG;
    @Key("gui.tc-list.and-more")
    public static SingleMessage GUI_TC_LIST_AND_MORE;
    @Key("gui.tc-list.disabled")
    public static SingleMessage GUI_TC_LIST_DISABLED;
    @Key("gui.tc-list.enabled")
    public static SingleMessage GUI_TC_LIST_ENABLED;
    @Key("gui.tc-list.no-trades")
    public static SingleMessage GUI_TC_LIST_NO_TRADES;
    @Key("gui.tc-list.settings")
    public static SingleMessage GUI_TC_LIST_SETTINGS;
    @Key("gui.tc-list.title")
    public static SingleMessage GUI_TC_LIST_TITLE;
    @Key("gui.trade.cancel.name")
    public static SingleMessage GUI_TRADE_CANCEL;
    @Key("gui.trade.conflict-changed")
    public static SingleMessage GUI_TRADE_CONFLICT_CHANGED;
    @Key("gui.trade.conflict-deleted")
    public static SingleMessage GUI_TRADE_CONFLICT_DELETED;
    @Key("gui.trade.conflict-name-taken")
    public static SingleMessage GUI_TRADE_CONFLICT_NAME_TAKEN;
    @Key("gui.trade.keep-editing")
    public static SingleMessage GUI_TRADE_KEEP_EDITING;
    @Key("gui.trade.save-anyway")
    public static SingleMessage GUI_TRADE_SAVE_ANYWAY;
    @Key("gui.trade.create.title")
    public static SingleMessage GUI_TRADE_CREATE_TITLE;
    @Key("gui.trade.delete.name")
    public static SingleMessage GUI_TRADE_DELETE;
    @Key("gui.trade.edit.title")
    public static SingleMessage GUI_TRADE_EDIT_TITLE;
    @Key("gui.trade.exp-reward")
    public static SingleMessage GUI_TRADE_EXP_REWARD;
    @Key("gui.trade.exp-reward-tooltip")
    public static SingleMessage GUI_TRADE_EXP_REWARD_TOOLTIP;
    @Key("gui.trade.ingredient-1")
    public static SingleMessage GUI_TRADE_INGREDIENT_1;
    @Key("gui.trade.ingredient-2")
    public static SingleMessage GUI_TRADE_INGREDIENT_2;
    @Key("gui.trade-list.cost")
    public static SingleMessage GUI_TRADE_LIST_COST;
    @Key("gui.trade-list.new-trade.name")
    public static SingleMessage GUI_TRADE_LIST_NEW_TRADE;
    @Key("gui.trade-list.title")
    public static SingleMessage GUI_TRADE_LIST_TITLE;
    @Key("gui.trade.max-uses")
    public static SingleMessage GUI_TRADE_MAX_USES;
    @Key("gui.trade.max-uses-tooltip")
    public static SingleMessage GUI_TRADE_MAX_USES_TOOLTIP;
    @Key("gui.trade.no-exp-reward")
    public static SingleMessage GUI_TRADE_NO_EXP_REWARD;
    @Key("gui.trade.options")
    public static SingleMessage GUI_TRADE_OPTIONS;
    @Key("gui.trade.optional-lore")
    public static MultiLineMessage GUI_TRADE_OPTIONAL_LORE;
    @Key("gui.trade.required-lore")
    public static MultiLineMessage GUI_TRADE_REQUIRED_LORE;
    @Key("gui.trade.result")
    public static SingleMessage GUI_TRADE_RESULT;
    @Key("gui.trade.restore")
    public static SingleMessage GUI_TRADE_RESTORE;
    @Key("gui.trade.save.name")
    public static SingleMessage GUI_TRADE_SAVE;
    @Key("gui.trade.save-requirement")
    public static SingleMessage GUI_TRADE_SAVE_REQUIREMENT;
    @Key("gui.trade.trade-name")
    public static SingleMessage GUI_TRADE_TRADE_NAME;
    @Key("gui.trade.trade-name-tooltip")
    public static SingleMessage GUI_TRADE_TRADE_NAME_TOOLTIP;
    @Key("gui.create-config-prompt")
    public static SingleMessage MESSAGE_CREATE_CONFIG_PROMPT;
    @Key("gui.config-deleted")
    public static SingleMessage MESSAGE_CONFIG_DELETED;
    @Key("gui.create-config-failed")
    public static SingleMessage MESSAGE_CREATE_CONFIG_FAILED;
    @Key("gui.delete-config-failed")
    public static SingleMessage MESSAGE_DELETE_CONFIG_FAILED;
    @Key("gui.create-unique")
    public static SingleMessage MESSAGE_CREATE_UNIQUE;
    @Key("gui.delete-prompt")
    public static SingleMessage MESSAGE_DELETE_PROMPT;
    @Key("gui.edit-cancelled")
    public static SingleMessage MESSAGE_EDIT_CANCELLED;
    @Key("gui.edit-saved")
    public static SingleMessage MESSAGE_EDIT_SAVED;
    @Key("gui.edit-unchanged")
    public static SingleMessage MESSAGE_EDIT_UNCHANGED;
    @Key("gui.empty-input")
    public static SingleMessage MESSAGE_EMPTY_INPUT;
    @Key("gui.enter-number")
    public static SingleMessage MESSAGE_ENTER_NUMBER;
    @Key("gui.enter-number-or-range")
    public static SingleMessage MESSAGE_ENTER_NUMBER_OR_RANGE;
    @Key("gui.no-dots")
    public static SingleMessage MESSAGE_NO_DOTS;
    @Key("gui.no-slashes")
    public static SingleMessage MESSAGE_NO_SLASHES;
    @Key("gui.no-spaces")
    public static SingleMessage MESSAGE_NO_SPACES;
    @Key("gui.number-gte-0")
    public static SingleMessage MESSAGE_NUMBER_GTE_0;
    @Key("gui.number-gte-n1")
    public static SingleMessage MESSAGE_NUMBER_GTE_N1;
    @Key("gui.number-gt-0")
    public static SingleMessage MESSAGE_NUMBER_GT_0;

    private Messages() {
    }

    public static Message get(final String key) {
        return Objects.requireNonNull(MESSAGES.get(key), () -> "Message with key '" + key + "' was not present!");
    }

    public static void load(final Path file, final Logger logger) {
        MESSAGES.clear();
        final YamlConfiguration config = YamlConfiguration.loadConfiguration(file.toFile());
        for (final Field field : Messages.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            final Key key = field.getAnnotation(Key.class);
            if (key == null) {
                continue;
            }
            try {
                if (field.getType() == SingleMessage.class) {
                    handleSingleMessage(config, field, key, logger);
                } else if (field.getType() == MultiLineMessage.class) {
                    handleMultiLineMessage(config, field, key, logger);
                } else {
                    continue;
                }
                final Message message = (Message) field.get(null);
                MESSAGES.put(key.value(), message);
            } catch (final ReflectiveOperationException ex) {
                throw new RuntimeException(ex);
            }
        }
        try {
            config.save(file.toFile());
        } catch (final IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    private static void handleSingleMessage(
        final YamlConfiguration config,
        final Field field,
        final Key key,
        final Logger logger
    ) throws IllegalAccessException {
        final String value = config.getString(key.value());
        if (value != null) {
            field.set(null, Message.create(value));
            return;
        }
        field.set(null, Message.create("<red>Message missing"));
        logger.warn("No message found for key '{}'", key.value());
    }

    private static void handleMultiLineMessage(
        final YamlConfiguration config,
        final Field field,
        final Key key,
        final Logger logger
    ) throws IllegalAccessException {
        final List<String> value = config.getStringList(key.value());
        if (!value.isEmpty()) {
            field.set(null, Message.multiLine(value));
            return;
        }
        field.set(null, Message.multiLine(List.of("<red>Message missing")));
        logger.warn("No message found for key '{}'", key.value());
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    private @interface Key {
        String value();
    }

    public interface Message extends ComponentLike {
        static MultiLineMessage multiLine(final List<String> messages) {
            return new MultiLineMessage(messages);
        }

        static SingleMessage create(final String message) {
            return new SingleMessage(message);
        }

        default Description asDescription() {
            return RichDescription.of(this.asComponent());
        }
    }

    public static final class SingleMessage implements Message {
        private final String message;
        private final Supplier<Component> asComponent;

        private SingleMessage(final String message) {
            this.message = message;
            this.asComponent = Suppliers.memoize(
                () -> miniMessage().deserialize(message)
            );
        }

        @Override
        public Component asComponent() {
            return this.asComponent.get();
        }

        public Component withPlaceholders(final TagResolver... placeholders) {
            return miniMessage().deserialize(this.message, placeholders);
        }

        public Component withName(final String name) {
            return this.withPlaceholders(Components.placeholder("name", name));
        }

        public String message() {
            return this.message;
        }
    }

    public static final class MultiLineMessage implements Message {
        private final List<String> messages;
        private final Supplier<List<Component>> asComponents;

        private MultiLineMessage(final List<String> messages) {
            this.messages = messages;
            this.asComponents = Suppliers.memoize(
                () -> this.messages.stream()
                    .map(miniMessage()::deserialize)
                    .toList()
            );
        }

        @Override
        public Component asComponent() {
            return Component.join(JoinConfiguration.newlines(), this.asComponents.get());
        }

        public List<Component> asComponents() {
            return this.asComponents.get();
        }

        public List<Component> withPlaceholders(final TagResolver... placeholders) {
            return this.messages.stream().map(message -> miniMessage().deserialize(message, placeholders)).toList();
        }

        public List<String> messages() {
            return this.messages;
        }
    }
}
