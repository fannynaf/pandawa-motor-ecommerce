package id.pandawamotor.dao;

import id.pandawamotor.model.Models.StockMovement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.List;

@Repository
public class StockMovementDao {
    private final JdbcTemplate jdbc;

    @Autowired
    public StockMovementDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public List<StockMovement> findRecent(int limit) throws SQLException {
        int safeLimit = Math.max(1, Math.min(limit, 500));
        String sql = "SELECT sm.movement_id,p.product_code,p.product_name,sm.movement_type,sm.quantity,sm.reference_code,sm.notes,sm.created_at " +
                "FROM stock_movements sm JOIN products p ON p.product_id=sm.product_id ORDER BY sm.created_at DESC LIMIT " + safeLimit;
        return jdbc.query(sql, (rs, rowNum) -> new StockMovement(
                rs.getLong(1),
                rs.getString(2),
                rs.getString(3),
                rs.getString(4),
                rs.getInt(5),
                rs.getString(6),
                rs.getString(7),
                rs.getTimestamp(8).toLocalDateTime()
        ));
    }
}
