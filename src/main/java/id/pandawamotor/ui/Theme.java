package id.pandawamotor.ui;

import id.pandawamotor.model.Models.Product;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseEvent;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import javax.imageio.ImageIO;

/** Shared visual system for the Pandawa Motor desktop application. */
public final class Theme {
    public static final Color NAVY = new Color(10, 48, 91);
    public static final Color NAVY_DARK = new Color(5, 27, 55);
    public static final Color BLUE = new Color(0, 102, 190);
    public static final Color BLUE_LIGHT = new Color(26, 137, 220);
    public static final Color CYAN = new Color(20, 190, 218);
    public static final Color BACKGROUND = new Color(243, 247, 251);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = new Color(28, 43, 61);
    public static final Color MUTED = new Color(105, 122, 142);
    public static final Color BORDER = new Color(225, 233, 242);
    public static final Color GREEN = new Color(26, 153, 108);
    public static final Color RED = new Color(208, 58, 65);
    public static final Color AMBER = new Color(217, 119, 6);
    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private Theme() {}

    /** Returns usable desktop bounds excluding OS taskbar/dock and respecting DPI scaling. */
    public static Rectangle usableBounds() {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    }

    /** Fits any dialog or frame cleanly inside the current screen bounds and keeps it resizable. */
    public static void fitWindow(Window window, int preferredWidth, int preferredHeight,
                                 int minWidth, int minHeight, Component relativeTo) {
        Rectangle bounds = usableBounds();
        int maxW = Math.max(460, bounds.width - 28);
        int maxH = Math.max(380, bounds.height - 28);
        int width = Math.min(preferredWidth, maxW);
        int height = Math.min(preferredHeight, maxH);
        int safeMinW = Math.min(minWidth, width);
        int safeMinH = Math.min(minHeight, height);
        if (window instanceof JDialog dialog) {
            dialog.setResizable(true);
        } else if (window instanceof JFrame frame) {
            frame.setResizable(true);
        }
        window.setMinimumSize(new Dimension(safeMinW, safeMinH));
        window.setSize(width, height);
        window.setLocationRelativeTo(relativeTo);
        int x = Math.max(bounds.x + 8, Math.min(window.getX(), bounds.x + bounds.width - width - 8));
        int y = Math.max(bounds.y + 8, Math.min(window.getY(), bounds.y + bounds.height - height - 8));
        window.setLocation(x, y);
    }

    /** Fits a primary application window to screen and maximizes automatically on compact displays. */
    public static void fitMainFrame(JFrame frame, int preferredWidth, int preferredHeight) {
        Rectangle bounds = usableBounds();
        fitWindow(frame, preferredWidth, preferredHeight, 900, 560, null);
        if (bounds.width <= preferredWidth + 40 || bounds.height <= preferredHeight + 40) {
            frame.setExtendedState(frame.getExtendedState() | Frame.MAXIMIZED_BOTH);
        }
    }

    /** Wraps a dialog/form body in a width-tracking scroll pane so text wraps cleanly and buttons stay visible. */
    public static JScrollPane scrollForm(JComponent content) {
        ViewportPanel wrapper = new ViewportPanel(new BorderLayout()) {
            @Override
            public boolean getScrollableTracksViewportHeight() {
                return getParent() instanceof JViewport vp && vp.getHeight() > getPreferredSize().height;
            }
        };
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(0, 0, 0, 4));
        wrapper.add(content, BorderLayout.CENTER);

