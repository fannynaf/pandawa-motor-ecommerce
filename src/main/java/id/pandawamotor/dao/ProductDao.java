package id.pandawamotor.dao;

import id.pandawamotor.model.Models.Product;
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
import java.util.List;

@Repository
public class ProductDao {
    private final JdbcTemplate jdbc;

    @Autowired
    public ProductDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public List<Product> findAll(boolean activeOnly, String keyword, String category) throws SQLException {
        String sql = "SELECT p.product_id,p.product_code,p.product_name,pc.category_name,p.description,p.price,p.stock,p.image_path,p.is_active " +
                "FROM products p JOIN product_categories pc ON pc.category_id=p.category_id " +
                "WHERE (?=0 OR p.is_active=1) AND (?='' OR p.product_name LIKE ? OR p.product_code LIKE ?) " +
                "AND (?='Semua Kategori' OR pc.category_name=?) ORDER BY p.product_name";
        String q = keyword == null ? "" : keyword.trim();
        String like = "%" + q + "%";
        String cat = category == null || category.isBlank() ? "Semua Kategori" : category;
        return jdbc.query(sql, (rs, rowNum) -> map(rs), activeOnly ? 1 : 0, q, like, like, cat, cat);
    }

    @Transactional(readOnly = true)
    public Product findById(long id) throws SQLException {
        String sql = "SELECT p.product_id,p.product_code,p.product_name,pc.category_name,p.description,p.price,p.stock,p.image_path,p.is_active " +
                "FROM products p JOIN product_categories pc ON pc.category_id=p.category_id WHERE p.product_id=?";
        List<Product> rows = jdbc.query(sql, (rs, rowNum) -> map(rs), id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Transactional(readOnly = true)
    public List<String> categories() throws SQLException {
        return jdbc.query(
                "SELECT category_name FROM product_categories ORDER BY category_name",
                (rs, rowNum) -> rs.getString(1)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(Product product) throws SQLException {
        try {
            long categoryId = ensureCategory(product.category());
            if (product.id() == 0) {
                String sql = "INSERT INTO products(product_code,product_name,category_id,description,price,stock,image_path,is_active) VALUES(?,?,?,?,?,?,?,?)";
                KeyHolder keyHolder = new GeneratedKeyHolder();
                jdbc.update(connection -> {
                    PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                    bind(ps, product, categoryId);
                    return ps;
                }, keyHolder);
                Number key = keyHolder.getKey();
                if (key == null) throw new SQLException("Gagal menyimpan produk.");
                if (product.stock() > 0) {
                    recordMovement(key.longValue(), "INITIAL", product.stock(), product.code(), "Stok awal produk");
                }
            } else {
                List<Integer> existingStock = jdbc.query(
                        "SELECT stock FROM products WHERE product_id=? FOR UPDATE",
                        (rs, rowNum) -> rs.getInt(1),
                        product.id()
                );
                if (existingStock.isEmpty()) throw new SQLException("Produk tidak ditemukan.");
                int oldStock = existingStock.get(0);

                String sql = "UPDATE products SET product_code=?,product_name=?,category_id=?,description=?,price=?,stock=?,image_path=?,is_active=? WHERE product_id=?";
                jdbc.update(
                        sql,
                        product.code(), product.name(), categoryId, product.description(),
                        product.price(), product.stock(), product.imagePath(), product.active(),
                        product.id()
                );
                int delta = product.stock() - oldStock;
                if (delta != 0) {
                    recordMovement(
                            product.id(),
                            delta > 0 ? "ADJUSTMENT_IN" : "ADJUSTMENT_OUT",
                            Math.abs(delta),
                            product.code(),
                            "Penyesuaian stok oleh admin"
                    );
                }
            }
        } catch (DuplicateKeyException ex) {
            throw new SQLException("Kode produk sudah digunakan. Gunakan kode produk yang berbeda.", ex);
        }
    }

    /**
     * Sets the absolute stock quantity and records the adjustment in stock_movements.
     * The product row is locked inside a Spring @Transactional boundary.
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStock(long productId, int newStock, String reason) throws SQLException {
        if (newStock < 0) throw new IllegalArgumentException("Stok tidak boleh negatif.");
        if (newStock > 1_000_000) throw new IllegalArgumentException("Stok melebihi batas 1.000.000 unit.");

        record LockedProduct(String code, int stock) {}
        List<LockedProduct> locked = jdbc.query(
                "SELECT product_code,stock FROM products WHERE product_id=? FOR UPDATE",
                (rs, rowNum) -> new LockedProduct(rs.getString("product_code"), rs.getInt("stock")),
                productId
        );
        if (locked.isEmpty()) throw new SQLException("Produk tidak ditemukan.");

        int oldStock = locked.get(0).stock();
        String code = locked.get(0).code();
        int delta = newStock - oldStock;
        if (delta != 0) {
            int updated = jdbc.update("UPDATE products SET stock=? WHERE product_id=?", newStock, productId);
            if (updated != 1) throw new SQLException("Stok produk gagal diperbarui.");
            String note = "Stok diubah dari " + oldStock + " menjadi " + newStock + " unit";
            if (reason != null && !reason.isBlank()) note += ". " + reason.trim();
            recordMovement(
                    productId,
                    delta > 0 ? "ADJUSTMENT_IN" : "ADJUSTMENT_OUT",
                    Math.abs(delta),
                    code,
                    note
            );
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void setActive(long id, boolean active) throws SQLException {
        jdbc.update("UPDATE products SET is_active=? WHERE product_id=?", active, id);
    }

    @Transactional(readOnly = true)
    public List<Product> lowStock(int threshold) throws SQLException {
        String sql = "SELECT p.product_id,p.product_code,p.product_name,pc.category_name,p.description,p.price,p.stock,p.image_path,p.is_active " +
                "FROM products p JOIN product_categories pc ON pc.category_id=p.category_id WHERE p.is_active=1 AND p.stock<=? ORDER BY p.stock";
        return jdbc.query(sql, (rs, rowNum) -> map(rs), threshold);
    }

    private void recordMovement(long productId, String type, int quantity, String reference, String notes) {
        jdbc.update(
                "INSERT INTO stock_movements(product_id,movement_type,quantity,reference_code,notes) VALUES(?,?,?,?,?)",
                productId, type, quantity, reference, notes
        );
    }

    private long ensureCategory(String name) throws SQLException {
        String trimmed = name.trim();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO product_categories(category_name) VALUES(?) ON DUPLICATE KEY UPDATE category_id=LAST_INSERT_ID(category_id)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, trimmed);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key != null) return key.longValue();

        List<Long> rows = jdbc.query(
                "SELECT category_id FROM product_categories WHERE category_name=?",
                (rs, rowNum) -> rs.getLong(1),
                trimmed
        );
        if (!rows.isEmpty()) return rows.get(0);
        throw new SQLException("Kategori produk tidak ditemukan.");
    }

    private void bind(PreparedStatement ps, Product p, long categoryId) throws SQLException {
        ps.setString(1, p.code());
        ps.setString(2, p.name());
        ps.setLong(3, categoryId);
        ps.setString(4, p.description());
        ps.setBigDecimal(5, p.price());
        ps.setInt(6, p.stock());
        ps.setString(7, p.imagePath());
        ps.setBoolean(8, p.active());
    }

    private Product map(ResultSet rs) throws SQLException {
        return new Product(
                rs.getLong("product_id"),
                rs.getString("product_code"),
                rs.getString("product_name"),
                rs.getString("category_name"),
                rs.getString("description"),
                rs.getBigDecimal("price"),
                rs.getInt("stock"),
                rs.getString("image_path"),
                rs.getBoolean("is_active")
        );
    }
}
