package id.pandawamotor.dao;

import id.pandawamotor.model.Models.OrderSummary;
import id.pandawamotor.util.FormatUtil;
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
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Repository
public class OrderDao {
    private final JdbcTemplate jdbc;
    private final SettingsDao settingsDao;

    @Autowired
    public OrderDao(JdbcTemplate jdbc, SettingsDao settingsDao) {
        this.jdbc = jdbc;
        this.settingsDao = settingsDao;
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderSummary checkout(long customerId, String paymentMethod, boolean installationRequested,
                                 BigDecimal installationFee) throws SQLException {
        return checkout(customerId, paymentMethod, Map.of(), installationRequested ? installationFee : BigDecimal.ZERO);
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderSummary checkout(long customerId, String paymentMethod, Map<Long, Integer> units,
                                 BigDecimal expectedFee) throws SQLException {
        boolean installationRequested = units.values().stream().anyMatch(n -> n > 0);
        BigDecimal installationFee = BigDecimal.ZERO;

        List<Long> cartIds = jdbc.query(
                "SELECT cart_id FROM carts WHERE customer_id=? AND status='ACTIVE' ORDER BY cart_id DESC LIMIT 1 FOR UPDATE",
                (rs, rowNum) -> rs.getLong(1),
                customerId
        );
        if (cartIds.isEmpty()) throw new SQLException("Keranjang kosong.");
        long cartId = cartIds.get(0);

        String itemSql = "SELECT p.product_id,p.product_code,p.product_name,p.price,p.stock,p.is_active,ci.quantity " +
                "FROM cart_items ci JOIN products p ON p.product_id=ci.product_id WHERE ci.cart_id=? ORDER BY p.product_id FOR UPDATE";

        record RawCartRow(long productId, String code, String name, BigDecimal price, int stock, boolean active, int quantity) {}
        List<RawCartRow> rawRows = jdbc.query(
                itemSql,
                (rs, rowNum) -> new RawCartRow(
                        rs.getLong("product_id"),
                        rs.getString("product_code"),
                        rs.getString("product_name"),
                        rs.getBigDecimal("price"),
                        rs.getInt("stock"),
                        rs.getBoolean("is_active"),
                        rs.getInt("quantity")
                ),
                cartId
        );

        List<Line> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (RawCartRow row : rawRows) {
            if (!row.active()) {
                throw new SQLException("Produk " + row.name() + " sudah tidak tersedia. Hapus produk tersebut dari keranjang.");
            }
            if (row.stock() <= 0) {
                throw new SQLException("Stok produk " + row.name() + " sudah habis. Hapus produk tersebut dari keranjang.");
            }
            if (row.quantity() > row.stock()) {
                throw new SQLException("Stok produk " + row.name() + " tidak mencukupi (tersisa " + row.stock() + " unit).");
            }
            total = total.add(row.price().multiply(BigDecimal.valueOf(row.quantity())));
            int installed = units.getOrDefault(row.productId(), 0);
            if (installed < 0 || installed > row.quantity()) {
                throw new SQLException("Jumlah pemasangan tidak valid");
            }
            BigDecimal rate = settingsDao.productFee(row.productId(), row.name());
            installationFee = installationFee.add(rate.multiply(BigDecimal.valueOf(installed)));
            lines.add(new Line(row.productId(), row.code(), row.name(), row.price(), row.quantity(), installed, rate));
        }

        if (lines.isEmpty()) throw new SQLException("Keranjang masih kosong.");
        if (!installationRequested) installationFee = BigDecimal.ZERO;
        if (installationFee.signum() < 0) throw new SQLException("Biaya pemasangan tidak valid.");
        if (installationFee.compareTo(expectedFee) != 0) throw new SQLException("Tarif berubah. Buka ulang checkout.");

        total = total.add(installationFee);
        String code = "PM-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd-HHmmss"))
                + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        String insertOrder = "INSERT INTO orders(order_code,customer_id,total_amount,order_status,payment_method,installation_requested,installation_fee,payment_status) " +
                "VALUES(?,?,?,'MENUNGGU KONFIRMASI',?,?,?,'BELUM DIBAYAR')";
        BigDecimal finalTotal = total;
        BigDecimal finalFee = installationFee;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, code);
            ps.setLong(2, customerId);
            ps.setBigDecimal(3, finalTotal);
            ps.setString(4, paymentMethod);
            ps.setBoolean(5, installationRequested);
            ps.setBigDecimal(6, finalFee);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) throw new SQLException("Gagal membuat pesanan.");
        long orderId = key.longValue();

        for (Line line : lines) {
            jdbc.update(
                    "INSERT INTO order_items(order_id,product_id,product_code,product_name,unit_price,quantity,subtotal,installed_quantity,installation_unit_fee) VALUES(?,?,?,?,?,?,?,?,?)",
                    orderId, line.productId(), line.code(), line.name(), line.price(), line.quantity(),
                    line.price().multiply(BigDecimal.valueOf(line.quantity())), line.installed(), line.rate()
            );
            int updatedStock = jdbc.update(
                    "UPDATE products SET stock=stock-? WHERE product_id=? AND stock>=?",
                    line.quantity(), line.productId(), line.quantity()
            );
            if (updatedStock != 1) throw new SQLException("Stok berubah saat checkout. Silakan ulangi.");

            jdbc.update(
                    "INSERT INTO stock_movements(product_id,movement_type,quantity,reference_code,notes) VALUES(?,'ORDER_OUT',?,?,?)",
                    line.productId(), line.quantity(), code, "Pengurangan stok otomatis untuk pesanan pelanggan"
            );
        }

        jdbc.update("UPDATE carts SET status='CHECKED_OUT' WHERE cart_id=?", cartId);
        return new OrderSummary(
                orderId, code, "Pelanggan", LocalDateTime.now(), total, installationFee,
                "MENUNGGU KONFIRMASI", "BELUM DIBAYAR", null, paymentMethod, installationRequested
        );
    }

    /**
     * Allows a customer to cancel their own pending unpaid order, automatically restoring stock.
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelByCustomer(long orderId, long customerId, String reason) throws SQLException {
        record LockedOrder(String oldStatus, String code, String oldPayment) {}
        List<LockedOrder> locked = jdbc.query(
                "SELECT order_status,order_code,payment_status FROM orders WHERE order_id=? AND customer_id=? FOR UPDATE",
                (rs, rowNum) -> new LockedOrder(rs.getString(1), rs.getString(2), rs.getString(3)),
                orderId, customerId
        );
        if (locked.isEmpty()) throw new SQLException("Pesanan tidak ditemukan.");
        LockedOrder order = locked.get(0);
        if (!"MENUNGGU KONFIRMASI".equalsIgnoreCase(order.oldStatus())) {
            throw new SQLException("Pesanan hanya dapat dibatalkan saat berstatus MENUNGGU KONFIRMASI.");
        }
        if ("LUNAS".equalsIgnoreCase(order.oldPayment())) {
            throw new SQLException("Pesanan yang sudah lunas tidak dapat dibatalkan langsung. Hubungi admin bengkel.");
        }

        restoreOrderStock(orderId, order.code(), "Pengembalian stok karena pesanan dibatalkan oleh pelanggan");
        jdbc.update("UPDATE orders SET order_status='DIBATALKAN' WHERE order_id=? AND customer_id=?", orderId, customerId);
        if (reason != null && !reason.isBlank()) {
            settingsDao.put("reason_order_" + orderId, "Dibatalkan pelanggan: " + reason.trim());
        }
    }

    @Transactional(readOnly = true)
    public String detail(long orderId, Long customer) throws SQLException {
        String sql = "SELECT i.product_name,i.quantity,i.unit_price,i.installed_quantity,i.installation_unit_fee " +
                "FROM order_items i JOIN orders o ON o.order_id=i.order_id WHERE i.order_id=?" +
                (customer == null ? "" : " AND o.customer_id=?");
        Object[] args = customer == null ? new Object[]{orderId} : new Object[]{orderId, customer};
        StringBuilder out = new StringBuilder();
        jdbc.query(sql, rs -> {
            out.append(rs.getString(1)).append(" x ").append(rs.getInt(2))
                    .append(" @ ").append(FormatUtil.rupiah(rs.getBigDecimal(3))).append("\n");
            if (rs.getInt(4) > 0) {
                out.append("  Pasang ").append(rs.getInt(4))
                        .append(" x ").append(FormatUtil.rupiah(rs.getBigDecimal(5)))
                        .append(" = ").append(FormatUtil.rupiah(rs.getBigDecimal(5).multiply(BigDecimal.valueOf(rs.getInt(4)))))
                        .append("\n");
            }
        }, args);
        return out.toString();
    }

    @Transactional(readOnly = true)
    public List<OrderSummary> findAll(Long customerId) throws SQLException {
        String sql = "SELECT o.order_id,o.order_code,u.full_name,o.order_date,o.total_amount,o.installation_fee,o.order_status,o.payment_status,o.payment_proof_path,o.payment_method,o.installation_requested " +
                "FROM orders o JOIN customers c ON c.customer_id=o.customer_id JOIN users u ON u.user_id=c.user_id " +
                (customerId == null ? "" : "WHERE o.customer_id=? ") + "ORDER BY o.order_date DESC";
        return customerId == null
                ? jdbc.query(sql, (rs, rowNum) -> mapOrder(rs))
                : jdbc.query(sql, (rs, rowNum) -> mapOrder(rs), customerId);
    }

    /** Returns paid orders for one calendar month, matching the revenue chart definition. */
    @Transactional(readOnly = true)
    public List<OrderSummary> findPaidByMonth(YearMonth month) throws SQLException {
        if (month == null) throw new IllegalArgumentException("Periode transaksi tidak valid.");
        String sql = "SELECT o.order_id,o.order_code,u.full_name,o.order_date,o.total_amount,o.installation_fee," +
                "o.order_status,o.payment_status,o.payment_proof_path,o.payment_method,o.installation_requested " +
                "FROM orders o JOIN customers c ON c.customer_id=o.customer_id " +
                "JOIN users u ON u.user_id=c.user_id " +
                "WHERE o.payment_status='LUNAS' AND o.order_date>=? AND o.order_date<? " +
                "ORDER BY o.order_date DESC";
        return jdbc.query(
                sql,
                (rs, rowNum) -> mapOrder(rs),
                Timestamp.valueOf(month.atDay(1).atStartOfDay()),
                Timestamp.valueOf(month.plusMonths(1).atDay(1).atStartOfDay())
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void savePaymentProof(long orderId, long customerId, String proofPath) throws SQLException {
        String sql = "UPDATE orders SET payment_proof_path=?,payment_status='MENUNGGU VERIFIKASI' " +
                "WHERE order_id=? AND customer_id=? AND payment_method='TRANSFER BANK BJB' " +
                "AND payment_status<>'LUNAS' AND order_status<>'DIBATALKAN'";
        int updated = jdbc.update(sql, proofPath, orderId, customerId);
        if (updated != 1) {
            throw new SQLException("Bukti pembayaran tidak dapat disimpan. Pastikan pesanan masih menunggu pembayaran transfer.");
        }
    }

    @Transactional(readOnly = true)
    public String findPaymentProofPath(long orderId) throws SQLException {
        List<String> rows = jdbc.query(
                "SELECT payment_proof_path FROM orders WHERE order_id=?",
                (rs, rowNum) -> rs.getString(1),
                orderId
        );
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** Re-links an existing proof image without changing the order or payment status. */
    @Transactional(rollbackFor = Exception.class)
    public void updatePaymentProofPath(long orderId, String proofPath) throws SQLException {
        if (proofPath == null || proofPath.isBlank()) {
            throw new IllegalArgumentException("Lokasi bukti pembayaran tidak boleh kosong.");
        }
        int updated = jdbc.update("UPDATE orders SET payment_proof_path=? WHERE order_id=?", proofPath, orderId);
        if (updated != 1) {
            throw new SQLException("Data pesanan tidak ditemukan. Lokasi bukti belum diperbarui.");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(long orderId, String newStatus, String paymentStatus) throws SQLException {
        record LockedOrder(String oldStatus, String code, String oldPayment) {}
        List<LockedOrder> locked = jdbc.query(
                "SELECT order_status,order_code,payment_status FROM orders WHERE order_id=? FOR UPDATE",
                (rs, rowNum) -> new LockedOrder(rs.getString(1), rs.getString(2), rs.getString(3)),
                orderId
        );
        if (locked.isEmpty()) throw new SQLException("Pesanan tidak ditemukan.");
        String oldStatus = locked.get(0).oldStatus();
        String code = locked.get(0).code();
        String oldPayment = locked.get(0).oldPayment();

        if ("LUNAS".equals(oldPayment) && !"LUNAS".equals(paymentStatus)) {
            throw new SQLException("Pembayaran lunas tidak dapat diturunkan; tangani refund terlebih dahulu.");
        }
        String next = switch (oldStatus) {
            case "MENUNGGU KONFIRMASI" -> "DIKONFIRMASI";
            case "DIKONFIRMASI" -> "SIAP DIAMBIL";
            case "SIAP DIAMBIL" -> "SELESAI";
            default -> "";
        };
        if (!newStatus.equals(oldStatus) && !newStatus.equals(next) && !newStatus.equals("DIBATALKAN")) {
            throw new SQLException("Urutan status tidak valid.");
        }
        if ("DIBATALKAN".equalsIgnoreCase(oldStatus) && !"DIBATALKAN".equalsIgnoreCase(newStatus)) {
            throw new SQLException("Pesanan yang sudah dibatalkan tidak dapat diaktifkan kembali.");
        }
        if ("SELESAI".equalsIgnoreCase(oldStatus) && !"SELESAI".equalsIgnoreCase(newStatus)) {
            throw new SQLException("Pesanan yang sudah selesai tidak dapat diubah kembali.");
        }
        if (!List.of("BELUM DIBAYAR", "MENUNGGU VERIFIKASI", "LUNAS", "DITOLAK")
                .contains(paymentStatus.toUpperCase(Locale.ROOT))) {
            throw new SQLException("Status pembayaran tidak valid.");
        }
        if ("DIBATALKAN".equalsIgnoreCase(newStatus) && "LUNAS".equalsIgnoreCase(paymentStatus)) {
            throw new SQLException("Pesanan yang dibatalkan tidak dapat ditandai lunas.");
        }
        if ("SELESAI".equalsIgnoreCase(newStatus) && !"LUNAS".equalsIgnoreCase(paymentStatus)) {
            throw new SQLException("Pesanan hanya dapat diselesaikan setelah pembayaran berstatus LUNAS.");
        }

        if ("DIBATALKAN".equalsIgnoreCase(newStatus) && !"DIBATALKAN".equalsIgnoreCase(oldStatus)) {
            restoreOrderStock(orderId, code, "Pengembalian stok karena pesanan dibatalkan");
        }

        jdbc.update("UPDATE orders SET order_status=?,payment_status=? WHERE order_id=?", newStatus, paymentStatus, orderId);
    }

    private void restoreOrderStock(long orderId, String orderCode, String note) {
        record ItemQty(long productId, int quantity) {}
        List<ItemQty> items = jdbc.query(
                "SELECT product_id,quantity FROM order_items WHERE order_id=?",
                (rs, rowNum) -> new ItemQty(rs.getLong(1), rs.getInt(2)),
                orderId
        );
        for (ItemQty item : items) {
            jdbc.update("UPDATE products SET stock=stock+? WHERE product_id=?", item.quantity(), item.productId());
            jdbc.update(
                    "INSERT INTO stock_movements(product_id,movement_type,quantity,reference_code,notes) VALUES(?,'ORDER_CANCEL_IN',?,?,?)",
                    item.productId(), item.quantity(), orderCode, note
            );
        }
    }

    private OrderSummary mapOrder(ResultSet rs) throws SQLException {
        return new OrderSummary(
                rs.getLong(1),
                rs.getString(2),
                rs.getString(3),
                rs.getTimestamp(4).toLocalDateTime(),
                rs.getBigDecimal(5),
                rs.getBigDecimal(6),
                rs.getString(7),
                rs.getString(8),
                rs.getString(9),
                rs.getString(10),
                rs.getBoolean(11)
        );
    }

    private record Line(long productId, String code, String name, BigDecimal price, int quantity, int installed, BigDecimal rate) {}
}
