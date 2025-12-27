package ui.tabs.student;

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
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class StudentClassPanel extends JPanel {

    private final User student;

    private JTable table;
    private DefaultTableModel model;

    private final List<ClassRoom> classList = new ArrayList<>();
    private Consumer<ClassRoom> onClassSelected;

    public StudentClassPanel(User student) {
        this.student = student;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(AppTheme.BG_APP);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);

        load();
    }

    public void setOnClassSelected(Consumer<ClassRoom> onClassSelected) {
        this.onClassSelected = onClassSelected;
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
        left.add(UIStyles.h2("Lớp học của bạn"));
        left.add(Box.createVerticalStrut(4));
        left.add(UIStyles.muted("Join lớp bằng code hoặc chọn lớp để xem bài tập."));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(AppTheme.BG_CARD);

        JButton btnJoin = UIStyles.purple("Join lớp");
        JButton btnRefresh = UIStyles.primary("Refresh");

        btnJoin.addActionListener(e -> join());
        btnRefresh.addActionListener(e -> load());

        right.add(btnJoin);
        right.add(btnRefresh);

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

        model = new DefaultTableModel(new Object[]{"ID", "Tên lớp", "Giáo viên", "Số SV"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(28);

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            if (row < 0) return;
            if (row >= classList.size()) return;

            ClassRoom selected = classList.get(row);
            if (onClassSelected != null) onClassSelected.accept(selected);
        });

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private void load() {
        try {
            RemoteService service = RmiClient.getService();
            List<ClassRoom> list = service.getClassesByStudent(student.getId());

            classList.clear();
            classList.addAll(list);

            model.setRowCount(0);
            for (ClassRoom c : list) {
                model.addRow(new Object[]{c.getId(), c.getName(), c.getTeacherName(), c.getStudentCount()});
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải lớp: " + e.getMessage());
        }
    }

    private void join() {
        String code = JOptionPane.showInputDialog(this, "Nhập Class Code:");
        if (code == null) return;
        code = code.trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Class Code không được rỗng");
            return;
        }

        try {
            RemoteService service = RmiClient.getService();
            service.joinClassByCode(student.getId(), code);
            JOptionPane.showMessageDialog(this, "Join lớp thành công ✅");
            load();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Join thất bại: " + e.getMessage());
        }
    }
}
