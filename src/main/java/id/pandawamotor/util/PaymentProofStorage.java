package id.pandawamotor.util;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Stores payment proof images outside the source/build folder so application updates
 * do not remove uploaded files. Legacy relative paths are also resolved against
 * the current working directory and the application location.
 */
public final class PaymentProofStorage {
    private PaymentProofStorage() {}

    public static Path directory() {
        String configured = System.getProperty("pandawa.data.dir");
        if (configured == null || configured.isBlank()) configured = System.getenv("PANDAWA_DATA_DIR");
        Path base = (configured == null || configured.isBlank())
                ? Paths.get(System.getProperty("user.home"), "PandawaMotorData")
                : Paths.get(configured.trim());
        if (!base.isAbsolute()) base = Paths.get(System.getProperty("user.dir")).resolve(base);
        return base.toAbsolutePath().normalize().resolve("uploads").resolve("payment-proofs");
    }

    public static Path store(Path source, long orderId) throws IOException {
        if (source == null || !Files.isRegularFile(source)) {
            throw new IOException("File bukti pembayaran tidak ditemukan.");
        }
        String original = source.getFileName().toString();
        int dot = original.lastIndexOf('.');
        String extension = dot >= 0 ? original.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
        if (!List.of("jpg", "jpeg", "png").contains(extension)) {
            throw new IOException("Gunakan file bukti pembayaran JPG, JPEG, atau PNG.");
        }
        Path targetDirectory = directory();
        Files.createDirectories(targetDirectory);
        String fileName = "PM-" + orderId + "_" + System.currentTimeMillis() + "." + extension;
        Path destination = targetDirectory.resolve(fileName);
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
        return destination.toAbsolutePath().normalize();
    }

    /**
     * Resolves an absolute path or a legacy relative path. Returns null when the
     * database still references a proof whose image is no longer present.
     */
    public static Path resolve(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) return null;
        final Path stored;
        try {
            stored = Paths.get(storedPath.trim());
        } catch (RuntimeException ex) {
            return null;
        }

        if (stored.isAbsolute() && Files.isRegularFile(stored)) return stored.normalize();

        Set<Path> roots = applicationRoots();
        for (Path root : roots) {
            Path candidate = stored.isAbsolute() ? stored : root.resolve(stored).normalize();
            if (Files.isRegularFile(candidate)) return candidate.toAbsolutePath().normalize();
        }

        // Older records store only "uploads/payment-proofs/<filename>".
        Path fileName = stored.getFileName();
        if (fileName != null) {
            for (Path root : roots) {
                Path candidate = root.resolve("uploads").resolve("payment-proofs").resolve(fileName).normalize();
                if (Files.isRegularFile(candidate)) return candidate.toAbsolutePath().normalize();
                candidate = root.resolve("PandawaMotorECommerce").resolve("uploads")
                        .resolve("payment-proofs").resolve(fileName).normalize();
                if (Files.isRegularFile(candidate)) return candidate.toAbsolutePath().normalize();
            }
        }
        return null;
    }

    private static Set<Path> applicationRoots() {
        Set<Path> roots = new LinkedHashSet<>();
        addAncestors(roots, Paths.get(System.getProperty("user.dir")));
        addAncestors(roots, Paths.get(System.getProperty("user.home"), "PandawaMotorData"));
        try {
            Path location = Paths.get(PaymentProofStorage.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            if (Files.isRegularFile(location)) location = location.getParent();
            addAncestors(roots, location);
        } catch (URISyntaxException | RuntimeException ignored) {
            // The working-directory candidates remain available.
        }
        return roots;
    }

    private static void addAncestors(Set<Path> roots, Path start) {
        if (start == null) return;
        Path current = start.toAbsolutePath().normalize();
        for (int i = 0; i < 6 && current != null; i++, current = current.getParent()) {
            roots.add(current);
        }
    }
}
