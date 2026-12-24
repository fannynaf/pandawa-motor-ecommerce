package id.pandawamotor.ui;

import id.pandawamotor.model.Models.ServiceItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.math.BigDecimal;

public class ServiceDialog extends JDialog {
    private final ServiceItem existing;
    private JTextField name;
    private JSpinner price;
    private JCheckBox priceNotSet;
    private JTextArea description;
    private ServiceItem result;

    public ServiceDialog(JFrame owner, ServiceItem existing) {
        super(owner, existing == null ? "Tambah Layanan Bengkel" : "Edit Layanan dan Estimasi Harga", true);
        this.existing = existing;
        setContentPane(build());
        Theme.fitWindow(this, 650, 565, 520, 440, owner);
        populate();
    }

    public ServiceItem getResult() { return result; }

    private JPanel build() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel form = Theme.card();
        form.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        name = Theme.textField(24);
        price = Theme.rupiahSpinner(0L, 1_000L);
        priceNotSet = new JCheckBox("Belum ada estimasi harga, perlu konfirmasi bengkel");
        priceNotSet.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        priceNotSet.setForeground(Theme.MUTED);
        priceNotSet.setOpaque(false);
        priceNotSet.addActionListener(e -> price.setEnabled(!priceNotSet.isSelected()));

        JPanel pricePanel = new JPanel();
        pricePanel.setOpaque(false);
        pricePanel.setLayout(new BoxLayout(pricePanel, BoxLayout.Y_AXIS));
        JPanel amountRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        amountRow.setOpaque(false);
        amountRow.add(new JLabel("Rp"));
        amountRow.add(price);
        pricePanel.add(amountRow);
        pricePanel.add(Box.createVerticalStrut(6));
        pricePanel.add(priceNotSet);
        JLabel priceHint = Theme.muted("Harga ini akan tampil sebagai estimasi layanan pada katalog pelanggan dan formulir Booking Servis.");
        priceHint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        priceHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel separateFeeHint = Theme.muted("Bukan biaya pasang sparepart. Tarif pemasangan diatur terpisah melalui tombol Tarif pasang sparepart.");
        separateFeeHint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        separateFeeHint.setForeground(Theme.NAVY);
        separateFeeHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        pricePanel.add(Box.createVerticalStrut(3));
        pricePanel.add(priceHint);
        pricePanel.add(Box.createVerticalStrut(3));
        pricePanel.add(separateFeeHint);

        description = new JTextArea(5, 24);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFont(Theme.FONT);
        description.setBorder(new EmptyBorder(9, 10, 9, 10));

        row(form, g, 0, "Nama layanan", name);
        row(form, g, 1, "Harga jasa / estimasi", pricePanel);

        g.gridx = 0;
        g.gridy = 2;
        g.weightx = 0;
        g.weighty = 0;
        g.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Deskripsi"), g);
        g.gridx = 1;
        g.weightx = 1;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        JScrollPane descriptionScroll = new JScrollPane(description);
        descriptionScroll.setBorder(new LineBorder(Theme.BORDER));
        descriptionScroll.setPreferredSize(new Dimension(320, 150));
        form.add(descriptionScroll, g);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton cancel = Theme.secondary("Batal");
        cancel.addActionListener(e -> dispose());
        JButton save = Theme.primary("Simpan");
        save.addActionListener(e -> save());
        actions.add(cancel);
        actions.add(save);

        root.add(Theme.scrollForm(form), BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        return root;
    }

    private void row(JPanel panel, GridBagConstraints g, int y, String title, Component component) {
        g.gridx = 0;
        g.gridy = y;
        g.weightx = 0;
        g.weighty = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(title), g);
        g.gridx = 1;
        g.weightx = 1;
        panel.add(component, g);
    }

    private void populate() {
        if (existing != null) {
            name.setText(existing.name());
            description.setText(existing.description());
            if (existing.price() == null) {
                priceNotSet.setSelected(true);
                price.setValue(0L);
            } else {
                priceNotSet.setSelected(false);
                price.setValue(existing.price().longValue());
            }
        } else {
            priceNotSet.setSelected(false);
            price.setValue(0L);
        }
        price.setEnabled(!priceNotSet.isSelected());
    }

    private void save() {
        try {
            if (name.getText().isBlank()) throw new IllegalArgumentException("Nama layanan wajib diisi.");
            price.commitEdit();
            long enteredAmount = ((Number) price.getValue()).longValue();
            if (!priceNotSet.isSelected() && enteredAmount <= 0L) {
                throw new IllegalArgumentException("Masukkan estimasi harga lebih dari Rp0 atau centang opsi belum ada estimasi harga.");
            }
            BigDecimal amount = priceNotSet.isSelected() ? null : BigDecimal.valueOf(enteredAmount);
            result = new ServiceItem(existing == null ? 0 : existing.id(), name.getText().trim(),
                    description.getText().trim(), amount, existing == null || existing.active());
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage() == null ? "Nominal harga tidak valid. Periksa kembali angka yang dimasukkan." : ex.getMessage(),
                    "Data layanan belum valid", JOptionPane.WARNING_MESSAGE);
        }
    }
}
