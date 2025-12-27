package ui.tabs.teacher;

import remote.RemoteService;
import rmi.RmiClient;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public class CreateAssignmentDialog extends JDialog {

    private final int teacherId;
    private final int classId;
    private final Runnable onDone;

    private JTextField txtTitle;
    private JTextArea txtDesc;
    private JSpinner spDeadline;

    private JLabel lblFile;
    private File chosenFile = null;

    public CreateAssignmentDialog(Window owner, int teacherId, int classId, String className, Runnable onDone) {
        super(owner, "Giao bài - " + className, ModalityType.APPLICATION_MODAL);
        this.teacherId = teacherId;
        this.classId = classId;
        this.onDone = onDone;

        setSize(600, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        add(buildForm(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);
    }

    private JPanel buildForm() {
        JPanel p = new JPanel(new GridLayout(10, 1, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        txtTitle = new JTextField();
        txtDesc = new JTextArea(4, 20);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);

        spDeadline = new JSpinner(new SpinnerDateModel());
        spDeadline.setEditor(new JSpinner.DateEditor(spDeadline, "dd/MM/yyyy HH:mm"));

        lblFile = new JLabel("(Chưa chọn file)");

        JButton btnPick = new JButton("Chọn file đề (optional)");
        btnPick.addActionListener(e -> pickFile());

        p.add(new JLabel("Tên bài:"));
        p.add(txtTitle);

        p.add(new JLabel("Mô tả (có thể bỏ trống nếu có file):"));
        p.add(new JScrollPane(txtDesc));

        p.add(new JLabel("Deadline (phải > hiện tại):"));
        p.add(spDeadline);

        p.add(btnPick);
        p.add(lblFile);

        return p;
    }

    private JPanel buildBottom() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnCancel = new JButton("Hủy");
        JButton btnCreate = new JButton("Giao bài");

        btnCancel.addActionListener(e -> dispose());
        btnCreate.addActionListener(e -> create());

        p.add(btnCancel);
        p.add(btnCreate);
        return p;
    }

    private void pickFile() {
        JFileChooser chooser = new JFileChooser();
        int res = chooser.showOpenDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;
        chosenFile = chooser.getSelectedFile();
        lblFile.setText("File: " + chosenFile.getName());
    }

    private void create() {
        String title = txtTitle.getText() == null ? "" : txtTitle.getText().trim();
        String desc = txtDesc.getText() == null ? "" : txtDesc.getText().trim();

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên bài không được rỗng");
            return;
        }

        LocalDateTime deadline = LocalDateTime.ofInstant(
                ((Date) spDeadline.getValue()).toInstant(),
                ZoneId.systemDefault()
        );

        // chổ ni là code chặn không cho set deadline quá khứ 
        if (!deadline.isAfter(LocalDateTime.now())) {
            JOptionPane.showMessageDialog(this, "Deadline phải lớn hơn thời gian hiện tại");
            return;
        }

        boolean hasText = !desc.isEmpty();
        boolean hasFile = chosenFile != null;

        if (!hasText && !hasFile) {
            JOptionPane.showMessageDialog(this, "Phải nhập mô tả hoặc đính kèm file");
            return;
        }

        try {
            String fileName = null;
            byte[] fileData = null;

            if (hasFile) {
                fileName = chosenFile.getName();
                fileData = Files.readAllBytes(chosenFile.toPath());
            }

            RemoteService service = RmiClient.getService();
            service.createAssignment(teacherId, classId, title, desc, deadline, fileName, fileData);

            JOptionPane.showMessageDialog(this, "Giao bài thành công ✅");
            if (onDone != null) onDone.run();
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Giao bài thất bại: " + e.getMessage());
        }
    }
}
