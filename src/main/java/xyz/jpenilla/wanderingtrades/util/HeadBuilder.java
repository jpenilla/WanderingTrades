package xyz.jpenilla.wanderingtrades.util;

import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

/**
 * Builds player heads. A head with only a player's id or name is dynamic: the client looks up that player's current
 * skin. A head with textures always shows those.
 */
@NullMarked
@SuppressWarnings("UnstableApiUsage")
public final class HeadBuilder extends ItemBuilder {
    private HeadBuilder(final ItemStack stack) {
        super(stack);
    }

    public HeadBuilder(final ResolvableProfile profile) {
        this(withProfile(profile));
    }

    /**
     * A head showing the skin with the given textures.
     */
    public HeadBuilder(final String base64) {
        this(ResolvableProfile.resolvableProfile()
            .uuid(new UUID(base64.hashCode(), base64.hashCode()))
            .addProperty(new ProfileProperty("textures", base64))
            .build());
    }

    private static ItemStack withProfile(final ResolvableProfile profile) {
        final ItemStack stack = ItemStack.of(Material.PLAYER_HEAD);
        stack.setData(DataComponentTypes.PROFILE, profile);
        return stack;
    }

    @Override
    protected HeadBuilder copy(final ItemStack stack) {
        return new HeadBuilder(stack);
    }
}
