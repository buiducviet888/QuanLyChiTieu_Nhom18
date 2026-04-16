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
import java.util.List;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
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
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import com.formdev.flatlaf.FlatLightLaf;

import DAO.GiaoDichDAO;
public class MainView extends JFrame {
    private DefaultTableModel tableModel;
    private SpendingPanel spendingPage;
    private JPanel mainContent;
    private CardLayout cardLayout;
    private GiaoDichDAO giaoDichDAO = new GiaoDichDAO();

    // KHỞI TẠO GIAO DIỆN CHÍNH (CONSTRUCTOR)
    public MainView() {
        setTitle("Quản Lý Chi Tiêu - Nhóm 18");
        setSize(1400, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);

        spendingPage = new SpendingPanel();
        JPanel dashboardPage = createDashboardPanel();

        mainContent.add(dashboardPage, "trang_chu");
        mainContent.add(spendingPage, "chi_tieu");

        add(createSidebar(), BorderLayout.WEST);
        add(mainContent, BorderLayout.CENTER);
    }

    // TẠO THANH MENU
    private JPanel createSidebar() {
        JPanel s = new JPanel();
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));
        s.setBackground(new Color(41, 128, 185));
        s.setPreferredSize(new Dimension(170, 0));
        s.setBorder(BorderFactory.createEmptyBorder(20, 2, 20, 8));

        JLabel lblLogo = new JLabel("\uD83D\uDCB0 QUẢN LÝ");
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Dialog", Font.BOLD, 18));
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        s.add(lblLogo);
        s.add(Box.createRigidArea(new Dimension(0, 30)));
        //  Danh sách Menu dùng
        String[] menuItems = {
                "\uD83C\uDFE0 Trang chủ",
                "\uD83D\uDCCA Phân tích",
                "\uD83D\uDCB8 Chi tiêu",
                "\uD83D\uDCCA Báo cáo",
                "\u2699\uFE0F Cài đặt"
        };

        for (String item : menuItems) {
            JButton btn = createMenuButton(item);
            btn.setMaximumSize(new Dimension(155, 40));
            btn.setFont(new Font("Dialog", Font.PLAIN, 14));

            btn.addActionListener(e -> {
                //  Xử lý Trang chủ
                if (item.contains("Trang chủ")) {
                    // Làm mới Dashboard để cập nhật số liệu mới nhất từ DB
                    mainContent.add(createDashboardPanel(), "trang_chu");
                    cardLayout.show(mainContent, "trang_chu");
                }
                else if (item.contains("Phân tích")) {
                    showAnalysisPage(java.time.LocalDate.now().getYear());
                }

                else if (item.contains("Chi tiêu")) {
                    cardLayout.show(mainContent, "chi_tieu");
                }
                else if (item.contains("Báo cáo")) {
                    cardLayout.show(mainContent, "bao_cao");
                }
                else if (item.contains("Cài đặt")) {
                    cardLayout.show(mainContent, "cai_dat");
                }

                mainContent.revalidate();
                mainContent.repaint();
            });

            s.add(btn);
            s.add(Box.createRigidArea(new Dimension(0, 8)));

        }
        return s;
    }
    // TẠO NÚT MENU CÓ HIỆU ỨNG ĐỔI MÀU
    private JButton createMenuButton(String text) {
        JButton b = new JButton(text);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                b.setContentAreaFilled(true);
                b.setBackground(new Color(52, 152, 219));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                b.setContentAreaFilled(false);
            }
        });
        return b;
    }
    // KHỞI TẠO TRANG DASHBOARD TỔNG QUAN HIỂN THỊ BIỂU ĐỒ VÀ THỐNG KÊ
    private JPanel createDashboardPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 25));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        mainPanel.setBackground(new Color(248, 249, 252));

        List<String> dsThang = giaoDichDAO.getDanhSachThangCoData();
        DefaultComboBoxModel<String> comboModel = new DefaultComboBoxModel<>();
        for (String t : dsThang) comboModel.addElement(t);

        JComboBox<String> cbMonth = new JComboBox<>(comboModel);
        if (comboModel.getSize() > 0) cbMonth.setSelectedIndex(0);

        JPanel dynamicContent = new JPanel(new BorderLayout(0, 25));
        dynamicContent.setOpaque(false);

        Runnable refreshUI = () -> {
            dynamicContent.removeAll();

            String selected = (String) cbMonth.getSelectedItem();
            if (selected == null) return;
            String parts = selected.replace("Tháng ", "");
            int m = Integer.parseInt(parts.split("/")[0]);
            int y = Integer.parseInt(parts.split("/")[1]);

            // LẤY DỮ LIỆU TỪ DAO
            List<Object[]> dsHanMuc = giaoDichDAO.getDanhSachHanMuc(m, y);
            double tongThuThang = giaoDichDAO.getTongThuTheoThang(m, y);
            double tongChiThang = giaoDichDAO.getTongChiTheoThang(m, y);
            double tongTichLuy = giaoDichDAO.getTongTienTichLuy();

            double tongSoDuThucTe = giaoDichDAO.getTongSoDuThucTe();
            // VẼ 4 CARD TOP
            JPanel cardPanel = new JPanel(new GridLayout(1, 4, 20, 0));
            cardPanel.setOpaque(false);

            cardPanel.add(createStatCard("TỒNG SỐ DƯ", String.format("%,.0fđ", tongSoDuThucTe), new Color(41, 128, 185)));
            cardPanel.add(createStatCard("THU NHẬP THÁNG", String.format("%,.0fđ", tongThuThang), new Color(46, 204, 113)));
            cardPanel.add(createStatCard("CHI TIÊU THÁNG", String.format("%,.0fđ", tongChiThang), new Color(231, 76, 60)));
            cardPanel.add(createStatCard("TỔNG TÍCH LŨY", String.format("%,.0fđ", tongTichLuy), new Color(243, 156, 18)));

            dynamicContent.add(cardPanel, BorderLayout.NORTH);

            //  VẼ BẢNG VÀ BIỂU ĐỒ
            JPanel centerContent = new JPanel(new GridBagLayout());
            centerContent.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.BOTH;

            gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
            gbc.weightx = 1.0; gbc.weighty = 0.8;
            gbc.insets = new Insets(0, 0, 20, 0);
            centerContent.add(createRecentTablePanel(), gbc);

            JPanel filterArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            filterArea.setOpaque(false);
            filterArea.add(new JLabel("📊 Tình hình tài chính tháng: "));
            filterArea.add(cbMonth);
            gbc.gridy = 1; gbc.weighty = 0.05;
            gbc.insets = new Insets(0, 0, 10, 0);
            centerContent.add(filterArea, gbc);

            gbc.gridy = 2; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.3; gbc.weighty = 0.4;
            gbc.insets = new Insets(0, 0, 0, 0);
            centerContent.add(createBarChartPanel(tongThuThang, tongChiThang), gbc);

            gbc.gridx = 1; gbc.weightx = 0.7;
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
    // TẠO CÁC THẺ THỐNG KÊ NHANH
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel t = new JLabel(title); t.setForeground(new Color(255, 255, 255, 200));
        JLabel v = new JLabel(value); v.setForeground(Color.WHITE);
        v.setFont(new Font("Segoe UI", Font.BOLD, 26));
        card.add(t, BorderLayout.NORTH); card.add(v, BorderLayout.SOUTH);
        return card;
    }
    // KHỞI TẠO BẢNG HIỂN THỊ DANH SÁCH CÁC GIAO DỊCH GẦN ĐÂY NHẤT
    private JPanel createRecentTablePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));

        JPanel toolBar = new JPanel(new BorderLayout());
        toolBar.setBackground(Color.WHITE);
        toolBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        toolBar.add(new JLabel("🕒 GIAO DỊCH GẦN ĐÂY"), BorderLayout.WEST);

        JButton btnAll = new JButton("Xem chi tiết →");
        btnAll.setForeground(new Color(41, 128, 185));
        btnAll.setBorderPainted(false);
        btnAll.setContentAreaFilled(false);
        btnAll.addActionListener(e -> cardLayout.show(mainContent, "chi_tieu"));
        toolBar.add(btnAll, BorderLayout.EAST);

        // Khởi tạo dữ liệu bảng
        tableModel = new DefaultTableModel(new String[]{"ID", "Tên Giao Dịch", "Số Tiền", "Loại", "Danh Mục", "Ngày"}, 0);
        List<Object[]> recent = giaoDichDAO.getTopRecentGiaoDich(8);
        for (Object[] r : recent) {
            tableModel.addRow(new Object[]{r[0], r[1], String.format("%,.0fđ", (Double)r[2]), r[3], r[4], r[5]});
        }

        JTable t = new JTable(tableModel);

        // ẨN CỘT ID
        t.getColumnModel().getColumn(0).setMinWidth(0);
        t.getColumnModel().getColumn(0).setMaxWidth(0);
        t.getColumnModel().getColumn(0).setPreferredWidth(0);
        t.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean cellHasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, cellHasFocus, row, column);
                if (value != null) {
                    String loai = value.toString();
                    if (loai.equalsIgnoreCase("Thu")) {
                        c.setForeground(new Color(46, 204, 113));
                        c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    }
                    else if (loai.equalsIgnoreCase("Chi")) {
                        c.setForeground(new Color(231, 76, 60));
                        c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    } else {
                        c.setForeground(Color.BLACK);
                    }
                }
                if (!isSelected) c.setBackground(Color.WHITE);
                return c;
            }
        });

        //  TRANG TRÍ BẢNG
        t.setRowHeight(38);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.getTableHeader().setBackground(new Color(245, 246, 250));
        t.getTableHeader().setFont(new Font("Dialog", Font.BOLD, 12));
        t.setFont(new Font("Dialog", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(t);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        p.add(toolBar, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);

        return p;
    }
    // CẤU HÌNH BIỂU ĐỒ CỘT SO SÁNH GIỮA TỔNG THU VÀ TỔNG CHI
    private JPanel createBarChartPanel(double thu, double chi) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        ds.addValue(thu, "S", "Thu");
        ds.addValue(chi, "S", "Chi");

        JFreeChart chart = ChartFactory.createBarChart("Tình hình Thu - Chi", "", "", ds,
                PlotOrientation.VERTICAL, false, true, false);

        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 18));
        chart.setBackgroundPaint(Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false); // Bỏ khung viền cho thanh thoát
        plot.getDomainAxis().setTickLabelsVisible(false);
        plot.getDomainAxis().setLowerMargin(0.2);
        plot.getDomainAxis().setUpperMargin(0.2);

        BarRenderer r = new BarRenderer() {
            @Override
            public Paint getItemPaint(int row, int col) {
                return (col == 0) ? new Color(46, 204, 113) : new Color(231, 76, 60);
            }
        };
        r.setMaximumBarWidth(0.2);
        r.setItemMargin(0.1);
        r.setShadowVisible(false);
        plot.setRenderer(r);

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);

        ChartPanel cp = new ChartPanel(chart);
        cp.setPreferredSize(new Dimension(180, 200));
        cp.setBackground(Color.WHITE);
        container.add(cp, BorderLayout.CENTER);

        JPanel legendPanel = new JPanel();
        legendPanel.setLayout(new BoxLayout(legendPanel, BoxLayout.Y_AXIS));
        legendPanel.setBackground(Color.WHITE);
        legendPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        Font legendFont = new Font("Segoe UI", Font.BOLD, 14);

        JLabel lblThu = new JLabel(String.format("● Thu: %,.0fđ", thu));
        lblThu.setFont(legendFont);
        lblThu.setForeground(new Color(46, 204, 113));
        lblThu.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblChi = new JLabel(String.format("● Chi: %,.0fđ", chi));
        lblChi.setFont(legendFont);
        lblChi.setForeground(new Color(231, 76, 60));
        lblChi.setAlignmentX(Component.CENTER_ALIGNMENT);

        legendPanel.add(lblThu);
        legendPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        legendPanel.add(lblChi);

        container.add(legendPanel, BorderLayout.SOUTH);

        return container;
    }

    // CẤU HÌNH BIỂU ĐỒ TRÒN PHÂN TÍCH TỶ LỆ PHẦN TRĂM CƠ CẤU CHI TIÊU
    private JPanel createPieChartPanel(List<Object[]> ds) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        for (Object[] hm : ds) {
            if ((double)hm[2] > 0) {
                dataset.setValue(hm[0].toString(), (double)hm[2]);
            }
        }

        JFreeChart chart = ChartFactory.createPieChart("Cơ Cấu Chi Tiêu Tháng", dataset, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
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
        ChartPanel cp = new ChartPanel(chart);
        cp.setBackground(Color.WHITE);
        cp.setPreferredSize(new Dimension(1200, 800));
        cp.setMaximumDrawWidth(2000);
        cp.setMaximumDrawHeight(1000);
        return cp;
    }
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(new FlatLightLaf()); } catch (Exception e) {}
        EventQueue.invokeLater(() -> new MainView().setVisible(true));
    }


    private void showAnalysisPage(int year) {
        java.util.List<Integer> danhSachNam = giaoDichDAO.getDanhSachNamCoData();

        int currentMonth = java.time.LocalDate.now().getMonthValue();
        double thu = giaoDichDAO.getTongThuTheoThang(currentMonth, year);
        double chi = giaoDichDAO.getTongChiTheoThang(currentMonth, year);
        double du = giaoDichDAO.getTongSoDuThucTe();

        java.util.Map<Integer, double[]> dataNam = giaoDichDAO.getThongKeTheoNam(year);
        java.util.Map<String, double[]> dataDM = giaoDichDAO.getSoSanhDanhMucTheoNam(year);

        FinancialAnalysisPanel pnl = new FinancialAnalysisPanel(thu, chi, du, dataNam, dataDM, year, giaoDichDAO);

        pnl.getCbYear().removeAllItems();
        for (Integer n : danhSachNam) {
            pnl.getCbYear().addItem(n);
        }
        pnl.getCbYear().setSelectedItem(year);

        pnl.getCbYear().addActionListener(e -> {
            if (pnl.getCbYear().getSelectedItem() != null) {
                int selected = (int) pnl.getCbYear().getSelectedItem();
                if (selected != year) {
                    showAnalysisPage(selected);
                }
            }
        });

        mainContent.add(pnl, "phan_tich");
        cardLayout.show(mainContent, "phan_tich");

        mainContent.revalidate();
        mainContent.repaint();
    }
}