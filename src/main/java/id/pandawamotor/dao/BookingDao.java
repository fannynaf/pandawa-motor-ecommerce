package id.pandawamotor.dao;

import id.pandawamotor.model.Models.Booking;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Repository
public class BookingDao {
    private final JdbcTemplate jdbc;

    @Autowired
    public BookingDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(rollbackFor = Exception.class)
    public void create(long customerId, long serviceId, String brand, String model, String plate,
                       LocalDate date, LocalTime time, String complaint) throws SQLException {
        String code = "SV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String sql = "INSERT INTO service_bookings(booking_code,customer_id,service_id,estimated_price,vehicle_brand,vehicle_model,plate_number,booking_date,booking_time,complaint,status) " +
                "SELECT ?,?,service_id,price,?,?,?,?,?,?,'MENUNGGU KONFIRMASI' FROM services WHERE service_id=? AND is_active=1";
        int inserted = jdbc.update(
                sql,
                code, customerId, brand, model, plate,
                Date.valueOf(date), Time.valueOf(time), complaint, serviceId
        );
        if (inserted == 0) throw new SQLException("Layanan sudah tidak tersedia.");
    }

    @Transactional(readOnly = true)
    public List<Booking> findAll(Long customerId) throws SQLException {
        String sql = "SELECT b.booking_id,b.booking_code,u.full_name,u.phone,b.vehicle_brand,b.vehicle_model,b.plate_number,s.service_name,b.estimated_price,b.booking_date,b.booking_time,b.complaint,b.status " +
                "FROM service_bookings b JOIN customers c ON c.customer_id=b.customer_id JOIN users u ON u.user_id=c.user_id JOIN services s ON s.service_id=b.service_id " +
                (customerId == null ? "" : "WHERE b.customer_id=? ") + "ORDER BY b.booking_date DESC,b.booking_time DESC";
        return customerId == null
                ? jdbc.query(sql, (rs, rowNum) -> mapBooking(rs))
                : jdbc.query(sql, (rs, rowNum) -> mapBooking(rs), customerId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(long bookingId, String status) throws SQLException {
        String sql = "UPDATE service_bookings SET status=? WHERE booking_id=? AND (" +
                "status=? OR " +
                "(status='MENUNGGU KONFIRMASI' AND ? IN ('DIKONFIRMASI','DIBATALKAN')) OR " +
                "(status='DIKONFIRMASI' AND ? IN ('SEDANG DIKERJAKAN','DIBATALKAN')) OR " +
                "(status='SEDANG DIKERJAKAN' AND ? IN ('SELESAI','DIBATALKAN'))" +
                ")";
        int updated = jdbc.update(sql, status, bookingId, status, status, status, status);
        if (updated == 0) throw new SQLException("Booking tidak ditemukan atau perubahan status tidak valid.");
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        return new Booking(
                rs.getLong(1),
                rs.getString(2),
                rs.getString(3),
                rs.getString(4),
                rs.getString(5),
                rs.getString(6),
                rs.getString(7),
                rs.getString(8),
                rs.getBigDecimal(9),
                rs.getDate(10).toLocalDate(),
                rs.getTime(11).toLocalTime(),
                rs.getString(12),
                rs.getString(13)
        );
    }
}
