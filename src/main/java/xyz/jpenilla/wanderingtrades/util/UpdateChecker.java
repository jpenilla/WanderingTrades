package xyz.jpenilla.wanderingtrades.util;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;

/**
 * Checks Modrinth for newer releases for the server's Minecraft version. Blocks, so it runs on its own thread.
 */
@NullMarked
public record UpdateChecker(Logger logger, String currentVersion, String minecraftVersion) {
    private static final String MODRINTH_PROJECT = "ZfddU72x";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);
    private static final int MAX_RESPONSE_SIZE = 2 * 1024 * 1024;
    private static final Gson GSON = new Gson();

    public void checkVersion() {
        final List<Release> releases;
        try {
            releases = this.fetchReleases();
        } catch (final IOException e) {
            this.logger.warn("Failed to list releases, cannot check for updates.", e);
            return;
        }

        if (releases.isEmpty()) {
            this.logger.warn("No releases found for Minecraft {}.", this.minecraftVersion);
            return;
        }

        final Release latest = releases.getFirst();
        if (latest.version().equals(this.currentVersion)) {
            return;
        }
        final String link = "https://modrinth.com/project/%s/versions".formatted(MODRINTH_PROJECT);
        if (this.currentVersion.contains("-SNAPSHOT")) {
            this.logger.info("This server is running a development build ({}). The latest release is {}: {}", this.currentVersion, latest.version(), link);
            return;
        }

        int versionsBehind = -1;
        for (int i = 0; i < releases.size(); i++) {
            if (releases.get(i).version().equals(this.currentVersion)) {
                versionsBehind = i;
                break;
            }
        }
        this.logger.info("An update is available. This server is running {}, {} versions behind.", this.currentVersion, versionsBehind == -1 ? "?" : versionsBehind);
        this.logger.info("Download the latest release, {}, from {}", latest.version(), link);
    }

    private List<Release> fetchReleases() throws IOException {
        final String gameVersions = URLEncoder.encode(GSON.toJson(List.of(this.minecraftVersion)), StandardCharsets.UTF_8);
        final URI uri = URI.create(
            "https://api.modrinth.com/v2/project/%s/version?game_versions=%s&include_changelog=false"
                .formatted(MODRINTH_PROJECT, gameVersions)
        );
        final HttpRequest request = HttpRequest.newBuilder(uri)
            .timeout(REQUEST_TIMEOUT)
            .header("Accept", "application/json")
            .header("User-Agent", "WanderingTrades/%s (https://github.com/jpenilla/WanderingTrades)".formatted(this.currentVersion))
            .GET()
            .build();

        final HttpResponse<InputStream> response;
        try (HttpClient client = HttpClient.newBuilder()
            .connectTimeout(REQUEST_TIMEOUT)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build()) {
            response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while fetching releases from Modrinth", e);
        }

        final byte[] responseBytes;
        try (InputStream body = response.body()) {
            if (response.statusCode() != HttpURLConnection.HTTP_OK) {
                throw new IOException("Modrinth returned HTTP " + response.statusCode());
            }
            responseBytes = body.readNBytes(MAX_RESPONSE_SIZE + 1);
        }
        if (responseBytes.length > MAX_RESPONSE_SIZE) {
            throw new IOException("Modrinth response exceeded maximum size of " + MAX_RESPONSE_SIZE + " bytes");
        }

        final JsonArray result;
        try {
            result = GSON.fromJson(new String(responseBytes, StandardCharsets.UTF_8), JsonArray.class);
        } catch (final JsonSyntaxException e) {
            throw new IOException("Invalid response from Modrinth", e);
        }

        final Map<String, Release> releasesByVersion = new HashMap<>();
        try {
            for (final JsonElement element : result) {
                final JsonObject releaseJson = element.getAsJsonObject();
                if (!releaseJson.get("version_type").getAsString().equals("release")) {
                    continue;
                }
                final Release release = new Release(
                    releaseJson.get("version_number").getAsString(),
                    Instant.parse(releaseJson.get("date_published").getAsString())
                );
                releasesByVersion.merge(
                    release.version(),
                    release,
                    (existing, replacement) -> existing.published().isAfter(replacement.published()) ? existing : replacement
                );
            }
        } catch (final RuntimeException e) {
            throw new IOException("Invalid response from Modrinth", e);
        }

        final List<Release> releases = new ArrayList<>(releasesByVersion.values());
        releases.sort(Comparator.comparing(Release::published).reversed());
        return releases;
    }

    private record Release(String version, Instant published) {
    }
}
