package id.pandawamotor.ui;

import id.pandawamotor.AppContext;
import id.pandawamotor.dao.SettingsDao;
import id.pandawamotor.model.Models.*;
import id.pandawamotor.util.FormatUtil;
import id.pandawamotor.util.PaymentProofStorage;
import id.pandawamotor.util.VehiclePhotoStorage;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.function.Consumer;
import java.nio.file.Path;

public class MainFrame extends JFrame {
    private final AppContext context;
    private final User user;
    private JPanel pageHost;
    private final JLabel clock=new JLabel(); private javax.swing.Timer ticker, notifications;
    private id.pandawamotor.util.Schedule schedule;
    private void tick(){var now=java.time.ZonedDateTime.now(id.pandawamotor.util.Schedule.ZONE);clock.setText(now.format(java.time.format.DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss",new Locale("id","ID")))+" WIB"+(schedule==null?"":schedule.isOpen()?" | Buka":" | Tutup"));}
    private void refreshNotifications(){if(!user.isAdmin())return;new SwingWorker<long[],Void>(){protected long[] doInBackground() throws Exception{return new long[]{context.orders.findAll(null).stream().filter(o->o.orderStatus().equals("MENUNGGU KONFIRMASI")||o.paymentStatus().equals("MENUNGGU VERIFIKASI")).count(),context.bookings.findAll(null).stream().filter(b->b.status().equals("MENUNGGU KONFIRMASI")).count()};}protected void done(){try{long[] n=get();String[] names={"Pesanan","Booking Servis"};for(int i=0;i<2;i++){var b=navButtons.get(names[i]);if(b!=null)b.setText(n[i]==0?names[i]:"<html>"+names[i]+" &nbsp; <span style='background-color:#DC2626;color:white'><b> "+n[i]+" </b></span></html>");}}catch(Exception ignored){}}}.execute();}
    @Override public void dispose(){if(ticker!=null)ticker.stop();if(notifications!=null)notifications.stop();super.dispose();}

    private JLabel pageTitle;
    private JButton cartButton;
    private String currentPage = "Dashboard";
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String pendingProductSearch = "";
    private String pendingProductCategory = "Semua Kategori";

    public MainFrame(AppContext context, User user) {
        this.context = context; this.user = user;
        setTitle("Pandawa Motor | " + (user.isAdmin() ? "Penjual" : "Pembeli"));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(buildShell());
        Theme.fitMainFrame(this, 1440, 900);
        showPage("Dashboard");
        try{schedule=id.pandawamotor.util.Schedule.load();}catch(Exception ignored){} tick();ticker=new javax.swing.Timer(1000,e->tick());ticker.start();notifications=new javax.swing.Timer(5000,e->refreshNotifications());notifications.start();refreshNotifications();
    }

    private JPanel buildShell() {
        return user.isAdmin() ? buildSellerShell() : buildCustomerShell();
    }

    /** Seller workspace: fixed-width, scroll-safe sidebar and a spacious content area. */
    private JPanel buildSellerShell() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.NAVY_DARK);
        sidebar.setPreferredSize(new Dimension(258, 0));
        sidebar.setBorder(new EmptyBorder(20, 14, 18, 14));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JPanel brand = new JPanel(new BorderLayout(10, 0));
        brand.setOpaque(false);
        brand.setPreferredSize(new Dimension(228, 70));
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        brand.setMinimumSize(new Dimension(210, 70));
        brand.setBorder(new EmptyBorder(0, 4, 12, 2));
        JLabel mark = logoMark(94);
        mark.setPreferredSize(new Dimension(100, 40));
        mark.setMaximumSize(new Dimension(100, 40));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("PANDAWA MOTOR");
        name.setFont(new Font("Segoe UI", Font.BOLD, 12));
        name.setForeground(Color.WHITE);
        JLabel sub = new JLabel("E-COMMERCE & WORKSHOP");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 8));
        sub.setForeground(new Color(171, 197, 223));
        brandText.add(name);
        brandText.add(Box.createVerticalStrut(4));
        brandText.add(sub);
        brand.add(mark, BorderLayout.WEST);
        brand.add(brandText, BorderLayout.CENTER);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);

        JLabel menuTitle = new JLabel("PENGELOLAAN TOKO");
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        menuTitle.setForeground(new Color(131, 163, 197));
        menuTitle.setBorder(new EmptyBorder(12, 10, 10, 0));
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(menuTitle);
        for (String page : navigation()) {
            JButton nav = new JButton(page);
            nav.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            nav.setPreferredSize(new Dimension(226, 44));
            nav.setAlignmentX(Component.LEFT_ALIGNMENT);
            nav.setHorizontalAlignment(SwingConstants.LEFT);
            nav.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            nav.setForeground(new Color(225, 236, 247));
            nav.setBackground(Theme.NAVY_DARK);
            nav.setBorder(new EmptyBorder(0, 13, 0, 10));
            nav.setFocusPainted(false);
            nav.setFocusable(false);
            nav.setRolloverEnabled(false);
            nav.setOpaque(true);
            nav.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            nav.addActionListener(e -> showPage(page));
            navButtons.put(page, nav);
            sidebar.add(nav);
            sidebar.add(Box.createVerticalStrut(4));
        }
        sidebar.add(Box.createVerticalGlue());
        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        identity.setBorder(new EmptyBorder(12, 8, 14, 8));
        JLabel company = new JLabel("PT. Pandawa Motor Kemakmuran");
        company.setForeground(Color.WHITE);
        company.setFont(new Font("Segoe UI", Font.BOLD, 10));
        JLabel tagline = new JLabel("Solution for your car maintenance");
        tagline.setForeground(new Color(151, 183, 212));
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        identity.add(company);
        identity.add(Box.createVerticalStrut(4));
        identity.add(tagline);
        sidebar.add(identity);
        JButton logout = new JButton("Keluar dari akun");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        logout.setForeground(new Color(255, 225, 225));
        logout.setBackground(new Color(75, 39, 56));
        logout.setFont(Theme.FONT_BOLD);
        logout.setBorder(new EmptyBorder(8, 12, 8, 12));
        logout.setFocusPainted(false);
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> logout());
        sidebar.add(logout);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.BACKGROUND);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.WHITE);
        header.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(17, 26, 17, 26)));
        pageTitle = Theme.heading("Dashboard");
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        userPanel.setOpaque(false);
        JLabel role = rolePill("PENJUAL");
        JLabel userName = new JLabel(user.fullName());
        userName.setFont(Theme.FONT_BOLD);
        userName.setForeground(Theme.TEXT);
        userPanel.add(clock);
        userPanel.add(role);
        userPanel.add(userName);
        header.add(pageTitle, BorderLayout.WEST);
        header.add(userPanel, BorderLayout.EAST);
        pageHost = new JPanel(new BorderLayout());
        pageHost.setBackground(Theme.BACKGROUND);
        right.add(header, BorderLayout.NORTH);
        right.add(pageHost, BorderLayout.CENTER);
        root.add(sidebar, BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);
        return root;
    }

    /** Customer workspace: storefront-style top navigation, not the cramped legacy sidebar. */
    private JPanel buildCustomerShell() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);

        // Two-row header keeps the logo, navigation, cart, and logout visible
        // on ordinary laptop resolutions without shrinking or clipping labels.
        JPanel header = new JPanel();
        header.setLayout(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER));

        JPanel topRow = new JPanel(new BorderLayout(18, 0));
        topRow.setOpaque(false);
        topRow.setBorder(new EmptyBorder(8, 22, 4, 22));

        JPanel brand = new JPanel(new BorderLayout(10, 0));
        brand.setOpaque(false);
        JLabel mark = logoMark(104);
        mark.setPreferredSize(new Dimension(110, 42));
        mark.setMaximumSize(new Dimension(110, 42));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("PANDAWA MOTOR");
        name.setFont(new Font("Segoe UI", Font.BOLD, 18));
        name.setForeground(Theme.NAVY_DARK);
        JLabel sub = new JLabel("SPAREPART & WORKSHOP");
        sub.setFont(new Font("Segoe UI", Font.BOLD, 11));
        sub.setForeground(Theme.MUTED);
        brandText.add(name);
        brandText.add(Box.createVerticalStrut(3));
        brandText.add(sub);
        brand.add(mark, BorderLayout.WEST);
        brand.add(brandText, BorderLayout.CENTER);
        brand.setPreferredSize(new Dimension(310, 48));
        topRow.add(brand, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        actions.setOpaque(false);
        cartButton = Theme.secondary("Keranjang (0)");
        cartButton.setIcon(new Theme.CartIcon(22));
        cartButton.setIconTextGap(8);
        cartButton.setPreferredSize(new Dimension(158, 40));
        cartButton.addActionListener(e -> showMiniCart());
        JButton logout = Theme.secondary("Keluar");
        logout.setPreferredSize(new Dimension(86, 40));
        logout.addActionListener(e -> logout());
        clock.setFont(Theme.FONT_BOLD);
        actions.add(clock);
        actions.add(cartButton);
        actions.add(logout);
        topRow.add(actions, BorderLayout.EAST);
        header.add(topRow, BorderLayout.NORTH);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 3));
        nav.setOpaque(false);
        nav.setBorder(new EmptyBorder(0, 10, 5, 10));
        List<String> customerPages = List.of("Dashboard", "Belanja Sparepart", "Layanan Bengkel", "Booking Servis", "Pesanan Saya", "Profil Saya");
        for (String page : customerPages) {
            String label = switch (page) {
                case "Dashboard" -> "Beranda";
                case "Belanja Sparepart" -> "Sparepart";
                case "Layanan Bengkel" -> "Layanan";
                case "Booking Servis" -> "Booking";
                case "Pesanan Saya" -> "Pesanan";
                case "Profil Saya" -> "Akun Saya";
                default -> page;
            };
            JButton navButton = new JButton(label);
            Theme.styleNavigation(navButton, false);
            navButton.setFocusPainted(false);
            navButton.setFocusable(false);
            navButton.setRolloverEnabled(false);
            navButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            navButton.setToolTipText(page);
            navButton.addActionListener(e -> showPage(page));
            navButtons.put(page, navButton);
            nav.add(navButton);
        }
        header.add(nav, BorderLayout.CENTER);

        pageTitle = Theme.heading("Beranda");
        pageHost = new JPanel(new BorderLayout());
        pageHost.setBackground(Theme.BACKGROUND);
        root.add(header, BorderLayout.NORTH);
        root.add(pageHost, BorderLayout.CENTER);
        return root;
    }

    private JLabel logoMark(int targetWidth) {
        JLabel mark = new JLabel();
        java.net.URL url = getClass().getResource("/images/pandawa-mark.jpg");
        if (url != null) {
            ImageIcon source = new ImageIcon(url);
            int originalWidth = Math.max(1, source.getIconWidth());
            int originalHeight = Math.max(1, source.getIconHeight());
            int targetHeight = Math.max(1, (int) Math.round(targetWidth * (double) originalHeight / originalWidth));
            mark.setIcon(new ImageIcon(source.getImage().getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH)));
        }
        mark.setHorizontalAlignment(SwingConstants.CENTER);
        mark.setVerticalAlignment(SwingConstants.CENTER);
        return mark;
    }

    private JLabel rolePill(String roleText) {
        JLabel role = new JLabel(roleText);
        role.setOpaque(true);
        role.setBackground(new Color(229, 242, 250));
        role.setForeground(Theme.BLUE);
        role.setFont(new Font("Segoe UI", Font.BOLD, 9));
        role.setBorder(new EmptyBorder(6, 9, 6, 9));
        return role;
    }

    private List<String> navigation() {
        return List.of("Dashboard", "Produk", "Layanan Bengkel", "Pesanan", "Booking Servis", "Pelanggan", "Stok Barang", "Profil Bengkel");
    }

    private String navLabel(String page) {
        return page;
    }

    private void showPage(String page) {
        currentPage = page; pageTitle.setText(page); pageHost.removeAll();
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(page);
            JButton button = entry.getValue();
            if (user.isAdmin()) {
                button.setBackground(active ? new Color(17, 93, 158) : Theme.NAVY_DARK);
                button.setForeground(active ? Color.WHITE : new Color(225, 236, 247));
                button.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(active ? new Color(54, 146, 207) : Theme.NAVY_DARK, 1, true),
                        new EmptyBorder(0, 13, 0, 10)));
            } else {
                Theme.styleNavigation(button, active);
            }
        }
        try { pageHost.add(buildPage(page), BorderLayout.CENTER); }
        catch (Exception ex) { pageHost.add(errorPanel(ex), BorderLayout.CENTER); }
        pageHost.revalidate(); pageHost.repaint();
        if (!user.isAdmin()) updateCartButton(false);
    }

    private JPanel buildPage(String page) throws Exception {
        return switch (page) {
            case "Dashboard" -> dashboardPage();
            case "Produk" -> productAdminPage();
            case "Belanja Sparepart" -> productCustomerPage();
            case "Layanan Bengkel" -> servicePage();
            case "Keranjang" -> cartPage();
            case "Pesanan", "Pesanan Saya" -> ordersPage();
            case "Booking Servis" -> bookingsPage();
            case "Pelanggan" -> customersPage();
            case "Stok Barang" -> stockPage();
            case "Profil Bengkel" -> companyPage();
            case "Profil Saya" -> profilePage();
            default -> errorPanel(new IllegalArgumentException("Halaman tidak tersedia."));
        };
    }

    private JPanel dashboardPage() throws Exception {
        if (!user.isAdmin()) return customerStorefrontDashboard();

        JPanel page = Theme.page();
        DashboardStats stats = context.dashboard.getStats();
        Map<YearMonth, BigDecimal> monthlyRevenue = context.dashboard.getMonthlyRevenue(6);

        JPanel welcome = new JPanel(new BorderLayout());
        welcome.setBackground(Theme.NAVY);
        welcome.setBorder(new EmptyBorder(22, 25, 22, 25));
        welcome.setPreferredSize(new Dimension(0, 100));
        welcome.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Selamat datang, " + user.fullName());
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel sub = new JLabel("Pantau penjualan, transaksi, dan aktivitas toko Pandawa Motor.");
        sub.setForeground(new Color(213, 229, 243));
        sub.setFont(Theme.FONT);
        copy.add(title);
        copy.add(Box.createVerticalStrut(7));
        copy.add(sub);
        welcome.add(copy, BorderLayout.CENTER);

        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 14));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(0, 98));
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 98));
        JPanel revenueCard = compactStatCard("Pendapatan lunas", compactRupiah(stats.revenue().doubleValue()), "Pembayaran terkonfirmasi");
        revenueCard.setToolTipText("Total pendapatan lunas: " + FormatUtil.rupiah(stats.revenue()));
        cards.add(revenueCard);
        cards.add(compactStatCard("Total pesanan", String.valueOf(stats.orderCount()), "Seluruh transaksi"));
        cards.add(compactStatCard("Booking servis", String.valueOf(stats.bookingCount()), "Permintaan layanan pelanggan"));
        JPanel cards2 = new JPanel(new GridLayout(1, 3, 14, 14));
        cards2.setOpaque(false);
        cards2.setPreferredSize(new Dimension(0, 98));
        cards2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 98));
        cards2.add(compactStatCard("Produk aktif", String.valueOf(stats.productCount()), "Katalog yang ditampilkan"));
        cards2.add(compactStatCard("Pelanggan", String.valueOf(stats.customerCount()), "Akun terdaftar"));
        cards2.add(compactStatCard("Stok rendah", String.valueOf(stats.lowStockCount()), "Produk dengan stok ≤ 5"));

        JPanel recent = recentActivityPanel();
        Theme.ViewportPanel stack = new Theme.ViewportPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.add(welcome);
        stack.add(Box.createVerticalStrut(12));
        stack.add(cards);
        stack.add(Box.createVerticalStrut(10));
        stack.add(cards2);
        stack.add(Box.createVerticalStrut(12));
        stack.add(salesReportCard(monthlyRevenue));
        stack.add(Box.createVerticalStrut(16));
        stack.add(recent);
        JScrollPane dashboardScroll = Theme.scroll(stack);
        dashboardScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        page.add(dashboardScroll, BorderLayout.CENTER);
        return page;
    }

    private JPanel salesReportCard(Map<YearMonth, BigDecimal> monthlyRevenue) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = Theme.heading("Laporan Penjualan");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        JLabel subtitle = Theme.muted("Pendapatan dari transaksi lunas. Klik batang bulan untuk melihat riwayat transaksinya.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitle);
        JLabel period = new JLabel("6 BULAN TERAKHIR");
        period.setOpaque(true);
        period.setBackground(new Color(231, 243, 252));
        period.setForeground(Theme.BLUE);
        period.setFont(new Font("Segoe UI", Font.BOLD, 9));
        period.setBorder(new EmptyBorder(7, 10, 7, 10));
        header.add(titles, BorderLayout.WEST);
        header.add(period, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);
        SalesChartPanel chart = new SalesChartPanel(monthlyRevenue, this::showMonthlyTransactions);
        card.add(chart, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(0, 340));
        card.setMinimumSize(new Dimension(0, 320));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));
        return card;
    }

    private void showMonthlyTransactions(YearMonth month) {
        try {
            List<OrderSummary> orders = context.orders.findPaidByMonth(month);
            String monthName = month.getMonth().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("id-ID"));
            BigDecimal totalRevenue = orders.stream().map(OrderSummary::total)
                    .filter(value -> value != null).reduce(BigDecimal.ZERO, BigDecimal::add);

            DefaultTableModel model = tableModel("Nomor Pesanan", "Pelanggan", "Tanggal", "Total Pembayaran", "Metode Pembayaran", "Status Pesanan");
            for (OrderSummary order : orders) {
                model.addRow(new Object[]{order.orderCode(), order.customerName(),
                        FormatUtil.dateTime(order.createdAt()), FormatUtil.rupiah(order.total()),
                        order.paymentMethod(), order.orderStatus()});
            }

            JTable table = Theme.table(model);
            table.setAutoCreateRowSorter(true);
            int[] widths = {165, 180, 155, 160, 175, 160};
            for (int i = 0; i < widths.length; i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            }

            JPanel content = new JPanel(new BorderLayout(0, 12));
            content.setBackground(Theme.BACKGROUND);
            content.setBorder(new EmptyBorder(18, 20, 16, 20));

            JPanel header = new JPanel();
            header.setOpaque(false);
            header.setLayout(new BorderLayout());
            JLabel title = Theme.heading("Riwayat Transaksi Lunas");
            JLabel subtitle = Theme.muted(monthName + " " + month.getYear()
                    + "  |  " + orders.size() + " transaksi  |  Total " + FormatUtil.rupiah(totalRevenue));
            header.add(title);
            header.add(Box.createVerticalStrut(5));
            header.add(subtitle);
            content.add(header, BorderLayout.NORTH);

            if (orders.isEmpty()) {
                JLabel empty = Theme.muted("Tidak ada transaksi lunas pada bulan ini.");
                empty.setHorizontalAlignment(SwingConstants.CENTER);
                content.add(empty, BorderLayout.CENTER);
            } else {
                JScrollPane scroll = Theme.scroll(table);
                scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
                content.add(scroll, BorderLayout.CENTER);
            }

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            actions.setOpaque(false);
            JButton close = Theme.secondary("Tutup");
            close.addActionListener(e -> SwingUtilities.getWindowAncestor(close).dispose());
            actions.add(close);
            content.add(actions, BorderLayout.SOUTH);

            JDialog dialog = new JDialog(this, "Transaksi " + monthName + " " + month.getYear(), true);
            dialog.setContentPane(content);
            Theme.fitWindow(dialog, 1040, 600, 720, 440, this);
            dialog.setVisible(true);
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private static String compactRupiah(double value) {
        if (value >= 1_000_000) return String.format(Locale.forLanguageTag("id-ID"), "Rp%.1f jt", value / 1_000_000d);
        if (value >= 1_000) return String.format(Locale.forLanguageTag("id-ID"), "Rp%.0f rb", value / 1_000d);
        return "Rp" + Math.round(value);
    }

    /** Readable six-month chart with nonzero value labels and a rounded rupiah scale. */
    private static final class SalesChartPanel extends JPanel {
        private final List<YearMonth> months;
        private final List<BigDecimal> values;
        private final Consumer<YearMonth> onMonthClick;
        private final List<Rectangle> monthHitAreas = new ArrayList<>();

        SalesChartPanel(Map<YearMonth, BigDecimal> data, Consumer<YearMonth> onMonthClick) {
            this.months = new ArrayList<>(data.keySet());
            this.values = new ArrayList<>();
            this.onMonthClick = onMonthClick;
            for (YearMonth month : months) values.add(data.getOrDefault(month, BigDecimal.ZERO));
            setOpaque(false);
            setPreferredSize(new Dimension(0, 245));
            setMinimumSize(new Dimension(0, 225));
            setToolTipText("");
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent event) {
                    int index = monthAt(event.getPoint());
                    if (index >= 0 && SalesChartPanel.this.onMonthClick != null) {
                        SalesChartPanel.this.onMonthClick.accept(months.get(index));
                    }
                }
            });
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override public void mouseMoved(MouseEvent event) {
                    setCursor(monthAt(event.getPoint()) >= 0
                            ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                            : Cursor.getDefaultCursor());
                }
            });
        }

        private int monthAt(Point point) {
            for (int i = 0; i < monthHitAreas.size(); i++) {
                if (monthHitAreas.get(i).contains(point)) return i;
            }
            return -1;
        }

        @Override public String getToolTipText(MouseEvent event) {
            int index = monthAt(event.getPoint());
            if (index < 0) return null;
            YearMonth month = months.get(index);
            return "Klik untuk melihat transaksi lunas " +
                    month.getMonth().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("id-ID")) +
                    " " + month.getYear();
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getWidth() < 160 || getHeight() < 130) return;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int right = 24;
            int top = 34;
            int bottom = 50;
            boolean hasSales = values.stream().anyMatch(value -> value != null && value.signum() > 0);
            double max = values.stream().filter(value -> value != null)
                    .mapToDouble(BigDecimal::doubleValue).max().orElse(0d);
            double ceiling = hasSales ? niceCeiling(max) : 1_000_000d;

            g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            FontMetrics axisMetrics = g.getFontMetrics();
            int left = 78;
            int plotWidth = Math.max(40, width - left - right);
            int plotHeight = Math.max(80, height - top - bottom);
            int baseline = top + plotHeight;

            for (int i = 0; i <= 4; i++) {
                int y = baseline - (plotHeight * i / 4);
                double tick = ceiling * i / 4d;
                String label = compactRupiah(tick);
                g.setColor(new Color(232, 237, 243));
                g.drawLine(left, y, left + plotWidth, y);
                g.setColor(Theme.MUTED);
                g.drawString(label, left - axisMetrics.stringWidth(label) - 12, y + 4);
            }

            if (!hasSales) {
                g.setColor(Theme.MUTED);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                String empty = "Belum ada pendapatan lunas pada periode ini.";
                FontMetrics fm = g.getFontMetrics();
                g.drawString(empty, left + Math.max(0, (plotWidth - fm.stringWidth(empty)) / 2),
                        top + plotHeight / 2);
            }

            int count = Math.max(1, months.size());
            double slot = (double) plotWidth / count;
            int barWidth = (int) Math.max(20, Math.min(58, slot * .48));
            monthHitAreas.clear();
            for (int i = 0; i < months.size(); i++) {
                int hitX = (int) Math.floor(left + i * slot);
                int hitWidth = Math.max(1, (int) Math.ceil(slot));
                monthHitAreas.add(new Rectangle(hitX, top, hitWidth, plotHeight + bottom));
                double value = values.get(i) == null ? 0d : Math.max(0d, values.get(i).doubleValue());
                int barHeight = (int) Math.round((value / ceiling) * plotHeight);
                int x = (int) Math.round(left + i * slot + (slot - barWidth) / 2);
                int y = baseline - barHeight;

                if (value > 0) {
                    g.setPaint(new GradientPaint(x, y, Theme.BLUE_LIGHT, x, baseline, Theme.BLUE));
                    g.fillRoundRect(x, y, barWidth, Math.max(4, barHeight), 9, 9);

                    String valueLabel = compactRupiah(value);
                    g.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    FontMetrics fm = g.getFontMetrics();
                    int labelX = (int) Math.round(left + i * slot + (slot - fm.stringWidth(valueLabel)) / 2);
                    labelX = Math.max(left, Math.min(labelX, left + plotWidth - fm.stringWidth(valueLabel)));
                    if (barHeight >= 34) {
                        g.setColor(Color.WHITE);
                        g.drawString(valueLabel, labelX, y + 16);
                    } else {
                        g.setColor(Theme.NAVY);
                        g.drawString(valueLabel, labelX, Math.max(top + 12, y - 8));
                    }
                }

                String month = months.get(i).getMonth().getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("id-ID"));
                String year = String.valueOf(months.get(i).getYear());
                String tickLabel = month + " '" + year.substring(2);
                g.setColor(Theme.MUTED);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                FontMetrics fm = g.getFontMetrics();
                int monthX = (int) Math.round(left + i * slot + (slot - fm.stringWidth(tickLabel)) / 2);
                g.drawString(tickLabel, monthX, baseline + 22);
            }
            g.dispose();
        }

        private static double niceCeiling(double maximum) {
            if (maximum <= 0d) return 1_000_000d;
            double rawStep = maximum / 4d;
            double magnitude = Math.pow(10d, Math.floor(Math.log10(rawStep)));
            double normalized = rawStep / magnitude;
            double niceStep = normalized <= 1d ? 1d
                    : normalized <= 2d ? 2d
                    : normalized <= 5d ? 5d : 10d;
            return niceStep * magnitude * 4d;
        }
    }

    private JPanel customerStorefrontDashboard() throws Exception {
        JPanel page = Theme.page();
        List<Product> products = new ArrayList<>(context.products.findAll(true, "", "Semua Kategori"));
        List<OrderSummary> orders = context.orders.findAll(user.customerId());
        List<Booking> bookings = context.bookings.findAll(user.customerId());
        Theme.ViewportPanel stack = new Theme.ViewportPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        // Full-width workshop photograph with a contrast gradient behind the copy.
        JPanel hero = new JPanel(new BorderLayout()) {
            private final Image photo = new ImageIcon(MainFrame.class.getResource("/images/storefront-workshop.jpg")).getImage();
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                int w = getWidth(), h = getHeight();
                if (w <= 0 || h <= 0) { g.dispose(); return; }
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                double scale = Math.max((double) w / photo.getWidth(null), (double) h / photo.getHeight(null));
                int iw = (int) Math.ceil(photo.getWidth(null) * scale);
                int ih = (int) Math.ceil(photo.getHeight(null) * scale);
                g.drawImage(photo, w - iw, (int)((h - ih) * 0.58), iw, ih, this);
                g.setPaint(new LinearGradientPaint(0f, 0f, (float) w, 0f,
                    new float[]{0f, .40f, .65f, 1f},
                    new Color[]{new Color(7, 15, 27, 245), new Color(7, 15, 27, 225), new Color(7, 15, 27, 100), new Color(7, 15, 27, 15)}));
                g.fillRect(0, 0, w, h);
                g.dispose();
            }
        };
        hero.setBackground(Theme.NAVY_DARK);
        hero.setBorder(new EmptyBorder(24, 30, 24, 30));
        hero.setPreferredSize(new Dimension(0, 270));
        hero.setMinimumSize(new Dimension(0, 270));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("PANDAWA MOTOR  /  CUSTOMER STORE");
        eyebrow.setForeground(new Color(119, 220, 237));
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel title = new JLabel("Halo, " + user.fullName() + "!");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        JLabel headline = new JLabel("Semua kebutuhan kendaraan, lebih praktis.");
        headline.setForeground(Color.WHITE);
        headline.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel desc = new JLabel("Pilih sparepart, pesan online, lalu ambil langsung di bengkel.");
        desc.setForeground(new Color(220, 233, 245));
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JPanel searchRow = new JPanel(new BorderLayout(7, 0));
        searchRow.setOpaque(false);
        JTextField quickSearch = Theme.textField(24);
        quickSearch.setText("Cari nama atau kode sparepart...");
        quickSearch.setForeground(Theme.MUTED);
        quickSearch.setPreferredSize(new Dimension(320, 36));
        quickSearch.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if ("Cari nama atau kode sparepart...".equals(quickSearch.getText())) {
                    quickSearch.setText("");
                    quickSearch.setForeground(Theme.TEXT);
                }
            }
        });
        quickSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyPressed(java.awt.event.KeyEvent e) {
                if ("Cari nama atau kode sparepart...".equals(quickSearch.getText())
                        && !e.isControlDown() && !e.isAltDown()
                        && e.getKeyCode() != java.awt.event.KeyEvent.VK_TAB
                        && e.getKeyCode() != java.awt.event.KeyEvent.VK_SHIFT) {
                    quickSearch.setText("");
                    quickSearch.setForeground(Theme.TEXT);
                }
            }
        });
        quickSearch.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                if (quickSearch.getText().isBlank()) {
                    quickSearch.setText("Cari nama atau kode sparepart...");
                    quickSearch.setForeground(Theme.MUTED);
                }
            }
        });
        JButton searchButton = Theme.primary("Cari");
        searchButton.setPreferredSize(new Dimension(76, 36));
        Runnable doSearch = () -> {
            String query = quickSearch.getText().trim();
            pendingProductSearch = "Cari nama atau kode sparepart...".equals(query) ? "" : query;
            showPage("Belanja Sparepart");
        };
        searchButton.addActionListener(e -> doSearch.run());
        quickSearch.addActionListener(e -> doSearch.run());
        searchRow.add(quickSearch, BorderLayout.CENTER);
        searchRow.add(searchButton, BorderLayout.EAST);

        for (JLabel label : new JLabel[]{eyebrow, title, headline, desc}) {
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        copy.add(Box.createVerticalGlue());
        copy.add(eyebrow);
        copy.add(Box.createVerticalStrut(12));
        copy.add(title);
        copy.add(Box.createVerticalStrut(10));
        copy.add(headline);
        copy.add(Box.createVerticalStrut(8));
        copy.add(desc);
        copy.add(Box.createVerticalStrut(18));
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchRow.setMaximumSize(new Dimension(450, 40));
        copy.add(searchRow);
        copy.add(Box.createVerticalGlue());
        hero.add(copy, BorderLayout.CENTER);
        stack.add(hero);
        stack.add(Box.createVerticalStrut(11));

        // Buyer home stays focused on the storefront; order and booking counts remain in their own pages.
        // Keep the buyer dashboard focused on shopping; workshop information stays in its own page.
        // Category shortcuts are visible immediately after login.
        JPanel categorySection = new JPanel(new BorderLayout(0, 8));
        categorySection.setOpaque(false);
        JPanel categoryHeading = new JPanel(new BorderLayout());
        categoryHeading.setOpaque(false);
        categoryHeading.add(Theme.heading("Belanja berdasarkan kategori"), BorderLayout.WEST);
        categorySection.add(categoryHeading, BorderLayout.NORTH);
        JPanel categories = new JPanel(new GridLayout(1, 6, 9, 0));
        categories.setOpaque(false);
        String[][] categoryData = {
                {"Sistem Pengereman", ""}, {"Filter", ""}, {"Pengapian", ""},
                {"Oli & Pelumas", ""}, {"Kelistrikan", ""}, {"Kaki-kaki", ""}
        };
        for (String[] item : categoryData) {
            String categoryLabel = item[0].equals("Sistem Pengereman") ? "Sistem Rem" : item[0];
            JButton categoryButton = Theme.secondary(categoryLabel);
            categoryButton.setFont(new Font("Segoe UI", Font.BOLD, 11));
            categoryButton.setPreferredSize(new Dimension(0, 40));
            categoryButton.addActionListener(e -> {
                pendingProductCategory = item[0];
                showPage("Belanja Sparepart");
            });
            categories.add(categoryButton);
        }
        categorySection.add(categories, BorderLayout.CENTER);
        categorySection.setPreferredSize(new Dimension(0, 62));
        categorySection.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        stack.add(categorySection);
        stack.add(Box.createVerticalStrut(13));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JPanel headingCopy = new JPanel();
        headingCopy.setOpaque(false);
        headingCopy.setLayout(new BoxLayout(headingCopy, BoxLayout.Y_AXIS));
        JLabel featured = Theme.heading("Rekomendasi Sparepart");
        featured.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel hint = Theme.muted("Pilihan produk untuk perawatan kendaraan Anda.");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        headingCopy.add(featured);
        headingCopy.add(Box.createVerticalStrut(3));
        headingCopy.add(hint);
        JButton viewAll = Theme.secondary("Lihat semua produk  →");
        viewAll.addActionListener(e -> showPage("Belanja Sparepart"));
        heading.add(headingCopy, BorderLayout.WEST);
        heading.add(viewAll, BorderLayout.EAST);
        stack.add(heading);
        stack.add(Box.createVerticalStrut(8));

        JPanel productGrid = new JPanel(new GridLayout(0, 4, 13, 13));
        productGrid.setOpaque(false);
        for (int i = 0; i < Math.min(8, products.size()); i++) productGrid.add(productCard(products.get(i)));
        if (products.isEmpty()) productGrid.add(emptyCard("Belum ada produk aktif. Silakan hubungi bengkel atau coba lagi setelah katalog diperbarui."));
        stack.add(productGrid);
        stack.add(Box.createVerticalStrut(18));

        stack.add(customerRecentActivityPanel(orders, bookings));

        JScrollPane buyerScroll = Theme.scroll(stack);
        buyerScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        buyerScroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                int width = buyerScroll.getViewport().getWidth();
                int columns = width >= 1180 ? 4 : width >= 860 ? 3 : width >= 560 ? 2 : 1;
                productGrid.setLayout(new GridLayout(0, columns, 13, 13));
                int rows = Math.max(1, (int) Math.ceil(productGrid.getComponentCount() / (double) columns));
                productGrid.setPreferredSize(new Dimension(0, rows * 270 + Math.max(0, rows - 1) * 13));
                productGrid.revalidate();
                stack.revalidate();
            }
        });
        page.add(buyerScroll, BorderLayout.CENTER);
        return page;
    }

    private JPanel featureCard(String title, String note, String symbol) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(10, 0));
        JLabel icon = new JLabel(symbol, SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 24));
        icon.setForeground(Theme.BLUE);
        icon.setPreferredSize(new Dimension(38, 42));
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 12));
        heading.setForeground(Theme.NAVY);
        JLabel desc = Theme.muted(note);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        copy.add(heading);
        copy.add(Box.createVerticalStrut(4));
        copy.add(desc);
        card.add(icon, BorderLayout.WEST);
        card.add(copy, BorderLayout.CENTER);
        return card;
    }

    private JComponent resourceImageLabel(String resourcePath, int width, int height) {
        Theme.PhotoPanel photo = new Theme.PhotoPanel(resourcePath);
        photo.setPreferredSize(new Dimension(width, height));
        photo.setMinimumSize(new Dimension(width, height));
        return photo;
    }

    private JPanel recentActivityPanel() throws Exception {
        JPanel wrapper=new JPanel(new GridLayout(1,2,14,14));wrapper.setOpaque(false);
        wrapper.setPreferredSize(new Dimension(0, 290));
        wrapper.setMinimumSize(new Dimension(0, 290));
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 290));
        DefaultTableModel orderModel=tableModel("Nomor","Pelanggan","Total","Status");
        List<OrderSummary> orders=context.orders.findAll(null);
        for(int i=0;i<Math.min(5,orders.size());i++){OrderSummary o=orders.get(i);orderModel.addRow(new Object[]{o.orderCode(),o.customerName(),FormatUtil.rupiah(o.total()),o.orderStatus()});}
        JTable orderTable=Theme.table(orderModel);orderTable.setRowHeight(32);orderTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);orderTable.getColumnModel().getColumn(3).setCellRenderer(new OrderStatusRenderer());
        JPanel orderCard=Theme.card();orderCard.setLayout(new BorderLayout(0,10));JLabel orderTitle=Theme.heading("Pesanan terbaru");orderTitle.setFont(new Font("Segoe UI",Font.BOLD,15));orderCard.add(orderTitle,BorderLayout.NORTH);orderCard.add(Theme.scroll(orderTable),BorderLayout.CENTER);

        DefaultTableModel bookingModel=tableModel("Kode","Pelanggan","Layanan","Tanggal","Status");
        List<Booking> bookings=context.bookings.findAll(null);
        for(int i=0;i<Math.min(5,bookings.size());i++){Booking b=bookings.get(i);bookingModel.addRow(new Object[]{b.bookingCode(),b.customerName(),b.serviceName(),b.bookingDate(),b.status()});}
        JTable bookingTable=Theme.table(bookingModel);bookingTable.setRowHeight(32);bookingTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);bookingTable.getColumnModel().getColumn(4).setCellRenderer(new OrderStatusRenderer());
        JPanel bookingCard=Theme.card();bookingCard.setLayout(new BorderLayout(0,10));JLabel bookingTitle=Theme.heading("Booking servis terbaru");bookingTitle.setFont(new Font("Segoe UI",Font.BOLD,15));bookingCard.add(bookingTitle,BorderLayout.NORTH);bookingCard.add(Theme.scroll(bookingTable),BorderLayout.CENTER);
        orderCard.setMinimumSize(new Dimension(0, 280));
        bookingCard.setMinimumSize(new Dimension(0, 280));
        wrapper.add(orderCard);wrapper.add(bookingCard);return wrapper;
    }

    private JPanel customerRecentActivityPanel(List<OrderSummary> orders, List<Booking> bookings) {
        JPanel wrapper = new JPanel(new GridLayout(1, 2, 14, 14));
        wrapper.setOpaque(false);
        wrapper.setPreferredSize(new Dimension(0, 250));
        wrapper.setMinimumSize(new Dimension(0, 250));
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        DefaultTableModel orderModel = tableModel("Nomor", "Total", "Status");
        for (int i = 0; i < Math.min(5, orders.size()); i++) {
            OrderSummary order = orders.get(i);
            orderModel.addRow(new Object[]{order.orderCode(), FormatUtil.rupiah(order.total()), order.orderStatus()});
        }
        JTable orderTable = Theme.table(orderModel);
        orderTable.setRowHeight(44);
        orderTable.getColumnModel().getColumn(2).setCellRenderer(new OrderStatusRenderer());
        JPanel orderCard = Theme.card();
        orderCard.setLayout(new BorderLayout(0, 10));
        JLabel orderTitle = Theme.heading("Pesanan terakhir");
        orderTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        orderCard.add(orderTitle, BorderLayout.NORTH);
        orderCard.add(Theme.scroll(orderTable), BorderLayout.CENTER);

        DefaultTableModel bookingModel = tableModel("Kode", "Layanan", "Status");
        for (int i = 0; i < Math.min(5, bookings.size()); i++) {
            Booking booking = bookings.get(i);
            bookingModel.addRow(new Object[]{booking.bookingCode(), booking.serviceName(), booking.status()});
        }
        JTable bookingTable = Theme.table(bookingModel);
        bookingTable.setRowHeight(44);
        bookingTable.getColumnModel().getColumn(2).setCellRenderer(new OrderStatusRenderer());
        JPanel bookingCard = Theme.card();
        bookingCard.setLayout(new BorderLayout(0, 10));
        JLabel bookingTitle = Theme.heading("Booking terakhir");
        bookingTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        bookingCard.add(bookingTitle, BorderLayout.NORTH);
        bookingCard.add(Theme.scroll(bookingTable), BorderLayout.CENTER);
        orderCard.setMinimumSize(new Dimension(0, 240));
        bookingCard.setMinimumSize(new Dimension(0, 240));
        wrapper.add(orderCard);
        wrapper.add(bookingCard);
        return wrapper;
    }

    private JPanel compactStatCard(String title, String value, String note) {
        JPanel p = statCard(title, value, note);
        p.setBorder(new EmptyBorder(12, 15, 12, 15));
        p.setPreferredSize(new Dimension(0, 98));
        p.setMinimumSize(new Dimension(0, 98));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 98));
        return p;
    }

    private JPanel statCard(String title, String value, String note) {
        JPanel p = Theme.card();
        p.setLayout(new BorderLayout(4, 7));
        JLabel t = Theme.muted(title);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 22));
        v.setForeground(Theme.NAVY);
        JLabel n = Theme.muted(note);
        n.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        p.add(t, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        p.add(n, BorderLayout.SOUTH);
        p.setPreferredSize(new Dimension(0, 118));
        p.setMinimumSize(new Dimension(0, 118));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        return p;
    }
    private JPanel infoCard(String title,List<String> lines){JPanel p=Theme.card();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));JLabel h=Theme.heading(title);h.setFont(new Font("Segoe UI",Font.BOLD,15));p.add(h);p.add(Box.createVerticalStrut(10));for(String line:lines){JLabel l=new JLabel("•  "+line);l.setForeground(Theme.TEXT);l.setFont(Theme.FONT);l.setBorder(new EmptyBorder(5,0,5,0));p.add(l);}return p;}
    private JPanel actionCard(String title,String desc,String button,Runnable action){JPanel p=Theme.card();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.add(Theme.heading(title));p.add(Box.createVerticalStrut(8));p.add(Theme.muted(desc));p.add(Box.createVerticalStrut(18));JButton b=Theme.primary(button);b.setAlignmentX(Component.LEFT_ALIGNMENT);b.addActionListener(e->action.run());p.add(b);return p;}

    private JPanel productAdminPage() throws Exception {
        JPanel page = Theme.page();
        JPanel north = new JPanel();
        north.setOpaque(false);
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        north.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel intro = new JPanel(new BorderLayout(10, 0));
        intro.setOpaque(false);
        intro.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel introText = new JPanel();
        introText.setOpaque(false);
        introText.setLayout(new BoxLayout(introText, BoxLayout.Y_AXIS));
        JLabel title = Theme.heading("Kelola Produk Sparepart");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        introText.add(title);
        introText.add(Box.createVerticalStrut(5));
        introText.add(Theme.muted("Perbarui katalog, harga, ketersediaan, dan informasi produk."));
        intro.add(introText, BorderLayout.CENTER);
        north.add(intro);
        north.add(Box.createVerticalStrut(14));

        JPanel summary = new JPanel(new GridLayout(1, 3, 12, 0));
        summary.setOpaque(false);
        summary.setAlignmentX(Component.LEFT_ALIGNMENT);
        summary.setPreferredSize(new Dimension(0, 118));
        summary.setMinimumSize(new Dimension(0, 118));
        summary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        JPanel toolbar = new JPanel(new Theme.WrapLayout(FlowLayout.LEFT, 7, 5));
        toolbar.setOpaque(false);
        toolbar.setAlignmentX(Component.LEFT_ALIGNMENT);
        toolbar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        JButton add = Theme.primary("+ Tambah produk");
        add.setPreferredSize(new Dimension(185, 40));
        add.setMinimumSize(new Dimension(185, 40));
        JTextField search = Theme.textField(16);
        search.setPreferredSize(new Dimension(180, 40));
        search.setToolTipText("Cari kode, nama, kategori, atau deskripsi produk");
        JComboBox<String> category = new JComboBox<>();
        category.addItem("Semua Kategori");
        for (String value : context.products.categories()) category.addItem(value);
        category.setFont(Theme.FONT);
        category.setPreferredSize(new Dimension(145, 40));
        JComboBox<String> status = new JComboBox<>(new String[]{"Semua status", "Aktif", "Nonaktif"});
        status.setFont(Theme.FONT);
        status.setPreferredSize(new Dimension(125, 40));
        JButton refreshButton = Theme.secondary("Muat ulang");
        JButton edit = Theme.secondary("Edit");
        JButton detail = Theme.secondary("Detail");
        JButton toggle = Theme.secondary("Ubah status");
        toolbar.add(search);
        toolbar.add(category);
        toolbar.add(status);
        toolbar.add(refreshButton);
        toolbar.add(add);
        toolbar.add(edit);
        toolbar.add(detail);
        toolbar.add(toggle);
        DefaultTableModel model = tableModel("ID", "Kode", "Nama Produk", "Kategori", "Harga", "Stok", "Status");
        JTable table = Theme.table(model);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMinWidth(48);
        table.getColumnModel().getColumn(0).setMaxWidth(62);
        table.getColumnModel().getColumn(1).setPreferredWidth(110);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(145);
        table.getColumnModel().getColumn(5).setPreferredWidth(70);
        table.getColumnModel().getColumn(6).setPreferredWidth(95);
        table.getColumnModel().getColumn(6).setCellRenderer(new ServiceStatusRenderer());

        List<Product> allProducts = new ArrayList<>();
        table.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) return;
            int selected = table.getSelectedRow();
            if (selected < 0) {
                toggle.setText("Ubah status");
                toggle.setForeground(Theme.NAVY);
                return;
            }
            int modelRow = table.convertRowIndexToModel(selected);
            long selectedId = Long.parseLong(String.valueOf(model.getValueAt(modelRow, 0)));
            Product selectedProduct = allProducts.stream().filter(item -> item.id() == selectedId).findFirst().orElse(null);
            if (selectedProduct != null && selectedProduct.active()) {
                toggle.setText("Nonaktifkan");
                toggle.setForeground(Theme.RED);
            } else {
                toggle.setText("Aktifkan");
                toggle.setForeground(Theme.GREEN);
            }
        });
        Runnable updateSummary = () -> {
            long active = allProducts.stream().filter(Product::active).count();
            long inactive = allProducts.size() - active;
            long lowStock = allProducts.stream().filter(p -> p.active() && p.stock() <= 5).count();
            summary.removeAll();
            summary.add(statCard("Produk aktif", String.valueOf(active), "Tersedia di katalog"));
            summary.add(statCard("Stok rendah", String.valueOf(lowStock), "Stok aktif ≤ 5 unit"));
            summary.add(statCard("Produk nonaktif", String.valueOf(inactive), "Disembunyikan dari katalog"));
            summary.revalidate();
            summary.repaint();
        };
        Runnable filter = () -> applyProductFilter(allProducts, model, search.getText(),
                String.valueOf(category.getSelectedItem()), String.valueOf(status.getSelectedItem()));
        Runnable refresh = () -> {
            try {
                allProducts.clear();
                allProducts.addAll(context.products.findAll(false, "", "Semua Kategori"));
                updateSummary.run();
                filter.run();
            } catch (Exception ex) {
                showError(ex);
            }
        };
        add.addActionListener(e -> editProduct(null, refresh));
        edit.addActionListener(e -> {
            Product selected = selectedProduct(table);
            if (selected != null) editProduct(selected, refresh);
        });
        detail.addActionListener(e -> {
            Product selected = selectedProduct(table);
            if (selected != null) showProductDetail(selected);
        });
        toggle.addActionListener(e -> {
            Product selected = selectedProduct(table);
            if (selected == null) return;
            String action = selected.active() ? "menonaktifkan" : "mengaktifkan";
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Apakah Anda yakin ingin " + action + " produk '" + selected.name() + "'?",
                    "Konfirmasi status produk", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    context.products.setActive(selected.id(), !selected.active());
                    refresh.run();
                } catch (Exception ex) {
                    showError(ex);
                }
            }
        });
        refreshButton.addActionListener(e -> refresh.run());
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filter.run(); }
            @Override public void removeUpdate(DocumentEvent e) { filter.run(); }
            @Override public void changedUpdate(DocumentEvent e) { filter.run(); }
        });
        category.addActionListener(e -> filter.run());
        status.addActionListener(e -> filter.run());

        north.add(summary);
        north.add(Box.createVerticalStrut(14));
        north.add(toolbar);
        page.add(north, BorderLayout.NORTH);
        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel tableTitle = Theme.heading("Daftar produk");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(Theme.scroll(table), BorderLayout.CENTER);
        page.add(tableCard, BorderLayout.CENTER);
        refresh.run();
        return page;
    }

    private void applyProductFilter(List<Product> products, DefaultTableModel model, String keyword,
                                    String category, String status) {
        model.setRowCount(0);
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        for (Product product : products) {
            if (!"Semua Kategori".equals(category) && !product.category().equalsIgnoreCase(category)) continue;
            if ("Aktif".equals(status) && !product.active()) continue;
            if ("Nonaktif".equals(status) && product.active()) continue;
            String searchable = (product.code() + " " + product.name() + " " + product.category() + " "
                    + (product.description() == null ? "" : product.description())).toLowerCase(Locale.ROOT);
            if (!searchable.contains(query)) continue;
            model.addRow(new Object[]{product.id(), product.code(), product.name(), product.category(),
                    FormatUtil.rupiah(product.price()), product.stock(), product.active() ? "Aktif" : "Nonaktif"});
        }
    }

    private void editProduct(Product existing,Runnable refresh){
        try{ProductDialog dialog=new ProductDialog(this,existing,context.products.categories());dialog.setVisible(true);if(dialog.getResult()!=null){context.products.save(dialog.getResult());refresh.run();}}catch(Exception ex){showError(ex);}
    }
    private Product selectedProduct(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            notice("Pilih produk terlebih dahulu.");
            return null;
        }
        try {
            int modelRow = table.convertRowIndexToModel(row);
            return context.products.findById(Long.parseLong(String.valueOf(table.getModel().getValueAt(modelRow, 0))));
        } catch (Exception ex) {
            showError(ex);
            return null;
        }
    }

    private JPanel productCustomerPage() throws Exception {
        JPanel page = Theme.page();
        JPanel north = new JPanel();
        north.setOpaque(false);
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(Theme.heading("Belanja Sparepart"), BorderLayout.WEST);
        JLabel resultCount = Theme.muted("Memuat katalog...");
        heading.add(resultCount, BorderLayout.EAST);
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tools.setOpaque(false);
        tools.setAlignmentX(Component.LEFT_ALIGNMENT);
        tools.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JTextField search = Theme.textField(22);
        search.setPreferredSize(new Dimension(260, 40));
        search.setToolTipText("Cari nama atau kode sparepart");
        JComboBox<String> category = new JComboBox<>();
        category.addItem("Semua Kategori");
        for (String value : context.products.categories()) category.addItem(value);
        category.setFont(Theme.FONT);
        category.setEditable(false);
        category.setMaximumRowCount(8);
        category.setToolTipText("Pilih kategori untuk menyaring daftar sparepart");
        if (pendingProductCategory != null) category.setSelectedItem(pendingProductCategory);
        if (pendingProductSearch != null && !pendingProductSearch.isBlank()) search.setText(pendingProductSearch);
        pendingProductCategory = "Semua Kategori";
        pendingProductSearch = "";
        category.setPreferredSize(new Dimension(180, 40));
        JButton reset = Theme.secondary("Reset filter");
        JButton reloadCatalog = Theme.secondary("Muat ulang stok");
        tools.add(search);
        tools.add(category);
        tools.add(reset);
        tools.add(reloadCatalog);
        north.add(heading);
        north.add(Box.createVerticalStrut(12));
        north.add(tools);

        Theme.ViewportPanel grid = new Theme.ViewportPanel(new Theme.WrapLayout(FlowLayout.CENTER, 14, 14));
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(0, 0, 12, 0));
        List<Product> allProducts = new ArrayList<>(context.products.findAll(true, "", "Semua Kategori"));
        JScrollPane productScroll = Theme.scroll(grid);
        productScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        productScroll.getVerticalScrollBar().setUnitIncrement(16);

        Runnable refresh = () -> {
            grid.removeAll();
            String query = search.getText().trim().toLowerCase(Locale.ROOT);
            String selectedCategory = String.valueOf(category.getSelectedItem());
            List<Product> matches = new ArrayList<>();
            for (Product product : allProducts) {
                if (!"Semua Kategori".equals(selectedCategory)
                        && !product.category().equalsIgnoreCase(selectedCategory)) continue;
                String searchable = (product.code() + " " + product.name() + " " + product.category() + " "
                        + (product.description() == null ? "" : product.description())).toLowerCase(Locale.ROOT);
                if (!searchable.contains(query)) continue;
                matches.add(product);
            }

            int viewportWidth = productScroll.getViewport().getWidth();
            if (viewportWidth < 320) viewportWidth = Math.max(320, page.getWidth() - 52);
            int preferredColumns = viewportWidth >= 1440 ? 4 : viewportWidth >= 900 ? 3 : viewportWidth >= 620 ? 2 : 1;
            int cardWidth = Math.max(260, Math.min(360,
                    (viewportWidth - (preferredColumns + 1) * 14) / preferredColumns));

            if (matches.isEmpty()) {
                JPanel empty = emptyCard("Produk tidak ditemukan. Coba ubah kata kunci atau kategori.");
                empty.setPreferredSize(new Dimension(Math.min(560, Math.max(300, viewportWidth - 40)), 100));
                grid.add(empty);
                resultCount.setText("0 produk ditemukan");
            } else {
                for (Product product : matches) {
                    JPanel card = productCard(product);
                    card.setPreferredSize(new Dimension(cardWidth, 270));
                    card.setMinimumSize(new Dimension(cardWidth, 270));
                    grid.add(card);
                }
                resultCount.setText(matches.size() + " produk ditemukan");
            }
            grid.revalidate();
            grid.repaint();
        };

        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh.run(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh.run(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh.run(); }
        });
        category.addActionListener(e -> refresh.run());
        reset.addActionListener(e -> {
            search.setText("");
            category.setSelectedIndex(0);
            refresh.run();
        });
        reloadCatalog.addActionListener(e -> {
            try {
                allProducts.clear();
                allProducts.addAll(context.products.findAll(true, "", "Semua Kategori"));
                refresh.run();
            } catch (Exception ex) {
                showError(ex);
            }
        });
        productScroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                refresh.run();
            }
        });

        page.add(north, BorderLayout.NORTH);
        page.add(productScroll, BorderLayout.CENTER);
        refresh.run();
        return page;
    }

    private JPanel productCard(Product product) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 5));
        card.setBorder(new EmptyBorder(12, 14, 12, 14));
        JComponent visual = productVisual(product);
        visual.setPreferredSize(new Dimension(230, 96));
        visual.setMinimumSize(new Dimension(120, 90));
        card.add(visual, BorderLayout.NORTH);
        JPanel detail = new JPanel();
        detail.setOpaque(false);
        detail.setLayout(new BoxLayout(detail, BoxLayout.Y_AXIS));
        JLabel category = Theme.muted(product.category());
        category.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        JLabel name = new JLabel("<html><div style='width:190px'>" + escapeHtml(product.name()) + "</div></html>");
        name.setFont(new Font("Segoe UI", Font.BOLD, 13));
        name.setForeground(Theme.TEXT);
        JLabel price = new JLabel(FormatUtil.rupiah(product.price()));
        price.setFont(new Font("Segoe UI", Font.BOLD, 16));
        price.setForeground(Theme.BLUE);
        String stockLabelText = product.stock() <= 0
                ? "Stok habis"
                : product.stock() <= 5
                ? "Stok terbatas: " + product.stock() + " unit"
                : "Stok tersedia: " + product.stock() + " unit";
        JLabel stock = Theme.muted(stockLabelText);
        stock.setFont(new Font("Segoe UI", product.stock() <= 5 ? Font.BOLD : Font.PLAIN, 10));
        if (product.stock() <= 0) stock.setForeground(Theme.RED);
        else if (product.stock() <= 5) stock.setForeground(Theme.AMBER);
        detail.add(category);
        detail.add(Box.createVerticalStrut(5));
        detail.add(name);
        detail.add(Box.createVerticalStrut(7));
        detail.add(price);
        detail.add(Box.createVerticalStrut(4));
        detail.add(stock);

        JButton add = Theme.primary(product.stock() > 0 ? "+ Keranjang" : "Stok habis");
        add.setEnabled(product.stock() > 0);
        add.setFont(new Font("Segoe UI", Font.BOLD, 11));
        add.addActionListener(e -> {
            try {
                context.commerce.addToCart(user, product.id(), 1);
                updateCartButton(true);
            } catch (Exception ex) {
                showError(ex);
            }
        });
        JButton detailBtn = Theme.secondary("Detail");
        detailBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        detailBtn.addActionListener(e -> showProductDetail(product));
        JPanel bottom = new JPanel(new GridLayout(1, 2, 7, 0));
        bottom.setOpaque(false);
        bottom.add(detailBtn);
        bottom.add(add);
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        detail.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.setPreferredSize(new Dimension(0, 40));
        bottom.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        detail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));
        center.add(detail);
        center.add(Box.createVerticalStrut(5));
        center.add(bottom);
        card.add(center, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(0, 270));
        card.setMinimumSize(new Dimension(0, 270));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));
        return card;
    }

    private JComponent productVisual(Product product) {
        Theme.ProductArt art = new Theme.ProductArt(product);
        art.setPreferredSize(new Dimension(230, 132));
        art.setMinimumSize(new Dimension(150, 120));
        return art;
    }

    private void showProductDetail(Product product) {
        JPanel content = new JPanel(new BorderLayout(16, 12));
        content.setPreferredSize(new Dimension(620, 330));
        content.add(productVisual(product), BorderLayout.WEST);
        JPanel text = new JPanel(new BorderLayout(0, 10));
        text.setOpaque(false);
        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        JLabel title = Theme.heading(product.name());
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel code = Theme.muted("Kode: " + product.code());
        JLabel category = Theme.muted("Kategori: " + product.category());
        JLabel price = new JLabel(FormatUtil.rupiah(product.price()));
        price.setForeground(Theme.BLUE);
        price.setFont(new Font("Segoe UI", Font.BOLD, 17));
        JLabel stock = Theme.muted("Stok tersedia: " + product.stock() + " unit");
        JLabel status = Theme.muted(product.active() ? "Status: Aktif" : "Status: Nonaktif");
        details.add(title);
        details.add(Box.createVerticalStrut(9));
        details.add(code);
        details.add(Box.createVerticalStrut(3));
        details.add(category);
        details.add(Box.createVerticalStrut(10));
        details.add(price);
        details.add(Box.createVerticalStrut(4));
        details.add(stock);
        details.add(Box.createVerticalStrut(3));
        details.add(status);
        JTextArea description = new JTextArea(product.description() == null || product.description().isBlank()
                ? "Belum ada deskripsi produk." : product.description());
        description.setEditable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFont(Theme.FONT);
        description.setForeground(Theme.TEXT);
        description.setBackground(new Color(247, 249, 252));
        description.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane descriptionScroll = new JScrollPane(description);
        descriptionScroll.setBorder(new LineBorder(Theme.BORDER));
        text.add(details, BorderLayout.NORTH);
        text.add(descriptionScroll, BorderLayout.CENTER);
        content.add(text, BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this, content, "Detail Produk", JOptionPane.PLAIN_MESSAGE);
    }

    private JPanel servicePage() throws Exception {
        JPanel page = Theme.page();
        if (user.isAdmin()) {
            JPanel north = new JPanel();
            north.setOpaque(false);
            north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
            north.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel intro = new JPanel(new BorderLayout(12, 0));
            intro.setOpaque(false);
            intro.setAlignmentX(Component.LEFT_ALIGNMENT);
            JPanel introCopy = new JPanel();
            introCopy.setOpaque(false);
            introCopy.setLayout(new BoxLayout(introCopy, BoxLayout.Y_AXIS));
            JLabel heading = Theme.heading("Kelola Layanan Bengkel");
            heading.setFont(new Font("Segoe UI", Font.BOLD, 19));
            JLabel subtitle = Theme.muted("Atur informasi, tarif, dan ketersediaan layanan untuk pelanggan.");
            subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            introCopy.add(heading);
            introCopy.add(Box.createVerticalStrut(5));
            introCopy.add(subtitle);
            intro.add(introCopy, BorderLayout.CENTER);
            north.add(intro);
            north.add(Box.createVerticalStrut(14));

            JPanel summary = new JPanel(new GridLayout(1, 3, 12, 0));
            summary.setOpaque(false);
            summary.setAlignmentX(Component.LEFT_ALIGNMENT);
            summary.setPreferredSize(new Dimension(0, 118));
            summary.setMinimumSize(new Dimension(0, 118));
            summary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
            JPanel toolbar = new JPanel(new Theme.WrapLayout(FlowLayout.LEFT, 7, 5));
            toolbar.setOpaque(false);
            toolbar.setAlignmentX(Component.LEFT_ALIGNMENT);
            toolbar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
            JButton add = Theme.primary("+ Tambah layanan");
            add.setPreferredSize(new Dimension(185, 40));
            add.setMinimumSize(new Dimension(185, 40));
            JTextField search = Theme.textField(18);
            search.setPreferredSize(new Dimension(200, 40));
            search.setToolTipText("Cari berdasarkan nama atau deskripsi layanan");
            JComboBox<String> statusFilter = new JComboBox<>(new String[]{"Semua status", "Aktif", "Nonaktif"});
            statusFilter.setFont(Theme.FONT);
            statusFilter.setPreferredSize(new Dimension(130, 40));
            JButton refreshButton = Theme.secondary("Muat ulang");
            JButton edit = Theme.secondary("Edit estimasi");
            edit.setPreferredSize(new Dimension(155, 40));
            edit.setToolTipText("Pilih layanan pada tabel untuk mengubah nama, deskripsi, dan estimasi harga Booking Servis.");
            JButton detail = Theme.secondary("Detail");
            JButton toggle = Theme.secondary("Ubah status");
            JButton installationFeeButton = Theme.secondary("Tarif pasang sparepart");
            installationFeeButton.setPreferredSize(new Dimension(205, 40));
            installationFeeButton.setToolTipText("Hanya mengatur biaya tambahan saat checkout sparepart + pemasangan. Tidak mengubah harga Balancing, Spooring, atau Tune Up.");
            toolbar.add(search);
            toolbar.add(statusFilter);
            toolbar.add(refreshButton);
            toolbar.add(add);
            toolbar.add(installationFeeButton);
            toolbar.add(edit);
            toolbar.add(detail);
            toolbar.add(toggle);
            JLabel priceHelp = Theme.muted("PENTING: Untuk harga Balancing, Spooring, Tune Up, dan layanan lain, pilih baris layanan lalu klik Edit estimasi. Tarif pasang sparepart diatur per produk dan per unit.");
            priceHelp.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            priceHelp.setForeground(Theme.NAVY);
            priceHelp.setAlignmentX(Component.LEFT_ALIGNMENT);
            priceHelp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

            DefaultTableModel model = tableModel("ID", "Nama layanan", "Deskripsi", "Estimasi biaya", "Status");
            JTable table = Theme.table(model);
            table.setAutoCreateRowSorter(true);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            table.setRowHeight(62);
            int[] serviceWidths = {58, 220, 500, 210, 125};
            for (int i = 0; i < serviceWidths.length; i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(serviceWidths[i]);
                table.getColumnModel().getColumn(i).setMinWidth(serviceWidths[i]);
            }
            table.getColumnModel().getColumn(0).setMaxWidth(64);
            table.getColumnModel().getColumn(2).setCellRenderer(new WrappedTextRenderer());
            table.getColumnModel().getColumn(4).setCellRenderer(new ServiceStatusRenderer());

            List<ServiceItem> allServices = new ArrayList<>();
            table.getSelectionModel().addListSelectionListener(event -> {
                if (event.getValueIsAdjusting()) return;
                int selected = table.getSelectedRow();
                if (selected < 0) {
                    toggle.setText("Ubah status");
                    toggle.setForeground(Theme.NAVY);
                    return;
                }
                int modelRow = table.convertRowIndexToModel(selected);
                long selectedId = Long.parseLong(String.valueOf(model.getValueAt(modelRow, 0)));
                ServiceItem selectedService = allServices.stream().filter(item -> item.id() == selectedId).findFirst().orElse(null);
                if (selectedService != null && selectedService.active()) {
                    toggle.setText("Nonaktifkan");
                    toggle.setForeground(Theme.RED);
                } else {
                    toggle.setText("Aktifkan");
                    toggle.setForeground(Theme.GREEN);
                }
            });
            Runnable updateSummary = () -> {
                long active = allServices.stream().filter(ServiceItem::active).count();
                long inactive = allServices.size() - active;
                summary.removeAll();
                summary.add(statCard("Total layanan", String.valueOf(allServices.size()), "Seluruh data layanan"));
                summary.add(statCard("Layanan aktif", String.valueOf(active), "Tampil pada katalog pelanggan"));
                summary.add(statCard("Layanan nonaktif", String.valueOf(inactive), "Tidak tampil pada katalog"));
                summary.revalidate();
                summary.repaint();
            };
            Runnable refresh = () -> {
                try {
                    allServices.clear();
                    allServices.addAll(context.services.findAll(false));
                    updateSummary.run();
                    applyServiceFilter(allServices, model, search.getText(), String.valueOf(statusFilter.getSelectedItem()));
                    resizeServiceRows(table);
                } catch (Exception ex) {
                    showError(ex);
                }
            };
            Runnable filter = () -> {
                applyServiceFilter(allServices, model, search.getText(), String.valueOf(statusFilter.getSelectedItem()));
                resizeServiceRows(table);
            };
            add.addActionListener(e -> editService(null, refresh));
            installationFeeButton.addActionListener(e -> {try{var products=context.products.findAll(false,"","Semua Kategori");String[] names=products.stream().map(p->p.code()+" - "+p.name()).toArray(String[]::new);String choice=(String)JOptionPane.showInputDialog(this,"Pilih produk","Tarif per unit",JOptionPane.PLAIN_MESSAGE,null,names,null);if(choice==null)return;var product=products.get(java.util.Arrays.asList(names).indexOf(choice));String input=JOptionPane.showInputDialog(this,"Tarif per unit (Rp)",context.settings.productFee(product.id(),product.name()));if(input==null)return;var rate=new BigDecimal(input);if(rate.signum()<0)throw new IllegalArgumentException("Tarif negatif");context.settings.put("install_"+product.id(),rate.toPlainString());}catch(Exception ex){showError(ex);}});
            edit.addActionListener(e -> {
                ServiceItem selected = selectedService(table);
                if (selected != null) editService(selected, refresh);
            });
            detail.addActionListener(e -> {
                ServiceItem selected = selectedService(table);
                if (selected != null) showServiceDetail(selected);
            });
            toggle.addActionListener(e -> {
                ServiceItem selected = selectedService(table);
                if (selected == null) return;
                String action = selected.active() ? "menonaktifkan" : "mengaktifkan";
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Apakah Anda yakin ingin " + action + " layanan '" + selected.name() + "'?",
                        "Konfirmasi status layanan", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        context.services.setActive(selected.id(), !selected.active());
                        refresh.run();
                    } catch (Exception ex) {
                        showError(ex);
                    }
                }
            });
            refreshButton.addActionListener(e -> refresh.run());
            search.getDocument().addDocumentListener(new DocumentListener() {
                @Override public void insertUpdate(DocumentEvent e) { filter.run(); }
                @Override public void removeUpdate(DocumentEvent e) { filter.run(); }
                @Override public void changedUpdate(DocumentEvent e) { filter.run(); }
            });
            statusFilter.addActionListener(e -> filter.run());

            north.add(summary);
            north.add(Box.createVerticalStrut(14));
            north.add(toolbar);
            north.add(Box.createVerticalStrut(5));
            north.add(priceHelp);
            page.add(north, BorderLayout.NORTH);

            JPanel tableCard = Theme.card();
            tableCard.setLayout(new BorderLayout(0, 10));
            JPanel tableHeader = new JPanel(new BorderLayout());
            tableHeader.setOpaque(false);
            JLabel tableTitle = Theme.heading("Daftar layanan");
            tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
            JLabel tableHint = Theme.muted("Pilih satu baris untuk melihat detail atau mengubah data layanan.");
            tableHint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            JPanel tableLabels = new JPanel();
            tableLabels.setOpaque(false);
            tableLabels.setLayout(new BoxLayout(tableLabels, BoxLayout.Y_AXIS));
            tableLabels.add(tableTitle);
            tableLabels.add(Box.createVerticalStrut(4));
            tableLabels.add(tableHint);
            tableHeader.add(tableLabels, BorderLayout.WEST);
            tableCard.add(tableHeader, BorderLayout.NORTH);
            tableCard.add(Theme.scroll(table), BorderLayout.CENTER);
            page.add(tableCard, BorderLayout.CENTER);
            refresh.run();
        } else {
            List<ServiceItem> services = context.services.findAll(true);
            JPanel customerHeader = new JPanel(new BorderLayout(10, 0));
            customerHeader.setOpaque(false);
            customerHeader.add(Theme.heading("Layanan Bengkel"), BorderLayout.WEST);
            customerHeader.add(Theme.muted("Pilih layanan yang sesuai dengan kebutuhan kendaraan Anda."), BorderLayout.SOUTH);
            JPanel grid = new JPanel(new GridLayout(0, 2, 14, 14));
            grid.setOpaque(false);
            for (ServiceItem service : services) grid.add(serviceCard(service));
            if (services.isEmpty()) grid.add(emptyCard("Belum ada layanan aktif."));
            page.add(customerHeader, BorderLayout.NORTH);
            page.add(Theme.scroll(grid), BorderLayout.CENTER);
        }
        return page;
    }

    private void applyServiceFilter(List<ServiceItem> services, DefaultTableModel model, String keyword, String status) {
        model.setRowCount(0);
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        for (ServiceItem service : services) {
            if ("Aktif".equals(status) && !service.active()) continue;
            if ("Nonaktif".equals(status) && service.active()) continue;
            String searchable = (service.name() + " " + (service.description() == null ? "" : service.description())).toLowerCase(Locale.ROOT);
            if (!searchable.contains(query)) continue;
            model.addRow(new Object[]{service.id(), service.name(),
                    service.description() == null || service.description().isBlank() ? "Belum ada deskripsi." : service.description(),
                    service.price() == null ? "Estimasi belum ditetapkan" : "Estimasi " + FormatUtil.rupiah(service.price()),
                    service.active() ? "Aktif" : "Nonaktif"});
        }
    }

    private void resizeServiceRows(JTable table) {
        if (table == null || table.getColumnCount() < 3) return;
        for (int row = 0; row < table.getRowCount(); row++) {
            int height = 62;
            for (int column = 0; column < table.getColumnCount(); column++) {
                TableCellRenderer renderer = table.getCellRenderer(row, column);
                Component cell = table.prepareRenderer(renderer, row, column);
                height = Math.max(height, cell.getPreferredSize().height + 4);
            }
            table.setRowHeight(row, Math.min(height, 180));
        }
    }

    private ServiceItem selectedService(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            notice("Pilih layanan terlebih dahulu.");
            return null;
        }
        try {
            int modelRow = table.convertRowIndexToModel(selectedRow);
            long id = Long.parseLong(String.valueOf(table.getModel().getValueAt(modelRow, 0)));
            return context.services.findAll(false).stream().filter(service -> service.id() == id).findFirst().orElse(null);
        } catch (Exception ex) {
            showError(ex);
            return null;
        }
    }

    private void editService(ServiceItem existing, Runnable refresh) {
        ServiceDialog dialog = new ServiceDialog(this, existing);
        dialog.setVisible(true);
        if (dialog.getResult() != null) {
            try {
                ServiceItem saved = context.services.save(dialog.getResult());
                refresh.run();
                String savedPrice = saved.price() == null
                        ? "Estimasi belum ditetapkan. Pelanggan akan diminta mengonfirmasi biaya ke bengkel."
                        : "Estimasi layanan " + saved.name() + " berhasil disimpan: " + FormatUtil.rupiah(saved.price());
                JOptionPane.showMessageDialog(this,
                        savedPrice + "\n\nHarga ini terpisah dari tarif pasang sparepart dan akan digunakan untuk booking baru.",
                        "Data layanan tersimpan", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    private void editInstallationFee() {
        try {
            BigDecimal current = context.settings.getInstallationFee();
            long initial = current == null ? 0L : current.longValue();
            JSpinner amountSpinner = Theme.rupiahSpinner(initial, 1_000L);
            JPanel content = new JPanel();
            content.setOpaque(false);
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
            JLabel description = Theme.muted("Atur biaya tambahan saat pelanggan membeli sparepart sekaligus meminta pemasangan di bengkel.");
            description.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            JLabel instruction = Theme.muted("Ketik nominal rupiah secara langsung. Contoh: 150000. Nilai 0 berarti gratis.");
            JLabel distinction = Theme.muted("Tarif ini BUKAN harga jasa Balancing, Spooring, Tune Up, atau Booking Servis. Atur harga jasa melalui tombol Edit estimasi.");
            distinction.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            distinction.setForeground(Theme.NAVY);
            instruction.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            JPanel valueRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            valueRow.setOpaque(false);
            valueRow.add(new JLabel("Rp"));
            valueRow.add(amountSpinner);
            content.add(description);
            content.add(Box.createVerticalStrut(10));
            content.add(valueRow);
            content.add(Box.createVerticalStrut(7));
            content.add(instruction);
            content.add(Box.createVerticalStrut(8));
            content.add(distinction);
            int result = JOptionPane.showConfirmDialog(this, content, "Tarif pasang sparepart",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            amountSpinner.commitEdit();
            BigDecimal amount = BigDecimal.valueOf(((Number) amountSpinner.getValue()).longValue());
            context.settings.saveInstallationFee(amount);
            BigDecimal savedAmount = context.settings.getInstallationFee();
            if (savedAmount == null || savedAmount.compareTo(amount) != 0) {
                throw new IllegalStateException("Tarif pasang sparepart belum berhasil diverifikasi dari database.");
            }
            JOptionPane.showMessageDialog(this,
                    "Tarif pasang sparepart berhasil disimpan: " + FormatUtil.rupiah(savedAmount)
                            + "\n\nCatatan: harga jasa layanan seperti Balancing dan Spooring tidak berubah. Untuk mengatur harga jasa, pilih layanan lalu klik Edit estimasi.",
                    "Tarif pasang sparepart tersimpan", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private JPanel serviceCard(ServiceItem service) {
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel tag = new JLabel("PANDAWA MOTOR  /  SERVICE");
        tag.setFont(new Font("Segoe UI", Font.BOLD, 9));
        tag.setForeground(Theme.CYAN);
        JLabel title = Theme.heading(service.name());
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JTextArea description = new JTextArea(service.description() == null ? "" : service.description());
        description.setEditable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setOpaque(false);
        description.setFont(Theme.FONT);
        description.setForeground(Theme.TEXT);
        description.setRows(4);
        description.setBorder(new EmptyBorder(7, 8, 7, 8));
        JScrollPane descriptionScroll = new JScrollPane(description);
        descriptionScroll.setPreferredSize(new Dimension(330, 112));
        descriptionScroll.setBorder(new LineBorder(Theme.BORDER));
        descriptionScroll.getVerticalScrollBar().setUnitIncrement(12);
        JLabel price = new JLabel(service.price() == null
                ? "Estimasi biaya belum tersedia. Bengkel akan mengonfirmasi."
                : "Estimasi biaya: " + FormatUtil.rupiah(service.price()));
        price.setFont(new Font("Segoe UI", Font.BOLD, 12));
        price.setForeground(Theme.BLUE);
        JButton book = Theme.primary("Booking layanan");
        book.setAlignmentX(Component.LEFT_ALIGNMENT);
        book.addActionListener(e -> {
            try {
                new BookingDialog(this, context, user, context.services.findAll(true), service.id()).setVisible(true);
            } catch (Exception ex) {
                showError(ex);
            }
        });
        card.add(tag);
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(Box.createVerticalStrut(9));
        card.add(descriptionScroll);
        card.add(Box.createVerticalStrut(9));
        card.add(price);
        card.add(Box.createVerticalStrut(15));
        card.add(book);
        return card;
    }

    private void showServiceDetail(ServiceItem service) {
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.WHITE);
        content.setBorder(new EmptyBorder(8, 8, 8, 8));
        content.setPreferredSize(new Dimension(560, 330));
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel name = Theme.heading(service.name());
        name.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JLabel status = new JLabel(service.active() ? "  AKTIF  " : "  NONAKTIF  ");
        status.setOpaque(true);
        status.setForeground(service.active() ? new Color(24, 119, 84) : new Color(151, 67, 67));
        status.setBackground(service.active() ? new Color(225, 245, 236) : new Color(250, 232, 232));
        status.setFont(new Font("Segoe UI", Font.BOLD, 10));
        status.setBorder(new EmptyBorder(6, 8, 6, 8));
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(name);
        top.add(Box.createVerticalStrut(9));
        top.add(status);
        JLabel price = new JLabel(service.price() == null
                ? "Estimasi biaya belum ditetapkan. Konfirmasi dengan bengkel."
                : "Estimasi biaya: " + FormatUtil.rupiah(service.price()));
        price.setFont(new Font("Segoe UI", Font.BOLD, 15));
        price.setForeground(Theme.BLUE);
        JTextArea description = new JTextArea(service.description() == null || service.description().isBlank() ? "Belum ada deskripsi layanan." : service.description());
        description.setEditable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFont(Theme.FONT);
        description.setForeground(Theme.TEXT);
        description.setBackground(new Color(247, 249, 252));
        description.setBorder(new EmptyBorder(12, 12, 12, 12));
        JScrollPane descriptionScroll = new JScrollPane(description);
        descriptionScroll.setBorder(new LineBorder(Theme.BORDER));
        content.add(top, BorderLayout.NORTH);
        content.add(descriptionScroll, BorderLayout.CENTER);
        content.add(price, BorderLayout.SOUTH);
        JOptionPane.showMessageDialog(this, content, "Detail Layanan", JOptionPane.PLAIN_MESSAGE);
    }

    private static class WrappedTextRenderer extends JTextArea implements TableCellRenderer {
        WrappedTextRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setFont(Theme.FONT);
            setBorder(new EmptyBorder(8, 10, 8, 10));
        }
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                  boolean focused, int row, int column) {
            setText(value == null ? "" : value.toString());
            setForeground(selected ? table.getSelectionForeground() : Theme.TEXT);
            setBackground(selected ? table.getSelectionBackground() : (row % 2 == 0 ? Theme.WHITE : new Color(250, 251, 253)));
            int width = table.getColumnModel().getColumn(column).getWidth();
            setSize(new Dimension(Math.max(40, width - 2), Short.MAX_VALUE));
            return this;
        }
    }

    private static class ServiceStatusRenderer extends JLabel implements TableCellRenderer {
        ServiceStatusRenderer() {
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setBorder(new EmptyBorder(6, 8, 6, 8));
        }
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                  boolean focused, int row, int column) {
            String status = value == null ? "" : value.toString();
            setText(status.equals("DIKONFIRMASI")?"DIKONFIRMASI":status.toUpperCase(Locale.ROOT));
            if ("Aktif".equalsIgnoreCase(status)) {
                setForeground(Color.WHITE);
                setBackground(new Color(21,128,61));
            } else {
                setForeground(Color.WHITE);
                setBackground(new Color(220,38,38));
            }
            return this;
        }
    }

    private static class OrderStatusRenderer extends JLabel implements TableCellRenderer {
        OrderStatusRenderer() {
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setBorder(new EmptyBorder(6, 4, 6, 4));
        }
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                  boolean focused, int row, int column) {
            String status = value == null ? "" : value.toString();
            setText(status.equals("DIKONFIRMASI")?"DIKONFIRMASI":status.toUpperCase(Locale.ROOT));
            if (status.equalsIgnoreCase("SELESAI") || status.equalsIgnoreCase("LUNAS")) {
                setForeground(Color.WHITE);
                setBackground(new Color(21,128,61));
            } else if (status.equalsIgnoreCase("DIBATALKAN")) {
                setForeground(Color.WHITE);
                setBackground(new Color(220,38,38));
            } else {
                setForeground(status.startsWith("MENUNGGU")?new Color(66,32,6):Color.WHITE);
                setBackground(status.startsWith("MENUNGGU")?new Color(250,204,21):new Color(37,99,235));
            }
            return this;
        }
    }

    private static class PaymentStatusRenderer extends JLabel implements TableCellRenderer {
        PaymentStatusRenderer() {
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setBorder(new EmptyBorder(6, 4, 6, 4));
        }
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                  boolean focused, int row, int column) {
            String status = value == null ? "" : value.toString().toUpperCase(Locale.ROOT);
            boolean paid = "LUNAS".equals(status);
            boolean verifying = "MENUNGGU VERIFIKASI".equals(status);
            setText(status);
            setForeground(verifying?new Color(66,32,6):Color.WHITE);
            setBackground(paid?new Color(21,128,61):verifying?new Color(250,204,21):status.equals("DITOLAK")?new Color(220,38,38):new Color(100,116,139));
            return this;
        }
    }

    private static class StockStatusRenderer extends JLabel implements TableCellRenderer {
        StockStatusRenderer() {
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setBorder(new EmptyBorder(6, 8, 6, 8));
        }
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                  boolean focused, int row, int column) {
            String status = value == null ? "" : value.toString();
            setText(status.equals("DIKONFIRMASI")?"DIKONFIRMASI":status.toUpperCase(Locale.ROOT));
            if ("Aman".equalsIgnoreCase(status)) {
                setForeground(Color.WHITE);
                setBackground(new Color(21,128,61));
            } else if ("Habis".equalsIgnoreCase(status)) {
                setForeground(Color.WHITE);
                setBackground(new Color(220,38,38));
            } else if ("Rendah".equalsIgnoreCase(status)) {
                setForeground(new Color(145, 99, 25));
                setBackground(new Color(252, 243, 220));
            } else {
                setForeground(Theme.MUTED);
                setBackground(new Color(241, 244, 247));
            }
            return this;
        }
    }

    private static class ServiceCellRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                  boolean focused, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            if (!selected) {
                component.setBackground(row % 2 == 0 ? Theme.WHITE : new Color(250, 251, 253));
                component.setForeground(Theme.TEXT);
            }
            setBorder(new EmptyBorder(7, 10, 7, 10));
            return component;
        }
    }

    private JPanel cartPage() throws Exception {
        JPanel page = Theme.page();
        List<CartItem> items = context.commerce.cart(user);
        DefaultTableModel model = tableModel("ID Produk", "Kode", "Nama Produk", "Harga", "Stok Tersedia", "Jumlah", "Subtotal");
        JTable table = Theme.table(model);
        table.setAutoCreateRowSorter(true);
        BigDecimal total = BigDecimal.ZERO;
        boolean hasStockIssue = false;
        for (CartItem item : items) {
            int availableStock = item.product().stock();
            boolean issue = !item.product().active() || availableStock <= 0 || item.quantity() > availableStock;
            if (issue) hasStockIssue = true;
            String stockText = !item.product().active() ? "Nonaktif"
                    : availableStock <= 0 ? "Habis (0)"
                    : availableStock + " unit";
            model.addRow(new Object[]{item.product().id(), item.product().code(), item.product().name(),
                    FormatUtil.rupiah(item.product().price()), stockText, item.quantity(), FormatUtil.rupiah(item.subtotal())});
            total = total.add(item.subtotal());
        }
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(Theme.heading("Keranjang Belanja"), BorderLayout.WEST);
        heading.add(Theme.muted(items.size() + " jenis produk"), BorderLayout.EAST);

        JPanel topCard = new JPanel();
        topCard.setOpaque(false);
        topCard.setLayout(new BoxLayout(topCard, BoxLayout.Y_AXIS));
        topCard.add(heading);
        if (hasStockIssue) {
            JLabel warn = new JLabel("Perhatian: Ada produk yang stoknya habis atau jumlah di keranjang melebihi stok tersedia. Sesuaikan jumlah atau hapus item sebelum checkout.");
            warn.setOpaque(true);
            warn.setBackground(new Color(254, 242, 242));
            warn.setForeground(Theme.RED);
            warn.setFont(new Font("Segoe UI", Font.BOLD, 11));
            warn.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(254, 202, 202), 1, true),
                    new EmptyBorder(8, 10, 8, 10)));
            warn.setAlignmentX(Component.LEFT_ALIGNMENT);
            topCard.add(Box.createVerticalStrut(8));
            topCard.add(warn);
        }

        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.add(topCard, BorderLayout.NORTH);
        if (items.isEmpty()) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            JPanel copy = new JPanel();
            copy.setOpaque(false);
            copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
            JLabel icon = new JLabel(new Theme.CartIcon(48));
            icon.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel title = Theme.heading("Keranjang masih kosong");
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel note = Theme.muted("Pilih sparepart yang Anda butuhkan untuk mulai berbelanja.");
            note.setAlignmentX(Component.CENTER_ALIGNMENT);
            JButton browse = Theme.primary("Jelajahi Sparepart");
            browse.setAlignmentX(Component.CENTER_ALIGNMENT);
            browse.addActionListener(e -> showPage("Belanja Sparepart"));
            copy.add(icon); copy.add(Box.createVerticalStrut(8)); copy.add(title);
            copy.add(Box.createVerticalStrut(5)); copy.add(note); copy.add(Box.createVerticalStrut(14)); copy.add(browse);
            empty.add(copy);
            tableCard.add(empty, BorderLayout.CENTER);
        } else {
            tableCard.add(Theme.scroll(table), BorderLayout.CENTER);
        }

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        JLabel totalLabel = new JLabel("TOTAL BELANJA  " + FormatUtil.rupiah(total));
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 19));
        totalLabel.setForeground(Theme.NAVY);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton qty = Theme.secondary("Ubah jumlah");
        JButton remove = Theme.danger("Hapus item");
        JButton checkout = Theme.primary("Lanjut Checkout  →");
        qty.setEnabled(!items.isEmpty());
        remove.setEnabled(!items.isEmpty());
        checkout.setEnabled(!items.isEmpty() && !hasStockIssue);
        qty.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { notice("Pilih item terlebih dahulu."); return; }
            try {
                int modelRow = table.convertRowIndexToModel(row);
                long id = Long.parseLong(String.valueOf(model.getValueAt(modelRow, 0)));
                int current = Integer.parseInt(String.valueOf(model.getValueAt(modelRow, 5)));
                String value = JOptionPane.showInputDialog(this, "Jumlah baru:", current);
                if (value != null) { context.commerce.updateCart(user, id, Integer.parseInt(value)); showPage("Keranjang"); }
            } catch (Exception ex) { showError(ex); }
        });
        remove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { notice("Pilih item yang ingin dihapus."); return; }
            try {
                int modelRow = table.convertRowIndexToModel(row);
                context.commerce.removeFromCart(user, Long.parseLong(String.valueOf(model.getValueAt(modelRow, 0))));
                showPage("Keranjang");
            } catch (Exception ex) { showError(ex); }
        });
        checkout.addActionListener(e -> openCheckoutDialog());
        buttons.add(qty); buttons.add(remove); buttons.add(checkout);
        actions.add(totalLabel, BorderLayout.WEST);
        actions.add(buttons, BorderLayout.EAST);
        page.add(tableCard, BorderLayout.CENTER);
        page.add(actions, BorderLayout.SOUTH);
        return page;
    }

    /** Compact shopping-cart popup with item preview and direct checkout action. */
    private void showMiniCart() {
        if (cartButton == null) return;
        try {
            List<CartItem> items = context.commerce.cart(user);
            JPopupMenu popup = new JPopupMenu();
            popup.setBorder(new LineBorder(Theme.BORDER, 1, true));
            JPanel panel = new JPanel(new BorderLayout(0, 10));
            panel.setBackground(Color.WHITE);
            panel.setBorder(new EmptyBorder(14, 15, 13, 15));
            panel.setPreferredSize(new Dimension(360, Math.min(440, 150 + Math.max(1, items.size()) * 48)));
            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            JLabel title = Theme.heading("Keranjang Anda");
            title.setFont(new Font("Segoe UI", Font.BOLD, 16));
            top.add(title, BorderLayout.WEST);
            top.add(Theme.muted(items.size() + " item"), BorderLayout.EAST);
            panel.add(top, BorderLayout.NORTH);

            JPanel rows = new JPanel();
            rows.setOpaque(false);
            rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
            BigDecimal total = BigDecimal.ZERO;
            for (CartItem item : items) {
                JPanel row = new JPanel(new BorderLayout(8, 0));
                row.setOpaque(false);
                row.setBorder(new EmptyBorder(7, 0, 7, 0));
                JLabel name = new JLabel("<html><b>" + item.product().name() + "</b><br><span style='color:#687A8D'>" + item.quantity() + " × " + FormatUtil.rupiah(item.product().price()) + "</span></html>");
                name.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                JLabel subtotal = new JLabel(FormatUtil.rupiah(item.subtotal()));
                subtotal.setFont(new Font("Segoe UI", Font.BOLD, 11));
                subtotal.setForeground(Theme.NAVY);
                row.add(name, BorderLayout.CENTER);
                row.add(subtotal, BorderLayout.EAST);
                rows.add(row);
                rows.add(new JSeparator());
                total = total.add(item.subtotal());
            }
            if (items.isEmpty()) {
                JLabel empty = Theme.muted("Belum ada produk di keranjang.");
                empty.setBorder(new EmptyBorder(24, 0, 24, 0));
                rows.add(empty);
            }
            panel.add(new JScrollPane(rows), BorderLayout.CENTER);

            JPanel bottom = new JPanel(new BorderLayout(0, 9));
            bottom.setOpaque(false);
            JPanel totalRow = new JPanel(new BorderLayout());
            totalRow.setOpaque(false);
            totalRow.add(new JLabel("Subtotal"), BorderLayout.WEST);
            JLabel amount = new JLabel(FormatUtil.rupiah(total));
            amount.setFont(new Font("Segoe UI", Font.BOLD, 15));
            amount.setForeground(Theme.BLUE);
            totalRow.add(amount, BorderLayout.EAST);
            JPanel buttons = new JPanel(new GridLayout(1, 2, 8, 0));
            buttons.setOpaque(false);
            JButton view = Theme.secondary("Lihat Keranjang");
            JButton checkout = Theme.primary("Checkout  →");
            view.addActionListener(e -> { popup.setVisible(false); showPage("Keranjang"); });
            checkout.setEnabled(!items.isEmpty());
            checkout.addActionListener(e -> { popup.setVisible(false); openCheckoutDialog(); });
            buttons.add(view);
            buttons.add(checkout);
            bottom.add(totalRow, BorderLayout.NORTH);
            bottom.add(buttons, BorderLayout.SOUTH);
            panel.add(bottom, BorderLayout.SOUTH);
            popup.add(panel);
            popup.show(cartButton, cartButton.getWidth() - panel.getPreferredSize().width, cartButton.getHeight());
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void updateCartButton(boolean animate) {
        if (cartButton == null) return;
        try {
            int count = context.commerce.cartCount(user);
            cartButton.setIcon(new Theme.CartIcon(22));
            cartButton.setText("Keranjang (" + count + ")");
            cartButton.setToolTipText(count == 0 ? "Keranjang belanja kosong" : count + " item di keranjang. Klik untuk melihat dan checkout.");
            if (animate) {
                // One restrained highlight instead of a repeated flashing effect.
                cartButton.setBackground(new Color(226, 242, 253));
                Timer pulse = new Timer(220, e -> {
                    cartButton.setBackground(Color.WHITE);
                    ((Timer) e.getSource()).stop();
                });
                pulse.setRepeats(false);
                pulse.start();
            }
        } catch (Exception ex) {
            cartButton.setIcon(new Theme.CartIcon(22));
            cartButton.setText("Keranjang");
        }
    }

    private void openCheckoutDialog() {
        final List<CartItem> cartItems;
        final BigDecimal productSubtotal;
        final Map<Long,BigDecimal> rates=new LinkedHashMap<>();
        try {
            cartItems = context.commerce.cart(user);
            if (cartItems.isEmpty()) {
                notice("Keranjang masih kosong.");
                return;
            }
            productSubtotal = cartItems.stream().map(CartItem::subtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            for(CartItem item:cartItems)rates.put(item.product().id(),context.settings.productFee(item.product().id(),item.product().name()));
        } catch (Exception ex) {
            showError(ex);
            return;
        }

        JDialog dialog = new JDialog(this, "Konfirmasi Pesanan", true);
        Theme.fitWindow(dialog, 760, 720, 540, 480, this);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(new EmptyBorder(18, 20, 16, 20));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = Theme.heading("Konfirmasi Pesanan");
        JLabel subtitle = Theme.muted("Periksa nominal belanja, pilih pengambilan, lalu tentukan metode pembayaran.");
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);
        root.add(heading, BorderLayout.NORTH);

        Theme.ViewportPanel options = new Theme.ViewportPanel();
        options.setOpaque(false);
        options.setBorder(new EmptyBorder(0, 2, 8, 2));
        options.setLayout(new BoxLayout(options, BoxLayout.Y_AXIS));

        JPanel summaryCard = Theme.card();
        summaryCard.setLayout(new BoxLayout(summaryCard, BoxLayout.Y_AXIS));
        summaryCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        summaryCard.add(Theme.heading("Ringkasan Belanja"));
        summaryCard.add(Box.createVerticalStrut(10));
        for (CartItem item : cartItems) {
            JPanel itemRow = new JPanel(new BorderLayout(12, 0));
            itemRow.setOpaque(false);
            JLabel itemName = new JLabel("<html><b>" + escapeHtml(item.product().name()) + "</b><br><span style='color:#687A8D'>" +
                    item.quantity() + " × " + FormatUtil.rupiah(item.product().price()) + "</span></html>");
            itemName.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            JLabel itemSubtotal = new JLabel(FormatUtil.rupiah(item.subtotal()));
            itemSubtotal.setFont(new Font("Segoe UI", Font.BOLD, 12));
            itemSubtotal.setForeground(Theme.NAVY);
            itemRow.add(itemName, BorderLayout.CENTER);
            itemRow.add(itemSubtotal, BorderLayout.EAST);
            itemRow.setBorder(new EmptyBorder(4, 0, 4, 0));
            summaryCard.add(itemRow);
        }
        summaryCard.add(new JSeparator());
        JPanel productSubtotalRow = new JPanel(new BorderLayout());
        productSubtotalRow.setOpaque(false);
        productSubtotalRow.setBorder(new EmptyBorder(8, 0, 3, 0));
        productSubtotalRow.add(Theme.muted("Subtotal sparepart"), BorderLayout.WEST);
        JLabel productSubtotalLabel = new JLabel(FormatUtil.rupiah(productSubtotal));
        productSubtotalLabel.setFont(Theme.FONT_BOLD);
        productSubtotalLabel.setForeground(Theme.TEXT);
        productSubtotalRow.add(productSubtotalLabel, BorderLayout.EAST);
        summaryCard.add(productSubtotalRow);

        JPanel installationFeeRow = new JPanel(new BorderLayout());
        installationFeeRow.setOpaque(false);
        installationFeeRow.setBorder(new EmptyBorder(3, 0, 3, 0));
        installationFeeRow.add(Theme.muted("Total biaya pemasangan"), BorderLayout.WEST);
        JLabel installationFeeAmount = new JLabel(FormatUtil.rupiah(BigDecimal.ZERO));
        installationFeeAmount.setFont(Theme.FONT_BOLD);
        installationFeeAmount.setForeground(Theme.TEXT);
        installationFeeRow.add(installationFeeAmount, BorderLayout.EAST);
        JPanel installationDetails = new JPanel();
        installationDetails.setOpaque(false);
        installationDetails.setLayout(new BoxLayout(installationDetails, BoxLayout.Y_AXIS));
        JLabel detailHeading = new JLabel("Rincian jasa pemasangan");
        detailHeading.setFont(Theme.FONT_BOLD);
        detailHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryCard.add(detailHeading);
        summaryCard.add(installationDetails);
        summaryCard.add(installationFeeRow);

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.setBorder(new EmptyBorder(7, 0, 0, 0));
        JLabel totalCaption = new JLabel("TOTAL PEMBAYARAN");
        totalCaption.setFont(new Font("Segoe UI", Font.BOLD, 13));
        totalCaption.setForeground(Theme.NAVY);
        JLabel totalAmount = new JLabel(FormatUtil.rupiah(productSubtotal));
        totalAmount.setFont(new Font("Segoe UI", Font.BOLD, 19));
        totalAmount.setForeground(Theme.BLUE);
        totalRow.add(totalCaption, BorderLayout.WEST);
        totalRow.add(totalAmount, BorderLayout.EAST);
        summaryCard.add(totalRow);

        JPanel fulfillmentCard = Theme.card();
        fulfillmentCard.setLayout(new BoxLayout(fulfillmentCard, BoxLayout.Y_AXIS));
        fulfillmentCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        fulfillmentCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220+cartItems.size()*42));
        fulfillmentCard.add(Theme.heading("Opsi Pengambilan"));
        fulfillmentCard.add(Box.createVerticalStrut(10));
        JRadioButton pickupOnly = new JRadioButton("Ambil sparepart saja");
        JRadioButton pickupInstall = new JRadioButton("Ambil + pemasangan pilihan");
        Map<Long,JSpinner> quantities=new LinkedHashMap<>();
        styleOption(pickupOnly);
        styleOption(pickupInstall);
        ButtonGroup fulfillmentGroup = new ButtonGroup();
        fulfillmentGroup.add(pickupOnly);
        fulfillmentGroup.add(pickupInstall);
        pickupOnly.setSelected(true);
        pickupInstall.setEnabled(true);
        fulfillmentCard.add(pickupOnly);
        fulfillmentCard.add(Box.createVerticalStrut(8));
        fulfillmentCard.add(pickupInstall);
        Map<Long,JCheckBox> installChecks = new LinkedHashMap<>();
        for (CartItem item : cartItems) {
            long id = item.product().id();
            JPanel line = new JPanel(new BorderLayout(8, 4));
            line.setOpaque(false);
            line.setBorder(new EmptyBorder(6, 0, 6, 0));
            JCheckBox check = new JCheckBox("Pasang " + item.product().name(), true);
            check.setOpaque(false);
            check.setEnabled(false);
            installChecks.put(id, check);
            JSpinner qty = new JSpinner(new SpinnerNumberModel(item.quantity(), 0, item.quantity(), 1));
            quantities.put(id, qty);
            qty.setEnabled(false);
            JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            controls.setOpaque(false);
            controls.add(new JLabel(FormatUtil.rupiah(rates.get(id)) + " / unit"));
            controls.add(new JLabel("Jumlah:"));
            controls.add(qty);
            line.add(check, BorderLayout.CENTER);
            line.add(controls, BorderLayout.EAST);
            fulfillmentCard.add(line);
            check.addActionListener(e -> qty.setValue(check.isSelected() ? item.quantity() : 0));
            qty.addChangeListener(e -> check.setSelected((Integer)qty.getValue() > 0));
        }
        java.util.function.Supplier<BigDecimal> selectedFee=()->pickupInstall.isSelected()?cartItems.stream().map(i->rates.get(i.product().id()).multiply(BigDecimal.valueOf((Integer)quantities.get(i.product().id()).getValue()))).reduce(BigDecimal.ZERO,BigDecimal::add):BigDecimal.ZERO;

        JTextArea installNote = new JTextArea("Biaya pemasangan dihitung per unit yang dipilih. Servis tambahan di luar pemasangan sparepart akan dikenakan biaya terpisah setelah disetujui pelanggan.");
        installNote.setEditable(false);
        installNote.setLineWrap(true);
        installNote.setWrapStyleWord(true);
        installNote.setOpaque(false);
        installNote.setFont(Theme.FONT);
        installNote.setForeground(Theme.MUTED);
        installNote.setRows(2);
        installNote.setBorder(new EmptyBorder(6, 24, 0, 0));
        installNote.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        fulfillmentCard.add(installNote);

        Runnable updateCheckoutTotal = () -> {
            BigDecimal fee = selectedFee.get();
            quantities.values().forEach(q->q.setEnabled(pickupInstall.isSelected()));
            installChecks.values().forEach(c->c.setEnabled(pickupInstall.isSelected()));
            installationDetails.removeAll();
            boolean any = false;
            if (pickupInstall.isSelected()) for (CartItem item : cartItems) {
                long id = item.product().id();
                int count = (Integer) quantities.get(id).getValue();
                if (count == 0) continue;
                any = true;
                JPanel row = new JPanel(new BorderLayout(10, 0));
                row.setOpaque(false);
                row.setBorder(new EmptyBorder(4, 0, 4, 0));
                row.add(new JLabel("<html>" + escapeHtml(item.product().name()) + "<br>" + count + " unit × " + FormatUtil.rupiah(rates.get(id)) + "</html>"), BorderLayout.CENTER);
                row.add(new JLabel(FormatUtil.rupiah(rates.get(id).multiply(BigDecimal.valueOf(count)))), BorderLayout.EAST);
                installationDetails.add(row);
            }
            if (!any) installationDetails.add(Theme.muted("Tidak ada pemasangan yang dipilih."));
            installationDetails.revalidate();
            summaryCard.revalidate();
            options.revalidate();
            options.repaint();
            installationFeeAmount.setText(FormatUtil.rupiah(fee));
            totalAmount.setText(FormatUtil.rupiah(productSubtotal.add(fee)));
        };
        quantities.values().forEach(q->q.addChangeListener(e->updateCheckoutTotal.run()));
        pickupOnly.addActionListener(e -> updateCheckoutTotal.run());
        pickupInstall.addActionListener(e -> updateCheckoutTotal.run());

        JPanel paymentCard = Theme.card();
        paymentCard.setLayout(new BoxLayout(paymentCard, BoxLayout.Y_AXIS));
        paymentCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        paymentCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        paymentCard.add(Theme.heading("Metode Pembayaran"));
        paymentCard.add(Box.createVerticalStrut(10));
        JRadioButton transfer = new JRadioButton("Transfer Bank BJB");
        JRadioButton cash = new JRadioButton("Tunai langsung di bengkel");
        styleOption(transfer);
        styleOption(cash);
        ButtonGroup paymentGroup = new ButtonGroup();
        paymentGroup.add(transfer);
        paymentGroup.add(cash);
        transfer.setSelected(true);
        paymentCard.add(transfer);
        paymentCard.add(Box.createVerticalStrut(7));
        paymentCard.add(cash);

        JPanel bankInfo = new JPanel(new BorderLayout(12, 0));
        bankInfo.setBackground(new Color(232, 243, 251));
        bankInfo.setBorder(new EmptyBorder(12, 14, 12, 14));
        JLabel bankIcon = new JLabel();
        java.net.URL bankIconUrl = MainFrame.class.getResource("/images/icon-bank.png");
        if (bankIconUrl != null) {
            bankIcon.setIcon(new ImageIcon(new ImageIcon(bankIconUrl).getImage().getScaledInstance(42, 42, Image.SCALE_SMOOTH)));
        }
        JPanel bankCopy = new JPanel();
        bankCopy.setOpaque(false);
        bankCopy.setLayout(new BoxLayout(bankCopy, BoxLayout.Y_AXIS));
        JLabel bankName = new JLabel("BANK BJB");
        bankName.setFont(new Font("Segoe UI", Font.BOLD, 10));
        bankName.setForeground(Theme.BLUE);
        JLabel accountNumber = new JLabel("0014233911001");
        accountNumber.setFont(new Font("Segoe UI", Font.BOLD, 18));
        accountNumber.setForeground(Theme.NAVY);
        JLabel accountOwner = Theme.muted("Atas nama CV Pandawa Motor");
        accountOwner.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        bankCopy.add(bankName);
        bankCopy.add(Box.createVerticalStrut(3));
        bankCopy.add(accountNumber);
        bankCopy.add(accountOwner);
        JButton copyAccount = Theme.secondary("Salin rekening");
        copyAccount.setPreferredSize(new Dimension(130, 38));
        copyAccount.addActionListener(e -> {
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                        new java.awt.datatransfer.StringSelection("0014233911001"), null);
                JOptionPane.showMessageDialog(dialog, "Nomor rekening berhasil disalin.", "Salin rekening", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Nomor rekening: 0014233911001", "Rekening BJB", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        bankInfo.add(bankIcon, BorderLayout.WEST);
        bankInfo.add(bankCopy, BorderLayout.CENTER);
        bankInfo.add(copyAccount, BorderLayout.EAST);

        JTextArea paymentNote = new JTextArea("Setelah transfer, unggah bukti pembayaran melalui menu Pesanan Saya. Admin akan memeriksa bukti dan mutasi bank sebelum mengubah status menjadi LUNAS.");
        paymentNote.setEditable(false);
        paymentNote.setLineWrap(true);
        paymentNote.setWrapStyleWord(true);
        paymentNote.setOpaque(false);
        paymentNote.setRows(2);
        paymentNote.setColumns(60);
        paymentNote.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        paymentNote.setForeground(Theme.MUTED);
        paymentNote.setBorder(new EmptyBorder(7, 0, 0, 0));
        JPanel transferDetails = new JPanel();
        transferDetails.setOpaque(false);
        transferDetails.setLayout(new BoxLayout(transferDetails, BoxLayout.Y_AXIS));
        transferDetails.add(bankInfo);
        transferDetails.add(paymentNote);
        paymentCard.add(Box.createVerticalStrut(10));
        paymentCard.add(transferDetails);
        transfer.addActionListener(e -> {
            transferDetails.setVisible(true);
            paymentCard.revalidate();
            paymentCard.repaint();
        });
        cash.addActionListener(e -> {
            transferDetails.setVisible(false);
            paymentCard.revalidate();
            paymentCard.repaint();
        });

        JPanel pickupInfo = new JPanel();
        pickupInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        pickupInfo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        pickupInfo.setBackground(new Color(231, 241, 248));
        pickupInfo.setBorder(new EmptyBorder(12, 14, 12, 14));
        pickupInfo.setLayout(new BoxLayout(pickupInfo, BoxLayout.Y_AXIS));
        JLabel pickupTitle = new JLabel("Pengambilan hanya di bengkel Pandawa Motor");
        pickupTitle.setFont(Theme.FONT_BOLD);
        pickupTitle.setForeground(Theme.NAVY);
        JTextArea pickupAddress = new JTextArea("Jl. Raya Kemakmuran No.64, Kel. Marga Jaya, Bekasi Selatan 17141");
        pickupAddress.setEditable(false);
        pickupAddress.setLineWrap(true);
        pickupAddress.setWrapStyleWord(true);
        pickupAddress.setOpaque(false);
        pickupAddress.setFont(Theme.FONT);
        pickupAddress.setForeground(Theme.TEXT);
        pickupAddress.setRows(2);
        pickupInfo.add(pickupTitle);
        pickupInfo.add(Box.createVerticalStrut(4));
        pickupInfo.add(pickupAddress);

        options.add(fulfillmentCard);
        options.add(Box.createVerticalStrut(12));
        options.add(summaryCard);
        updateCheckoutTotal.run();
        options.add(Box.createVerticalStrut(12));
        options.add(paymentCard);
        options.add(Box.createVerticalStrut(12));
        options.add(pickupInfo);
        JScrollPane optionsScroll = Theme.scroll(options);
        optionsScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        optionsScroll.getVerticalScrollBar().setUnitIncrement(18);
        root.add(optionsScroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton cancel = Theme.secondary("Kembali");
        JButton submit = Theme.primary("Buat Pesanan");
        cancel.addActionListener(e -> dialog.dispose());
        submit.addActionListener(e -> {
            for (JSpinner spinner : quantities.values()) {
                try { spinner.commitEdit(); } catch (java.text.ParseException ex) { JOptionPane.showMessageDialog(dialog, "Jumlah pemasangan tidak valid."); return; }
            }
            String method = transfer.isSelected() ? "TRANSFER BANK BJB" : "TUNAI DI BENGKEL";
            boolean installation = pickupInstall.isSelected() && quantities.values().stream().anyMatch(q -> (Integer)q.getValue() > 0);
            BigDecimal fee = selectedFee.get();
            Map<Long,Integer> selectedUnits=new LinkedHashMap<>(); if(installation) quantities.forEach((id,q)->selectedUnits.put(id,(Integer)q.getValue()));
            BigDecimal finalTotal = productSubtotal.add(fee);
            StringBuilder breakdown = new StringBuilder();
            for (CartItem item : cartItems) {
                long id = item.product().id();
                int count = selectedUnits.getOrDefault(id, 0);
                if (count > 0) breakdown.append("\n").append(item.product().name()).append(": ").append(count).append(" × ").append(FormatUtil.rupiah(rates.get(id))).append(" = ").append(FormatUtil.rupiah(rates.get(id).multiply(BigDecimal.valueOf(count))));
            }
            String confirmation = "Ringkasan pembayaran:" +
                    "\nSubtotal sparepart: " + FormatUtil.rupiah(productSubtotal) +
                    breakdown.toString() + "\nTotal biaya pemasangan: " + FormatUtil.rupiah(fee) +
                    "\nTOTAL: " + FormatUtil.rupiah(finalTotal) +
                    "\n\nPengambilan: " + (installation ? "Ambil sekaligus pasang di bengkel" : "Ambil sparepart saja") +
                    "\nPembayaran: " + (transfer.isSelected() ? "Transfer Bank BJB" : "Tunai di bengkel") +
                    (transfer.isSelected() ? "\nRekening: BJB 0014233911001 a.n. CV Pandawa Motor" : "") +
                    "\n\nStok akan dicadangkan setelah pesanan dibuat.";
            int confirm = JOptionPane.showConfirmDialog(dialog, confirmation,
                    "Konfirmasi akhir", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;
            try {
                OrderSummary order = context.orders.checkout(user.customerId(), method, selectedUnits, fee);
                updateCartButton(false);
                String message = "Pesanan berhasil dibuat.\nNomor: " + order.orderCode() +
                        "\nSubtotal sparepart: " + FormatUtil.rupiah(productSubtotal) +
                        "\nBiaya pemasangan: " + FormatUtil.rupiah(order.installationFee()) +
                        "\nTotal: " + FormatUtil.rupiah(order.total()) +
                        "\nMetode pembayaran: " + (transfer.isSelected() ? "Transfer Bank BJB" : "Tunai di bengkel") +
                        "\nStok produk telah otomatis dikurangi sesuai jumlah pesanan." +
                        "\n\nSilakan datang ke bengkel untuk mengambil pesanan.";
                if (transfer.isSelected()) {
                    message += "\n\nTransfer ke BJB 0014233911001\nAtas nama CV Pandawa Motor" +
                            "\nSetelah transfer, buka menu Pesanan Saya lalu unggah foto bukti pembayaran. Status akan menjadi MENUNGGU VERIFIKASI sampai admin memeriksa pembayaran.";
                    int uploadNow = JOptionPane.showConfirmDialog(dialog,
                            message + "\n\nBuka halaman Pesanan Saya untuk mengunggah bukti sekarang?",
                            "Checkout berhasil", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    if (uploadNow == JOptionPane.YES_OPTION) {
                        showPage("Pesanan Saya");
                        SwingUtilities.invokeLater(() -> choosePaymentProof(order.id()));
                    } else {
                        showPage("Pesanan Saya");
                    }
                } else {
                    message += "\nPembayaran tunai dilakukan di kasir bengkel saat pengambilan. Status pembayaran tetap BELUM DIBAYAR sampai admin mengonfirmasi penerimaan uang.";
                    JOptionPane.showMessageDialog(dialog, message, "Checkout berhasil", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    showPage("Pesanan Saya");
                }
            } catch (Exception ex) {
                showError(ex);
            }
        });
        buttons.add(cancel);
        buttons.add(submit);
        root.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        updateCheckoutTotal.run();
        dialog.setVisible(true);
    }

    private void styleOption(JRadioButton option) {
        option.setOpaque(false);
        option.setFont(Theme.FONT_BOLD);
        option.setForeground(Theme.TEXT);
        option.setFocusPainted(false);
        option.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private JPanel ordersPage() throws Exception {
        JPanel page = Theme.page();
        Long customerId = user.isAdmin() ? null : user.customerId();
        List<OrderSummary> allOrders = new ArrayList<>(context.orders.findAll(customerId));
        JPanel north = new JPanel();
        north.setOpaque(false);
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        north.setAlignmentX(Component.LEFT_ALIGNMENT);
        north.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));
        JPanel intro = new JPanel(new BorderLayout());
        intro.setOpaque(false);
        intro.setAlignmentX(Component.LEFT_ALIGNMENT);
        intro.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        intro.add(Theme.heading(user.isAdmin() ? "Manajemen Pesanan" : "Riwayat Pesanan Saya"), BorderLayout.WEST);
        north.add(intro);
        north.add(Box.createVerticalStrut(13));

        JPanel summary = new JPanel(new GridLayout(1, 3, 12, 0));
        summary.setOpaque(false);
        summary.setAlignmentX(Component.LEFT_ALIGNMENT);
        summary.setPreferredSize(new Dimension(0, 118));
        summary.setMinimumSize(new Dimension(0, 118));
        summary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        long waitingCount = allOrders.stream().filter(o -> "MENUNGGU KONFIRMASI".equalsIgnoreCase(o.orderStatus())).count();
        long paidCount = allOrders.stream().filter(o -> "LUNAS".equalsIgnoreCase(o.paymentStatus())).count();
        long proofCount = allOrders.stream().filter(o -> "MENUNGGU VERIFIKASI".equalsIgnoreCase(o.paymentStatus())).count();
        summary.add(statCard("Total pesanan", String.valueOf(allOrders.size()), "Seluruh transaksi"));
        summary.add(statCard("Menunggu konfirmasi", String.valueOf(waitingCount), "Perlu tindak lanjut"));
        summary.add(statCard("Pembayaran lunas", String.valueOf(paidCount), proofCount + " bukti menunggu verifikasi"));
        north.add(summary);
        north.add(Box.createVerticalStrut(13));

        JPanel tools = new JPanel(new Theme.WrapLayout(FlowLayout.LEFT, 8, 5));
        tools.setOpaque(false);
        tools.setAlignmentX(Component.LEFT_ALIGNMENT);
        tools.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        JTextField search = Theme.textField(20);
        search.setPreferredSize(new Dimension(230, 40));
        search.setToolTipText("Cari nomor pesanan atau nama pelanggan");
        JComboBox<String> statusFilter = new JComboBox<>(new String[]{"Semua status", "MENUNGGU KONFIRMASI", "DIKONFIRMASI", "SIAP DIAMBIL", "SELESAI", "DIBATALKAN"});
        statusFilter.setFont(Theme.FONT);
        statusFilter.setPreferredSize(new Dimension(245, 40));
        JButton uploadProof = user.isAdmin() ? null : Theme.primary("Unggah bukti transfer");
        if (uploadProof != null) uploadProof.setPreferredSize(new Dimension(205, 40));
        JButton cancelOrder = user.isAdmin() ? null : Theme.danger("Batalkan pesanan");
        if (cancelOrder != null) cancelOrder.setPreferredSize(new Dimension(165, 40));
        JButton viewProof = Theme.secondary("Lihat bukti");
        viewProof.setPreferredSize(new Dimension(125, 40));
        JButton restoreProof = user.isAdmin() ? Theme.secondary("Pulihkan bukti") : null;
        if (restoreProof != null) restoreProof.setPreferredSize(new Dimension(145, 40));
        JButton update = user.isAdmin() ? Theme.primary("Perbarui status pesanan") : null;
        if (update != null) update.setPreferredSize(new Dimension(220, 40));
        tools.add(search);
        tools.add(statusFilter);
        if (uploadProof != null) tools.add(uploadProof);
        if (cancelOrder != null) tools.add(cancelOrder);
        tools.add(viewProof);
        if (restoreProof != null) tools.add(restoreProof);
        if (update != null) tools.add(update);
        north.add(tools);

        DefaultTableModel model = tableModel("ID", "Nomor Pesanan", "Pelanggan", "Tanggal", "Total", "Pengambilan", "Biaya pasang", "Pembayaran", "Status Pesanan", "Status Pembayaran", "Bukti");
        JTable table = Theme.table(model);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // Keep readable column widths and allow horizontal scrolling instead of squeezing text.
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {52, 185, 175, 165, 145, 140, 140, 165, 220, 220, 100};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            table.getColumnModel().getColumn(i).setMinWidth(widths[i]);
        }
        table.getColumnModel().getColumn(0).setMaxWidth(62);
        table.getColumnModel().getColumn(8).setCellRenderer(new OrderStatusRenderer());
        table.getColumnModel().getColumn(9).setCellRenderer(new PaymentStatusRenderer());

        java.util.function.Supplier<OrderSummary> selectedOrder = () -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow < 0) return null;
            int modelRow = table.convertRowIndexToModel(selectedRow);
            long id = Long.parseLong(String.valueOf(model.getValueAt(modelRow, 0)));
            return allOrders.stream().filter(order -> order.id() == id).findFirst().orElse(null);
        };
        Runnable updateActionAvailability = () -> {
            OrderSummary selected = selectedOrder.get();
            boolean hasProof = selected != null && selected.paymentProofPath() != null && !selected.paymentProofPath().isBlank();
            viewProof.setEnabled(hasProof);
            if (uploadProof != null) {
                uploadProof.setEnabled(selected != null && "TRANSFER BANK BJB".equalsIgnoreCase(selected.paymentMethod())
                        && !"LUNAS".equalsIgnoreCase(selected.paymentStatus())
                        && !"DIBATALKAN".equalsIgnoreCase(selected.orderStatus()));
            }
            if (cancelOrder != null) {
                cancelOrder.setEnabled(selected != null
                        && "MENUNGGU KONFIRMASI".equalsIgnoreCase(selected.orderStatus())
                        && !"LUNAS".equalsIgnoreCase(selected.paymentStatus()));
            }
            if (restoreProof != null) {
                restoreProof.setEnabled(selected != null && selected.paymentProofPath() != null
                        && !selected.paymentProofPath().isBlank()
                        && PaymentProofStorage.resolve(selected.paymentProofPath()) == null);
            }
        };
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateActionAvailability.run();
        });

        Runnable filter = () -> {
            model.setRowCount(0);
            String query = search.getText().trim().toLowerCase(Locale.ROOT);
            String status = String.valueOf(statusFilter.getSelectedItem());
            for (OrderSummary order : allOrders) {
                if (!"Semua status".equals(status) && !status.equalsIgnoreCase(order.orderStatus())) continue;
                String fulfillment = order.installationRequested() ? "Ambil + Pasang" : "Ambil saja";
                String proofLabel = order.paymentProofPath() == null || order.paymentProofPath().isBlank() ? "Belum ada" : "Tersedia";
                String searchable = (order.orderCode() + " " + order.customerName() + " " + order.orderStatus() + " " + order.paymentStatus() + " " + order.paymentMethod() + " " + fulfillment + " " + proofLabel).toLowerCase(Locale.ROOT);
                if (!searchable.contains(query)) continue;
                model.addRow(new Object[]{order.id(), order.orderCode(), order.customerName(),
                        FormatUtil.dateTime(order.createdAt()), FormatUtil.rupiah(order.total()), fulfillment,
                        order.installationRequested() ? FormatUtil.rupiah(order.installationFee()) : "-",
                        order.paymentMethod(), order.orderStatus(), order.paymentStatus(), proofLabel});
            }
            updateActionAvailability.run();
        };
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filter.run(); }
            @Override public void removeUpdate(DocumentEvent e) { filter.run(); }
            @Override public void changedUpdate(DocumentEvent e) { filter.run(); }
        });
        statusFilter.addActionListener(e -> filter.run());

        JButton detailOrder=Theme.secondary("Rincian pesanan");tools.add(detailOrder);detailOrder.addActionListener(e->{var o=selectedOrder.get();if(o==null)return;try{String text=context.settings.get("reason_order_"+o.id(),"")+"\n"+context.orders.detail(o.id(),user.isAdmin()?null:user.customerId())+"\nTotal pemasangan: "+FormatUtil.rupiah(o.installationFee())+"\nTotal: "+FormatUtil.rupiah(o.total());JTextArea area=new JTextArea(text,15,40);area.setEditable(false);JOptionPane.showMessageDialog(this,new JScrollPane(area),o.orderCode(),JOptionPane.INFORMATION_MESSAGE);}catch(Exception ex){showError(ex);}});
        viewProof.addActionListener(e -> {
            OrderSummary selected = selectedOrder.get();
            if (selected != null) openPaymentProof(selected);
        });
        if (restoreProof != null) {
            restoreProof.addActionListener(e -> {
                OrderSummary selected = selectedOrder.get();
                if (selected != null) restorePaymentProof(selected);
            });
        }
        if (uploadProof != null) {
            uploadProof.addActionListener(e -> {
                OrderSummary selected = selectedOrder.get();
                if (selected != null) choosePaymentProof(selected.id());
            });
        }
        if (cancelOrder != null) {
            cancelOrder.addActionListener(e -> {
                OrderSummary selected = selectedOrder.get();
                if (selected == null) return;
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Batalkan pesanan " + selected.orderCode() + "?\nStok produk pada pesanan ini akan otomatis dikembalikan ke katalog.",
                        "Konfirmasi Pembatalan", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm != JOptionPane.YES_OPTION) return;
                String reason = JOptionPane.showInputDialog(this, "Alasan pembatalan (opsional):");
                try {
                    context.orders.cancelByCustomer(selected.id(), user.customerId(), reason);
                    notice("Pesanan " + selected.orderCode() + " telah dibatalkan dan stok produk berhasil dikembalikan.");
                    showPage(currentPage);
                } catch (Exception ex) {
                    showError(ex);
                }
            });
        }
        if (user.isAdmin()) {
            update.addActionListener(e -> {
                OrderSummary selected = selectedOrder.get();
                if (selected == null) {
                    notice("Pilih pesanan terlebih dahulu.");
                    return;
                }
                String[] statuses = nextStatuses(selected.orderStatus(),false);
                String status = (String) JOptionPane.showInputDialog(this, "Status pesanan:", "Perbarui pesanan",
                        JOptionPane.QUESTION_MESSAGE, null, statuses, selected.orderStatus());
                if (status == null) return;
                String[] payments = selected.paymentStatus().equals("LUNAS")?new String[]{"LUNAS"}:new String[]{"BELUM DIBAYAR", "MENUNGGU VERIFIKASI", "LUNAS", "DITOLAK"};
                String payment = (String) JOptionPane.showInputDialog(this, "Status pembayaran:", "Pembayaran",
                        JOptionPane.QUESTION_MESSAGE, null, payments, selected.paymentStatus());
                if (payment == null) return;
                if(payment.equals("DITOLAK")||status.equals("DIBATALKAN")){String reason=JOptionPane.showInputDialog(this,"Alasan (wajib)");if(reason==null||reason.isBlank())return;try{context.settings.put("reason_order_"+selected.id(),reason);}catch(Exception ex){showError(ex);return;}}
                if ("LUNAS".equals(payment)) {
                    int paidConfirm = JOptionPane.showConfirmDialog(this,
                            "Pastikan uang sudah diterima atau mutasi Bank BJB sudah diperiksa sebelum menetapkan status LUNAS.",
                            "Verifikasi pembayaran", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (paidConfirm != JOptionPane.YES_OPTION) return;
                }
                try {
                    context.orders.updateStatus(selected.id(), status, payment);
                    refreshNotifications();
                    showPage(currentPage);
                } catch (Exception ex) {
                    showError(ex);
                }
            });
        }

        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel tableTitle = Theme.heading("Daftar transaksi");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(Theme.scroll(table), BorderLayout.CENTER);
        page.add(north, BorderLayout.NORTH);
        page.add(tableCard, BorderLayout.CENTER);
        filter.run();
        return page;
    }

    private static String[] nextStatuses(String current,boolean booking){String next=switch(current){case "MENUNGGU KONFIRMASI"->"DIKONFIRMASI";case "DIKONFIRMASI"->booking?"SEDANG DIKERJAKAN":"SIAP DIAMBIL";case "SIAP DIAMBIL","SEDANG DIKERJAKAN"->"SELESAI";default->null;};return next==null?new String[]{current}:new String[]{current,next,"DIBATALKAN"};}
    private void choosePaymentProof(long orderId) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih foto bukti transfer");
        chooser.setFileFilter(new FileNameExtensionFilter("Gambar bukti transfer (JPG, JPEG, PNG)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Path source = chooser.getSelectedFile().toPath();
            String fileName = source.getFileName().toString();
            String extension = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
            if (!List.of("jpg", "jpeg", "png").contains(extension)) {
                throw new IllegalArgumentException("Gunakan file gambar JPG, JPEG, atau PNG.");
            }
            Path destination = PaymentProofStorage.store(source, orderId);
            context.orders.savePaymentProof(orderId, user.customerId(), destination.toString());
            JOptionPane.showMessageDialog(this,
                    "Bukti pembayaran berhasil diunggah. Status pesanan sekarang MENUNGGU VERIFIKASI. Admin akan memeriksa pembayaran sebelum menetapkan LUNAS.",
                    "Bukti pembayaran tersimpan", JOptionPane.INFORMATION_MESSAGE);
            showPage("Pesanan Saya");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void openPaymentProof(OrderSummary order) {
        if (order == null || order.paymentProofPath() == null || order.paymentProofPath().isBlank()) {
            notice("Belum ada bukti pembayaran yang diunggah.");
            return;
        }
        try {
            Path path = PaymentProofStorage.resolve(order.paymentProofPath());
            if (path == null) {
                notice("Catatan bukti pembayaran masih ada, tetapi file gambarnya tidak ditemukan di lokasi penyimpanan lama. "
                        + "Admin dapat memilih Pulihkan bukti jika file aslinya masih tersedia di komputer.");
                return;
            }
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(path.toFile());
            else JOptionPane.showMessageDialog(this, "Lokasi bukti pembayaran: " + path,
                    "Bukti pembayaran", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void restorePaymentProof(OrderSummary order) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Cari ulang foto bukti pembayaran untuk " + order.orderCode());
        chooser.setFileFilter(new FileNameExtensionFilter("Gambar bukti pembayaran (JPG, JPEG, PNG)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Path destination = PaymentProofStorage.store(chooser.getSelectedFile().toPath(), order.id());
            context.orders.updatePaymentProofPath(order.id(), destination.toString());
            JOptionPane.showMessageDialog(this,
                    "Lokasi bukti pembayaran berhasil dipulihkan. Status pesanan dan pembayaran tidak berubah.",
                    "Bukti pembayaran dipulihkan", JOptionPane.INFORMATION_MESSAGE);
            showPage(currentPage);
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private JPanel bookingsPage() throws Exception {
        JPanel page = Theme.page();
        boolean admin = user.isAdmin();
        List<Booking> allBookings = new ArrayList<>(context.bookings.findAll(admin ? null : user.customerId()));
        JPanel north = new JPanel();
        north.setOpaque(false);
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        north.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel intro = new JPanel(new BorderLayout());
        intro.setOpaque(false);
        intro.setAlignmentX(Component.LEFT_ALIGNMENT);
        intro.add(Theme.heading(admin ? "Manajemen Booking Servis" : "Booking Servis Saya"), BorderLayout.WEST);
        JButton create = admin ? null : Theme.primary("+ Booking servis baru");
        if (create != null) create.setPreferredSize(new Dimension(190, 40));
        north.add(intro);
        north.add(Box.createVerticalStrut(13));

        JPanel summary = new JPanel(new GridLayout(1, 3, 12, 0));
        summary.setOpaque(false);
        summary.setAlignmentX(Component.LEFT_ALIGNMENT);
        summary.setPreferredSize(new Dimension(0, 118));
        summary.setMinimumSize(new Dimension(0, 118));
        summary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        long waiting = allBookings.stream().filter(b -> "MENUNGGU KONFIRMASI".equalsIgnoreCase(b.status())).count();
        long confirmed = allBookings.stream().filter(b -> "DIKONFIRMASI".equalsIgnoreCase(b.status())).count();
        summary.add(statCard("Total booking", String.valueOf(allBookings.size()), "Seluruh permintaan servis"));
        summary.add(statCard("Menunggu konfirmasi", String.valueOf(waiting), "Perlu diperiksa"));
        summary.add(statCard("Dikonfirmasi", String.valueOf(confirmed), "Jadwal diterima"));
        north.add(summary);
        north.add(Box.createVerticalStrut(13));

        JPanel tools = new JPanel(new Theme.WrapLayout(FlowLayout.LEFT, 8, 5));
        tools.setOpaque(false);
        tools.setAlignmentX(Component.LEFT_ALIGNMENT);
        tools.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        JTextField search = Theme.textField(22);
        search.setPreferredSize(new Dimension(250, 40));
        search.setToolTipText("Cari kode booking, pelanggan, kendaraan, atau layanan");
        JComboBox<String> statusFilter = new JComboBox<>(new String[]{"Semua status", "MENUNGGU KONFIRMASI", "DIKONFIRMASI", "SEDANG DIKERJAKAN", "SELESAI", "DIBATALKAN"});
        statusFilter.setFont(Theme.FONT);
        statusFilter.setPreferredSize(new Dimension(245, 40));
        tools.add(search);
        tools.add(statusFilter);
        if (create != null) tools.add(create);
        north.add(tools);

        DefaultTableModel model;
        JTable table;
        if (admin) {
            model = tableModel("ID", "Kode Booking", "Pelanggan", "Telepon", "Kendaraan", "Nomor Polisi", "Layanan", "Estimasi biaya", "Tanggal", "Waktu", "Keluhan", "Status");
        } else {
            model = tableModel("Kode Booking", "Layanan", "Estimasi biaya", "Kendaraan", "Nomor Polisi", "Tanggal", "Waktu", "Keluhan", "Status");
        }
        table = Theme.table(model);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // Booking has many fields. Keep each column readable and expose a horizontal scrollbar.
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(50);
        if (admin) {
            int[] widths = {58, 160, 180, 135, 165, 125, 165, 180, 125, 95, 270, 220};
            for (int i = 0; i < widths.length; i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
                table.getColumnModel().getColumn(i).setMinWidth(widths[i]);
            }
            table.getColumnModel().getColumn(0).setMaxWidth(64);
            table.getColumnModel().getColumn(11).setCellRenderer(new OrderStatusRenderer());
        } else {
            int[] widths = {165, 170, 185, 180, 125, 125, 95, 270, 220};
            for (int i = 0; i < widths.length; i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
                table.getColumnModel().getColumn(i).setMinWidth(widths[i]);
            }
            table.getColumnModel().getColumn(8).setCellRenderer(new OrderStatusRenderer());
        }

        JButton update = admin ? Theme.primary("Perbarui status") : null;
        JButton detail = admin ? Theme.secondary("Detail booking") : null;
        if (admin) {
            tools.add(detail);
            tools.add(update);
        }
        Runnable filter = () -> {
            model.setRowCount(0);
            String query = search.getText().trim().toLowerCase(Locale.ROOT);
            String selectedStatus = String.valueOf(statusFilter.getSelectedItem());
            for (Booking booking : allBookings) {
                if (!"Semua status".equals(selectedStatus) && !selectedStatus.equalsIgnoreCase(booking.status())) continue;
                String searchable = (booking.bookingCode() + " " + booking.customerName() + " " + booking.phone() + " "
                        + booking.vehicleBrand() + " " + booking.vehicleModel() + " " + booking.plateNumber() + " "
                        + booking.serviceName() + " " + booking.complaint() + " " + booking.status()).toLowerCase(Locale.ROOT);
                if (!searchable.contains(query)) continue;
                if (admin) {
                    model.addRow(new Object[]{booking.id(), booking.bookingCode(), booking.customerName(), booking.phone(),
                            booking.vehicleBrand() + " " + booking.vehicleModel(), booking.plateNumber(), booking.serviceName(),
                            booking.estimatedPrice() == null ? "Belum ditetapkan" : "Estimasi " + FormatUtil.rupiah(booking.estimatedPrice()),
                            booking.bookingDate(), booking.bookingTime(), booking.complaint(), booking.status()});
                } else {
                    model.addRow(new Object[]{booking.bookingCode(), booking.serviceName(),
                            booking.estimatedPrice() == null ? "Belum ditetapkan" : "Estimasi " + FormatUtil.rupiah(booking.estimatedPrice()),
                            booking.vehicleBrand() + " " + booking.vehicleModel(), booking.plateNumber(), booking.bookingDate(),
                            booking.bookingTime(), booking.complaint(), booking.status()});
                }
            }
        };
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filter.run(); }
            @Override public void removeUpdate(DocumentEvent e) { filter.run(); }
            @Override public void changedUpdate(DocumentEvent e) { filter.run(); }
        });
        statusFilter.addActionListener(e -> filter.run());
        if (admin) {
            update.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow < 0) {
                    notice("Pilih booking terlebih dahulu.");
                    return;
                }
                try {
                    int modelRow = table.convertRowIndexToModel(selectedRow);
                    long id = Long.parseLong(String.valueOf(model.getValueAt(modelRow, 0)));
                    Booking selected = allBookings.stream().filter(booking -> booking.id() == id).findFirst().orElse(null);
                    if (selected == null) return;
                    String[] statuses = nextStatuses(selected.status(),true);
                    String next = (String) JOptionPane.showInputDialog(this, "Pilih status booking:", "Status booking",
                            JOptionPane.QUESTION_MESSAGE, null, statuses, selected.status());
                    if (next != null) {
                        context.bookings.updateStatus(id, next);
                        showPage(currentPage);
                    }
                } catch (Exception ex) {
                    showError(ex);
                }
            });
            detail.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow < 0) {
                    notice("Pilih booking terlebih dahulu.");
                    return;
                }
                int modelRow = table.convertRowIndexToModel(selectedRow);
                long id = Long.parseLong(String.valueOf(model.getValueAt(modelRow, 0)));
                allBookings.stream().filter(booking -> booking.id() == id).findFirst().ifPresent(this::showBookingDetail);
            });
        } else {
            create.addActionListener(e -> {
                try {
                    List<ServiceItem> services = context.services.findAll(true);
                    if (services.isEmpty()) {
                        notice("Belum ada layanan aktif.");
                        return;
                    }
                    new BookingDialog(this, context, user, services).setVisible(true);
                    showPage("Booking Servis");
                } catch (Exception ex) {
                    showError(ex);
                }
            });
        }
        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel tableTitle = Theme.heading("Daftar booking");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(Theme.scroll(table), BorderLayout.CENTER);
        page.add(north, BorderLayout.NORTH);
        page.add(tableCard, BorderLayout.CENTER);
        filter.run();
        return page;
    }

    private void showBookingDetail(Booking booking) {
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setPreferredSize(new Dimension(560, 360));
        JPanel details = new JPanel(new GridLayout(0, 2, 10, 8));
        details.setOpaque(false);
        addDetailRow(details, "Kode booking", booking.bookingCode());
        addDetailRow(details, "Pelanggan", booking.customerName());
        addDetailRow(details, "Telepon", booking.phone());
        addDetailRow(details, "Kendaraan", booking.vehicleBrand() + " " + booking.vehicleModel());
        addDetailRow(details, "Nomor polisi", booking.plateNumber());
        addDetailRow(details, "Layanan", booking.serviceName());
        addDetailRow(details, "Estimasi biaya", booking.estimatedPrice() == null
                ? "Belum ditetapkan" : "Estimasi " + FormatUtil.rupiah(booking.estimatedPrice()));
        addDetailRow(details, "Tanggal", String.valueOf(booking.bookingDate()));
        addDetailRow(details, "Waktu", String.valueOf(booking.bookingTime()));
        addDetailRow(details, "Status", booking.status());
        JTextArea complaint = new JTextArea(booking.complaint() == null || booking.complaint().isBlank()
                ? "Tidak ada keluhan tambahan." : booking.complaint());
        complaint.setEditable(false);
        complaint.setLineWrap(true);
        complaint.setWrapStyleWord(true);
        complaint.setFont(Theme.FONT);
        complaint.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane complaintScroll = new JScrollPane(complaint);
        complaintScroll.setBorder(new LineBorder(Theme.BORDER));
        JPanel lower = new JPanel(new BorderLayout(0, 6));
        lower.setOpaque(false);
        lower.add(Theme.heading("Keluhan pelanggan"), BorderLayout.NORTH);
        lower.add(complaintScroll, BorderLayout.CENTER);
        content.add(details, BorderLayout.NORTH);
        content.add(lower, BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this, content, "Detail Booking", JOptionPane.PLAIN_MESSAGE);
    }

    private void addDetailRow(JPanel panel, String label, String value) {
        JLabel key = Theme.muted(label);
        JLabel text = new JLabel(value == null ? "-" : value);
        text.setFont(Theme.FONT_BOLD);
        text.setForeground(Theme.TEXT);
        panel.add(key);
        panel.add(text);
    }

    private JPanel customersPage() throws Exception {
        JPanel page=Theme.page();JPanel tools=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));tools.setOpaque(false);JTextField search=Theme.textField(24);search.setPreferredSize(new Dimension(280,40));JButton find=Theme.primary("Cari pelanggan");tools.add(search);tools.add(find);
        DefaultTableModel model=tableModel("ID","Nama Pelanggan","Email","Nomor Telepon","Terdaftar");JTable table=Theme.table(model);
        Runnable refresh=()->{try{model.setRowCount(0);for(CustomerRow c:context.users.findCustomers(search.getText()))model.addRow(new Object[]{c.id(),c.name(),c.email(),c.phone(),FormatUtil.dateTime(c.createdAt())});}catch(Exception ex){showError(ex);}};
        find.addActionListener(e->refresh.run());page.add(tools,BorderLayout.NORTH);page.add(Theme.scroll(table),BorderLayout.CENTER);refresh.run();return page;
    }

    private JPanel stockPage() throws Exception {
        JPanel page = Theme.page();
        JPanel north = new JPanel();
        north.setOpaque(false);
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        north.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel headingRow = new JPanel(new BorderLayout());
        headingRow.setOpaque(false);
        JLabel stockHeading = Theme.heading("Monitoring Stok Barang");
        stockHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        headingRow.add(stockHeading, BorderLayout.WEST);
        headingRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        headingRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        north.add(headingRow);
        north.add(Box.createVerticalStrut(13));
        JPanel summary = new JPanel(new GridLayout(1, 3, 12, 0));
        summary.setOpaque(false);
        summary.setAlignmentX(Component.LEFT_ALIGNMENT);
        summary.setPreferredSize(new Dimension(0, 118));
        summary.setMinimumSize(new Dimension(0, 118));
        summary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        JPanel tools = new JPanel();
        tools.setOpaque(false);
        tools.setLayout(new BoxLayout(tools, BoxLayout.Y_AXIS));
        tools.setAlignmentX(Component.LEFT_ALIGNMENT);
        tools.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        filters.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField search = Theme.textField(20);
        search.setPreferredSize(new Dimension(230, 40));
        search.setToolTipText("Cari kode, nama produk, atau kategori");
        JCheckBox lowOnly = new JCheckBox("Stok rendah (≤ 5)");
        lowOnly.setOpaque(false);
        lowOnly.setFont(Theme.FONT);
        JButton refreshButton = Theme.secondary("Muat ulang");
        JButton editStockButton = Theme.primary("Perbarui stok");
        editStockButton.setPreferredSize(new Dimension(135, 40));
        editStockButton.setToolTipText("Pilih produk pada tabel, lalu masukkan jumlah stok terbaru.");
        editStockButton.setEnabled(false);
        JButton history = Theme.secondary("Riwayat pergerakan stok");
        filters.add(search);
        filters.add(lowOnly);
        filters.add(refreshButton);
        filters.add(editStockButton);
        JPanel historyRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        historyRow.setOpaque(false);
        historyRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        historyRow.add(history);
        tools.add(filters);
        tools.add(Box.createVerticalStrut(6));
        tools.add(historyRow);
        north.add(summary);
        north.add(Box.createVerticalStrut(13));
        north.add(tools);

        DefaultTableModel model = tableModel("ID", "Kode", "Produk", "Kategori", "Stok", "Status produk", "Kondisi stok");
        JTable table = Theme.table(model);
        table.setAutoCreateRowSorter(true);
        table.getColumnModel().getColumn(0).setMinWidth(45);
        table.getColumnModel().getColumn(0).setMaxWidth(58);
        table.getColumnModel().getColumn(1).setPreferredWidth(115);
        table.getColumnModel().getColumn(2).setPreferredWidth(250);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getColumnModel().getColumn(5).setPreferredWidth(115);
        table.getColumnModel().getColumn(6).setPreferredWidth(125);
        table.getColumnModel().getColumn(5).setCellRenderer(new ServiceStatusRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new StockStatusRenderer());
        List<Product> allProducts = new ArrayList<>();
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) editStockButton.setEnabled(table.getSelectedRow() >= 0);
        });
        Runnable updateSummary = () -> {
            long active = allProducts.stream().filter(Product::active).count();
            long low = allProducts.stream().filter(p -> p.active() && p.stock() > 0 && p.stock() <= 5).count();
            long empty = allProducts.stream().filter(p -> p.active() && p.stock() == 0).count();
            summary.removeAll();
            summary.add(statCard("Produk aktif", String.valueOf(active), "Produk yang dipantau"));
            summary.add(statCard("Stok rendah", String.valueOf(low), "Tersisa 1 sampai 5 unit"));
            summary.add(statCard("Stok habis", String.valueOf(empty), "Perlu pengadaan"));
            summary.revalidate();
            summary.repaint();
        };
        Runnable filter = () -> {
            model.setRowCount(0);
            String query = search.getText().trim().toLowerCase(Locale.ROOT);
            for (Product product : allProducts) {
                if (lowOnly.isSelected() && (!product.active() || product.stock() > 5)) continue;
                String searchable = (product.code() + " " + product.name() + " " + product.category()).toLowerCase(Locale.ROOT);
                if (!searchable.contains(query)) continue;
                String stockState = !product.active() ? "Tidak dipantau" : product.stock() == 0 ? "Habis" : product.stock() <= 5 ? "Rendah" : "Aman";
                model.addRow(new Object[]{product.id(), product.code(), product.name(), product.category(), product.stock(),
                        product.active() ? "Aktif" : "Nonaktif", stockState});
            }
        };
        Runnable refresh = () -> {
            try {
                allProducts.clear();
                allProducts.addAll(context.products.findAll(false, "", "Semua Kategori"));
                updateSummary.run();
                filter.run();
            } catch (Exception ex) {
                showError(ex);
            }
        };
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filter.run(); }
            @Override public void removeUpdate(DocumentEvent e) { filter.run(); }
            @Override public void changedUpdate(DocumentEvent e) { filter.run(); }
        });
        lowOnly.addActionListener(e -> filter.run());
        refreshButton.addActionListener(e -> refresh.run());
        editStockButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow < 0) {
                notice("Pilih produk yang akan diperbarui stoknya.");
                return;
            }
            int modelRow = table.convertRowIndexToModel(selectedRow);
            long productId = Long.parseLong(String.valueOf(model.getValueAt(modelRow, 0)));
            Product selectedProduct = allProducts.stream()
                    .filter(product -> product.id() == productId).findFirst().orElse(null);
            if (selectedProduct != null) updateStock(selectedProduct, refresh);
        });
        history.addActionListener(e -> showStockHistory());
        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel tableTitle = Theme.heading("Daftar kondisi stok");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(Theme.scroll(table), BorderLayout.CENTER);
        page.add(north, BorderLayout.NORTH);
        page.add(tableCard, BorderLayout.CENTER);
        refresh.run();
        return page;
    }

    private void updateStock(Product product, Runnable refresh) {
        JSpinner quantity = new JSpinner(new SpinnerNumberModel(product.stock(), 0, 1_000_000, 1));
        quantity.setFont(Theme.FONT);
        quantity.setPreferredSize(new Dimension(150, 38));
        JTextField reason = Theme.textField(26);
        reason.setText("Penyesuaian stok oleh admin");

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        JLabel productLabel = Theme.heading(product.name());
        productLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel currentLabel = Theme.muted("Stok saat ini: " + product.stock() + " unit");
        JPanel quantityRow = new JPanel(new BorderLayout(12, 0));
        quantityRow.setOpaque(false);
        quantityRow.add(new JLabel("Jumlah stok baru"), BorderLayout.WEST);
        quantityRow.add(quantity, BorderLayout.EAST);
        JPanel reasonRow = new JPanel(new BorderLayout(12, 0));
        reasonRow.setOpaque(false);
        reasonRow.add(new JLabel("Catatan"), BorderLayout.WEST);
        reasonRow.add(reason, BorderLayout.CENTER);

        form.add(productLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(currentLabel);
        form.add(Box.createVerticalStrut(14));
        form.add(quantityRow);
        form.add(Box.createVerticalStrut(10));
        form.add(reasonRow);
        form.add(Box.createVerticalStrut(8));
        form.add(Theme.muted("Masukkan jumlah akhir stok. Riwayat penambahan atau pengurangan akan tercatat otomatis."));

        int result = JOptionPane.showConfirmDialog(this, form, "Perbarui Stok Barang",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        int newStock = ((Number) quantity.getValue()).intValue();
        try {
            context.products.updateStock(product.id(), newStock, reason.getText());
            refresh.run();
            notice("Stok " + product.name() + " berhasil diperbarui menjadi " + newStock
                    + " unit. Pergerakan stok tercatat pada riwayat.");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private JPanel companyPage(){
        JPanel page=Theme.page();
        JPanel card=Theme.card();
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
        JLabel title=Theme.heading("PT. Pandawa Motor Kemakmuran");
        title.setFont(new Font("Segoe UI",Font.BOLD,22));
        card.add(title);
        card.add(Box.createVerticalStrut(5));
        card.add(Theme.muted("Solution for your car maintenance"));
        card.add(Box.createVerticalStrut(20));
        String[][] rows={
            {"Didirikan","5 Oktober 2008"},
            {"Pendiri","Dwi Lesmana"},
            {"Alamat","Jl. Raya Kemakmuran No.64, Kel. Marga Jaya, Bekasi Selatan 17141"},
            {"Telepon","(021) 88953566 / 081280900064"},
            {"Email","pandawamotorkemakmuran64@gmail.com"},
            {"Instagram","@pandawa.motor.bekasi"},
            {"Rekening Transfer","BJB 0014233911001 a.n. CV Pandawa Motor"},
            {"Pembayaran","Transfer Bank BJB atau tunai di bengkel"},
            {"Pengambilan","Ambil sparepart atau ambil sekaligus pasang di bengkel"}
        };
        for(String[] row:rows){
            JPanel line=new JPanel(new BorderLayout(20,0));
            line.setOpaque(false);
            line.setBorder(new EmptyBorder(11,0,11,0));
            JLabel k=new JLabel(row[0]); k.setPreferredSize(new Dimension(130,25)); k.setForeground(Theme.MUTED);
            JLabel v=new JLabel("<html>"+escapeHtml(row[1])+"</html>"); v.setForeground(Theme.TEXT); v.setFont(Theme.FONT_BOLD);
            line.add(k,BorderLayout.WEST); line.add(v,BorderLayout.CENTER); card.add(line); card.add(new JSeparator());
        }
        JLabel services=Theme.muted("Layanan: spooring, balancing, tune-up, ganti oli, nitrogen, uji emisi, service injector, flushing, overhaul engine, rack steer, service AC, electrical, dan penyediaan sparepart.");
        services.setFont(new Font("Segoe UI",Font.PLAIN,11));
        services.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(Box.createVerticalStrut(14)); card.add(services);
        JLabel source=Theme.muted("Informasi perusahaan mengacu pada Company Profile Pandawa Motor.");
        source.setFont(new Font("Segoe UI",Font.PLAIN,10));
        card.add(Box.createVerticalStrut(12)); card.add(source);
        if(user.isAdmin()){JButton hours=Theme.secondary("Atur jadwal operasional");hours.addActionListener(e->{try{var old=id.pandawamotor.util.Schedule.load();String days=JOptionPane.showInputDialog(this,"Hari buka (1=Senin ... 7=Minggu)",old.days());if(days==null)return;String a=JOptionPane.showInputDialog(this,"Jam buka HH:mm",old.open());if(a==null)return;String b=JOptionPane.showInputDialog(this,"Jam tutup HH:mm",old.close());if(b==null)return;var start=java.time.LocalTime.parse(a);var end=java.time.LocalTime.parse(b);if(!days.matches("[1-7]+")||!start.isBefore(end))throw new IllegalArgumentException("Jadwal tidak valid");context.settings.put("work_days",days);context.settings.put("work_open",start.toString());context.settings.put("work_close",end.toString());schedule=id.pandawamotor.util.Schedule.load();tick();}catch(Exception ex){showError(ex);}});card.add(hours);}
        JButton changePassword=Theme.secondary("Ubah password admin");
        changePassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        changePassword.addActionListener(e->changePassword());
        if(user.isAdmin()){ card.add(Box.createVerticalStrut(18)); card.add(changePassword); }
        page.add(card,BorderLayout.NORTH);
        return page;
    }

    private JPanel profilePage() {
        JPanel page = Theme.page();
        Theme.ViewportPanel content = new Theme.ViewportPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel accountCard = Theme.card();
        accountCard.setLayout(new BoxLayout(accountCard, BoxLayout.Y_AXIS));
        accountCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        accountCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 360));
        accountCard.add(Theme.heading("Profil Akun"));
        accountCard.add(Box.createVerticalStrut(16));
        String[][] rows = {
                {"Nama lengkap", user.fullName()},
                {"Email", user.email()},
                {"Nomor telepon", user.phone()},
                {"Jenis akun", user.role().equals("ADMIN") ? "Administrator" : "Pelanggan"}
        };
        for (String[] row : rows) {
            JPanel line = new JPanel(new BorderLayout());
            line.setOpaque(false);
            line.setBorder(new EmptyBorder(9, 0, 9, 0));
            JLabel k = new JLabel(row[0]);
            k.setPreferredSize(new Dimension(130, 24));
            k.setForeground(Theme.MUTED);
            JLabel v = new JLabel(row[1]);
            v.setForeground(Theme.TEXT);
            v.setFont(Theme.FONT_BOLD);
            line.add(k, BorderLayout.WEST);
            line.add(v, BorderLayout.CENTER);
            accountCard.add(line);
            accountCard.add(new JSeparator());
        }
        JLabel note = Theme.muted("Untuk perubahan nama dan nomor telepon, hubungi administrator bengkel.");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        accountCard.add(Box.createVerticalStrut(10));
        accountCard.add(note);
        JPanel securityActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        securityActions.setOpaque(false);
        securityActions.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton changePassword = Theme.secondary("Ubah password");
        changePassword.addActionListener(e -> changePassword());
        securityActions.add(changePassword);
        if (!user.isAdmin()) {
            JButton forgetDevice = Theme.secondary("Lupakan perangkat ini (Wajib OTP lagi)");
            forgetDevice.setEnabled(context.auth.hasLocalTrustedDevice(user));
            forgetDevice.addActionListener(e -> {
                try {
                    context.auth.forgetCurrentDevice(user);
                    forgetDevice.setEnabled(false);
                    notice("Perangkat ini telah dilupakan. Login berikutnya akan meminta kode OTP kembali.");
                } catch (Exception ex) {
                    showError(ex);
                }
            });
            securityActions.add(forgetDevice);
        }
        accountCard.add(Box.createVerticalStrut(14));
        accountCard.add(securityActions);
        content.add(accountCard);

        if (!user.isAdmin() && user.customerId() != null && context.vehicles != null) {
            content.add(Box.createVerticalStrut(16));
            content.add(buildVehicleGallerySection());
        }

        JScrollPane scroll = Theme.scroll(content);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildVehicleGallerySection() {
        JPanel galleryCard = Theme.card();
        galleryCard.setLayout(new BorderLayout(0, 14));
        galleryCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        JLabel heading = Theme.heading("Galeri Mobil Saya");
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = Theme.muted("Simpan data mobil Anda agar saat booking servis berikutnya tidak perlu mengisi dari awal.");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(heading);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(sub);

        JButton addVehicleBtn = Theme.primary("+ Tambah Mobil");
        addVehicleBtn.setPreferredSize(new Dimension(160, 40));
        addVehicleBtn.addActionListener(e -> {
            VehicleDialog dialog = new VehicleDialog(this, context, user.customerId(), null);
            dialog.setVisible(true);
            if (dialog.isSaved()) showPage("Profil Saya");
        });
        header.add(titleBlock, BorderLayout.CENTER);
        header.add(addVehicleBtn, BorderLayout.EAST);
        galleryCard.add(header, BorderLayout.NORTH);

        List<CustomerVehicle> vehicles = new ArrayList<>();
        try {
            vehicles.addAll(context.vehicles.findByCustomer(user.customerId()));
        } catch (Exception ex) {
            galleryCard.add(Theme.muted("Gagal memuat galeri mobil: " + ex.getMessage()), BorderLayout.CENTER);
            return galleryCard;
        }

        if (vehicles.isEmpty()) {
            JPanel empty = new JPanel();
            empty.setOpaque(true);
            empty.setBackground(new Color(248, 250, 252));
            empty.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(Theme.BORDER, 1, true),
                    new EmptyBorder(26, 20, 26, 20)));
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            JLabel emptyTitle = Theme.heading("Belum ada mobil tersimpan");
            emptyTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
            emptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel emptyNote = Theme.muted("Tambahkan mobil Anda sekarang agar pengisian form booking servis menjadi otomatis.");
            emptyNote.setAlignmentX(Component.CENTER_ALIGNMENT);
            JButton addFirst = Theme.primary("+ Tambah Mobil Pertama");
            addFirst.setAlignmentX(Component.CENTER_ALIGNMENT);
            addFirst.addActionListener(e -> {
                VehicleDialog dialog = new VehicleDialog(this, context, user.customerId(), null);
                dialog.setVisible(true);
                if (dialog.isSaved()) showPage("Profil Saya");
            });
            empty.add(emptyTitle);
            empty.add(Box.createVerticalStrut(6));
            empty.add(emptyNote);
            empty.add(Box.createVerticalStrut(14));
            empty.add(addFirst);
            galleryCard.add(empty, BorderLayout.CENTER);
            return galleryCard;
        }

        JPanel grid = new JPanel(new Theme.WrapLayout(FlowLayout.LEFT, 14, 14));
        grid.setOpaque(false);
        for (CustomerVehicle vehicle : vehicles) {
            grid.add(vehicleGalleryCard(vehicle));
        }
        galleryCard.add(grid, BorderLayout.CENTER);
        return galleryCard;
    }

    private JPanel vehicleGalleryCard(CustomerVehicle vehicle) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(vehicle.isDefault() ? Theme.BLUE : Theme.BORDER, vehicle.isDefault() ? 2 : 1, true),
                new EmptyBorder(12, 12, 12, 12)));
        card.setPreferredSize(new Dimension(310, 305));

        // Top photo thumbnail or fallback workshop car banner
        JLabel photo = new JLabel("", SwingConstants.CENTER);
        photo.setPreferredSize(new Dimension(284, 120));
        photo.setOpaque(true);
        photo.setBackground(new Color(235, 243, 250));
        photo.setBorder(new LineBorder(Theme.BORDER, 1, true));
        Path resolved = VehiclePhotoStorage.resolve(vehicle.photoPath());
        if (resolved != null) {
            ImageIcon raw = new ImageIcon(resolved.toString());
            if (raw.getIconWidth() > 0 && raw.getIconHeight() > 0) {
                photo.setIcon(new ImageIcon(raw.getImage().getScaledInstance(284, 120, Image.SCALE_SMOOTH)));
            }
        } else {
            java.net.URL fallback = getClass().getResource("/images/workshop-car.jpg");
            if (fallback != null) {
                ImageIcon raw = new ImageIcon(fallback);
                photo.setIcon(new ImageIcon(raw.getImage().getScaledInstance(284, 120, Image.SCALE_SMOOTH)));
            } else {
                photo.setText(vehicle.brand() + " " + vehicle.model());
                photo.setForeground(Theme.NAVY);
                photo.setFont(Theme.FONT_BOLD);
            }
        }
        card.add(photo, BorderLayout.NORTH);

        // Middle details
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new BorderLayout(6, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel nameLbl = new JLabel(vehicle.brand() + " " + vehicle.model());
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLbl.setForeground(Theme.NAVY_DARK);
        titleRow.add(nameLbl, BorderLayout.CENTER);
        if (vehicle.isDefault()) {
            JLabel badge = new JLabel("UTAMA");
            badge.setOpaque(true);
            badge.setBackground(new Color(220, 252, 231));
            badge.setForeground(Theme.GREEN);
            badge.setFont(new Font("Segoe UI", Font.BOLD, 9));
            badge.setBorder(new EmptyBorder(3, 7, 3, 7));
            titleRow.add(badge, BorderLayout.EAST);
        }
        info.add(titleRow);
        info.add(Box.createVerticalStrut(6));

        JLabel plateBadge = new JLabel(vehicle.plateNumber());
        plateBadge.setOpaque(true);
        plateBadge.setBackground(new Color(239, 246, 255));
        plateBadge.setForeground(Theme.NAVY);
        plateBadge.setFont(new Font("Consolas", Font.BOLD, 13));
        plateBadge.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(191, 219, 254), 1, true),
                new EmptyBorder(3, 8, 3, 8)));
        plateBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(plateBadge);
        info.add(Box.createVerticalStrut(6));

        StringBuilder meta = new StringBuilder();
        if (vehicle.year() != null) meta.append("Tahun ").append(vehicle.year());
        if (vehicle.color() != null && !vehicle.color().isBlank()) {
            if (!meta.isEmpty()) meta.append(" • ");
            meta.append(vehicle.color());
        }
        JLabel metaLbl = Theme.muted(meta.isEmpty() ? "Data kendaraan tersimpan" : meta.toString());
        metaLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        metaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(metaLbl);

        if (vehicle.notes() != null && !vehicle.notes().isBlank()) {
            JLabel notesLbl = Theme.muted("<html><div style='width:260px'>" + escapeHtml(vehicle.notes()) + "</div></html>");
            notesLbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            notesLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            info.add(Box.createVerticalStrut(3));
            info.add(notesLbl);
        }
        card.add(info, BorderLayout.CENTER);

        // Bottom actions
        JPanel actions = new JPanel(new BorderLayout(6, 6));
        actions.setOpaque(false);

        JButton bookBtn = Theme.primary("Booking Servis Mobil Ini");
        bookBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        bookBtn.addActionListener(e -> {
            try {
                List<ServiceItem> services = context.services.findAll(true);
                if (services.isEmpty()) {
                    notice("Belum ada layanan bengkel yang aktif.");
                    return;
                }
                new BookingDialog(this, context, user, services, null, vehicle.id()).setVisible(true);
                showPage("Booking Servis");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        JPanel secondaryBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        secondaryBtns.setOpaque(false);
        if (!vehicle.isDefault()) {
            JButton defaultBtn = Theme.secondary("Utama");
            defaultBtn.setFont(new Font("Segoe UI", Font.BOLD, 10));
            defaultBtn.addActionListener(e -> {
                try {
                    context.vehicles.setDefault(vehicle.id(), user.customerId());
                    showPage("Profil Saya");
                } catch (Exception ex) {
                    showError(ex);
                }
            });
            secondaryBtns.add(defaultBtn);
        }
        JButton editBtn = Theme.secondary("Ubah");
        editBtn.setFont(new Font("Segoe UI", Font.BOLD, 10));
        editBtn.addActionListener(e -> {
            VehicleDialog dialog = new VehicleDialog(this, context, user.customerId(), vehicle);
            dialog.setVisible(true);
            if (dialog.isSaved()) showPage("Profil Saya");
        });
        JButton deleteBtn = Theme.danger("Hapus");
        deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 10));
        deleteBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Hapus " + vehicle.brand() + " " + vehicle.model() + " (" + vehicle.plateNumber() + ") dari Galeri Mobil?",
                    "Hapus Mobil", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;
            try {
                context.vehicles.delete(vehicle.id(), user.customerId());
                showPage("Profil Saya");
            } catch (Exception ex) {
                showError(ex);
            }
        });
        secondaryBtns.add(editBtn);
        secondaryBtns.add(deleteBtn);

        actions.add(bookBtn, BorderLayout.NORTH);
        actions.add(secondaryBtns, BorderLayout.SOUTH);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private void showStockHistory() {
        try {
            DefaultTableModel model=tableModel("ID","Kode Produk","Nama Produk","Jenis Pergerakan","Jumlah","Referensi","Catatan","Waktu");
            for(StockMovement m:context.stockMovements.findRecent(250))model.addRow(new Object[]{m.id(),m.productCode(),m.productName(),m.movementType(),m.quantity(),m.referenceCode(),m.notes(),FormatUtil.dateTime(m.createdAt())});
            JTable table=Theme.table(model);JDialog dialog=new JDialog(this,"Riwayat Pergerakan Stok",true);dialog.add(Theme.scroll(table));Theme.fitWindow(dialog,1050,560,720,420,this);dialog.setVisible(true);
        } catch(Exception ex){showError(ex);}
    }

    private void changePassword() {
        JPasswordField current=new JPasswordField(20), next=new JPasswordField(20), confirm=new JPasswordField(20);
        JPanel form=new JPanel(new GridLayout(3,2,8,10));form.add(new JLabel("Password saat ini"));form.add(current);form.add(new JLabel("Password baru"));form.add(next);form.add(new JLabel("Ulangi password baru"));form.add(confirm);
        int result=JOptionPane.showConfirmDialog(this,form,"Ubah Password",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
        if(result==JOptionPane.OK_OPTION){String a=new String(current.getPassword()),b=new String(next.getPassword()),c=new String(confirm.getPassword());if(!b.equals(c)){notice("Konfirmasi password baru tidak sama.");return;}try{context.auth.changePassword(user,a,b);notice("Password berhasil diperbarui.");}catch(Exception ex){showError(ex);}}
    }

    private JPanel emptyCard(String text){JPanel p=Theme.card();p.setLayout(new GridBagLayout());JLabel l=Theme.muted(text);p.add(l);return p;}
    private DefaultTableModel tableModel(String... cols){return new DefaultTableModel(cols,0){@Override public boolean isCellEditable(int r,int c){return false;}};}
    private JPanel errorPanel(Exception ex){JPanel p=Theme.page();JPanel card=Theme.card();card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));JLabel title=Theme.heading("Data belum dapat ditampilkan");JLabel msg=Theme.muted(ex.getMessage()==null?"Terjadi kesalahan.":ex.getMessage());msg.setForeground(Theme.RED);card.add(title);card.add(Box.createVerticalStrut(10));card.add(msg);JButton retry=Theme.primary("Coba lagi");retry.setAlignmentX(Component.LEFT_ALIGNMENT);retry.addActionListener(e->showPage(currentPage));card.add(Box.createVerticalStrut(15));card.add(retry);p.add(card,BorderLayout.NORTH);return p;}
    private void logout(){int confirm=JOptionPane.showConfirmDialog(this,"Keluar dari akun sekarang?","Konfirmasi logout",JOptionPane.YES_NO_OPTION);if(confirm==JOptionPane.YES_OPTION){new PublicHomeFrame(context).setVisible(true);dispose();}}
    private void showError(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage()==null?ex.toString():ex.getMessage(),"Terjadi kesalahan",JOptionPane.WARNING_MESSAGE);}
    private void notice(String message){JOptionPane.showMessageDialog(this,message,"Pandawa Motor",JOptionPane.INFORMATION_MESSAGE);}
    private String escapeHtml(String value){if(value==null)return "";return value.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");}
}
