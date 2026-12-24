package id.pandawamotor.dao;

import id.pandawamotor.model.Models.CustomerVehicle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;
import java.util.Locale;

@Repository
public class CustomerVehicleDao {
    private final JdbcTemplate jdbc;

    @Autowired
    public CustomerVehicleDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public List<CustomerVehicle> findByCustomer(long customerId) throws SQLException {
        String sql = "SELECT vehicle_id,customer_id,vehicle_brand,vehicle_model,plate_number,vehicle_year,vehicle_color,notes,photo_path,is_default " +
                "FROM customer_vehicles WHERE customer_id=? ORDER BY is_default DESC, updated_at DESC, vehicle_id DESC";
        return jdbc.query(sql, (rs, rowNum) -> map(rs), customerId);
    }

    @Transactional(readOnly = true)
    public CustomerVehicle findById(long vehicleId, long customerId) throws SQLException {
        String sql = "SELECT vehicle_id,customer_id,vehicle_brand,vehicle_model,plate_number,vehicle_year,vehicle_color,notes,photo_path,is_default " +
                "FROM customer_vehicles WHERE vehicle_id=? AND customer_id=? LIMIT 1";
        List<CustomerVehicle> rows = jdbc.query(sql, (rs, rowNum) -> map(rs), vehicleId, customerId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomerVehicle save(CustomerVehicle vehicle) throws SQLException {
        if (vehicle.brand() == null || vehicle.brand().isBlank()) {
            throw new IllegalArgumentException("Merek kendaraan wajib diisi.");
        }
        if (vehicle.model() == null || vehicle.model().isBlank()) {
            throw new IllegalArgumentException("Model kendaraan wajib diisi.");
        }
        if (vehicle.plateNumber() == null || vehicle.plateNumber().isBlank()) {
            throw new IllegalArgumentException("Nomor polisi wajib diisi.");
        }

        String brand = vehicle.brand().trim();
        String model = vehicle.model().trim();
        String plate = normalizePlate(vehicle.plateNumber());
        String color = vehicle.color() == null || vehicle.color().isBlank() ? null : vehicle.color().trim();
        String notes = vehicle.notes() == null || vehicle.notes().isBlank() ? null : vehicle.notes().trim();
        String photo = vehicle.photoPath() == null || vehicle.photoPath().isBlank() ? null : vehicle.photoPath().trim();

        boolean makeDefault = vehicle.isDefault();
        if (!makeDefault) {
            Integer existingCount = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM customer_vehicles WHERE customer_id=?",
                    Integer.class, vehicle.customerId()
            );
            if (existingCount == null || existingCount == 0) {
                makeDefault = true;
            }
        }

        try {
            if (makeDefault) {
                jdbc.update("UPDATE customer_vehicles SET is_default=0 WHERE customer_id=?", vehicle.customerId());
            }

            if (vehicle.id() == 0) {
                String sql = "INSERT INTO customer_vehicles(customer_id,vehicle_brand,vehicle_model,plate_number,vehicle_year,vehicle_color,notes,photo_path,is_default) " +
                        "VALUES(?,?,?,?,?,?,?,?,?)";
                boolean finalDefault = makeDefault;
                KeyHolder keyHolder = new GeneratedKeyHolder();
                jdbc.update(connection -> {
                    PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                    ps.setLong(1, vehicle.customerId());
                    ps.setString(2, brand);
                    ps.setString(3, model);
                    ps.setString(4, plate);
                    if (vehicle.year() == null) ps.setNull(5, Types.SMALLINT);
                    else ps.setInt(5, vehicle.year());
                    ps.setString(6, color);
                    ps.setString(7, notes);
                    ps.setString(8, photo);
                    ps.setBoolean(9, finalDefault);
                    return ps;
                }, keyHolder);
                Number key = keyHolder.getKey();
                if (key == null) throw new SQLException("Gagal menyimpan data kendaraan.");
                return findById(key.longValue(), vehicle.customerId());
            } else {
                String sql = "UPDATE customer_vehicles SET vehicle_brand=?,vehicle_model=?,plate_number=?,vehicle_year=?,vehicle_color=?,notes=?,photo_path=?,is_default=? " +
                        "WHERE vehicle_id=? AND customer_id=?";
                int updated = jdbc.update(
                        sql, brand, model, plate, vehicle.year(), color, notes, photo, makeDefault,
                        vehicle.id(), vehicle.customerId()
                );
                if (updated != 1) throw new SQLException("Data kendaraan tidak ditemukan.");
                return findById(vehicle.id(), vehicle.customerId());
            }
        } catch (DuplicateKeyException ex) {
            throw new SQLException("Nomor polisi " + plate + " sudah terdaftar di galeri mobil Anda.", ex);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void upsertFromBooking(long customerId, String brand, String model, String plateNumber) throws SQLException {
        String plate = normalizePlate(plateNumber);
        List<Long> existing = jdbc.query(
                "SELECT vehicle_id FROM customer_vehicles WHERE customer_id=? AND plate_number=? LIMIT 1",
                (rs, rowNum) -> rs.getLong(1),
                customerId, plate
        );
        if (!existing.isEmpty()) {
            jdbc.update(
                    "UPDATE customer_vehicles SET vehicle_brand=?, vehicle_model=? WHERE vehicle_id=? AND customer_id=?",
                    brand.trim(), model.trim(), existing.get(0), customerId
            );
            return;
        }
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM customer_vehicles WHERE customer_id=?",
                Integer.class, customerId
        );
        boolean isDefault = count == null || count == 0;
        jdbc.update(
                "INSERT INTO customer_vehicles(customer_id,vehicle_brand,vehicle_model,plate_number,is_default) VALUES(?,?,?,?,?)",
                customerId, brand.trim(), model.trim(), plate, isDefault
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void setDefault(long vehicleId, long customerId) throws SQLException {
        jdbc.update("UPDATE customer_vehicles SET is_default=0 WHERE customer_id=?", customerId);
        int updated = jdbc.update(
                "UPDATE customer_vehicles SET is_default=1 WHERE vehicle_id=? AND customer_id=?",
                vehicleId, customerId
        );
        if (updated != 1) throw new SQLException("Data kendaraan tidak ditemukan.");
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(long vehicleId, long customerId) throws SQLException {
        int deleted = jdbc.update(
                "DELETE FROM customer_vehicles WHERE vehicle_id=? AND customer_id=?",
                vehicleId, customerId
        );
        if (deleted != 1) throw new SQLException("Data kendaraan tidak ditemukan.");

        Integer defaultCount = jdbc.queryForObject(
                "SELECT COUNT(*) FROM customer_vehicles WHERE customer_id=? AND is_default=1",
                Integer.class, customerId
        );
        if (defaultCount == null || defaultCount == 0) {
            List<Long> remaining = jdbc.query(
                    "SELECT vehicle_id FROM customer_vehicles WHERE customer_id=? ORDER BY updated_at DESC LIMIT 1",
                    (rs, rowNum) -> rs.getLong(1),
                    customerId
            );
            if (!remaining.isEmpty()) {
                jdbc.update("UPDATE customer_vehicles SET is_default=1 WHERE vehicle_id=?", remaining.get(0));
            }
        }
    }

    public static String normalizePlate(String plate) {
        if (plate == null) return "";
        return plate.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
    }

    private CustomerVehicle map(ResultSet rs) throws SQLException {
        int rawYear = rs.getInt("vehicle_year");
        Integer year = rs.wasNull() ? null : rawYear;
        return new CustomerVehicle(
                rs.getLong("vehicle_id"),
                rs.getLong("customer_id"),
                rs.getString("vehicle_brand"),
                rs.getString("vehicle_model"),
                rs.getString("plate_number"),
                year,
                rs.getString("vehicle_color"),
                rs.getString("notes"),
                rs.getString("photo_path"),
                rs.getBoolean("is_default")
        );
    }
}
