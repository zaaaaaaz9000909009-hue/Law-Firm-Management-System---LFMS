package lfms.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/** أيقونات متجهة (Vector) مرسومة بالكود، فلا نحتاج ملفات صور وتبقى حادة بأي حجم. */
public final class Icons {
    private Icons() { }

    private static void rr(Graphics2D g, double x, double y, double w, double h, double a) { g.draw(new RoundRectangle2D.Double(x, y, w, h, a, a)); }
    private static void ln(Graphics2D g, double a, double b, double c, double d) { g.draw(new Line2D.Double(a, b, c, d)); }
    private static void dot(Graphics2D g, double x, double y) { g.fill(new Ellipse2D.Double(x - 1.2, y - 1.2, 2.4, 2.4)); }

    /**
     * الرسم داخل مربع 24×24 يُكبَّر إلى الحجم المطلوب
     *
     * @param name الاسم
     * @param g0 قيمة g0
     * @param x الإحداثي الأفقي
     * @param y الإحداثي الرأسي
     * @param size الحجم
     * @param color اللون
     */
    public static void paint(String name, Graphics2D g0, double x, double y, double size, Color color) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        g.scale(size / 24.0, size / 24.0);
        g.setColor(color);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D p = new Path2D.Double();
        switch (name) {
            case "dashboard": rr(g, 3, 3, 7, 9, 2); rr(g, 14, 3, 7, 5, 2); rr(g, 3, 15, 7, 6, 2); rr(g, 14, 11, 7, 10, 2); break;
            case "clients":
                g.draw(new Ellipse2D.Double(5.5, 3.5, 7, 7));
                p.moveTo(2.5, 21); p.curveTo(2.5, 16, 6, 13.5, 9, 13.5); p.curveTo(12, 13.5, 15.5, 16, 15.5, 21); g.draw(p);
                p = new Path2D.Double(); p.moveTo(15.5, 4.2); p.curveTo(18.5, 4.2, 19.5, 8.5, 16.5, 9.8); g.draw(p);
                p = new Path2D.Double(); p.moveTo(18, 14); p.curveTo(20.5, 14.8, 21.5, 17, 21.5, 21); g.draw(p); break;
            case "cases":
                rr(g, 3, 8, 18, 12, 3);
                p.moveTo(9, 8); p.lineTo(9, 5.5); p.quadTo(9, 4.5, 10, 4.5); p.lineTo(14, 4.5); p.quadTo(15, 4.5, 15, 5.5); p.lineTo(15, 8); g.draw(p);
                ln(g, 3, 13.5, 21, 13.5); break;
            case "sessions": rr(g, 3, 5, 18, 16, 3); ln(g, 3, 10, 21, 10); ln(g, 8, 3, 8, 7); ln(g, 16, 3, 16, 7); dot(g, 8, 15); dot(g, 12, 15); dot(g, 16, 15); break;
            case "documents":
                p.moveTo(3, 7); p.quadTo(3, 5.5, 4.5, 5.5); p.lineTo(9.5, 5.5); p.lineTo(11.5, 8); p.lineTo(19.5, 8);
                p.quadTo(21, 8, 21, 9.5); p.lineTo(21, 18); p.quadTo(21, 19.5, 19.5, 19.5); p.lineTo(4.5, 19.5); p.quadTo(3, 19.5, 3, 18); p.closePath(); g.draw(p); break;
            case "billing": rr(g, 2, 6, 20, 12, 3); g.draw(new Ellipse2D.Double(9, 9, 6, 6)); dot(g, 5.5, 12); dot(g, 18.5, 12); break;
            case "reports": ln(g, 6, 20, 6, 12); ln(g, 12, 20, 12, 5); ln(g, 18, 20, 18, 9); break;
            case "users":
                p.moveTo(12, 3); p.lineTo(19.5, 6); p.lineTo(19.5, 12); p.curveTo(19.5, 16.5, 16, 19.5, 12, 21); p.curveTo(8, 19.5, 4.5, 16.5, 4.5, 12); p.lineTo(4.5, 6); p.closePath(); g.draw(p);
                p = new Path2D.Double(); p.moveTo(8.5, 12); p.lineTo(11, 14.5); p.lineTo(15.5, 9.5); g.draw(p); break;
            case "logout":
                p.moveTo(10, 4); p.lineTo(5.5, 4); p.quadTo(4.5, 4, 4.5, 5); p.lineTo(4.5, 19); p.quadTo(4.5, 20, 5.5, 20); p.lineTo(10, 20); g.draw(p);
                ln(g, 9, 12, 20, 12); p = new Path2D.Double(); p.moveTo(16, 8); p.lineTo(20, 12); p.lineTo(16, 16); g.draw(p); break;
            case "search": g.draw(new Ellipse2D.Double(4, 4, 12, 12)); ln(g, 14, 14, 20, 20); break;
            case "scale":
                ln(g, 12, 5, 12, 20); ln(g, 7, 20, 17, 20); ln(g, 4, 7, 20, 7); g.draw(new Ellipse2D.Double(10.8, 2.2, 2.4, 2.4));
                ln(g, 4, 7, 1.5, 14); ln(g, 4, 7, 6.5, 14); ln(g, 20, 7, 17.5, 14); ln(g, 20, 7, 22.5, 14);
                p.moveTo(1.5, 14); p.quadTo(4, 18, 6.5, 14); p.closePath(); g.draw(p);
                p = new Path2D.Double(); p.moveTo(17.5, 14); p.quadTo(20, 18, 22.5, 14); p.closePath(); g.draw(p); break;
            case "eye": case "eyeoff":
                p.moveTo(2, 12); p.curveTo(5, 5.5, 19, 5.5, 22, 12); p.curveTo(19, 18.5, 5, 18.5, 2, 12); p.closePath(); g.draw(p);
                g.draw(new Ellipse2D.Double(9, 9, 6, 6));
                if (name.equals("eyeoff")) ln(g, 4, 20, 20, 4);
                break;
            case "key":
                g.draw(new Ellipse2D.Double(3, 9, 8, 8)); ln(g, 11, 13, 21, 13); ln(g, 17, 13, 17, 17); ln(g, 21, 13, 21, 16); break;
            case "backup":
                g.draw(new Ellipse2D.Double(5, 3, 14, 5)); ln(g, 5, 5.5, 5, 18.5); ln(g, 19, 5.5, 19, 18.5);
                p.moveTo(5, 12); p.quadTo(12, 16, 19, 12); g.draw(p);
                p = new Path2D.Double(); p.moveTo(5, 18.5); p.quadTo(12, 23, 19, 18.5); g.draw(p); break;
            case "check": p.moveTo(5, 12.5); p.lineTo(10, 17.5); p.lineTo(19, 7); g.draw(p); break;
            case "info": g.draw(new Ellipse2D.Double(3, 3, 18, 18)); ln(g, 12, 11, 12, 17); dot(g, 12, 7.6); break;
            case "alert": g.draw(new Ellipse2D.Double(3, 3, 18, 18)); ln(g, 12, 7, 12, 13); dot(g, 12, 16.6); break;
            case "help": g.draw(new Ellipse2D.Double(3, 3, 18, 18)); p.moveTo(9.5, 9.5); p.curveTo(9.5, 6.5, 14.5, 6.5, 14.5, 9.5); p.curveTo(14.5, 11.5, 12, 11.5, 12, 14); g.draw(p); dot(g, 12, 17); break;
            default: break;
        }
        g.dispose();
    }

    /**
     * أيقونة التطبيق (للنوافذ وشريط المهام)
     *
     * @param name الاسم
     * @param size الحجم
     * @param fg قيمة fg
     * @param bg قيمة bg
     * @return نتيجة العملية
     */
    public static BufferedImage image(String name, int size, Color fg, Color bg) {
        BufferedImage im = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = Theme.g2(im.getGraphics());
        g.setColor(bg);
        g.fillRoundRect(0, 0, size, size, size / 4, size / 4);
        paint(name, g, size * 0.18, size * 0.18, size * 0.64, fg);
        g.dispose();
        return im;
    }
}
