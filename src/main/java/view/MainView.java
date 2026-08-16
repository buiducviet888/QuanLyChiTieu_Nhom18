package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Paint;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import com.formdev.flatlaf.FlatLightLaf;

import DAO.CategoryDAO;
import DAO.GiaoDichDAO;
import DAO.ReportDAO;
import DAO.UserDAO;
import model.AppSettings;
import model.Category;
import model.User;
import util.BackupRestoreUtil;
import util.ReportExportUtil;
import util.SettingsManager;
import util.UserSession;

public class MainView extends JFrame {
    private static final DateTimeFormatter INPUT_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private DefaultTableModel recentTableModel;
    private DefaultTableModel reportTableModel;
    private SpendingPanel spendingPage;
    private FinancialAnalysisPanel analysisPage;
    private JPanel mainContent;
    private CardLayout cardLayout;

    private final GiaoDichDAO giaoDichDAO = new GiaoDichDAO();
    private final UserDAO userDAO = new UserDAO();
    private final ReportDAO reportDAO = new ReportDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private JTextField txtFullName;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JPasswordField txtCurrentPassword;
    private JPasswordField txtNewPassword;
    private JPasswordField txtConfirmPassword;
    private JLabel lblAccountInfo;
    private JLabel lblCreatedAt;
    private JLabel lblCurrencyHint;

    private JComboBox<String> cbCurrency;
    private JComboBox<String> cbDatePattern;

    private JTextField txtReportFrom;
    private JTextField txtReportTo;
    private JLabel lblReportSummary;

    private AppSettings appSettings;

    public MainView() {
        appSettings = SettingsManager.loadSettings();

        setTitle("Quản Lý Chi Tiêu - Nhóm 18");
        setSize(1400, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);

        spendingPage = new SpendingPanel();
        mainContent.add(createDashboardPanel(), "trang_chu");
        mainContent.add(spendingPage, "chi_tieu");
        mainContent.add(createReportPanel(), "bao_cao");
        mainContent.add(createSettingsPanel(), "cai_dat");

        add(createSidebar(), BorderLayout.WEST);
        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(41, 128, 185));
        sidebar.setPreferredSize(new Dimension(170, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 2, 20, 8));

