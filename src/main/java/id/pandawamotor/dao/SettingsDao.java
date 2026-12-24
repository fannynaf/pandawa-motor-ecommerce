package id.pandawamotor.dao;

import id.pandawamotor.config.ConnectionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

/** Stores small operational settings that administrators can change without rebuilding the app. */
@Repository
public class SettingsDao {
    private static final String INSTALLATION_FEE_KEY = "installation_fee";
    /** Default standard sparepart installation fee, editable by the administrator. */
    public static final BigDecimal DEFAULT_INSTALLATION_FEE = new BigDecimal("150000");

    private static volatile SettingsDao activeInstance;
    private final JdbcTemplate jdbc;

    @Autowired
    public SettingsDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        activeInstance = this;
    }

    public SettingsDao() {
        DataSource ds = ConnectionFactory.getDataSource();
        this.jdbc = ds != null ? new JdbcTemplate(ds) : null;
    }

    public static SettingsDao current() {
        SettingsDao active = activeInstance;
        return active != null ? active : new SettingsDao();
    }

    private JdbcTemplate jdbc() throws SQLException {
        if (jdbc != null) return jdbc;
        DataSource ds = ConnectionFactory.getDataSource();
        if (ds == null) throw new SQLException("DataSource Spring Boot belum terinisialisasi.");
        return new JdbcTemplate(ds);
    }

    @Transactional(readOnly = true)
    public String get(String key, String fallback) throws SQLException {
        List<String> rows = jdbc().query(
                "SELECT setting_value FROM app_settings WHERE setting_key=?",
                (rs, rowNum) -> rs.getString(1),
                key
        );
        return rows.isEmpty() || rows.get(0) == null ? fallback : rows.get(0);
    }

    @Transactional(rollbackFor = Exception.class)
    public void put(String key, String value) throws SQLException {
        jdbc().update(
                "INSERT INTO app_settings(setting_key,setting_value) VALUES(?,?) ON DUPLICATE KEY UPDATE setting_value=VALUES(setting_value)",
                key, value
        );
    }

    @Transactional(readOnly = true)
    public BigDecimal productFee(long id, String name) throws SQLException {
        return new BigDecimal(get("install_" + id, defaultFee(name).toPlainString()));
    }

    public static BigDecimal defaultFee(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        return BigDecimal.valueOf(
                n.contains("shock") ? 150000
                        : n.contains("ball joint") || n.contains("tie rod") || n.contains("kampas") ? 100000
                        : n.contains("busi") ? 25000
                        : n.contains("accu") || n.contains("aki") ? 35000
                        : n.contains("filter") || n.contains("oli") ? 30000
                        : n.contains("wiper") ? 15000
                        : 50000
        );
    }

    @Transactional(readOnly = true)
    public BigDecimal getInstallationFee() throws SQLException {
        List<String> rows = jdbc().query(
                "SELECT setting_value FROM app_settings WHERE setting_key=?",
                (rs, rowNum) -> rs.getString(1),
                INSTALLATION_FEE_KEY
        );
        if (rows.isEmpty()) return null;
        String value = rows.get(0);
        return (value == null || value.isBlank()) ? null : new BigDecimal(value);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveInstallationFee(BigDecimal fee) throws SQLException {
        if (fee == null || fee.signum() < 0) {
            throw new IllegalArgumentException("Biaya pemasangan tidak boleh kosong atau negatif.");
        }
        put(INSTALLATION_FEE_KEY, fee.toPlainString());
    }
}
