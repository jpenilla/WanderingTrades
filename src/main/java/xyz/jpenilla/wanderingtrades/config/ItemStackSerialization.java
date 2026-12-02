package xyz.jpenilla.wanderingtrades.config;

import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.util.HeadBuilder;
import xyz.jpenilla.wanderingtrades.util.ItemBuilder;

@NullMarked
@SuppressWarnings("UnstableApiUsage")
public final class ItemStackSerialization {
    /** The highest level the game allows. */
    private static final int MAX_ENCHANT_LEVEL = 255;
    private static final List<String> COMMENT = List.of(
        "The following value was serialized from an in-game item and is not meant to be human-readable or editable. As long as it is present other options for this item will be ignored."
    );

    private ItemStackSerialization() {
    }

    public static void writeOrRemove(final FileConfiguration config, final String path, final @Nullable ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().isAir()) {
            config.set(path, null);
            return;
        }
        // We don't null out an already existing section
        // Meaning if the item was originally added via config, and is later saved in serialized form, both will be in the config
        // but only the serialized form will be used. This avoids accidental data loss at the cost of config clutter which could confuse
        // some users...

        final String bytesPath = path + ".itemStackAsBytes";
        config.set(bytesPath, itemStack.serializeAsBytes());
        config.setComments(bytesPath, COMMENT);
        // Replaces the old Bukkit serialized form
        config.set(path + ".itemStack", null);
    }

    /**
     * Reads an item, or null if there's none at the key.
     *
     * @throws IllegalStateException if the item has an invalid material, head, or enchantment
     */
    public static @Nullable ItemStack read(final FileConfiguration config, final String key) {
        final byte[] stack = (byte[]) config.get(key + ".itemStackAsBytes");
        if (stack != null) {
            return ItemStack.deserializeBytes(stack);
        }

        final ConfigurationSection configSection = config.getConfigurationSection(key + ".itemStack");
        if (configSection != null) {
            return ItemStack.deserialize(configSection.getValues(true));
        }

        final String materialString = config.getString(key + ".material", null);
        if (materialString == null) {
            // Assume no item (ie ingredient 2)
            return null;
        }

        ItemBuilder itemBuilder;
        if (materialString.startsWith("head-")) {
            itemBuilder = head(materialString.substring(5), key);
        } else {
            final Material material = Material.getMaterial(materialString.toUpperCase());
            if (material == null) {
                throw new IllegalStateException("Invalid material '" + materialString + "' for item at '" + key + "'");
            }
            itemBuilder = ItemBuilder.create(material);
        }

        final String customName = config.getString(key + ".customname");
        if (customName != null && !customName.equals("NONE") && !customName.isEmpty()) {
            itemBuilder = itemBuilder.miniMessageContext().customName(customName).exit();
        }

        final List<String> lore = config.getStringList(key + ".lore");
        if (lore.size() != 0) {
            itemBuilder = itemBuilder.miniMessageContext().lore(lore).exit();
        }

        final int amount = config.getInt(key + ".amount", 1);
        itemBuilder = itemBuilder.stackSize(amount);

        itemBuilder = applyEnchants(itemBuilder, config.getStringList(key + ".enchantments"), key);

        return itemBuilder.build();
    }

    /**
     * A head from a player's id or name, which shows their current skin, or from textures.
     */
    private static HeadBuilder head(final String head, final String key) {
        try {
            if (head.startsWith("uuid:")) {
                return new HeadBuilder(ResolvableProfile.resolvableProfile().uuid(UUID.fromString(head.substring(5))).build());
            } else if (head.startsWith("name:")) {
                return new HeadBuilder(ResolvableProfile.resolvableProfile().name(head.substring(5)).build());
            }
        } catch (final IllegalArgumentException ex) {
            throw new IllegalStateException("Invalid head '" + head + "' for item at '" + key + "'", ex);
        }
        return new HeadBuilder(head);
    }

    private static ItemBuilder applyEnchants(
        ItemBuilder itemBuilder,
        final List<String> enchantStrings,
        final String itemKey
    ) {
        final Material material = itemBuilder.build().getType();
        for (final String enchantString : enchantStrings) {
            final EnchantWithLevel enchantment = readEnchantString(enchantString);

            if (enchantment == null) {
                throw new IllegalStateException("Invalid enchantment '" + enchantString + "' for item at '" + itemKey + "'");
            }
            if (enchantment.level < 1 || enchantment.level > MAX_ENCHANT_LEVEL) {
                throw new IllegalStateException("Enchantment '" + enchantString + "' for item at '" + itemKey + "' has a level outside 1 to " + MAX_ENCHANT_LEVEL);
            }

            if (material == Material.ENCHANTED_BOOK) {
                itemBuilder = itemBuilder.addStoredEnchant(enchantment.enchantment, enchantment.level);
            } else {
                itemBuilder = itemBuilder.addEnchant(enchantment.enchantment, enchantment.level);
            }
        }
        return itemBuilder;
    }

    private record EnchantWithLevel(Enchantment enchantment, int level) {
    }

    private static @Nullable EnchantWithLevel readEnchantString(final String enchantString) {
        if (enchantString.contains(":")) {
            final String[] args = enchantString.toLowerCase(Locale.ENGLISH).split(":");
            final NamespacedKey key;
            final int level;
            try {
                level = args.length == 3 ? Integer.parseInt(args[2]) : args.length == 2 ? Integer.parseInt(args[1]) : 1;
            } catch (final NumberFormatException ex) {
                return null;
            }
            if (args.length == 1) {
                key = NamespacedKey.minecraft(args[0]);
            } else if (args.length == 2) {
                key = NamespacedKey.minecraft(args[0]);
            } else if (args.length == 3) {
                key = new NamespacedKey(args[0], args[1]);
            } else {
                return null;
            }
            final Enchantment enchantment = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).get(key);
            return enchantment == null ? null : new EnchantWithLevel(enchantment, level);
        }
        return null;
    }
}