        JLabel lblLogo = new JLabel("QUẢN LÝ");
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Dialog", Font.BOLD, 18));
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblLogo);
        sidebar.add(Box.createRigidArea(new Dimension(0, 30)));

        String[] menuItems = {
                "Trang chủ",
                "Phân tích",
                "Chi tiêu",
                "Báo cáo",
                "Cài đặt"
        };

        for (String item : menuItems) {
            JButton btn = createMenuButton(item);
            btn.setMaximumSize(new Dimension(155, 40));
            btn.setFont(new Font("Dialog", Font.PLAIN, 14));
            btn.addActionListener(e -> handleMenuClick(item));
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        }

        return sidebar;
    }

    private void handleMenuClick(String item) {
        if (item.contains("Trang chủ")) {
            cardLayout.show(mainContent, "trang_chu");
        } else if (item.contains("Phân tích")) {
            showAnalysisPage(LocalDate.now().getYear());
        } else if (item.contains("Chi tiêu")) {
            cardLayout.show(mainContent, "chi_tieu");
        } else if (item.contains("Báo cáo")) {
            refreshReportData();
            cardLayout.show(mainContent, "bao_cao");
        } else if (item.contains("Cài đặt")) {
            refreshSettingsFields();
            cardLayout.show(mainContent, "cai_dat");
        }

        mainContent.revalidate();
        mainContent.repaint();
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setContentAreaFilled(true);
                button.setBackground(new Color(52, 152, 219));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setContentAreaFilled(false);
            }
        });
        return button;
    }

    private JPanel createDashboardPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 25));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        mainPanel.setBackground(new Color(248, 249, 252));

        List<String> dsThang = giaoDichDAO.getDanhSachThangCoData();
        DefaultComboBoxModel<String> comboModel = new DefaultComboBoxModel<>();
        for (String thang : dsThang) {
            comboModel.addElement(thang);
        }

        JComboBox<String> cbMonth = new JComboBox<>(comboModel);
        if (comboModel.getSize() > 0) {
            cbMonth.setSelectedIndex(0);
        }

        JPanel dynamicContent = new JPanel(new BorderLayout(0, 25));
        dynamicContent.setOpaque(false);

        Runnable refreshUI = () -> {
            dynamicContent.removeAll();
            String selected = (String) cbMonth.getSelectedItem();
            if (selected == null) {
                return;
            }

            String[] dateParts = selected.replaceAll("[^0-9/]", "").split("/");
            if (dateParts.length < 2) {
                JOptionPane.showMessageDialog(mainPanel,
                        "Không đọc được tháng/năm từ dữ liệu: " + selected,
                        "Lỗi dữ liệu",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            int month = Integer.parseInt(dateParts[0]);
            int year = Integer.parseInt(dateParts[1]);

            List<Object[]> dsHanMuc = giaoDichDAO.getDanhSachHanMuc(month, year);
            double tongThuThang = giaoDichDAO.getTongThuTheoThang(month, year);
            double tongChiThang = giaoDichDAO.getTongChiTheoThang(month, year);
            double tongTichLuy = giaoDichDAO.getTongTienTichLuy();
            double tongSoDuThucTe = giaoDichDAO.getTongSoDuThucTe();

            JPanel cardPanel = new JPanel(new GridLayout(1, 4, 20, 0));
            cardPanel.setOpaque(false);
            cardPanel.add(createStatCard("TỔNG SỐ DƯ", SettingsManager.formatCurrency(tongSoDuThucTe, appSettings), new Color(41, 128, 185)));
            cardPanel.add(createStatCard("THU NHẬP THÁNG", SettingsManager.formatCurrency(tongThuThang, appSettings), new Color(46, 204, 113)));
            cardPanel.add(createStatCard("CHI TIÊU THÁNG", SettingsManager.formatCurrency(tongChiThang, appSettings), new Color(231, 76, 60)));
            cardPanel.add(createStatCard("TỔNG TÍCH LŨY", SettingsManager.formatCurrency(tongTichLuy, appSettings), new Color(243, 156, 18)));
            dynamicContent.add(cardPanel, BorderLayout.NORTH);

            JPanel centerContent = new JPanel(new GridBagLayout());
            centerContent.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.BOTH;

            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.gridwidth = 2;
            gbc.weightx = 1.0;
            gbc.weighty = 0.8;
            gbc.insets = new Insets(0, 0, 20, 0);
            centerContent.add(createRecentTablePanel(), gbc);

            JPanel filterArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            filterArea.setOpaque(false);
            filterArea.add(new JLabel("Tình hình tài chính tháng: "));
            filterArea.add(cbMonth);
            gbc.gridy = 1;
            gbc.weighty = 0.05;
            gbc.insets = new Insets(0, 0, 10, 0);
            centerContent.add(filterArea, gbc);

            gbc.gridy = 2;
            gbc.gridx = 0;
            gbc.gridwidth = 1;
            gbc.weightx = 0.3;
            gbc.weighty = 0.4;
            gbc.insets = new Insets(0, 0, 0, 0);
            centerContent.add(createBarChartPanel(tongThuThang, tongChiThang), gbc);

            gbc.gridx = 1;
            gbc.weightx = 0.7;
            gbc.weighty = 0.6;
            gbc.insets = new Insets(0, 20, 0, 0);
            centerContent.add(createPieChartPanel(dsHanMuc), gbc);

            dynamicContent.add(centerContent, BorderLayout.CENTER);
            dynamicContent.revalidate();
            dynamicContent.repaint();
        };

        cbMonth.addActionListener(e -> refreshUI.run());
        refreshUI.run();
        mainPanel.add(dynamicContent, BorderLayout.CENTER);
        return mainPanel;
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(new Color(255, 255, 255, 200));
        JLabel lblValue = new JLabel(value);
        lblValue.setForeground(Color.WHITE);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 26));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createRecentTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));

        JPanel toolBar = new JPanel(new BorderLayout());
        toolBar.setBackground(Color.WHITE);
        toolBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        toolBar.add(new JLabel("GIAO DỊCH GẦN ĐÂY"), BorderLayout.WEST);

        JButton btnAll = new JButton("Xem chi tiết");
        btnAll.setForeground(new Color(41, 128, 185));
        btnAll.setBorderPainted(false);
        btnAll.setContentAreaFilled(false);
        btnAll.addActionListener(e -> cardLayout.show(mainContent, "chi_tieu"));
        toolBar.add(btnAll, BorderLayout.EAST);

        recentTableModel = new DefaultTableModel(new String[]{"ID", "Tên giao dịch", "Số tiền", "Loại", "Danh mục", "Ngày"}, 0);
        List<Object[]> recent = giaoDichDAO.getTopRecentGiaoDich(8);
        for (Object[] row : recent) {
            recentTableModel.addRow(new Object[]{
                    row[0],
                    row[1],
                    SettingsManager.formatCurrency((Double) row[2], appSettings),
                    row[3],
                    row[4],
                    row[5]
            });
        }

        JTable table = new JTable(recentTableModel);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(245, 247, 250));
        table.removeColumn(table.getColumnModel().getColumn(0));

        panel.add(toolBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBarChartPanel(double thu, double chi) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(SettingsManager.convertCurrency(thu, appSettings), "S", "Thu");
        dataset.addValue(SettingsManager.convertCurrency(chi, appSettings), "S", "Chi");

        JFreeChart chart = ChartFactory.createBarChart(
                "Tình hình Thu - Chi",
                "Số tiền (" + SettingsManager.getCurrencyCode(appSettings) + ")",
                "",
                dataset,
                PlotOrientation.VERTICAL,
                false,
                true,
                false
        );

        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 18));
        chart.setBackgroundPaint(Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        DecimalFormatSymbols axisSymbols = new DecimalFormatSymbols(Locale.US);
        rangeAxis.setNumberFormatOverride(new DecimalFormat(
                SettingsManager.isUsd(appSettings) ? "#,##0.00" : "#,##0",
                axisSymbols));
        plot.getDomainAxis().setTickLabelsVisible(false);
        plot.getDomainAxis().setLowerMargin(0.2);
        plot.getDomainAxis().setUpperMargin(0.2);

        BarRenderer renderer = new BarRenderer() {
            @Override
            public Paint getItemPaint(int row, int col) {
                return (col == 0) ? new Color(46, 204, 113) : new Color(231, 76, 60);
            }
        };
        renderer.setMaximumBarWidth(0.2);
        renderer.setItemMargin(0.1);
        renderer.setShadowVisible(false);
        plot.setRenderer(renderer);

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(180, 200));
        chartPanel.setBackground(Color.WHITE);
        container.add(chartPanel, BorderLayout.CENTER);

        JPanel legendPanel = new JPanel();
        legendPanel.setLayout(new BoxLayout(legendPanel, BoxLayout.Y_AXIS));
        legendPanel.setBackground(Color.WHITE);
        legendPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        Font legendFont = new Font("Segoe UI", Font.BOLD, 14);

        JLabel lblThu = new JLabel("Thu: " + SettingsManager.formatCurrency(thu, appSettings));
        lblThu.setFont(legendFont);
        lblThu.setForeground(new Color(46, 204, 113));
        lblThu.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblChi = new JLabel("Chi: " + SettingsManager.formatCurrency(chi, appSettings));
        lblChi.setFont(legendFont);
        lblChi.setForeground(new Color(231, 76, 60));
        lblChi.setAlignmentX(Component.CENTER_ALIGNMENT);

        legendPanel.add(lblThu);
        legendPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        legendPanel.add(lblChi);

        container.add(legendPanel, BorderLayout.SOUTH);
        return container;
    }

    private JPanel createPieChartPanel(List<Object[]> ds) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        for (Object[] hm : ds) {
            if ((double) hm[2] > 0) {
                dataset.setValue(hm[0].toString(),
                        SettingsManager.convertCurrency((double) hm[2], appSettings));
            }
        }

        JFreeChart chart = ChartFactory.createPieChart("Cơ cấu chi tiêu tháng", dataset, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setLabelGenerator(new org.jfree.chart.labels.StandardPieSectionLabelGenerator("{2}"));
        plot.setLabelFont(new Font("Segoe UI", Font.BOLD, 13));
        plot.setLabelBackgroundPaint(null);
        plot.setLabelOutlinePaint(null);
        plot.setLabelShadowPaint(null);
        plot.setLabelLinkPaint(new Color(185, 79, 41, 255));
        chart.getLegend().setItemFont(new Font("Segoe UI", Font.PLAIN, 12));
        chart.getLegend().setBackgroundPaint(Color.WHITE);
        chart.getLegend().setBorder(0, 0, 0, 0);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setPreferredSize(new Dimension(1200, 800));
        chartPanel.setMaximumDrawWidth(2000);
        chartPanel.setMaximumDrawHeight(1000);
        return chartPanel;
    }

    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(new Color(248, 249, 252));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Báo cáo chi tiêu");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        panel.add(title, BorderLayout.NORTH);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setOpaque(true);
        top.setBackground(Color.WHITE);
        top.setBorder(createSoftCardBorder());
        txtReportFrom = new JTextField(10);
        txtReportTo = new JTextField(10);

        LocalDate now = LocalDate.now();
        txtReportFrom.setText(now.withDayOfMonth(1).format(INPUT_DATE_FORMAT));
        txtReportTo.setText(now.format(INPUT_DATE_FORMAT));

        JButton btnRefresh = createPrimaryButton("Xem báo cáo", new Color(41, 128, 185));
        JButton btnExportExcel = createPrimaryButton("Xuất Excel", new Color(39, 174, 96));
        JButton btnExportPdf = createPrimaryButton("Xuất PDF", new Color(192, 57, 43));

        btnRefresh.addActionListener(e -> refreshReportData());
        btnExportExcel.addActionListener(e -> exportReport("excel"));
        btnExportPdf.addActionListener(e -> exportReport("pdf"));

        top.add(new JLabel("Từ ngày (yyyy-MM-dd):"));
        top.add(txtReportFrom);
        top.add(new JLabel("Đến ngày:"));
        top.add(txtReportTo);
        top.add(btnRefresh);
        top.add(btnExportExcel);
        top.add(btnExportPdf);

        reportTableModel = new DefaultTableModel(new String[]{"STT", "Danh mục", "Số tiền", "Tỷ lệ (%)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable reportTable = new JTable(reportTableModel);
        reportTable.setRowHeight(32);
        reportTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        reportTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        lblReportSummary = new JLabel("Chưa có dữ liệu báo cáo.");
        lblReportSummary.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblReportSummary.setBorder(BorderFactory.createEmptyBorder(4, 8, 0, 0));

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(top, BorderLayout.NORTH);
        JScrollPane reportScroll = new JScrollPane(reportTable);
        reportScroll.setBorder(createSoftCardBorder());
        center.add(reportScroll, BorderLayout.CENTER);
        center.add(lblReportSummary, BorderLayout.SOUTH);

        panel.add(center, BorderLayout.CENTER);
        refreshReportData();
        return panel;
    }

    private JPanel createSettingsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 20));
        wrapper.setBackground(new Color(248, 249, 252));
        wrapper.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Cài đặt");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        wrapper.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel accountPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        accountPanel.setOpaque(false);
        accountPanel.add(createProfilePanel());
        accountPanel.add(createSecurityPanel());
        accountPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel systemPanel = createSystemSettingsPanel();
        systemPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel categoryPanel = createCategoryManagementPanel();
        categoryPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel backupPanel = createBackupRestorePanel();
        backupPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(accountPanel);
        content.add(Box.createRigidArea(new Dimension(0, 20)));
        content.add(systemPanel);
        content.add(Box.createRigidArea(new Dimension(0, 20)));
        content.add(categoryPanel);
        content.add(Box.createRigidArea(new Dimension(0, 20)));
        content.add(backupPanel);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        wrapper.add(scrollPane, BorderLayout.CENTER);

        refreshSettingsFields();
        return wrapper;
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(createSectionBorder());
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));

        GridBagConstraints gbc = baseConstraints();

        JLabel sectionTitle = new JLabel("Thông tin tài khoản");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(sectionTitle, gbc);

        lblAccountInfo = new JLabel();
        gbc.gridy = 1;
        panel.add(lblAccountInfo, gbc);

        lblCreatedAt = new JLabel();
        gbc.gridy = 2;
        panel.add(lblCreatedAt, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(new JLabel("Họ và tên:"), gbc);
        txtFullName = new JTextField(20);
        gbc.gridx = 1;
        panel.add(txtFullName, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        panel.add(new JLabel("Email:"), gbc);
        txtEmail = new JTextField(20);
        gbc.gridx = 1;
        panel.add(txtEmail, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        panel.add(new JLabel("Số điện thoại:"), gbc);
        txtPhone = new JTextField(20);
        gbc.gridx = 1;
        panel.add(txtPhone, gbc);

        JButton btnSaveProfile = new JButton("Lưu thông tin");
        btnSaveProfile.setBackground(new Color(46, 204, 113));
        btnSaveProfile.setForeground(Color.WHITE);
        btnSaveProfile.addActionListener(e -> handleUpdateProfile());
        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnSaveProfile, gbc);

        return panel;
    }

    private JPanel createSecurityPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(createSectionBorder());
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));

        GridBagConstraints gbc = baseConstraints();

        JLabel sectionTitle = new JLabel("Bảo mật");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(sectionTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Mật khẩu hiện tại:"), gbc);
        txtCurrentPassword = new JPasswordField(20);
        gbc.gridx = 1;
        panel.add(txtCurrentPassword, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Mật khẩu mới:"), gbc);
        txtNewPassword = new JPasswordField(20);
        gbc.gridx = 1;
        panel.add(txtNewPassword, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(new JLabel("Nhập lại mật khẩu:"), gbc);
        txtConfirmPassword = new JPasswordField(20);
        gbc.gridx = 1;
        panel.add(txtConfirmPassword, gbc);

        JButton btnChangePassword = new JButton("Đổi mật khẩu");
        btnChangePassword.setBackground(new Color(41, 128, 185));
        btnChangePassword.setForeground(Color.WHITE);
        btnChangePassword.addActionListener(e -> handleChangePassword());
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnChangePassword, gbc);

        JButton btnLogout = new JButton("Đăng xuất");
        btnLogout.setBackground(new Color(231, 76, 60));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.addActionListener(e -> handleLogout());
        gbc.gridy = 5;
        panel.add(btnLogout, gbc);

        return panel;
    }

    private JPanel createSystemSettingsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(createSectionBorder());
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        GridBagConstraints gbc = baseConstraints();
        JLabel title = new JLabel("Cấu hình hệ thống");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Đơn vị hiển thị tiền:"), gbc);
        cbCurrency = new JComboBox<>(new String[]{"VND", "USD"});
        gbc.gridx = 1;
        panel.add(cbCurrency, gbc);
        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Định dạng ngày:"), gbc);
        cbDatePattern = new JComboBox<>(new String[]{"dd/MM/yyyy", "yyyy-MM-dd", "MM/dd/yyyy"});
        gbc.gridx = 1;
        panel.add(cbDatePattern, gbc);
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        lblCurrencyHint = new JLabel(SettingsManager.getCurrencyHint(appSettings));
        lblCurrencyHint.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblCurrencyHint.setForeground(new Color(90, 105, 120));
        panel.add(lblCurrencyHint, gbc);
        JButton btnSave = createPrimaryButton("Lưu cấu hình", new Color(52, 152, 219));
        btnSave.addActionListener(e -> saveSystemSettings());
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnSave, gbc);
        return panel;
    }

    private JPanel createCategoryManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(createSectionBorder());
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JLabel title = new JLabel("Quản lý danh mục");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JLabel desc = new JLabel("Thêm, sửa, xóa danh mục dùng cho chi tiêu, thu nhập và hạn mức.");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton btnOpen = createPrimaryButton("Mở quản lý danh mục", new Color(142, 68, 173));
        btnOpen.addActionListener(e -> showCategoryManagerDialog());

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(Box.createRigidArea(new Dimension(0, 8)));
        left.add(desc);

        panel.add(left, BorderLayout.CENTER);
        panel.add(btnOpen, BorderLayout.EAST);
        return panel;
    }

    private JPanel createBackupRestorePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(createSectionBorder());
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        JLabel title = new JLabel("Sao lưu và phục hồi");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JLabel desc = new JLabel("Xuất dữ liệu tài khoản hiện tại ra file SQL backup hoặc phục hồi lại khi cần.");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton btnBackup = createPrimaryButton("Sao lưu dữ liệu", new Color(230, 126, 34));
        btnBackup.addActionListener(e -> backupCurrentUserData());
        JButton btnRestore = createPrimaryButton("Phục hồi dữ liệu", new Color(52, 73, 94));
        btnRestore.addActionListener(e -> restoreCurrentUserData());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnBackup);
        btnPanel.add(btnRestore);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(Box.createRigidArea(new Dimension(0, 8)));
        left.add(desc);

        panel.add(left, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.EAST);
        return panel;
    }

    private GridBagConstraints baseConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private javax.swing.border.Border createSectionBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)
        );
    }

    private javax.swing.border.Border createSoftCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );
    }

    private JButton createPrimaryButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void refreshSettingsFields() {
        User user = UserSession.currentUser;
        if (user == null) {
            return;
        }

        if (lblAccountInfo != null) {
            lblAccountInfo.setText("Tài khoản: " + user.getUsername());
        }
        if (lblCreatedAt != null) {
            lblCreatedAt.setText("Ngày tạo: " + (user.getCreated_at() != null ? user.getCreated_at().toString() : "Không có dữ liệu"));
        }
        if (txtFullName != null) {
            txtFullName.setText(user.getHo_ten() != null ? user.getHo_ten() : "");
        }
        if (txtEmail != null) {
            txtEmail.setText(user.getEmail() != null ? user.getEmail() : "");
        }
        if (txtPhone != null) {
            txtPhone.setText(user.getPhone() != null ? user.getPhone() : "");
        }
        if (txtCurrentPassword != null) {
            txtCurrentPassword.setText("");
            txtNewPassword.setText("");
            txtConfirmPassword.setText("");
        }
        if (cbCurrency != null) {
            cbCurrency.setSelectedItem(SettingsManager.normalizeCurrency(appSettings.getCurrencySymbol()));
        }
        if (cbDatePattern != null) {
            cbDatePattern.setSelectedItem(appSettings.getDatePattern());
        }
        if (lblCurrencyHint != null) {
            lblCurrencyHint.setText(SettingsManager.getCurrencyHint(appSettings));
        }
    }

    private void handleUpdateProfile() {
        User user = UserSession.currentUser;
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Phiên đăng nhập đã hết. Vui lòng đăng nhập lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin cá nhân.", "Nhắc nhở", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this, "Email không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!phone.matches("\\d{10,11}")) {
            JOptionPane.showMessageDialog(this, "Số điện thoại phải từ 10 đến 11 chữ số!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean updated = userDAO.updateProfile(user.getUserId(), fullName, email, phone);
        if (!updated) {
            JOptionPane.showMessageDialog(this, "Không thể cập nhật thông tin tài khoản.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        user.setHo_ten(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        refreshSettingsFields();
        JOptionPane.showMessageDialog(this, "Đã cập nhật thông tin tài khoản.");
    }

    private void handleChangePassword() {
        User user = UserSession.currentUser;
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Phiên đăng nhập đã hết. Vui lòng đăng nhập lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String currentPassword = new String(txtCurrentPassword.getPassword());
        String newPassword = new String(txtNewPassword.getPassword());
        String confirmPassword = new String(txtConfirmPassword.getPassword());

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin đổi mật khẩu.", "Nhắc nhở", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (newPassword.length() < 3) {
            JOptionPane.showMessageDialog(this, "Mật khẩu mới phải có ít nhất 3 ký tự.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu mới nhập lại không khớp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean changed = userDAO.changePassword(user.getUserId(), currentPassword, newPassword);
        if (!changed) {
            JOptionPane.showMessageDialog(this, "Mật khẩu hiện tại không đúng hoặc hệ thống chưa cập nhật được.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        txtCurrentPassword.setText("");
        txtNewPassword.setText("");
        txtConfirmPassword.setText("");
        JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công.");
    }

    private void handleLogout() {
        UserSession.currentUser = null;
        dispose();
        new LoginView().setVisible(true);
    }

    private void saveSystemSettings() {
        AppSettings newSettings = new AppSettings(
                SettingsManager.normalizeCurrency(String.valueOf(cbCurrency.getSelectedItem())),
                String.valueOf(cbDatePattern.getSelectedItem()),
                appSettings.getUsdExchangeRate()
        );
        if (SettingsManager.saveSettings(newSettings)) {
            appSettings = newSettings;
            rebuildMainContent("cai_dat");
            JOptionPane.showMessageDialog(this, "Đã lưu cấu hình hệ thống.");
        } else {
            JOptionPane.showMessageDialog(this, "Không thể lưu cấu hình hệ thống.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rebuildMainContent(String cardToShow) {
        mainContent.removeAll();
        spendingPage = new SpendingPanel();
        analysisPage = null;
        mainContent.add(createDashboardPanel(), "trang_chu");
        mainContent.add(spendingPage, "chi_tieu");
        mainContent.add(createReportPanel(), "bao_cao");
        mainContent.add(createSettingsPanel(), "cai_dat");
        mainContent.revalidate();
        mainContent.repaint();
        refreshSettingsFields();
        refreshReportData();
        cardLayout.show(mainContent, cardToShow);
    }

    private void refreshReportData() {
        if (reportTableModel == null || txtReportFrom == null || txtReportTo == null) {
            return;
        }

        LocalDate fromDate;
        LocalDate toDate;
        try {
            fromDate = parseInputDate(txtReportFrom.getText().trim());
            toDate = parseInputDate(txtReportTo.getText().trim());
        } catch (DateTimeParseException ex) {
            lblReportSummary.setText("Ngày không hợp lệ. Dùng định dạng yyyy-MM-dd.");
            return;
        }

        if (toDate.isBefore(fromDate)) {
            lblReportSummary.setText("Ngày kết thúc phải lớn hơn hoặc bằng ngày bắt đầu.");
            return;
        }

        List<Object[]> rows = reportDAO.getExpenseSummary(fromDate, toDate);
        double total = reportDAO.getTotalExpense(fromDate, toDate);

        reportTableModel.setRowCount(0);
        for (int i = 0; i < rows.size(); i++) {
            Object[] row = rows.get(i);
            reportTableModel.addRow(new Object[]{
                    i + 1,
                    row[0],
                    SettingsManager.formatCurrency((double) row[1], appSettings),
                    String.format("%.2f", (double) row[2])
            });
        }

        String summaryText = "Tổng chi tiêu từ " + SettingsManager.formatDate(fromDate, appSettings)
                + " đến " + SettingsManager.formatDate(toDate, appSettings)
                + ": " + SettingsManager.formatCurrency(total, appSettings);
        lblReportSummary.setText(summaryText);
    }

    private void exportReport(String type) {
        try {
            LocalDate fromDate = parseInputDate(txtReportFrom.getText().trim());
            LocalDate toDate = parseInputDate(txtReportTo.getText().trim());
            List<Object[]> rows = reportDAO.getExpenseSummary(fromDate, toDate);
            double total = reportDAO.getTotalExpense(fromDate, toDate);

            if (rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Không có dữ liệu để xuất báo cáo.", "Nhắc nhở", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new java.io.File(type.equals("excel") ? "bao-cao-chi-tieu.xls" : "bao-cao-chi-tieu.pdf"));
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }

            Path path = chooser.getSelectedFile().toPath();
            String createdBy = UserSession.currentUser != null
                    ? (UserSession.currentUser.getHo_ten() != null && !UserSession.currentUser.getHo_ten().isBlank()
                    ? UserSession.currentUser.getHo_ten()
                    : UserSession.currentUser.getUsername())
                    : "Nguoi dung";

            if (type.equals("excel")) {
                ReportExportUtil.exportExcel(path, fromDate, toDate, rows, total, createdBy, appSettings);
            } else {
                ReportExportUtil.exportPdf(path, fromDate, toDate, rows, total, createdBy, appSettings);
            }

            JOptionPane.showMessageDialog(this, "Đã xuất báo cáo thành công.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể xuất báo cáo: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showCategoryManagerDialog() {
        JDialog dialog = new JDialog(this, "Quản lý danh mục", true);
        dialog.setSize(700, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(0, 10));

        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Tên danh mục", "Loại", "Icon"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        Runnable reloadTable = () -> {
            model.setRowCount(0);
            for (Category category : categoryDAO.getAllCategories()) {
                model.addRow(new Object[]{category.getId(), category.getName(), category.getType(), category.getIcon()});
            }
        };
        reloadTable.run();

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAdd = new JButton("Thêm");
        JButton btnEdit = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnRefresh = new JButton("Làm mới");

        btnAdd.addActionListener(e -> {
            if (showCategoryEditor(null)) {
                reloadTable.run();
            }
        });

        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(dialog, "Hãy chọn một danh mục để sửa.");
                return;
            }
            Category category = new Category(
                    Integer.parseInt(table.getValueAt(row, 0).toString()),
                    String.valueOf(table.getValueAt(row, 1)),
                    String.valueOf(table.getValueAt(row, 2)),
                    String.valueOf(table.getValueAt(row, 3))
            );
            if (showCategoryEditor(category)) {
                reloadTable.run();
            }
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(dialog, "Hãy chọn một danh mục để xóa.");
                return;
            }

            int id = Integer.parseInt(table.getValueAt(row, 0).toString());
            String name = String.valueOf(table.getValueAt(row, 1));
            if (categoryDAO.isCategoryInUse(id)) {
                JOptionPane.showMessageDialog(dialog, "Danh mục [" + name + "] đang được sử dụng nên chưa thể xóa.", "Nhắc nhở", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(dialog, "Xóa danh mục [" + name + "]?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (categoryDAO.deleteCategory(id)) {
                    reloadTable.run();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Không thể xóa danh mục.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnRefresh.addActionListener(e -> reloadTable.run());

        actions.add(btnAdd);
        actions.add(btnEdit);
        actions.add(btnDelete);
        actions.add(btnRefresh);

        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private boolean showCategoryEditor(Category category) {
        JTextField txtName = new JTextField(category != null ? category.getName() : "");
        JComboBox<String> cbType = new JComboBox<>(new String[]{"Chi", "Thu"});
        cbType.setSelectedItem(category != null ? category.getType() : "Chi");
        JTextField txtIcon = new JTextField(category != null ? category.getIcon() : "*");

        Object[] message = {
                "Tên danh mục:", txtName,
                "Loại danh mục:", cbType,
                "Icon:", txtIcon
        };

        int option = JOptionPane.showConfirmDialog(this, message, category == null ? "Thêm danh mục" : "Sửa danh mục", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) {
            return false;
        }

        String name = txtName.getText().trim();
        String type = String.valueOf(cbType.getSelectedItem());
        String icon = txtIcon.getText().trim().isEmpty() ? "*" : txtIcon.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên danh mục không được để trống.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        Integer excludeId = category != null ? category.getId() : null;
        if (categoryDAO.isNameExists(name, excludeId)) {
            JOptionPane.showMessageDialog(this, "Tên danh mục đã tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        boolean success = category == null
                ? categoryDAO.insertCategory(name, type, icon)
                : categoryDAO.updateCategory(category.getId(), name, type, icon);

        if (!success) {
            JOptionPane.showMessageDialog(this, "Không thể lưu danh mục.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
        return success;
    }

    private void backupCurrentUserData() {
        if (UserSession.currentUser == null) {
            JOptionPane.showMessageDialog(this, "Bạn cần đăng nhập để sao lưu dữ liệu.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("backup-user-" + UserSession.currentUser.getUserId() + ".sql"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            BackupRestoreUtil.backupCurrentUser(chooser.getSelectedFile().toPath());
            JOptionPane.showMessageDialog(this, "Đã sao lưu dữ liệu thành công.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể sao lưu dữ liệu: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void restoreCurrentUserData() {
        if (UserSession.currentUser == null) {
            JOptionPane.showMessageDialog(this, "Bạn cần đăng nhập để phục hồi dữ liệu.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Phục hồi sẽ ghi đè dữ liệu hiện tại của tài khoản này. Bạn có muốn tiếp tục không?",
                "Xác nhận phục hồi",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            BackupRestoreUtil.restoreCurrentUser(chooser.getSelectedFile().toPath());
            User freshUser = userDAO.getUserById(UserSession.currentUser.getUserId());
            if (freshUser != null) {
                UserSession.currentUser = freshUser;
            }
            rebuildMainContent("cai_dat");
            JOptionPane.showMessageDialog(this, "Đã phục hồi dữ liệu thành công.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể phục hồi dữ liệu: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private LocalDate parseInputDate(String value) {
        return LocalDate.parse(value, INPUT_DATE_FORMAT);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }
        EventQueue.invokeLater(() -> new MainView().setVisible(true));
    }

    private void showAnalysisPage(int year) {
        List<Integer> danhSachNam = giaoDichDAO.getDanhSachNamCoData();

        int currentMonth = LocalDate.now().getMonthValue();
        double thu = giaoDichDAO.getTongThuTheoThang(currentMonth, year);
        double chi = giaoDichDAO.getTongChiTheoThang(currentMonth, year);
        double du = giaoDichDAO.getTongSoDuThucTe();

        java.util.Map<Integer, double[]> dataNam = giaoDichDAO.getThongKeTheoNam(year);
        java.util.Map<String, double[]> dataDM = giaoDichDAO.getSoSanhDanhMucTheoNam(year);

        analysisPage = new FinancialAnalysisPanel(thu, chi, du, dataNam, dataDM, year,
                giaoDichDAO, appSettings);

        analysisPage.getCbYear().removeAllItems();
        for (Integer nam : danhSachNam) {
            analysisPage.getCbYear().addItem(nam);
        }
        analysisPage.getCbYear().setSelectedItem(year);

        analysisPage.getCbYear().addActionListener(e -> {
            if (analysisPage.getCbYear().getSelectedItem() != null) {
                int selected = (int) analysisPage.getCbYear().getSelectedItem();
                if (selected != year) {
                    showAnalysisPage(selected);
                }
            }
        });

        for (Component component : mainContent.getComponents()) {
            if (component instanceof FinancialAnalysisPanel) {
                mainContent.remove(component);
                break;
            }
        }

        mainContent.add(analysisPage, "phan_tich");
        cardLayout.show(mainContent, "phan_tich");
        mainContent.revalidate();
        mainContent.repaint();
    }
}
