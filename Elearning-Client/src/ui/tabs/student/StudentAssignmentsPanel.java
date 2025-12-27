package ui.tabs.student;

import model.Assignment;
import model.ClassRoom;
import model.FileData;
import model.User;
import remote.RemoteService;
import rmi.RmiClient;
import ui.theme.AppTheme;
import ui.theme.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class StudentAssignmentsPanel extends JPanel {

    private final User student;
    private ClassRoom selectedClass;

    private JLabel lblClass;
    private JTable table;
    private DefaultTableModel model;
    private JTextArea txtDesc;

    private final Map<Integer, Assignment> assignmentMap = new HashMap<>();
    private Consumer<Assignment> onAssignmentSelected;

    public StudentAssignmentsPanel(User student) {
        this.student = student;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(AppTheme.BG_APP);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);
        add(buildRightCard(), BorderLayout.EAST);

        setEmptyState();
    }

    public void setOnAssignmentSelected(Consumer<Assignment> onAssignmentSelected) {
        this.onAssignmentSelected = onAssignmentSelected;
    }

    public void setSelectedClass(ClassRoom c) {
        this.selectedClass = c;
        lblClass.setText(c == null ? "Chưa chọn lớp" : ("Lớp: " + c.getName()));
        loadAssignments();
    }

    private JPanel buildHeader() {
        JPanel card = UIStyles.cardLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));

        lblClass = UIStyles.h2("Chưa chọn lớp");

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(AppTheme.BG_CARD);

        JButton btnRefresh = UIStyles.primary("Refresh");
        JButton btnDownload = UIStyles.warning("Tải file đề");

        btnRefresh.addActionListener(e -> loadAssignments());
        btnDownload.addActionListener(e -> downloadAssignmentFile());

        right.add(btnRefresh);
        right.add(btnDownload);

        card.add(lblClass, BorderLayout.WEST);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = UIStyles.cardLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        model = new DefaultTableModel(new Object[]{"ID", "Tên bài", "Deadline", "Trạng thái", "Có file?"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            Assignment a = getSelectedAssignment();
            showSelectedDesc(a);
            if (a != null && onAssignmentSelected != null) onAssignmentSelected.accept(a);
        });

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRightCard() {
        JPanel right = UIStyles.cardLayout(new BorderLayout());
        right.setPreferredSize(new Dimension(420, 0));
        right.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel lbl = UIStyles.h2("Mô tả bài");
        txtDesc = new JTextArea();
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setEditable(false);
        txtDesc.setBorder(new EmptyBorder(10, 10, 10, 10));

        right.add(lbl, BorderLayout.NORTH);
        right.add(new JScrollPane(txtDesc), BorderLayout.CENTER);
        return right;
    }

    private void setEmptyState() {
        assignmentMap.clear();
        model.setRowCount(0);
        txtDesc.setText("Chọn lớp ở tab 'Lớp học' để xem bài tập.");
    }

    private void loadAssignments() {
        if (selectedClass == null) {
            setEmptyState();
            return;
        }

        try {
            RemoteService service = RmiClient.getService();
            List<Assignment> list = service.getAssignmentsByClassForStudent(selectedClass.getId(), student.getId());

            assignmentMap.clear();
            model.setRowCount(0);

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            for (Assignment a : list) {
                assignmentMap.put(a.getId(), a);

                String deadlineStr = (a.getDeadline() == null) ? "" : a.getDeadline().format(fmt);
                String status = (a.getStatus() == null) ? "" : a.getStatus();
                String hasFile = a.isHasFile() ? "YES" : "NO";

                model.addRow(new Object[]{a.getId(), a.getTitle(), deadlineStr, status, hasFile});
            }

            txtDesc.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải bài: " + e.getMessage());
        }
    }

    private Assignment getSelectedAssignment() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        Integer id = (Integer) model.getValueAt(row, 0);
        return assignmentMap.get(id);
    }

    private void showSelectedDesc(Assignment a) {
        if (a == null) { txtDesc.setText(""); return; }
        txtDesc.setText(a.getDescription() == null ? "" : a.getDescription());
    }

    private void downloadAssignmentFile() {
        Assignment a = getSelectedAssignment();
        if (a == null) {
            JOptionPane.showMessageDialog(this, "Chọn bài trước đã");
            return;
        }
        if (!a.isHasFile()) {
            JOptionPane.showMessageDialog(this, "Bài này không có file đính kèm");
            return;
        }

        try {
            RemoteService service = RmiClient.getService();
            FileData fd = service.downloadAssignmentFile(a.getId());

            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new java.io.File(fd.getFileName()));
            int res = chooser.showSaveDialog(this);
            if (res != JFileChooser.APPROVE_OPTION) return;

            Files.write(chooser.getSelectedFile().toPath(), fd.getData());
            JOptionPane.showMessageDialog(this, "Tải file thành công ✅");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Tải file thất bại: " + e.getMessage());
        }
    }
}
