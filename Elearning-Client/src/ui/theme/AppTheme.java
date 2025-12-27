package ui.theme;

import javax.swing.*;
import java.awt.*;

public class AppTheme {

   
    public static final Color BG_APP = new Color(245, 247, 255);
    public static final Color BG_CARD = Color.WHITE;

    public static final Color PRIMARY = new Color(37, 99, 235);      // blue
    public static final Color SUCCESS = new Color(22, 163, 74);      // green
    public static final Color WARNING = new Color(245, 158, 11);     // orange
    public static final Color DANGER  = new Color(220, 38, 38);      // red
    public static final Color PURPLE  = new Color(124, 58, 237);     // purple
    public static final Color DARK    = new Color(15, 23, 42);       // slate-900

    public static final Color MUTED_TEXT = new Color(100, 116, 139); // slate-500
    public static final Color BORDER = new Color(226, 232, 240);     // slate-200

    private static boolean inited = false;

    public static void init() {
        if (inited) return;
        inited = true;

        try {
           
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        Font uiFont = new Font("Segoe UI", Font.PLAIN, 13);

        UIManager.put("defaultFont", uiFont);

        // Panel backgrounds
        UIManager.put("Panel.background", BG_APP);
        UIManager.put("TabbedPane.background", BG_APP);

        // Table
        UIManager.put("Table.font", uiFont);
        UIManager.put("TableHeader.font", uiFont.deriveFont(Font.BOLD, 13f));
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.gridColor", BORDER);

        // Text fields
        UIManager.put("TextField.font", uiFont);
        UIManager.put("PasswordField.font", uiFont);
        UIManager.put("TextArea.font", uiFont);

        // Labels
        UIManager.put("Label.font", uiFont);

        // Buttons (global default)
        UIManager.put("Button.font", uiFont.deriveFont(Font.BOLD, 13f));
        UIManager.put("Button.background", PRIMARY);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
    }
}
