package xyz.jpenilla.wanderingtrades.config;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.util.List;
import java.util.Locale;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import xyz.jpenilla.wanderingtrades.util.HeadBuilder;
import xyz.jpenilla.wanderingtrades.util.ItemBuilder;

@NullMarked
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

    public static @Nullable ItemStack read(final FileConfiguration config, final String key, final Logger logger) {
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
            itemBuilder = new HeadBuilder(materialString.substring(5));
        } else {
            final Material material = Material.getMaterial(materialString.toUpperCase());
            if (material != null) {
                itemBuilder = ItemBuilder.create(material);
            } else {
                itemBuilder = ItemBuilder.create(Material.STONE);
                logger.warn("Invalid material '{}' for item at '{}' (will use STONE)", materialString, key);
            }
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

        itemBuilder = applyEnchants(
            itemBuilder,
            config.getStringList(key + ".enchantments"),
            key,
            logger
        );

        return itemBuilder.build();
    }

    private static ItemBuilder applyEnchants(
        ItemBuilder itemBuilder,
        final List<String> enchantStrings,
        final String itemKey,
        final Logger logger
    ) {
        final Material material = itemBuilder.build().getType();
        for (final String enchantString : enchantStrings) {
            final EnchantWithLevel enchantment = readEnchantString(enchantString);

            if (enchantment == null) {
                logger.warn("'{}' is not a valid enchantment! (item at '{}')", enchantString, itemKey);
                continue;
            }
            if (enchantment.level < 1 || enchantment.level > MAX_ENCHANT_LEVEL) {
                logger.warn("'{}' has a level outside 1 to {}, skipping it (item at '{}')", enchantString, MAX_ENCHANT_LEVEL, itemKey);
                continue;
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
