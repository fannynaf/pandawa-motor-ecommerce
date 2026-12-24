package id.pandawamotor.ui;

import id.pandawamotor.AppContext;
import id.pandawamotor.model.Models.CustomerVehicle;
import id.pandawamotor.util.VehiclePhotoStorage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.nio.file.Path;

/**
 * Modal dialog for adding or editing a vehicle in the customer's Galeri Mobil.
 */
public class VehicleDialog extends JDialog {
    private final AppContext context;
    private final long customerId;
    private final CustomerVehicle existing;

    private JTextField brandField;
    private JTextField modelField;
    private JTextField plateField;
    private JTextField yearField;
    private JTextField colorField;
    private JTextArea notesArea;
    private JCheckBox defaultCheck;
    private JLabel photoPreview;
    private JLabel photoPathLabel;
    private String selectedPhotoPath;
    private boolean saved;

    public VehicleDialog(Window owner, AppContext context, long customerId, CustomerVehicle existing) {
        super(owner, existing == null ? "Tambah Mobil ke Galeri" : "Ubah Data Mobil", ModalityType.APPLICATION_MODAL);
        this.context = context;
        this.customerId = customerId;
        this.existing = existing;
        this.selectedPhotoPath = existing == null ? null : existing.photoPath();

        setContentPane(buildContent());
        Theme.fitWindow(this, 560, 660, 480, 460, owner);
        populateExisting();
    }

