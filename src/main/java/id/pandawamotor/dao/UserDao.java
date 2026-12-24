package id.pandawamotor.dao;

import id.pandawamotor.model.Models.CustomerRow;
import id.pandawamotor.model.Models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

@Repository
public class UserDao {
    private final JdbcTemplate jdbc;

    @Autowired
    public UserDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT u.user_id,u.full_name,u.email,u.phone,u.role,u.password_hash,c.customer_id " +
                "FROM users u LEFT JOIN customers c ON c.user_id=u.user_id WHERE LOWER(u.email)=LOWER(?) LIMIT 1";
        List<User> rows = jdbc.query(sql, (rs, rowNum) -> mapUser(rs), email.trim());
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Transactional(rollbackFor = Exception.class)
    public void createAdminIfMissing(String name, String email, String phone, String passwordHash) throws SQLException {
        if (findByEmail(email) != null) return;
        jdbc.update(
                "INSERT INTO users(full_name,email,phone,password_hash,role) VALUES(?,?,?,?,'ADMIN')",
                name, email, phone, passwordHash
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public User createCustomer(String name, String email, String phone, String passwordHash) throws SQLException {
        String userSql = "INSERT INTO users(full_name,email,phone,password_hash,role) VALUES(?,?,?,?,'CUSTOMER')";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name.trim());
            ps.setString(2, email.trim());
            ps.setString(3, phone.trim());
            ps.setString(4, passwordHash);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) throw new SQLException("Gagal membuat akun.");
        jdbc.update("INSERT INTO customers(user_id) VALUES(?)", key.longValue());
        return findByEmail(email);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(long userId, String passwordHash) throws SQLException {
        int updated = jdbc.update("UPDATE users SET password_hash=? WHERE user_id=?", passwordHash, userId);
        if (updated != 1) throw new SQLException("Akun tidak ditemukan.");
    }

    @Transactional(readOnly = true)
    public List<CustomerRow> findCustomers(String keyword) throws SQLException {
        String sql = "SELECT c.customer_id,u.full_name,u.email,u.phone,c.created_at FROM customers c " +
                "JOIN users u ON u.user_id=c.user_id WHERE (?='' OR u.full_name LIKE ? OR u.email LIKE ? OR u.phone LIKE ?) " +
                "ORDER BY c.created_at DESC";
        String q = keyword == null ? "" : keyword.trim();
        String like = "%" + q + "%";
        return jdbc.query(
                sql,
                (rs, rowNum) -> new CustomerRow(
                        rs.getLong(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getTimestamp(5).toLocalDateTime()
                ),
                q, like, like, like
        );
    }

    private User mapUser(ResultSet rs) throws SQLException {
        long customer = rs.getLong("customer_id");
        Long customerId = rs.wasNull() ? null : customer;
        return new User(
                rs.getLong("user_id"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("role"),
                rs.getString("password_hash"),
                customerId
        );
    }
}
