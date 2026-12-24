package id.pandawamotor.ui;

import id.pandawamotor.AppContext;
import id.pandawamotor.model.Models.OtpChallenge;
import id.pandawamotor.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Modal 6-digit OTP verification dialog used for customer login and registration.
 */
public class OtpVerificationDialog extends JDialog {
    private final AppContext context;
    private final String email;
    private final String phone;
    private final String purpose;

    private OtpChallenge currentChallenge;
    private boolean verified;

    private JTextField otpField;
    private JLabel countdownLabel;
    private JLabel deliveryHeaderLabel;
    private JLabel deliveryDetailLabel;
    private final boolean initialRemember;
    private JCheckBox rememberDeviceCheck;
    private JButton verifyButton;
    private JButton resendButton;
    private Timer countdownTimer;

    public OtpVerificationDialog(Window owner, AppContext context, String email, String phone,
                                 String purpose, OtpChallenge initialChallenge) {
        this(owner, context, email, phone, purpose, initialChallenge, false);
    }

    public OtpVerificationDialog(Window owner, AppContext context, String email, String phone,
                                 String purpose, OtpChallenge initialChallenge, boolean initialRemember) {
        super(owner, "Verifikasi Kode OTP", ModalityType.APPLICATION_MODAL);
        this.context = context;
        this.email = email;
        this.phone = phone;
        this.purpose = purpose;
        this.currentChallenge = initialChallenge;
        this.initialRemember = initialRemember;

        setContentPane(buildContent());
        Theme.fitWindow(this, 480, 510, 420, 400, owner);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { stopTimer(); }
            @Override public void windowClosing(WindowEvent e) { stopTimer(); }
        });
        startCountdown();
    }

    public boolean isVerified() {
        return verified;
    }

    public boolean isRememberDevice() {
        return rememberDeviceCheck != null && rememberDeviceCheck.isSelected();
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = Theme.heading("LOGIN".equalsIgnoreCase(purpose)
                ? "Verifikasi OTP Login"
                : "Verifikasi OTP Registrasi");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(6));

        JLabel subtitle = new JLabel("<html>Masukkan 6 digit kode OTP yang dikirim ke email <b>"
                + escapeHtml(maskEmail(email)) + "</b>.</html>");
        subtitle.setFont(Theme.FONT);
        subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(14));

        JPanel infoBox = new JPanel();
        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
        infoBox.setBackground(new Color(236, 246, 253));
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(185, 216, 240), 1, true),
                new EmptyBorder(10, 12, 10, 12)));
        infoBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        deliveryHeaderLabel = new JLabel();
        deliveryHeaderLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        deliveryHeaderLabel.setForeground(Theme.BLUE);
        deliveryHeaderLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        deliveryDetailLabel = new JLabel();
        deliveryDetailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoBox.add(deliveryHeaderLabel);
        infoBox.add(Box.createVerticalStrut(4));
        infoBox.add(deliveryDetailLabel);
        updateDeliveryBanner();

        card.add(infoBox);
        card.add(Box.createVerticalStrut(16));

        JLabel fieldLabel = new JLabel("KODE OTP (6 DIGIT)");
        fieldLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        fieldLabel.setForeground(Theme.MUTED);
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(fieldLabel);
        card.add(Box.createVerticalStrut(6));

        otpField = Theme.textField(12);
        otpField.setFont(new Font("Consolas", Font.BOLD, 20));
        otpField.setHorizontalAlignment(SwingConstants.CENTER);
        otpField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        otpField.setAlignmentX(Component.LEFT_ALIGNMENT);
        otpField.addActionListener(e -> doVerify());
        card.add(otpField);
        card.add(Box.createVerticalStrut(8));

        countdownLabel = new JLabel("Berlaku selama " + AuthService.OTP_EXPIRY_MINUTES + " menit");
        countdownLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        countdownLabel.setForeground(Theme.BLUE);
        countdownLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(countdownLabel);
        if ("LOGIN".equalsIgnoreCase(purpose)) {
            card.add(Box.createVerticalStrut(12));
            rememberDeviceCheck = new JCheckBox("Ingat perangkat ini (" + AuthService.TRUSTED_DEVICE_DAYS + " hari tanpa OTP)", initialRemember);
            rememberDeviceCheck.setOpaque(false);
            rememberDeviceCheck.setForeground(Theme.NAVY);
            rememberDeviceCheck.setFont(new Font("Segoe UI", Font.BOLD, 12));
            rememberDeviceCheck.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(rememberDeviceCheck);
        }
        card.add(Box.createVerticalStrut(16));

        verifyButton = Theme.primary("VERIFIKASI & LANJUTKAN");
        verifyButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        verifyButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        verifyButton.addActionListener(e -> doVerify());
        card.add(verifyButton);
        card.add(Box.createVerticalStrut(10));

        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 10, 0));
        bottomRow.setOpaque(false);
        bottomRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottomRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        resendButton = Theme.secondary("Kirim Ulang OTP");
        resendButton.addActionListener(e -> doResend());
        JButton cancelButton = Theme.secondary("Batal");
        cancelButton.addActionListener(e -> {
            verified = false;
            stopTimer();
            dispose();
        });
        bottomRow.add(resendButton);
        bottomRow.add(cancelButton);
        card.add(bottomRow);

        root.add(Theme.scrollForm(card), BorderLayout.CENTER);
        return root;
    }

    private void updateDeliveryBanner() {
        if (currentChallenge != null && currentChallenge.deliveredViaSmtp()) {
            deliveryHeaderLabel.setText("EMAIL OTP TERKIRIM VIA SMTP");
            deliveryHeaderLabel.setForeground(Theme.GREEN);
            deliveryDetailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            deliveryDetailLabel.setForeground(Theme.TEXT);
            deliveryDetailLabel.setText("<html>Silakan cek kotak masuk (atau folder Spam) pada email <b>"
                    + escapeHtml(maskEmail(email)) + "</b>.</html>");
        } else {
            deliveryHeaderLabel.setText("MODE FALLBACK LOKAL (SMTP TIDAK AKTIF)");
            deliveryHeaderLabel.setForeground(Theme.AMBER);
            deliveryDetailLabel.setFont(new Font("Consolas", Font.BOLD, 22));
            deliveryDetailLabel.setForeground(Theme.NAVY_DARK);
            deliveryDetailLabel.setText(formatCode(currentChallenge == null ? "" : currentChallenge.code()));
        }
    }

    private void startCountdown() {
        stopTimer();
        updateCountdownLabel();
        countdownTimer = new Timer(1000, e -> updateCountdownLabel());
        countdownTimer.start();
    }

    private void stopTimer() {
        if (countdownTimer != null) {
            countdownTimer.stop();
            countdownTimer = null;
        }
    }

    private void updateCountdownLabel() {
        if (currentChallenge == null || currentChallenge.expiresAt() == null) return;
        long seconds = Duration.between(LocalDateTime.now(), currentChallenge.expiresAt()).getSeconds();
        if (seconds <= 0) {
            countdownLabel.setText("Kode OTP telah kedaluwarsa. Klik Kirim Ulang OTP.");
            countdownLabel.setForeground(Theme.RED);
            verifyButton.setEnabled(false);
            stopTimer();
        } else {
            long mins = seconds / 60;
            long secs = seconds % 60;
            countdownLabel.setText(String.format("Sisa waktu berlaku: %02d:%02d", mins, secs));
            countdownLabel.setForeground(seconds <= 60 ? Theme.AMBER : Theme.BLUE);
            verifyButton.setEnabled(true);
        }
    }

    private void doVerify() {
        try {
            context.auth.verifyOtp(email, purpose, otpField.getText());
            verified = true;
            stopTimer();
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Verifikasi OTP Gagal", JOptionPane.WARNING_MESSAGE);
            otpField.requestFocusInWindow();
            otpField.selectAll();
        }
    }

    private void doResend() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        resendButton.setEnabled(false);
        try {
            currentChallenge = context.auth.requestOtp(email, phone, purpose);
            updateDeliveryBanner();
            otpField.setText("");
            verifyButton.setEnabled(true);
            startCountdown();
            String msg = currentChallenge.deliveredViaSmtp()
                    ? "Kode OTP baru telah dikirim ke email " + maskEmail(email) + " dan berlaku selama "
                      + AuthService.OTP_EXPIRY_MINUTES + " menit."
                    : "Kode OTP baru telah dibuat (mode fallback lokal) dan berlaku selama "
                      + AuthService.OTP_EXPIRY_MINUTES + " menit.";
            JOptionPane.showMessageDialog(this, msg, "OTP Diperbarui", JOptionPane.INFORMATION_MESSAGE);
            otpField.requestFocusInWindow();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Mengirim Ulang OTP", JOptionPane.WARNING_MESSAGE);
        } finally {
            resendButton.setEnabled(true);
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private static String formatCode(String code) {
        if (code == null || code.length() != 6) return code == null ? "" : code;
        return code.substring(0, 3) + " " + code.substring(3);
    }

    private static String maskEmail(String email) {
        if (email == null || !email.contains("@")) return email == null ? "" : email;
        String[] parts = email.split("@", 2);
        String local = parts[0];
        String maskedLocal = local.length() <= 2 ? local.charAt(0) + "***"
                : local.substring(0, 2) + "***" + local.charAt(local.length() - 1);
        return maskedLocal + "@" + parts[1];
    }

    private static String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
