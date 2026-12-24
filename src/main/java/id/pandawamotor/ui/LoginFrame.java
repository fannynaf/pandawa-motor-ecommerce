package id.pandawamotor.ui;

import id.pandawamotor.AppContext;
import id.pandawamotor.config.ConnectionFactory;
import id.pandawamotor.model.Models.OtpChallenge;
import id.pandawamotor.model.Models.User;
import id.pandawamotor.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;

public class LoginFrame extends JFrame {
    private final AppContext context;
    private final String expectedRole;
    private final JFrame publicHome;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JCheckBox rememberMeCheck;
    private JLabel statusLabel;

    public LoginFrame(AppContext context) {
        this(context, "CUSTOMER", null);
    }

    public LoginFrame(AppContext context, String expectedRole, JFrame publicHome) {
        this.context = context;
        this.expectedRole = expectedRole == null ? "CUSTOMER" : expectedRole;
        this.publicHome = publicHome;
        setTitle("Pandawa Motor | Masuk sebagai " + ("ADMIN".equals(this.expectedRole) ? "Penjual" : "Pembeli"));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(buildContent());
        Theme.fitWindow(this, 1120, 740, 820, 540, null);
        refreshDatabaseStatus();
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new GridLayout(1, 2)); root.setBackground(Theme.WHITE);
        root.add(new HeroPanel());

