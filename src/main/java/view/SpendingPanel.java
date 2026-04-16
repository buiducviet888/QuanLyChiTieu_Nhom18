package view;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.YearMonth;
import java.time.LocalDate;
import java.util.List;
import DAO.GiaoDichDAO;
import util.UserSession;

public class SpendingPanel extends JPanel {
    private DefaultTableModel tableModel;
    private JPanel calendarGrid;
    private JLabel lblMonthYear;
    private GiaoDichDAO giaoDichDAO = new GiaoDichDAO();
    private DefaultTableModel tableModelSpending;
    private JTable tableSpending;
    private int currentMonth = LocalDate.now().getMonthValue();
    private int currentYear = LocalDate.now().getYear();
    private int selectedDay = LocalDate.now().getDayOfMonth();

    // KHỞI TẠO GIAO DIỆN QUẢN LÝ CHI TIÊU CHI TIẾT CỦA ỨNG DỤNG
    public SpendingPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("💸 QUẢN LÝ CHI TIÊU CHI TIẾT");
        title.setFont(new Font("Dialog", Font.BOLD, 22));

        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);
        JPanel leftPanel = new JPanel(new BorderLayout(0, 20));
        leftPanel.setOpaque(false);
        leftPanel.add(createCalendarFilter(), BorderLayout.NORTH);
        leftPanel.add(createHistoryTable(), BorderLayout.CENTER);
        add(leftPanel, BorderLayout.CENTER);
        add(createBudgetSidePanel(), BorderLayout.EAST);

        loadDataByDate(selectedDay, currentMonth, currentYear);
    }

    // TẠO BỘ LỌC THỜI GIAN THEO THÁNG VÀ NĂM ĐỂ TRA CỨU GIAO DỊCH
    private JPanel createCalendarFilter() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        nav.setOpaque(false);
        JButton btnPrev = new JButton("<");
        lblMonthYear = new JLabel();
        lblMonthYear.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JButton btnNext = new JButton(">");
        btnPrev.addActionListener(e -> {
            if (currentMonth == 1) { currentMonth = 12; currentYear--; }
            else { currentMonth--; }
            selectedDay = 1; // Mặc định chọn ngày 1 của tháng mới cho an toàn
            updateCalendarUI();
            loadDataByDate(selectedDay, currentMonth, currentYear);
        });
        btnNext.addActionListener(e -> {
            if (currentMonth == 12) { currentMonth = 1; currentYear++; }
            else { currentMonth++; }
            selectedDay = 1;
            updateCalendarUI();
            loadDataByDate(selectedDay, currentMonth, currentYear);
        });
        nav.add(btnPrev);
        nav.add(lblMonthYear);
        nav.add(btnNext);
        calendarGrid = new JPanel(new GridLayout(0, 7, 5, 5));
        calendarGrid.setBackground(Color.WHITE);
        updateCalendarUI();
        p.add(nav, BorderLayout.NORTH);
        p.add(calendarGrid, BorderLayout.CENTER);
        return p;
    }

    // CẬP NHẬT GIAO DIỆN LỊCH VÀ DỮ LIỆU GIAO DỊCH THEO THÁNG NĂM ĐÃ CHỌN
    private void updateCalendarUI() {
        lblMonthYear.setText("Tháng " + String.format("%02d", currentMonth) + " / " + currentYear);
        drawCalendar();
    }

    // VẼ GIAO DIỆN LỊCH HIỂN THỊ CÁC NGÀY TRONG THÁNG VÀ SỐ TIỀN CHI TIÊU
    private void drawCalendar() {
        calendarGrid.removeAll();
        String[] days = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};
        for (String d : days) {
            JLabel l = new JLabel(d, SwingConstants.CENTER);
            l.setFont(new Font("Segoe UI", Font.BOLD, 12));
            calendarGrid.add(l);
        }
        YearMonth ym = YearMonth.of(currentYear, currentMonth);
        int daysInMonth = ym.lengthOfMonth();
        int startDay = ym.atDay(1).getDayOfWeek().getValue();
        for (int i = 1; i < startDay; i++) calendarGrid.add(new JLabel(""));
        for (int i = 1; i <= daysInMonth; i++) {
            JButton btn = new JButton(String.valueOf(i));
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            //  Nếu là ngày đang được chọn thì tô xanh, còn lại trắng
            if (i == selectedDay) {
                btn.setBackground(new Color(41, 128, 185));
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(Color.WHITE);
                btn.setForeground(Color.BLACK);
            }

            int day = i;
            btn.addActionListener(e -> {
                selectedDay = day;
                updateCalendarUI();
                loadDataByDate(day, currentMonth, currentYear);
            });
            calendarGrid.add(btn);
        }

        calendarGrid.revalidate();
        calendarGrid.repaint();
    }

    // TẢI DỮ LIỆU GIAO DỊCH TỪ CƠ SỞ DỮ LIỆU LÊN BẢNG THEO NGÀY ĐÃ CHỌN
    private void loadDataByDate(int day, int month, int year) {
        if (day == -1) {
            tableModelSpending.setRowCount(0);
            return;
        }

        Component parent = tableSpending.getParent();
        while (parent != null && !(parent instanceof JPanel && ((JPanel)parent).getBorder() instanceof javax.swing.border.TitledBorder)) {
            parent = parent.getParent();
        }
        if (parent != null) {
            javax.swing.border.TitledBorder border = (javax.swing.border.TitledBorder) ((JPanel)parent).getBorder();
            border.setTitle("📝 Nhật ký chi tiêu ngày " + day + "/" + month + "/" + year);
            border.setTitleFont(new Font("Dialog", Font.BOLD, 14));
            parent.repaint();
        }

        String ngayChon = String.format("%d-%02d-%02d", year, month, day);
        tableModelSpending.setRowCount(0);

        List<Object[]> data = giaoDichDAO.getGiaoDichByDate(ngayChon);
        for (Object[] row : data) {
            String tien = String.format("%,.0fđ", (Double) row[2]);
            tableModelSpending.addRow(new Object[]{
                    day + "/" + month,
                    row[0],
                    row[1],
                    tien,
                    row[3],
                    row[4]
            });
        }
    }

    // KHỞI TẠO BẢNG HIỂN THỊ LỊCH SỬ GIAO DỊCH CHI TIẾT THEO NGÀY ĐÃ CHỌN
    private JPanel createHistoryTable() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                "📝 Nhật ký chi tiêu theo ngày",
                0, 0, new Font("Segoe UI", Font.BOLD, 14)
        ));

        String[] cols = {"Ngày", "Danh Mục", "Ghi Chú", "Số Tiền","Hình thức", "ID"};
        tableModelSpending = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tableSpending = new JTable(tableModelSpending);

        // Ẩn cột ID (Cột số 5)
        tableSpending.getColumnModel().getColumn(5).setMinWidth(0);
        tableSpending.getColumnModel().getColumn(5).setMaxWidth(0);
        tableSpending.getColumnModel().getColumn(5).setPreferredWidth(0);

        tableSpending.setRowHeight(35);
        tableSpending.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableSpending.getTableHeader().setBackground(new Color(245, 246, 250));
        tableSpending.setShowVerticalLines(false);

        JScrollPane scroll = new JScrollPane(tableSpending);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(245, 245, 245)));
        p.add(scroll, BorderLayout.CENTER);

        // PANEL CHỨA CÁC NÚT BẤM
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        actionPanel.setOpaque(false);

        JButton btnAddAction = createActionButton("Thêm", new Color(46, 204, 113), "➕");
        JButton btnEditAction = createActionButton("Sửa", new Color(241, 196, 15), "✏️");
        JButton btnDeleteAction = createActionButton("Xóa", new Color(231, 76, 60), "🗑️");

        actionPanel.add(btnAddAction);
        actionPanel.add(btnEditAction);
        actionPanel.add(btnDeleteAction);
        p.add(actionPanel, BorderLayout.SOUTH);

        // 1. NÚT THÊM
        btnAddAction.addActionListener(e -> showTransactionDialog(null));

        // 2. NÚT SỬA (Đã sửa lại gọi đúng hàm showTransactionDialog)
        btnEditAction.addActionListener(e -> {
            int row = tableSpending.getSelectedRow();
            if (row != -1) {
                showTransactionDialog(row);
            } else {
                JOptionPane.showMessageDialog(this, "Chọn 1 dòng để sửa!");
            }
        });

        // 3. NÚT XÓA (Đã sửa lỗi ClassCastException và bỏ đoạn code thừa)
        btnDeleteAction.addActionListener(e -> {
            int row = tableSpending.getSelectedRow();
            if (row != -1) {
                try {
                    // Lấy ID an toàn: Object -> String -> Integer
                    Object idObj = tableSpending.getValueAt(row, 5);
                    int idGiaoDich = Integer.parseInt(idObj.toString());

                    String tenMuc = tableSpending.getValueAt(row, 1).toString();

                    int confirm = JOptionPane.showConfirmDialog(this,
                            "Xác nhận xóa giao dịch [" + tenMuc + "]?",
                            "Xác nhận", JOptionPane.YES_NO_OPTION);

                    if (confirm == JOptionPane.YES_OPTION) {
                        if (giaoDichDAO.deleteGiaoDich(idGiaoDich)) {
                            loadDataByDate(selectedDay, currentMonth, currentYear);
                            refreshSidePanel();
                            JOptionPane.showMessageDialog(this, "✅ Đã xóa xong!");
                        } else {
                            JOptionPane.showMessageDialog(this, "❌ Lỗi khi xóa dữ liệu!");
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Lỗi xử lý: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Chọn dòng cần xóa!");
            }
        });

        return p;
    }

    // THÊM MỚI HOẶC CHỈNH SỬA THÔNG TIN GIAO DỊCH
    private void showTransactionDialog(Integer rowIndex) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Thông tin chi tiêu", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(400, 480);
        dialog.setLocationRelativeTo(this);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);
        g.fill = GridBagConstraints.HORIZONTAL;

        List<String[]> listChiCoHanMuc = giaoDichDAO.getDanhMucTheoHanMucThucTe(currentMonth, currentYear);
        List<String[]> listThuTuDo = giaoDichDAO.getTatCaDanhMucThu();

        List<String[]> finalCategories = new java.util.ArrayList<>();
        finalCategories.addAll(listThuTuDo);
        finalCategories.addAll(listChiCoHanMuc);

        JComboBox<String[]> cbCategory = new JComboBox<>(finalCategories.toArray(new String[0][0]));

        // --- DÒNG SỬA LỖI 1: Đặt font cho chính ComboBox để hiện Icon sau khi chọn ---
        cbCategory.setFont(new Font("Dialog", Font.PLAIN, 15));
        cbCategory.setBackground(Color.WHITE);

        if (finalCategories.isEmpty()) {
            cbCategory.addItem(new String[]{"Chưa lập hạn mức!", "⚠️"});
        }

        // RENDERER: Hiển thị danh sách sổ xuống
        cbCategory.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                if (value instanceof String[]) {
                    String[] item = (String[]) value;

                    // --- DÒNG SỬA LỖI 2: Đặt font Dialog cho nhãn Renderer ---
                    label.setFont(new Font("Dialog", Font.PLAIN, 15));
                    label.setText(item[1] + "  " + item[0]);
                }
                label.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
                return label;
            }
        });

        JTextField txtAmount = new JTextField(15);
        JTextField txtNote = new JTextField(15);
        String[] ptttOptions = {"Tiền mặt", "Chuyển khoản"};
        JComboBox<String> cbPTTT = new JComboBox<>(ptttOptions);

        // Ép font cho các ô nhập liệu luôn cho đồng bộ
        txtAmount.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtNote.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cbPTTT.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        if (rowIndex != null) {
            String tenTuBang = tableSpending.getValueAt(rowIndex, 1).toString();
            String tenDanhMucXoat = tenTuBang.contains(" ") ? tenTuBang.substring(tenTuBang.indexOf(" ") + 1).trim() : tenTuBang;

            for (int i = 0; i < cbCategory.getItemCount(); i++) {
                String[] item = cbCategory.getItemAt(i);
                if (item[0].trim().equals(tenDanhMucXoat)) {
                    cbCategory.setSelectedIndex(i);
                    break;
                }
            }
            txtNote.setText(tableSpending.getValueAt(rowIndex, 2).toString());
            txtAmount.setText(tableSpending.getValueAt(rowIndex, 3).toString().replaceAll("[^0-9]", ""));
            cbPTTT.setSelectedItem(tableSpending.getValueAt(rowIndex, 4).toString());
        }

        g.gridx = 0; g.gridy = 0; dialog.add(new JLabel("Danh mục:"), g);
        g.gridx = 1; dialog.add(cbCategory, g);
        g.gridx = 0; g.gridy = 1; dialog.add(new JLabel("Số tiền (VNĐ):"), g);
        g.gridx = 1; dialog.add(txtAmount, g);
        g.gridx = 0; g.gridy = 2; dialog.add(new JLabel("Ghi chú:"), g);
        g.gridx = 1; dialog.add(txtNote, g);
        g.gridx = 0; g.gridy = 3; dialog.add(new JLabel("Hình thức:"), g);
        g.gridx = 1; dialog.add(cbPTTT, g);

        JButton btnSave = new JButton("LƯU THÔNG TIN");
        btnSave.setBackground(new Color(41, 128, 185));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; g.insets = new Insets(20, 10, 10, 10);
        dialog.add(btnSave, g);

        btnSave.addActionListener(e -> {
            try {
                String[] selectedItem = (String[]) cbCategory.getSelectedItem();
                if (selectedItem == null || selectedItem[0].equals("Chưa lập hạn mức!")) {
                    JOptionPane.showMessageDialog(dialog, "Việt ơi, phải lập hạn mức hoặc chọn danh mục Thu nhé!");
                    return;
                }

                double amount = Double.parseDouble(txtAmount.getText().trim());
                String categoryName = selectedItem[0];
                int idCat = giaoDichDAO.getIdDanhMucByName(categoryName);
                String dateSql = String.format("%d-%02d-%02d", currentYear, currentMonth, selectedDay);

                boolean thanhCong = false;
                if (rowIndex == null) {
                    thanhCong = giaoDichDAO.insertGiaoDichCoKiemTra(dateSql, idCat, amount, txtNote.getText(), currentMonth, currentYear, cbPTTT.getSelectedItem().toString());
                } else {
                    Object idObj = tableSpending.getValueAt(rowIndex, 5);
                    int idGD = Integer.parseInt(idObj.toString());
                    thanhCong = giaoDichDAO.updateGiaoDich(idGD, idCat, amount, txtNote.getText(), cbPTTT.getSelectedItem().toString());
                }

                if (thanhCong) {
                    dialog.dispose();
                    loadDataByDate(selectedDay, currentMonth, currentYear);
                    refreshSidePanel();
                    JOptionPane.showMessageDialog(this, "✅ Lưu thành công!");
                } else {
                    JOptionPane.showMessageDialog(dialog, "❌ Lỗi! Danh mục [" + categoryName + "] chưa có hạn mức!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Nhập số tiền cho đúng ");
            }
        });
        dialog.setVisible(true);
    }
    // KHỞI TẠO BẢNG HẠN MỨC CHI TIÊU VÀ TIẾN ĐỘ SỬ DỤNG NGÂN SÁCH
    private JPanel createBudgetSidePanel() {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(245, 246, 250));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 15));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        filterPanel.setOpaque(false);
        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        Integer[] months = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
        JComboBox<Integer> cbMonth = new JComboBox<>(months);
        cbMonth.setSelectedItem(currentMonth);

        Integer[] years = {2024, 2025, 2026};
        JComboBox<Integer> cbYear = new JComboBox<>(years);
        cbYear.setSelectedItem(currentYear);

        cbMonth.addActionListener(e -> { currentMonth = (int) cbMonth.getSelectedItem(); refreshSidePanel(); });
        cbYear.addActionListener(e -> { currentYear = (int) cbYear.getSelectedItem(); refreshSidePanel(); });

        JLabel lblLocIcon = new JLabel("📅 Lọc: ");
        lblLocIcon.setFont(new Font("Dialog", Font.BOLD, 13));
        filterPanel.add(lblLocIcon);
        filterPanel.add(cbMonth);
        filterPanel.add(cbYear);
        contentPanel.add(filterPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        java.util.List<Object[]> dsHm = giaoDichDAO.getDanhSachHanMuc(currentMonth, currentYear);
        double tongChiThang = 0;
        double tongHanMucThang = 0;
        for (Object[] hm : dsHm) {
            tongChiThang += (double) hm[2];
            tongHanMucThang += (double) hm[3];
        }

        int phanTramTong = (tongHanMucThang > 0) ? (int) ((tongChiThang / tongHanMucThang) * 100) : 0;
        JPanel headerHm = new JPanel(new BorderLayout());
        headerHm.setOpaque(false);
        headerHm.setMaximumSize(new Dimension(Short.MAX_VALUE, 40));

        JLabel title1 = new JLabel(String.format("📊 HẠN MỨC CHI (%d%%)", phanTramTong));
        title1.setFont(new Font("Dialog", Font.BOLD, 17));
        title1.setForeground(phanTramTong > 100 ? new Color(231, 76, 60) : new Color(44, 62, 80));

        JPanel buttonGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonGroup.setOpaque(false);
        JButton btnCopy = createSmallBtn("+ Sao chép");
        JButton btnAddHm = createSmallBtn("+ Thêm");
        buttonGroup.add(btnCopy);
        buttonGroup.add(btnAddHm);

        headerHm.add(title1, BorderLayout.WEST);
        headerHm.add(buttonGroup, BorderLayout.EAST);
        contentPanel.add(headerHm);

        btnCopy.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Dùng lại hạn mức tháng trước?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (giaoDichDAO.copyHanMucThangTruoc(currentMonth, currentYear)) {
                    refreshSidePanel();
                    JOptionPane.showMessageDialog(this, "✅ Đã sao chép xong!");
                } else {
                    JOptionPane.showMessageDialog(this, "⚠️ Không có dữ liệu cũ hoặc tháng này đã đủ.");
                }
            }
        });

        btnAddHm.addActionListener(e -> {
            List<String[]> allCats = giaoDichDAO.getAllTenAndIconDanhMuc();
            List<Object[]> currentLimits = giaoDichDAO.getDanhSachHanMuc(currentMonth, currentYear);
            JComboBox<String[]> cbDM = new JComboBox<>();
            cbDM.setFont(new Font("Dialog", Font.PLAIN, 15));
            for (String[] cat : allCats) {
                boolean alreadyHasLimit = false;
                for (Object[] limit : currentLimits) {
                    if (limit[0].toString().equals(cat[0])) { alreadyHasLimit = true; break; }
                }
                if (!alreadyHasLimit) cbDM.addItem(cat);
            }
            cbDM.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof String[]) {
                        String[] item = (String[]) value;
                        label.setFont(new Font("Dialog", Font.PLAIN, 15));
                        label.setText(item[1] + " " + item[0]);
                    }
                    return label;
                }
            });
            if (cbDM.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this, "Tất cả danh mục đều đã có hạn mức!");
                return;
            }
            JTextField txtMoney = new JTextField();
            Object[] msg = {"Chọn danh mục:", cbDM, "Hạn mức (VNĐ):", txtMoney};
            if (JOptionPane.showConfirmDialog(this, msg, "THÊM HẠN MỨC", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String[] selected = (String[]) cbDM.getSelectedItem();
                    int idDM = giaoDichDAO.getIdDanhMucByName(selected[0]);
                    double money = Double.parseDouble(txtMoney.getText().trim());
                    giaoDichDAO.insertDanhMucTong(util.UserSession.currentUser.getUserId(), idDM, money, currentMonth, currentYear);
                    refreshSidePanel();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Nhập số tiền hợp lệ!"); }
            }
        });

        JLabel lblDetail = new JLabel(String.format("   %,.0f / %,.0f đ", tongChiThang, tongHanMucThang));
        lblDetail.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblDetail.setForeground(new Color(52, 73, 94));
        lblDetail.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(lblDetail);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        for (Object[] hm : dsHm) {
            contentPanel.add(createLimitCard(hm[0].toString(), hm[1].toString(), (double) hm[2], (double) hm[3], (int) hm[4]));
            contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        contentPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        JPanel goalHeader = new JPanel(new BorderLayout());
        goalHeader.setOpaque(false);
        goalHeader.setMaximumSize(new Dimension(Short.MAX_VALUE, 40));
        JLabel title2 = new JLabel("🎯 MỤC TIÊU LỚN");
        title2.setFont(new Font("Dialog", Font.BOLD, 16));
        title2.setForeground(new Color(41, 128, 185));
        JButton btnAddGoal = createSmallBtn("+ Thêm");
        btnAddGoal.addActionListener(e -> {
            JTextField txtTen = new JTextField();
            JTextField txtTienDich = new JTextField();
            Object[] msg = {"Tên mục tiêu:", txtTen, "Số tiền đích (VNĐ):", txtTienDich};
            if (JOptionPane.showConfirmDialog(this, msg, "THÊM MỤC TIÊU", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String ten = txtTen.getText().trim();
                    double dich = Double.parseDouble(txtTienDich.getText().trim());
                    giaoDichDAO.insertMucTieuMoi(util.UserSession.currentUser.getUserId(), ten, dich, getIconByTen(ten));
                    refreshSidePanel();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Vui lòng nhập số tiền!"); }
            }
        });
        goalHeader.add(title2, BorderLayout.WEST);
        goalHeader.add(btnAddGoal, BorderLayout.EAST);
        contentPanel.add(goalHeader);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        java.util.List<Object[]> dsMt = giaoDichDAO.getDanhSachMucTieu();
        for (Object[] mt : dsMt) {
            try {
                contentPanel.add(createGoalCard((int) mt[0], mt[1].toString(), mt[4].toString(), (double) mt[3], (double) mt[2]));
                contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            } catch (Exception ex) {}
        }

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        JPanel container = new JPanel(new BorderLayout());
        container.setPreferredSize(new Dimension(380, 0));
        container.add(scroll, BorderLayout.CENTER);
        return container;
    }
    // HIỂN THỊ CHI TIẾT LỊCH SỬ GIAO DỊCH THEO TỪNG DANH MỤC CỤ THỂ
    private void showHistoryByDanhMucDialog(String name, int month, int year) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Chi tiết: " + name + " - Tháng " + month + "/" + year, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 450);
        dialog.setLocationRelativeTo(this);

        // Thiết kế bảng
        String[] cols = {"Ngày", "Nội dung chi tiêu", "Số tiền", "Hình thức","ID"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        // Đổ dữ liệu từ DAO
        List<Object[]> data = giaoDichDAO.getLichSuGiaoDichByDanhMuc(name, month, year);
        double tongCong = 0;
        for (Object[] row : data) {
            try {
                double tien = Double.parseDouble(row[2].toString());
                tongCong += tien;
                Object idGiaoDich = (row.length > 4) ? row[4] : 0;

                model.addRow(new Object[]{
                        row[0],
                        row[1],
                        String.format("%,.0f đ", tien),
                        row[3],
                        idGiaoDich
                });
            } catch (Exception ex) {
                System.err.println("Lỗi dòng dữ liệu: " + ex.getMessage());
            }
        }
        JTable table = new JTable(model);
        table.getColumnModel().getColumn(4).setMinWidth(0);
        table.getColumnModel().getColumn(4).setMaxWidth(0);
        table.getColumnModel().getColumn(4).setPreferredWidth(0);

        table.setRowHeight(30);
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel lblTong = new JLabel("Tổng chi trong tháng: " + String.format("%,.0f VNĐ", tongCong) + "  ");
        lblTong.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTong.setForeground(new Color(220, 53, 69)); // Màu đỏ cho nổi bật
        lblTong.setHorizontalAlignment(SwingConstants.RIGHT);
        lblTong.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dialog.add(lblTong, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
    // TẠO THẺ THEO DÕI HẠN MỨC CHI TIÊU VỚI THANH TIẾN ĐỘ VÀ PHẦN TRĂM CẢNH BÁO
    private JPanel createLimitCard(String name, String icon, double used, double limit, int percent) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Vẽ giao diện Card
        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        JLabel lblName = new JLabel(name);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        namePanel.setOpaque(false);
        namePanel.add(lblIcon); namePanel.add(lblName);

        JLabel lblLimit = new JLabel("Hạn mức: " + String.format("%,.0fđ", limit));
        lblLimit.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblLimit.setForeground(new Color(41, 128, 185));

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        info.add(namePanel); info.add(lblLimit);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(Math.min(percent, 100));
        bar.setForeground(percent > 100 ? new Color(231, 76, 60) : new Color(46, 204, 113));
        bar.setPreferredSize(new Dimension(0, 8));

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(new JLabel("Đã dùng " + String.format("%,.0fđ", used)), BorderLayout.WEST);
        JLabel lblPct = new JLabel(percent + "%");
        if (percent > 100) lblPct.setForeground(Color.RED);
        footer.add(lblPct, BorderLayout.EAST);

        card.add(info, BorderLayout.NORTH);
        card.add(bar, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        card.setMaximumSize(new Dimension(400, 100));

        // SỰ KIỆN CLICK VÀO THẺ
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                String[] options = {"Xem lịch sử tháng " + currentMonth, "Sửa (Tên/Tiền)", "Gỡ hạn mức tháng", "Hủy"};
                int choice = JOptionPane.showOptionDialog(null, "Quản lý mục: " + name, "TÙY CHỌN",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

                if (choice == 0) {
                    showHistoryByDanhMucDialog(name, currentMonth, currentYear);
                } else if (choice == 1) {
                    JTextField txtNewName = new JTextField(name);
                    JTextField txtNewMoney = new JTextField(String.valueOf(limit));
                    Object[] editMsg = {"Tên danh mục mới:", txtNewName, "Hạn mức mới:", txtNewMoney};
                    if (JOptionPane.showConfirmDialog(null, editMsg, "CHỈNH SỬA", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                        try {
                            giaoDichDAO.updateDanhMucFull(name, txtNewName.getText().trim(),
                                    Double.parseDouble(txtNewMoney.getText().trim()), currentMonth, currentYear);
                            refreshSidePanel();
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(null, "Việt ơi, nhập số tiền cho đúng nhé!");
                        }
                    }
                } else if (choice == 2) {
                    int confirm = JOptionPane.showConfirmDialog(null,
                            "Gỡ hạn mức tháng " + currentMonth + " của mục [" + name + "]?");
                    if (confirm == JOptionPane.YES_OPTION) {
                        giaoDichDAO.deleteHanMucThang(name, currentMonth, currentYear);
                        refreshSidePanel();
                    }
                }
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(245, 245, 245));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(Color.WHITE);
            }
        });

        return card;
    }
    //HÀM BỔ TRỢ TẠO NÚT NHỎ
    private JButton createSmallBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        b.setMargin(new Insets(2, 5, 2, 5));
        b.setFocusPainted(false);
        b.setBackground(Color.WHITE);
        return b;
    }

    // THẺ MỤC TIÊU TIẾT KIỆM
    private JPanel createGoalCard(int idMT, String goalName, String icon, double current, double target) {
        int percent = (target > 0) ? (int) ((current / target) * 100) : 0;

        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(new Color(236, 240, 241));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Dialog", Font.PLAIN, 18));
        JLabel lblName = new JLabel(goalName);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        namePanel.setOpaque(false);
        namePanel.add(lblIcon);
        namePanel.add(lblName);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(Math.min(percent, 100));
        bar.setForeground(percent >= 100 ? new Color(241, 196, 15) : new Color(52, 152, 219));
        bar.setStringPainted(true);
        bar.setFont(new Font("Segoe UI", Font.BOLD, 11));

        JLabel lblStatus = new JLabel(String.format("Tích lũy: %,.0f / %,.0f đ", current, target));
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(new Color(127, 140, 141));

        card.add(namePanel, BorderLayout.NORTH);
        card.add(bar, BorderLayout.CENTER);
        card.add(lblStatus, BorderLayout.SOUTH);
        card.setMaximumSize(new Dimension(400, 110));

        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                String[] options = {"Nạp tiền", "Rút tiền", "Sửa thông tin", "Xem lịch sử", "Xóa mục tiêu", "Hủy"};
                int choice = JOptionPane.showOptionDialog(null, "Mục tiêu: " + goalName, "🎯 QUẢN LÝ TÍCH LŨY",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

                if (choice == 0 || choice == 1) {
                    boolean laNap = (choice == 0);
                    JTextField txtTien = new JTextField();
                    JTextField txtGhiChu = new JTextField();
                    Object[] msg = { (laNap ? "Số tiền nạp:" : "Số tiền rút:"), txtTien, "Ghi chú:", txtGhiChu };

                    if (JOptionPane.showConfirmDialog(null, msg, laNap ? "NẠP TIỀN" : "RÚT TIỀN", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                        try {
                            double money = Double.parseDouble(txtTien.getText().trim());
                            if (!laNap) money = -money;
                            giaoDichDAO.updateTienMucTieuPhucTap(idMT, money, txtGhiChu.getText().trim());
                            refreshSidePanel();
                        } catch (Exception ex) { JOptionPane.showMessageDialog(null, "Số tiền không hợp lệ!"); }
                    }
                }
                else if (choice == 2) {
                    JTextField txtNewName = new JTextField(goalName);
                    JTextField txtNewTarget = new JTextField(String.format("%.0f", target));
                    Object[] editMsg = { "Tên mục tiêu mới:", txtNewName, "Số tiền đích mới:", txtNewTarget };

                    if (JOptionPane.showConfirmDialog(null, editMsg, "CHỈNH SỬA MỤC TIÊU", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                        try {
                            giaoDichDAO.updateThongTinMT(idMT, txtNewName.getText().trim(), Double.parseDouble(txtNewTarget.getText().trim()));
                            refreshSidePanel();
                        } catch (Exception ex) { JOptionPane.showMessageDialog(null, "Lỗi nhập số!"); }
                    }
                }
                else if (choice == 3) {
                    showLichSuDialog(idMT, goalName);
                }
                else if (choice == 4) {
                    int confirm = JOptionPane.showConfirmDialog(null, "Xóa mục tiêu [" + goalName + "] và toàn bộ lịch sử?", "XÁC NHẬN XÓA", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        if (giaoDichDAO.deleteMucTieu(idMT)) {
                            refreshSidePanel();
                            JOptionPane.showMessageDialog(null, "✅ Đã xóa mục tiêu thành công!");
                        }
                    }
                }
            }
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) { card.setBackground(new Color(220, 221, 225)); }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) { card.setBackground(new Color(236, 240, 241)); }
        });

        return card;
    }
    // TẠO NÚT THAO TÁC CÓ BIỂU TƯỢNG VÀ MÀU SẮC  CHO CÁC CHỨC NĂNG
    private JButton createActionButton(String text, Color color, String icon) {
        String iconUnicode = "";
        if (text.equals("Thêm")) iconUnicode = "\u2795";
        else if (text.equals("Sửa")) iconUnicode = "\u270F\uFE0F";
        else if (text.equals("Xóa")) iconUnicode = "\uD83D\uDDD1";
        JButton btn = new JButton(iconUnicode + " " + text);

        btn.setFont(new Font("Dialog", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(color);
            }
        });

        return btn;
    }

    // HIỂN THỊ  CHI TIẾT LỊCH SỬ CÁC LẦN ĐÓNG CHO MỤC TIÊU
    private void showLichSuDialog(int idMT, String name) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Lịch sử tích lũy: " + name, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        String[] cols = {"Ngày thực hiện", "Số tiền", "Ghi chú"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        List<Object[]> data = giaoDichDAO.getLichSuTichLuy(idMT);
        for (Object[] row : data) {
            String formattedMoney = String.format("%,.0f đ", (Double) row[1]);
            model.addRow(new Object[]{row[0], formattedMoney, row[2]});
        }

        JTable table = new JTable(model);
        table.setRowHeight(30);
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnClose = new JButton("Đóng");
        btnClose.addActionListener(e -> dialog.dispose());
        dialog.add(btnClose, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
    // CẬP NHẬT LẠI DỮ LIỆU HẠN MỨC VÀ MỤC TIÊU
    public void refreshSidePanel() {
        SwingUtilities.invokeLater(() -> {
            BorderLayout layout = (BorderLayout) getLayout();
            Component side = layout.getLayoutComponent(BorderLayout.EAST);
            if (side != null) {
                this.remove(side);
            }
            add(createBudgetSidePanel(), BorderLayout.EAST);
            this.revalidate();
            this.repaint();
        });
    }

    // HÀM TIỆN ÍCH TỰ ĐỘNG LẤY BIỂU TƯỢNG PHÙ HỢP THEO TÊN DANH MỤC
    private String getIconByTen(String ten) {
        if (ten == null) return "✨";
        String t = ten.toLowerCase();
        if (t.contains("điện thoại") || t.contains("iphone") || t.contains("mobile")) return "📱";
        if (t.contains("xe máy") || t.contains("sh") || t.contains("oto")) return "🏍️";
        if (t.contains("máy tính") || t.contains("laptop") || t.contains("pc")) return "💻";
        if (t.contains("du lịch") || t.contains("đi chơi") || t.contains("vé máy bay")) return "🧳";
        if (t.contains("ăn") || t.contains("uống") || t.contains("nhà hàng") || t.contains("cafe")) return "🍔";
        if (t.contains("xe") || t.contains("xăng") || t.contains("grab") || t.contains("đi lại")) return "🏍️";
        if (t.contains("học") || t.contains("sách") || t.contains("trường") || t.contains("học phí")) return "📚";
        if (t.contains("điện") || t.contains("nước") || t.contains("hóa đơn") || t.contains("wifi")) return "💸";
        if (t.contains("nhà") || t.contains("phòng") || t.contains("trọ")) return "🏠";
        if (t.contains("thuốc") || t.contains("khám") || t.contains("bệnh") || t.contains("sức khỏe")) return "💊";
        if (t.contains("quà") || t.contains("biếu") || t.contains("tặng")) return "🎁";
        if (t.contains("lương") || t.contains("thưởng") || t.contains("thu nhập")) return "💰";

        return "✨";
    }
}
