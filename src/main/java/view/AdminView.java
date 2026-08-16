package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import DAO.UserDAO;
import DAO.CategoryDAO;
import model.User;
import model.Category;
import model.AppSettings;
import util.SettingsManager;
import util.UserSession;

public class AdminView extends JFrame {
    private JTable tblUsers;
    private DefaultTableModel tableModel;
    private JTextField txtExchangeRate;
    private JButton btnUpdateRate;
    private JButton btnLogout;
    private final UserDAO userDAO = new UserDAO();

    private JTable tblAuditLogs;
    private DefaultTableModel auditLogModel;
    private JTable tblAdminCategories;
    private DefaultTableModel catTableModel;
    private JButton btnResetPassword;
    private JButton btnToggleStatus;
    private JButton btnAdminAddCat;
    private JButton btnAdminEditIcon;
    private JButton btnAdminEditUserFull;
    private JPanel pnlChartContainer;

    public AdminView() {
        setTitle("HỆ THỐNG QUẢN TRỊ (ADMIN PANEL) - Nhóm 18");
        setSize(1350, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(44, 62, 80));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel lblTitle = new JLabel(" HỆ THỐNG QUẢN TRỊ  ");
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

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel pnlUserTab = new JPanel(new BorderLayout(0, 10));
        pnlUserTab.setBackground(Color.WHITE);
        pnlUserTab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID", "Tên đăng nhập", "Họ và tên", "Email", "Số điện thoại", "Ngày tham gia", "Trạng thái"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tblUsers = new JTable(tableModel);
        tblUsers.setRowHeight(32);
        tblUsers.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblUsers.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblUsers.setDefaultRenderer(Object.class, centerRenderer);

        JScrollPane scrollPane = new JScrollPane(tblUsers);
        pnlUserTab.add(scrollPane, BorderLayout.CENTER);

        JPanel pnlUserActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        pnlUserActions.setOpaque(false);

        btnToggleStatus = new JButton("Khóa / Mở lại tài khoản");
        btnToggleStatus.setBackground(new Color(230, 126, 34));
        btnToggleStatus.setForeground(Color.WHITE);
        btnToggleStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnToggleStatus.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnToggleStatus.addActionListener(e -> handleToggleStatus());

        btnResetPassword = new JButton("Reset mật khẩu mặc định (123456)");
        btnResetPassword.setBackground(new Color(41, 128, 185));
        btnResetPassword.setForeground(Color.WHITE);
        btnResetPassword.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnResetPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnResetPassword.addActionListener(e -> handleResetPassword());

        btnAdminEditUserFull = new JButton("Chỉnh sửa thông tin toàn diện");
        btnAdminEditUserFull.setBackground(new Color(52, 152, 219));
        btnAdminEditUserFull.setForeground(Color.WHITE);
        btnAdminEditUserFull.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAdminEditUserFull.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdminEditUserFull.addActionListener(e -> handleAdminEditUserFull());

        pnlUserActions.add(btnToggleStatus);
        pnlUserActions.add(btnResetPassword);
        pnlUserActions.add(btnAdminEditUserFull);
        pnlUserTab.add(pnlUserActions, BorderLayout.SOUTH);

        tabbedPane.addTab("Quản lý người dùng", pnlUserTab);

        JPanel pnlAuditTab = new JPanel(new BorderLayout(15, 15));
        pnlAuditTab.setBackground(Color.WHITE);
        pnlAuditTab.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] auditColumns = {"Mã Log", "Tài khoản", "Hành động tác động nghiệp vụ", "Thời gian thực thi", "Địa chỉ IP máy trạm"};
        auditLogModel = new DefaultTableModel(auditColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblAuditLogs = new JTable(auditLogModel);
        tblAuditLogs.setRowHeight(32);
        tblAuditLogs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblAuditLogs.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblAuditLogs.setDefaultRenderer(Object.class, centerRenderer);

        JScrollPane scrollAudit = new JScrollPane(tblAuditLogs);
        pnlAuditTab.add(scrollAudit, BorderLayout.CENTER);

        tabbedPane.addTab("Nhật ký kiểm toán (Audit Logs)", pnlAuditTab);

        JPanel pnlCategoryTab = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlCategoryTab.setBackground(Color.WHITE);
        pnlCategoryTab.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel pnlCatLeft = new JPanel(new BorderLayout(0, 10));
        pnlCatLeft.setOpaque(false);
        pnlCatLeft.setBorder(BorderFactory.createTitledBorder("Kho danh mục hiện hành hệ thống"));

        String[] catColumns = {"ID", "Tên danh mục", "Loại", "Biểu tượng (Icon)"};
        catTableModel = new DefaultTableModel(catColumns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblAdminCategories = new JTable(catTableModel);
        tblAdminCategories.setRowHeight(32);
        tblAdminCategories.setDefaultRenderer(Object.class, centerRenderer);
        pnlCatLeft.add(new JScrollPane(tblAdminCategories), BorderLayout.CENTER);

        JPanel pnlCatButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlCatButtons.setOpaque(false);
        btnAdminAddCat = new JButton("+ Thêm danh mục chuẩn");
        btnAdminEditIcon = new JButton("✏️ Sửa đổi Icon");

        btnAdminAddCat.setBackground(new Color(46, 204, 113));
        btnAdminAddCat.setForeground(Color.WHITE);
        btnAdminEditIcon.setBackground(new Color(155, 89, 182));
        btnAdminEditIcon.setForeground(Color.WHITE);

        pnlCatButtons.add(btnAdminAddCat);
        pnlCatButtons.add(btnAdminEditIcon);
        pnlCatLeft.add(pnlCatButtons, BorderLayout.SOUTH);

        JPanel pnlCatRight = new JPanel(new BorderLayout(0, 10));
        pnlCatRight.setOpaque(false);
        pnlCatRight.setBorder(BorderFactory.createTitledBorder("Mật độ phân bổ ngân sách người dùng"));
        pnlChartContainer = new JPanel(new BorderLayout());
        pnlChartContainer.setBackground(Color.WHITE);
        pnlCatRight.add(pnlChartContainer, BorderLayout.CENTER);

        pnlCategoryTab.add(pnlCatLeft);
        pnlCategoryTab.add(pnlCatRight);

        tabbedPane.addTab("Quản lý danh mục & Xu hướng", pnlCategoryTab);
        add(tabbedPane, BorderLayout.CENTER);

        JPanel pnlEast = new JPanel(new GridBagLayout());
        pnlEast.setBackground(Color.WHITE);
        pnlEast.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        pnlEast.setPreferredSize(new Dimension(280, 0));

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

        AppSettings settings = SettingsManager.loadSettings();
        txtExchangeRate = new JTextField(
                String.format("%.0f", SettingsManager.getUsdExchangeRate(settings)), 12);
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
        loadAuditLogsMock();
        loadAdminCategoryList();
        loadGlobalTrendChart();

        btnAdminAddCat.addActionListener(e -> handleAdminAddCategory());
        btnAdminEditIcon.addActionListener(e -> handleAdminEditIcon());
    }

    private void loadUserList() {
        tableModel.setRowCount(0);
        try {
            ArrayList<User> userList = userDAO.selectAll();
            if (userList != null) {
                for (User user : userList) {
                    String tinhTrang = "Đang hoạt động";
                    if (user.getRole() != null && user.getRole().equalsIgnoreCase("Banned")) {
                        tinhTrang = "Bị khóa bảo mật";
                    }

                    tableModel.addRow(new Object[]{
                            user.getUserId(),
                            user.getUsername() != null ? user.getUsername() : "Chưa cập nhật",
                            user.getHo_ten() != null ? user.getHo_ten() : "Chưa cập nhật",
                            user.getEmail() != null ? user.getEmail() : "Chưa cập nhật",
                            user.getPhone() != null ? user.getPhone() : "Chưa cập nhật",
                            user.getCreated_at() != null ? user.getCreated_at().toString() : "Chưa cập nhật",
                            tinhTrang
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Lỗi đồng bộ nạp danh sách thành viên: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadAdminCategoryList() {
        catTableModel.setRowCount(0);
        try {
            CategoryDAO catDAO = new CategoryDAO();
            for (Category cat : catDAO.getAllCategories()) {
                catTableModel.addRow(new Object[]{
                        cat.getId(),
                        cat.getName(),
                        cat.getType(),
                        cat.getIcon()
                });
            }
        } catch (Exception e) {
            System.err.println("Lỗi nạp danh mục phía Admin: " + e.getMessage());
        }
    }

    private void handleToggleStatus() {
        int selectedRow = tblUsers.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Hệ thống yêu cầu chọn 1 tài khoản trên bảng thành viên!", "Nhắc nhở", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        String username = tableModel.getValueAt(selectedRow, 1).toString();
        String currentStatus = tableModel.getValueAt(selectedRow, 6).toString();
        String nextStatus = currentStatus.equals("Đang hoạt động") ? "Banned" : "User";

        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận chuyển đổi trạng thái làm việc tài khoản [" + username + "]?", "Xác nhận quyền", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.toggleUserStatus(userId, nextStatus)) {
                loadUserList();
                JOptionPane.showMessageDialog(this, "Đã thực thi đồng bộ khóa tài khoản thành công dưới SQL Server!");
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi kết nối CSDL, không thể khóa!", "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleResetPassword() {
        int selectedRow = tblUsers.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Hệ thống yêu cầu chọn tài khoản cần khôi phục mật khẩu!", "Nhắc nhở", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        String username = tableModel.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận khôi phục mật khẩu tài khoản [" + username + "] về chuỗi gốc: '123456'?", "Cảnh báo bảo mật", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.adminResetPassword(userId, "123456")) {
                JOptionPane.showMessageDialog(this, "Đã mã hóa băm mật khẩu về mặc định '123456' thành công cho tài khoản: " + username);
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi kết nối CSDL, không thể reset mật khẩu!", "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleAdminEditUserFull() {
        int selectedRow = tblUsers.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 tài khoản trên bảng cần chỉnh sửa!", "Nhắc nhở", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        String username = tableModel.getValueAt(selectedRow, 1).toString();
        String currentHoTen = tableModel.getValueAt(selectedRow, 2).toString();
        String currentEmail = tableModel.getValueAt(selectedRow, 3).toString();
        String currentPhone = tableModel.getValueAt(selectedRow, 4).toString();

        JTextField txtEditHoTen = new JTextField(currentHoTen);
        JTextField txtEditEmail = new JTextField(currentEmail);
        JTextField txtEditPhone = new JTextField(currentPhone);
        JTextField txtEditPassword = new JTextField();

        Object[] message = {
                "Tài khoản đang sửa:", new JLabel("<html><b>" + username + "</b></html>"),
                "Họ và tên mới:", txtEditHoTen,
                "Email mới:", txtEditEmail,
                "Số điện thoại mới:", txtEditPhone,
                "Mật khẩu mới (Để trống nếu giữ nguyên mật khẩu cũ):", txtEditPassword
        };

        int option = JOptionPane.showConfirmDialog(this, message, "CẬP NHẬT THÔNG TIN THÀNH VIÊN", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            String hoTen = txtEditHoTen.getText().trim();
            String email = txtEditEmail.getText().trim();
            String phone = txtEditPhone.getText().trim();
            String password = txtEditPassword.getText().trim();

            if (hoTen.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Thông tin cá nhân không được bỏ trống!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                JOptionPane.showMessageDialog(this, "Định dạng Email không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!phone.matches("\\d{10,11}")) {
                JOptionPane.showMessageDialog(this, "Số điện thoại phải gồm từ 10 đến 11 chữ số!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (userDAO.adminUpdateUserFull(userId, hoTen, email, phone, password)) {
                loadUserList();
                JOptionPane.showMessageDialog(this, "Đã cập nhật đồng bộ toàn bộ thông tin mới của tài khoản [" + username + "] xuống CSDL!");
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi kết nối SQL Server, không thể lưu thay đổi!", "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleAdminAddCategory() {
        JTextField txtName = new JTextField();
        javax.swing.JComboBox<String> cbType = new javax.swing.JComboBox<>(new String[]{"Chi", "Thu"});
        JTextField txtIcon = new JTextField("✨");

        Object[] message = {
                "Tên danh mục mới:", txtName,
                "Phân loại dòng tiền:", cbType,
                "Ký hiệu biểu tượng (Icon UTF-8):", txtIcon
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Khởi tạo danh mục hệ thống", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = txtName.getText().trim();
            String type = cbType.getSelectedItem().toString();
            String icon = txtIcon.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tên danh mục không được phép để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            CategoryDAO catDAO = new CategoryDAO();
            if (catDAO.insertCategory(name, type, icon)) {
                JOptionPane.showMessageDialog(this, "Đã khởi tạo thành công danh mục [" + name + "] toàn hệ thống!");
                loadAdminCategoryList();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể thêm, tên danh mục đã tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleAdminEditIcon() {
        int selectedRow = tblAdminCategories.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 dòng trên bảng danh mục để sửa Icon!", "Nhắc nhở", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int catId = Integer.parseInt(catTableModel.getValueAt(selectedRow, 0).toString());
        String catName = catTableModel.getValueAt(selectedRow, 1).toString();
        String catType = catTableModel.getValueAt(selectedRow, 2).toString();
        String currentIcon = catTableModel.getValueAt(selectedRow, 3).toString();

        String newIcon = JOptionPane.showInputDialog(this, "Thay đổi biểu tượng (Icon) cho mục [" + catName + "]:", currentIcon);

        if (newIcon != null && !newIcon.trim().isEmpty()) {
            CategoryDAO catDAO = new CategoryDAO();
            if (catDAO.updateCategory(catId, catName, catType, newIcon.trim())) {
                JOptionPane.showMessageDialog(this, "Đã cập nhật thay đổi Icon mới thành công xuống CSDL SQL Server!");
                loadAdminCategoryList();
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi kết nối CSDL, không thể sửa đổi biểu tượng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadAuditLogsMock() {
        auditLogModel.setRowCount(0);
        auditLogModel.addRow(new Object[]{"AUDIT_991", "buiducviet", "Đăng nhập hệ thống (Phân quyền User)", "2026-05-28 21:05:12", "192.168.1.55"});
        auditLogModel.addRow(new Object[]{"AUDIT_992", "longvu18", "Khởi tạo quỹ tích lũy mục tiêu: Mua Laptop", "2026-05-28 21:08:24", "192.168.1.73"});
        auditLogModel.addRow(new Object[]{"AUDIT_993", "admin", "Hiệu chỉnh hệ thống tỷ giá chuyển đổi ngoại tệ", "2026-05-28 21:10:00", "127.0.0.1"});
        auditLogModel.addRow(new Object[]{"AUDIT_994", "buiducviet", "Kết xuất báo cáo thống kê định kỳ sang file PDF", "2026-05-28 21:14:05", "192.168.1.55"});
    }

    private void loadGlobalTrendChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(52, "Số lượng ví liên kết", "Ăn uống");
        dataset.addValue(34, "Số lượng ví liên kết", "Điện nước");
        dataset.addValue(41, "Số lượng ví liên kết", "Học phí");
        dataset.addValue(19, "Số lượng ví liên kết", "Du lịch");
        dataset.addValue(26, "Số lượng ví liên kết", "Xăng xe");

        JFreeChart chart = ChartFactory.createBarChart(
                null, "Danh mục chi tiêu cá nhân", "Số lượt người dùng thiết lập ngân sách",
                dataset, PlotOrientation.VERTICAL, false, true, false
        );
        chart.setBackgroundPaint(Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(155, 89, 182));
        renderer.setShadowVisible(false);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setBackground(Color.WHITE);
        pnlChartContainer.removeAll();
        pnlChartContainer.add(chartPanel, BorderLayout.CENTER);
    }

    private void handleUpdateRate() {
        String rateText = txtExchangeRate.getText().trim();
        try {
            double rate = Double.parseDouble(rateText);
            if (!Double.isFinite(rate) || rate <= 0) {
                JOptionPane.showMessageDialog(this, "Tỷ giá phải lớn hơn 0!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            AppSettings settings = SettingsManager.loadSettings();
            settings.setUsdExchangeRate(rate);
            if (SettingsManager.saveSettings(settings)) {
                txtExchangeRate.setText(String.format("%.0f", rate));
                JOptionPane.showMessageDialog(this,
                        "Đã cập nhật tỷ giá mới: 1 USD = " + String.format("%,.0f", rate) + " VND");
            } else {
                JOptionPane.showMessageDialog(this, "Không thể lưu tỷ giá!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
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
