package id.pandawamotor.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Locale;
import java.util.Properties;

/**
 * Persists per-account Remember Me tokens locally under ~/PandawaMotorData/trusted-devices.properties.
 * Only the SHA-256 hash of each token is stored in MySQL (trusted_devices).
 */
public final class TrustedDeviceStorage {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Path STORE_PATH = Path.of(
            System.getProperty("user.home", "."),
            "PandawaMotorData",
            "trusted-devices.properties"
    );

    private TrustedDeviceStorage() {}

    public static String generateRawToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String sha256Hex(String rawToken) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 tidak tersedia.", ex);
        }
    }

    public static String deviceName() {
        String host = "Desktop";
        try {
            host = InetAddress.getLocalHost().getHostName();
        } catch (Exception ignored) {
        }
        String os = System.getProperty("os.name", "OS");
        String combined = host + " (" + os + ")";
        return combined.length() > 150 ? combined.substring(0, 150) : combined;
    }

    public static synchronized String getToken(String email) {
        if (email == null || email.isBlank()) return null;
        Properties props = loadProps();
        String value = props.getProperty(keyFor(email));
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    public static synchronized void saveToken(String email, String rawToken) {
        if (email == null || email.isBlank() || rawToken == null || rawToken.isBlank()) return;
        Properties props = loadProps();
        props.setProperty(keyFor(email), rawToken.trim());
        saveProps(props);
    }

    public static synchronized void removeToken(String email) {
        if (email == null || email.isBlank()) return;
        Properties props = loadProps();
        if (props.remove(keyFor(email)) != null) {
            saveProps(props);
        }
    }

    private static String keyFor(String email) {
        return "token." + email.trim().toLowerCase(Locale.ROOT);
    }

    private static Properties loadProps() {
        Properties props = new Properties();
        if (Files.exists(STORE_PATH)) {
            try (InputStream in = Files.newInputStream(STORE_PATH)) {
                props.load(in);
            } catch (IOException ignored) {
            }
        }
        return props;
    }

    private static void saveProps(Properties props) {
        try {
            Files.createDirectories(STORE_PATH.getParent());
            try (OutputStream out = Files.newOutputStream(STORE_PATH)) {
                props.store(out, "Pandawa Motor Trusted Device Tokens");
            }
        } catch (IOException ignored) {
        }
    }
}
