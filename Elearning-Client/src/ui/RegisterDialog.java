package ui;

import model.User;
import remote.RemoteService;
import rmi.RmiClient;
import ui.theme.AppTheme;
import ui.theme.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegisterDialog extends JDialog {

    private JTextField txtMssv;
    private JTextField txtUsername;
    private JPasswordField txtPass;
    private JPasswordField txtConfirm;
    private JLabel lblMsg;

    public RegisterDialog(JFrame owner) {
        super(owner, "Đăng ký Student", true);

        AppTheme.init();

        setSize(560, 560);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        setContentPane(buildUI());
    }

    private JPanel buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.BG_APP);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel card = UIStyles.cardLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(18, 18, 18, 18)
        ));

       
        JPanel header = new JPanel();
        header.setBackground(AppTheme.BG_CARD);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Tạo tài khoản Student", JLabel.CENTER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(AppTheme.DARK);

        JLabel sub = new JLabel("Nhập MSSV + Username + Password", JLabel.CENTER);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(AppTheme.MUTED_TEXT);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(sub);

    
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppTheme.BG_CARD);
        form.setBorder(new EmptyBorder(18, 8, 10, 8));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 6, 8, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0;

        form.add(labelBold("Mã sinh viên (MSSV)"), g);
        g.gridy++;
        txtMssv = inputField(26);
        form.add(txtMssv, g);

        g.gridy++;
        form.add(labelBold("Username"), g);
        g.gridy++;
        txtUsername = inputField(26);
        form.add(txtUsername, g);

        g.gridy++;
        form.add(labelBold("Password"), g);
        g.gridy++;
        txtPass = passField(26);
        form.add(txtPass, g);

        g.gridy++;
        form.add(labelBold("Confirm Password"), g);
        g.gridy++;
        txtConfirm = passField(26);
        form.add(txtConfirm, g);

        
        g.gridy++;
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 12, 0));
        btnRow.setBackground(AppTheme.BG_CARD);

        JButton btnCancel = UIStyles.danger("Hủy");
        JButton btnRegister = UIStyles.primary("Đăng ký");

        btnCancel.addActionListener(e -> dispose());
        btnRegister.addActionListener(e -> doRegister());

        btnRow.add(btnCancel);
        btnRow.add(btnRegister);

        form.add(btnRow, g);

       
        g.gridy++;
        lblMsg = new JLabel(" ", JLabel.CENTER);
        lblMsg.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMsg.setForeground(AppTheme.DANGER);
        form.add(lblMsg, g);

        JLabel note = new JLabel("Note: MSSV & Username không được trùng.", JLabel.CENTER);
        note.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        note.setForeground(AppTheme.MUTED_TEXT);
        note.setBorder(new EmptyBorder(10, 0, 0, 0));

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(note, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);

        getRootPane().setDefaultButton(btnRegister);

        return root;
    }

    private JLabel labelBold(String text) {
        JLabel lb = new JLabel(text);
        lb.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lb.setForeground(AppTheme.DARK);
        return lb;
    }

    private JTextField inputField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        return tf;
    }

    private JPasswordField passField(int cols) {
        JPasswordField pf = new JPasswordField(cols);
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        return pf;
    }

    private void doRegister() {
        lblMsg.setText(" ");

        String mssv = txtMssv.getText() == null ? "" : txtMssv.getText().trim();
        String username = txtUsername.getText() == null ? "" : txtUsername.getText().trim();
        String pass = new String(txtPass.getPassword());
        String confirm = new String(txtConfirm.getPassword());

        if (mssv.isEmpty() || username.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            lblMsg.setText("Vui lòng nhập đầy đủ thông tin.");
            return;
        }
        if (!pass.equals(confirm)) {
            lblMsg.setText("Confirm password không khớp.");
            return;
        }

        try {
            RemoteService service = RmiClient.getService();
            User created = service.registerStudent(mssv, username, pass);

            JOptionPane.showMessageDialog(
                    this,
                    "Đăng ký thành công ✅\nUsername: " + created.getUsername() + "\nMSSV: " + created.getStudentCode(),
                    "OK",
                    JOptionPane.INFORMATION_MESSAGE
            );
            dispose();

        } catch (Exception e) {
            String msg = e.getMessage() == null ? "Đăng ký thất bại" : e.getMessage();
            msg = msg.replace("java.rmi.RemoteException:", "").trim();
            lblMsg.setText(msg);
        }
    }
}
