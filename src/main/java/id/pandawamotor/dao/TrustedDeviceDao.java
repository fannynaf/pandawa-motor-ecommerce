package id.pandawamotor.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Repository
public class TrustedDeviceDao {
    private final JdbcTemplate jdbc;

    @Autowired
    public TrustedDeviceDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveToken(long userId, String tokenHash, String deviceName, LocalDateTime expiresAt) {
        jdbc.update(
                "INSERT INTO trusted_devices(user_id, token_hash, device_name, expires_at, last_used_at, revoked) " +
                "VALUES(?, ?, ?, ?, CURRENT_TIMESTAMP, 0)",
                userId,
                tokenHash,
                deviceName == null ? "Desktop" : deviceName.trim(),
                Timestamp.valueOf(expiresAt)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean validateAndTouch(long userId, String tokenHash) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM trusted_devices " +
                "WHERE user_id=? AND token_hash=? AND revoked=0 AND expires_at > CURRENT_TIMESTAMP",
                Integer.class, userId, tokenHash
        );
        if (count != null && count > 0) {
            jdbc.update(
                    "UPDATE trusted_devices SET last_used_at=CURRENT_TIMESTAMP WHERE user_id=? AND token_hash=?",
                    userId, tokenHash
            );
            return true;
        }
        return false;
    }

    @Transactional(rollbackFor = Exception.class)
    public void revokeByHash(long userId, String tokenHash) {
        jdbc.update(
                "UPDATE trusted_devices SET revoked=1 WHERE user_id=? AND token_hash=?",
                userId, tokenHash
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void revokeAllForUser(long userId) {
        jdbc.update("UPDATE trusted_devices SET revoked=1 WHERE user_id=?", userId);
    }
}
