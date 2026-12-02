package xyz.jpenilla.wanderingtrades.updatechecker;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.jar.Manifest;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

@NullMarked
public record UpdateChecker(Logger logger, String minecraftVersion) {
    private static final String GITHUB_REPO = "jpenilla/WanderingTrades";
    private static final String MODRINTH_PROJECT = "ZfddU72x";
    static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);
    static final int MAX_RESPONSE_SIZE = 2 * 1024 * 1024;
    static final Gson GSON = new Gson();
    static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
        .connectTimeout(REQUEST_TIMEOUT)
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();

    public void checkVersion() {
        this.logger.info("Fetching version information...");

        final @Nullable Manifest manifest = manifest(UpdateChecker.class);
        if (manifest == null) {
            this.logger.warn("Failed to locate manifest, cannot check for updates.");
            return;
        }

        final String currentVersion = manifest.getMainAttributes().getValue("WanderingTrades-Version");
        if (currentVersion.contains("-SNAPSHOT")) {
            new GitHubSnapshotUpdateChecker(
                this.logger,
                GITHUB_REPO,
                currentVersion,
                manifest.getMainAttributes().getValue("WanderingTrades-Commit"),
                manifest.getMainAttributes().getValue("WanderingTrades-Branch")
            ).checkVersion();
        } else {
            new ModrinthUpdateChecker(
                this.logger,
                MODRINTH_PROJECT,
                currentVersion,
                this.minecraftVersion
            ).checkVersion();
        }
    }

    static String userAgent(final String currentVersion) {
        return "WanderingTrades/%s (https://github.com/jpenilla/WanderingTrades)".formatted(currentVersion);
    }

    private static @Nullable Manifest manifest(final Class<?> clazz) {
        final String classLocation = "/" + clazz.getName().replace(".", "/") + ".class";
        final @Nullable URL resource = clazz.getResource(classLocation);
        if (resource == null) {
            return null;
        }
        final String classFilePath = resource.toString().replace("\\", "/");
        final String archivePath = classFilePath.substring(0, classFilePath.length() - classLocation.length());
        try (final InputStream stream = URI.create(archivePath + "/META-INF/MANIFEST.MF").toURL().openStream()) {
            return new Manifest(stream);
        } catch (final IOException ex) {
            return null;
        }
    }
}
