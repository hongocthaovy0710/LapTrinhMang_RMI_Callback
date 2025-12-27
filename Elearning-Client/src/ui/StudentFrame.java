package ui;

import model.Assignment;
import model.ClassRoom;
import model.User;
import remote.RemoteService;
import rmi.RmiClient;
import ui.tabs.student.StudentAssignmentsPanel;
import ui.tabs.student.StudentClassPanel;
import ui.tabs.student.StudentSubmitPanel;
import ui.theme.AppTheme;
import ui.theme.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class StudentFrame extends JFrame {

    private final User student;

    public StudentFrame(User student) {
        AppTheme.init();
        this.student = student;

        setTitle("Student - " + student.getUsername());
        setSize(1100, 670);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppTheme.BG_APP);

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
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

        JLabel title = new JLabel("Student Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(AppTheme.DARK);

        JLabel badge = new JLabel("@" + student.getUsername());
        badge.setOpaque(true);
        badge.setBackground(new Color(220, 252, 231));
        badge.setForeground(new Color(22, 101, 52));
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

        StudentClassPanel tabClass = new StudentClassPanel(student);
        StudentAssignmentsPanel tabAssignments = new StudentAssignmentsPanel(student);
        StudentSubmitPanel tabSubmit = new StudentSubmitPanel(student);

        tabClass.setOnClassSelected((ClassRoom selected) -> {
            tabAssignments.setSelectedClass(selected);
            tabs.setSelectedIndex(1);
        });

        tabAssignments.setOnAssignmentSelected((Assignment a) -> {
            if (a != null) tabSubmit.setSelectedAssignment(a.getId());
            tabs.setSelectedIndex(2);
        });

        tabs.addTab("Lớp học", tabClass);
        tabs.addTab("Bài tập", tabAssignments);
        tabs.addTab("Nộp bài", tabSubmit);

        return tabs;
    }

    private void logout() {
        try {
            RemoteService service = RmiClient.getService();
            service.unregisterCallback(student.getId());
        } catch (Exception ignored) {}

        dispose();
        new LoginFrame().setVisible(true);
    }
}
