package id.pandawamotor.ui;

import id.pandawamotor.AppContext;
import id.pandawamotor.model.Models.OtpChallenge;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegisterDialog extends JDialog {
    private final AppContext context;
    private JTextField name, email, phone;
    private JPasswordField password, confirm;

    public RegisterDialog(JFrame owner, AppContext context) {
        super(owner, "Registrasi Pelanggan", true); this.context = context;
        setContentPane(build()); Theme.fitWindow(this, 480, 620, 420, 460, owner);
    }

    private JPanel build() {
        JPanel root = new JPanel(new BorderLayout()); root.setBackground(Theme.BACKGROUND); root.setBorder(new EmptyBorder(22, 24, 22, 24));
        JPanel card = Theme.card(); card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel title = Theme.heading("Buat akun pelanggan"); title.setAlignmentX(Component.LEFT_ALIGNMENT); card.add(title);
        JLabel subtitle = Theme.muted("<html>Daftar dengan verifikasi OTP untuk membeli sparepart dan booking servis.</html>"); subtitle.setAlignmentX(Component.LEFT_ALIGNMENT); card.add(Box.createVerticalStrut(6)); card.add(subtitle);
        card.add(Box.createVerticalStrut(22));
        name = addField(card, "NAMA LENGKAP", false);
        email = addField(card, "EMAIL", false);
        phone = addField(card, "NOMOR TELEPON", false);
        password = (JPasswordField) addField(card, "PASSWORD (MINIMAL 8 KARAKTER)", true);
        confirm = (JPasswordField) addField(card, "ULANGI PASSWORD", true);
        card.add(Box.createVerticalStrut(8));
        JButton save = Theme.primary("VERIFIKASI OTP & BUAT AKUN"); save.setAlignmentX(Component.LEFT_ALIGNMENT); save.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        save.addActionListener(e -> register()); card.add(save);
        card.add(Box.createVerticalStrut(10));
        JLabel note = Theme.muted("<html>Kode OTP 6 digit diperlukan untuk memastikan akun pelanggan valid.</html>"); note.setFont(new Font("Segoe UI", Font.PLAIN, 10)); note.setAlignmentX(Component.LEFT_ALIGNMENT); card.add(note);
        root.add(Theme.scrollForm(card), BorderLayout.CENTER); return root;
    }

    private JTextField addField(JPanel parent, String label, boolean secret) {
        JLabel l = new JLabel(label); l.setFont(new Font("Segoe UI", Font.BOLD, 10)); l.setForeground(Theme.MUTED); l.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(l); parent.add(Box.createVerticalStrut(6));
        JTextField f = secret ? Theme.passwordField(25) : Theme.textField(25);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); f.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(f); parent.add(Box.createVerticalStrut(13)); return f;
    }

    private void register() {
        String p = new String(password.getPassword()); String c = new String(confirm.getPassword());
        if (!p.equals(c)) { JOptionPane.showMessageDialog(this, "Konfirmasi password tidak sama."); return; }
        try {
            context.auth.validateRegistration(name.getText(), email.getText(), phone.getText(), p);
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            OtpChallenge challenge;
            try {
                challenge = context.auth.requestOtp(email.getText(), phone.getText(), "REGISTER");
            } finally {
                setCursor(Cursor.getDefaultCursor());
            }
            OtpVerificationDialog otpDialog = new OtpVerificationDialog(
                    this, context, email.getText(), phone.getText(), "REGISTER", challenge);
            otpDialog.setVisible(true);
            if (!otpDialog.isVerified()) {
                return;
            }
            context.auth.register(name.getText(), email.getText(), phone.getText(), p);
            JOptionPane.showMessageDialog(this, "Akun berhasil diverifikasi dan dibuat. Silakan masuk menggunakan email, password, dan kode OTP.", "Registrasi berhasil", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Registrasi gagal", JOptionPane.WARNING_MESSAGE); }
    }
}
