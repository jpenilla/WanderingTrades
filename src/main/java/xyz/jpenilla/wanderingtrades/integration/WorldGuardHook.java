package xyz.jpenilla.wanderingtrades.integration;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import org.bukkit.Location;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;

@NullMarked
public final class WorldGuardHook {
    public static final String WORLD_GUARD_PLUGIN_NAME = "WorldGuard";
    public static final String WORLD_EDIT_PLUGIN_NAME = "WorldEdit";

    private final WanderingTrades plugin;

    public WorldGuardHook(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    public WorldGuard getWG() {
        return WorldGuard.getInstance();
    }

    public ApplicableRegionSet getRegions(final Location loc) {
        final RegionContainer container = this.getWG().getPlatform().getRegionContainer();
        return container.createQuery().getApplicableRegions(BukkitAdapter.adapt(loc));
    }

    public boolean passesWhiteBlackList(Location loc) {
        final boolean inListedRegion = this.getRegions(loc).getRegions().stream()
            .anyMatch(region -> this.plugin.config().wgRegionList().stream().anyMatch(region.getId()::equalsIgnoreCase));
        return this.plugin.config().wgWhitelist() == inListedRegion;
    }
}
