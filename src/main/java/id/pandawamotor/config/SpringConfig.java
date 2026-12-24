package id.pandawamotor.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

/**
 * Spring Boot backend configuration: manages HikariCP connection pooling,
 * Spring JDBC, declarative transactions (@Transactional), and Spring Security BCrypt.
 */
@Configuration
@EnableTransactionManagement
public class SpringConfig {

    @Bean
    public DataSource dataSource(Environment env) {
        String defaultUrl = env.getProperty(
                "spring.datasource.url",
                "jdbc:mysql://localhost:3306/pandawa_motor_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta"
        );
        String defaultUser = env.getProperty("spring.datasource.username", "root");
        String defaultPass = env.getProperty("spring.datasource.password", "");

        HikariConfig config = new HikariConfig();
        config.setPoolName(env.getProperty("spring.datasource.hikari.pool-name", "PandawaHikariPool"));
        config.setDriverClassName(env.getProperty("spring.datasource.driver-class-name", "com.mysql.cj.jdbc.Driver"));
        config.setJdbcUrl(AppConfig.get("db.url", defaultUrl));
        config.setUsername(AppConfig.get("db.username", defaultUser));
        config.setPassword(AppConfig.get("db.password", defaultPass));

        // Do not crash desktop startup when MySQL is offline so PublicHomeFrame can open in Demo Mode
        config.setInitializationFailTimeout(
                env.getProperty("spring.datasource.hikari.initialization-fail-timeout", Long.class, -1L));
        config.setConnectionTimeout(
                env.getProperty("spring.datasource.hikari.connection-timeout", Long.class, 2500L));
        config.setMaximumPoolSize(
                env.getProperty("spring.datasource.hikari.maximum-pool-size", Integer.class, 10));
        config.setMinimumIdle(
                env.getProperty("spring.datasource.hikari.minimum-idle", Integer.class, 1));

        HikariDataSource dataSource = new HikariDataSource(config);
        ConnectionFactory.setDataSource(dataSource);
        return dataSource;
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
