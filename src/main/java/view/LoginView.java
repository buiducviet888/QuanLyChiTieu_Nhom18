package view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;

import DAO.UserDAO;

public class LoginView extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnRegister;

    public LoginView() {
        //  Cấu hình cơ bản
        setTitle("Quản Lý Chi Tiêu - Nhóm 18");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        //  Tiêu đề
        JLabel lblTitle = new JLabel("HỆ THỐNG ĐĂNG NHẬP");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(new Color(41, 128, 185));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(lblTitle, gbc);

        //  Ô nhập Tài khoản
        gbc.gridwidth = 1; gbc.gridy = 1; gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        add(new JLabel("Tài khoản:"), gbc);
        txtUsername = new JTextField(15);
        gbc.gridx = 1;
        add(txtUsername, gbc);

        // Ô nhập Mật khẩu
        gbc.gridy = 2; gbc.gridx = 0;
        add(new JLabel("Mật khẩu:"), gbc);
        txtPassword = new JPasswordField(15);
        gbc.gridx = 1;
        add(txtPassword, gbc);

        //  Nút Đăng nhập
        btnLogin = new JButton("Đăng Nhập");
        btnLogin.setBackground(new Color(41, 128, 185));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(btnLogin, gbc);

        //  Nút Đăng ký
        btnRegister = new JButton("Chưa có tài khoản? Đăng ký ngay");
        btnRegister.setBorderPainted(false);
        btnRegister.setContentAreaFilled(false);
        btnRegister.setForeground(Color.GRAY);
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = 4;
        add(btnRegister, gbc);

        // nút Đăng nhập
        btnLogin.addActionListener(e -> performLogin());

        txtPassword.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        });

      btnRegister.addActionListener(e -> {
    new RegisterView().setVisible(true);
});
    }

    private void performLogin() {
        String user = txtUsername.getText();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lỗi để trống tài khoản hoặc mật khẩu !", "Nhắc nhở", JOptionPane.WARNING_MESSAGE);
            return;
        }

        UserDAO udao = new UserDAO();
        model.User u = udao.checkLogin(user, pass);

        if (u != null) {
            util.UserSession.currentUser = u;
            JOptionPane.showMessageDialog(this, "✅ Đăng nhập thành công!");
            this.dispose();
            new MainView().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "❌ Sai tài khoản hoặc mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) { e.printStackTrace(); }

        EventQueue.invokeLater(() -> {
            new LoginView().setVisible(true);
        });
    }
}