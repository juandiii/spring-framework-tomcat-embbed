package xyz.juandiii.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

public final class PropsLoader {

    private PropsLoader() {
    }

    public static Props load() {
        Properties p = new Properties();

        // 1) base
        loadClasspath(p, "application.properties");

        // 2) profile
        String profile = System.getProperty("spring.profiles.active",
                System.getenv().getOrDefault("SPRING_PROFILES_ACTIVE", "dev"));
        p.putIfAbsent("spring.profiles.active", profile);
        loadClasspath(p, "application-" + profile + ".properties");

        String external = System.getProperty("app.config",
                System.getenv().getOrDefault("APP_CONFIG", null));
        if (external != null) loadFileIfExists(p, Paths.get(external));

        overlayEnvPrefixed(p, "APP_");

        p.putAll(System.getProperties());

        return new Props(p);
    }

    private static void loadClasspath(Properties p, String name) {
        try (InputStream in = PropsLoader.class.getClassLoader().getResourceAsStream(name)) {
            if (in != null) p.load(in);
        } catch (IOException ignored) {
        }
    }

    private static void loadFileIfExists(Properties p, Path path) {
        if (Files.isRegularFile(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                p.load(in);
            } catch (IOException ignored) {
            }
        }
    }

    private static void overlayEnvPrefixed(Properties p, String prefix) {
        for (Map.Entry<String, String> e : System.getenv().entrySet()) {
            String k = e.getKey();
            if (!k.startsWith(prefix)) continue;
            // APP_SERVER_PORT  -> server.port
            String propKey = k.substring(prefix.length())
                    .toLowerCase(Locale.ROOT)
                    .replace("__", "-")
                    .replace('_', '.');
            p.setProperty(propKey, e.getValue());
        }
    }
}
