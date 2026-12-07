package lfms.ui;

import java.awt.*;
import java.util.function.IntConsumer;
import javax.swing.*;

/** نوافذ الرسائل الحديثة (معلومة / نجاح / خطأ / تأكيد) بدلاً من JOptionPane. */
public final class Dialogs {
    private Dialogs() { }

    public enum Kind {
        INFO("info", Theme.INFO, Theme.INFO_BG), SUCCESS("check", Theme.SUCCESS, Theme.SUCCESS_BG),
        ERROR("alert", Theme.DANGER, Theme.DANGER_BG), QUESTION("help", Theme.WARNING, Theme.WARNING_BG);
        final String icon; final Color fg, bg;
        Kind(String icon, Color fg, Color bg) { this.icon = icon; this.fg = fg; this.bg = bg; }
    }

    /**
     * يعرض الرسالة ويرجع رقم الزر المضغوط (0 = الأول)
     *
     * @param parent النافذة أو المكوّن الأب
     * @param kind قيمة kind
     * @param title العنوان
     * @param message الرسالة
     * @param buttons قيمة buttons
     * @return نتيجة العملية
     */
    public static int show(Component parent, Kind kind, String title, String message, String... buttons) {
        final int[] result = {-1};
        JDialog dlg = new JDialog(UI.window(parent), title, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setContentPane(content(kind, message, buttons, i -> { result[0] = i; dlg.dispose(); }));
        dlg.pack();
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(UI.window(parent));
        dlg.applyComponentOrientation(UI.RTL);
        dlg.setVisible(true);
        return result[0];
    }

    /** بناء محتوى النافذة (منفصل ليسهل اختباره) */
    static JPanel content(Kind kind, String message, String[] buttons, IntConsumer onClick) {
        JPanel root = new JPanel(new BorderLayout(16, 0));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(24, 24, 18, 24));

        JComponent bubble = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(52, 52); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                g2.setColor(kind.bg);
                g2.fillOval(0, 0, 52, 52);
                Icons.paint(kind.icon, g2, 13, 13, 26, kind.fg);
                g2.dispose();
            }
        };
        JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        iconWrap.setOpaque(false);
        iconWrap.add(bubble);

        String html = "<html><body dir='rtl' style='width:300px'>" + message.replace("&", "&amp;").replace("<", "&lt;").replace("\n", "<br>") + "</body></html>";
        JLabel msg = new JLabel(html);
        msg.setFont(Theme.FONT);
        msg.setForeground(Theme.TEXT);
        msg.setVerticalAlignment(SwingConstants.TOP);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        btns.setOpaque(false);
        btns.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        for (int i = 0; i < buttons.length; i++) {
            JButton b = new JButton(buttons[i]);
            b.putClientProperty("style", i == 0 ? (kind == Kind.ERROR ? "danger" : "primary") : "secondary");
            final int idx = i;
            b.addActionListener(e -> onClick.accept(idx));
            btns.add(b);
        }
        root.add(iconWrap, BorderLayout.LINE_START);
        root.add(msg, BorderLayout.CENTER);
        root.add(btns, BorderLayout.SOUTH);
        return root;
    }
}
