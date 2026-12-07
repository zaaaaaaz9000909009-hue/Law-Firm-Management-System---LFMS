package lfms.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import lfms.model.User;

/** الشريط الجانبي: الشعار + قائمة التنقل + بطاقة المستخدم وزر الخروج. */
public class Sidebar extends JPanel {
    public static class Item {
        final String key, label, icon;
        public Item(String key, String label, String icon) { this.key = key; this.label = label; this.icon = icon; }
    }

    private final List<NavButton> buttons = new ArrayList<>();

    /**
     * ينشئ كائن Sidebar.
     *
     * @param user المستخدم
     * @param items العناصر
     * @param onSelect ما يُنفَّذ عند الاختيار
     * @param onLogout ما يُنفَّذ عند تسجيل الخروج
     */
    public Sidebar(User user, List<Item> items, Consumer<String> onSelect, Runnable onLogout) {
        setLayout(new BorderLayout());
        setOpaque(false);
        setPreferredSize(new Dimension(250, 100));

        // الشعار
        JComponent logo = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(250, 88); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                boolean ltr = getComponentOrientation().isLeftToRight();
                int ix = ltr ? 22 : getWidth() - 22 - 46;
                g2.setColor(Theme.GOLD);
                g2.fillRoundRect(ix, 21, 46, 46, 14, 14);
                Icons.paint("scale", g2, ix + 9, 30, 28, Theme.NAVY_DARK);
                g2.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 17));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                String t = "مكتب المحاماة";
                int tx = ltr ? ix + 58 : ix - 12 - fm.stringWidth(t);
                g2.drawString(t, tx, 42);
                g2.setFont(Theme.SMALL);
                g2.setColor(Theme.GOLD);
                String s = "Law Firm System";
                g2.drawString(s, ltr ? tx : tx + fm.stringWidth(t) - g2.getFontMetrics().stringWidth(s), 60);
                g2.dispose();
            }
        };

        JPanel nav = new TrackingPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        for (Item it : items) {
            NavButton b = new NavButton(it.label, it.icon, () -> { select(it.key); onSelect.accept(it.key); });
            b.key = it.key;
            buttons.add(b);
            nav.add(b);
            nav.add(Box.createVerticalStrut(2));
        }

        // بطاقة المستخدم
        JComponent me = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(220, 60); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                boolean ltr = getComponentOrientation().isLeftToRight();
                int ax = ltr ? 4 : getWidth() - 4 - 42;
                g2.setColor(Theme.GOLD);
                g2.fillOval(ax, 9, 42, 42);
                g2.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 18));
                g2.setColor(Theme.NAVY_DARK);
                String ch = user.getFullName().isEmpty() ? "?" : user.getFullName().substring(user.getFullName().startsWith("أ. ") ? 3 : 0, user.getFullName().startsWith("أ. ") ? 4 : 1);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(ch, ax + (42 - fm.stringWidth(ch)) / 2, 36);
                g2.setFont(Theme.BOLD);
                g2.setColor(Color.WHITE);
                String n = fit(user.getFullName(), g2.getFontMetrics(), 140);
                int tx = ltr ? ax + 54 : ax - 12 - g2.getFontMetrics().stringWidth(n);
                g2.drawString(n, tx, 28);
                g2.setFont(Theme.SMALL);
                g2.setColor(new Color(0xA9BCD6));
                String rl = user.getRole().toString();
                String r = fit((rl.contains(" (") ? rl.substring(0, rl.indexOf(" (")) : rl) + "  •  " + user.getUsername(), g2.getFontMetrics(), 150);
                g2.drawString(r, ltr ? tx : ax - 12 - g2.getFontMetrics().stringWidth(r), 46);
                g2.dispose();
            }
        };
        JButton logout = new JButton("تسجيل الخروج");
        logout.putClientProperty("style", "light");
        logout.addActionListener(e -> onLogout.run());
        JPanel foot = new JPanel(new BorderLayout(0, 8));
        foot.setOpaque(false);
        foot.setBorder(BorderFactory.createEmptyBorder(8, 18, 14, 18));
        foot.add(me, BorderLayout.NORTH);
        foot.add(logout, BorderLayout.SOUTH);

        add(logo, BorderLayout.NORTH);
        JScrollPane navScroll = new JScrollPane(nav, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        navScroll.setBorder(BorderFactory.createEmptyBorder());
        navScroll.setOpaque(false);
        navScroll.getViewport().setOpaque(false);
        add(navScroll, BorderLayout.CENTER);
        add(foot, BorderLayout.SOUTH);
    }

    private static String fit(String s, FontMetrics fm, int max) {
        while (s.length() > 3 && fm.stringWidth(s) > max) s = s.substring(0, s.length() - 1);
        return s;
    }

    /**
     * يحدد.
     *
     * @param key المفتاح أو الاسم
     */
    public void select(String key) { for (NavButton b : buttons) b.setSelected(key.equals(b.key)); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, Theme.NAVY_DARK, 0, getHeight(), Theme.NAVY));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }

    /** زر تنقل مرسوم بالكود: أيقونة + نص + شريط ذهبي للعنصر المحدد */
    private static class NavButton extends JComponent {
        final String text, icon;
        String key;
        boolean selected, hover;

        NavButton(String text, String icon, Runnable action) {
            this.text = text; this.icon = icon;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(200, 42));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { action.run(); }
            });
        }

        void setSelected(boolean s) { selected = s; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.g2(g);
            int w = getWidth(), h = getHeight();
            boolean ltr = getComponentOrientation().isLeftToRight();
            if (selected || hover) {
                g2.setColor(Theme.alpha(Color.WHITE, selected ? 30 : 14));
                g2.fillRoundRect(0, 2, w, h - 4, 14, 14);
            }
            if (selected) {
                g2.setColor(Theme.GOLD);
                g2.fillRoundRect(ltr ? 0 : w - 4, 12, 4, h - 24, 4, 4);
            }
            Color c = selected ? Color.WHITE : new Color(0xB4C4DC);
            Icons.paint(icon, g2, ltr ? 16 : w - 16 - 22, (h - 22) / 2.0, 22, selected ? Theme.GOLD : c);
            g2.setFont(selected ? Theme.BOLD : Theme.FONT);
            g2.setColor(c);
            FontMetrics fm = g2.getFontMetrics();
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, ltr ? 48 : w - 48 - fm.stringWidth(text), ty);
            g2.dispose();
        }
    }
}
