package id.pandawamotor.ui;

import id.pandawamotor.model.Models.Product;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class ProductDialog extends JDialog {
    private final Product existing;
    private JTextField code, name, category, price, stock, imagePath;
    private JTextArea description;
    private Product result;

    public ProductDialog(JFrame owner, Product existing, List<String> categories) {
        super(owner, existing == null ? "Tambah Produk" : "Edit Produk", true);
        this.existing = existing;
        setContentPane(build(categories)); Theme.fitWindow(this, 560, 620, 480, 440, owner); populate();
    }

    public Product getResult() { return result; }

    private JPanel build(List<String> categories) {
        JPanel root = new JPanel(new BorderLayout()); root.setBackground(Theme.BACKGROUND); root.setBorder(new EmptyBorder(20, 22, 20, 22));
        JPanel form = Theme.card(); form.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints(); g.insets = new Insets(7, 7, 7, 7); g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        code = Theme.textField(20); name = Theme.textField(20); category = Theme.textField(20); price = Theme.textField(20); stock = Theme.textField(20); imagePath = Theme.textField(20);
        description = new JTextArea(4, 20); description.setLineWrap(true); description.setWrapStyleWord(true); description.setFont(Theme.FONT); description.setBorder(new EmptyBorder(8, 9, 8, 9));
        addRow(form,g,0,"Kode produk",code); addRow(form,g,1,"Nama produk",name); addRow(form,g,2,"Kategori",category);
        addRow(form,g,3,"Harga produk (Rp)",price); addRow(form,g,4,"Stok awal",stock);
        g.gridx=0;g.gridy=5;g.weightx=0;form.add(label("Deskripsi"),g);g.gridx=1;g.weightx=1;form.add(new JScrollPane(description),g);
        JPanel imagePanel = new JPanel(new BorderLayout(6,0)); imagePanel.setOpaque(false); imagePanel.add(imagePath,BorderLayout.CENTER);
        JButton browse = Theme.secondary("Pilih gambar"); browse.addActionListener(e -> chooseImage()); imagePanel.add(browse,BorderLayout.EAST);
        addRow(form,g,6,"Lokasi gambar",imagePanel);
        JLabel hint = Theme.muted("Harga dapat diisi 55000 atau 55.000. Stok maksimal 1.000.000 unit."); hint.setFont(new Font("Segoe UI",Font.PLAIN,10));
        g.gridx=0;g.gridy=7;g.gridwidth=2;form.add(hint,g);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT)); actions.setOpaque(false);
        JButton cancel = Theme.secondary("Batal"); cancel.addActionListener(e -> dispose());
        JButton save = Theme.primary("Simpan produk"); save.addActionListener(e -> save()); actions.add(cancel); actions.add(save);
        root.add(Theme.scrollForm(form),BorderLayout.CENTER); root.add(actions,BorderLayout.SOUTH); return root;
    }

    private JLabel label(String text) { JLabel l = new JLabel(text); l.setForeground(Theme.MUTED); l.setFont(Theme.FONT_BOLD); return l; }
    private void addRow(JPanel p, GridBagConstraints g, int y, String label, Component field) {
        g.gridx=0;g.gridy=y;g.gridwidth=1;g.weightx=0;p.add(label(label),g);g.gridx=1;g.weightx=1;p.add(field,g);
    }
    private void populate() {
        if (existing == null) { code.setText("PRD" + System.currentTimeMillis()%100000); category.setText("Oli & Pelumas"); price.setText("0"); stock.setText("0"); imagePath.setText(""); }
        else { code.setText(existing.code()); name.setText(existing.name()); category.setText(existing.category()); price.setText(existing.price().toPlainString()); stock.setText(String.valueOf(existing.stock())); description.setText(existing.description()); imagePath.setText(existing.imagePath()); }
    }
    private void chooseImage() {
        JFileChooser chooser = new JFileChooser(); chooser.setDialogTitle("Pilih gambar produk");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Path dir = Path.of("uploads"); Files.createDirectories(dir);
                Path source = chooser.getSelectedFile().toPath(); String filename = System.currentTimeMillis() + "_" + source.getFileName().toString().replaceAll("[^A-Za-z0-9._-]", "_");
                Path target = dir.resolve(filename); Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING); imagePath.setText(target.toString().replace('\\','/'));
            } catch (IOException ex) { JOptionPane.showMessageDialog(this,"Gagal menyalin gambar: " + ex.getMessage()); }
        }
    }
    private BigDecimal parseRupiah(String raw) {
        String value = raw == null ? "" : raw.trim().replaceAll("(?i)rp", "").replace(" ", "");
        if (value.isBlank()) throw new IllegalArgumentException("Harga produk wajib diisi.");
        if (value.contains(",")) {
            value = value.replace(".", "").replace(",", ".");
        } else if (value.matches("\\d{1,3}(\\.\\d{3})+")) {
            value = value.replace(".", "");
        }
        try {
            BigDecimal amount = new BigDecimal(value);
            if (amount.scale() > 2 || amount.precision() - amount.scale() > 13) {
                throw new IllegalArgumentException("Harga maksimal 13 digit sebelum koma dan 2 digit desimal.");
            }
            return amount;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Harga harus berupa angka. Contoh: 55000 atau 55.000.");
        }
    }

    private int parseStock(String raw) {
        String value = raw == null ? "" : raw.trim().replace(" ", "");
        if (value.isBlank()) throw new IllegalArgumentException("Stok awal wajib diisi.");
        if (value.matches("\\d{1,3}(\\.\\d{3})+")) value = value.replace(".", "");
        if (!value.matches("\\d+")) {
            throw new IllegalArgumentException("Stok harus berupa bilangan bulat. Contoh: 25 atau 1.000.");
        }
        try {
            int quantity = Integer.parseInt(value);
            if (quantity < 0 || quantity > 1_000_000) {
                throw new IllegalArgumentException("Stok harus berada di antara 0 sampai 1.000.000 unit.");
            }
            return quantity;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Stok harus berupa bilangan bulat. Contoh: 25 atau 1.000.");
        }
    }

    private void save() {
        try {
            String productCode = code.getText().trim();
            String productName = name.getText().trim();
            String productCategory = category.getText().trim();
            if (productCode.isBlank() || productName.isBlank() || productCategory.isBlank()) {
                throw new IllegalArgumentException("Kode, nama, dan kategori produk wajib diisi.");
            }
            if (productCode.length() > 40) throw new IllegalArgumentException("Kode produk maksimal 40 karakter.");
            if (productName.length() > 160) throw new IllegalArgumentException("Nama produk maksimal 160 karakter.");
            if (productCategory.length() > 100) throw new IllegalArgumentException("Kategori maksimal 100 karakter.");

            BigDecimal p = parseRupiah(price.getText());
            int quantity = parseStock(stock.getText());
            if (p.signum() < 0) throw new IllegalArgumentException("Harga produk tidak boleh negatif.");

            result = new Product(existing == null ? 0 : existing.id(), productCode, productName, productCategory,
                    description.getText().trim(), p, quantity, imagePath.getText().trim(), existing == null || existing.active());
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Periksa data produk", JOptionPane.WARNING_MESSAGE);
        }
    }
}
