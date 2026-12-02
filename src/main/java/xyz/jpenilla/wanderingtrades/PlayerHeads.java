package xyz.jpenilla.wanderingtrades;

import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.config.PlayerHeadConfig;
import xyz.jpenilla.wanderingtrades.integration.VaultHook;
import xyz.jpenilla.wanderingtrades.util.HeadBuilder;
import xyz.jpenilla.wanderingtrades.util.Permissions;

@NullMarked
public final class PlayerHeads {
    private static final Pattern VALID_NAME = Pattern.compile("^[!-~]{0,16}$");

    private final WanderingTrades plugin;
    private final Map<UUID, MerchantRecipe> recipes = new ConcurrentHashMap<>();
    private final Map<UUID, Long> offlineLastSeen = new ConcurrentHashMap<>();
    private @Nullable ScheduledTask cleanupTask;
    /** Counts loads, so that permission checks finishing after a reload are ignored. */
    private int generation;

    /**
     * Starts empty. The heads are loaded by {@link #resetAndInitialize()}, which the plugin calls once the server has started, and on reloads.
     */
    public PlayerHeads(final WanderingTrades plugin) {
        this.plugin = plugin;
    }

    private void scheduleCleanup() {
        if (this.cleanupTask != null) {
            this.cleanupTask.cancel();
        }
        this.cleanupTask = this.plugin.getServer().getGlobalRegionScheduler().runAtFixedRate(
            this.plugin,
            _ -> this.removeExpired(),
            20L * 60L * 10L,
            20L * 60L * 10L
        );
    }

    public List<MerchantRecipe> randomlySelectPlayerHeads() {
        final Map<UUID, MerchantRecipe> recipes = Map.copyOf(this.recipes);
        final List<UUID> uuids = new ArrayList<>(recipes.keySet());
        final int amount = this.plugin.configManager().playerHeadConfig().getRandAmount();
        Collections.shuffle(uuids);
        final List<MerchantRecipe> selectedRecipes = new ArrayList<>();
        for (final UUID uuid : uuids.subList(0, Math.min(amount, uuids.size()))) {
            selectedRecipes.add(recipes.get(uuid));
        }
        return selectedRecipes;
    }

    public void handleLogin(final Player player) {
        if (!this.plugin.configManager().playerHeadConfig().playerHeadsFromServer()) {
            return;
        }

        this.offlineLastSeen.remove(player.getUniqueId());
        this.addHead(player);
    }

    public void handleLogout(final Player player) {
        if (!this.plugin.configManager().playerHeadConfig().playerHeadsFromServer()) {
            return;
        }

        this.offlineLastSeen.put(player.getUniqueId(), System.currentTimeMillis());

        if (this.plugin.configManager().playerHeadConfig().permissionWhitelist()) {
            if (!player.hasPermission(Permissions.HEAD_AVAILABLE)) {
                this.recipes.remove(player.getUniqueId());
                this.offlineLastSeen.remove(player.getUniqueId());
            }
        }
    }

    /**
     * Only on the global thread, which permission checks also report back on.
     */
    public void resetAndInitialize() {
        this.load();
        this.scheduleCleanup();
    }

    private MerchantRecipe getHeadRecipe(final OfflinePlayer player, final String name) {
        final PlayerHeadConfig playerHeadConfig = this.plugin.configManager().playerHeadConfig();
        final ItemStack head = playerHeadConfig.head(new HeadBuilder(this.profile(player, name)), name);

        final MerchantRecipe recipe = new MerchantRecipe(
            head,
            0,
            playerHeadConfig.maxUses(),
            playerHeadConfig.experienceReward()
        );
        recipe.addIngredient(playerHeadConfig.ingredientOne());
        if (playerHeadConfig.ingredientTwo() != null) {
            recipe.addIngredient(playerHeadConfig.ingredientTwo());
        }
        return recipe;
    }

    /**
     * A profile which the client resolves, so the head shows the player's current skin and the server never fetches it.
     * It's by id where ids are Mojang's, so it survives name changes, and otherwise by name, the only thing the client
     * can look up there.
     */
    private ResolvableProfile profile(final OfflinePlayer player, final String name) {
        final ResolvableProfile.Builder profile = ResolvableProfile.resolvableProfile();
        return (this.mojangIds() ? profile.uuid(player.getUniqueId()) : profile.name(name)).build();
    }

    private boolean mojangIds() {
        return this.plugin.getServer().getOnlineMode() || this.plugin.getServer().getServerConfig().isProxyOnlineMode();
    }

