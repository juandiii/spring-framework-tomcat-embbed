package xyz.juandiii.config;

import java.time.Duration;
import java.util.Properties;

public final class Props {
    private final Properties delegate;

    public Props(Properties delegate) {
        this.delegate = delegate;
    }

    public Properties asProperties() {
        return delegate;
    }

    public String get(String key) {
        return delegate.getProperty(key);
    }

    public String get(String key, String def) {
        return delegate.getProperty(key, def);
    }

    public int getInt(String key, int def) {
        String v = delegate.getProperty(key);
        return (v == null) ? def : Integer.parseInt(v.trim());
    }

    public boolean getBool(String key, boolean def) {
        String v = delegate.getProperty(key);
        return (v == null) ? def : Boolean.parseBoolean(v.trim());
    }

    public Duration getDuration(String key, Duration def) {
        String v = delegate.getProperty(key);
        if (v == null) return def;
        v = v.trim().toLowerCase();
        // soporta "30s", "5m", "2h", "500ms"
        if (v.endsWith("ms")) return Duration.ofMillis(Long.parseLong(v.replace("ms", "")));
        if (v.endsWith("s")) return Duration.ofSeconds(Long.parseLong(v.replace("s", "")));
        if (v.endsWith("m")) return Duration.ofMinutes(Long.parseLong(v.replace("m", "")));
        if (v.endsWith("h")) return Duration.ofHours(Long.parseLong(v.replace("h", "")));
        if (v.endsWith("d")) return Duration.ofDays(Long.parseLong(v.replace("d", "")));
        // fallback ISO-8601: PT30S, PT5M, etc.
        return Duration.parse(v);
    }
}
