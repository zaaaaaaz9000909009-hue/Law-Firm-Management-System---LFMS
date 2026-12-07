package lfms.ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.beans.PropertyChangeEvent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;

/** نظام التصميم: الألوان والخطوط وتهيئة شكل كل مكونات Swing (يُنفَّذ مرة واحدة عند بدء البرنامج). */
public final class Theme {
    private Theme() { }

    // الألوان الأساسية (كحلي + ذهبي = هوية مكتب محاماة)
    public static final Color NAVY_DARK = new Color(0x0B1F3A);
    public static final Color NAVY = new Color(0x13315C);
    public static final Color PRIMARY = new Color(0x1F4E8C);
    public static final Color PRIMARY_HOVER = new Color(0x2A62A8);
    public static final Color PRIMARY_DARK = new Color(0x173B6B);
    public static final Color GOLD = new Color(0xC9A24B);
    public static final Color GOLD_HOVER = new Color(0xD8B35E);
    public static final Color GOLD_DARK = new Color(0xA8832F);

    public static final Color BG = new Color(0xF3F6FB);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color BORDER_DARK = new Color(0xCBD5E1);
    public static final Color DIVIDER = new Color(0xEDF1F7);
    public static final Color ZEBRA = new Color(0xF8FAFD);
    public static final Color SELECT = new Color(0xE6EEFB);
    public static final Color TEXT = new Color(0x1E293B);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color LABEL = new Color(0x475569);

    // ألوان الحالات (لون النص + لون الخلفية الفاتحة)
    public static final Color SUCCESS = new Color(0x15803D), SUCCESS_BG = new Color(0xDCFCE7);
    public static final Color DANGER = new Color(0xDC2626), DANGER_BG = new Color(0xFEE2E2);
    public static final Color WARNING = new Color(0xB45309), WARNING_BG = new Color(0xFEF3C7);
    public static final Color INFO = new Color(0x1D4ED8), INFO_BG = new Color(0xDBEAFE);
    public static final Color PURPLE = new Color(0x6D28D9), PURPLE_BG = new Color(0xEDE9FE);
    public static final Color GRAY = new Color(0x475569), GRAY_BG = new Color(0xE2E8F0);

    public static final String FONT_NAME = pickFont();
    public static final Font FONT = new Font(FONT_NAME, Font.PLAIN, 13);
    public static final Font BOLD = new Font(FONT_NAME, Font.BOLD, 13);
    public static final Font SMALL = new Font(FONT_NAME, Font.PLAIN, 12);
    public static final Font SMALL_BOLD = new Font(FONT_NAME, Font.BOLD, 12);
    public static final Font H1 = new Font(FONT_NAME, Font.BOLD, 24);
    public static final Font H2 = new Font(FONT_NAME, Font.BOLD, 16);

    private static String pickFont() {
        Set<String> names = new HashSet<>(Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Segoe UI", "Tahoma", "Arial"}) if (names.contains(f)) return f;
        return "Dialog";
    }

    // ---------- أدوات رسم مشتركة ----------
    /**
     * ينفّذ العملية: g2.
     *
     * @param g سياق الرسم
     * @return نتيجة العملية
     */
    public static Graphics2D g2(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    /**
     * ينفّذ العملية: alpha.
     *
     * @param c الكائن المطلوب
     * @param a المعامل الأول
     * @return نتيجة العملية
     */
    public static Color alpha(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), a); }

    /**
     * ظل ناعم حول مستطيل مدوّر
     *
     * @param g سياق الرسم
     * @param x الإحداثي الأفقي
     * @param y الإحداثي الرأسي
     * @param w العرض
     * @param h الارتفاع
     * @param arc قيمة arc
     * @param size الحجم
     */
    public static void shadow(Graphics2D g, int x, int y, int w, int h, int arc, int size) {
        for (int i = size; i > 0; i--) {
            g.setColor(new Color(15, 23, 42, 5));
            g.fill(new RoundRectangle2D.Float(x - i, y - i + 2, w + 2 * i, h + 2 * i, arc + i * 2, arc + i * 2));
        }
    }

    // ---------- تهيئة المظهر العام ----------
    /**
     * ينفّذ العملية: install.
     */
    public static void install() {
        try {
            MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme());
            UIManager.setLookAndFeel(MetalLookAndFeel.class.getName());
        } catch (Exception ignored) { }

        register("ButtonUI", ModernButtonUI.class);
        register("ComboBoxUI", ModernComboBoxUI.class);
        register("ScrollBarUI", ModernScrollBarUI.class);

        for (String k : new String[]{"Button", "Label", "TextField", "PasswordField", "TextArea", "ComboBox", "List", "Table",
                "TableHeader", "CheckBox", "RadioButton", "Spinner", "FormattedTextField", "ToolTip", "OptionPane", "Menu", "MenuItem"})
            UIManager.put(k + ".font", new FontUIResource(FONT));

        UIManager.put("Panel.background", BG);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("CheckBox.background", Color.WHITE);
        UIManager.put("CheckBox.foreground", TEXT);
        UIManager.put("Viewport.background", Color.WHITE);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("ScrollPane.background", Color.WHITE);
        for (String k : new String[]{"TextField", "PasswordField", "FormattedTextField", "TextArea", "Spinner", "ComboBox", "List"}) {
            UIManager.put(k + ".background", Color.WHITE);
            UIManager.put(k + ".foreground", TEXT);
            UIManager.put(k + ".selectionBackground", new Color(0xBFD4F5));
            UIManager.put(k + ".selectionForeground", TEXT);
            UIManager.put(k + ".caretForeground", PRIMARY);
        }
        UIManager.put("List.selectionBackground", SELECT);
        UIManager.put("TextField.border", new RoundedBorder(10, 7, 12));
        UIManager.put("PasswordField.border", new RoundedBorder(10, 7, 12));
        UIManager.put("TextArea.border", BorderFactory.createEmptyBorder(6, 8, 6, 8));
        UIManager.put("ToolTip.background", NAVY_DARK);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(5, 8, 5, 8));

        // إعادة رسم الحقل عند اكتساب/فقدان التركيز ليتغير لون إطاره
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addPropertyChangeListener("permanentFocusOwner",
                (PropertyChangeEvent e) -> { repaintField(e.getOldValue()); repaintField(e.getNewValue()); });
    }

    private static void register(String key, Class<?> cls) {
        UIManager.put(key, cls.getName());
        UIManager.put(cls.getName(), cls);
    }

    private static void repaintField(Object o) {
        Component c = o instanceof Component ? (Component) o : null;
        while (c != null) {
            if (c instanceof JComponent && ((JComponent) c).getBorder() instanceof RoundedBorder) { c.repaint(); return; }
            c = c.getParent();
        }
    }
}
