package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import DAO.GiaoDichDAO;
import model.AppSettings;
import util.SettingsManager;

public class FinancialAnalysisPanel extends JPanel {
    private final JComboBox<Integer> cbYear = new JComboBox<>();
    private final GiaoDichDAO giaoDichDAO;
    private final AppSettings appSettings;

    public FinancialAnalysisPanel(double thuTN, double chiTN, double soDu,
                                  Map<Integer, double[]> dataNam,
                                  Map<String, double[]> dataDM,
                                  int selectedYear,
                                  GiaoDichDAO dao,
                                  AppSettings settings) {
        this.giaoDichDAO = dao;
        this.appSettings = settings;

        setLayout(new BorderLayout(0, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("📊 PHÂN TÍCH THU CHI");
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        title.setForeground(new Color(44, 62, 80));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filter.setOpaque(false);
        filter.add(new JLabel("Chọn năm: "));
        cbYear.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        filter.add(cbYear);
        header.add(title, BorderLayout.WEST);
        header.add(filter, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("Phân Tích Dòng Tiền", createOverviewTab(thuTN, chiTN, soDu, dataNam, selectedYear));
        tabs.addTab("Biến Động Danh Mục", createComparisonTab(dataDM));
        tabs.addTab("Top Chi Tiêu", createTopSpendingTab(selectedYear));
        add(tabs, BorderLayout.CENTER);
    }

    private double displayAmount(double amountInVnd) {
        return SettingsManager.convertCurrency(amountInVnd, appSettings);
    }

    private String money(double amountInVnd) {
        return SettingsManager.formatCurrency(amountInVnd, appSettings);
    }

    private JPanel createOverviewTab(double thuTN, double chiTN, double soDu,
                                     Map<Integer, double[]> dataNam, int selectedYear) {
        JPanel main = new JPanel(new BorderLayout(0, 20));
        main.setBackground(Color.WHITE);
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setOpaque(false);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        double tongThuNam = 0;
        double tongChiNam = 0;
        double tongTichLuyNam = 0;
        for (int i = 1; i <= 12; i++) {
            double[] values = dataNam.getOrDefault(i, new double[]{0, 0, 0});
            dataset.addValue(displayAmount(values[0]), "Thu", "T" + i);
            dataset.addValue(displayAmount(values[1]), "Chi", "T" + i);
            tongThuNam += values[0];
            tongChiNam += values[1];
            if (values.length > 2) {
                tongTichLuyNam += values[2];
            }
        }

        String currency = SettingsManager.getCurrencyCode(appSettings);
        JFreeChart chart = ChartFactory.createBarChart(null, null, "Số tiền (" + currency + ")",
                dataset, PlotOrientation.VERTICAL, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        formatRangeAxis(plot);
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(46, 204, 113));
        renderer.setSeriesPaint(1, new Color(231, 76, 60));
        renderer.setItemMargin(0.1);
        plot.getDomainAxis().setCategoryMargin(0.2);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(0, 250));
        content.add(chartPanel, BorderLayout.NORTH);

        int currentDay = LocalDate.now().getDayOfMonth();
        double average = chiTN > 0 ? chiTN / currentDay : 0;
        int remainingDays = average > 0 ? (int) (soDu / average) : 99;
        String warning = chiTN > 0.8 * thuTN
                ? "<br><span style='color:red;'>⚠️ Cảnh báo: Chi tiêu đang vượt ngưỡng 80% thu nhập!</span>"
                : "";
        String advice = "<html><body style='width: 100%; font-family: Segoe UI; padding: 10px;'>"
                + "<div style='border-left: 5px solid #2980b9; background-color: #f7f9fc; padding: 10px; margin-bottom: 10px;'>"
                + "📍 <b>TỔNG KẾT NĂM " + selectedYear + ":</b> Thu: <font color='#2ecc71'><b>"
                + money(tongThuNam) + "</b></font> | Chi: <font color='#e74c3c'><b>"
                + money(tongChiNam) + "</b></font> | Khả dụng: <b>"
                + money(tongThuNam - tongChiNam - tongTichLuyNam) + "</b></div>"
                + "<div style='border-left: 5px solid #27ae60; background-color: #fafffa; padding: 10px;'>"
                + "💡 <b>TRỢ LÝ TÀI CHÍNH:</b> Mức chi TB <b>" + money(average)
                + "/ngày</b>. Dự kiến bạn còn dùng được trong <b>" + remainingDays + " ngày</b>. "
                + warning + "</div></body></html>";
        content.add(new JLabel(advice), BorderLayout.CENTER);
        main.add(content, BorderLayout.CENTER);

        String[] columns = {"THÁNG", "TỔNG THU", "TỔNG CHI", "TỔNG TIỀN", "TÍCH LŨY", "KHẢ DỤNG"};
        DefaultTableModel model = readOnlyModel(columns);
        for (int i = 1; i <= 12; i++) {
            double[] values = dataNam.getOrDefault(i, new double[]{0, 0, 0});
            double thu = values[0];
            double chi = values[1];
            double tichLuy = values.length > 2 ? values[2] : 0;
            model.addRow(new Object[]{"Tháng " + i, money(thu), money(chi), money(thu - chi),
                    money(tichLuy), money(thu - chi - tichLuy)});
        }
        model.addRow(new Object[]{"TỔNG CỘNG", money(tongThuNam), money(tongChiNam),
                money(tongThuNam - tongChiNam), money(tongTichLuyNam),
                money(tongThuNam - tongChiNam - tongTichLuyNam)});

        JTable table = createCenteredTable(model, 30);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(0, 200));
        main.add(scroll, BorderLayout.SOUTH);
        return main;
    }

    private JPanel createComparisonTab(Map<String, double[]> data) {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        JFreeChart chart = ChartFactory.createBarChart(null, "Tháng",
                "Số tiền (" + SettingsManager.getCurrencyCode(appSettings) + ")",
                dataset, PlotOrientation.VERTICAL, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        formatRangeAxis(plot);
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(52, 152, 219));
        renderer.setShadowVisible(false);
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(0, 300));
        panel.add(chartPanel, BorderLayout.NORTH);

        DefaultTableModel model = readOnlyModel(new String[]{"DANH MỤC", "TỔNG CHI NĂM", "TB THÁNG", "THÁNG CAO NHẤT"});
        List<Object[]> rows = new ArrayList<>();
        if (data != null) {
            for (Map.Entry<String, double[]> entry : data.entrySet()) {
                double total = 0;
                double max = 0;
                int maxMonth = 1;
                int monthsWithData = 0;
                for (int i = 0; i < 12; i++) {
                    double value = entry.getValue()[i];
                    total += value;
                    if (value > 0) monthsWithData++;
                    if (value > max) {
                        max = value;
                        maxMonth = i + 1;
                    }
                }
                if (total > 0) {
                    rows.add(new Object[]{entry.getKey(), total,
                            monthsWithData > 0 ? total / monthsWithData : 0, maxMonth, max});
                }
            }
            rows.sort((a, b) -> Double.compare((double) b[1], (double) a[1]));
            for (Object[] row : rows) {
                model.addRow(new Object[]{row[0], money((double) row[1]), money((double) row[2]),
                        "Tháng " + row[3] + " (" + money((double) row[4]) + ")"});
            }
        }

        JTable table = createCenteredTable(model, 35);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                String category = table.getValueAt(table.getSelectedRow(), 0).toString();
                dataset.clear();
                double[] values = data.get(category);
                if (values != null) {
                    for (int i = 0; i < 12; i++) {
                        dataset.addValue(displayAmount(values[i]), category, "T" + (i + 1));
                    }
                }
                chart.setTitle("Biến động chi tiêu: " + category);
            }
        });
        if (table.getRowCount() > 0) table.setRowSelectionInterval(0, 0);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(0, 150));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTopSpendingTab(int year) {
        JPanel main = new JPanel(new BorderLayout(0, 10));
        main.setBackground(Color.WHITE);
        main.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.setOpaque(false);
        JComboBox<Integer> monthBox = new JComboBox<>();
        for (int i = 1; i <= 12; i++) monthBox.addItem(i);
        monthBox.setSelectedItem(LocalDate.now().getMonthValue());
        JCheckBox allYear = new JCheckBox("Xem cả năm " + year);
        allYear.setBackground(Color.WHITE);
        filter.add(new JLabel("Lọc theo tháng: "));
        filter.add(monthBox);
        filter.add(Box.createHorizontalStrut(20));
        filter.add(allYear);
        main.add(filter, BorderLayout.NORTH);

        DefaultTableModel model = readOnlyModel(new String[]{"Ngày", "Danh Mục", "Số Tiền", "Ghi Chú"});
        JTable table = createCenteredTable(model, 35);
        Runnable refresh = () -> {
            model.setRowCount(0);
            List<Object[]> rows;
            if (allYear.isSelected()) {
                monthBox.setEnabled(false);
                rows = giaoDichDAO.getTopGiaoDichLinhHoat("Năm", 0, year);
            } else {
                monthBox.setEnabled(true);
                rows = giaoDichDAO.getTopGiaoDichLinhHoat("Tháng", (int) monthBox.getSelectedItem(), year);
            }
            if (rows != null) {
                for (Object[] row : rows) {
                    model.addRow(new Object[]{row[0], row[1], money(((Number) row[2]).doubleValue()), row[3]});
                }
            }
        };
        monthBox.addActionListener(event -> refresh.run());
        allYear.addActionListener(event -> refresh.run());
        refresh.run();
        main.add(new JScrollPane(table), BorderLayout.CENTER);
        return main;
    }

    private DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void formatRangeAxis(CategoryPlot plot) {
        NumberAxis axis = (NumberAxis) plot.getRangeAxis();
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        axis.setNumberFormatOverride(new DecimalFormat(
                SettingsManager.isUsd(appSettings) ? "#,##0.00" : "#,##0",
                symbols));
    }

    private JTable createCenteredTable(DefaultTableModel model, int rowHeight) {
        JTable table = new JTable(model);
        table.setRowHeight(rowHeight);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, renderer);
        return table;
    }

    public JComboBox<Integer> getCbYear() {
        return cbYear;
    }
}
