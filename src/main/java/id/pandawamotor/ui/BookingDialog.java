package id.pandawamotor.ui;

import id.pandawamotor.AppContext;
import id.pandawamotor.model.Models.CustomerVehicle;
import id.pandawamotor.model.Models.ServiceItem;
import id.pandawamotor.model.Models.User;
import id.pandawamotor.util.FormatUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class BookingDialog extends JDialog {
    private static final CustomerVehicle NEW_VEHICLE_OPTION = new CustomerVehicle(
            -1, 0, "", "", "", null, null, null, null, false
    );

    private final AppContext context;
    private final User user;
    private final List<CustomerVehicle> savedVehicles = new ArrayList<>();

    private JComboBox<ServiceItem> service;
    private JLabel estimate;
    private JComboBox<CustomerVehicle> vehicleSelector;
    private JCheckBox saveToGalleryCheck;
    private JTextField brand, model, plate;
    private JComboBox<LocalTime> time;
    private JLabel timeHint;
    private JButton date;
    private LocalDate chosenDate;
    private JTextArea complaint;

    public BookingDialog(JFrame owner, AppContext context, User user, List<ServiceItem> services) {
        this(owner, context, user, services, null, null);
    }

    public BookingDialog(JFrame owner, AppContext context, User user, List<ServiceItem> services, Long preferredServiceId) {
        this(owner, context, user, services, preferredServiceId, null);
    }

    public BookingDialog(JFrame owner, AppContext context, User user, List<ServiceItem> services,
                         Long preferredServiceId, Long preferredVehicleId) {
        super(owner, "Booking Layanan Bengkel", true);
        this.context = context;
        this.user = user;
        loadCustomerVehicles();

        setContentPane(build(services));
        Theme.fitWindow(this, 620, 740, 500, 480, owner);

        if (preferredServiceId != null) {
            for (int i = 0; i < service.getItemCount(); i++) {
                if (service.getItemAt(i).id() == preferredServiceId) {
                    service.setSelectedIndex(i);
                    break;
                }
            }
        }
        selectInitialVehicle(preferredVehicleId);
        updateEstimateLabel();
    }

    private void loadCustomerVehicles() {
        savedVehicles.clear();
        if (context.vehicles == null || user == null || user.customerId() == null) return;
        try {
            savedVehicles.addAll(context.vehicles.findByCustomer(user.customerId()));
        } catch (Exception ignored) {
            // Fallback to manual vehicle input when gallery cannot be queried.
        }
    }

    private void selectInitialVehicle(Long preferredVehicleId) {
        if (vehicleSelector == null) return;
        if (preferredVehicleId != null) {
            for (int i = 0; i < vehicleSelector.getItemCount(); i++) {
                CustomerVehicle v = vehicleSelector.getItemAt(i);
                if (v != null && v.id() == preferredVehicleId) {
                    vehicleSelector.setSelectedIndex(i);
                    applySelectedVehicle();
                    return;
                }
            }
        }
        if (!savedVehicles.isEmpty()) {
            vehicleSelector.setSelectedIndex(0);
        } else {
            vehicleSelector.setSelectedItem(NEW_VEHICLE_OPTION);
        }
        applySelectedVehicle();
    }

    private JPanel build(List<ServiceItem> services) {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel form = Theme.card();
        form.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 7, 6, 7);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        service = new JComboBox<>(services.toArray(new ServiceItem[0]));
        service.setFont(Theme.FONT);
        service.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof ServiceItem item) setText(item.name());
                return this;
            }
        });
        estimate = new JLabel();
        estimate.setFont(Theme.FONT_BOLD);
        estimate.setForeground(Theme.BLUE);
        estimate.setOpaque(true);
        estimate.setBackground(new Color(235, 245, 252));
        estimate.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(9, 11, 9, 11)));
        service.addActionListener(e -> updateEstimateLabel());

        vehicleSelector = new JComboBox<>();
        vehicleSelector.setFont(Theme.FONT);
        for (CustomerVehicle v : savedVehicles) {
            vehicleSelector.addItem(v);
        }
        vehicleSelector.addItem(NEW_VEHICLE_OPTION);
        vehicleSelector.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value == NEW_VEHICLE_OPTION) {
                    setText("+ Input kendaraan baru / lainnya");
                } else if (value instanceof CustomerVehicle v) {
                    setText(v.displayName());
                }
                return this;
            }
        });
        vehicleSelector.addActionListener(e -> applySelectedVehicle());

        brand = Theme.textField(20);
        model = Theme.textField(20);
        plate = Theme.textField(20);

        saveToGalleryCheck = new JCheckBox("<html>Simpan kendaraan ini ke Galeri Mobil saya agar booking berikutnya lebih cepat</html>");
        saveToGalleryCheck.setOpaque(false);
        saveToGalleryCheck.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        saveToGalleryCheck.setForeground(Theme.NAVY);
        saveToGalleryCheck.setSelected(true);

        chosenDate = findInitialAvailableDate();
        date = Theme.secondary(chosenDate.toString());
        time = new JComboBox<>();
        timeHint = new JLabel();
        timeHint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        timeHint.setForeground(Theme.MUTED);
        date.addActionListener(e -> calendar());
        refreshTimes();

        complaint = new JTextArea(4, 20);
        complaint.setFont(Theme.FONT);
        complaint.setLineWrap(true);
        complaint.setWrapStyleWord(true);
        complaint.setBorder(new EmptyBorder(8, 9, 8, 9));

        row(form, g, 0, "Jenis layanan", service);
        row(form, g, 1, "Estimasi biaya", estimate);
        row(form, g, 2, "Galeri mobil saya", vehicleSelector);
        row(form, g, 3, "Merek kendaraan", brand);
        row(form, g, 4, "Model kendaraan", model);
        row(form, g, 5, "Nomor polisi", plate);

        g.gridx = 1;
        g.gridy = 6;
        g.gridwidth = 1;
        g.weightx = 1;
        g.weighty = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(saveToGalleryCheck, g);

        row(form, g, 7, "Tanggal booking", date);
        JPanel timeWrap = new JPanel(new BorderLayout(0, 4));
        timeWrap.setOpaque(false);
        timeWrap.add(time, BorderLayout.CENTER);
        timeWrap.add(timeHint, BorderLayout.SOUTH);
        row(form, g, 8, "Waktu kedatangan", timeWrap);

        g.gridx = 0;
        g.gridy = 9;
        g.gridwidth = 1;
        g.weightx = 0;
        g.weighty = 1;
        g.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Keluhan kendaraan"), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.BOTH;
        JScrollPane complaintScroll = new JScrollPane(complaint);
        complaintScroll.setPreferredSize(new Dimension(320, 96));
        form.add(complaintScroll, g);

        JTextArea note = new JTextArea("Estimasi merupakan perkiraan awal. Bengkel akan memeriksa kendaraan dan mengonfirmasi biaya akhir sebelum pengerjaan.");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        note.setForeground(Theme.MUTED);
        note.setOpaque(false);
        note.setEditable(false);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setRows(2);
        g.gridx = 0;
        g.gridy = 10;
        g.gridwidth = 2;
        g.weighty = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(note, g);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton cancel = Theme.secondary("Batal");
        cancel.addActionListener(e -> dispose());
        JButton save = Theme.primary("Kirim booking");
        save.addActionListener(e -> save());
        actions.add(cancel);
        actions.add(save);

        root.add(Theme.scrollForm(form), BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        return root;
    }

    private void applySelectedVehicle() {
        CustomerVehicle selected = (CustomerVehicle) vehicleSelector.getSelectedItem();
        if (selected != null && selected != NEW_VEHICLE_OPTION) {
            brand.setText(selected.brand());
            model.setText(selected.model());
            plate.setText(selected.plateNumber());
            saveToGalleryCheck.setSelected(false);
            saveToGalleryCheck.setVisible(false);
        } else {
            brand.setText("");
            model.setText("");
            plate.setText("");
            saveToGalleryCheck.setVisible(context.vehicles != null);
            saveToGalleryCheck.setSelected(true);
        }
    }

    private LocalDate findInitialAvailableDate() {
        LocalDate today = LocalDate.now(id.pandawamotor.util.Schedule.ZONE);
        try {
            var s = id.pandawamotor.util.Schedule.load();
            for (int offset = 0; offset <= 14; offset++) {
                LocalDate candidate = today.plusDays(offset);
                for (LocalTime t = s.open(); t.isBefore(s.close()); ) {
                    if (s.valid(candidate, t)) {
                        return candidate;
                    }
                    if (t.isAfter(LocalTime.of(23, 29))) break;
                    t = t.plusMinutes(30);
                }
            }
        } catch (Exception ignored) {
        }
        return today;
    }

    private void refreshTimes() {
        time.removeAllItems();
        try {
            var s = id.pandawamotor.util.Schedule.load();
            for (LocalTime t = s.open(); t.isBefore(s.close()); ) {
                if (s.valid(chosenDate, t)) time.addItem(t);
                if (t.isAfter(LocalTime.of(23, 29))) break;
                t = t.plusMinutes(30);
            }
            boolean hasSlots = time.getItemCount() > 0;
            time.setEnabled(hasSlots);
            if (timeHint != null) {
                if (hasSlots) {
                    timeHint.setText("Jam operasional: " + s.open() + " - " + s.close() + " WIB");
                    timeHint.setForeground(Theme.MUTED);
                } else {
                    timeHint.setText("Tidak ada slot tersedia untuk tanggal ini. Pilih tanggal kerja lain.");
                    timeHint.setForeground(Theme.RED);
                }
            }
        } catch (Exception ex) {
            time.setEnabled(false);
            if (timeHint != null) {
                timeHint.setText("Jadwal belum dapat dimuat dari database.");
                timeHint.setForeground(Theme.RED);
            }
        }
    }

    private void calendar() {
        try {
            var schedule = id.pandawamotor.util.Schedule.load();
            var popup = new JPopupMenu();
            var panel = new JPanel(new BorderLayout());
            var month = new java.time.YearMonth[]{java.time.YearMonth.from(chosenDate)};
            Runnable[] render = new Runnable[1];
            render[0] = () -> {
                panel.removeAll();
                var top = new JPanel();
                var prev = new JButton("<");
                var next = new JButton(">");
                top.add(prev);
                top.add(new JLabel(month[0].toString()));
                top.add(next);
                prev.addActionListener(e -> { month[0] = month[0].minusMonths(1); render[0].run(); });
                next.addActionListener(e -> { month[0] = month[0].plusMonths(1); render[0].run(); });
                panel.add(top, BorderLayout.NORTH);
                var grid = new JPanel(new GridLayout(0, 7));
                for (String day : new String[]{"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"}) grid.add(new JLabel(day));
                for (int i = 1; i < month[0].atDay(1).getDayOfWeek().getValue(); i++) grid.add(new JLabel());
                for (int i = 1; i <= month[0].lengthOfMonth(); i++) {
                    var d = month[0].atDay(i);
                    var b = new JButton("" + i);
                    b.setEnabled(schedule.valid(d, schedule.close().minusMinutes(1)));
                    b.addActionListener(e -> {
                        chosenDate = d;
                        date.setText(d.toString());
                        refreshTimes();
                        popup.setVisible(false);
                    });
                    grid.add(b);
                }
                panel.add(grid);
                panel.revalidate();
                panel.repaint();
                popup.pack();
            };
            popup.add(panel);
            render[0].run();
            popup.show(date, 0, date.getHeight());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateEstimateLabel() {
        ServiceItem selected = (ServiceItem) service.getSelectedItem();
        if (selected == null || selected.price() == null) {
            estimate.setText("Belum tersedia. Bengkel akan mengonfirmasi biaya.");
        } else {
            estimate.setText("Estimasi: " + FormatUtil.rupiah(selected.price()));
        }
    }

    private void row(JPanel panel, GridBagConstraints g, int y, String label, Component component) {
        g.gridx = 0;
        g.gridy = y;
        g.gridwidth = 1;
        g.weightx = 0;
        g.weighty = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(label), g);
        g.gridx = 1;
        g.weightx = 1;
        panel.add(component, g);
    }

    private void save() {
        try {
            ServiceItem selected = (ServiceItem) service.getSelectedItem();
            if (selected == null) throw new IllegalArgumentException("Pilih layanan terlebih dahulu.");
            LocalDate selectedDate = chosenDate;
            LocalTime selectedTime = (LocalTime) time.getSelectedItem();
            context.commerce.createBooking(user, selected.id(), brand.getText(), model.getText(), plate.getText(),
                    selectedDate, selectedTime, complaint.getText());

            boolean savedNewVehicle = false;
            if (saveToGalleryCheck.isVisible() && saveToGalleryCheck.isSelected()
                    && context.vehicles != null && user.customerId() != null) {
                context.vehicles.upsertFromBooking(user.customerId(), brand.getText(), model.getText(), plate.getText());
                savedNewVehicle = true;
            }

            String estimateText = selected.price() == null
                    ? "Estimasi biaya belum tersedia dan akan dikonfirmasi bengkel."
                    : "Estimasi biaya awal: " + FormatUtil.rupiah(selected.price())
                    + ". Biaya akhir dikonfirmasi setelah pemeriksaan kendaraan.";
            String galleryNote = savedNewVehicle ? "\nKendaraan juga telah disimpan ke Galeri Mobil Anda." : "";
            JOptionPane.showMessageDialog(this,
                    "Booking berhasil dikirim.\n" + estimateText + galleryNote + "\nTunggu konfirmasi jadwal dari admin.",
                    "Booking tersimpan", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal atau waktu tidak sesuai. Gunakan YYYY-MM-DD dan HH:MM.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking gagal", JOptionPane.WARNING_MESSAGE);
        }
    }
}
