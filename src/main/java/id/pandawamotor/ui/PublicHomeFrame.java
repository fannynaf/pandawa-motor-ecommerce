package id.pandawamotor.ui;

import id.pandawamotor.AppContext;
import id.pandawamotor.model.Models.Product;
import id.pandawamotor.util.FormatUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.Path2D;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.math.BigDecimal;
import java.io.ByteArrayInputStream;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Public storefront shown before a customer or administrator signs in. */
public class PublicHomeFrame extends JFrame {
    private static final String ADDRESS = "Jl. Raya Kemakmuran No.64, Kel. Marga Jaya, Bekasi Selatan 17141";
    private static final String PHONE = "(021) 88953566";
    private static final String WHATSAPP = "081280900064";
    private static final String EMAIL = "pandawamotorkemakmuran64@gmail.com";
    private static final String INSTAGRAM = "@pandawa.motor.bekasi";
    private static final String MAP_DIRECTIONS_URL = "https://www.google.com/maps/dir/?api=1&destination=Jl.+Raya+Kemakmuran+No.64,+Marga+Jaya,+Bekasi+Selatan,+Bekasi,+Jawa+Barat+17141";

    private final AppContext context;
    private final List<Product> products = new ArrayList<>();
    private JPanel productGrid;
    private JPanel popularGrid;
    private JPanel productSection;
    private JPanel popularSection;
    private JPanel storefrontArea;
    private JPanel homeContent;
    private JPanel productsContent;
    private JPanel servicesContent;
    private JPanel profileContent;
    private JPanel contactContent;
    private JPanel mainContent;
    private JScrollPane mainScroll;
    private final List<JButton> navigationButtons = new ArrayList<>();
    private JTextField searchField;
    private JLabel productCount;
    private JLabel demoNotice;
    private String selectedCategory = "Semua";
    private boolean demoCatalog;
    private final JLabel publicDate = new JLabel();
    private final JLabel publicTime = new JLabel();
    private final javax.swing.Timer publicClock = new javax.swing.Timer(1000, e -> updatePublicClock());