    private void load() {
        this.generation++;
        this.recipes.clear();
        this.offlineLastSeen.clear();
        if (!this.plugin.configManager().playerHeadConfig().playerHeadsFromServer()) {
            return;
        }
        if (this.plugin.configManager().playerHeadConfig().permissionWhitelist()) {
            if (this.plugin.vaultHook() == null) {
                this.plugin.getSLF4JLogger().warn(
                    "permissionWhitelist is on, but without Vault and a permission plugin, offline players' permissions can't be checked. Only players who have been online since the last restart or reload can have their heads offered."
                );
            }
        }
        for (final Player onlinePlayer : this.plugin.getServer().getOnlinePlayers()) {
            this.load(onlinePlayer);
        }
        for (final OfflinePlayer offlinePlayer : Bukkit.getOfflinePlayers()) {
            if (this.recipes.containsKey(offlinePlayer.getUniqueId())) {
                continue;
            }
            this.load(offlinePlayer);
        }
    }

    private void removeExpired() {
        if (this.plugin.configManager().playerHeadConfig().days() == -1) {
            return;
        }
        for (final UUID uuid : this.offlineLastSeen.keySet()) {
            // Atomic with the removal on login, so a head added on login isn't removed
            this.offlineLastSeen.computeIfPresent(uuid, (_, lastSeen) -> {
                if (this.playedRecentlyEnough(lastSeen)) {
                    return lastSeen;
                }
                this.recipes.remove(uuid);
                return null;
            });
        }
    }

    private void load(final OfflinePlayer player) {
        final String username = player.getName();
        if (username == null || username.isBlank()) {
            return;
        }

        if (player instanceof Player onlinePlayer && onlinePlayer.isConnected()) {
            this.addHead(onlinePlayer);
        } else {
            this.addHead(player, username);
        }
    }

    private void addHead(final OfflinePlayer offlinePlayer, final String username) {
        if (this.isExcluded(offlinePlayer, username)) {
            return;
        }
        final long lastSeen = offlinePlayer.getLastSeen();
        if (!this.playedRecentlyEnough(lastSeen)) {
            return;
        }
        if (!this.plugin.configManager().playerHeadConfig().permissionWhitelist()) {
            this.recipes.put(offlinePlayer.getUniqueId(), this.getHeadRecipe(offlinePlayer, username));
            this.offlineLastSeen.put(offlinePlayer.getUniqueId(), lastSeen);
            return;
        }
        final VaultHook vault = this.plugin.vaultHook();
        // Left out if the permission can't be checked
        if (vault == null) {
            return;
        }
        final int generation = this.generation;
        vault.checkAsync(this.plugin, offlinePlayer, Permissions.HEAD_AVAILABLE, hasPermission -> {
            if (!hasPermission || generation != this.generation) {
                return;
            }
            // Atomic with the removal on login, which comes after the player is online, so a player who logged in
            // since isn't treated as offline
            this.offlineLastSeen.compute(offlinePlayer.getUniqueId(), (uuid, existing) -> {
                if (this.plugin.getServer().getPlayer(uuid) != null) {
                    return existing;
                }
                this.recipes.put(uuid, this.getHeadRecipe(offlinePlayer, username));
                return lastSeen;
            });
        });
    }

    private void addHead(final Player player) {
        if (this.isExcluded(player, player.getName())) {
            return;
        }
        if (this.plugin.configManager().playerHeadConfig().permissionWhitelist()) {
            if (player.hasPermission(Permissions.HEAD_AVAILABLE)) {
                this.recipes.put(player.getUniqueId(), this.getHeadRecipe(player, player.getName()));
            }
        } else {
            this.recipes.put(player.getUniqueId(), this.getHeadRecipe(player, player.getName()));
        }
    }

    private boolean isExcluded(final OfflinePlayer player, final String username) {
        // Floodgate's ids for Bedrock players, whose skins can't be looked up, are their Xbox ids in the low bits
        if (player.getUniqueId().getMostSignificantBits() == 0) {
            return true;
        }
        // Profiles by name only take valid Minecraft names
        if (!this.mojangIds() && !VALID_NAME.matcher(username).matches()) {
            return true;
        }
        return this.plugin.configManager().playerHeadConfig().usernameBlacklist().stream().anyMatch(username::equalsIgnoreCase);
    }

    private boolean playedRecentlyEnough(final long lastPlayed) {
        final PlayerHeadConfig playerHeadConfig = this.plugin.configManager().playerHeadConfig();
        if (playerHeadConfig.days() == -1) {
            return true;
        }
        return lastPlayed > System.currentTimeMillis() - TimeUnit.DAYS.toMillis(playerHeadConfig.days());
    }
}
