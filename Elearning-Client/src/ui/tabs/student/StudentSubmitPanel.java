package ui.tabs.student;

import model.Assignment;
import model.Submission;
import model.User;
import remote.RemoteService;
import rmi.RmiClient;
import ui.theme.AppTheme;
import ui.theme.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;

public class StudentSubmitPanel extends JPanel {

    private final User student;
    private Integer selectedAssignmentId = null;

    private JLabel lblInfo;
    private JTextArea txtContent;

    private JLabel lblFile;
    private File chosenFile = null;

    private JLabel lblStatus;
    private JLabel lblScore;
    private JTextArea txtFeedback;

    public StudentSubmitPanel(User student) {
        this.student = student;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(AppTheme.BG_APP);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenterCard(), BorderLayout.CENTER);
        add(buildRightCard(), BorderLayout.EAST);
    }

    private JPanel buildHeader() {
        JPanel card = UIStyles.cardLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));

        lblInfo = UIStyles.h2("Chọn bài ở tab 'Bài tập' để nộp");

        JButton btnSubmit = UIStyles.success("Nộp bài");
        btnSubmit.addActionListener(e -> submit());

        card.add(lblInfo, BorderLayout.WEST);
        card.add(btnSubmit, BorderLayout.EAST);
        return card;
    }

    private JPanel buildCenterCard() {
        JPanel card = UIStyles.cardLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel title = UIStyles.h2("Nội dung nộp");
        card.add(title, BorderLayout.NORTH);

        txtContent = new JTextArea();
        txtContent.setLineWrap(true);
        txtContent.setWrapStyleWord(true);
        txtContent.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel fileRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        fileRow.setBackground(AppTheme.BG_CARD);

        JButton btnPick = UIStyles.purple("Chọn file");
        JButton btnClear = UIStyles.danger("Bỏ file");
        lblFile = UIStyles.muted("(Chưa chọn file)");

        btnPick.addActionListener(e -> pickFile());
        btnClear.addActionListener(e -> clearFile());

        fileRow.add(btnPick);
        fileRow.add(btnClear);
        fileRow.add(lblFile);

        card.add(new JScrollPane(txtContent), BorderLayout.CENTER);
        card.add(fileRow, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildRightCard() {
        JPanel right = UIStyles.cardLayout(new BorderLayout(10, 10));
        right.setPreferredSize(new Dimension(420, 0));
        right.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JPanel top = new JPanel(new GridLayout(4, 1, 6, 6));
        top.setBackground(AppTheme.BG_CARD);

        lblStatus = UIStyles.muted("Trạng thái: -");
        lblScore  = UIStyles.muted("Điểm: -");

        top.add(UIStyles.h2("Kết quả"));
        top.add(lblStatus);
        top.add(lblScore);
        top.add(new JLabel("Feedback:"));

        txtFeedback = new JTextArea();
        txtFeedback.setLineWrap(true);
        txtFeedback.setWrapStyleWord(true);
        txtFeedback.setEditable(false);
        txtFeedback.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnReload = UIStyles.primary("Reload trạng thái");
        btnReload.addActionListener(e -> loadMySubmission());

        right.add(top, BorderLayout.NORTH);
        right.add(new JScrollPane(txtFeedback), BorderLayout.CENTER);
        right.add(btnReload, BorderLayout.SOUTH);

        return right;
    }

    public void setSelectedAssignment(Integer assignmentId) {
        this.selectedAssignmentId = assignmentId;
        lblInfo.setText("Bài đang chọn: ID = " + assignmentId);

        txtContent.setText("");
        clearFile();
        loadMySubmission();
    }

    private void pickFile() {
        JFileChooser chooser = new JFileChooser();
        int res = chooser.showOpenDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;
        chosenFile = chooser.getSelectedFile();
        lblFile.setText("File: " + chosenFile.getName());
    }

    private void clearFile() {
        chosenFile = null;
        lblFile.setText("(Chưa chọn file)");
    }

    private void submit() {
        if (selectedAssignmentId == null) {
            JOptionPane.showMessageDialog(this, "Chưa chọn bài để nộp");
            return;
        }

        String content = (txtContent.getText() == null) ? "" : txtContent.getText().trim();
        boolean hasText = !content.isEmpty();
        boolean hasFile = chosenFile != null;

        if (!hasText && !hasFile) {
            JOptionPane.showMessageDialog(this, "Phải nhập nội dung hoặc đính kèm file");
            return;
        }

        try {
            RemoteService service = RmiClient.getService();

            Assignment detail = service.getAssignmentDetail(selectedAssignmentId);
            if (detail.getDeadline() != null && LocalDateTime.now().isAfter(detail.getDeadline())) {
                JOptionPane.showMessageDialog(this, "Đã quá deadline, không thể nộp");
                return;
            }

            String fileName = null;
            byte[] fileData = null;
            if (hasFile) {
                fileName = chosenFile.getName();
                fileData = Files.readAllBytes(chosenFile.toPath());
            }

            service.submitAssignment(selectedAssignmentId, student.getId(), content, fileName, fileData);

            JOptionPane.showMessageDialog(this, "Nộp bài thành công ✅");

            txtContent.setText("");
            clearFile();

            loadMySubmission();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Nộp bài thất bại: " + e.getMessage());
        }
    }

    private void loadMySubmission() {
        if (selectedAssignmentId == null) return;

        try {
            RemoteService service = RmiClient.getService();
            List<Submission> list = service.getSubmissionsByAssignment(selectedAssignmentId);

            Submission mine = list.stream()
                    .filter(s -> s.getStudentId() == student.getId())
                    .findFirst()
                    .orElse(null);

            if (mine == null) {
                lblStatus.setText("Trạng thái: CHUA_NOP");
                lblScore.setText("Điểm: -");
                txtFeedback.setText("");
            } else {
                lblStatus.setText("Trạng thái: DA_NOP");
                lblScore.setText("Điểm: " + (mine.getScore() == null ? "-" : mine.getScore()));
                txtFeedback.setText(mine.getFeedback() == null ? "" : mine.getFeedback());
            }

        } catch (Exception e) {
            lblStatus.setText("Trạng thái: -");
            lblScore.setText("Điểm: -");
            txtFeedback.setText("(Lỗi tải submission: " + e.getMessage() + ")");
        }
    }
}
