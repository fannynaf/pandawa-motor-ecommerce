package id.pandawamotor.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;

/**
 * Stores customer vehicle gallery photos safely outside the build folder.
 */
public final class VehiclePhotoStorage {
    private VehiclePhotoStorage() {}

    public static Path directory() {
        String configured = System.getProperty("pandawa.data.dir");
        if (configured == null || configured.isBlank()) configured = System.getenv("PANDAWA_DATA_DIR");
        Path base = (configured == null || configured.isBlank())
                ? Paths.get(System.getProperty("user.home"), "PandawaMotorData")
                : Paths.get(configured.trim());
        if (!base.isAbsolute()) base = Paths.get(System.getProperty("user.dir")).resolve(base);
        return base.toAbsolutePath().normalize().resolve("uploads").resolve("vehicle-photos");
    }

    public static Path store(Path source, long customerId) throws IOException {
        if (source == null || !Files.isRegularFile(source)) {
            throw new IOException("File foto kendaraan tidak ditemukan.");
        }
        String original = source.getFileName().toString();
        int dot = original.lastIndexOf('.');
        String extension = dot >= 0 ? original.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
        if (!List.of("jpg", "jpeg", "png").contains(extension)) {
            throw new IOException("Gunakan file gambar JPG, JPEG, atau PNG.");
        }
        Path targetDirectory = directory();
        Files.createDirectories(targetDirectory);
        String fileName = "VEH-" + customerId + "_" + System.currentTimeMillis() + "." + extension;
        Path destination = targetDirectory.resolve(fileName);
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
        return destination.toAbsolutePath().normalize();
    }

    public static Path resolve(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) return null;
        try {
            Path path = Paths.get(storedPath.trim());
            if (Files.isRegularFile(path)) return path.toAbsolutePath().normalize();
            Path inDir = directory().resolve(path.getFileName());
            if (Files.isRegularFile(inDir)) return inDir.toAbsolutePath().normalize();
        } catch (RuntimeException ignored) {
            // Fall through to null when stored path cannot be parsed.
        }
        return null;
    }
}
