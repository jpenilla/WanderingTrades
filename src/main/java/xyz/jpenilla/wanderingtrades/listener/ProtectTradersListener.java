package xyz.jpenilla.wanderingtrades.listener;

import org.bukkit.Material;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.util.NamespacedKeys;
import xyz.jpenilla.wanderingtrades.util.Permissions;

@NullMarked
public final class ProtectTradersListener implements Listener {
    @EventHandler
    public void onDamageByEntity(final EntityDamageByEntityEvent event) {
        final Entity entity = event.getEntity();
        if (entity instanceof AbstractVillager) {
            if (entity.getPersistentDataContainer().has(NamespacedKeys.PROTECT, PersistentDataType.STRING)) {
                if (!event.getDamager().hasPermission(Permissions.DAMAGE_PROTECTED)) {
                    event.setCancelled(true);
                }
            }
        }
    }

    /**
     * Stops name tags renaming protected traders and traders with a trade config.
     */
    @EventHandler
    public void onInteract(final PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof AbstractVillager villager)) {
            return;
        }
        if (event.getPlayer().getInventory().getItem(event.getHand()).getType() == Material.NAME_TAG) {
            final PersistentDataContainer persistentDataContainer = villager.getPersistentDataContainer();
            if (persistentDataContainer.has(NamespacedKeys.CONFIG_NAME, PersistentDataType.STRING)
                || persistentDataContainer.has(NamespacedKeys.PROTECT, PersistentDataType.STRING)) {
                event.setCancelled(true);
            }
        }
    }
}
