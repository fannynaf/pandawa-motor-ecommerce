package id.pandawamotor.dao;

import id.pandawamotor.model.Models.CartItem;
import id.pandawamotor.model.Models.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

@Repository
public class CartDao {
    private final JdbcTemplate jdbc;

    @Autowired
    public CartDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public List<CartItem> findItems(long customerId) throws SQLException {
        String sql = "SELECT p.product_id,p.product_code,p.product_name,pc.category_name,p.description,p.price,p.stock,p.image_path,p.is_active,ci.quantity " +
                "FROM carts ca JOIN cart_items ci ON ci.cart_id=ca.cart_id JOIN products p ON p.product_id=ci.product_id " +
                "JOIN product_categories pc ON pc.category_id=p.category_id WHERE ca.customer_id=? AND ca.status='ACTIVE' ORDER BY ci.created_at";
        return jdbc.query(sql, (rs, rowNum) -> {
            Product p = new Product(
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
            return new CartItem(p, rs.getInt("quantity"));
        }, customerId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void add(long customerId, long productId, int quantity) throws SQLException {
        if (quantity < 1) throw new SQLException("Jumlah produk harus minimal satu.");
        long cartId = activeCart(customerId, true);

        List<Integer> stocks = jdbc.query(
                "SELECT stock FROM products WHERE product_id=? AND is_active=1 FOR UPDATE",
                (rs, rowNum) -> rs.getInt(1),
                productId
        );
        if (stocks.isEmpty()) throw new SQLException("Produk tidak tersedia.");
        int stock = stocks.get(0);
        if (stock <= 0) throw new SQLException("Stok produk sudah habis.");

        List<Integer> existingRows = jdbc.query(
                "SELECT quantity FROM cart_items WHERE cart_id=? AND product_id=? FOR UPDATE",
                (rs, rowNum) -> rs.getInt(1),
                cartId, productId
        );
        int existing = existingRows.isEmpty() ? 0 : existingRows.get(0);
        if (existing + quantity > stock) {
            throw new SQLException("Jumlah melebihi stok yang tersedia (" + stock + " unit).");
        }

        if (existing == 0) {
            jdbc.update("INSERT INTO cart_items(cart_id,product_id,quantity) VALUES(?,?,?)", cartId, productId, quantity);
        } else {
            jdbc.update("UPDATE cart_items SET quantity=? WHERE cart_id=? AND product_id=?", existing + quantity, cartId, productId);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void setQuantity(long customerId, long productId, int quantity) throws SQLException {
        if (quantity < 1) throw new SQLException("Jumlah harus minimal satu.");
        long cartId = activeCart(customerId, false);

        List<Integer> stocks = jdbc.query(
                "SELECT stock FROM products WHERE product_id=? FOR UPDATE",
                (rs, rowNum) -> rs.getInt(1),
                productId
        );
        if (stocks.isEmpty()) throw new SQLException("Produk tidak ditemukan.");
        int stock = stocks.get(0);
        if (stock <= 0) throw new SQLException("Stok produk sudah habis. Hapus produk ini dari keranjang.");
        if (quantity > stock) throw new SQLException("Jumlah melebihi stok tersedia (" + stock + " unit).");

        jdbc.update("UPDATE cart_items SET quantity=? WHERE cart_id=? AND product_id=?", quantity, cartId, productId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void remove(long customerId, long productId) throws SQLException {
        jdbc.update(
                "DELETE ci FROM cart_items ci JOIN carts ca ON ca.cart_id=ci.cart_id WHERE ca.customer_id=? AND ca.status='ACTIVE' AND ci.product_id=?",
                customerId, productId
        );
    }

    @Transactional(readOnly = true)
    public int countItems(long customerId) throws SQLException {
        Integer count = jdbc.queryForObject(
                "SELECT COALESCE(SUM(ci.quantity),0) FROM carts ca LEFT JOIN cart_items ci ON ci.cart_id=ca.cart_id WHERE ca.customer_id=? AND ca.status='ACTIVE'",
                Integer.class,
                customerId
        );
        return count == null ? 0 : count;
    }

    private long activeCart(long customerId, boolean create) throws SQLException {
        List<Long> ids = jdbc.query(
                "SELECT cart_id FROM carts WHERE customer_id=? AND status='ACTIVE' ORDER BY cart_id DESC LIMIT 1 FOR UPDATE",
                (rs, rowNum) -> rs.getLong(1),
                customerId
        );
        if (!ids.isEmpty()) return ids.get(0);
        if (!create) throw new SQLException("Keranjang tidak ditemukan.");

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO carts(customer_id,status) VALUES(?,'ACTIVE')",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setLong(1, customerId);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key != null) return key.longValue();
        throw new SQLException("Gagal membuat keranjang.");
    }
}
