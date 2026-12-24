package id.pandawamotor.config;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Spring-managed idempotent compatibility migration for existing MySQL installations.
 */
@Component
public class SchemaMigrator {
    private final JdbcTemplate jdbc;

    public SchemaMigrator(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void runMigrations() {
        if (tableExists("services") && !columnExists("services", "price")) {
            jdbc.execute("ALTER TABLE services ADD COLUMN price DECIMAL(15,2) NULL AFTER description");
        } else if (columnExists("services", "price") && !columnTypeContains("services", "price", "decimal(15,2)")) {
            jdbc.execute("ALTER TABLE services MODIFY price DECIMAL(15,2) NULL");
        }

        if (tableExists("service_bookings") && !columnExists("service_bookings", "estimated_price")) {
            jdbc.execute("ALTER TABLE service_bookings ADD COLUMN estimated_price DECIMAL(15,2) NULL AFTER service_id");
        }

        if (tableExists("orders") && !columnExists("orders", "installation_requested")) {
            jdbc.execute("ALTER TABLE orders ADD COLUMN installation_requested TINYINT(1) NOT NULL DEFAULT 0 AFTER payment_method");
        }
        if (tableExists("orders") && !columnExists("orders", "installation_fee")) {
            jdbc.execute("ALTER TABLE orders ADD COLUMN installation_fee DECIMAL(15,2) NOT NULL DEFAULT 0 AFTER installation_requested");
        }
        if (tableExists("orders") && !columnExists("orders", "payment_proof_path")) {
            jdbc.execute("ALTER TABLE orders ADD COLUMN payment_proof_path VARCHAR(500) NULL AFTER payment_status");
        }
        if (tableExists("orders") && !columnTypeContains("orders", "payment_status", "MENUNGGU VERIFIKASI")) {
            jdbc.execute("ALTER TABLE orders MODIFY payment_status ENUM('BELUM DIBAYAR','MENUNGGU VERIFIKASI','LUNAS') NOT NULL DEFAULT 'BELUM DIBAYAR'");
        }
        if (!tableExists("app_settings")) {
            jdbc.execute("CREATE TABLE app_settings (setting_key VARCHAR(80) PRIMARY KEY, setting_value VARCHAR(255) NOT NULL, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP) ENGINE=InnoDB");
        }
        if (tableExists("order_items") && !columnExists("order_items", "installed_quantity")) {
            jdbc.execute("ALTER TABLE order_items ADD COLUMN installed_quantity INT NOT NULL DEFAULT 0");
        }
        if (tableExists("order_items") && !columnExists("order_items", "installation_unit_fee")) {
            jdbc.execute("ALTER TABLE order_items ADD COLUMN installation_unit_fee DECIMAL(15,2) NOT NULL DEFAULT 0");
        }
        if (tableExists("orders") && !columnTypeContains("orders", "payment_status", "DITOLAK")) {
            jdbc.execute("ALTER TABLE orders MODIFY payment_status ENUM('BELUM DIBAYAR','MENUNGGU VERIFIKASI','LUNAS','DITOLAK') NOT NULL DEFAULT 'BELUM DIBAYAR'");
        }

        if (!tableExists("otp_codes")) {
            jdbc.execute("CREATE TABLE otp_codes (" +
                    "otp_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, " +
                    "email VARCHAR(160) NOT NULL, " +
                    "phone VARCHAR(30) NULL, " +
                    "purpose ENUM('LOGIN','REGISTER') NOT NULL DEFAULT 'LOGIN', " +
                    "otp_code VARCHAR(10) NOT NULL, " +
                    "expires_at TIMESTAMP NOT NULL, " +
                    "used_at TIMESTAMP NULL, " +
                    "attempts INT NOT NULL DEFAULT 0, " +
                    "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                    "INDEX idx_otp_email_purpose (email, purpose, created_at)" +
                    ") ENGINE=InnoDB");
        }

        if (!tableExists("customer_vehicles")) {
            jdbc.execute("CREATE TABLE customer_vehicles (" +
                    "vehicle_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, " +
                    "customer_id BIGINT UNSIGNED NOT NULL, " +
                    "vehicle_brand VARCHAR(80) NOT NULL, " +
                    "vehicle_model VARCHAR(100) NOT NULL, " +
                    "plate_number VARCHAR(20) NOT NULL, " +
                    "vehicle_year SMALLINT UNSIGNED NULL, " +
                    "vehicle_color VARCHAR(40) NULL, " +
                    "notes VARCHAR(255) NULL, " +
                    "photo_path VARCHAR(500) NULL, " +
                    "is_default TINYINT(1) NOT NULL DEFAULT 0, " +
                    "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                    "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                    "CONSTRAINT fk_customer_vehicles_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE, " +
                    "CONSTRAINT uq_customer_vehicle_plate UNIQUE (customer_id, plate_number), " +
                    "INDEX idx_customer_vehicles_customer (customer_id)" +
                    ") ENGINE=InnoDB");
        }

        if (!tableExists("trusted_devices")) {
            jdbc.execute("CREATE TABLE trusted_devices (" +
                    "trusted_device_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, " +
                    "user_id BIGINT UNSIGNED NOT NULL, " +
                    "token_hash CHAR(64) NOT NULL UNIQUE, " +
                    "device_name VARCHAR(160) NULL, " +
                    "expires_at TIMESTAMP NOT NULL, " +
                    "last_used_at TIMESTAMP NULL, " +
                    "revoked TINYINT(1) NOT NULL DEFAULT 0, " +
                    "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                    "INDEX idx_trusted_devices_user (user_id, revoked, expires_at), " +
                    "CONSTRAINT fk_trusted_devices_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE" +
                    ") ENGINE=InnoDB");
        }

        // Preserve an administrator's existing tariff. Seed Rp150.000 only when no tariff exists.
        jdbc.update("INSERT IGNORE INTO app_settings(setting_key,setting_value) VALUES('installation_fee','150000')");
    }

    private boolean columnTypeContains(String table, String column, String expected) {
        String sql = "SELECT column_type FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name=? AND column_name=?";
        return jdbc.query(sql, rs -> {
            if (!rs.next()) return false;
            String type = rs.getString(1);
            return type != null && type.toUpperCase(Locale.ROOT).contains(expected.toUpperCase(Locale.ROOT));
        }, table, column);
    }

    private boolean tableExists(String table) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name=?",
                Integer.class, table);
        return count != null && count > 0;
    }

    private boolean columnExists(String table, String column) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name=? AND column_name=?",
                Integer.class, table, column);
        return count != null && count > 0;
    }
}
