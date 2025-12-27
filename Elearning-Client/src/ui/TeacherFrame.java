package ui;

import model.User;
import remote.RemoteService;
import rmi.RmiClient;
import ui.tabs.teacher.TeacherAssignmentsPanel;
import ui.tabs.teacher.TeacherClassPanel;
import ui.tabs.teacher.TeacherSubmissionsPanel;
import ui.tabs.teacher.TeacherStatsPanel;
import ui.theme.AppTheme;
import ui.theme.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TeacherFrame extends JFrame {

    private final User teacher;

    public TeacherFrame(User teacher) {
        AppTheme.init();
        this.teacher = teacher;

        setTitle("Teacher - " + teacher.getUsername());
        setSize(1100, 670);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        getContentPane().setBackground(AppTheme.BG_APP);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(AppTheme.BG_CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0, AppTheme.BORDER),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setBackground(AppTheme.BG_CARD);

        JLabel title = new JLabel("Teacher Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(AppTheme.DARK);

        JLabel badge = new JLabel("@" + teacher.getUsername());
        badge.setOpaque(true);
        badge.setBackground(new Color(224, 231, 255));
        badge.setForeground(new Color(55, 48, 163));
        badge.setBorder(new EmptyBorder(6, 10, 6, 10));
        badge.setFont(new Font("Segoe UI", Font.BOLD, 12));

        left.add(title);
        left.add(badge);

        JButton btnLogout = UIStyles.danger("Đăng xuất");
        btnLogout.addActionListener(e -> logout());

        bar.add(left, BorderLayout.WEST);
        bar.add(btnLogout, BorderLayout.EAST);
        return bar;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(AppTheme.BG_APP);

        TeacherClassPanel tabClass = new TeacherClassPanel(teacher);
        TeacherAssignmentsPanel tabAssignments = new TeacherAssignmentsPanel(teacher);
        TeacherSubmissionsPanel tabSubmissions = new TeacherSubmissionsPanel(teacher);
        TeacherStatsPanel tabStats = new TeacherStatsPanel(teacher);

        tabClass.setOnClassChanged(tabAssignments::reloadClasses);
        tabAssignments.setOnAssignmentSelected(tabSubmissions::setSelectedAssignment);

        tabs.addTab("Lớp học", tabClass);
        tabs.addTab("Bài đã giao", tabAssignments);
        tabs.addTab("Bài nộp", tabSubmissions);
        tabs.addTab("Thống kê", tabStats);

        return tabs;
    }

    private void logout() {
        try {
            RemoteService service = RmiClient.getService();
            service.unregisterCallback(teacher.getId());
        } catch (Exception ignored) {}

        dispose();
        new LoginFrame().setVisible(true);
    }
}