    public boolean isSaved() {
        return saved;
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel form = Theme.card();
        form.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        brandField = Theme.textField(20);
        brandField.setToolTipText("Contoh: Toyota, Honda, Daihatsu, Mitsubishi");
        modelField = Theme.textField(20);
        modelField.setToolTipText("Contoh: Avanza Veloz, Brio RS, Xpander");
        plateField = Theme.textField(20);
        plateField.setToolTipText("Contoh: B 1234 ABC");
        yearField = Theme.textField(10);
        yearField.setToolTipText("Opsional, contoh: 2022");
        colorField = Theme.textField(16);
        colorField.setToolTipText("Opsional, contoh: Putih Mutiara, Hitam");

        notesArea = new JTextArea(3, 20);
        notesArea.setFont(Theme.FONT);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(new EmptyBorder(8, 9, 8, 9));

        defaultCheck = new JCheckBox("Jadikan kendaraan utama (otomatis terpilih saat booking servis)");
        defaultCheck.setOpaque(false);
        defaultCheck.setFont(Theme.FONT);
        defaultCheck.setForeground(Theme.TEXT);

        // Photo preview & picker row
        JPanel photoPanel = new JPanel(new BorderLayout(12, 0));
        photoPanel.setOpaque(false);
        photoPreview = new JLabel("Belum ada foto", SwingConstants.CENTER);
        photoPreview.setPreferredSize(new Dimension(132, 82));
        photoPreview.setOpaque(true);
        photoPreview.setBackground(new Color(241, 245, 249));
        photoPreview.setForeground(Theme.MUTED);
        photoPreview.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        photoPreview.setBorder(new LineBorder(Theme.BORDER, 1, true));

        JPanel photoControls = new JPanel();
        photoControls.setOpaque(false);
        photoControls.setLayout(new BoxLayout(photoControls, BoxLayout.Y_AXIS));
        JPanel photoBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        photoBtns.setOpaque(false);
        photoBtns.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton pickPhoto = Theme.secondary("Pilih Foto Mobil");
        pickPhoto.addActionListener(e -> choosePhoto());
        JButton clearPhoto = Theme.secondary("Hapus Foto");
        clearPhoto.addActionListener(e -> {
            selectedPhotoPath = null;
            refreshPhotoPreview();
        });
        photoBtns.add(pickPhoto);
        photoBtns.add(clearPhoto);
        photoPathLabel = Theme.muted("Opsional (JPG / PNG).");
        photoPathLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        photoPathLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        photoControls.add(photoBtns);
        photoControls.add(Box.createVerticalStrut(6));
        photoControls.add(photoPathLabel);

        photoPanel.add(photoPreview, BorderLayout.WEST);
        photoPanel.add(photoControls, BorderLayout.CENTER);

        row(form, g, 0, "Merek mobil *", brandField);
        row(form, g, 1, "Model / tipe *", modelField);
        row(form, g, 2, "Nomor polisi *", plateField);
        row(form, g, 3, "Tahun (opsional)", yearField);
        row(form, g, 4, "Warna (opsional)", colorField);
        row(form, g, 5, "Foto mobil", photoPanel);

        g.gridx = 0;
        g.gridy = 6;
        g.gridwidth = 1;
        g.weightx = 0;
        g.weighty = 1;
        g.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Catatan kendaraan"), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.BOTH;
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setPreferredSize(new Dimension(280, 72));
        form.add(notesScroll, g);

        g.gridx = 0;
        g.gridy = 7;
        g.gridwidth = 2;
        g.weighty = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(defaultCheck, g);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton cancel = Theme.secondary("Batal");
        cancel.addActionListener(e -> dispose());
        JButton saveBtn = Theme.primary(existing == null ? "Simpan ke Galeri" : "Simpan Perubahan");
        saveBtn.addActionListener(e -> save());
        actions.add(cancel);
        actions.add(saveBtn);

        root.add(Theme.scrollForm(form), BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        return root;
    }

    private void populateExisting() {
        if (existing != null) {
            brandField.setText(existing.brand());
            modelField.setText(existing.model());
            plateField.setText(existing.plateNumber());
            if (existing.year() != null) yearField.setText(String.valueOf(existing.year()));
            if (existing.color() != null) colorField.setText(existing.color());
            if (existing.notes() != null) notesArea.setText(existing.notes());
            defaultCheck.setSelected(existing.isDefault());
        } else {
            defaultCheck.setSelected(false);
        }
        refreshPhotoPreview();
    }

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Mobil");
        chooser.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, JPEG, PNG)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Path stored = VehiclePhotoStorage.store(chooser.getSelectedFile().toPath(), customerId);
            selectedPhotoPath = stored.toString();
            refreshPhotoPreview();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal memuat foto", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refreshPhotoPreview() {
        Path resolved = VehiclePhotoStorage.resolve(selectedPhotoPath);
        if (resolved != null) {
            ImageIcon raw = new ImageIcon(resolved.toString());
            if (raw.getIconWidth() > 0 && raw.getIconHeight() > 0) {
                Image scaled = raw.getImage().getScaledInstance(132, 82, Image.SCALE_SMOOTH);
                photoPreview.setIcon(new ImageIcon(scaled));
                photoPreview.setText("");
                photoPathLabel.setText(resolved.getFileName().toString());
                return;
            }
        }
        photoPreview.setIcon(null);
        photoPreview.setText("Belum ada foto");
        photoPathLabel.setText("Opsional (JPG / PNG).");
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
            Integer parsedYear = null;
            String rawYear = yearField.getText().trim();
            if (!rawYear.isEmpty()) {
                int y = Integer.parseInt(rawYear);
                if (y < 1950 || y > 2100) {
                    throw new IllegalArgumentException("Tahun kendaraan harus antara 1950 hingga 2100.");
                }
                parsedYear = y;
            }
            CustomerVehicle vehicle = new CustomerVehicle(
                    existing == null ? 0 : existing.id(),
                    customerId,
                    brandField.getText(),
                    modelField.getText(),
                    plateField.getText(),
                    parsedYear,
                    colorField.getText(),
                    notesArea.getText(),
                    selectedPhotoPath,
                    defaultCheck.isSelected()
            );
            context.vehicles.save(vehicle);
            saved = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Tahun kendaraan harus berupa angka 4 digit (contoh: 2022).",
                    "Input tidak valid", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal menyimpan mobil", JOptionPane.WARNING_MESSAGE);
        }
    }
}
