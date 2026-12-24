package id.pandawamotor.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class Models {
    private Models() {}

    public record User(long id, String fullName, String email, String phone, String role,
                       String passwordHash, Long customerId) {
        public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }
    }

    public record OtpChallenge(long id, String email, String phone, String purpose,
                               String code, LocalDateTime expiresAt, boolean deliveredViaSmtp) {
        public OtpChallenge(long id, String email, String phone, String purpose,
                            String code, LocalDateTime expiresAt) {
            this(id, email, phone, purpose, code, expiresAt, false);
        }
    }

    public record CustomerVehicle(long id, long customerId, String brand, String model,
                                  String plateNumber, Integer year, String color,
                                  String notes, String photoPath, boolean isDefault) {
        public String displayName() {
            String title = (brand == null ? "" : brand.trim()) + " " + (model == null ? "" : model.trim());
            String plate = plateNumber == null ? "" : plateNumber.trim();
            return title.trim() + (plate.isEmpty() ? "" : " — " + plate) + (isDefault ? " (Utama)" : "");
        }
    }

    public record Product(long id, String code, String name, String category, String description,
                          BigDecimal price, int stock, String imagePath, boolean active) {}

    public record ServiceItem(long id, String name, String description, BigDecimal price, boolean active) {}

    public record CartItem(Product product, int quantity) {
        public BigDecimal subtotal() { return product.price().multiply(BigDecimal.valueOf(quantity)); }
    }

    public record OrderSummary(long id, String orderCode, String customerName, LocalDateTime createdAt,
                               BigDecimal total, BigDecimal installationFee, String orderStatus,
                               String paymentStatus, String paymentProofPath, String paymentMethod,
                               boolean installationRequested) {}

    public record Booking(long id, String bookingCode, String customerName, String phone,
                          String vehicleBrand, String vehicleModel, String plateNumber,
                          String serviceName, BigDecimal estimatedPrice, LocalDate bookingDate, LocalTime bookingTime,
                          String complaint, String status) {}

    public record CustomerRow(long id, String name, String email, String phone, LocalDateTime createdAt) {}

    public record DashboardStats(long productCount, long customerCount, long orderCount,
                                 long bookingCount, BigDecimal revenue, long lowStockCount) {}

    public record StockMovement(long id, String productCode, String productName, String movementType,
                                int quantity, String referenceCode, String notes, LocalDateTime createdAt) {}
}
