package view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;

import DAO.UserDAO;

public class RegisterView extends JFrame {
    private JTextField txtUsername;
    private JTextField txtFullName;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JButton btnRegister;
    private JButton btnBack;

    public RegisterView() {
        setTitle("Đăng ký tài khoản");
        setSize(500, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel lblTitle = new JLabel("ĐĂNG KÝ TÀI KHOẢN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(new Color(46, 204, 113));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("Tài khoản:"), gbc);

        txtUsername = new JTextField(18);
        gbc.gridx = 1;
        add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Họ và tên:"), gbc);

        txtFullName = new JTextField(18);
        gbc.gridx = 1;
        add(txtFullName, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        add(new JLabel("Email:"), gbc);

        txtEmail = new JTextField(18);
        gbc.gridx = 1;
        add(txtEmail, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        add(new JLabel("Số điện thoại:"), gbc);

        txtPhone = new JTextField(18);
        gbc.gridx = 1;
        add(txtPhone, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        add(new JLabel("Mật khẩu:"), gbc);

        txtPassword = new JPasswordField(18);
        gbc.gridx = 1;
        add(txtPassword, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        add(new JLabel("Nhập lại mật khẩu:"), gbc);

        txtConfirmPassword = new JPasswordField(18);
        gbc.gridx = 1;
        add(txtConfirmPassword, gbc);

        btnRegister = new JButton("Đăng ký");
        btnRegister.setBackground(new Color(46, 204, 113));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(btnRegister, gbc);

        btnBack = new JButton("Quay lại");
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = 8;
        add(btnBack, gbc);

        btnRegister.addActionListener(e -> performRegister());
        btnBack.addActionListener(e -> dispose());
    }

    private void performRegister() {
        String username = txtUsername.getText().trim();
        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmPassword = new String(txtConfirmPassword.getPassword());

        if (username.isEmpty() || fullName.isEmpty() || email.isEmpty() || phone.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập đầy đủ thông tin!",
                    "Cảnh báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this,
                    "Email không hợp lệ!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!phone.matches("\\d{10,11}")) {
            JOptionPane.showMessageDialog(this,
                    "Số điện thoại phải từ 10 đến 11 chữ số!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                    "Mật khẩu nhập lại không khớp!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (password.length() < 3) {
            JOptionPane.showMessageDialog(this,
                    "Mật khẩu phải có ít nhất 3 ký tự!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        UserDAO dao = new UserDAO();

        if (dao.isUsernameExists(username)) {
            JOptionPane.showMessageDialog(this,
                    "Tài khoản đã tồn tại!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean result = dao.register(username, password, email, phone, fullName);

        if (result) {
            JOptionPane.showMessageDialog(this,
                    "Dang ky tai khoan thanh cong!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Đăng ký thất bại!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        EventQueue.invokeLater(() -> new RegisterView().setVisible(true));
    }
}
