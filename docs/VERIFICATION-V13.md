# Verification v13

## Checks completed

- All Java source files compile with `javac --release 17`.
- Customer order-history layout renders the three summary cards across the available content width.
- Admin order-management layout renders the three summary cards across the available content width.
- Search, status filter, and order actions align in a left-aligned responsive toolbar on both pages.
- Admin service-management preview clearly separates **Edit estimasi** from **Tarif pasang sparepart**.
- Service price save now reads the saved row back from MySQL and verifies the persisted amount before showing success.
- Service price migration adds the `services.price` column when it is missing and adjusts its type to `DECIMAL(15,2)` when required.
- Rupiah spinner displays Indonesian thousands separators immediately on opening and accepts both `150000` and `150.000` as the same amount.
- Preview screenshots were generated using simulated records; no live customer or payment data was used.

## Checks still required on the target computer

- Run `mvn clean package` after Maven dependencies are available.
- Start the application against the local MySQL database and verify automatic schema migration.
- In Admin > Layanan Bengkel, select a service row, click **Edit estimasi**, enter a price, and save. Confirm the table displays the saved amount.
- Close and reopen the application, then confirm the amount remains stored.
- Open the customer service catalog and booking form to confirm the same service estimate appears.
- Create a new booking and verify it stores the estimate snapshot. Existing bookings created while a service had no estimate remain without a historical estimate; they are not silently assigned a later tariff.
- Confirm the separate **Tarif pasang sparepart** setting changes only checkout installation fees and does not change service prices.

The development environment does not include Maven or a running MySQL server, so a full database integration test was not performed.
