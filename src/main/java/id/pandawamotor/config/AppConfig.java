package id.pandawamotor.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AppConfig {
    private static final Properties PROPERTIES = new Properties();
    private static boolean loaded;

    private AppConfig() {}

    public static synchronized void load() {
        if (loaded) return;
        loadFileIfExists(Path.of("config", "db.properties"));
        loadFileIfExists(Path.of("config", "mail.properties"));
        loaded = true;
    }

    private static void loadFileIfExists(Path external) {
        if (Files.exists(external)) {
            try (InputStream in = Files.newInputStream(external)) {
                PROPERTIES.load(in);
            } catch (IOException ex) {
                throw new IllegalStateException("Gagal membaca " + external, ex);
            }
        }
    }

    public static String get(String key, String fallback) {
        load();
        String envKey = "PANDAWA_" + key.toUpperCase().replace('.', '_');
        String env = System.getenv(envKey);
        if (env != null && !env.isBlank()) return env.trim();
        String value = PROPERTIES.getProperty(key);
        if (value != null && !value.isBlank()) return value.trim();
        return fallback == null ? "" : fallback.trim();
    }

    public static String dbUrl() {
        return get("db.url", "jdbc:mysql://localhost:3306/pandawa_motor_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta");
    }
    public static String dbUser() { return get("db.username", "root"); }
    public static String dbPassword() { return get("db.password", ""); }
}