        JPanel right = new JPanel(new BorderLayout()); right.setBackground(Theme.WHITE);
        JPanel form = new JPanel(); form.setOpaque(false); form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(24, 34, 24, 34));

        JLabel logo = logoLabel(156, 60); logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(logo); form.add(Box.createVerticalStrut(28));
        JLabel title = new JLabel("Masuk sebagai " + ("ADMIN".equals(expectedRole) ? "Penjual" : "Pembeli")); title.setFont(new Font("Segoe UI", Font.BOLD, 27)); title.setForeground(Theme.NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT); form.add(title);
        String subtitleText = "CUSTOMER".equals(expectedRole)
                ? "Masuk dengan email, password, dan verifikasi OTP 6 digit (atau lewati OTP di perangkat tepercaya)."
                : "Gunakan email dan password akun Pandawa Motor Anda.";
        JLabel subtitle = new JLabel("<html>" + subtitleText + "</html>"); subtitle.setFont(Theme.FONT); subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT); form.add(Box.createVerticalStrut(7)); form.add(subtitle);
        form.add(Box.createVerticalStrut(26));

        form.add(fieldLabel("EMAIL")); form.add(Box.createVerticalStrut(7));
        emailField = Theme.textField(25); emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46)); emailField.setText(""); form.add(emailField);
        form.add(Box.createVerticalStrut(18));
        form.add(fieldLabel("PASSWORD")); form.add(Box.createVerticalStrut(7));
        passwordField = Theme.passwordField(25); passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46)); form.add(passwordField);

        JCheckBox show = new JCheckBox("Tampilkan password"); show.setOpaque(false); show.setForeground(Theme.MUTED); show.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        show.setAlignmentX(Component.LEFT_ALIGNMENT); show.addActionListener(e -> passwordField.setEchoChar(show.isSelected() ? (char) 0 : '\u2022'));
        form.add(Box.createVerticalStrut(8)); form.add(show);

        if ("CUSTOMER".equals(expectedRole)) {
            rememberMeCheck = new JCheckBox("Ingat saya di perangkat ini (" + AuthService.TRUSTED_DEVICE_DAYS + " hari tanpa OTP)");
            rememberMeCheck.setOpaque(false);
            rememberMeCheck.setForeground(Theme.NAVY);
            rememberMeCheck.setFont(new Font("Segoe UI", Font.BOLD, 12));
            rememberMeCheck.setAlignmentX(Component.LEFT_ALIGNMENT);
            form.add(Box.createVerticalStrut(8));
            form.add(rememberMeCheck);
        }
        form.add(Box.createVerticalStrut(20));

        JButton login = Theme.primary("CUSTOMER".equals(expectedRole) ? "MASUK / VERIFIKASI OTP" : "MASUK KE APLIKASI");
        login.setAlignmentX(Component.LEFT_ALIGNMENT); login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        login.addActionListener(e -> doLogin()); form.add(login);
        form.add(Box.createVerticalStrut(18));

        if ("CUSTOMER".equals(expectedRole)) {
            JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            registerRow.setOpaque(false);
            registerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel noAccount = new JLabel("Belum memiliki akun? ");
            noAccount.setForeground(Theme.MUTED);
            noAccount.setFont(Theme.FONT);
            JLabel register = new JLabel("Daftar sekarang");
            register.setForeground(Theme.BLUE);
            register.setFont(Theme.FONT_BOLD);
            register.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            register.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { new RegisterDialog(LoginFrame.this, context).setVisible(true); }
            });
            registerRow.add(noAccount);
            registerRow.add(register);
            form.add(registerRow);
            form.add(Box.createVerticalStrut(14));
        }

        JPanel demoCard = new JPanel();
        demoCard.setOpaque(true);
        demoCard.setBackground(new Color(239, 247, 253));
        demoCard.setLayout(new BoxLayout(demoCard, BoxLayout.Y_AXIS));
        demoCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(207, 225, 240)),
                new EmptyBorder(10, 12, 10, 12)));
        boolean sellerLogin = "ADMIN".equals(expectedRole);
        String demoEmail = sellerLogin ? "admin@pandawamotor.local" : "pembeli.demo@pandawamotor.local";
        String demoPassword = sellerLogin ? "Admin@123" : "Demo@123";
        String demoTitle = sellerLogin ? "AKUN DEMO PENJUAL" : "AKUN DEMO PEMBELI";
        JLabel demoInfo = new JLabel("<html><b style='color:#123B63'>" + demoTitle + "</b><br><b>Email:</b> " + demoEmail
                + "<br><b>Password:</b> " + demoPassword
                + "<br><span style='font-size:9pt;color:#5D7184'>Akun demo dibuat otomatis saat aplikasi terhubung ke MySQL.</span></html>");
        demoInfo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        demoInfo.setForeground(Theme.TEXT);
        demoInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton fillDemo = Theme.secondary("Isi akun demo");
        fillDemo.setPreferredSize(new Dimension(124, 32));
        fillDemo.setMaximumSize(new Dimension(124, 32));
        fillDemo.setAlignmentX(Component.LEFT_ALIGNMENT);
        fillDemo.addActionListener(e -> {
            emailField.setText(demoEmail);
            passwordField.setText(demoPassword);
        });
        demoCard.add(demoInfo);
        demoCard.add(Box.createVerticalStrut(8));
        demoCard.add(fillDemo);
        demoCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        form.add(demoCard);

        form.add(Box.createVerticalStrut(18));
        statusLabel = new JLabel("Memeriksa koneksi database..."); statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11)); statusLabel.setForeground(Theme.MUTED); statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(statusLabel);
        form.add(Box.createVerticalStrut(12));

        right.add(form, BorderLayout.CENTER); root.add(Theme.scrollForm(right)); return root;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI", Font.BOLD, 10)); l.setForeground(Theme.MUTED); l.setAlignmentX(Component.LEFT_ALIGNMENT); return l;
    }

    private JLabel logoLabel(int width, int height) {
        URL url = getClass().getResource("/images/pandawa-mark.jpg");
        if (url == null) return new JLabel("PANDAWA MOTOR");
        Image image = new ImageIcon(url).getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        JLabel label = new JLabel(new ImageIcon(image)); label.setPreferredSize(new Dimension(width, height)); label.setMaximumSize(new Dimension(width, height));
        label.setAlignmentX(Component.LEFT_ALIGNMENT); return label;
    }

    private void refreshDatabaseStatus() {
        boolean ok = ConnectionFactory.isAvailable();
        if (statusLabel != null) {
            statusLabel.setText(ok ? "Database MySQL terhubung." : "Database belum terhubung. Periksa config/db.properties dan jalankan database.sql.");
            statusLabel.setForeground(ok ? Theme.GREEN : Theme.RED);
        }
    }

    private void doLogin() {
        try {
            User user = context.auth.login(emailField.getText(), new String(passwordField.getPassword()));
            if (!expectedRole.equalsIgnoreCase(user.role())) {
                throw new IllegalArgumentException("Jenis akun tidak sesuai. Silakan gunakan menu login " +
                        ("ADMIN".equals(expectedRole) ? "Penjual / Admin." : "Pembeli."));
            }
            if (!user.isAdmin()) {
                boolean trusted = false;
                try {
                    trusted = context.auth.isTrustedDevice(user);
                } catch (Exception ignored) {
                }
                if (!trusted) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                    OtpChallenge challenge;
                    try {
                        challenge = context.auth.requestOtp(user.email(), user.phone(), "LOGIN");
                    } finally {
                        setCursor(Cursor.getDefaultCursor());
                    }
                    boolean initialRemember = rememberMeCheck != null && rememberMeCheck.isSelected();
                    OtpVerificationDialog otpDialog = new OtpVerificationDialog(
                            this, context, user.email(), user.phone(), "LOGIN", challenge, initialRemember);
                    otpDialog.setVisible(true);
                    if (!otpDialog.isVerified()) {
                        return;
                    }
                    if (otpDialog.isRememberDevice()) {
                        try {
                            context.auth.rememberCurrentDevice(user);
                        } catch (Exception ignored) {
                        }
                    }
                }
            }
            new MainFrame(context, user).setVisible(true);
            if (publicHome != null) publicHome.dispose();
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login gagal", JOptionPane.WARNING_MESSAGE);
            refreshDatabaseStatus();
        }
    }

    private static class HeroPanel extends JPanel {
        private Image image;
        HeroPanel() {
            URL url = getClass().getResource("/images/storefront-hero.jpg");
            if (url != null) image = new ImageIcon(url).getImage();
            setLayout(new BorderLayout()); setBorder(new EmptyBorder(38, 38, 38, 38));
            JPanel top = new JPanel(); top.setOpaque(false); top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
            JLabel brand = new JLabel("PANDAWA MOTOR"); brand.setForeground(Color.WHITE); brand.setFont(new Font("Segoe UI", Font.BOLD, 28));
            JLabel tagline = new JLabel("SOLUTION FOR YOUR CAR MAINTENANCE"); tagline.setForeground(new Color(222, 239, 250)); tagline.setFont(new Font("Segoe UI", Font.BOLD, 10));
            top.add(brand); top.add(Box.createVerticalStrut(6)); top.add(tagline); add(top, BorderLayout.NORTH);
            JPanel bottom = new JPanel(); bottom.setOpaque(false); bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
            JLabel headline = new JLabel("Perawatan kendaraan,"); headline.setFont(new Font("Segoe UI", Font.BOLD, 27)); headline.setForeground(Color.WHITE);
            JLabel headline2 = new JLabel("lebih mudah dan terpercaya."); headline2.setFont(new Font("Segoe UI", Font.BOLD, 27)); headline2.setForeground(Color.WHITE);
            JLabel detail = new JLabel("Sparepart dan layanan bengkel dalam satu aplikasi."); detail.setFont(new Font("Segoe UI", Font.PLAIN, 13)); detail.setForeground(new Color(230, 241, 249));
            bottom.add(headline); bottom.add(headline2); bottom.add(Box.createVerticalStrut(10)); bottom.add(detail); add(bottom, BorderLayout.SOUTH);
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            int w = getWidth(), h = getHeight();
            if (image != null) {
                double scale = Math.max((double) w / image.getWidth(this), (double) h / image.getHeight(this));
                int iw = (int) (image.getWidth(this) * scale), ih = (int) (image.getHeight(this) * scale);
                g2.drawImage(image, (w-iw)/2, (h-ih)/2, iw, ih, this);
            } else { g2.setColor(Theme.NAVY); g2.fillRect(0,0,w,h); }
            g2.setPaint(new GradientPaint(0, 0, new Color(8, 42, 86, 205), 0, h, new Color(5, 36, 75, 225))); g2.fillRect(0,0,w,h);
            g2.setColor(new Color(255,255,255,22)); g2.fillOval(w-170, 120, 260, 260); g2.fillOval(-100, h-230, 280, 280);
            g2.dispose();
        }
    }
}
