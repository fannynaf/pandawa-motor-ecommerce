package id.pandawamotor.service;

import id.pandawamotor.dao.BookingDao;
import id.pandawamotor.dao.CartDao;
import id.pandawamotor.dao.OrderDao;
import id.pandawamotor.model.Models.CartItem;
import id.pandawamotor.model.Models.OrderSummary;
import id.pandawamotor.model.Models.User;
import id.pandawamotor.util.Schedule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class CommerceService {
    private final CartDao cartDao;
    private final OrderDao orderDao;
    private final BookingDao bookingDao;

    @Autowired
    public CommerceService(CartDao cartDao, OrderDao orderDao, BookingDao bookingDao) {
        this.cartDao = cartDao;
        this.orderDao = orderDao;
        this.bookingDao = bookingDao;
    }

    private long customerId(User user) {
        if (user == null || user.customerId() == null) {
            throw new IllegalArgumentException("Fitur ini hanya tersedia untuk akun pelanggan.");
        }
        return user.customerId();
    }

    @Transactional(readOnly = true)
    public List<CartItem> cart(User user) throws SQLException {
        return cartDao.findItems(customerId(user));
    }

    @Transactional(readOnly = true)
    public int cartCount(User user) throws SQLException {
        return cartDao.countItems(customerId(user));
    }

    @Transactional(rollbackFor = Exception.class)
    public void addToCart(User user, long productId, int quantity) throws SQLException {
        cartDao.add(customerId(user), productId, quantity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateCart(User user, long productId, int quantity) throws SQLException {
        cartDao.setQuantity(customerId(user), productId, quantity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeFromCart(User user, long productId) throws SQLException {
        cartDao.remove(customerId(user), productId);
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderSummary checkout(User user, String paymentMethod, boolean installationRequested) throws SQLException {
        return checkout(user, paymentMethod, installationRequested, BigDecimal.ZERO);
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderSummary checkout(User user, String paymentMethod, boolean installationRequested,
                                 BigDecimal installationFee) throws SQLException {
        if (!"TRANSFER BANK BJB".equals(paymentMethod) && !"TUNAI DI BENGKEL".equals(paymentMethod)) {
            throw new IllegalArgumentException("Metode pembayaran tidak valid.");
        }
        BigDecimal fee = installationRequested ? installationFee : BigDecimal.ZERO;
        if (fee == null || fee.signum() < 0) {
            throw new IllegalArgumentException("Biaya pemasangan belum ditetapkan admin.");
        }
        return orderDao.checkout(customerId(user), paymentMethod, installationRequested, fee);
    }

    @Transactional(rollbackFor = Exception.class)
    public void createBooking(User user, long serviceId, String brand, String model, String plate,
                              LocalDate date, LocalTime time, String complaint) throws SQLException {
        if (brand == null || brand.isBlank() || model == null || model.isBlank() || plate == null || plate.isBlank()) {
            throw new IllegalArgumentException("Informasi kendaraan wajib dilengkapi.");
        }
        if (date == null || date.isBefore(LocalDate.now(Schedule.ZONE))) {
            throw new IllegalArgumentException("Tanggal booking tidak boleh sebelum hari ini.");
        }
        if (time == null) {
            throw new IllegalArgumentException("Waktu kedatangan wajib dipilih.");
        }
        if (!Schedule.load().valid(date, time)) {
            throw new IllegalArgumentException("Jadwal di luar operasional atau sudah berlalu.");
        }
        bookingDao.create(
                customerId(user), serviceId,
                brand.trim(), model.trim(), plate.trim().toUpperCase(),
                date, time, complaint == null ? "" : complaint.trim()
        );
    }
}
