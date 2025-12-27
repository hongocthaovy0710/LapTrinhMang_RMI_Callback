package ui.theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class UIStyles {

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(AppTheme.BG_CARD);
        p.setBorder(new LineBorder(AppTheme.BORDER, 1, true));
        return p;
    }

    public static JPanel cardLayout(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(AppTheme.BG_CARD);
        p.setBorder(new LineBorder(AppTheme.BORDER, 1, true));
        return p;
    }

    public static JLabel h1(String text) {
        JLabel lb = new JLabel(text);
        lb.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lb.setForeground(AppTheme.DARK);
        return lb;
    }

    public static JLabel h2(String text) {
        JLabel lb = new JLabel(text);
        lb.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lb.setForeground(AppTheme.DARK);
        return lb;
    }

    public static JLabel muted(String text) {
        JLabel lb = new JLabel(text);
        lb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lb.setForeground(AppTheme.MUTED_TEXT);
        return lb;
    }

    public static JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10, 14, 10, 14));
        return b;
    }

    public static JButton primary(String text) { return btn(text, AppTheme.PRIMARY); }
    public static JButton success(String text) { return btn(text, AppTheme.SUCCESS); }
    public static JButton warning(String text) { return btn(text, AppTheme.WARNING); }
    public static JButton danger(String text)  { return btn(text, AppTheme.DANGER); }
    public static JButton purple(String text)  { return btn(text, AppTheme.PURPLE); }

    public static void setEnabledStyle(JButton b, boolean enabled) {
        b.setEnabled(enabled);
        if (enabled) {
            // giữ nguyên màu background đã set
            b.setForeground(Color.WHITE);
        } else {
            b.setBackground(new Color(148, 163, 184)); // slate-400
            b.setForeground(Color.WHITE);
        }
    }
}
