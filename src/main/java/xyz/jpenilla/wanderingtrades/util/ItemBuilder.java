package xyz.jpenilla.wanderingtrades.util;

import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemEnchantments;
import io.papermc.paper.datacomponent.item.ItemLore;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

import static net.kyori.adventure.text.minimessage.MiniMessage.miniMessage;

/**
 * Immutable builder for {@link ItemStack}.
 */
@NullMarked
@SuppressWarnings("UnstableApiUsage")
public class ItemBuilder {
    private final ItemStack stack;

    public static ItemBuilder create(final Material material) {
        return new ItemBuilder(ItemStack.of(material));
    }

    public static ItemBuilder create(final ItemStack stack) {
        return new ItemBuilder(stack.clone());
    }

    protected ItemBuilder(final ItemStack stack) {
        this.stack = stack;
    }

    public final MiniMessageContext miniMessageContext() {
        return new MiniMessageContext();
    }

    /**
     * Edits a copy of the item.
     */
    private ItemBuilder edit(final Consumer<ItemStack> consumer) {
        final ItemStack stack = this.stack.clone();
        consumer.accept(stack);
        return this.copy(stack);
    }

    protected ItemBuilder copy(final ItemStack stack) {
        return new ItemBuilder(stack);
    }

    public final ItemBuilder stackSize(final int amount) {
        return this.edit(stack -> stack.setAmount(amount));
    }

    public final ItemBuilder customName(final ComponentLike displayName) {
        return this.edit(stack -> stack.setData(DataComponentTypes.CUSTOM_NAME, Components.disableItalics(displayName.asComponent())));
    }

    public final ItemBuilder addLore(final ComponentLike... lore) {
        final ItemLore existing = this.stack.getData(DataComponentTypes.LORE);
        final List<Component> lines = new ArrayList<>(existing == null ? List.of() : existing.lines());
        lines.addAll(lines(Arrays.asList(lore)));
        return this.edit(stack -> stack.setData(DataComponentTypes.LORE, ItemLore.lore(lines)));
    }

    public final ItemBuilder lore(final ComponentLike... lore) {
        return this.lore(Arrays.asList(lore));
    }

    public final ItemBuilder lore(final List<? extends ComponentLike> lore) {
        return this.edit(stack -> stack.setData(DataComponentTypes.LORE, ItemLore.lore(lines(lore))));
    }

    private static List<Component> lines(final List<? extends ComponentLike> lore) {
        return lore.stream()
            .map(ComponentLike::asComponent)
            .map(Components::disableItalics)
            .toList();
    }

    public final ItemBuilder addEnchant(final Enchantment enchantment, final int level) {
        return this.addEnchant(DataComponentTypes.ENCHANTMENTS, enchantment, level);
    }

    /**
     * Adds an enchantment stored in an enchanted book, which it can apply, rather than one on the item itself.
     */
    public final ItemBuilder addStoredEnchant(final Enchantment enchantment, final int level) {
        return this.addEnchant(DataComponentTypes.STORED_ENCHANTMENTS, enchantment, level);
    }

    private ItemBuilder addEnchant(
        final DataComponentType.Valued<ItemEnchantments> type,
        final Enchantment enchantment,
        final int level
    ) {
        final ItemEnchantments existing = this.stack.getData(type);
        final Map<Enchantment, Integer> enchants = new HashMap<>(existing == null ? Map.of() : existing.enchantments());
        enchants.put(enchantment, level);
        return this.edit(stack -> stack.setData(type, ItemEnchantments.itemEnchantments(enchants)));
    }

    public final ItemBuilder clearEnchants() {
        return this.edit(stack -> stack.unsetData(DataComponentTypes.ENCHANTMENTS));
    }

    public final ItemStack build() {
        return this.stack.clone();
    }

    public final class MiniMessageContext {
        private MiniMessageContext() {
        }

        public ItemBuilder exit() {
            return ItemBuilder.this;
        }

        public ItemStack exitAndBuild() {
            return this.exit().build();
        }

        public MiniMessageContext customName(final String customName, final TagResolver... resolvers) {
            return ItemBuilder.this.customName(miniMessage().deserialize(customName, resolvers)).miniMessageContext();
        }

        public MiniMessageContext lore(final List<String> lore) {
            return ItemBuilder.this.lore(lore.stream().map(miniMessage()::deserialize).toList()).miniMessageContext();
        }
    }
}
