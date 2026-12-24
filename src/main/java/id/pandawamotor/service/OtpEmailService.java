package id.pandawamotor.service;

import id.pandawamotor.config.AppConfig;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Provider-agnostic SMTP email service for 6-digit OTP verification.
 * Supports any SMTP server (Gmail, Outlook/Office 365, Yahoo, Zoho, Brevo, Mailtrap,
 * Mailgun, Amazon SES, cPanel/custom domain SMTP, and local Mailpit/MailHog relays)
 * with STARTTLS, SSL/SMTPS, or NONE security modes.
 *
 * Configuration priority: PANDAWA_MAIL_* env vars -> config/mail.properties -> application.properties.
 */
@Service
public class OtpEmailService {
    private static final Logger log = LoggerFactory.getLogger(OtpEmailService.class);

    private final Environment env;

    public OtpEmailService(Environment env) {
        this.env = env;
    }

    public boolean isSmtpConfigured() {
        String host = resolveHost();
        if (host.isBlank()) {
            return false;
        }
        if (!resolveAuthEnabled()) {
            // Unauthenticated SMTP relays (e.g. MailHog / Mailpit / internal relay) only need host & sender address
            return !resolveFromEmail().isBlank();
        }
        return !resolveUsername().isBlank() && !resolvePassword().isBlank();
    }

    public boolean isLocalFallbackAllowed() {
        String raw = AppConfig.get("otp.allow.local.fallback",
                env.getProperty("pandawa.otp.allow-local-fallback", "false"));
        return "true".equalsIgnoreCase(raw);
    }

