package xyz.jpenilla.wanderingtrades.config;

import java.util.List;
import java.util.Objects;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import xyz.jpenilla.wanderingtrades.WanderingTrades;
import xyz.jpenilla.wanderingtrades.util.ItemBuilder;

@NullMarked
public final class PlayerHeadConfig extends DefaultedPluginConfig {
    private static final String HEAD_TRADE_PREFIX = "headTrade.";

    private int maxUses = 1;
    private boolean experienceReward;
    private boolean playerHeadsFromServer;
    private boolean permissionWhitelist;
    private double playerHeadsFromServerChance;
    private RandomAmount playerHeadsFromServerAmount;
    private int headsPerTrade;
    private String name;
    private List<String> lore;
    private ItemStack ingredient1;
    private @Nullable ItemStack ingredient2;
    /** Whether the ingredients were set since the last save. Others are left as they are, as they may be written by hand. */
    private boolean ingredientsChanged;
    private List<String> usernameBlacklist;
    private int days;

    private PlayerHeadConfig(final WanderingTrades plugin) {
        super(plugin, "playerheads.yml");
        this.playerHeadsFromServer = this.config.getBoolean(Fields.playerHeadsFromServer);
        this.playerHeadsFromServerChance = this.fraction(Fields.playerHeadsFromServerChance);
        final String amount = Objects.requireNonNull(
            this.config.getString(Fields.playerHeadsFromServerAmount),
            () -> "Missing " + Fields.playerHeadsFromServerAmount + " in " + this.fileName()
        );
        try {
            this.playerHeadsFromServerAmount = RandomAmount.parse(amount);
        } catch (final IllegalArgumentException ex) {
            throw new IllegalStateException("Invalid " + Fields.playerHeadsFromServerAmount + " in " + this.fileName(), ex);
        }
        this.days = this.intAtLeast(Fields.days, -1);
        // Missing or 0 means 1, as a trade with no uses could never be made
        final int maxUses = this.intAtLeast(HEAD_TRADE_PREFIX + Fields.maxUses, 0);
        if (maxUses != 0) {
            this.maxUses = maxUses;
        }
        this.experienceReward = this.config.getBoolean(HEAD_TRADE_PREFIX + Fields.experienceReward);
        this.ingredient1 = Objects.requireNonNull(
            ItemStackSerialization.read(this.config, HEAD_TRADE_PREFIX + "ingredients.1"),
            () -> "Missing head trade ingredient 1 in " + this.fileName()
        );
        this.ingredient2 = ItemStackSerialization.read(this.config, HEAD_TRADE_PREFIX + "ingredients.2");
        this.headsPerTrade = this.intBetween(HEAD_TRADE_PREFIX + "head.amount", 1, 64);
        this.name = Objects.requireNonNull(
            this.config.getString(HEAD_TRADE_PREFIX + "head.customname"),
            () -> "Missing head name in " + this.fileName()
        );
        this.lore = this.config.getStringList(HEAD_TRADE_PREFIX + "head.lore");
        this.usernameBlacklist = this.namesWithoutSpaces(Fields.usernameBlacklist);
        this.permissionWhitelist = this.config.getBoolean(Fields.permissionWhitelist);
    }

    @Override
    protected void write() {
        this.set(Fields.playerHeadsFromServer, this.playerHeadsFromServer);
        this.set(Fields.playerHeadsFromServerChance, this.playerHeadsFromServerChance);
        this.set(Fields.playerHeadsFromServerAmount, this.playerHeadsFromServerAmount.toString());
        this.set(Fields.days, this.days);
        this.set(Fields.usernameBlacklist, this.usernameBlacklist);
        this.set(Fields.permissionWhitelist, this.permissionWhitelist);
        this.set(HEAD_TRADE_PREFIX + Fields.maxUses, this.maxUses);
        this.set(HEAD_TRADE_PREFIX + Fields.experienceReward, this.experienceReward);
        if (this.ingredientsChanged) {
            ItemStackSerialization.writeOrRemove(this.config, HEAD_TRADE_PREFIX + "ingredients.1", this.ingredient1);
            ItemStackSerialization.writeOrRemove(this.config, HEAD_TRADE_PREFIX + "ingredients.2", this.ingredient2);
            this.ingredientsChanged = false;
        }
        this.set(HEAD_TRADE_PREFIX + "head.amount", this.headsPerTrade);
        this.set(HEAD_TRADE_PREFIX + "head.customname", this.name);
        this.set(HEAD_TRADE_PREFIX + "head.lore", this.lore);
    }

