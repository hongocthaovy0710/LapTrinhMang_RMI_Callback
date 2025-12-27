package ui.tabs.teacher;

import model.FileData;
import model.Submission;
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
import java.util.ArrayList;
import java.util.List;

public class TeacherSubmissionsPanel extends JPanel {

    private final User teacher;
    private Integer selectedAssignmentId = null;

    private JLabel lblInfo;
    private JTable table;
    private DefaultTableModel model;

    private JTextArea txtContent;
    private JTextArea txtFeedback;
    private JTextField txtScore;

    private final List<Submission> cachedList = new ArrayList<>();

    public TeacherSubmissionsPanel(User teacher) {
        this.teacher = teacher;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(AppTheme.BG_APP);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);
        add(buildRightCard(), BorderLayout.EAST);
    }

    private JPanel buildHeader() {
        JPanel card = UIStyles.cardLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));

        lblInfo = UIStyles.h2("Chọn bài ở tab 'Bài đã giao' để xem danh sách bài nộp");

        JButton btnRefresh = UIStyles.primary("Refresh");
        btnRefresh.addActionListener(e -> loadSubmissions());

        card.add(lblInfo, BorderLayout.WEST);
        card.add(btnRefresh, BorderLayout.EAST);
        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = UIStyles.cardLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        model = new DefaultTableModel(
                new Object[]{"SubmissionID", "MSSV", "Sinh viên", "Thời gian", "Có file?", "Điểm"}, 0
        ) { @Override public boolean isCellEditable(int r, int c) { return false; } };

        table = new JTable(model);
        table.setRowHeight(28);

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            showSelectedDetail();
        });

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRightCard() {
        JPanel right = UIStyles.cardLayout(new BorderLayout(12, 12));
        right.setPreferredSize(new Dimension(440, 0));
        right.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JPanel contentBox = new JPanel(new BorderLayout(6, 6));
        contentBox.setBackground(AppTheme.BG_CARD);

        JLabel lbContent = UIStyles.h2("Nội dung bài nộp");
        txtContent = new JTextArea();
        txtContent.setLineWrap(true);
        txtContent.setWrapStyleWord(true);
        txtContent.setEditable(false);
        txtContent.setBorder(new EmptyBorder(10, 10, 10, 10));

        contentBox.add(lbContent, BorderLayout.NORTH);
        contentBox.add(new JScrollPane(txtContent), BorderLayout.CENTER);

        JPanel gradeBox = new JPanel(new BorderLayout(10, 10));
        gradeBox.setBackground(AppTheme.BG_CARD);

        JPanel scoreRow = new JPanel(new BorderLayout(8, 8));
        scoreRow.setBackground(AppTheme.BG_CARD);
        JLabel lbScore = new JLabel("Điểm (0-10):");
        lbScore.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbScore.setForeground(AppTheme.DARK);
        txtScore = new JTextField();
        txtScore.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        scoreRow.add(lbScore, BorderLayout.WEST);
        scoreRow.add(txtScore, BorderLayout.CENTER);

        JPanel fbRow = new JPanel(new BorderLayout(6, 6));
        fbRow.setBackground(AppTheme.BG_CARD);
        JLabel lbFb = new JLabel("Feedback:");
        lbFb.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbFb.setForeground(AppTheme.DARK);

        txtFeedback = new JTextArea(5, 20);
        txtFeedback.setLineWrap(true);
        txtFeedback.setWrapStyleWord(true);
        txtFeedback.setBorder(new EmptyBorder(8, 10, 8, 10));

        fbRow.add(lbFb, BorderLayout.NORTH);
        fbRow.add(new JScrollPane(txtFeedback), BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setBackground(AppTheme.BG_CARD);

        JButton btnDownload = UIStyles.warning("Tải file nộp");
        JButton btnGrade = UIStyles.success("Chấm điểm");

        btnDownload.addActionListener(e -> downloadSubmissionFile());
        btnGrade.addActionListener(e -> gradeSelected());

        btnRow.add(btnDownload);
        btnRow.add(btnGrade);

        gradeBox.add(scoreRow, BorderLayout.NORTH);
        gradeBox.add(fbRow, BorderLayout.CENTER);
        gradeBox.add(btnRow, BorderLayout.SOUTH);

        right.add(contentBox, BorderLayout.CENTER);
        right.add(gradeBox, BorderLayout.SOUTH);

        return right;
    }

    public void setSelectedAssignment(Integer assignmentId) {
        this.selectedAssignmentId = assignmentId;
        lblInfo.setText("Bài đang chọn: ID = " + assignmentId + "  (auto load)");
        loadSubmissions();
    }

    private void loadSubmissions() {
        if (selectedAssignmentId == null) return;

        try {
            RemoteService service = RmiClient.getService();
            List<Submission> list = service.getSubmissionsByAssignment(selectedAssignmentId);

            cachedList.clear();
            cachedList.addAll(list);

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            model.setRowCount(0);
            for (Submission s : list) {
                model.addRow(new Object[]{
                        s.getId(),
                        s.getStudentCode() == null ? "" : s.getStudentCode(),
                        s.getStudentName(),
                        s.getSubmitTime() == null ? "" : s.getSubmitTime().format(fmt),
                        s.isHasFile() ? "YES" : "NO",
                        s.getScore() == null ? "" : s.getScore()
                });
            }

            txtContent.setText("");
            txtScore.setText("");
            txtFeedback.setText("");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải bài nộp: " + e.getMessage());
        }
    }

    private Integer getSelectedSubmissionId() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        return (Integer) model.getValueAt(row, 0);
    }

    private void showSelectedDetail() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        Integer submissionId = getSelectedSubmissionId();
        if (submissionId == null) return;

        Submission found = null;
        for (Submission s : cachedList) {
            if (s.getId() == submissionId) { found = s; break; }
        }
        if (found == null) return;

        txtContent.setText(found.getContent() == null ? "" : found.getContent());
        txtScore.setText(found.getScore() == null ? "" : String.valueOf(found.getScore()));
        txtFeedback.setText(found.getFeedback() == null ? "" : found.getFeedback());
    }

    private void downloadSubmissionFile() {
        Integer submissionId = getSelectedSubmissionId();
        if (submissionId == null) {
            JOptionPane.showMessageDialog(this, "Chọn 1 bài nộp trước đã");
            return;
        }

        try {
            RemoteService service = RmiClient.getService();
            FileData fd = service.downloadSubmissionFile(submissionId);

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

    private void gradeSelected() {
        Integer submissionId = getSelectedSubmissionId();
        if (submissionId == null) {
            JOptionPane.showMessageDialog(this, "Chọn 1 bài nộp để chấm");
            return;
        }

        double score;
        try {
            score = Double.parseDouble(txtScore.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Điểm không hợp lệ");
            return;
        }

        String feedback = txtFeedback.getText() == null ? "" : txtFeedback.getText().trim();

        try {
            RemoteService service = RmiClient.getService();
            service.gradeSubmission(submissionId, score, feedback);
            JOptionPane.showMessageDialog(this, "Chấm điểm thành công ✅");
            loadSubmissions();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Chấm điểm thất bại: " + e.getMessage());
        }
    }
}
