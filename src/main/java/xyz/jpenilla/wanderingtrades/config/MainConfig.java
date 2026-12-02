package xyz.jpenilla.wanderingtrades.config;

import java.util.List;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;

@NullMarked
public final class MainConfig extends DefaultedPluginConfig {
    private boolean enabled;
    private boolean disableCommands;
    private boolean removeOriginalTrades;
    private boolean allowMultipleSets;
    private boolean refreshCommandTraders;
    private boolean preventNightInvisibility;
    private boolean wgWhitelist;
    private boolean traderWorldWhitelist;
    private boolean updateChecker;
    private List<String> wgRegionList;
    private List<String> traderWorldList;
    private int refreshCommandTradersMinutes;
    private TraderSpawnNotificationOptions traderSpawnNotificationOptions;

    private MainConfig(final WanderingTrades plugin) {
        super(plugin, "config.yml");
        final YamlConfiguration config = this.config;

        this.enabled = config.getBoolean(Fields.enabled);
        this.disableCommands = config.getBoolean(Fields.disableCommands);
        this.removeOriginalTrades = config.getBoolean(Fields.removeOriginalTrades);
        this.allowMultipleSets = config.getBoolean(Fields.allowMultipleSets);
        this.refreshCommandTraders = config.getBoolean(Fields.refreshCommandTraders);
        this.refreshCommandTradersMinutes = this.intAtLeast(Fields.refreshCommandTradersMinutes, 0);
        this.preventNightInvisibility = config.getBoolean(Fields.preventNightInvisibility);
        this.wgRegionList = this.namesWithoutSpaces(Fields.wgRegionList);
        this.wgWhitelist = config.getBoolean(Fields.wgWhitelist);
        this.traderWorldList = config.getStringList(Fields.traderWorldList);
        this.traderWorldWhitelist = config.getBoolean(Fields.traderWorldWhitelist);
        this.updateChecker = config.getBoolean(Fields.updateChecker);

        // Removed options
        config.set(Fields.language, null);
        config.set(Fields.updateLang, null);
        config.set(Fields.debug, null);

        final int oldTraderSpawnNotificationRadius = config.getInt(Fields.traderSpawnNotificationRadius);
        final List<String> oldTraderSpawnNotificationCommands = config.getStringList(Fields.traderSpawnNotificationCommands);
        if (oldTraderSpawnNotificationRadius != 0 || !oldTraderSpawnNotificationCommands.isEmpty()) {
            config.set(Fields.traderSpawnNotificationRadius, null);
            config.set(Fields.traderSpawnNotificationCommands, null);
            // -1 turned notifications off, and a radius of 0 or less notified nobody
            final boolean enabled = oldTraderSpawnNotificationRadius > 0;
            this.traderSpawnNotificationOptions = new TraderSpawnNotificationOptions(
                enabled,
                TraderSpawnNotificationOptions.Players.parse(String.valueOf(
                    enabled ? oldTraderSpawnNotificationRadius : 500
                )),
                List.of(),
                oldTraderSpawnNotificationCommands
            );
        } else {
            this.traderSpawnNotificationOptions = TraderSpawnNotificationOptions.createFrom(
                config.getConfigurationSection(Fields.traderSpawnNotifications));
        }
    }

    @Override
    protected void write() {
        this.set(Fields.enabled, this.enabled);
        this.set(Fields.disableCommands, this.disableCommands);
        this.set(Fields.removeOriginalTrades, this.removeOriginalTrades);
        this.set(Fields.allowMultipleSets, this.allowMultipleSets);
        this.set(Fields.refreshCommandTraders, this.refreshCommandTraders);
        this.set(Fields.refreshCommandTradersMinutes, this.refreshCommandTradersMinutes);
        this.set(Fields.preventNightInvisibility, this.preventNightInvisibility);
        this.set(Fields.wgRegionList, this.wgRegionList);
        this.set(Fields.wgWhitelist, this.wgWhitelist);
        this.set(Fields.traderWorldList, this.traderWorldList);
        this.set(Fields.traderWorldWhitelist, this.traderWorldWhitelist);
        this.set(Fields.updateChecker, this.updateChecker);
        this.traderSpawnNotificationOptions.setTo(this, Fields.traderSpawnNotifications);
    }