    public int getRandAmount() {
        return this.playerHeadsFromServerAmount.pick();
    }

    public int maxUses() {
        return this.maxUses;
    }

    public boolean experienceReward() {
        return this.experienceReward;
    }

    public boolean playerHeadsFromServer() {
        return this.playerHeadsFromServer;
    }

    public boolean permissionWhitelist() {
        return this.permissionWhitelist;
    }

    public double playerHeadsFromServerChance() {
        return this.playerHeadsFromServerChance;
    }

    public RandomAmount playerHeadsFromServerAmount() {
        return this.playerHeadsFromServerAmount;
    }

    public int headsPerTrade() {
        return this.headsPerTrade;
    }

    public String name() {
        return this.name;
    }

    public String defaultName() {
        return Objects.requireNonNull(
            this.defaults.getString(HEAD_TRADE_PREFIX + "head.customname"),
            "Missing head name in the default " + this.fileName()
        );
    }

    /**
     * Builds the head a trade offers, named after the given player.
     */
    public ItemStack head(final ItemBuilder builder, final String playerName) {
        return builder
            .stackSize(this.headsPerTrade)
            .miniMessageContext()
            .lore(this.lore)
            // As a placeholder, so that the name isn't read as MiniMessage
            .customName(this.name.replace("{PLAYER}", "<player>"), Placeholder.unparsed("player", playerName))
            .exitAndBuild();
    }

    public List<String> lore() {
        return this.lore;
    }

    public ItemStack ingredientOne() {
        return this.ingredient1;
    }

    public @Nullable ItemStack ingredientTwo() {
        return this.ingredient2;
    }

    public List<String> usernameBlacklist() {
        return this.usernameBlacklist;
    }

    public int days() {
        return this.days;
    }

    public void maxUses(int maxUses) {
        this.maxUses = maxUses;
    }

    public void experienceReward(boolean experienceReward) {
        this.experienceReward = experienceReward;
    }

    public void playerHeadsFromServer(boolean playerHeadsFromServer) {
        this.playerHeadsFromServer = playerHeadsFromServer;
    }

    public void permissionWhitelist(boolean permissionWhitelist) {
        this.permissionWhitelist = permissionWhitelist;
    }

    public void playerHeadsFromServerChance(double playerHeadsFromServerChance) {
        this.playerHeadsFromServerChance = playerHeadsFromServerChance;
    }

    public void playerHeadsFromServerAmount(final RandomAmount playerHeadsFromServerAmount) {
        this.playerHeadsFromServerAmount = playerHeadsFromServerAmount;
    }

    public void headsPerTrade(int headsPerTrade) {
        this.headsPerTrade = headsPerTrade;
    }

    public void name(String name) {
        this.name = name;
    }

    public void lore(List<String> lore) {
        this.lore = lore;
    }

    public void ingredientOne(ItemStack ingredient1) {
        this.ingredient1 = ingredient1;
        this.ingredientsChanged = true;
    }

    public void ingredientTwo(@Nullable ItemStack ingredient2) {
        this.ingredient2 = ingredient2;
        this.ingredientsChanged = true;
    }

    public void usernameBlacklist(List<String> usernameBlacklist) {
        this.usernameBlacklist = usernameBlacklist;
    }

    public void days(int days) {
        this.days = days;
    }

    public static PlayerHeadConfig load(final WanderingTrades plugin) {
        final PlayerHeadConfig config = new PlayerHeadConfig(plugin);
        // Adds any values the file is missing
        config.save();
        return config;
    }

    private static final class Fields {
        public static final String maxUses = "maxUses";
        public static final String experienceReward = "experienceReward";
        public static final String playerHeadsFromServer = "playerHeadsFromServer";
        public static final String permissionWhitelist = "permissionWhitelist";
        public static final String playerHeadsFromServerChance = "playerHeadsFromServerChance";
        public static final String playerHeadsFromServerAmount = "playerHeadsFromServerAmount";
        public static final String usernameBlacklist = "usernameBlacklist";
        public static final String days = "days";
    }
}
