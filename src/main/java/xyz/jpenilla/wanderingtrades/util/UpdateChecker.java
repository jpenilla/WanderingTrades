package xyz.jpenilla.wanderingtrades.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.wanderingtrades.WanderingTrades;

@NullMarked
public final class UpdateChecker {
    private static final Gson GSON = new GsonBuilder().create();

    private final WanderingTrades plugin;
    private final String githubRepo;

    public UpdateChecker(
        final WanderingTrades plugin,
        final String githubRepo
    ) {
        this.plugin = plugin;
        this.githubRepo = githubRepo;
    }

    public void checkVersion() {
        final JsonArray result;
        try (final InputStreamReader urlReader = new InputStreamReader(URI.create("https://api.github.com/repos/" + this.githubRepo + "/releases").toURL().openStream(), StandardCharsets.UTF_8)) {
            result = GSON.fromJson(urlReader, JsonArray.class);
        } catch (IOException exception) {
            this.plugin.getSLF4JLogger().info("Failed to look for updates", exception);
            return;
        }

        final Map<String, String> versionMap = new LinkedHashMap<>();
        result.forEach(element -> versionMap.put(element.getAsJsonObject().get("tag_name").getAsString(), element.getAsJsonObject().get("html_url").getAsString()));
        final List<String> versionList = new LinkedList<>(versionMap.keySet());
        final String currentVersion = "v" + this.plugin.getPluginMeta().getVersion();
        if (versionList.get(0).equals(currentVersion)) {
            return; // Up to date, do nothing
        }
        if (currentVersion.contains("SNAPSHOT")) {
            this.plugin.getSLF4JLogger().info("This server is running a development build of {}! ({})", this.plugin.getName(), currentVersion);
            this.plugin.getSLF4JLogger().info("The latest official release is {}", versionList.get(0));
            return;
        }
        final int versionsBehind = versionList.indexOf(currentVersion);
        this.plugin.getSLF4JLogger().info("There is an update available for {}!", this.plugin.getName());
        this.plugin.getSLF4JLogger().info("This server is running version {}, which is {} versions outdated.", currentVersion, versionsBehind == -1 ? "UNKNOWN" : versionsBehind);
        this.plugin.getSLF4JLogger().info("Download the latest version, {} from Modrinth at the link below:", versionList.get(0));
        this.plugin.getSLF4JLogger().info("https://modrinth.com/plugin/wanderingtrades");
    }
}
