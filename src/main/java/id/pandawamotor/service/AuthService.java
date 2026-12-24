package id.pandawamotor.service;

import id.pandawamotor.dao.CustomerVehicleDao;
import id.pandawamotor.dao.OtpDao;
import id.pandawamotor.dao.TrustedDeviceDao;
import id.pandawamotor.dao.UserDao;
import id.pandawamotor.model.Models.CustomerVehicle;
import id.pandawamotor.model.Models.OtpChallenge;
import id.pandawamotor.model.Models.User;
import id.pandawamotor.util.TrustedDeviceStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.LocalDateTime;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    public static final int OTP_EXPIRY_MINUTES = 5;
    public static final int TRUSTED_DEVICE_DAYS = 30;

    private final UserDao userDao;
    private final OtpDao otpDao;
    private final CustomerVehicleDao vehicleDao;
    private final TrustedDeviceDao trustedDeviceDao;
    private final OtpEmailService otpEmailService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthService(UserDao userDao, OtpDao otpDao, CustomerVehicleDao vehicleDao,
                       TrustedDeviceDao trustedDeviceDao, OtpEmailService otpEmailService,
                       PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.otpDao = otpDao;
        this.vehicleDao = vehicleDao;
        this.trustedDeviceDao = trustedDeviceDao;
        this.otpEmailService = otpEmailService;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthService(UserDao userDao) {
        this(userDao, null, null, null, null, new BCryptPasswordEncoder(12));
    }

    @Transactional(rollbackFor = Exception.class)
    public void ensureDefaultAdmin() throws SQLException {
        if (userDao.findByEmail("admin@pandawamotor.local") == null) {
            userDao.createAdminIfMissing(
                    "Administrator Pandawa",
                    "admin@pandawamotor.local",
                    "081280900064",
                    passwordEncoder.encode("Admin@123")
            );
        }
    }

    /** Creates a local demo customer (and one sample vehicle) once, without changing an existing account. */
    @Transactional(rollbackFor = Exception.class)
    public void ensureDemoCustomer() throws SQLException {
        String email = "pembeli.demo@pandawamotor.local";
        User demo = userDao.findByEmail(email);
        if (demo == null) {
            demo = userDao.createCustomer("Pelanggan Demo", email, "081200000001", passwordEncoder.encode("Demo@123"));
        }
        if (demo != null && demo.customerId() != null && vehicleDao != null) {
            if (vehicleDao.findByCustomer(demo.customerId()).isEmpty()) {
                vehicleDao.save(new CustomerVehicle(
                        0, demo.customerId(), "Toyota", "Avanza Veloz", "B 1234 PMK",
                        2022, "Putih Mutiara", "Transmisi CVT • Servis rutin bengkel", null, true
                ));
            }
        }
    }

    @Transactional(readOnly = true)
    public User login(String email, String password) throws SQLException {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Email dan password wajib diisi.");
        }
        User user = userDao.findByEmail(email.trim());
        if (user == null || user.passwordHash() == null || !passwordEncoder.matches(password, user.passwordHash())) {
            throw new IllegalArgumentException("Email atau password tidak sesuai.");
        }
        return user;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean isTrustedDevice(User user) {
        if (user == null || user.isAdmin() || trustedDeviceDao == null) {
            return false;
        }
        String rawToken = TrustedDeviceStorage.getToken(user.email());
        if (rawToken == null) {
            return false;
        }
        String tokenHash = TrustedDeviceStorage.sha256Hex(rawToken);
        boolean valid = trustedDeviceDao.validateAndTouch(user.id(), tokenHash);
        if (!valid) {
            TrustedDeviceStorage.removeToken(user.email());
        }
        return valid;
    }

    @Transactional(rollbackFor = Exception.class)
    public void rememberCurrentDevice(User user) {
        if (user == null || user.isAdmin() || trustedDeviceDao == null) {
            return;
        }
        String existing = TrustedDeviceStorage.getToken(user.email());
        if (existing != null) {
            trustedDeviceDao.revokeByHash(user.id(), TrustedDeviceStorage.sha256Hex(existing));
        }
        String rawToken = TrustedDeviceStorage.generateRawToken();
        String tokenHash = TrustedDeviceStorage.sha256Hex(rawToken);
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(TRUSTED_DEVICE_DAYS);
        trustedDeviceDao.saveToken(user.id(), tokenHash, TrustedDeviceStorage.deviceName(), expiresAt);
        TrustedDeviceStorage.saveToken(user.email(), rawToken);
        log.info("[TRUSTED DEVICE] Perangkat disimpan untuk {} selama {} hari", user.email(), TRUSTED_DEVICE_DAYS);
    }

    @Transactional(rollbackFor = Exception.class)
    public void forgetCurrentDevice(User user) {
        if (user == null) {
            return;
        }
        String rawToken = TrustedDeviceStorage.getToken(user.email());
        if (rawToken != null && trustedDeviceDao != null) {
            trustedDeviceDao.revokeByHash(user.id(), TrustedDeviceStorage.sha256Hex(rawToken));
        }
        TrustedDeviceStorage.removeToken(user.email());
    }

    @Transactional(rollbackFor = Exception.class)
    public void forgetAllDevices(User user) {
        if (user == null) {
            return;
        }
        if (trustedDeviceDao != null) {
            trustedDeviceDao.revokeAllForUser(user.id());
        }
        TrustedDeviceStorage.removeToken(user.email());
    }

    public boolean hasLocalTrustedDevice(User user) {
        return user != null && !user.isAdmin() && TrustedDeviceStorage.getToken(user.email()) != null;
    }

    @Transactional(rollbackFor = Exception.class)
    public OtpChallenge requestOtp(String email, String phone, String purpose) throws SQLException {
        if (otpDao == null) {
            throw new IllegalStateException("Layanan OTP belum tersedia.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email tujuan OTP wajib diisi.");
        }
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES);
        OtpChallenge saved = otpDao.createChallenge(email, phone, purpose, code, expiresAt);

        boolean sentViaSmtp = false;
        if (otpEmailService != null) {
            sentViaSmtp = otpEmailService.sendOtp(saved.email(), code, purpose, OTP_EXPIRY_MINUTES);
        }

        if (sentViaSmtp) {
            log.info("[OTP {}] Kode verifikasi dikirim via SMTP ke {} (berlaku {} menit)",
                    purpose, saved.email(), OTP_EXPIRY_MINUTES);
        } else {
            log.info("[OTP {}] Mode fallback lokal untuk {}: {} (berlaku {} menit)",
                    purpose, saved.email(), code, OTP_EXPIRY_MINUTES);
        }

        return new OtpChallenge(
                saved.id(), saved.email(), saved.phone(), saved.purpose(),
                sentViaSmtp ? null : code,
                saved.expiresAt(),
                sentViaSmtp
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void verifyOtp(String email, String purpose, String code) throws SQLException {
        if (otpDao == null) {
            throw new IllegalStateException("Layanan OTP belum tersedia.");
        }
        otpDao.verify(email, purpose, code);
    }

    @Transactional(rollbackFor = Exception.class)
    public void changePassword(User user, String currentPassword, String newPassword) throws SQLException {
        if (user == null) throw new IllegalArgumentException("Akun tidak valid.");
        User latest = userDao.findByEmail(user.email());
        if (latest == null || latest.passwordHash() == null || !passwordEncoder.matches(currentPassword, latest.passwordHash())) {
            throw new IllegalArgumentException("Password saat ini tidak sesuai.");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("Password baru minimal 8 karakter.");
        }
        userDao.updatePassword(user.id(), passwordEncoder.encode(newPassword));
        if (trustedDeviceDao != null) {
            trustedDeviceDao.revokeAllForUser(user.id());
        }
        TrustedDeviceStorage.removeToken(user.email());
    }

    @Transactional(readOnly = true)
    public void validateRegistration(String name, String email, String phone, String password) throws SQLException {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Nama lengkap wajib diisi.");
        if (email == null || !email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
        if (phone == null || phone.trim().length() < 8) throw new IllegalArgumentException("Nomor telepon tidak valid.");
        if (password == null || password.length() < 8) throw new IllegalArgumentException("Password minimal 8 karakter.");
        if (userDao.findByEmail(email) != null) throw new IllegalArgumentException("Email sudah terdaftar.");
    }

    @Transactional(rollbackFor = Exception.class)
    public User register(String name, String email, String phone, String password) throws SQLException {
        validateRegistration(name, email, phone, password);
        return userDao.createCustomer(name, email, phone, passwordEncoder.encode(password));
    }
}
