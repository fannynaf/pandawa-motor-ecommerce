package id.pandawamotor.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Password hashing utility backed by Spring Security's BCryptPasswordEncoder.
 */
public final class PasswordUtil {
    private static final PasswordEncoder ENCODER = new BCryptPasswordEncoder(12);

    private PasswordUtil() {}

    public static String hash(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new IllegalArgumentException("Password minimal 8 karakter.");
        }
        return ENCODER.encode(rawPassword);
    }

    public static boolean verify(String rawPassword, String hash) {
        if (rawPassword == null || hash == null || hash.isBlank()) {
            return false;
        }
        return ENCODER.matches(rawPassword, hash);
    }
}
