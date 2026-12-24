package id.pandawamotor.dao;

import id.pandawamotor.model.Models.OtpChallenge;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class OtpDao {
    private static final int MAX_ATTEMPTS = 5;
    private final JdbcTemplate jdbc;

    @Autowired
    public OtpDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(rollbackFor = Exception.class)
    public OtpChallenge createChallenge(String email, String phone, String purpose, String code,
                                        LocalDateTime expiresAt) throws SQLException {
        String normalizedEmail = email.trim().toLowerCase();
        String normalizedPurpose = purpose.trim().toUpperCase();

        // Invalidate any previous active OTP for the same email and purpose
        jdbc.update(
                "UPDATE otp_codes SET used_at=CURRENT_TIMESTAMP WHERE LOWER(email)=? AND purpose=? AND used_at IS NULL",
                normalizedEmail, normalizedPurpose
        );

        String insertSql = "INSERT INTO otp_codes(email,phone,purpose,otp_code,expires_at) VALUES(?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, normalizedEmail);
            ps.setString(2, phone == null ? "" : phone.trim());
            ps.setString(3, normalizedPurpose);
            ps.setString(4, code);
            ps.setTimestamp(5, Timestamp.valueOf(expiresAt));
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        long id = key == null ? 0L : key.longValue();
        return new OtpChallenge(id, normalizedEmail, phone == null ? "" : phone.trim(), normalizedPurpose, code, expiresAt);
    }

    @Transactional(rollbackFor = Exception.class)
    public void verify(String email, String purpose, String inputCode) throws SQLException {
        if (inputCode == null || !inputCode.trim().matches("\\d{6}")) {
            throw new IllegalArgumentException("Masukkan kode OTP 6 digit angka.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        String normalizedPurpose = purpose.trim().toUpperCase();

        record OtpRow(long id, String code, LocalDateTime expiresAt, int attempts) {}
        List<OtpRow> rows = jdbc.query(
                "SELECT otp_id,otp_code,expires_at,attempts FROM otp_codes " +
                        "WHERE LOWER(email)=? AND purpose=? AND used_at IS NULL " +
                        "ORDER BY otp_id DESC LIMIT 1 FOR UPDATE",
                (rs, rowNum) -> new OtpRow(
                        rs.getLong("otp_id"),
                        rs.getString("otp_code"),
                        rs.getTimestamp("expires_at").toLocalDateTime(),
                        rs.getInt("attempts")
                ),
                normalizedEmail, normalizedPurpose
        );

        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Kode OTP tidak ditemukan atau sudah digunakan. Silakan kirim ulang OTP.");
        }

        OtpRow latest = rows.get(0);
        if (latest.expiresAt().isBefore(LocalDateTime.now())) {
            jdbc.update("UPDATE otp_codes SET used_at=CURRENT_TIMESTAMP WHERE otp_id=?", latest.id());
            throw new IllegalArgumentException("Kode OTP sudah kedaluwarsa. Silakan klik Kirim Ulang OTP.");
        }

        if (latest.attempts() >= MAX_ATTEMPTS) {
            jdbc.update("UPDATE otp_codes SET used_at=CURRENT_TIMESTAMP WHERE otp_id=?", latest.id());
            throw new IllegalArgumentException("Terlalu banyak percobaan salah. Silakan klik Kirim Ulang OTP.");
        }

        if (!latest.code().equals(inputCode.trim())) {
            int nextAttempts = latest.attempts() + 1;
            jdbc.update("UPDATE otp_codes SET attempts=? WHERE otp_id=?", nextAttempts, latest.id());
            int remaining = Math.max(0, MAX_ATTEMPTS - nextAttempts);
            if (remaining == 0) {
                jdbc.update("UPDATE otp_codes SET used_at=CURRENT_TIMESTAMP WHERE otp_id=?", latest.id());
                throw new IllegalArgumentException("Kode OTP salah dan batas percobaan habis. Silakan kirim ulang OTP.");
            }
            throw new IllegalArgumentException("Kode OTP tidak sesuai. Sisa percobaan: " + remaining + " kali.");
        }

        jdbc.update("UPDATE otp_codes SET used_at=CURRENT_TIMESTAMP WHERE otp_id=?", latest.id());
    }
}
