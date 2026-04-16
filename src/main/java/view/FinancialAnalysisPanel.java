package view;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import DAO.GiaoDichDAO;

public class FinancialAnalysisPanel extends JPanel {
    private JComboBox<Integer> cbYear;
    private GiaoDichDAO giaoDichDAO;

    public FinancialAnalysisPanel(double thuTN, double chiTN, double soDu,
                                  Map<Integer, double[]> dataNam,
                                  Map<String, double[]> dataDM,
                                  int selectedYear,
                                  GiaoDichDAO dao) {
        this.giaoDichDAO = dao;
        setLayout(new BorderLayout(0, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);

        JLabel lblTitle = new JLabel("📊 PHÂN TÍCH THU CHI");
        lblTitle.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        lblTitle.setForeground(new Color(44, 62, 80));

        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlFilter.setOpaque(false);
        pnlFilter.add(new JLabel("Chọn năm: "));

        cbYear = new JComboBox<>();
        cbYear.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pnlFilter.add(cbYear);

        pnlHeader.add(lblTitle, BorderLayout.WEST);
        pnlHeader.add(pnlFilter, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        tabs.addTab("Phân Tích Dòng Tiền", createOverviewTab(thuTN, chiTN, soDu, dataNam, selectedYear));
        tabs.addTab("Biến Động Danh Mục", createComparisonTab(dataDM));
        tabs.addTab("Top Chi Tiêu", createTopSpendingTab(selectedYear));

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createOverviewTab(double thuTN, double chiTN, double soDu, Map<Integer, double[]> dataNam, int selectedYear) {
        JPanel pnlMain = new JPanel(new BorderLayout(0, 20));
        pnlMain.setBackground(Color.WHITE);

        JPanel pnlContent = new JPanel(new BorderLayout(0, 20));
        pnlContent.setOpaque(false);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        double tongThuNam = 0;
        double tongChiNam = 0;
        double tongTichLuyNam = 0;

        for (int i = 1; i <= 12; i++) {
            double[] vals = dataNam.getOrDefault(i, new double[]{0.0, 0.0, 0.0});
            dataset.addValue(vals[0] / 1000000, "Thu", "T" + i);
            dataset.addValue(vals[1] / 1000000, "Chi", "T" + i);

            tongThuNam += vals[0];
            tongChiNam += vals[1];
            if (vals.length > 2) tongTichLuyNam += vals[2];
        }

        JFreeChart chart = ChartFactory.createBarChart(null, null, "Số tiền (Triệu VNĐ)",
                dataset, PlotOrientation.VERTICAL, true, true, false);

        chart.setBackgroundPaint(Color.WHITE);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(46, 204, 113));
        renderer.setSeriesPaint(1, new Color(231, 76, 60));
        renderer.setItemMargin(0.1);
        plot.getDomainAxis().setCategoryMargin(0.2);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(0, 250));
        pnlContent.add(chartPanel, BorderLayout.NORTH);

        int ngayHT = LocalDate.now().getDayOfMonth();
        double avg = (chiTN > 0) ? (chiTN / ngayHT) : 0;
        int ngayCon = (avg > 0) ? (int) (soDu / avg) : 99;

        String advice = String.format(
                "<html><body style='width: 100%%; font-family: Segoe UI; padding: 10px;'>" +
                        "<div style='border-left: 5px solid #2980b9; background-color: #f7f9fc; padding: 10px; margin-bottom: 10px;'>" +
                        "📍 <b>TỔNG KẾT NĂM %d:</b> Thu: <font color='#2ecc71'><b>%,.0fđ</b></font> | " +
                        "Chi: <font color='#e74c3c'><b>%,.0fđ</b></font> | " +
                        "Khả dụng: <b>%,.0fđ</b>" +
                        "</div>" +
                        "<div style='border-left: 5px solid #27ae60; background-color: #fafffa; padding: 10px;'>" +
                        "💡 <b>TRỢ LÝ TÀI CHÍNH:</b> Mức chi TB <b>%,.0fđ/ngày</b>. " +
                        "Dự kiến bạn còn dùng được trong <b>%d ngày</b>. %s" +
                        "</div></body></html>",
                selectedYear, tongThuNam, tongChiNam, (tongThuNam - tongChiNam - tongTichLuyNam), avg, ngayCon,
                (chiTN > 0.8 * thuTN ? "<br><span style='color:red;'>⚠️ Cảnh báo: Chi tiêu đang vượt ngưỡng 80% thu nhập!</span>" : "")
        );
        JLabel lblAdvice = new JLabel(advice);
        pnlContent.add(lblAdvice, BorderLayout.CENTER);
        pnlMain.add(pnlContent, BorderLayout.CENTER);

        String[] columns = {"THÁNG", "TỔNG THU", "TỔNG CHI", "TỔNG TIỀN", "TÍCH LŨY", "KHẢ DỤNG"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        for (int i = 1; i <= 12; i++) {
            double[] v = dataNam.getOrDefault(i, new double[]{0.0, 0.0, 0.0});
            double thu = v[0];
            double chi = v[1];
            double tich = (v.length > 2) ? v[2] : 0;
            double tong = thu - chi;
            double khaDung = tong - tich;

            tableModel.addRow(new Object[]{
                    "Tháng " + i,
                    String.format("%,.0f", thu),
                    String.format("%,.0f", chi),
                    String.format("%,.0f", tong),
                    String.format("%,.0f", tich),
                    String.format("%,.0f", khaDung)
            });
        }

        tableModel.addRow(new Object[]{
                "<html><b>TỔNG CỘNG</b></html>",
                String.format("<html><b>%,.0f</b></html>", tongThuNam),
                String.format("<html><b>%,.0f</b></html>", tongChiNam),
                String.format("<html><b>%,.0f</b></html>", tongThuNam - tongChiNam),
                String.format("<html><b>%,.0f</b></html>", tongTichLuyNam),
                String.format("<html><b>%,.0f</b></html>", tongThuNam - tongChiNam - tongTichLuyNam)
        });

        JTable table = new JTable(tableModel);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(0, 200));
        pnlMain.add(scroll, BorderLayout.SOUTH);

        return pnlMain;
    }

    private JPanel createComparisonTab(Map<String, double[]> data) {
        JPanel p = new JPanel(new BorderLayout(0, 15));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        JFreeChart c = ChartFactory.createBarChart(null, "Tháng", "Số tiền (Nghìn VNĐ)", ds, PlotOrientation.VERTICAL, true, true, false);

        c.setBackgroundPaint(Color.WHITE);
        CategoryPlot plot = c.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(52, 152, 219));
        renderer.setShadowVisible(false);

        ChartPanel cp = new ChartPanel(c);
        cp.setPreferredSize(new Dimension(0, 300));
        p.add(cp, BorderLayout.NORTH);

        String[] cols = {"DANH MỤC", "TỔNG CHI NĂM", "TB THÁNG", "THÁNG CAO NHẤT"};
        DefaultTableModel mod = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        java.util.List<Object[]> sortedList = new java.util.ArrayList<>();
        if (data != null) {
            for (Map.Entry<String, double[]> e : data.entrySet()) {
                double tong = 0;
                double max = 0;
                int thangMax = 1;
                int soThangCoDuLieu = 0;

                for (int i = 0; i < 12; i++) {
                    double giaTriThang = e.getValue()[i];
                    tong += giaTriThang;

                    if (giaTriThang > 0) {
                        soThangCoDuLieu++;
                    }

                    if (giaTriThang > max) {
                        max = giaTriThang;
                        thangMax = i + 1;
                    }
                }

                if (tong > 0) {
                    double trungBinhThucTe = (soThangCoDuLieu > 0) ? (tong / soThangCoDuLieu) : 0;
                    sortedList.add(new Object[]{e.getKey(), tong, trungBinhThucTe, "Tháng " + thangMax, max});
                }
            }

            sortedList.sort((o1, o2) -> Double.compare((double) o2[1], (double) o1[1]));

            for (Object[] row : sortedList) {
                mod.addRow(new Object[]{
                        row[0],
                        String.format("%,.0fđ", (double) row[1]),
                        String.format("%,.0fđ", (double) row[2]),
                        row[3] + " (" + String.format("%,.0f", (double) row[4]) + ")"
                });
            }
        }

        JTable table = new JTable(mod);
        table.setRowHeight(35);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    String category = table.getValueAt(row, 0).toString();
                    ds.clear();
                    double[] vals = data.get(category);
                    if (vals != null) {
                        for (int i = 0; i < 12; i++) {
                            ds.addValue(vals[i] / 1000, category, "T" + (i + 1));
                        }
                    }
                    c.setTitle("Biến động chi tiêu: " + category);
                }
            }
        });

        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(0, 150));
        p.add(scroll, BorderLayout.CENTER);

        return p;
    }
    private JPanel createTopSpendingTab(int year) {
        JPanel pnlMain = new JPanel(new BorderLayout(0, 10));
        pnlMain.setBackground(Color.WHITE);
        pnlMain.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlFilter.setOpaque(false);

        JComboBox<Integer> cbMonth = new JComboBox<>();
        for (int i = 1; i <= 12; i++) cbMonth.addItem(i);
        cbMonth.setSelectedItem(LocalDate.now().getMonthValue());

        JCheckBox chkAllYear = new JCheckBox("Xem cả năm " + year);
        chkAllYear.setBackground(Color.WHITE);

        pnlFilter.add(new JLabel("Lọc theo tháng: "));
        pnlFilter.add(cbMonth);
        pnlFilter.add(Box.createHorizontalStrut(20));
        pnlFilter.add(chkAllYear);
        pnlMain.add(pnlFilter, BorderLayout.NORTH);

        String[] cols = {"Ngày", "Danh Mục", "Số Tiền", "Ghi Chú"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, centerRenderer);

        Runnable refreshTable = () -> {
            model.setRowCount(0);
            List<Object[]> data;

            if (chkAllYear.isSelected()) {
                cbMonth.setEnabled(false);
                data = giaoDichDAO.getTopGiaoDichLinhHoat("Năm", 0, year);
            } else {
                cbMonth.setEnabled(true);
                int selectedMonth = (int) cbMonth.getSelectedItem();
                data = giaoDichDAO.getTopGiaoDichLinhHoat("Tháng", selectedMonth, year);
            }

            if (data != null) {
                for (Object[] r : data) {
                    model.addRow(new Object[]{
                            r[0],
                            r[1],
                            String.format("%,.0fđ", r[2]),
                            r[3]
                    });
                }
            }
        };

        cbMonth.addActionListener(e -> refreshTable.run());
        chkAllYear.addActionListener(e -> refreshTable.run());

        refreshTable.run();

        pnlMain.add(new JScrollPane(table), BorderLayout.CENTER);
        return pnlMain;
    }

    public JComboBox<Integer> getCbYear() {
        return cbYear;
    }
}