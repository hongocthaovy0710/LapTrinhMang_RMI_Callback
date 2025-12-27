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
import java.util.ArrayList;
import java.util.List;

public class ClassStudentsDialog extends JDialog {

    private final ClassRoom classRoom;

    private JTextField txtSearch;
    private JLabel lblInfo;

    private JTable table;
    private DefaultTableModel model;

    private final List<User> studentList = new ArrayList<>();

    public ClassStudentsDialog(Window owner, ClassRoom classRoom) {
        super(owner, "Danh sách sinh viên - " + classRoom.getName(), ModalityType.APPLICATION_MODAL);

        AppTheme.init();
        this.classRoom = classRoom;

        setSize(760, 560);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(AppTheme.BG_APP);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);

        loadStudents();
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

        JLabel title = UIStyles.h2("Danh sách sinh viên");
        lblInfo = UIStyles.muted("Lớp: " + classRoom.getName() + "  |  Số SV: " + classRoom.getStudentCount());

        left.add(title);
        left.add(Box.createVerticalStrut(4));
        left.add(lblInfo);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(AppTheme.BG_CARD);

        txtSearch = new JTextField(18);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        txtSearch.setToolTipText("Search MSSV hoặc username");

        JButton btnSearch = UIStyles.primary("Search");
        JButton btnRefresh = UIStyles.success("Refresh");

        btnSearch.addActionListener(e -> applyFilter());
        btnRefresh.addActionListener(e -> loadStudents());

        right.add(new JLabel("Tìm:"));
        right.add(txtSearch);
        right.add(btnSearch);
        right.add(btnRefresh);

        card.add(left, BorderLayout.WEST);
        card.add(right, BorderLayout.EAST);

        return wrap(card);
    }

    private JPanel buildTableCard() {
        JPanel card = UIStyles.cardLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        model = new DefaultTableModel(new Object[]{"MSSV", "Username", "User ID"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(30);

        table.getColumnModel().getColumn(0).setPreferredWidth(160);
        table.getColumnModel().getColumn(1).setPreferredWidth(320);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return wrap(card);
    }

    private JPanel wrap(JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AppTheme.BG_APP);
        p.setBorder(new EmptyBorder(0, 12, 0, 12));
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void loadStudents() {
        try {
            RemoteService service = RmiClient.getService();
            List<User> list = service.getStudentsByClass(classRoom.getId());

            studentList.clear();
            studentList.addAll(list);

            txtSearch.setText("");
            renderTable(list);

            lblInfo.setText("Lớp: " + classRoom.getName() + "  |  Số SV: " + list.size());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách sinh viên: " + e.getMessage());
        }
    }

    private void applyFilter() {
        String q = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            renderTable(studentList);
            lblInfo.setText("Lớp: " + classRoom.getName() + "  |  Số SV: " + studentList.size());
            return;
        }

        List<User> filtered = new ArrayList<>();
        for (User u : studentList) {
            String mssv = u.getStudentCode() == null ? "" : u.getStudentCode().toLowerCase();
            String uname = u.getUsername() == null ? "" : u.getUsername().toLowerCase();
            if (mssv.contains(q) || uname.contains(q)) filtered.add(u);
        }

        renderTable(filtered);
        lblInfo.setText("Lớp: " + classRoom.getName() + "  |  Đang lọc: " + filtered.size() + "/" + studentList.size());
    }

    private void renderTable(List<User> list) {
        model.setRowCount(0);
        for (User u : list) {
            model.addRow(new Object[]{
                    u.getStudentCode() == null ? "" : u.getStudentCode(),
                    u.getUsername(),
                    u.getId()
            });
        }
    }
}
