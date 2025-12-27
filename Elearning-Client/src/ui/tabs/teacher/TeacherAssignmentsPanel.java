package ui.tabs.teacher;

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

public class TeacherAssignmentsPanel extends JPanel {

    private final User teacher;

    private JComboBox<ClassRoom> cboClass;
    private DefaultTableModel model;
    private JTable table;

    private JTextArea txtDesc;
    private final Map<Integer, Assignment> assignmentMap = new HashMap<>();
    private Consumer<Integer> onAssignmentSelected;

    public TeacherAssignmentsPanel(User teacher) {
        this.teacher = teacher;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(AppTheme.BG_APP);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);
        add(buildRightCard(), BorderLayout.EAST);

        loadClasses();
    }

    public void setOnAssignmentSelected(Consumer<Integer> onAssignmentSelected) {
        this.onAssignmentSelected = onAssignmentSelected;
    }

    private JPanel buildHeader() {
        JPanel card = UIStyles.cardLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setBackground(AppTheme.BG_CARD);

        JLabel h = UIStyles.h2("Quản lý bài đã giao");
        left.add(h);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        center.setBackground(AppTheme.BG_CARD);

        center.add(new JLabel("Chọn lớp:"));
        cboClass = new JComboBox<>();
        cboClass.setPreferredSize(new Dimension(260, 32));
        center.add(cboClass);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(AppTheme.BG_CARD);

        JButton btnCreate = UIStyles.success("Giao bài");
        JButton btnRefresh = UIStyles.primary("Refresh");

        btnCreate.addActionListener(e -> openCreateDialog());
        btnRefresh.addActionListener(e -> {
            reloadClassesKeepSelection();
            loadAssignments();
        });

        right.add(btnCreate);
        right.add(btnRefresh);

        card.add(left, BorderLayout.WEST);
        card.add(center, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);

        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = UIStyles.cardLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        model = new DefaultTableModel(new Object[]{"ID", "Tên bài", "Deadline", "Đã nộp", "Có file?"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(28);

        // ẩn id
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;

            Integer id = getSelectedAssignmentId();
            showSelectedAssignmentDesc(id);

            if (id != null && onAssignmentSelected != null) onAssignmentSelected.accept(id);
        });

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRightCard() {
        JPanel right = UIStyles.cardLayout(new BorderLayout(10, 10));
        right.setPreferredSize(new Dimension(420, 0));
        right.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel lb = UIStyles.h2("Mô tả bài");
        txtDesc = new JTextArea();
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setEditable(false);
        txtDesc.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnDownload = UIStyles.primary("Tải file đề");
        btnDownload.addActionListener(e -> downloadAssignmentFile());

        right.add(lb, BorderLayout.NORTH);
        right.add(new JScrollPane(txtDesc), BorderLayout.CENTER);
        right.add(btnDownload, BorderLayout.SOUTH);

        return right;
    }

    private void loadClasses() {
        try {
            RemoteService service = RmiClient.getService();
            List<ClassRoom> list = service.getClassesByTeacher(teacher.getId());

            cboClass.removeAllItems();
            for (ClassRoom c : list) cboClass.addItem(c);

            if (cboClass.getItemCount() > 0) {
                cboClass.setSelectedIndex(0);
                loadAssignments();
            } else {
                assignmentMap.clear();
                model.setRowCount(0);
                txtDesc.setText("");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải lớp: " + e.getMessage());
        }
    }

    public void reloadClasses() {
        reloadClassesKeepSelection();
    }

    private void reloadClassesKeepSelection() {
        ClassRoom current = (ClassRoom) cboClass.getSelectedItem();
        Integer currentId = (current == null) ? null : current.getId();

        try {
            RemoteService service = RmiClient.getService();
            List<ClassRoom> list = service.getClassesByTeacher(teacher.getId());

            cboClass.removeAllItems();

            ClassRoom toSelect = null;
            for (ClassRoom c : list) {
                cboClass.addItem(c);
                if (currentId != null && c.getId() == currentId) toSelect = c;
            }

            if (toSelect != null) cboClass.setSelectedItem(toSelect);
            else if (cboClass.getItemCount() > 0) cboClass.setSelectedIndex(0);

            if (cboClass.getItemCount() == 0) {
                assignmentMap.clear();
                model.setRowCount(0);
                txtDesc.setText("");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Refresh lớp thất bại: " + ex.getMessage());
        }
    }

    private void loadAssignments() {
        ClassRoom c = (ClassRoom) cboClass.getSelectedItem();
        if (c == null) {
            assignmentMap.clear();
            model.setRowCount(0);
            txtDesc.setText("");
            return;
        }

        try {
            RemoteService service = RmiClient.getService();
            List<Assignment> list = service.getAssignmentsByClassForTeacher(c.getId());

            assignmentMap.clear();
            model.setRowCount(0);

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            for (Assignment a : list) {
                assignmentMap.put(a.getId(), a);

                String deadlineStr = (a.getDeadline() == null) ? "" : a.getDeadline().format(fmt);

                model.addRow(new Object[]{
                        a.getId(),
                        a.getTitle(),
                        deadlineStr,
                        a.getSubmittedRatioText(),
                        a.isHasFile() ? "YES" : "NO"
                });
            }

            txtDesc.setText("");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải bài: " + e.getMessage());
        }
    }

    private Integer getSelectedAssignmentId() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        return (Integer) model.getValueAt(row, 0);
    }

    private void showSelectedAssignmentDesc(Integer assignmentId) {
        if (assignmentId == null) { txtDesc.setText(""); return; }

        Assignment a = assignmentMap.get(assignmentId);
        if (a == null) { txtDesc.setText(""); return; }

        txtDesc.setText(a.getDescription() == null ? "" : a.getDescription());
    }

    private void downloadAssignmentFile() {
        Integer id = getSelectedAssignmentId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Chọn bài trước đã");
            return;
        }

        try {
            RemoteService service = RmiClient.getService();
            FileData fd = service.downloadAssignmentFile(id);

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

    private void openCreateDialog() {
        ClassRoom c = (ClassRoom) cboClass.getSelectedItem();
        if (c == null) {
            JOptionPane.showMessageDialog(this, "Chưa có lớp để giao bài");
            return;
        }

        CreateAssignmentDialog dialog = new CreateAssignmentDialog(
                SwingUtilities.getWindowAncestor(this),
                teacher.getId(),
                c.getId(),
                c.getName(),
                () -> {
                    reloadClassesKeepSelection();
                    loadAssignments();
                }
        );
        dialog.setVisible(true);
    }
}
