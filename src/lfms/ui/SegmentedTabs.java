package lfms.ui;

import java.awt.*;
import javax.swing.*;

/** تبويبات حديثة على شكل أزرار (بديل JTabbedPane): تبديل بين عدة محتويات عبر CardLayout. */
public class SegmentedTabs extends JPanel {
    /**
     * ينشئ كائن SegmentedTabs.
     *
     * @param names قيمة names
     * @param pages قيمة pages
     */
    public SegmentedTabs(String[] names, JComponent[] pages) {
        super(new BorderLayout(0, 0));
        setOpaque(false);
        CardLayout cl = new CardLayout();
        JPanel body = new JPanel(cl);
        body.setOpaque(false);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createEmptyBorder(12, 14, 10, 14));
        JButton[] btns = new JButton[names.length];
        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            btns[i] = new JButton(names[i]);
            body.add(pages[i], "p" + i);
            btns[i].addActionListener(e -> {
                cl.show(body, "p" + idx);
                for (int k = 0; k < btns.length; k++) btns[k].putClientProperty("style", k == idx ? "primary" : "ghost");
                bar.repaint();
            });
            bar.add(btns[i]);
        }
        for (int k = 0; k < btns.length; k++) btns[k].putClientProperty("style", k == 0 ? "primary" : "ghost");
        add(bar, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }
}
