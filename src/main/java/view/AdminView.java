package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import DAO.UserDAO;
import model.User;
import util.UserSession;

public class AdminView extends JFrame {
    private JTable tblUsers;
    private DefaultTableModel tableModel;
    private JTextField txtExchangeRate;
    private JButton btnUpdateRate;
    private JButton btnLogout;
    private final UserDAO userDAO = new UserDAO();

    public AdminView() {
        setTitle("HỆ THỐNG QUẢN TRỊ (ADMIN PANEL) - Nhóm 18");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        // 1. HEADER PANEL
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(44, 62, 80));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel lblTitle = new JLabel(" HỆ THỐNG QUẢN TRỊ ");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);

        btnLogout = new JButton("Đăng xuất");
        btnLogout.setBackground(new Color(231, 76, 60));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> handleLogout());

        pnlHeader.add(lblTitle, BorderLayout.WEST);
        pnlHeader.add(btnLogout, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);

        // 2. CENTER PANEL - QUẢN LÝ THÀNH VIÊN
        JPanel pnlCenter = new JPanel(new BorderLayout(0, 10));
        pnlCenter.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                "Danh sách thành viên đăng ký sử dụng ứng dụng", 0, 0,
                new Font("Segoe UI", Font.BOLD, 14)
        ));

        String[] columns = {"ID", "Tên đăng nhập", "Họ và tên", "Email", "Số điện thoại", "Ngày tham gia"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tblUsers = new JTable(tableModel);
        tblUsers.setRowHeight(32);
        tblUsers.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblUsers.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(tblUsers);
        pnlCenter.add(scrollPane, BorderLayout.CENTER);
        add(pnlCenter, BorderLayout.CENTER);

        // 3. EAST PANEL - CẤU HÌNH THÔNG SỐ (TỶ GIÁ TIỀN TỆ)
        JPanel pnlEast = new JPanel(new GridBagLayout());
        pnlEast.setBackground(Color.WHITE);
        pnlEast.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel lblConfigTitle = new JLabel("Cấu hình tham số");
        lblConfigTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblConfigTitle.setForeground(new Color(44, 62, 80));
        pnlEast.add(lblConfigTitle, gbc);

        gbc.gridy = 1;
        pnlEast.add(new JLabel("Tỷ giá chuyển đổi (VND/USD):"), gbc);

        txtExchangeRate = new JTextField("25000", 12);
        txtExchangeRate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = 2;
        pnlEast.add(txtExchangeRate, gbc);

        btnUpdateRate = new JButton("Cập nhật tỷ giá");
        btnUpdateRate.setBackground(new Color(41, 128, 185));
        btnUpdateRate.setForeground(Color.WHITE);
        btnUpdateRate.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnUpdateRate.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnUpdateRate.addActionListener(e -> handleUpdateRate());

        gbc.gridy = 3;
        gbc.insets = new Insets(15, 5, 10, 5);
        pnlEast.add(btnUpdateRate, gbc);

        add(pnlEast, BorderLayout.EAST);

        loadUserList();
    }

    private void loadUserList() {
        tableModel.setRowCount(0);
        try {
            ArrayList<User> userList = userDAO.selectAll();
            if (userList != null) {
                for (User user : userList) {
                    tableModel.addRow(new Object[]{
                            user.getUserId(),
                            user.getUsername() != null ? user.getUsername() : "Chưa cập nhật",
                            user.getHo_ten() != null ? user.getHo_ten() : "Chưa cập nhật",
                            user.getEmail() != null ? user.getEmail() : "Chưa cập nhật",
                            user.getPhone() != null ? user.getPhone() : "Chưa cập nhật",
                            user.getCreated_at() != null ? user.getCreated_at().toString() : "Chưa cập nhật"
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Lỗi đồng bộ nạp danh sách thành viên: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleUpdateRate() {
        String rateText = txtExchangeRate.getText().trim();
        try {
            double rate = Double.parseDouble(rateText);
            if (rate <= 0) {
                JOptionPane.showMessageDialog(this, "Tỷ giá phải lớn hơn 0!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Đã hệ thống hóa cập nhật tỷ giá mới: 1 USD = " + rate + " VND");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLogout() {
        UserSession.currentUser = null;
        dispose();
        new LoginView().setVisible(true);
    }
}