        JScrollPane pane = new JScrollPane(wrapper);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setViewportBorder(BorderFactory.createEmptyBorder());
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        pane.getVerticalScrollBar().setUnitIncrement(16);
        return pane;
    }

    public static void styleNavigation(JButton button, boolean active) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(active ? BLUE : TEXT);
        button.setBackground(WHITE);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                active ? BorderFactory.createMatteBorder(0, 0, 3, 0, BLUE)
                       : new EmptyBorder(0, 0, 3, 0),
                new EmptyBorder(8, 14, 8, 14)));
    }

    public static JButton primary(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setForeground(WHITE);
        b.setBackground(BLUE);
        b.setFocusPainted(false);
        b.setFocusable(false);
        b.setRolloverEnabled(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BLUE, 1, true), new EmptyBorder(10, 16, 10, 16)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        return b;
    }

    public static JButton secondary(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setForeground(NAVY);
        b.setBackground(WHITE);
        b.setFocusPainted(false);
        b.setFocusable(false);
        b.setRolloverEnabled(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(9, 14, 9, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        return b;
    }

    public static JButton danger(String text) {
        JButton b = secondary(text);
        b.setForeground(RED);
        return b;
    }

    public static JPanel card() {
        CardPanel p = new CardPanel();
        p.setBorder(new EmptyBorder(17, 18, 17, 18));
        return p;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 20));
        l.setForeground(NAVY);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT);
        l.setForeground(MUTED);
        return l;
    }

    public static JTextField textField(int columns) {
        JTextField f = new JTextField(columns);
        f.setFont(FONT);
        f.setForeground(TEXT);
        f.setCaretColor(BLUE);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(9, 11, 9, 11)));
        return f;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField f = new JPasswordField(columns);
        f.setFont(FONT);
        f.setForeground(TEXT);
        f.setCaretColor(BLUE);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(9, 11, 9, 11)));
        return f;
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model) {
            @Override public String getToolTipText(MouseEvent event) {
                int row = rowAtPoint(event.getPoint());
                int column = columnAtPoint(event.getPoint());
                if (row < 0 || column < 0) return null;
                Object value = getValueAt(row, column);
                return value == null ? null : value.toString();
            }
        };
        t.setFont(FONT);
        t.setForeground(TEXT);
        t.setRowHeight(44);
        t.setFillsViewportHeight(true);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(237, 241, 246));
        t.setSelectionBackground(new Color(225, 240, 251));
        t.setSelectionForeground(NAVY);
        t.setIntercellSpacing(new Dimension(0, 2));
        t.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        WrappedCellRenderer body = new WrappedCellRenderer();
        t.setDefaultRenderer(Object.class, body);
        t.setDefaultRenderer(String.class, body);
        model.addTableModelListener(event -> SwingUtilities.invokeLater(() -> adjustTableRowHeights(t)));
        t.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent event) {
                SwingUtilities.invokeLater(() -> adjustTableRowHeights(t));
            }
        });
        t.getTableHeader().setFont(FONT_BOLD);
        t.getTableHeader().setForeground(NAVY);
        t.getTableHeader().setBackground(new Color(247, 249, 252));
        t.getTableHeader().setPreferredSize(new Dimension(0, 46));
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        SwingUtilities.invokeLater(() -> adjustTableRowHeights(t));
        return t;
    }

    /** Wraps long cell values and lets rows grow instead of clipping table text. */
    private static final class WrappedCellRenderer extends JTextArea implements TableCellRenderer {
        WrappedCellRenderer() {
            setFont(FONT);
            setForeground(TEXT);
            setOpaque(true);
            setLineWrap(true);
            setWrapStyleWord(true);
            setBorder(new EmptyBorder(6, 10, 6, 10));
        }

        @Override public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            setText(value == null ? "" : value.toString());
            setForeground(selected ? table.getSelectionForeground() : TEXT);
            setBackground(selected ? table.getSelectionBackground()
                    : (row % 2 == 0 ? WHITE : new Color(250, 251, 253)));
            int width = table.getColumnModel().getColumn(column).getWidth();
            setSize(new Dimension(Math.max(24, width - 2), Short.MAX_VALUE));
            return this;
        }
    }

    private static void adjustTableRowHeights(JTable table) {
        if (table == null || table.getColumnCount() == 0) return;
        for (int row = 0; row < table.getRowCount(); row++) {
            int preferredHeight = 44;
            for (int column = 0; column < table.getColumnCount(); column++) {
                TableCellRenderer renderer = table.getCellRenderer(row, column);
                Component component = table.prepareRenderer(renderer, row, column);
                preferredHeight = Math.max(preferredHeight, component.getPreferredSize().height + 2);
            }
            table.setRowHeight(row, Math.min(preferredHeight, 180));
        }
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(new LineBorder(BORDER));
        s.getViewport().setBackground(WHITE);
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    public static JPanel page() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(BACKGROUND);
        p.setBorder(new EmptyBorder(22, 24, 22, 24));
        return p;
    }

    /** Editable rupiah input with optional spinner arrows for small adjustments. */
    public static JSpinner rupiahSpinner(long value, long step) {
        long maximum = 9_999_999_999_999L;
        long safeValue = Math.max(0L, Math.min(value, maximum));
        long safeStep = Math.max(1L, step);
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(Long.valueOf(safeValue), Long.valueOf(0L), Long.valueOf(maximum), Long.valueOf(safeStep)));
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spinner, "#,##0");
        java.text.DecimalFormat format = editor.getFormat();
        format.setGroupingUsed(true);
        format.setGroupingSize(3);
        java.text.DecimalFormatSymbols symbols = format.getDecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        format.setDecimalFormatSymbols(symbols);
        format.setParseIntegerOnly(true);
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(0);
        editor.getTextField().setEditable(true);
        editor.getTextField().setBackground(WHITE);
        editor.getTextField().setHorizontalAlignment(SwingConstants.RIGHT);
        editor.getTextField().setColumns(14);
        editor.getTextField().setToolTipText("Ketik nominal rupiah. Contoh: 150000 atau 150.000");
        spinner.setEditor(editor);
        // Re-render the initial value after applying Indonesian grouping symbols.
        editor.getTextField().setText(format.format(safeValue));
        spinner.setPreferredSize(new Dimension(230, 40));
        spinner.setMinimumSize(new Dimension(210, 40));
        return spinner;
    }

    public static String iconText(String code) { return "  " + code + "   "; }

    /** Flow layout that wraps controls or cards to the next row when the available width is limited. */
    public static class WrapLayout extends FlowLayout {
        public WrapLayout(int alignment, int horizontalGap, int verticalGap) {
            super(alignment, horizontalGap, verticalGap);
        }

        @Override public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override public Dimension minimumLayoutSize(Container target) {
            Dimension size = layoutSize(target, false);
            size.width = Math.max(0, size.width - getHgap() - 1);
            return size;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                Container probe = target;
                while (targetWidth <= 0 && probe.getParent() != null) {
                    probe = probe.getParent();
                    targetWidth = probe.getSize().width;
                }
                if (targetWidth <= 0) targetWidth = 1200;

                Insets insets = target.getInsets();
                int maxWidth = Math.max(120, targetWidth - insets.left - insets.right - getHgap() * 2);
                int rowWidth = 0;
                int rowHeight = 0;
                int totalHeight = insets.top + insets.bottom + getVgap() * 2;
                int totalWidth = 0;
                boolean firstInRow = true;

                for (Component component : target.getComponents()) {
                    if (!component.isVisible()) continue;
                    Dimension d = preferred ? component.getPreferredSize() : component.getMinimumSize();
                    if (!firstInRow && rowWidth + getHgap() + d.width > maxWidth) {
                        totalWidth = Math.max(totalWidth, rowWidth);
                        totalHeight += rowHeight + getVgap();
                        rowWidth = 0;
                        rowHeight = 0;
                        firstInRow = true;
                    }
                    if (!firstInRow) rowWidth += getHgap();
                    rowWidth += d.width;
                    rowHeight = Math.max(rowHeight, d.height);
                    firstInRow = false;
                }
                totalWidth = Math.max(totalWidth, rowWidth);
                totalHeight += rowHeight;
                return new Dimension(totalWidth + insets.left + insets.right + getHgap() * 2, totalHeight);
            }
        }
    }

    /** Vertical document panel that always fits the viewport width and scrolls only vertically. */
    public static class ViewportPanel extends JPanel implements Scrollable {
        public ViewportPanel() { super(); }
        public ViewportPanel(LayoutManager layout) { super(layout); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 22; }
        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) { return Math.max(80, visibleRect.height - 44); }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** High-quality, aspect-preserving photo panel for workshop and hero imagery. */
    public static class PhotoPanel extends JPanel {
        private final BufferedImage image;
        public PhotoPanel(String resourcePath) {
            BufferedImage loaded = null;
            try {
                URL url = getClass().getResource(resourcePath);
                if (url != null) loaded = ImageIO.read(url);
            } catch (Exception ignored) { }
            image = loaded;
            setOpaque(true);
            setBackground(new Color(239, 244, 249));
        }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (image == null || getWidth() <= 0 || getHeight() <= 0) return;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            double scale = Math.max((double) w / image.getWidth(), (double) h / image.getHeight());
            int iw = (int) Math.round(image.getWidth() * scale);
            int ih = (int) Math.round(image.getHeight() * scale);
            g.clip(new RoundRectangle2D.Double(0, 0, w, h, 14, 14));
            g.drawImage(image, (w - iw) / 2, (h - ih) / 2, iw, ih, null);
            g.dispose();
        }
    }

    /** Product art uses real bundled demo photography until an administrator uploads product photos. */
    public static class ProductArt extends JPanel {
        private final BufferedImage image;
        private final String category;
        private boolean cropSafeDemo = true;

        public ProductArt(Product product) {
            this.category = product.category() == null ? "Sparepart" : product.category();
            this.image = loadProductImage(product);
            setPreferredSize(new Dimension(230, 132));
            setMinimumSize(new Dimension(120, 110));
            setOpaque(false);
        }

        private BufferedImage loadProductImage(Product product) {
            String expected = mappedProductResource(product);
            String stored = product.imagePath();
            if (stored != null && !stored.isBlank()) {
                String normalized = stored.replace('\\', '/').toLowerCase(java.util.Locale.ROOT);
                // Ignore old generic catalog paths from earlier database versions when
                // they do not match the product. Preserve a genuinely uploaded image.
                boolean bundledCatalog = normalized.contains("catalog-");
                if (!bundledCatalog) {
                    BufferedImage custom = loadPath(stored);
                    if (custom != null) {
                        cropSafeDemo = false;
                        return custom;
                    }
                } else if (normalized.endsWith(expected.substring(expected.lastIndexOf('/') + 1))) {
                    BufferedImage matching = loadPath(stored);
                    if (matching != null) return matching;
                }
            }
            return loadResource(expected);
        }

        private String mappedProductResource(Product product) {
            String name = product.name() == null ? "" : product.name().toLowerCase(java.util.Locale.ROOT);
            String cat = category == null ? "" : category.toLowerCase(java.util.Locale.ROOT);
            // Product name takes priority over stale or broad category values.
            if (name.contains("kampas") || name.contains("brake pad") || name.contains("rem depan")) return "/images/catalog-brake-pads-hd.jpg";
            if (name.contains("cakram") || name.contains("disc brake")) return "/images/catalog-brake-disc-hd.jpg";
            if (name.contains("busi") || name.contains("spark") || name.contains("pengapian")) return "/images/catalog-spark-plugs-hd.jpg";
            if (name.contains("ball joint") || name.contains("tie rod") || name.contains("shock") || name.contains("absorber")) return "/images/catalog-shock-absorber-hd.jpg";
            if (name.contains("filter udara") || name.contains("air filter")) return "/images/catalog-air-filter-hd.jpg";
            if (name.contains("filter oli") || name.contains("oil filter") || name.contains("filter bensin") || name.contains("fuel filter")) return "/images/catalog-oil-filter-hd.jpg";
            if (name.contains("aki") || name.contains("accu") || name.contains("battery")) return "/images/catalog-battery-hd.jpg";
            if (name.contains("oli") || name.contains("pelumas") || name.contains("oil")) return "/images/catalog-engine-oil-hd.jpg";

            if (cat.contains("kaki-kaki") || cat.contains("suspensi")) return "/images/catalog-shock-absorber-hd.jpg";
            if (cat.contains("kelistrikan")) return "/images/catalog-battery-hd.jpg";
            if (cat.contains("pengapian")) return "/images/catalog-spark-plugs-hd.jpg";
            if (cat.contains("pengereman") || cat.contains("sistem rem")) return "/images/catalog-brake-pads-hd.jpg";
            if (cat.contains("filter")) return "/images/catalog-oil-filter-hd.jpg";
            if (cat.contains("oli") || cat.contains("pelumas")) return "/images/catalog-engine-oil-hd.jpg";
            return "/images/catalog-brake-disc-hd.jpg";
        }

        private BufferedImage loadPath(String path) {
            if (path == null || path.isBlank()) return null;
            try {
                File file = new File(path);
                if (file.isFile()) return ImageIO.read(file);
                String resource = path.startsWith("/") ? path : "/" + path;
                return loadResource(resource);
            } catch (Exception ignored) {
                return null;
            }
        }

        private BufferedImage loadResource(String path) {
            try {
                URL url = getClass().getResource(path);
                return url == null ? null : ImageIO.read(url);
            } catch (Exception ignored) {
                return null;
            }
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            int w = getWidth(), h = getHeight();
            Shape shape = new RoundRectangle2D.Double(0, 0, w, h, 16, 16);
            g2.setColor(new Color(248, 250, 252));
            g2.fill(shape);
            if (image != null && w > 0 && h > 0) {
                // Bundled HD demo assets include a safe margin and can fill the frame.
                // Customer-uploaded images use contain mode so no part of the product is cropped.
                double scale = cropSafeDemo
                        ? Math.max((double) (w - 16) / image.getWidth(), (double) (h - 14) / image.getHeight())
                        : Math.min((double) (w - 24) / image.getWidth(), (double) (h - 20) / image.getHeight());
                int iw = Math.max(1, (int) Math.round(image.getWidth() * scale));
                int ih = Math.max(1, (int) Math.round(image.getHeight() * scale));
                int x = (w - iw) / 2;
                int y = (h - ih) / 2;
                g2.drawImage(image, x, y, iw, ih, null);
            } else {
                g2.setColor(NAVY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
                g2.drawString("SPAREPART", 16, h / 2);
            }
            g2.setColor(new Color(225, 233, 242));
            g2.draw(shape);
            g2.dispose();
        }
    }

    /** Crisp vector trolley icon; avoids platform-dependent emoji glyphs in Swing. */
    public static final class CartIcon implements Icon {
        private final int size;
        public CartIcon(int size) { this.size = Math.max(16, size); }
        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
        @Override public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(BLUE);
            g.setStroke(new BasicStroke(Math.max(1.7f, size / 10f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int s = size;
            java.awt.geom.Path2D basket = new java.awt.geom.Path2D.Double();
            basket.moveTo(x + s * .12, y + s * .18);
            basket.lineTo(x + s * .27, y + s * .18);
            basket.lineTo(x + s * .39, y + s * .68);
            basket.lineTo(x + s * .79, y + s * .68);
            basket.lineTo(x + s * .90, y + s * .34);
            basket.lineTo(x + s * .34, y + s * .34);
            g.draw(basket);
            g.drawLine(x + (int)(s*.44), y + (int)(s*.44), x + (int)(s*.83), y + (int)(s*.44));
            g.fillOval(x + (int)(s*.40), y + (int)(s*.78), Math.max(3,s/7), Math.max(3,s/7));
            g.fillOval(x + (int)(s*.72), y + (int)(s*.78), Math.max(3,s/7), Math.max(3,s/7));
            g.dispose();
        }
    }

    /** Simple line icon for the account selector, independent of emoji fonts. */
    public static final class AccountIcon implements Icon {
        private final boolean buyer;
        private final int size;
        public AccountIcon(boolean buyer, int size) { this.buyer = buyer; this.size = Math.max(22, size); }
        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
        @Override public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(BLUE);
            g.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int s = size;
            if (buyer) {
                g.drawRoundRect(x+s/5, y+s/3, s*3/5, s/2, 6, 6);
                g.drawArc(x+s/3, y+s/8, s/3, s/2, 0, 180);
                g.drawLine(x+s/2, y+s/2, x+s/2, y+s*2/3);
            } else {
                g.drawLine(x+s/6, y+s/3, x+s/2, y+s/8);
                g.drawLine(x+s/2, y+s/8, x+s*5/6, y+s/3);
                g.drawRect(x+s/6, y+s/3, s*2/3, s/2);
                g.drawLine(x+s/6, y+s/2, x+s*5/6, y+s/2);
                g.drawRect(x+s*2/5, y+s/2, s/5, s/3);
            }
            g.dispose();
        }
    }



    /** Small animated cart button so the storefront header feels more alive. */
    public static final class AnimatedCartButton extends JButton {
        private final AnimatedCartIcon animatedIcon;
        private final Timer timer;

        public AnimatedCartButton(String text) {
            super(text);
            animatedIcon = new AnimatedCartIcon(18);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(NAVY);
            setBackground(WHITE);
            setFocusPainted(false);
            setFocusable(false);
            setRolloverEnabled(false);
            setMargin(new Insets(0, 0, 0, 0));
            setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(BORDER, 1, true), new EmptyBorder(9, 14, 9, 14)));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setOpaque(true);
            setContentAreaFilled(true);
            setIcon(animatedIcon);
            setIconTextGap(8);
            timer = new Timer(130, e -> {
                animatedIcon.advance();
                repaint();
            });
            timer.start();
        }

        @Override public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }
    }

    /** Animated vector cart icon; avoids platform-specific emoji or glyph rendering. */
    public static final class AnimatedCartIcon implements Icon {
        private final int size;
        private int frame;
        public AnimatedCartIcon(int size) { this.size = Math.max(16, size); }
        public void advance() { frame = (frame + 1) % 8; }
        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
        @Override public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.setColor(BLUE);
            float stroke = Math.max(1.7f, size / 10f);
            g.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int bob = (frame % 4 <= 1) ? 0 : 1;
            double rotation = Math.toRadians((frame % 8) * 15);
            int s = size;
            int ox = x;
            int oy = y + bob;

            g.drawLine(ox + (int)(s * .10), oy + (int)(s * .18), ox + (int)(s * .25), oy + (int)(s * .18));
            g.drawLine(ox + (int)(s * .25), oy + (int)(s * .18), ox + (int)(s * .34), oy + (int)(s * .60));

            java.awt.geom.Path2D basket = new java.awt.geom.Path2D.Double();
            basket.moveTo(ox + s * .32, oy + s * .30);
            basket.lineTo(ox + s * .84, oy + s * .30);
            basket.lineTo(ox + s * .76, oy + s * .63);
            basket.lineTo(ox + s * .40, oy + s * .63);
            basket.closePath();
            g.draw(basket);

            g.drawLine(ox + (int)(s * .44), oy + (int)(s * .36), ox + (int)(s * .44), oy + (int)(s * .57));
            g.drawLine(ox + (int)(s * .56), oy + (int)(s * .36), ox + (int)(s * .56), oy + (int)(s * .57));
            g.drawLine(ox + (int)(s * .68), oy + (int)(s * .36), ox + (int)(s * .68), oy + (int)(s * .57));

            paintWheel(g, ox + (int)(s * .46), oy + (int)(s * .79), Math.max(3, s / 9), rotation);
            paintWheel(g, ox + (int)(s * .72), oy + (int)(s * .79), Math.max(3, s / 9), rotation);
            g.dispose();
        }

        private void paintWheel(Graphics2D g, int cx, int cy, int r, double rotation) {
            g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2.0, r * 2.0));
            Graphics2D w = (Graphics2D) g.create();
            w.translate(cx, cy);
            w.rotate(rotation);
            w.drawLine(-r, 0, r, 0);
            w.drawLine(0, -r, 0, r);
            w.dispose();
        }
    }

    /** Minimal vector icon for feature cards. */
    public static final class FeatureIcon implements Icon {
        private final String kind;
        private final int size;
        public FeatureIcon(String kind, int size) {
            this.kind = kind == null ? "part" : kind;
            this.size = Math.max(16, size);
        }
        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
        @Override public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(BLUE);
            g.setStroke(new BasicStroke(Math.max(1.8f, size / 11f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int s = size;
            switch (kind) {
                case "mechanic" -> {
                    g.drawLine(x + s / 4, y + s * 3 / 4, x + s * 3 / 4, y + s / 4);
                    g.drawOval(x + s / 6, y + s * 2 / 3, s / 5, s / 5);
                    g.drawOval(x + s * 3 / 5, y + s / 7, s / 5, s / 5);
                    g.drawLine(x + s / 2, y + s / 2, x + s * 3 / 4, y + s / 4);
                }
                case "quality" -> {
                    java.awt.geom.Path2D shield = new java.awt.geom.Path2D.Double();
                    shield.moveTo(x + s * .50, y + s * .12);
                    shield.lineTo(x + s * .78, y + s * .22);
                    shield.lineTo(x + s * .74, y + s * .55);
                    shield.curveTo(x + s * .72, y + s * .72, x + s * .58, y + s * .86, x + s * .50, y + s * .90);
                    shield.curveTo(x + s * .42, y + s * .86, x + s * .28, y + s * .72, x + s * .26, y + s * .55);
                    shield.lineTo(x + s * .22, y + s * .22);
                    shield.closePath();
                    g.draw(shield);
                    g.drawLine(x + (int)(s * .35), y + (int)(s * .49), x + (int)(s * .46), y + (int)(s * .60));
                    g.drawLine(x + (int)(s * .46), y + (int)(s * .60), x + (int)(s * .66), y + (int)(s * .37));
                }
                case "schedule" -> {
                    g.drawRoundRect(x + s / 7, y + s / 5, s * 5 / 7, s * 4 / 6, 5, 5);
                    g.drawLine(x + s / 7, y + s / 3, x + s * 6 / 7, y + s / 3);
                    g.drawLine(x + s / 3, y + s / 8, x + s / 3, y + s / 4);
                    g.drawLine(x + s * 2 / 3, y + s / 8, x + s * 2 / 3, y + s / 4);
                    g.drawLine(x + s / 3, y + s / 2, x + s / 2, y + s / 2);
                    g.drawLine(x + s / 3, y + s * 2 / 3, x + s / 2, y + s * 2 / 3);
                }
                default -> {
                    int cell = Math.max(3, s / 5);
                    for (int row = 0; row < 2; row++) {
                        for (int col = 0; col < 2; col++) {
                            g.drawRoundRect(x + 2 + col * (cell + 3), y + 2 + row * (cell + 3), cell, cell, 3, 3);
                        }
                    }
                }
            }
            g.dispose();
        }
    }

    /** Clean list bullet used in service rows. */
    public static final class CheckBulletIcon implements Icon {
        private final int size;
        public CheckBulletIcon(int size) { this.size = Math.max(12, size); }
        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
        @Override public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(230, 244, 253));
            g.fillOval(x, y, size, size);
            g.setColor(BLUE);
            g.setStroke(new BasicStroke(Math.max(1.5f, size / 7f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(x + size / 4, y + size / 2, x + size / 2 - 1, y + size * 3 / 4 - 1);
            g.drawLine(x + size / 2 - 1, y + size * 3 / 4 - 1, x + size * 3 / 4, y + size / 4 + 1);
            g.dispose();
        }
    }

    private static final class CardPanel extends JPanel {
        private CardPanel() {
            setOpaque(false);
            setBackground(WHITE);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(WHITE);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 18, 18));
            g2.setColor(BORDER);
            g2.draw(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 18, 18));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
