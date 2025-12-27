package ui.tabs.teacher;

import model.ClassRoom;
import model.User;
import remote.RemoteService;
import rmi.RmiClient;
import ui.theme.AppTheme;
import ui.theme.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class TeacherClassPanel extends JPanel {

    private final User teacher;

    private JTable table;
    private DefaultTableModel model;

    private final List<ClassRoom> classList = new ArrayList<>();
    private Runnable onClassChanged;

    private JButton btnViewStudents;

    public TeacherClassPanel(User teacher) {
        this.teacher = teacher;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(AppTheme.BG_APP);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);

        load();
    }

    public void setOnClassChanged(Runnable r) {
        this.onClassChanged = r;
    }

    private JPanel buildHeader() {
        JPanel card = UIStyles.cardLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));

        JPanel left = new JPanel();
        left.setBackground(AppTheme.BG_CARD);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel h = UIStyles.h2("Quản lý lớp học");
        JLabel sub = UIStyles.muted("Tạo lớp, refresh, xem danh sách sinh viên.");

        left.add(h);
        left.add(Box.createVerticalStrut(4));
        left.add(sub);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(AppTheme.BG_CARD);

        JButton btnCreate = UIStyles.success("Tạo lớp");
        JButton btnRefresh = UIStyles.primary("Refresh");

        btnViewStudents = UIStyles.purple("Xem SV");
        UIStyles.setEnabledStyle(btnViewStudents, false);

        btnCreate.addActionListener(e -> createClass());
        btnRefresh.addActionListener(e -> load());
        btnViewStudents.addActionListener(e -> openSelectedClassStudents());

        right.add(btnCreate);
        right.add(btnRefresh);
        right.add(btnViewStudents);

        card.add(left, BorderLayout.WEST);
        card.add(right, BorderLayout.EAST);

        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = UIStyles.cardLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel hint = UIStyles.muted("Tip: tạo lớp xong copy Class Code gửi sinh viên join.");
        hint.setBorder(new EmptyBorder(0, 0, 10, 0));
        card.add(hint, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID", "Tên lớp", "Class Code", "Số SV"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // ẩn ID
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        table.getColumnModel().getColumn(2).setPreferredWidth(170);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            UIStyles.setEnabledStyle(btnViewStudents, table.getSelectedRow() >= 0);
        });

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    openSelectedClassStudents();
                }
            }
        });

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private void load() {
        try {
            RemoteService service = RmiClient.getService();
            List<ClassRoom> list = service.getClassesByTeacher(teacher.getId());

            classList.clear();
            classList.addAll(list);

            model.setRowCount(0);
            for (ClassRoom c : list) {
                model.addRow(new Object[]{c.getId(), c.getName(), c.getClassCode(), c.getStudentCount()});
            }

            UIStyles.setEnabledStyle(btnViewStudents, false);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải lớp: " + e.getMessage());
        }
    }

    private ClassRoom getSelectedClassRoom() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        if (row >= classList.size()) return null;
        return classList.get(row);
    }

    private void openSelectedClassStudents() {
        ClassRoom c = getSelectedClassRoom();
        if (c == null) {
            JOptionPane.showMessageDialog(this, "Chọn 1 lớp trước đã");
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        ClassStudentsDialog dialog = new ClassStudentsDialog(owner, c);
        dialog.setVisible(true);
    }

    private void createClass() {
        String name = JOptionPane.showInputDialog(this, "Nhập tên lớp:");
        if (name == null) return;

        name = name.trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên lớp không được rỗng");
            return;
        }

        try {
            RemoteService service = RmiClient.getService();
            ClassRoom created = service.createClass(teacher.getId(), name);

            JOptionPane.showMessageDialog(this, "Tạo lớp thành công ✅\nClass Code: " + created.getClassCode());

            load();
            if (onClassChanged != null) onClassChanged.run();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Tạo lớp thất bại: " + e.getMessage());
        }
    }
}
