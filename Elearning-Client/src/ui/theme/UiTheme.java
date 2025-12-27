package ui.theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class UiTheme {

    public static final Color BG = new Color(245, 247, 255);
    public static final Color CARD = Color.WHITE;

    public static final Color PRIMARY = new Color(79, 70, 229);
    public static final Color PRIMARY_HOVER = new Color(67, 56, 202);

    public static final Color MUTED = new Color(107, 114, 128);
    public static final Color TEXT = new Color(17, 24, 39);
    public static final Color BORDER = new Color(229, 231, 235);

    public static final Color DANGER = new Color(239, 68, 68);
    public static final Color SUCCESS = new Color(16, 185, 129);

    public static final Font H1 = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font H2 = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font BASE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BASE_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    public static void applyGlobalLaf() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.gridColor", BORDER);
        } catch (Exception ignored) {}
    }

    public static JPanel screen() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG);
        return p;
    }

    public static JPanel page() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        return p;
    }

    public static JPanel card(int pad) {
        JPanel c = new JPanel();
        c.setBackground(CARD);
        c.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(18, BORDER),
                new EmptyBorder(pad, pad, pad, pad)
        ));
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        return c;
    }

    public static JPanel cardBorderLayout(int pad) {
        JPanel c = new JPanel(new BorderLayout(10, 10));
        c.setBackground(CARD);
        c.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(18, BORDER),
                new EmptyBorder(pad, pad, pad, pad)
        ));
        return c;
    }

    public static JLabel title(String s) {
        JLabel lb = new JLabel(s);
        lb.setFont(H1);
        lb.setForeground(TEXT);
        return lb;
    }

    public static JLabel subtitle(String s) {
        JLabel lb = new JLabel(s);
        lb.setFont(BASE);
        lb.setForeground(MUTED);
        return lb;
    }

    public static JLabel label(String s) {
        JLabel lb = new JLabel(s);
        lb.setFont(BASE);
        lb.setForeground(TEXT);
        return lb;
    }

    public static JTextField textField(int cols) {
        JTextField t = new JTextField(cols);
        t.setFont(BASE);
        t.setBorder(new RoundedBorder(12, BORDER));
        t.setBackground(Color.WHITE);
        return t;
    }

    public static JPasswordField passwordField(int cols) {
        JPasswordField t = new JPasswordField(cols);
        t.setFont(BASE);
        t.setBorder(new RoundedBorder(12, BORDER));
        t.setBackground(Color.WHITE);
        return t;
    }

    public static JTextArea textArea() {
        JTextArea a = new JTextArea();
        a.setFont(BASE);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(new EmptyBorder(8, 10, 8, 10));
        return a;
    }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BASE_BOLD);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(PRIMARY_HOVER); }
            @Override public void mouseExited(MouseEvent e) { b.setBackground(PRIMARY); }
        });
        return b;
    }

    public static JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BASE_BOLD);
        b.setBackground(Color.WHITE);
        b.setForeground(PRIMARY);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(14, BORDER),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BASE_BOLD);
        b.setBackground(DANGER);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(new RoundedBorder(16, BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(BASE);
        table.getTableHeader().setFont(BASE_BOLD);
        table.getTableHeader().setBackground(new Color(243, 244, 246));
        table.getTableHeader().setForeground(TEXT);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(224, 231, 255));
    }
}
