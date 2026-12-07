package lfms.ui;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** حقل كلمة مرور مع أيقونة عين: الضغط عليها يُظهر كلمة المرور أو يُخفيها. */
public class PasswordInput extends JPanel {
    private final JPasswordField field = new JPasswordField();
    private final char hiddenEcho = field.getEchoChar();
    private boolean shown = false, hover = false;

    /**
     * ينشئ كائن PasswordInput.
     */
    public PasswordInput() {
        super(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(new RoundedBorder(10, 1, 1));
        setPreferredSize(new Dimension(300, 38));
        field.setBorder(new EmptyBorder(6, 12, 6, 6));
        field.setBackground(Color.WHITE);

        JComponent eye = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(40, 30); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                Icons.paint(shown ? "eye" : "eyeoff", g2, (getWidth() - 20) / 2.0, (getHeight() - 20) / 2.0, 20, hover ? Theme.PRIMARY : Theme.MUTED);
                g2.dispose();
            }
        };
        eye.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        eye.setToolTipText("إظهار / إخفاء كلمة المرور");
        eye.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                shown = !shown;
                field.setEchoChar(shown ? (char) 0 : hiddenEcho);
                eye.repaint();
                field.requestFocusInWindow();
            }
            @Override public void mouseEntered(MouseEvent e) { hover = true; eye.repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; eye.repaint(); }
        });
        add(field, BorderLayout.CENTER);
        add(eye, BorderLayout.LINE_END);
    }

    /**
     * يعيد password.
     *
     * @return قيمة password
     */
    public char[] getPassword() { return field.getPassword(); }
    /**
     * يضبط text.
     *
     * @param t النص أو النوع
     */
    public void setText(String t) { field.setText(t); }
    /**
     * يضيف action listener.
     *
     * @param l قيمة l
     */
    public void addActionListener(ActionListener l) { field.addActionListener(l); }
    /**
     * يتحقق مما إذا كان shown.
     *
     * @return true إن تحقق الشرط
     */
    public boolean isShown() { return shown; }
    /**
     * يعيد field.
     *
     * @return قيمة field
     */
    public JPasswordField getField() { return field; }
    @Override public boolean requestFocusInWindow() { return field.requestFocusInWindow(); }
}