    public boolean enabled() {
        return this.enabled;
    }

    public boolean disableCommands() {
        return this.disableCommands;
    }

    public boolean removeOriginalTrades() {
        return this.removeOriginalTrades;
    }

    public boolean allowMultipleSets() {
        return this.allowMultipleSets;
    }

    public boolean refreshCommandTraders() {
        return this.refreshCommandTraders;
    }

    public boolean preventNightInvisibility() {
        return this.preventNightInvisibility;
    }

    public boolean wgWhitelist() {
        return this.wgWhitelist;
    }

    public boolean traderWorldWhitelist() {
        return this.traderWorldWhitelist;
    }

    public boolean updateChecker() {
        return this.updateChecker;
    }

    public List<String> wgRegionList() {
        return this.wgRegionList;
    }

    public List<String> traderWorldList() {
        return this.traderWorldList;
    }

    public int refreshCommandTradersMinutes() {
        return this.refreshCommandTradersMinutes;
    }

    public void enabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void removeOriginalTrades(boolean removeOriginalTrades) {
        this.removeOriginalTrades = removeOriginalTrades;
    }

    public void allowMultipleSets(boolean allowMultipleSets) {
        this.allowMultipleSets = allowMultipleSets;
    }

    public void refreshCommandTraders(boolean refreshCommandTraders) {
        this.refreshCommandTraders = refreshCommandTraders;
    }

    public void preventNightInvisibility(boolean preventNightInvisibility) {
        this.preventNightInvisibility = preventNightInvisibility;
    }

    public void wgWhitelist(boolean wgWhitelist) {
        this.wgWhitelist = wgWhitelist;
    }

    public void wgRegionList(List<String> wgRegionList) {
        this.wgRegionList = wgRegionList;
    }

    public void refreshCommandTradersMinutes(int refreshCommandTradersMinutes) {
        this.refreshCommandTradersMinutes = refreshCommandTradersMinutes;
    }

    public void traderWorldWhitelist(boolean traderWorldWhitelist) {
        this.traderWorldWhitelist = traderWorldWhitelist;
    }

    public void traderWorldList(List<String> traderWorldList) {
        this.traderWorldList = traderWorldList;
    }

    public void traderSpawnNotificationOptions(TraderSpawnNotificationOptions traderSpawnNotificationOptions) {
        this.traderSpawnNotificationOptions = traderSpawnNotificationOptions;
    }

    public TraderSpawnNotificationOptions traderSpawnNotificationOptions() {
        return this.traderSpawnNotificationOptions;
    }

    public static MainConfig load(final WanderingTrades plugin) {
        final MainConfig config = new MainConfig(plugin);
        // Adds any values the file is missing
        config.save();
        return config;
    }

    public static final class Fields {
        public static final String enabled = "enabled";
        public static final String disableCommands = "disableCommands";
        public static final String removeOriginalTrades = "removeOriginalTrades";
        public static final String allowMultipleSets = "allowMultipleSets";
        public static final String refreshCommandTraders = "refreshCommandTraders";
        public static final String preventNightInvisibility = "preventNightInvisibility";
        public static final String wgWhitelist = "wgWhitelist";
        public static final String traderWorldWhitelist = "traderWorldWhitelist";
        public static final String updateLang = "updateLang";
        public static final String language = "language";
        public static final String debug = "debug";
        public static final String wgRegionList = "wgRegionList";
        public static final String traderWorldList = "traderWorldList";
        public static final String refreshCommandTradersMinutes = "refreshCommandTradersMinutes";
        public static final String updateChecker = "updateChecker";
        public static final String traderSpawnNotificationRadius = "traderSpawnNotificationRadius";
        public static final String traderSpawnNotificationCommands = "traderSpawnNotificationCommands";
        public static final String traderSpawnNotifications = "traderSpawnNotifications";
    }
}
