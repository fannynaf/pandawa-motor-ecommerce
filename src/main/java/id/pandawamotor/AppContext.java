package id.pandawamotor;

import id.pandawamotor.dao.*;
import id.pandawamotor.service.AuthService;
import id.pandawamotor.service.CommerceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Spring-managed application context facade injected into Swing frames.
 * Overloaded constructors remain available for isolated UI previews and tests.
 */
@Component
public class AppContext {
    public final UserDao users;
    public final ProductDao products;
    public final ServiceDao services;
    public final CartDao carts;
    public final OrderDao orders;
    public final BookingDao bookings;
    public final DashboardDao dashboard;
    public final StockMovementDao stockMovements;
    public final SettingsDao settings;
    public final CustomerVehicleDao vehicles;
    public final AuthService auth;
    public final CommerceService commerce;

    @Autowired
    public AppContext(UserDao users, ProductDao products, ServiceDao services, CartDao carts,
                      OrderDao orders, BookingDao bookings, DashboardDao dashboard,
                      StockMovementDao stockMovements, SettingsDao settings,
                      CustomerVehicleDao vehicles,
                      AuthService auth, CommerceService commerce) {
        this.users = users;
        this.products = products;
        this.services = services;
        this.carts = carts;
        this.orders = orders;
        this.bookings = bookings;
        this.dashboard = dashboard;
        this.stockMovements = stockMovements;
        this.settings = settings;
        this.vehicles = vehicles;
        this.auth = auth;
        this.commerce = commerce;
    }

    public AppContext(UserDao users, ProductDao products, ServiceDao services, CartDao carts,
                      OrderDao orders, BookingDao bookings, DashboardDao dashboard,
                      StockMovementDao stockMovements, SettingsDao settings) {
        this(users, products, services, carts, orders, bookings, dashboard, stockMovements, settings,
                null, new AuthService(users), new CommerceService(carts, orders, bookings));
    }

    public AppContext(UserDao users, ProductDao products, ServiceDao services, CartDao carts,
                      OrderDao orders, BookingDao bookings, DashboardDao dashboard,
                      StockMovementDao stockMovements) {
        this(users, products, services, carts, orders, bookings, dashboard, stockMovements, new SettingsDao());
    }
}
