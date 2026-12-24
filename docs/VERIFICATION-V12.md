# Verification v12

## Checks completed

- All Java source files compile with `javac --release 17`.
- Editable rupiah input accepts plain digits and Indonesian thousands separators, including `32120`, `32.120`, and `1.500.000`.
- Responsive wrap layout centers two product cards as a group and wraps additional cards into balanced rows.
- Booking records now store the selected service's estimated price when created.
- Database migration adds `service_bookings.estimated_price` for existing installations.

## Checks still required on the target computer

- Run `mvn clean package` after Maven dependencies are available.
- Start the application against the local MySQL database and verify the automatic migration.
- Test product filtering at laptop and wide-screen resolutions.
- Create a service with an estimate, then create a customer booking and confirm that the same estimate appears in the booking list and detail view.
- Create a service without an estimate and confirm that the interface says the estimate is not yet available.

The development environment used for this revision does not include Maven or a running MySQL server, so a full database integration test was not performed.
