package id.pandawamotor.dao;

import id.pandawamotor.model.Models.ServiceItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;

@Repository
public class ServiceDao {
    private static final BigDecimal MAX_SERVICE_PRICE = new BigDecimal("9999999999999.99");

    private final JdbcTemplate jdbc;

    @Autowired
    public ServiceDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public List<ServiceItem> findAll(boolean activeOnly) throws SQLException {
        String sql = "SELECT service_id,service_name,description,price,is_active FROM services WHERE (?=0 OR is_active=1) ORDER BY service_name";
        return jdbc.query(sql, (rs, rowNum) -> map(rs), activeOnly ? 1 : 0);
    }

    /** Saves a service and returns the value read back from the database. */
    @Transactional(rollbackFor = Exception.class)
    public ServiceItem save(ServiceItem item) throws SQLException {
        if (item == null) throw new IllegalArgumentException("Data layanan tidak boleh kosong.");
        if (item.name() == null || item.name().isBlank()) throw new IllegalArgumentException("Nama layanan wajib diisi.");
        validatePrice(item.price());

        long savedId = item.id();
        if (item.id() == 0) {
            String sql = "INSERT INTO services(service_name,description,price,is_active) VALUES(?,?,?,?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();
            int inserted = jdbc.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                bindService(ps, item);
                return ps;
            }, keyHolder);
            if (inserted != 1) throw new SQLException("Data layanan baru gagal disimpan.");
            Number key = keyHolder.getKey();
            if (key == null) throw new SQLException("ID layanan baru tidak berhasil dibuat.");
            savedId = key.longValue();
        } else {
            String sql = "UPDATE services SET service_name=?,description=?,price=?,is_active=? WHERE service_id=?";
            jdbc.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql);
                bindService(ps, item);
                ps.setLong(5, item.id());
                return ps;
            });
        }

        ServiceItem persisted = findById(savedId);
        if (persisted == null) throw new SQLException("Data layanan tidak ditemukan setelah proses penyimpanan.");
        if (!samePrice(persisted.price(), item.price())) {
            throw new SQLException("Harga layanan belum tersimpan sesuai nominal yang dimasukkan. Silakan coba kembali.");
        }
        return persisted;
    }

    @Transactional(readOnly = true)
    public ServiceItem findById(long id) throws SQLException {
        String sql = "SELECT service_id,service_name,description,price,is_active FROM services WHERE service_id=?";
        List<ServiceItem> rows = jdbc.query(sql, (rs, rowNum) -> map(rs), id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Transactional(rollbackFor = Exception.class)
    public void setActive(long id, boolean active) throws SQLException {
        int updated = jdbc.update("UPDATE services SET is_active=? WHERE service_id=?", active, id);
        if (updated == 0) {
            Integer exists = jdbc.query(
                    "SELECT 1 FROM services WHERE service_id=?",
                    rs -> rs.next() ? 1 : null,
                    id
            );
            if (exists == null) throw new SQLException("Layanan tidak ditemukan.");
        }
    }

    private void bindService(PreparedStatement ps, ServiceItem item) throws SQLException {
        ps.setString(1, item.name().trim());
        ps.setString(2, item.description() == null ? "" : item.description().trim());
        if (item.price() == null) ps.setNull(3, Types.DECIMAL);
        else ps.setBigDecimal(3, item.price());
        ps.setBoolean(4, item.active());
    }

    private ServiceItem map(ResultSet rs) throws SQLException {
        return new ServiceItem(
                rs.getLong("service_id"),
                rs.getString("service_name"),
                rs.getString("description"),
                rs.getBigDecimal("price"),
                rs.getBoolean("is_active")
        );
    }

    private void validatePrice(BigDecimal price) {
        if (price == null) return;
        if (price.signum() < 0) throw new IllegalArgumentException("Estimasi harga tidak boleh negatif.");
        if (price.compareTo(MAX_SERVICE_PRICE) > 0) {
            throw new IllegalArgumentException("Estimasi harga melebihi batas nominal yang didukung.");
        }
    }

    private boolean samePrice(BigDecimal left, BigDecimal right) {
        if (left == null || right == null) return left == right;
        return left.compareTo(right) == 0;
    }
}
