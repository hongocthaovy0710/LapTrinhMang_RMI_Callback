package ui;

import callback.ClientCallbackImpl;
import config.AppConfig;
import model.User;
import remote.RemoteService;
import rmi.RmiClient;
import ui.theme.AppTheme;
import ui.theme.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JLabel lblMsg;

    public LoginFrame() {
        AppTheme.init();

        setTitle("E-Learning Submission System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        setContentPane(buildUI());
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.BG_APP);
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel card = UIStyles.cardLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(18, 18, 18, 18)
        ));

      
        JPanel header = new JPanel();
        header.setBackground(AppTheme.BG_CARD);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("E-Learning System", JLabel.CENTER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(AppTheme.DARK);

        JLabel sub = new JLabel("Đăng nhập để vào hệ thống", JLabel.CENTER);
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

        JLabel lbUser = new JLabel("Username");
        lbUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbUser.setForeground(AppTheme.DARK);
        form.add(lbUser, g);

        g.gridy++;
        txtUser = new JTextField(26);
        txtUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtUser.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        form.add(txtUser, g);

        g.gridy++;
        JLabel lbPass = new JLabel("Password");
        lbPass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbPass.setForeground(AppTheme.DARK);
        form.add(lbPass, g);

        g.gridy++;
        txtPass = new JPasswordField(26);
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPass.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        form.add(txtPass, g);

        
        g.gridy++;
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 12, 0));
        btnRow.setBackground(AppTheme.BG_CARD);

        JButton btnLogin = UIStyles.primary("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.addActionListener(e -> login());

        JButton btnRegister = UIStyles.purple("Đăng ký (Student)");
        btnRegister.addActionListener(e -> openRegister());

        btnRow.add(btnLogin);
        btnRow.add(btnRegister);
        form.add(btnRow, g);

     
        g.gridy++;
        lblMsg = new JLabel(" ", JLabel.CENTER);
        lblMsg.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMsg.setForeground(AppTheme.DANGER);
        form.add(lblMsg, g);

       
        JLabel hint = new JLabel("Tip: Student tự đăng ký, Teacher do hệ thống cấp.", JLabel.CENTER);
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(AppTheme.MUTED_TEXT);
        hint.setBorder(new EmptyBorder(10, 0, 0, 0));

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(hint, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);

        
        getRootPane().setDefaultButton(btnLogin);

        return root;
    }

    private void openRegister() {
        RegisterDialog dialog = new RegisterDialog(this);
        dialog.setVisible(true);
    }

    private void login() {
        lblMsg.setText(" ");

        String username = txtUser.getText().trim();
        String password = new String(txtPass.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblMsg.setText("Vui lòng nhập đầy đủ Username/Password");
            return;
        }

        try {
            System.out.println("RMI URL = " + AppConfig.rmiUrl());

            RemoteService service = RmiClient.getService();
            User user = service.login(username, password);

            service.registerCallback(user.getId(), new ClientCallbackImpl());

            dispose();

            if ("STUDENT".equalsIgnoreCase(user.getRole())) {
                new StudentFrame(user).setVisible(true);
            } else if ("TEACHER".equalsIgnoreCase(user.getRole())) {
                new TeacherFrame(user).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Role không hợp lệ", "Lỗi", JOptionPane.ERROR_MESSAGE);
                new LoginFrame().setVisible(true);
            }

        } catch (Exception e) {
            RmiClient.reset();
            String msg = e.getMessage() == null ? "Đăng nhập thất bại" : e.getMessage();
            lblMsg.setText(msg);

            JOptionPane.showMessageDialog(this, msg, "Đăng nhập thất bại", JOptionPane.WARNING_MESSAGE);
        }
    }
}
