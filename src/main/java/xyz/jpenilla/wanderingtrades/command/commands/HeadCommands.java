package xyz.jpenilla.wanderingtrades.command.commands;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.persistence.PersistentDataContainerView;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.minecraft.extras.RichDescription;
import org.incendo.cloud.paper.util.sender.PlayerSource;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.command.BaseCommand;
import xyz.jpenilla.wanderingtrades.command.Commands;
import xyz.jpenilla.wanderingtrades.lang.Messages;
import xyz.jpenilla.wanderingtrades.util.Components;
import xyz.jpenilla.wanderingtrades.util.NamespacedKeys;
import xyz.jpenilla.wanderingtrades.util.Permissions;

/**
 * Freezes a player head on its owner's current skin, and unfreezes it so it follows their skin again. Heads with a
 * dynamic profile show whatever skin the owner has now, as the client looks it up.
 */
@SuppressWarnings("UnstableApiUsage")
@NullMarked
public final class HeadCommands extends BaseCommand {
    private static final String BY_ID = "id:";
    private static final String BY_NAME = "name:";

    public HeadCommands(final WanderingTrades plugin, final Commands commands) {
        super(plugin, commands);
    }

    @Override
    public void register() {
        final Command<PlayerSource> freeze = this.commandManager.commandBuilder("wt")
            .commandDescription(RichDescription.of(Messages.COMMAND_FREEZE_HEAD_DESCRIPTION))
            .literal("freezehead")
            .permission(Permissions.FREEZE_HEAD)
            .senderType(PlayerSource.class)
            .handler(this::freeze)
            .build();
        final Command<PlayerSource> unfreeze = this.commandManager.commandBuilder("wt")
            .commandDescription(RichDescription.of(Messages.COMMAND_UNFREEZE_HEAD_DESCRIPTION))
            .literal("unfreezehead")
            .permission(Permissions.UNFREEZE_HEAD)
            .senderType(PlayerSource.class)
            .handler(this::unfreeze)
            .build();
        this.commands.register(List.of(freeze, unfreeze));
    }

    private void freeze(final CommandContext<PlayerSource> context) {
        final Player player = context.sender().source();
        final ItemStack head = heldHead(player);
        if (head == null) {
            send(player, Messages.COMMAND_HOLD_HEAD);
            return;
        }
        final ResolvableProfile dynamic = head.getData(DataComponentTypes.PROFILE);
        if (dynamic == null || !dynamic.dynamic()) {
            send(player, Messages.COMMAND_FREEZE_HEAD_NOT_DYNAMIC);
            return;
        }
        // Looking up the skin happens off the main thread
        dynamic.resolve().whenComplete((resolved, failure) -> player.getScheduler().run(
            this.plugin,
            _ -> this.finishFreeze(player, dynamic, failure == null ? resolved : null),
            null
        ));
    }

    private void finishFreeze(final Player player, final ResolvableProfile dynamic, final @Nullable PlayerProfile resolved) {
        final ProfileProperty textures = resolved == null ? null : resolved.getProperties().stream()
            .filter(property -> property.getName().equals("textures"))
            .findFirst()
            .orElse(null);
        if (textures == null) {
            send(player, Messages.COMMAND_FREEZE_HEAD_FAILED);
            return;
        }
        // The player could have changed what they hold while the skin was looked up
        final ItemStack head = heldHead(player);
        if (head == null || !dynamic.equals(head.getData(DataComponentTypes.PROFILE))) {
            send(player, Messages.COMMAND_FREEZE_HEAD_MOVED);
            return;
        }

        final String date = LocalDate.now().toString();
        head.setData(DataComponentTypes.PROFILE, ResolvableProfile.resolvableProfile()
            .uuid(resolved.getId())
            .name(resolved.getName())
            // Without the signature, which only matters for the player's own skin
            .addProperty(new ProfileProperty("textures", textures.getValue()))
            .build());
        final List<Component> lore = new ArrayList<>(lore(head));
        lore.add(frozenLine(date));
        head.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
        head.editPersistentDataContainer(data -> {
            data.set(NamespacedKeys.FROZEN_HEAD_PROFILE, PersistentDataType.STRING, dynamic.uuid() != null
                ? BY_ID + dynamic.uuid()
                : BY_NAME + dynamic.name());
            data.set(NamespacedKeys.FROZEN_HEAD_DATE, PersistentDataType.STRING, date);
        });
        player.getInventory().setItemInMainHand(head);
        send(player, Messages.COMMAND_FREEZE_HEAD_FROZEN);
    }

    private void unfreeze(final CommandContext<PlayerSource> context) {
        final Player player = context.sender().source();
        final ItemStack head = heldHead(player);
        if (head == null) {
            send(player, Messages.COMMAND_HOLD_HEAD);
            return;
        }
        final PersistentDataContainerView data = head.getPersistentDataContainer();
        final String profile = data.get(NamespacedKeys.FROZEN_HEAD_PROFILE, PersistentDataType.STRING);
        final String date = data.get(NamespacedKeys.FROZEN_HEAD_DATE, PersistentDataType.STRING);
        if (profile == null || date == null) {
            send(player, Messages.COMMAND_UNFREEZE_HEAD_NOT_FROZEN);
            return;
        }

        final ResolvableProfile.Builder dynamic = ResolvableProfile.resolvableProfile();
        head.setData(DataComponentTypes.PROFILE, (profile.startsWith(BY_ID)
            ? dynamic.uuid(UUID.fromString(profile.substring(BY_ID.length())))
            : dynamic.name(profile.substring(BY_NAME.length()))).build());
        // The last line which is still the one freezing added, unless it was edited since
        final List<Component> lore = new ArrayList<>(lore(head));
        final int line = lore.lastIndexOf(frozenLine(date));
        if (line != -1) {
            lore.remove(line);
            if (lore.isEmpty()) {
                head.unsetData(DataComponentTypes.LORE);
            } else {
                head.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
            }
        }
        head.editPersistentDataContainer(container -> {
            container.remove(NamespacedKeys.FROZEN_HEAD_PROFILE);
            container.remove(NamespacedKeys.FROZEN_HEAD_DATE);
        });
        player.getInventory().setItemInMainHand(head);
        send(player, Messages.COMMAND_UNFREEZE_HEAD_UNFROZEN);
    }

    /**
     * The lore line on a frozen head. It needs no translation, being just the date the skin is from.
     */
    private static Component frozenLine(final String date) {
        return Component.text("❄ " + date, NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false);
    }

    private static List<Component> lore(final ItemStack head) {
        final ItemLore lore = head.getData(DataComponentTypes.LORE);
        return lore == null ? List.of() : lore.lines();
    }

    private static @Nullable ItemStack heldHead(final Player player) {
        final ItemStack held = player.getInventory().getItemInMainHand();
        return held.getType() == Material.PLAYER_HEAD ? held.clone() : null;
    }

    private static void send(final Player player, final ComponentLike message) {
        player.sendMessage(Components.prefixed(message));
    }
}