    private void updatePublicClock() {
        var now = java.time.ZonedDateTime.now(id.pandawamotor.util.Schedule.ZONE);
        publicDate.setText(now.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", new Locale("id", "ID"))));
        publicTime.setText(now.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")) + " WIB");
    }

    @Override public void setVisible(boolean visible) {
        if (visible) { updatePublicClock(); publicClock.start(); }
        else publicClock.stop();
        super.setVisible(visible);
    }

    @Override public void dispose() {
        publicClock.stop();
        super.dispose();
    }

    public PublicHomeFrame(AppContext context) {
        this.context = context;
        setTitle("Pandawa Motor | Sparepart & Layanan Bengkel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(buildContent());
        Theme.fitMainFrame(this, 1440, 960);
        loadProducts();
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { SwingUtilities.invokeLater(PublicHomeFrame.this::updateProductColumns); }
        });
        mainScroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { SwingUtilities.invokeLater(PublicHomeFrame.this::updateProductColumns); }
        });
        updateProductColumns();
        SwingUtilities.invokeLater(this::updateProductColumns);
        // Swing may transfer initial focus to a lower-page action button. Reset the
        // viewport after layout so every launch starts at the top of the storefront.
        SwingUtilities.invokeLater(() -> {
            if (mainScroll != null) {
                mainScroll.getVerticalScrollBar().setValue(0);
                mainScroll.getViewport().setViewPosition(new Point(0, 0));
            }
        });
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);

        homeContent = buildHomePage();
        mainContent = homeContent;
        mainScroll = new JScrollPane(mainContent);
        mainScroll.setBorder(null);
        mainScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        mainScroll.getViewport().setBackground(Theme.BACKGROUND);
        mainScroll.getVerticalScrollBar().setUnitIncrement(20);
        root.add(mainScroll, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildHomePage() {
        JPanel content = new Theme.ViewportPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(16, 20, 20, 20));
        addSection(content, buildHero(), 12);
        addSection(content, buildBenefitStrip(), 12);
        addSection(content, buildHomeFeatureArea(), 14);
        content.add(buildFooter());
        return content;
    }
    private void addSection(JPanel parent, JComponent component, int gapAfter) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension preferred = component.getPreferredSize();
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(1, preferred.height)));
        parent.add(component);
        parent.add(Box.createVerticalStrut(gapAfter));
    }

    private JPanel buildHomeQuickAccess() {
        JPanel section = new JPanel(new GridLayout(1, 3, 14, 0));
        section.setOpaque(false);
        section.add(homeShortcut("Katalog Sparepart", "Cari komponen kendaraan dan lihat pilihan produk.",
                "Buka Sparepart", this::showProductsPage));
        section.add(homeShortcut("Layanan Bengkel", "Lihat layanan perawatan dan perbaikan kendaraan.",
                "Lihat Layanan", this::showServicesPage));
        section.add(homeShortcut("Kontak & Lokasi", "Temukan alamat bengkel dan hubungi tim kami.",
                "Hubungi Kami", this::showContactPage));
        section.setPreferredSize(new Dimension(0, 148));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 148));
        return section;
    }

    private JPanel homeShortcut(String titleText, String detailText, String buttonText, Runnable action) {
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel title = Theme.heading(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JTextArea detail = profileText(detailText, 2);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JButton actionButton = Theme.secondary(buttonText + "  →");
        actionButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionButton.setMaximumSize(new Dimension(190, 34));
        actionButton.addActionListener(e -> action.run());
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        detail.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(detail);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(8));
        card.add(actionButton);
        return card;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER));

        JPanel top = new JPanel(new BorderLayout(18, 0));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(8, 22, 3, 22));

        JPanel brand = new JPanel(new BorderLayout(10, 0));
        brand.setOpaque(false);
        JLabel mark = new JLabel(loadIcon("/images/pandawa-mark.jpg", 98, 38));
        mark.setPreferredSize(new Dimension(104, 42));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("PANDAWA MOTOR");
        name.setFont(new Font("Segoe UI", Font.BOLD, 18));
        name.setForeground(Theme.NAVY_DARK);
        JLabel sub = new JLabel("<html><div style='width:230px'>SPAREPART &amp; LAYANAN BENGKEL</div></html>");
        sub.setFont(new Font("Segoe UI", Font.BOLD, 12));
        sub.setForeground(Theme.MUTED);
        brandText.add(name);
        brandText.add(Box.createVerticalStrut(3));
        brandText.add(sub);
        brand.add(mark, BorderLayout.WEST);
        brand.add(brandText, BorderLayout.CENTER);
        brand.setPreferredSize(new Dimension(380, 48));
        top.add(brand, BorderLayout.WEST);

        JPanel auth = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        auth.setOpaque(false);
        JButton cart = new Theme.AnimatedCartButton("Keranjang");
        cart.setPreferredSize(new Dimension(154, 40));
        cart.addActionListener(e -> openCustomerLogin("Masuk sebagai pembeli untuk melihat keranjang."));
        JButton account = Theme.primary("Daftar / Login");
        account.setPreferredSize(new Dimension(150, 40));
        account.addActionListener(e -> openAccountChoice());
        JPanel clockPanel = new JPanel(new GridLayout(2, 1, 0, 1));
        clockPanel.setOpaque(false);
        publicDate.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        publicDate.setForeground(Theme.MUTED);
        publicTime.setFont(new Font("Segoe UI", Font.BOLD, 16));
        publicTime.setForeground(Theme.NAVY_DARK);
        publicDate.setHorizontalAlignment(SwingConstants.RIGHT);
        publicTime.setHorizontalAlignment(SwingConstants.RIGHT);
        clockPanel.setPreferredSize(new Dimension(190, 40));
        clockPanel.add(publicDate);
        clockPanel.add(publicTime);
        updatePublicClock();
        auth.add(clockPanel);
        auth.add(cart);
        auth.add(account);
        top.add(auth, BorderLayout.EAST);
        header.add(top, BorderLayout.NORTH);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 3));
        nav.setOpaque(false);
        nav.setBorder(new EmptyBorder(0, 8, 5, 8));
        navigationButtons.clear();
        nav.add(linkButton("Beranda", this::showHomePage, true));
        nav.add(linkButton("Sparepart", this::showProductsPage, false));
        nav.add(linkButton("Layanan Bengkel", this::showServicesPage, false));
        nav.add(linkButton("Tentang Kami", this::showProfilePage, false));
        nav.add(linkButton("Kontak", this::showContactPage, false));
        header.add(nav, BorderLayout.CENTER);
        return header;
    }

    private JButton linkButton(String text, Runnable action, boolean active) {
        JButton button = new JButton(text);
        Theme.styleNavigation(button, active);
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setRolloverEnabled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> action.run());
        navigationButtons.add(button);
        return button;
    }

    private void setActiveNavigation(String label) {
        for (JButton button : navigationButtons) {
            boolean active = button.getText().equals(label);
            Theme.styleNavigation(button, active);
        }
    }

    private JPanel buildHero() {
        JPanel hero = new JPanel(new GridBagLayout());
        hero.setOpaque(true);
        hero.setBackground(new Color(232, 244, 252));
        hero.setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(8, 8, 8, 8)));

        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setBorder(new EmptyBorder(20, 22, 20, 8));
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("SPAREPART & LAYANAN BENGKEL");
        eyebrow.setForeground(Theme.BLUE);
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 14));
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Pandawa Motor");
        title.setForeground(Theme.NAVY_DARK);
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea description = profileText(
                "Sparepart dan layanan perawatan kendaraan di Bekasi dan sekitarnya.", 2);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        description.setForeground(new Color(64, 88, 112));
        description.setMaximumSize(new Dimension(440, 48));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.setBorder(new EmptyBorder(8, 0, 0, 0));
        JButton booking = Theme.primary("Booking Servis");
        booking.setPreferredSize(new Dimension(154, 42));
        booking.addActionListener(e -> openCustomerLogin(
                "Masuk sebagai pembeli untuk membuat booking servis."));
        JButton shop = Theme.secondary("Belanja Sparepart");
        shop.setPreferredSize(new Dimension(166, 42));
        shop.addActionListener(e -> showProductsPage());
        actions.add(booking);
        actions.add(shop);

        copy.add(eyebrow);
        copy.add(Box.createVerticalStrut(9));
        copy.add(title);
        copy.add(Box.createVerticalStrut(8));
        copy.add(description);
        copy.add(Box.createVerticalStrut(12));
        copy.add(actions);

        JComponent car = new CarCoverPanel("/images/pandawa-cover-car.png");
        car.setPreferredSize(new Dimension(500, 236));
        car.setMinimumSize(new Dimension(260, 190));

        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = 0;
        left.weightx = 1.04;
        left.weighty = 1;
        left.fill = GridBagConstraints.BOTH;
        hero.add(copy, left);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = 0;
        right.weightx = 0.96;
        right.weighty = 1;
        right.fill = GridBagConstraints.BOTH;
        right.insets = new Insets(0, 2, 0, 8);
        hero.add(car, right);

        hero.setPreferredSize(new Dimension(1100, 258));
        hero.setMinimumSize(new Dimension(0, 242));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 258));
        return hero;
    }

    /** Draws the original vehicle extracted from the Company Profile cover without recreating it. */
    private static final class CarCoverPanel extends JPanel {
        private final BufferedImage car;

        private CarCoverPanel(String resource) {
            BufferedImage loaded = null;
            try {
                URL url = getClass().getResource(resource);
                if (url != null) loaded = ImageIO.read(url);
            } catch (Exception ignored) { }
            car = loaded;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (car == null || getWidth() < 1 || getHeight() < 1) return;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int insetX = 8;
            int insetY = 8;
            double scale = Math.min((double) (getWidth() - insetX * 2) / car.getWidth(),
                    (double) (getHeight() - insetY * 2) / car.getHeight());
            int width = Math.max(1, (int) Math.round(car.getWidth() * scale));
            int height = Math.max(1, (int) Math.round(car.getHeight() * scale));
            int x = (getWidth() - width) / 2;
            int y = (getHeight() - height) / 2;
            g.drawImage(car, x, y, width, height, null);
            g.dispose();
        }
    }

    private JPanel buildStorefrontArea() {
        JPanel area = new JPanel();
        area.setOpaque(false);
        area.setLayout(new BoxLayout(area, BoxLayout.Y_AXIS));
        area.add(buildCategoryStrip());
        area.add(Box.createVerticalStrut(12));
        area.add(buildProductSection());
        area.add(Box.createVerticalStrut(12));
        area.add(buildPickupBanner());
        storefrontArea = area;
        return area;
    }

    private JPanel buildCategoryStrip() {
        JPanel strip = new JPanel(new BorderLayout(0, 7));
        strip.setOpaque(false);
        JLabel label = new JLabel("Kategori Sparepart");
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(Theme.NAVY);
        strip.add(label, BorderLayout.NORTH);
        JPanel chips = new JPanel(new GridLayout(1, 7, 6, 0));
        chips.setOpaque(false);
        String[] categories = {"Semua", "Sistem Rem", "Filter", "Pengapian", "Oli & Pelumas", "Kelistrikan", "Suspensi"};
        for (String category : categories) chips.add(categoryChip(category));
        strip.add(chips, BorderLayout.CENTER);
        strip.setPreferredSize(new Dimension(0, 70));
        strip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        return strip;
    }

    private JButton categoryChip(String category) {
        boolean selected = category.equals(selectedCategory);
        JButton chip = new JButton(category);
        chip.setFont(new Font("Segoe UI", Font.BOLD, 13));
        chip.setForeground(selected ? Color.WHITE : Theme.NAVY);
        chip.setBackground(selected ? Theme.BLUE : Color.WHITE);
        chip.setBorder(BorderFactory.createCompoundBorder(new LineBorder(selected ? Theme.BLUE : Theme.BORDER, 1, true), new EmptyBorder(6, 5, 6, 5)));
        chip.setPreferredSize(new Dimension(0, 39));
        chip.setFocusPainted(false);
        chip.setFocusable(false);
        chip.setRolloverEnabled(false);
        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chip.addActionListener(e -> {
            selectedCategory = category;
            refreshCategoryChips(chip.getParent());
            refreshProducts();
        });
        return chip;
    }

    private void refreshCategoryChips(Container container) {
        if (container == null) return;
        container.removeAll();
        String[] categories = {"Semua", "Sistem Rem", "Filter", "Pengapian", "Oli & Pelumas", "Kelistrikan", "Suspensi"};
        for (String category : categories) container.add(categoryChip(category));
        container.revalidate();
        container.repaint();
    }

    private JPanel buildProductSection() {
        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setOpaque(false);
        productSection = section;

        JPanel heading = new JPanel(new BorderLayout(18, 0));
        heading.setOpaque(false);
        JPanel titleWrap = new JPanel();
        titleWrap.setOpaque(false);
        titleWrap.setLayout(new BoxLayout(titleWrap, BoxLayout.Y_AXIS));
        JLabel title = Theme.heading("Produk Unggulan");
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        JLabel subtitle = Theme.muted("Pilihan sparepart untuk kebutuhan kendaraan Anda.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleWrap.add(title);
        titleWrap.add(Box.createVerticalStrut(3));
        titleWrap.add(subtitle);
        heading.add(titleWrap, BorderLayout.WEST);

        JPanel searchTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        searchTools.setOpaque(false);
        searchField = new HintTextField("Cari nama produk, kode, atau kategori...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        searchField.setForeground(Theme.TEXT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(8, 10, 8, 10)));
        searchField.setPreferredSize(new Dimension(285, 36));
        searchField.setToolTipText("Cari nama, kode, atau kategori sparepart");
        JButton searchButton = Theme.secondary("Cari");
        searchButton.setPreferredSize(new Dimension(66, 36));
        searchButton.addActionListener(e -> refreshProducts());
        searchTools.add(searchField);
        searchTools.add(searchButton);
        productCount = Theme.muted("Memuat katalog...");
        productCount.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JPanel rightTools = new JPanel();
        rightTools.setOpaque(false);
        rightTools.setLayout(new BoxLayout(rightTools, BoxLayout.Y_AXIS));
        rightTools.add(searchTools);
        rightTools.add(Box.createVerticalStrut(4));
        productCount.setAlignmentX(Component.RIGHT_ALIGNMENT);
        rightTools.add(productCount);
        heading.add(rightTools, BorderLayout.EAST);

        demoNotice = new JLabel("DATA CONTOH");
        demoNotice.setFont(new Font("Segoe UI", Font.BOLD, 12));
        demoNotice.setForeground(new Color(151, 97, 15));
        demoNotice.setOpaque(true);
        demoNotice.setBackground(new Color(255, 244, 218));
        demoNotice.setBorder(new EmptyBorder(4, 8, 4, 8));
        demoNotice.setAlignmentX(Component.RIGHT_ALIGNMENT);
        demoNotice.setVisible(false);
        rightTools.add(Box.createVerticalStrut(3));
        rightTools.add(demoNotice);
        section.add(heading, BorderLayout.NORTH);

        productGrid = new JPanel(new GridLayout(0, 4, 14, 14));
        productGrid.setOpaque(false);
        section.add(productGrid, BorderLayout.CENTER);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshProducts(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshProducts(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshProducts(); }
        });
        section.setPreferredSize(new Dimension(0, 350));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));
        return section;
    }

    private JPanel buildPickupBanner() {
        JPanel banner = new JPanel(new BorderLayout(12, 0));
        banner.setBackground(new Color(231, 244, 252));
        banner.setBorder(new EmptyBorder(11, 14, 11, 14));
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("PESAN ONLINE, AMBIL DI BENGKEL");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(Theme.NAVY);
        JLabel detail = new JLabel("Pilih sparepart saja atau sekalian pemasangan.");
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detail.setForeground(Theme.MUTED);
        copy.add(title);
        copy.add(Box.createVerticalStrut(4));
        copy.add(detail);
        JButton action = Theme.secondary("Cara Pesan");
        action.setPreferredSize(new Dimension(104, 34));
        action.addActionListener(e -> openCustomerLogin("Masuk sebagai pembeli untuk melanjutkan pemesanan."));
        banner.add(copy, BorderLayout.CENTER);
        banner.add(action, BorderLayout.EAST);
        banner.setPreferredSize(new Dimension(0, 68));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        return banner;
    }

    private JPanel buildPopularProductsSection() {
        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setOpaque(false);
        popularSection = section;
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel title = Theme.heading("Produk Lainnya");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel subtitle = Theme.muted("Temukan komponen lain untuk perawatan kendaraan.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        copy.add(title);
        copy.add(Box.createVerticalStrut(3));
        copy.add(subtitle);
        heading.add(copy, BorderLayout.WEST);
        JButton seeAll = new JButton("Lihat Katalog Lengkap  →");
        seeAll.setFont(new Font("Segoe UI", Font.BOLD, 14));
        seeAll.setForeground(Theme.BLUE);
        seeAll.setBackground(Theme.BACKGROUND);
        seeAll.setBorder(new EmptyBorder(6, 8, 6, 8));
        seeAll.setFocusPainted(false);
        seeAll.setFocusable(false);
        seeAll.setRolloverEnabled(false);
        seeAll.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        seeAll.addActionListener(e -> openCustomerLogin("Masuk sebagai pembeli untuk melihat katalog lengkap dan memesan sparepart."));
        heading.add(seeAll, BorderLayout.EAST);
        section.add(heading, BorderLayout.NORTH);
        popularGrid = new JPanel(new GridLayout(0, 4, 12, 12));
        popularGrid.setOpaque(false);
        section.add(popularGrid, BorderLayout.CENTER);
        section.setPreferredSize(new Dimension(0, 300));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        return section;
    }

    private JPanel buildBenefitStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 4, 10, 0));
        strip.setOpaque(false);
        strip.add(benefit("Sparepart Lengkap", "Pilihan komponen kendaraan.", "part"));
        strip.add(benefit("Teknisi Berpengalaman", "Dikerjakan mekanik ahli.", "mechanic"));
        strip.add(benefit("Layanan Berkualitas", "Perawatan rapi dan aman.", "quality"));
        strip.add(benefit("Jadwal Fleksibel", "Atur jadwal sesuai kebutuhan.", "schedule"));
        strip.setPreferredSize(new Dimension(1100, 102));
        strip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));
        return strip;
    }

    private JPanel benefit(String title, String detail, String kind) {
        JPanel panel = Theme.card();
        panel.setLayout(new BorderLayout(10, 0));
        panel.setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(8, 9, 8, 9)));

        JPanel iconBox = new JPanel(new GridBagLayout());
        iconBox.setOpaque(true);
        iconBox.setBackground(new Color(235, 246, 254));
        iconBox.setPreferredSize(new Dimension(46, 46));
        iconBox.add(new JLabel(new Theme.FeatureIcon(kind, 18)));

        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("<html><div style='width:138px'>" + wrapHtml(title, 18) + "</div></html>");
        name.setFont(new Font("Segoe UI", Font.BOLD, 14));
        name.setForeground(Theme.NAVY_DARK);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel desc = new JLabel("<html><div style='width:150px'>" + wrapHtml(detail, 22) + "</div></html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        desc.setForeground(Theme.MUTED);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        copy.add(name);
        copy.add(Box.createVerticalStrut(4));
        copy.add(desc);

        panel.add(iconBox, BorderLayout.WEST);
        panel.add(copy, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(0, 102));
        return panel;
    }

    private JPanel buildHomeFeatureArea() {
        JPanel area = new JPanel(new GridBagLayout());
        area.setOpaque(false);

        JPanel services = Theme.card();
        services.setLayout(new BoxLayout(services, BoxLayout.Y_AXIS));
        services.setBorder(new EmptyBorder(14, 15, 13, 15));

        JLabel serviceTitle = Theme.heading("Layanan Bengkel");
        serviceTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        serviceTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel serviceSubtitle = Theme.muted("Pilihan perawatan kendaraan di Pandawa Motor.");
        serviceSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        serviceSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        services.add(serviceTitle);
        services.add(Box.createVerticalStrut(4));
        services.add(serviceSubtitle);
        services.add(Box.createVerticalStrut(10));

        JPanel serviceGrid = new JPanel(new GridLayout(3, 2, 10, 9));
        serviceGrid.setOpaque(false);
        String[] items = {
                "Spooring dan balancing", "Tune-up dan ganti oli",
                "Nitrogen dan uji emisi", "Service injector dan flushing",
                "Service AC dan electrical", "Penyediaan sparepart kendaraan"
        };
        for (String item : items) serviceGrid.add(homeServiceItem(item));
        serviceGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        services.add(serviceGrid);
        services.add(Box.createVerticalGlue());

        JPanel serviceAction = new JPanel(new BorderLayout(10, 0));
        serviceAction.setOpaque(false);
        serviceAction.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, Theme.BORDER),
                new EmptyBorder(8, 0, 0, 0)));
        JLabel servicePrompt = new JLabel("Butuh perawatan kendaraan?");
        servicePrompt.setFont(new Font("Segoe UI", Font.BOLD, 15));
        servicePrompt.setForeground(Theme.MUTED);
        JButton allServices = Theme.primary("Booking Servis");
        allServices.setPreferredSize(new Dimension(142, 36));
        allServices.addActionListener(e -> openCustomerLogin(
                "Masuk sebagai pembeli untuk membuat booking servis."));
        serviceAction.add(servicePrompt, BorderLayout.CENTER);
        serviceAction.add(allServices, BorderLayout.EAST);
        serviceAction.setAlignmentX(Component.LEFT_ALIGNMENT);
        services.add(Box.createVerticalStrut(9));
        services.add(serviceAction);

        JPanel shop = Theme.card();
        shop.setLayout(new BoxLayout(shop, BoxLayout.Y_AXIS));
        shop.setBorder(new EmptyBorder(13, 14, 13, 14));

        JPanel shopBanner = new JPanel(new BorderLayout(10, 0));
        shopBanner.setOpaque(true);
        shopBanner.setBackground(new Color(232, 244, 252));
        shopBanner.setBorder(new EmptyBorder(10, 12, 10, 10));
        JPanel bannerCopy = new JPanel();
        bannerCopy.setOpaque(false);
        bannerCopy.setLayout(new BoxLayout(bannerCopy, BoxLayout.Y_AXIS));
        JLabel catalogLabel = new JLabel("KATALOG SPAREPART");
        catalogLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        catalogLabel.setForeground(Theme.BLUE);
        JLabel catalogTitle = new JLabel("<html>SPAREPART<br>KENDARAAN</html>");
        catalogTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        catalogTitle.setForeground(Theme.NAVY_DARK);
        JTextArea catalogDescription = profileText(
                "Pilihan komponen untuk kebutuhan perawatan mobil Anda.", 2);
        catalogDescription.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        catalogDescription.setForeground(Theme.MUTED);
        catalogDescription.setLineWrap(true);
        catalogDescription.setWrapStyleWord(true);
        catalogDescription.setPreferredSize(new Dimension(310, 54));
        catalogDescription.setMinimumSize(new Dimension(180, 48));
        catalogDescription.setMaximumSize(new Dimension(320, 60));
        bannerCopy.add(catalogLabel);
        bannerCopy.add(Box.createVerticalStrut(6));
        bannerCopy.add(catalogTitle);
        bannerCopy.add(Box.createVerticalStrut(5));
        bannerCopy.add(catalogDescription);

        JLabel productImage = new JLabel(loadIcon("/images/catalog-brake-disc-hd.jpg", 70, 70));
        productImage.setPreferredSize(new Dimension(70, 70));
        shopBanner.add(bannerCopy, BorderLayout.CENTER);
        shopBanner.add(productImage, BorderLayout.EAST);
        shopBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        shopBanner.setPreferredSize(new Dimension(0, 166));
        shopBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 166));
        shop.add(shopBanner);
        shop.add(Box.createVerticalStrut(9));

        JLabel partsHeading = new JLabel("Pilihan kategori");
        partsHeading.setFont(new Font("Segoe UI", Font.BOLD, 15));
        partsHeading.setForeground(Theme.NAVY);
        partsHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        shop.add(partsHeading);
        shop.add(Box.createVerticalStrut(6));

        JPanel tags = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        tags.setOpaque(false);
        for (String part : new String[]{"Aki", "Filter Oli", "Kampas Rem", "Kaki-kaki"}) {
            JLabel chip = new JLabel(part);
            chip.setFont(new Font("Segoe UI", Font.BOLD, 14));
            chip.setForeground(new Color(49, 83, 111));
            chip.setOpaque(true);
            chip.setBackground(new Color(240, 246, 251));
            chip.setBorder(new CompoundBorder(
                    new LineBorder(new Color(224, 235, 243), 1, true),
                    new EmptyBorder(4, 7, 4, 7)));
            tags.add(chip);
        }
        tags.setAlignmentX(Component.LEFT_ALIGNMENT);
        shop.add(tags);
        shop.add(Box.createVerticalGlue());

        JButton browse = Theme.primary("Lihat Semua Produk  →");
        browse.setAlignmentX(Component.LEFT_ALIGNMENT);
        browse.setPreferredSize(new Dimension(0, 42));
        browse.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        browse.addActionListener(e -> showProductsPage());
        shop.add(Box.createVerticalStrut(11));
        shop.add(browse);

        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = 0;
        left.weightx = 1.42;
        left.weighty = 1;
        left.fill = GridBagConstraints.BOTH;
        left.insets = new Insets(0, 0, 0, 9);
        area.add(services, left);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = 0;
        right.weightx = 0.88;
        right.weighty = 1;
        right.fill = GridBagConstraints.BOTH;
        right.insets = new Insets(0, 9, 0, 0);
        area.add(shop, right);

        area.setPreferredSize(new Dimension(1100, 344));
        area.setMaximumSize(new Dimension(Integer.MAX_VALUE, 344));
        return area;
    }

    private JPanel homeServiceItem(String text) {
        JPanel item = new JPanel(new BorderLayout(8, 0));
        item.setOpaque(true);
        item.setBackground(Color.WHITE);
        item.setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(8, 9, 8, 9)));
        JLabel check = new JLabel(new Theme.CheckBulletIcon(14));
        check.setPreferredSize(new Dimension(18, 18));
        JLabel label = new JLabel("<html><div style='width:214px'>" + wrapHtml(text, 24) + "</div></html>");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(Theme.TEXT);
        item.add(check, BorderLayout.WEST);
        item.add(label, BorderLayout.CENTER);
        return item;
    }

    private JPanel homeActionRow(String title, String detail, String buttonText, Runnable action) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(true);
        row.setBackground(new Color(247, 250, 253));
        row.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(6, 9, 6, 9)));
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(title);
        name.setFont(new Font("Segoe UI", Font.BOLD, 14));
        name.setForeground(Theme.NAVY);
        JLabel desc = new JLabel(detail);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        desc.setForeground(Theme.MUTED);
        copy.add(name);
        copy.add(Box.createVerticalStrut(3));
        copy.add(desc);
        JButton button = Theme.secondary(buttonText);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setPreferredSize(new Dimension(70, 28));
        button.addActionListener(e -> action.run());
        row.add(copy, BorderLayout.CENTER);
        row.add(button, BorderLayout.EAST);
        row.setPreferredSize(new Dimension(0, 48));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return row;
    }
    private JPanel buildProfilePage() {
        JPanel page = new Theme.ViewportPanel();
        page.setOpaque(false);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(22, 26, 28, 26));
        addSection(page, buildAboutUsSection(), 18);
        addSection(page, buildProfileServices(), 20);
        addSection(page, buildProfileGallery(), 22);
        page.add(buildFooter());
        return page;
    }

    private JPanel buildAboutUsSection() {
        JPanel section = Theme.card();
        section.setLayout(new BorderLayout(24, 0));
        section.setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("PROFIL PERUSAHAAN");
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 13));
        eyebrow.setForeground(Theme.BLUE);

        JLabel title = Theme.heading("Mengenal Pandawa Motor");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        String about = "PT. Pandawa Motor Kemakmuran berdiri pada 5 Oktober 2008 oleh Dwi Lesmana. "
                + "Perusahaan ini menyediakan layanan pemeliharaan kendaraan bermotor dan sparepart "
                + "untuk pelanggan di Bekasi dan sekitarnya.";
        JTextArea body = profileText(about, 3);
        body.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        body.setLineWrap(true);
        body.setMaximumSize(new Dimension(850, 90));

        copy.add(eyebrow);
        copy.add(Box.createVerticalStrut(8));
        copy.add(title);
        copy.add(Box.createVerticalStrut(10));
        copy.add(body);

        JPanel founded = new JPanel();
        founded.setBackground(new Color(232, 244, 252));
        founded.setBorder(new EmptyBorder(17, 22, 17, 22));
        founded.setLayout(new BoxLayout(founded, BoxLayout.Y_AXIS));

        JLabel date = new JLabel("BERDIRI SEJAK");
        date.setFont(new Font("Segoe UI", Font.BOLD, 12));
        date.setForeground(Theme.MUTED);
        JLabel year = new JLabel("2008");
        year.setFont(new Font("Segoe UI", Font.BOLD, 34));
        year.setForeground(Theme.NAVY_DARK);
        JLabel founder = new JLabel("Dwi Lesmana");
        founder.setFont(new Font("Segoe UI", Font.BOLD, 14));
        founder.setForeground(Theme.NAVY);
        founded.add(date);
        founded.add(Box.createVerticalStrut(6));
        founded.add(year);
        founded.add(Box.createVerticalStrut(5));
        founded.add(founder);
        founded.setPreferredSize(new Dimension(175, 132));
        founded.setMinimumSize(new Dimension(165, 125));

        section.add(copy, BorderLayout.CENTER);
        section.add(founded, BorderLayout.EAST);
        section.setPreferredSize(new Dimension(0, 178));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 178));
        return section;
    }

    private JPanel buildProfileServices() {
        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setOpaque(false);
        section.add(profileSectionHeading("Layanan Perusahaan"), BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 2, 16, 0));
        cards.setOpaque(false);
        cards.add(profileServiceCard("Vehicle Service",
                "Spooring, balancing, tune-up, ganti oli, nitrogen, uji emisi, injector, flushing, "
                + "rack steer, service AC, dan electrical."));
        cards.add(profileServiceCard("Spare-Part",
                "Accu, shock absorber, filter oli, tie rod, ball joint, kampas rem, filter bensin, "
                + "busi, dan komponen kendaraan lainnya."));
        section.add(cards, BorderLayout.CENTER);
        section.setPreferredSize(new Dimension(0, 172));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 172));
        return section;
    }

    private JPanel profileServiceCard(String title, String detail) {
        JPanel card = Theme.card();
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel heading = Theme.heading(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JTextArea body = profileText(detail, 3);
        body.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        body.setLineWrap(true);

        card.add(heading);
        card.add(Box.createVerticalStrut(10));
        card.add(body);
        return card;
    }

    private JPanel buildProfileGallery() {
        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setOpaque(false);
        section.add(profileSectionHeading("Galeri Kegiatan"), BorderLayout.NORTH);

        JPanel gallery = new JPanel(new GridLayout(1, 3, 14, 0));
        gallery.setOpaque(false);
        gallery.add(profilePhoto("/images/activity-brake-service.jpg", "Perawatan Sistem Rem"));
        gallery.add(profilePhoto("/images/activity-oil-change.jpg", "Penggantian Oli"));
        gallery.add(profilePhoto("/images/activity-engine-diagnostic.jpg", "Pemeriksaan Mesin"));

        section.add(gallery, BorderLayout.CENTER);
        section.setPreferredSize(new Dimension(0, 278));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 278));
        return section;
    }

    private JComponent profilePhoto(String resource, String caption) {
        JPanel frame = Theme.card();
        frame.setLayout(new BorderLayout(0, 8));
        frame.setBorder(new EmptyBorder(9, 9, 10, 9));

        JComponent photo = new PhotoPanel(resource);
        photo.setPreferredSize(new Dimension(240, 176));
        photo.setMinimumSize(new Dimension(120, 150));
        frame.add(photo, BorderLayout.CENTER);

        JLabel label = new JLabel(caption, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(Theme.NAVY);
        label.setBorder(new EmptyBorder(2, 0, 1, 0));
        frame.add(label, BorderLayout.SOUTH);
        return frame;
    }

    private JLabel profileSectionHeading(String title) {
        JLabel heading = Theme.heading(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        return heading;
    }

    private JTextArea profileText(String text, int rows) {
        JTextArea area = new JTextArea(text);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        area.setForeground(Theme.TEXT);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setRows(rows);
        area.setBorder(null);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        return area;
    }

    private JPanel buildProductsPage() {
        JPanel page = new Theme.ViewportPanel();
        page.setOpaque(false);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(20, 22, 28, 22));
        addSection(page, buildPageHeading("KATALOG", "Sparepart Kendaraan",
                "Telusuri pilihan sparepart berdasarkan kategori atau nama produk."), 18);
        addSection(page, buildStorefrontArea(), 18);
        addSection(page, buildPopularProductsSection(), 20);
        page.add(buildFooter());
        return page;
    }

    private JPanel buildServicesPage() {
        JPanel page = new Theme.ViewportPanel();
        page.setOpaque(false);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(20, 22, 28, 22));
        addSection(page, buildPageHeading("LAYANAN BENGKEL", "Layanan Perawatan Kendaraan",
                "Pilih layanan perawatan kendaraan dan sparepart yang tersedia di Pandawa Motor."), 18);

        JPanel columns = new JPanel(new GridLayout(1, 2, 16, 0));
        columns.setOpaque(false);
        columns.add(serviceListCard("Vehicle Service", "Perawatan dan perbaikan kendaraan",
                new String[]{
                        "Spooring dan balancing", "Tune-up dan ganti oli", "Nitrogen dan uji emisi",
                        "Service injector", "Flushing oli matic", "Flushing power steering",
                        "Flushing minyak rem", "Overhaul engine", "Service rack steer",
                        "Service AC", "Service electrical"
                }));
        columns.add(serviceListCard("Spare-Part", "Komponen untuk kebutuhan kendaraan",
                new String[]{
                        "Accu", "Shock absorber", "Filter oli", "Tie rod", "Ball joint",
                        "Kampas rem", "Filter bensin", "Busi"
                }));
        columns.setPreferredSize(new Dimension(0, 586));
        columns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 586));
        addSection(page, columns, 18);

        JPanel bookingBanner = Theme.card();
        bookingBanner.setLayout(new BorderLayout(16, 0));
        bookingBanner.setBackground(new Color(232, 244, 252));
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel title = Theme.heading("Ingin menjadwalkan servis?");
        JLabel detail = Theme.muted("Masuk sebagai pembeli untuk mengajukan booking dan memantau jadwal kunjungan.");
        copy.add(title);
        copy.add(Box.createVerticalStrut(5));
        copy.add(detail);
        JButton booking = Theme.primary("Booking Servis");
        booking.setPreferredSize(new Dimension(160, 40));
        booking.addActionListener(e -> openCustomerLogin("Masuk sebagai pembeli untuk membuat booking servis."));
        bookingBanner.add(copy, BorderLayout.CENTER);
        bookingBanner.add(booking, BorderLayout.EAST);
        bookingBanner.setPreferredSize(new Dimension(0, 90));
        bookingBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        addSection(page, bookingBanner, 20);
        page.add(buildFooter());
        return page;
    }

    private JPanel serviceListCard(String title, String subtitle, String[] items) {
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel heading = Theme.heading(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel sub = Theme.muted(subtitle);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(16));
        for (String item : items) {
            card.add(serviceLine(item));
            card.add(Box.createVerticalStrut(3));
        }
        return card;
    }

    private JPanel buildContactPage() {
        JPanel page = new Theme.ViewportPanel();
        page.setOpaque(false);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(18, 22, 22, 22));
        addSection(page, buildPageHeading("KONTAK", "Hubungi Pandawa Motor",
                "Informasi komunikasi dan lokasi bengkel."), 14);

        JPanel details = new JPanel(new GridLayout(1, 2, 16, 0));
        details.setOpaque(false);
        details.add(buildContactInfoCard());
        details.add(buildLocationCard());
        details.setPreferredSize(new Dimension(0, 430));
        details.setMaximumSize(new Dimension(Integer.MAX_VALUE, 430));
        addSection(page, details, 16);
        page.add(buildFooter());
        return page;
    }
    private JPanel buildPageHeading(String eyebrowText, String titleText, String descriptionText) {
        JPanel heading = Theme.card();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBorder(new EmptyBorder(15, 22, 15, 22));
        JLabel eyebrow = new JLabel(eyebrowText);
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 13));
        eyebrow.setForeground(Theme.BLUE);
        JLabel title = Theme.heading(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        JTextArea description = profileText(descriptionText, 1);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.add(eyebrow);
        heading.add(Box.createVerticalStrut(4));
        heading.add(title);
        heading.add(Box.createVerticalStrut(3));
        heading.add(description);
        heading.setPreferredSize(new Dimension(0, 100));
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        return heading;
    }
    private JPanel buildContactInfoCard() {
        JPanel contact = Theme.card();
        contact.setBorder(new EmptyBorder(18, 20, 16, 20));
        contact.setLayout(new BorderLayout(0, 12));

        JLabel title = Theme.heading("Informasi Kontak");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setHorizontalAlignment(SwingConstants.LEFT);
        JLabel intro = Theme.muted("Pilih kanal komunikasi yang paling nyaman.");
        intro.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        intro.setHorizontalAlignment(SwingConstants.LEFT);
        JPanel heading = new JPanel(new BorderLayout(0, 4));
        heading.setOpaque(false);
        heading.add(title, BorderLayout.NORTH);
        heading.add(intro, BorderLayout.SOUTH);

        JPanel rows = new JPanel(new GridLayout(4, 1, 0, 0));
        rows.setOpaque(false);
        rows.add(contactActionRow("/images/icon-phone.png", "Telepon Bengkel", PHONE, "tel:+622188953566"));
        rows.add(contactActionRow("/images/icon-whatsapp.png", "WhatsApp", WHATSAPP,
                "https://wa.me/6281280900064?text=Halo%20Pandawa%20Motor%2C%20saya%20ingin%20bertanya."));
        rows.add(contactActionRow("/images/icon-email.png", "Email", EMAIL, "mailto:" + EMAIL));
        rows.add(contactActionRow("/images/icon-instagram.png", "Instagram", INSTAGRAM,
                "https://www.instagram.com/pandawa.motor.bekasi/"));

        JPanel note = new JPanel(new BorderLayout());
        note.setOpaque(true);
        note.setBackground(new Color(232, 244, 252));
        note.setBorder(new EmptyBorder(9, 11, 9, 11));
        JLabel noteText = new JLabel("Pilih salah satu kontak di atas untuk langsung terhubung.");
        noteText.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        noteText.setForeground(Theme.NAVY);
        note.add(noteText, BorderLayout.CENTER);

        contact.add(heading, BorderLayout.NORTH);
        contact.add(rows, BorderLayout.CENTER);
        contact.add(note, BorderLayout.SOUTH);
        contact.setPreferredSize(new Dimension(0, 430));
        contact.setMaximumSize(new Dimension(Integer.MAX_VALUE, 430));
        return contact;
    }
    private JPanel buildLocationCard() {
        JPanel location = Theme.card();
        location.setBorder(new EmptyBorder(18, 20, 16, 20));
        location.setLayout(new BoxLayout(location, BoxLayout.Y_AXIS));
        JLabel heading = Theme.heading("Lokasi Bengkel");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        location.add(heading);
        location.add(Box.createVerticalStrut(7));
        JPanel addressRow = new JPanel(new BorderLayout(9, 0));
        addressRow.setOpaque(false);
        JLabel pin = new JLabel(loadIcon("/images/icon-location.png", 23, 23));
        pin.setPreferredSize(new Dimension(28, 28));
        JTextArea address = profileText(ADDRESS, 2);
        address.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        addressRow.add(pin, BorderLayout.WEST);
        addressRow.add(address, BorderLayout.CENTER);
        addressRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        location.add(addressRow);
        location.add(Box.createVerticalStrut(9));

        MapPreviewPanel map = new MapPreviewPanel();
        map.setPreferredSize(new Dimension(500, 215));
        map.setMinimumSize(new Dimension(280, 190));
        map.setMaximumSize(new Dimension(Integer.MAX_VALUE, 215));
        map.setAlignmentX(Component.LEFT_ALIGNMENT);
        location.add(map);
        location.add(Box.createVerticalStrut(9));
        JButton directions = Theme.primary("Buka Google Maps  ↗");
        directions.setAlignmentX(Component.LEFT_ALIGNMENT);
        directions.setPreferredSize(new Dimension(0, 37));
        directions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 37));
        directions.addActionListener(e -> openExternal(MAP_DIRECTIONS_URL));
        location.add(directions);
        location.setPreferredSize(new Dimension(0, 430));
        location.setMaximumSize(new Dimension(Integer.MAX_VALUE, 430));
        return location;
    }
    private JPanel contactActionRow(String iconResource, String title, String value, String url) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(5, 0, 5, 0)));
        JLabel icon = new JLabel(loadIcon(iconResource, 34, 34));
        icon.setPreferredSize(new Dimension(42, 42));
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(Theme.MUTED);
        JButton link = new JButton(value);
        link.setHorizontalAlignment(SwingConstants.LEFT);
        link.setFont(new Font("Segoe UI", Font.BOLD, 14));
        link.setPreferredSize(new Dimension(380, 22));
        link.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        link.setAlignmentX(Component.LEFT_ALIGNMENT);
        link.setForeground(Theme.NAVY);
        link.setBackground(Color.WHITE);
        link.setBorder(new EmptyBorder(1, 0, 1, 0));
        link.setFocusPainted(false);
        link.setFocusable(false);
        link.setContentAreaFilled(false);
        link.setRolloverEnabled(false);
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        link.addActionListener(e -> openExternal(url));
        copy.add(label);
        copy.add(Box.createVerticalStrut(2));
        copy.add(link);
        row.add(icon, BorderLayout.WEST);
        row.add(copy, BorderLayout.CENTER);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setPreferredSize(new Dimension(0, 64));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return row;
    }
    private JPanel serviceLine(String text) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(2, 0, 2, 0));
        JLabel bullet = new JLabel(new Theme.CheckBulletIcon(14));
        bullet.setPreferredSize(new Dimension(18, 18));
        JLabel label = new JLabel("<html><div style='width:300px'>" + wrapHtml(text, 34) + "</div></html>");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(Theme.TEXT);
        row.add(bullet, BorderLayout.WEST);
        row.add(label, BorderLayout.CENTER);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(18, 0));
        footer.setBackground(Theme.NAVY_DARK);
        footer.setBorder(new EmptyBorder(12, 22, 12, 22));

        JPanel brand = footerBrandBlock();
        brand.setPreferredSize(new Dimension(235, 58));

        JLabel tagline = new JLabel("Solution for your car maintenance");
        tagline.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tagline.setForeground(new Color(177, 211, 234));
        tagline.setHorizontalAlignment(SwingConstants.RIGHT);

        // Navigasi cukup tampil satu kali pada header. Footer hanya memuat identitas.
        footer.add(brand, BorderLayout.WEST);
        footer.add(tagline, BorderLayout.EAST);
        footer.setPreferredSize(new Dimension(0, 82));
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        return footer;
    }

    private JPanel footerBrandBlock() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        JLabel mark = new JLabel(loadIcon("/images/pandawa-mark.jpg", 70, 31));
        mark.setOpaque(true);
        mark.setBackground(Color.WHITE);
        mark.setBorder(new EmptyBorder(3, 4, 3, 4));
        mark.setPreferredSize(new Dimension(78, 39));
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("PANDAWA MOTOR");
        name.setFont(new Font("Segoe UI", Font.BOLD, 15));
        name.setForeground(Color.WHITE);
        JLabel sub = new JLabel("<html>SPAREPART &amp;<br>LAYANAN BENGKEL</html>");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(194, 211, 227));
        copy.add(name);
        copy.add(Box.createVerticalStrut(4));
        copy.add(sub);
        panel.add(mark, BorderLayout.WEST);
        panel.add(copy, BorderLayout.CENTER);
        return panel;
    }

    private JPanel footerIconBlock(String title, String iconResource, String detail) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        JPanel line = new JPanel(new BorderLayout(8, 0));
        line.setOpaque(false);
        JLabel icon = new JLabel(loadIcon(iconResource, 21, 21));
        JTextArea text = footerText(detail);
        line.add(icon, BorderLayout.WEST);
        line.add(text, BorderLayout.CENTER);
        panel.add(footerHeading(title), BorderLayout.NORTH);
        panel.add(line, BorderLayout.CENTER);
        return panel;
    }

    private JPanel footerContactBlock() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.add(footerMiniRow("/images/icon-phone.png", PHONE));
        rows.add(footerMiniRow("/images/icon-whatsapp.png", WHATSAPP));
        rows.add(footerMiniRow("/images/icon-email.png", EMAIL));
        panel.add(footerHeading("HUBUNGI KAMI"), BorderLayout.NORTH);
        panel.add(rows, BorderLayout.CENTER);
        return panel;
    }
    private JPanel footerSocialBlock() {
        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setOpaque(false);
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        JPanel icons = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        icons.setOpaque(false);
        icons.add(footerIconButton("/images/icon-instagram.png", "Buka Instagram Pandawa Motor",
                "https://www.instagram.com/pandawa.motor.bekasi/"));
        icons.add(footerIconButton("/images/icon-whatsapp.png", "Hubungi melalui WhatsApp",
                "https://wa.me/6281280900064"));
        icons.add(footerIconButton("/images/icon-email.png", "Kirim email", "mailto:" + EMAIL));
        JLabel handle = new JLabel(INSTAGRAM);
        handle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        handle.setForeground(new Color(221, 232, 243));
        content.add(icons);
        content.add(Box.createVerticalStrut(6));
        content.add(handle);
        panel.add(footerHeading("IKUTI MEDIA SOSIAL"), BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }
    private JLabel footerHeading(String title) {
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 13));
        heading.setForeground(new Color(115, 216, 237));
        heading.setHorizontalAlignment(SwingConstants.LEFT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, heading.getPreferredSize().height));
        return heading;
    }

    private JTextArea footerText(String detail) {
        JTextArea text = new JTextArea(detail);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        text.setForeground(new Color(232, 240, 248));
        text.setOpaque(false);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setBorder(null);
        text.setFocusable(false);
        text.setRows(2);
        return text;
    }

    private JPanel footerMiniRow(String iconResource, String value) {
        JPanel row = new JPanel(new BorderLayout(7, 0));
        row.setOpaque(false);
        JLabel icon = new JLabel(loadIcon(iconResource, 17, 17));
        JLabel text = new JLabel(value);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        text.setForeground(new Color(232, 240, 248));
        row.add(icon, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        row.setPreferredSize(new Dimension(0, 21));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 21));
        return row;
    }

    private JButton footerIconButton(String iconResource, String tooltip, String url) {
        JButton button = new JButton(loadIcon(iconResource, 24, 24));
        button.setToolTipText(tooltip);
        button.setPreferredSize(new Dimension(34, 34));
        button.setBackground(new Color(255, 255, 255, 22));
        button.setBorder(new LineBorder(new Color(100, 145, 184), 1, true));
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setRolloverEnabled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> openExternal(url));
        return button;
    }
    private record MapTileImage(BufferedImage image, int centerX, int centerY) {}

    /**
     * Lightweight OpenStreetMap preview. It geocodes the workshop address once,
     * loads a small tile set in the background, and keeps a clear offline fallback.
     */
    private static class MapPreviewPanel extends JPanel {
        private static final int ZOOM = 16;
        private static final int TILE_SIZE = 256;
        private BufferedImage mapTiles;
        private int mapCenterX;
        private int mapCenterY;
        private boolean loading = true;
        private String status = "Memuat peta lokasi bengkel...";

        MapPreviewPanel() {
            setOpaque(true);
            setBackground(new Color(238, 243, 247));
            setToolTipText("Peta OpenStreetMap. Klik tombol Google Maps untuk petunjuk arah.");
            setPreferredSize(new Dimension(500, 300));
            loadMap();
        }

        private void loadMap() {
            new SwingWorker<MapTileImage, Void>() {
                @Override
                protected MapTileImage doInBackground() throws Exception {
                    HttpClient client = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofSeconds(8))
                            .build();
                    double[] coordinates = findCoordinates(client,
                            ADDRESS + ", Kota Bekasi, Jawa Barat, Indonesia");
                    if (coordinates == null) {
                        coordinates = findCoordinates(client,
                                "Jl. Raya Kemakmuran, Marga Jaya, Bekasi Selatan, Kota Bekasi, Jawa Barat, Indonesia");
                    }
                    if (coordinates == null) {
                        throw new IllegalStateException("Alamat bengkel belum ditemukan pada peta.");
                    }
                    double latitude = coordinates[0];
                    double longitude = coordinates[1];
                    double worldSize = TILE_SIZE * Math.pow(2, ZOOM);
                    double pixelX = (longitude + 180.0) / 360.0 * worldSize;
                    double sinLatitude = Math.sin(Math.toRadians(latitude));
                    double pixelY = (0.5 - Math.log((1.0 + sinLatitude) / (1.0 - sinLatitude))
                            / (4.0 * Math.PI)) * worldSize;
                    int tileX = (int) Math.floor(pixelX / TILE_SIZE);
                    int tileY = (int) Math.floor(pixelY / TILE_SIZE);
                    int tilesPerAxis = 1 << ZOOM;
                    BufferedImage mosaic = new BufferedImage(TILE_SIZE * 3, TILE_SIZE * 3,
                            BufferedImage.TYPE_INT_RGB);
                    Graphics2D graphics = mosaic.createGraphics();
                    try {
                        for (int dy = -1; dy <= 1; dy++) {
                            for (int dx = -1; dx <= 1; dx++) {
                                int x = Math.floorMod(tileX + dx, tilesPerAxis);
                                int y = tileY + dy;
                                if (y < 0 || y >= tilesPerAxis) continue;
                                String tileUrl = "https://tile.openstreetmap.org/" + ZOOM + "/" + x + "/" + y + ".png";
                                HttpRequest tileRequest = HttpRequest.newBuilder(URI.create(tileUrl))
                                        .timeout(Duration.ofSeconds(8))
                                        .header("User-Agent", "PandawaMotorDesktop/1.0 (pandawamotorkemakmuran64@gmail.com)")
                                        .GET().build();
                                HttpResponse<byte[]> tileResponse = client.send(tileRequest,
                                        HttpResponse.BodyHandlers.ofByteArray());
                                if (tileResponse.statusCode() != 200) {
                                    throw new IllegalStateException("Tile peta tidak dapat dimuat.");
                                }
                                BufferedImage tile = ImageIO.read(new ByteArrayInputStream(tileResponse.body()));
                                if (tile == null) throw new IllegalStateException("Format tile peta tidak dikenali.");
                                graphics.drawImage(tile, (dx + 1) * TILE_SIZE, (dy + 1) * TILE_SIZE,
                                        TILE_SIZE, TILE_SIZE, null);
                                Thread.sleep(120);
                            }
                        }
                    } finally {
                        graphics.dispose();
                    }
                    int centerX = TILE_SIZE + (int) Math.round(pixelX - tileX * TILE_SIZE);
                    int centerY = TILE_SIZE + (int) Math.round(pixelY - tileY * TILE_SIZE);
                    return new MapTileImage(mosaic, centerX, centerY);
                }

                @Override
                protected void done() {
                    try {
                        MapTileImage result = get();
                        mapTiles = result.image();
                        mapCenterX = result.centerX();
                        mapCenterY = result.centerY();
                        status = "";
                    } catch (Exception ex) {
                        status = "Peta online tidak tersedia. Periksa koneksi internet atau buka Google Maps.";
                    }
                    loading = false;
                    repaint();
                }
            }.execute();
        }

        private double[] findCoordinates(HttpClient client, String searchText) throws Exception {
            String query = URLEncoder.encode(searchText, StandardCharsets.UTF_8);
            String geocodeUrl = "https://nominatim.openstreetmap.org/search?format=jsonv2&limit=1&q=" + query;
            HttpRequest request = HttpRequest.newBuilder(URI.create(geocodeUrl))
                    .timeout(Duration.ofSeconds(10))
                    .header("User-Agent", "PandawaMotorDesktop/1.0 (pandawamotorkemakmuran64@gmail.com)")
                    .header("Accept", "application/json")
                    .GET().build();
            HttpResponse<String> response = client.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) return null;
            Matcher lat = Pattern.compile("\\\"lat\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher(response.body());
            Matcher lon = Pattern.compile("\\\"lon\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher(response.body());
            if (!lat.find() || !lon.find()) return null;
            return new double[]{Double.parseDouble(lat.group(1)), Double.parseDouble(lon.group(1))};
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            g2.clip(new RoundRectangle2D.Double(0, 0, width, height, 14, 14));
            if (mapTiles != null) {
                g2.drawImage(mapTiles, width / 2 - mapCenterX, height / 2 - mapCenterY, this);
                drawLocationPin(g2, width / 2, height / 2);
            } else {
                drawFallbackMap(g2, width, height);
                drawLocationPin(g2, width / 2, height / 2);
                g2.setColor(new Color(34, 55, 78, 220));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                String message = loading ? "Menghubungkan ke peta..." : "Peta online belum tersedia";
                FontMetrics metrics = g2.getFontMetrics();
                int boxWidth = Math.min(width - 28, metrics.stringWidth(message) + 24);
                int boxX = (width - boxWidth) / 2;
                int boxY = height - 48;
                g2.setColor(new Color(255, 255, 255, 235));
                g2.fillRoundRect(boxX, boxY, boxWidth, 28, 10, 10);
                g2.setColor(new Color(34, 55, 78));
                g2.drawString(message, boxX + (boxWidth - metrics.stringWidth(message)) / 2, boxY + 18);
            }
            g2.setColor(new Color(255, 255, 255, 230));
            g2.fillRoundRect(8, height - 22, 190, 16, 6, 6);
            g2.setColor(new Color(65, 82, 98));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.drawString("© OpenStreetMap contributors", 14, height - 10);
            g2.dispose();
        }

        private void drawFallbackMap(Graphics2D g2, int width, int height) {
            g2.setColor(new Color(235, 241, 244));
            g2.fillRect(0, 0, width, height);
            g2.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(255, 255, 255));
            g2.drawLine(-30, height / 3, width + 30, height / 3 + 28);
            g2.drawLine(-20, height * 2 / 3, width + 20, height * 2 / 3 - 12);
            g2.drawLine(width / 4, -20, width / 3, height + 20);
            g2.drawLine(width * 3 / 4, -20, width * 2 / 3, height + 20);
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(255, 255, 255));
            g2.drawLine(-20, height / 2, width + 20, height / 2 - 16);
            g2.setStroke(new BasicStroke(3f));
            g2.setColor(new Color(250, 213, 117));
            g2.drawLine(-20, height / 2 + 3, width + 20, height / 2 - 13);
            g2.setColor(new Color(176, 199, 211));
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(width * 4 / 5, -10, width * 3 / 4, height + 10);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            g2.setColor(new Color(104, 122, 137));
            g2.drawString("Jl. Raya Kemakmuran", 18, height / 2 - 16);
            g2.drawString("Marga Jaya", 22, height / 3 - 12);
        }

        private void drawLocationPin(Graphics2D g2, int centerX, int centerY) {
            Path2D pin = new Path2D.Double();
            pin.moveTo(centerX, centerY + 18);
            pin.curveTo(centerX - 8, centerY + 6, centerX - 15, centerY - 2, centerX - 15, centerY - 12);
            pin.curveTo(centerX - 15, centerY - 31, centerX + 15, centerY - 31, centerX + 15, centerY - 12);
            pin.curveTo(centerX + 15, centerY - 2, centerX + 8, centerY + 6, centerX, centerY + 18);
            pin.closePath();
            g2.setColor(new Color(205, 49, 48));
            g2.fill(pin);
            g2.setColor(Color.WHITE);
            g2.fillOval(centerX - 5, centerY - 18, 10, 10);
            g2.setColor(new Color(255, 255, 255, 235));
            g2.fillRoundRect(centerX + 18, centerY - 23, 116, 27, 8, 8);
            g2.setColor(new Color(170, 183, 195));
            g2.drawRoundRect(centerX + 18, centerY - 23, 116, 27, 8, 8);
            g2.setColor(new Color(30, 54, 80));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.drawString("Pandawa Motor", centerX + 28, centerY - 6);
        }
    }

    private static class PhotoPanel extends JPanel {
        private final Image image;
        PhotoPanel(String resource) {
            URL url = PublicHomeFrame.class.getResource(resource);
            image = url == null ? null : new ImageIcon(url).getImage();
            setOpaque(true);
            setBackground(new Color(238, 243, 248));
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (image == null) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            // Contain mode: show the complete workshop photo and never crop important details.
            double scale = Math.min((double) (w - 14) / image.getWidth(this),
                    (double) (h - 14) / image.getHeight(this));
            int iw = Math.max(1, (int) Math.round(image.getWidth(this) * scale));
            int ih = Math.max(1, (int) Math.round(image.getHeight(this) * scale));
            g2.drawImage(image, (w - iw) / 2, (h - ih) / 2, iw, ih, this);
            g2.dispose();
        }
    }

    private JPanel productCard(Product product) {
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(10, 10, 12, 10));
        Theme.ProductArt art = new Theme.ProductArt(product);
        art.setAlignmentX(Component.LEFT_ALIGNMENT);
        art.setPreferredSize(new Dimension(230, 155));
        art.setMinimumSize(new Dimension(130, 145));
        art.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));
        card.add(art);
        card.add(Box.createVerticalStrut(8));
        JLabel category = Theme.muted(product.category() == null ? "Sparepart" : product.category());
        category.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        category.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextArea name = new JTextArea(product.name());
        name.setFont(new Font("Segoe UI", Font.BOLD, 15));
        name.setForeground(Theme.TEXT);
        name.setOpaque(false);
        name.setEditable(false);
        name.setFocusable(false);
        name.setLineWrap(true);
        name.setWrapStyleWord(true);
        name.setRows(2);
        name.setBorder(null);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        name.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel price = new JLabel(FormatUtil.rupiah(product.price()));
        price.setForeground(Theme.BLUE);
        price.setFont(new Font("Segoe UI", Font.BOLD, 17));
        price.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel stock = Theme.muted(product.stock() > 0 ? "Stok tersedia: " + product.stock() : "Stok habis");
        stock.setForeground(product.stock() > 0 ? Theme.GREEN : Theme.RED);
        stock.setFont(new Font("Segoe UI", Font.BOLD, 14));
        stock.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton buy = Theme.primary("Tambah ke Keranjang");
        buy.setAlignmentX(Component.LEFT_ALIGNMENT);
        buy.setPreferredSize(new Dimension(0, 40));
        buy.setMinimumSize(new Dimension(0, 40));
        buy.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        buy.addActionListener(e -> openCustomerLogin("Silakan masuk sebagai pembeli untuk memesan " + product.name() + "."));
        card.add(category);
        card.add(Box.createVerticalStrut(3));
        card.add(name);
        card.add(Box.createVerticalStrut(5));
        card.add(price);
        card.add(Box.createVerticalStrut(4));
        card.add(stock);
        card.add(Box.createVerticalStrut(8));
        card.add(buy);
        card.setPreferredSize(new Dimension(240, 336));
        card.setMinimumSize(new Dimension(170, 336));
        card.setMaximumSize(new Dimension(340, 336));
        return card;
    }

    private JPanel infoCard(String title, String detail) {
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel h = Theme.heading(title);
        JLabel d = Theme.muted("<html><div style='width:220px'>" + escape(detail) + "</div></html>");
        card.add(h);
        card.add(Box.createVerticalStrut(8));
        card.add(d);
        return card;
    }

    private void loadProducts() {
        products.clear();
        try {
            List<Product> available = context.products.findAll(true, "", "Semua Kategori");
            if (available != null && !available.isEmpty()) {
                products.addAll(available);
                demoCatalog = false;
            } else {
                products.addAll(demoProducts());
                demoCatalog = true;
            }
        } catch (Exception ex) {
            products.addAll(demoProducts());
            demoCatalog = true;
        }
        if (demoNotice != null) demoNotice.setVisible(demoCatalog);
        refreshProducts();
    }

    private List<Product> demoProducts() {
        List<Product> sample = new ArrayList<>();
        sample.add(demoProduct(-1, "DEMO-001", "Kampas Rem Depan (Set)", "Sistem Rem", "Contoh produk kampas rem depan untuk simulasi katalog.", "285000", 12));
        sample.add(demoProduct(-2, "DEMO-002", "Filter Udara", "Filter", "Contoh filter udara untuk simulasi katalog.", "120000", 18));
        sample.add(demoProduct(-3, "DEMO-003", "Busi Iridium (Set)", "Pengapian", "Contoh busi iridium untuk simulasi katalog.", "145000", 24));
        sample.add(demoProduct(-4, "DEMO-004", "Oli Mesin 10W-40 (1 Liter)", "Oli & Pelumas", "Contoh oli mesin untuk simulasi katalog.", "95000", 15));
        sample.add(demoProduct(-5, "DEMO-005", "Aki Mobil 12V 45Ah", "Kelistrikan", "Contoh aki mobil untuk simulasi katalog.", "820000", 6));
        sample.add(demoProduct(-6, "DEMO-006", "Shock Absorber Depan", "Suspensi", "Contoh shock absorber untuk simulasi katalog.", "750000", 8));
        sample.add(demoProduct(-7, "DEMO-007", "Cakram Rem Depan", "Sistem Rem", "Contoh cakram rem untuk simulasi katalog.", "480000", 10));
        sample.add(demoProduct(-8, "DEMO-008", "Filter Oli", "Filter", "Contoh filter oli untuk simulasi katalog.", "65000", 30));
        return sample;
    }

    private Product demoProduct(long id, String code, String name, String category, String description, String price, int stock) {
        return new Product(id, code, name, category, description, new BigDecimal(price), stock, null, true);
    }

    private void refreshProducts() {
        if (productGrid == null || popularGrid == null) return;
        productGrid.removeAll();
        popularGrid.removeAll();
        String query = searchField == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<Product> filtered = new ArrayList<>();
        for (Product product : products) {
            String text = (product.name() + " " + product.code() + " " + product.category() + " " +
                    (product.description() == null ? "" : product.description())).toLowerCase(Locale.ROOT);
            if (text.contains(query) && matchesCategory(product)) filtered.add(product);
        }
        int featured = Math.min(4, filtered.size());
        for (int i = 0; i < featured; i++) productGrid.add(productCard(filtered.get(i)));
        if (featured == 0) productGrid.add(infoCard("Produk tidak ditemukan", "Coba kata kunci lain atau pilih kategori yang berbeda."));
        int popular = Math.min(4, Math.max(0, filtered.size() - 4));
        for (int i = 0; i < popular; i++) popularGrid.add(productCard(filtered.get(i + 4)));
        if (popularSection != null) popularSection.setVisible(popular > 0);
        productCount.setText(Math.min(8, filtered.size()) + " produk ditampilkan");
        if (demoNotice != null) demoNotice.setVisible(demoCatalog);
        updateGridMetrics();
        productGrid.revalidate();
        productGrid.repaint();
        popularGrid.revalidate();
        popularGrid.repaint();
        if (mainContent != null) { mainContent.revalidate(); mainContent.repaint(); }
    }

    private void updateProductColumns() {
        int viewportWidth = mainScroll == null ? getWidth() : mainScroll.getViewport().getWidth();
        int contentWidth = productGrid != null && productGrid.getWidth() > 0
                ? productGrid.getWidth() : Math.max(420, viewportWidth - 64);
        int columns = contentWidth >= 1080 ? 4 : contentWidth >= 800 ? 3 : contentWidth >= 520 ? 2 : 1;
        int popularColumns = contentWidth >= 1080 ? 4 : contentWidth >= 800 ? 3 : contentWidth >= 520 ? 2 : 1;
        if (productGrid != null) productGrid.setLayout(new GridLayout(0, columns, 14, 14));
        if (popularGrid != null) popularGrid.setLayout(new GridLayout(0, popularColumns, 14, 14));
        updateGridMetrics();
    }

    private void updateGridMetrics() {
        int columns = productGrid != null && productGrid.getLayout() instanceof GridLayout layout
                ? Math.max(1, layout.getColumns()) : 4;
        int popularColumns = popularGrid != null && popularGrid.getLayout() instanceof GridLayout layout
                ? Math.max(1, layout.getColumns()) : 4;
        int cardHeight = Math.max(336, productGrid != null && productGrid.getComponentCount() > 0 ? productGrid.getComponent(0).getPreferredSize().height : 336);
        int gap = 14;
        int productRows = productGrid == null ? 1 : Math.max(1, (int) Math.ceil(productGrid.getComponentCount() / (double) columns));
        int popularRows = popularGrid == null || popularGrid.getComponentCount() == 0 ? 0
                : (int) Math.ceil(popularGrid.getComponentCount() / (double) popularColumns);
        int productGridHeight = productRows * cardHeight + Math.max(0, productRows - 1) * gap;
        int popularGridHeight = popularRows * cardHeight + Math.max(0, popularRows - 1) * gap;
        if (productGrid != null) productGrid.setPreferredSize(new Dimension(0, productGridHeight));
        if (popularGrid != null) popularGrid.setPreferredSize(new Dimension(0, popularGridHeight));
        if (productSection != null) {
            int height = 76 + productGridHeight;
            productSection.setPreferredSize(new Dimension(0, height));
            productSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        }
        if (popularSection != null) {
            int height = popularRows == 0 ? 0 : 56 + popularGridHeight;
            popularSection.setPreferredSize(new Dimension(0, height));
            popularSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        }
        if (storefrontArea != null) {
            int height = 70 + 12 + (productSection == null ? 0 : productSection.getPreferredSize().height) + 12 + 68;
            storefrontArea.setPreferredSize(new Dimension(0, height));
            storefrontArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        }
    }

        private boolean matchesCategory(Product product) {
        if ("Semua".equals(selectedCategory)) return true;
        String text = ((product.category() == null ? "" : product.category()) + " " + product.name()).toLowerCase(Locale.ROOT);
        return switch (selectedCategory) {
            case "Sistem Rem" -> text.contains("rem") || text.contains("brake") || text.contains("cakram");
            case "Filter" -> text.contains("filter");
            case "Pengapian" -> text.contains("busi") || text.contains("pengapian") || text.contains("spark");
            case "Oli & Pelumas" -> text.contains("oli") || text.contains("pelumas") || text.contains("oil");
            case "Kelistrikan" -> text.contains("aki") || text.contains("battery") || text.contains("kelistrikan");
            case "Suspensi" -> text.contains("shock") || text.contains("suspensi") || text.contains("absorber");
            default -> true;
        };
    }

    private void openCustomerLogin(String message) {
        JOptionPane.showMessageDialog(this, message, "Login Pembeli", JOptionPane.INFORMATION_MESSAGE);
        openLogin("CUSTOMER");
    }

    /** One public entry point that lets visitors choose buyer or seller access. */
    private void openAccountChoice() {
        JDialog choice = new JDialog(this, "Daftar / Login Pandawa Motor", true);
        choice.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        Theme.fitWindow(choice, 720, 520, 560, 420, this);

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(new EmptyBorder(24, 26, 22, 26));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = Theme.heading("Selamat Datang di Pandawa Motor");
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        JLabel subtitle = Theme.muted("Pilih jenis akun untuk melanjutkan.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(subtitle);
        root.add(heading, BorderLayout.NORTH);

        JPanel choices = new JPanel(new GridLayout(1, 2, 18, 0));
        choices.setOpaque(false);
        choices.add(accountChoiceCard("PEMBELI",
                "Belanja sparepart, checkout, booking servis, dan pantau pesanan.",
                "Belum punya akun? Bisa daftar gratis.",
                "Masuk sebagai Pembeli", () -> {
                    choice.dispose();
                    openLogin("CUSTOMER");
                }));
        choices.add(accountChoiceCard("PENJUAL",
                "Kelola katalog, stok, pesanan, pembayaran, dan booking bengkel.",
                "Akses khusus pengelola Pandawa Motor.",
                "Masuk sebagai Penjual", () -> {
                    choice.dispose();
                    openLogin("ADMIN");
                }));
        root.add(choices, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        JButton close = Theme.secondary("Kembali ke Beranda");
        close.setPreferredSize(new Dimension(180, 42));
        close.addActionListener(e -> choice.dispose());
        bottom.add(close);
        root.add(bottom, BorderLayout.SOUTH);
        choice.setContentPane(root);
        choice.setVisible(true);
    }

    private JPanel accountChoiceCard(String role, String description, String note, String buttonText, Runnable action) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 20, 18, 20));
        card.setMinimumSize(new Dimension(0, 285));
        card.setPreferredSize(new Dimension(300, 300));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        top.setOpaque(false);
        JLabel icon = new JLabel(new Theme.AccountIcon("PEMBELI".equals(role), 42));
        JLabel title = Theme.heading("PEMBELI".equals(role) ? "Akun Pembeli" : "Akun Penjual");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        top.add(icon);
        top.add(title);

        JTextArea copy = new JTextArea(description);
        copy.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        copy.setForeground(Theme.TEXT);
        copy.setOpaque(false);
        copy.setEditable(false);
        copy.setFocusable(false);
        copy.setLineWrap(true);
        copy.setWrapStyleWord(true);
        copy.setRows(3);
        copy.setBorder(null);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        JLabel hint = Theme.muted(note);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton button = "PEMBELI".equals(role) ? Theme.primary(buttonText) : Theme.secondary(buttonText);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setPreferredSize(new Dimension(0, 44));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.addActionListener(e -> action.run());
        bottom.add(hint);
        bottom.add(Box.createVerticalStrut(12));
        bottom.add(button);

        card.add(top, BorderLayout.NORTH);
        card.add(copy, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void openLogin(String role) {
        LoginFrame login = new LoginFrame(context, role, this);
        login.setVisible(true);
    }

    private void showHomePage() {
        displayPage(homeContent, "Beranda");
    }

    private void showProductsPage() {
        if (productsContent == null) {
            productsContent = buildProductsPage();
            refreshProducts();
            updateProductColumns();
        }
        displayPage(productsContent, "Sparepart");
    }

    private void showServicesPage() {
        if (servicesContent == null) servicesContent = buildServicesPage();
        displayPage(servicesContent, "Layanan Bengkel");
    }

    private void showProfilePage() {
        if (profileContent == null) profileContent = buildProfilePage();
        displayPage(profileContent, "Tentang Kami");
    }

    private void showContactPage() {
        if (contactContent == null) contactContent = buildContactPage();
        displayPage(contactContent, "Kontak");
    }

    private void displayPage(JPanel page, String activeNavigation) {
        if (mainScroll == null || page == null) return;
        mainContent = page;
        mainScroll.setViewportView(page);
        setActiveNavigation(activeNavigation);
        mainScroll.getVerticalScrollBar().setValue(0);
        mainScroll.getViewport().setViewPosition(new Point(0, 0));
        page.revalidate();
        page.repaint();
        SwingUtilities.invokeLater(() -> {
            if (mainScroll != null && mainContent == page) {
                mainScroll.getVerticalScrollBar().setValue(0);
                mainScroll.getViewport().setViewPosition(new Point(0, 0));
            }
        });
    }

    private void openExternal(String url) {
        try {
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(URI.create(url));
            else JOptionPane.showMessageDialog(this, url, "Tautan", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Tidak dapat membuka browser.\n" + url, "Tautan", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private ImageIcon loadIcon(String resource, int width, int height) {
        try {
            java.net.URL url = getClass().getResource(resource);
            if (url == null) return null;
            Image image = new ImageIcon(url).getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(image);
        } catch (Exception ex) {
            return null;
        }
    }

    private String wrapHtml(String text, int maxChars) {
        StringBuilder result = new StringBuilder();
        int lineLength = 0;
        for (String word : text.split("\\s+")) {
            String safeWord = escape(word);
            if (lineLength > 0 && lineLength + word.length() + 1 > maxChars) {
                result.append("<br>");
                lineLength = 0;
            } else if (lineLength > 0) {
                result.append(' ');
                lineLength++;
            }
            result.append(safeWord);
            lineLength += word.length();
        }
        return result.toString();
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static class HintTextField extends JTextField {
        private final String hint;
        private HintTextField(String hint) { this.hint = hint; }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(139, 151, 165));
                g2.setFont(getFont());
                Insets insets = getInsets();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(hint, insets.left + 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        }
    }


}