    /**
     * Sends an OTP email via configured SMTP server.
     *
     * @return {@code true} if delivered via SMTP, or {@code false} if local fallback mode is explicitly enabled.
     */
    public boolean sendOtp(String recipientEmail, String code, String purpose, int expiryMinutes) {
        if (recipientEmail == null || recipientEmail.isBlank()) {
            throw new IllegalArgumentException("Alamat email tujuan OTP wajib diisi.");
        }
        String target = recipientEmail.trim();
        boolean allowFallback = isLocalFallbackAllowed();

        if (!isSmtpConfigured()) {
            if (allowFallback) {
                log.warn("SMTP belum dikonfigurasi. Menggunakan mode fallback lokal untuk OTP {}.", target);
                return false;
            }
            throw new IllegalStateException(
                    "Konfigurasi SMTP belum lengkap. Salin config/mail.properties.example menjadi " +
                    "config/mail.properties lalu isi host, port, security (STARTTLS/SSL/NONE), " +
                    "username, dan password SMTP Anda (atau atur di application.properties / env PANDAWA_MAIL_*)."
            );
        }

        if (target.toLowerCase().endsWith(".local") && resolveAuthEnabled()) {
            if (allowFallback) {
                log.warn("Alamat {} berakhiran .local; menggunakan fallback lokal.", target);
                return false;
            }
            throw new IllegalArgumentException(
                    "Email '" + target + "' berakhiran .local tidak dapat menerima email SMTP publik. " +
                    "Silakan daftar atau gunakan alamat email aktif untuk menerima kode OTP."
            );
        }

        try {
            JavaMailSenderImpl sender = buildMailSender();
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());

            String fromEmail = resolveFromEmail();
            String fromName = resolveFromName();
            helper.setFrom(new InternetAddress(fromEmail, fromName, StandardCharsets.UTF_8.name()));
            helper.setTo(target);

            boolean isLogin = "LOGIN".equalsIgnoreCase(purpose);
            String actionLabel = isLogin ? "Login Akun" : "Registrasi Akun";
            helper.setSubject("[Pandawa Motor] Kode Verifikasi OTP " + actionLabel);
            helper.setText(buildPlainText(code, actionLabel, expiryMinutes),
                    buildHtmlBody(code, actionLabel, expiryMinutes));

            sender.send(message);
            log.info("Email OTP ({}) berhasil dikirim melalui SMTP ({}:{}, security={}) ke {}",
                    purpose, sender.getHost(), sender.getPort(), resolveSecurityMode(sender.getPort()), target);
            return true;
        } catch (Exception ex) {
            log.error("Gagal mengirim email OTP melalui SMTP ke {}", target, ex);
            String detail = rootCauseMessage(ex);
            throw new IllegalStateException(
                    "Gagal mengirim kode OTP ke " + target + " melalui SMTP (" + resolveHost() + ":" + resolvePort() + ").\n" +
                    "Periksa host, port, mode keamanan (STARTTLS/SSL/NONE), username, password/App Password, " +
                    "alamat pengirim (mail.from), dan koneksi jaringan Anda.\n" +
                    "Detail: " + detail,
                    ex
            );
        }
    }

    private JavaMailSenderImpl buildMailSender() {
        String host = resolveHost();
        int port = resolvePort();
        boolean authEnabled = resolveAuthEnabled();
        String securityMode = resolveSecurityMode(port);

        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(host);
        sender.setPort(port);
        sender.setDefaultEncoding(StandardCharsets.UTF_8.name());

        if (authEnabled) {
            String username = resolveUsername();
            String password = resolvePassword();
            // Gmail App Passwords are often copied with spaces (e.g. "abcd efgh ijkl mnop")
            if ("smtp.gmail.com".equalsIgnoreCase(host)) {
                password = password.replaceAll("\\s+", "");
            }
            sender.setUsername(username);
            sender.setPassword(password);
        }

        Properties props = sender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", String.valueOf(authEnabled));

        boolean useSsl = "SSL".equals(securityMode);
        boolean useStartTls = "STARTTLS".equals(securityMode);

        props.put("mail.smtp.ssl.enable", String.valueOf(useSsl));
        props.put("mail.smtp.starttls.enable", String.valueOf(useStartTls));
        props.put("mail.smtp.starttls.required", String.valueOf(useStartTls));

        if (useSsl || useStartTls) {
            String protocols = resolveProp("mail.smtp.ssl.protocols",
                    "spring.mail.properties.mail.smtp.ssl.protocols", "TLSv1.2 TLSv1.3");
            if (!protocols.isBlank()) {
                props.put("mail.smtp.ssl.protocols", protocols);
            }
            String sslTrust = resolveProp("mail.smtp.ssl.trust",
                    "spring.mail.properties.mail.smtp.ssl.trust", "");
            if (!sslTrust.isBlank()) {
                props.put("mail.smtp.ssl.trust", sslTrust);
            }
        }

        props.put("mail.smtp.connectiontimeout",
                resolveProp("mail.smtp.connectiontimeout", "spring.mail.properties.mail.smtp.connectiontimeout", "10000"));
        props.put("mail.smtp.timeout",
                resolveProp("mail.smtp.timeout", "spring.mail.properties.mail.smtp.timeout", "10000"));
        props.put("mail.smtp.writetimeout",
                resolveProp("mail.smtp.writetimeout", "spring.mail.properties.mail.smtp.writetimeout", "10000"));

        String debug = resolveProp("mail.debug", "spring.mail.properties.mail.debug", "false");
        if ("true".equalsIgnoreCase(debug)) {
            props.put("mail.debug", "true");
        }
        return sender;
    }

    private String resolveHost() {
        return AppConfig.get("mail.host", env.getProperty("spring.mail.host", ""));
    }

    private int resolvePort() {
        String raw = AppConfig.get("mail.port", env.getProperty("spring.mail.port", "587"));
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            return 587;
        }
    }

    private boolean resolveAuthEnabled() {
        String raw = resolveProp("mail.smtp.auth", "spring.mail.properties.mail.smtp.auth", "true");
        return !"false".equalsIgnoreCase(raw);
    }

    /**
     * Resolves SMTP transport security mode: STARTTLS, SSL, or NONE.
     * Supports explicit mail.security / pandawa.mail.security, legacy ssl/starttls booleans,
     * or sensible port-based defaults (465 -> SSL, 25/1025 without auth -> NONE, otherwise STARTTLS).
     */
    private String resolveSecurityMode(int port) {
        String explicit = AppConfig.get("mail.security", env.getProperty("pandawa.mail.security", ""));
        if (!explicit.isBlank()) {
            String normalized = explicit.trim().toUpperCase();
            if ("SSL".equals(normalized) || "SMTPS".equals(normalized) || "TLS_IMPLICIT".equals(normalized)) {
                return "SSL";
            }
            if ("NONE".equals(normalized) || "PLAIN".equals(normalized) || "OFF".equals(normalized)) {
                return "NONE";
            }
            return "STARTTLS";
        }

        String sslFlag = resolveProp("mail.smtp.ssl.enable", "spring.mail.properties.mail.smtp.ssl.enable", "");
        if ("true".equalsIgnoreCase(sslFlag)) {
            return "SSL";
        }
        String startTlsFlag = resolveProp("mail.smtp.starttls.enable", "spring.mail.properties.mail.smtp.starttls.enable", "");
        if ("false".equalsIgnoreCase(startTlsFlag)) {
            return port == 465 ? "SSL" : "NONE";
        }
        if (port == 465) {
            return "SSL";
        }
        if (!resolveAuthEnabled() && (port == 25 || port == 1025)) {
            return "NONE";
        }
        return "STARTTLS";
    }

    private String resolveUsername() {
        return AppConfig.get("mail.username", env.getProperty("spring.mail.username", ""));
    }

    private String resolvePassword() {
        return AppConfig.get("mail.password", env.getProperty("spring.mail.password", ""));
    }

    private String resolveFromEmail() {
        String from = AppConfig.get("mail.from", env.getProperty("pandawa.mail.from", ""));
        if (!from.isBlank()) return from;
        String user = resolveUsername();
        if (!user.isBlank() && user.contains("@")) return user;
        return "no-reply@pandawamotor.local";
    }

    private String resolveFromName() {
        return AppConfig.get("mail.from.name",
                env.getProperty("pandawa.mail.from-name", "PT. Pandawa Motor Kemakmuran"));
    }

    private String resolveProp(String appKey, String springKey, String fallback) {
        return AppConfig.get(appKey, env.getProperty(springKey, fallback));
    }

    private static String buildPlainText(String code, String actionLabel, int expiryMinutes) {
        return "PT. Pandawa Motor Kemakmuran\n\n" +
                "Kode OTP untuk " + actionLabel + " Anda adalah: " + code + "\n" +
                "Kode ini berlaku selama " + expiryMinutes + " menit dan hanya dapat digunakan satu kali.\n\n" +
                "Demi keamanan akun Anda, jangan bagikan kode ini kepada siapa pun.";
    }

    private static String buildHtmlBody(String code, String actionLabel, int expiryMinutes) {
        String spaced = code != null && code.length() == 6
                ? code.substring(0, 3) + " " + code.substring(3)
                : code;
        return """
                <div style="font-family: 'Segoe UI', Arial, sans-serif; background:#F3F7FB; padding:24px;">
                  <div style="max-width:480px; margin:0 auto; background:#FFFFFF; border:1px solid #E1E9F2; border-radius:12px; overflow:hidden;">
                    <div style="background:#0A305B; color:#FFFFFF; padding:18px 24px;">
                      <div style="font-size:12px; letter-spacing:1px; opacity:0.85;">PT. PANDAWA MOTOR KEMAKMURAN</div>
                      <div style="font-size:18px; font-weight:700; margin-top:4px;">Verifikasi OTP %s</div>
                    </div>
                    <div style="padding:24px; color:#1C2B3D;">
                      <p style="margin:0 0 12px 0; font-size:14px;">Gunakan kode verifikasi berikut untuk melanjutkan proses <b>%s</b>:</p>
                      <div style="background:#ECF6FD; border:1px solid #B9D8F0; border-radius:10px; padding:16px; text-align:center; margin:16px 0;">
                        <span style="font-family:Consolas, monospace; font-size:30px; font-weight:700; letter-spacing:4px; color:#051B37;">%s</span>
                      </div>
                      <p style="margin:0 0 10px 0; font-size:13px; color:#5D7184;">Kode ini berlaku selama <b>%d menit</b> dan hanya berlaku untuk satu kali verifikasi.</p>
                      <p style="margin:0; font-size:12px; color:#8A99A8;">Jika Anda tidak meminta kode ini, abaikan email ini dan jangan bagikan kode OTP kepada siapa pun.</p>
                    </div>
                  </div>
                </div>
                """.formatted(actionLabel, actionLabel.toLowerCase(), spaced, expiryMinutes);
    }

    private static String rootCauseMessage(Throwable ex) {
        Throwable cur = ex;
        while (cur.getCause() != null) {
            cur = cur.getCause();
        }
        return cur.getMessage() == null ? cur.getClass().getSimpleName() : cur.getMessage();
    }
}
