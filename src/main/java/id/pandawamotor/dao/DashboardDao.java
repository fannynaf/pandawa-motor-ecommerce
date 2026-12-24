package id.pandawamotor.dao;

import id.pandawamotor.model.Models.DashboardStats;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;

@Repository
public class DashboardDao {
    private final JdbcTemplate jdbc;

    @Autowired
    public DashboardDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public DashboardStats getStats() throws SQLException {
        String sql = "SELECT " +
                "(SELECT COUNT(*) FROM products WHERE is_active=1) product_count," +
                "(SELECT COUNT(*) FROM customers) customer_count," +
                "(SELECT COUNT(*) FROM orders) order_count," +
                "(SELECT COUNT(*) FROM service_bookings) booking_count," +
                "(SELECT COALESCE(SUM(total_amount),0) FROM orders WHERE payment_status='LUNAS') revenue," +
                "(SELECT COUNT(*) FROM products WHERE is_active=1 AND stock<=5) low_stock_count";
        return jdbc.queryForObject(sql, (rs, rowNum) -> new DashboardStats(
                rs.getLong("product_count"),
                rs.getLong("customer_count"),
                rs.getLong("order_count"),
                rs.getLong("booking_count"),
                rs.getBigDecimal("revenue"),
                rs.getLong("low_stock_count")
        ));
    }

    /** Monthly confirmed revenue for the last N calendar months, including zero-sales months. */
    @Transactional(readOnly = true)
    public Map<YearMonth, BigDecimal> getMonthlyRevenue(int months) throws SQLException {
        int count = Math.max(1, Math.min(months, 24));
        YearMonth current = YearMonth.now();
        YearMonth first = current.minusMonths(count - 1L);
        Map<YearMonth, BigDecimal> result = new LinkedHashMap<>();
        for (int i = 0; i < count; i++) {
            result.put(first.plusMonths(i), BigDecimal.ZERO);
        }
        String sql = "SELECT YEAR(order_date) sales_year, MONTH(order_date) sales_month, " +
                "COALESCE(SUM(total_amount),0) revenue FROM orders " +
                "WHERE payment_status='LUNAS' AND order_date>=? AND order_date<? " +
                "GROUP BY YEAR(order_date), MONTH(order_date) ORDER BY sales_year, sales_month";
        LocalDate start = first.atDay(1);
        LocalDate end = current.plusMonths(1).atDay(1);
        jdbc.query(
                sql,
                rs -> {
                    YearMonth month = YearMonth.of(rs.getInt("sales_year"), rs.getInt("sales_month"));
                    if (result.containsKey(month)) {
                        result.put(month, rs.getBigDecimal("revenue"));
                    }
                },
                Timestamp.valueOf(start.atStartOfDay()),
                Timestamp.valueOf(end.atStartOfDay())
        );
        return result;
    }
}
