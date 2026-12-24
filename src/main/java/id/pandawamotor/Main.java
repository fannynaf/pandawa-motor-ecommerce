package id.pandawamotor;

import id.pandawamotor.config.ConnectionFactory;
import id.pandawamotor.config.SchemaMigrator;
import id.pandawamotor.ui.PublicHomeFrame;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;
import java.awt.*;

@SpringBootApplication
public class Main {
    public static void main(String[] args) {
        boolean verifyOnly = java.util.Arrays.asList(args).contains("--verify-spring");
        if (!verifyOnly) {
            configureLookAndFeel();
        }

        ConfigurableApplicationContext springContext = new SpringApplicationBuilder(Main.class)
                .headless(verifyOnly)
                .web(WebApplicationType.NONE)
                .run(args);

        AppContext context = springContext.getBean(AppContext.class);
        SchemaMigrator migrator = springContext.getBean(SchemaMigrator.class);

        if (verifyOnly) {
            String sampleHash = id.pandawamotor.util.PasswordUtil.hash("Demo@123");
            if (!id.pandawamotor.util.PasswordUtil.verify("Demo@123", sampleHash)) {
                throw new IllegalStateException("BCrypt verification failed");
            }
            System.out.println("SPRING_BOOT_VERIFY_OK beans=" + springContext.getBeanDefinitionCount()
                    + " dbAvailable=" + ConnectionFactory.isAvailable());
            springContext.close();
            return;
        }

        Runtime.getRuntime().addShutdownHook(new Thread(springContext::close, "spring-shutdown"));

        SwingUtilities.invokeLater(() -> {
            if (ConnectionFactory.isAvailable()) {
                try {
                    migrator.runMigrations();
                    context.auth.ensureDefaultAdmin();
                    context.auth.ensureDemoCustomer();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Database terhubung, tetapi pembaruan struktur atau inisialisasi akun awal gagal:\n" + ex.getMessage(),
                            "Inisialisasi gagal",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
            new PublicHomeFrame(context).setVisible(true);
        });
    }

    private static void configureLookAndFeel() {
        try {
            Class<?> flat = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            flat.getMethod("setup").invoke(null);
        } catch (ReflectiveOperationException ex) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
    }
}
