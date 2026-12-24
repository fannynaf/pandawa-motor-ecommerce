package id.pandawamotor.config;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Bridges legacy connection checks (e.g. LoginFrame status indicator)
 * with the Spring Boot-managed HikariCP DataSource.
 */
public final class ConnectionFactory {
    private static volatile DataSource dataSource;

    private ConnectionFactory() {}

    public static void setDataSource(DataSource ds) {
        dataSource = ds;
    }

    public static DataSource getDataSource() {
        return dataSource;
    }

    public static Connection getConnection() throws SQLException {
        DataSource ds = dataSource;
        if (ds != null) {
            return ds.getConnection();
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL JDBC Driver tidak ditemukan. Jalankan project melalui Maven.", ex);
        }
        return DriverManager.getConnection(AppConfig.dbUrl(), AppConfig.dbUser(), AppConfig.dbPassword());
    }

    public static boolean isAvailable() {
        try (Connection ignored = getConnection()) {
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
