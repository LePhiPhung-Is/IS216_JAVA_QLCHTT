package src.view;

import src.database.DatabaseConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import com.toedter.calendar.JDateChooser;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class TKDT_NVBH extends JPanel {
    private JDateChooser dcTuNgay, dcDenNgay;
    
    private JComboBox<String> cboTuGio, cboTuPhut, cboTuGiay;
    private JComboBox<String> cboDenGio, cboDenPhut, cboDenGiay; 
    
    // Thêm ComboBox chọn loại đơn
    private JComboBox<String> cboLoaiDon;
    
    private JButton btnThongKe;
    private JTable tableOrders;
    private DefaultTableModel model;
    private JLabel lblTongTienHienThi;
private JLabel lblSoDonHienThi;
    private ChartPanel pnlBarChart, pnlPieChart;

    public TKDT_NVBH() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(244, 247, 246));
        initComponents();
    }

    private void initComponents() {
        // --- HEADER ---
        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 10));
        pnlHeader.setOpaque(false);

        pnlHeader.add(new JLabel("Từ ngày:"));
        dcTuNgay = new JDateChooser();
        dcTuNgay.setDateFormatString("dd/MM/yyyy");
        dcTuNgay.setPreferredSize(new Dimension(110, 30));
        setInitialDate(dcTuNgay, true);
        pnlHeader.add(dcTuNgay);

        pnlHeader.add(new JLabel("lúc"));
        
        cboTuGio = new JComboBox<>(); for (int i = 0; i < 24; i++) cboTuGio.addItem(String.format("%02d", i));
        cboTuGio.setPreferredSize(new Dimension(45, 30)); pnlHeader.add(cboTuGio);
        pnlHeader.add(new JLabel(":"));
        
        cboTuPhut = new JComboBox<>(); for (int i = 0; i < 60; i++) cboTuPhut.addItem(String.format("%02d", i));
        cboTuPhut.setPreferredSize(new Dimension(45, 30)); pnlHeader.add(cboTuPhut);
        pnlHeader.add(new JLabel(":"));
        
        cboTuGiay = new JComboBox<>(); for (int i = 0; i < 60; i++) cboTuGiay.addItem(String.format("%02d", i));
        cboTuGiay.setPreferredSize(new Dimension(45, 30)); pnlHeader.add(cboTuGiay);

        pnlHeader.add(Box.createHorizontalStrut(10)); 

        pnlHeader.add(new JLabel("Đến ngày:"));
        dcDenNgay = new JDateChooser();
        dcDenNgay.setDateFormatString("dd/MM/yyyy");
        dcDenNgay.setPreferredSize(new Dimension(110, 30));
        setInitialDate(dcDenNgay, false);
        pnlHeader.add(dcDenNgay);

        pnlHeader.add(new JLabel("lúc"));
        
        cboDenGio = new JComboBox<>(); for (int i = 0; i < 24; i++) cboDenGio.addItem(String.format("%02d", i));
        cboDenGio.setSelectedIndex(23); cboDenGio.setPreferredSize(new Dimension(45, 30)); pnlHeader.add(cboDenGio);
        pnlHeader.add(new JLabel(":"));
        
        cboDenPhut = new JComboBox<>(); for (int i = 0; i < 60; i++) cboDenPhut.addItem(String.format("%02d", i));
        cboDenPhut.setSelectedIndex(59); cboDenPhut.setPreferredSize(new Dimension(45, 30)); pnlHeader.add(cboDenPhut);
        pnlHeader.add(new JLabel(":"));
        
        cboDenGiay = new JComboBox<>(); for (int i = 0; i < 60; i++) cboDenGiay.addItem(String.format("%02d", i));
        cboDenGiay.setSelectedIndex(59); cboDenGiay.setPreferredSize(new Dimension(45, 30)); pnlHeader.add(cboDenGiay);
        
        pnlHeader.add(Box.createHorizontalStrut(10));

        // --- Thêm giao diện ComboBox chọn loại đơn ---
        pnlHeader.add(new JLabel("Loại Đơn:"));
        cboLoaiDon = new JComboBox<>(new String[]{"Tất cả", "OFFLINE", "ONLINE"});
        cboLoaiDon.setPreferredSize(new Dimension(90, 30));
        pnlHeader.add(cboLoaiDon);
        
        pnlHeader.add(Box.createHorizontalStrut(5));

        btnThongKe = new JButton("Thống kê");
        btnThongKe.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnThongKe.setBackground(Color.BLACK);
        btnThongKe.setForeground(Color.WHITE);
        btnThongKe.setPreferredSize(new Dimension(90, 30));
        btnThongKe.setFocusPainted(false);
        btnThongKe.setBorderPainted(false);
        pnlHeader.add(btnThongKe);

        add(pnlHeader, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JPanel pnlTable = new JPanel(new BorderLayout());
        // Thêm cột "Loại" vào Table
        String[] columns = {"STT", "Mã Đơn Hàng", "Thời Gian Đặt", "Loại", "Mã Nhân Viên", "Tổng tiền (VNĐ)"};
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tableOrders = new JTable(model);
        tableOrders.setRowHeight(35);
        pnlTable.add(new JScrollPane(tableOrders), BorderLayout.CENTER);

        tableOrders.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = tableOrders.getSelectedRow();
                if (row != -1) hienThiSanPhamCuaDonHang(tableOrders.getValueAt(row, 1).toString());
            }
        });

        JPanel pnlSummary = new JPanel(new GridLayout(1, 2, 20, 0));
pnlSummary.setOpaque(false);
pnlSummary.setBorder(new EmptyBorder(10, 0, 0, 0));

lblSoDonHienThi = new JLabel("Số đơn: 0");
lblSoDonHienThi.setFont(new Font("Segoe UI", Font.BOLD, 18));
lblSoDonHienThi.setForeground(new Color(0, 102, 204));

lblTongTienHienThi = new JLabel("Tổng tiền: 0 VNĐ");
lblTongTienHienThi.setFont(new Font("Segoe UI", Font.BOLD, 18));
lblTongTienHienThi.setForeground(new Color(178, 34, 34));

pnlSummary.add(lblSoDonHienThi);
pnlSummary.add(lblTongTienHienThi);

pnlTable.add(pnlSummary, BorderLayout.SOUTH);

        tabbedPane.addTab(" Danh Sách Đơn Hàng", pnlTable);

        JPanel pnlCharts = new JPanel(new GridLayout(1, 2, 15, 15));
        pnlBarChart = new ChartPanel(null);
        pnlPieChart = new ChartPanel(null);
        pnlCharts.add(pnlBarChart);
        pnlCharts.add(pnlPieChart);
        tabbedPane.addTab(" Biểu Đồ Thống Kê", pnlCharts);

        add(tabbedPane, BorderLayout.CENTER);

        btnThongKe.addActionListener(e -> thucHienThongKe());
    }

    private void hienThiSanPhamCuaDonHang(String maDH) {
        JDialog detailDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Chi tiết đơn hàng: " + maDH, true);
        detailDialog.setSize(850, 450);
        detailDialog.setLocationRelativeTo(this);
        detailDialog.setLayout(new BorderLayout(15, 15));

        String[] columns = {"STT", "Mã SP", "Tên Sản Phẩm", "Size", "Màu Sắc", "Đơn Giá", "SL", "Thành Tiền"};
        DefaultTableModel detailModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable detailTable = new JTable(detailModel);
        detailTable.setRowHeight(35);
        detailTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        String sql = "SELECT s.MaSP, s.TenSP, s.KichCo, s.MauSac, ct.DonGia, ct.SoLuong, ct.ThanhTien " +
                     "FROM CHITIET_DONHANG ct " +
                     "JOIN SANPHAM s ON ct.MaSP = s.MaSP " +
                     "WHERE ct.MaDH = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, maDH);
            ResultSet rs = pstmt.executeQuery();
            DecimalFormat df = new DecimalFormat("#,###");
            int stt = 1;

            while (rs.next()) {
                detailModel.addRow(new Object[]{
                    stt++, rs.getString("MaSP"), rs.getString("TenSP"), rs.getString("KichCo"),
                    rs.getString("MauSac"), df.format(rs.getLong("DonGia")), rs.getInt("SoLuong"), df.format(rs.getLong("ThanhTien"))
                });
            }
        } catch (SQLException ex) { 
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi truy vấn chi tiết: " + ex.getMessage());
        }

        JPanel pnlContent = new JPanel(new BorderLayout());
        pnlContent.setBorder(new EmptyBorder(15, 15, 15, 15));
        pnlContent.setBackground(Color.WHITE);
        pnlContent.add(new JScrollPane(detailTable), BorderLayout.CENTER);
        detailDialog.add(pnlContent, BorderLayout.CENTER);
        
        JButton btnClose = new JButton("Đóng cửa sổ");
        btnClose.addActionListener(e -> detailDialog.dispose());
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBottom.add(btnClose);
        detailDialog.add(pnlBottom, BorderLayout.SOUTH);

        detailDialog.setVisible(true);
    }

    private void setInitialDate(JDateChooser dateChooser, boolean isStartOfMonth) {
        Calendar cal = Calendar.getInstance();
        if (isStartOfMonth) cal.set(Calendar.DAY_OF_MONTH, 1);
        dateChooser.setDate(cal.getTime());
    }

    private Timestamp getExactTimestamp(Date date, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, second);
        return new Timestamp(cal.getTimeInMillis());
    }

    private void thucHienThongKe() {
        if (dcTuNgay.getDate() == null || dcDenNgay.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đầy đủ ngày bắt đầu và kết thúc!");
            return;
        }

        int tuGio = cboTuGio.getSelectedIndex();
        int tuPhut = cboTuPhut.getSelectedIndex();
        int tuGiay = cboTuGiay.getSelectedIndex();
        
        int denGio = cboDenGio.getSelectedIndex();
        int denPhut = cboDenPhut.getSelectedIndex();
        int denGiay = cboDenGiay.getSelectedIndex();
        
        Timestamp tsTu = getExactTimestamp(dcTuNgay.getDate(), tuGio, tuPhut, tuGiay);
        Timestamp tsDen = getExactTimestamp(dcDenNgay.getDate(), denGio, denPhut, denGiay);

        if (tsTu.after(tsDen)) {
            JOptionPane.showMessageDialog(this, "Thời gian bắt đầu không được lớn hơn thời gian kết thúc!");
            return;
        }

        String loaiDon = cboLoaiDon.getSelectedItem().toString();

        queryData(tsTu, tsDen, loaiDon);
        veBieuDoTheoNgay(tsTu, tsDen, loaiDon);
    }

    // Cập nhật tham số loaiDon vào truy vấn
    private void queryData(Timestamp tsTu, Timestamp tsDen, String loaiDon) {
        model.setRowCount(0);
long tong = 0;
int stt = 1;
int soDon = 0;
        
        String sql = "SELECT MaDH, TO_CHAR(NgayDat, 'DD/MM/YYYY HH24:MI:SS') as Ngay, LoaiDon, MaNV, TongTien " +
                     "FROM DONHANG WHERE NgayDat >= ? AND NgayDat <= ? AND TrangThai IN (N'Đã hoàn thành', N'Đã giao')";
        
        if (!loaiDon.equals("Tất cả")) {
            sql += " AND LoaiDon = ?";
        }
        sql += " ORDER BY NgayDat DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTimestamp(1, tsTu);
            pstmt.setTimestamp(2, tsDen);
            if (!loaiDon.equals("Tất cả")) {
                pstmt.setString(3, loaiDon);
            }
            
            ResultSet rs = pstmt.executeQuery();
            DecimalFormat df = new DecimalFormat("#,###");
            while (rs.next()) {
                long val = rs.getLong("TongTien"); tong += val; soDon++;
                // Đổ dữ liệu khớp với số lượng cột mới
                model.addRow(new Object[]{stt++, rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), df.format(val)});
            }
            lblSoDonHienThi.setText("Số đơn: " + soDon);
            lblTongTienHienThi.setText("Tổng tiền: " + df.format(tong) + " VNĐ");
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    // Cập nhật biểu đồ theo loại đơn
    private void veBieuDoTheoNgay(Timestamp tsTu, Timestamp tsDen, String loaiDon) {
        DefaultCategoryDataset barDS = new DefaultCategoryDataset();
        DefaultPieDataset<String> pieDS = new DefaultPieDataset<>();

        try (Connection conn = DatabaseConnection.getConnection()) {
            // 1. BIỂU ĐỒ CỘT
            String sqlBar = "SELECT TRUNC(NgayDat) as Ngay, SUM(TongTien) as DT " +
                            "FROM DONHANG " +
                            "WHERE NgayDat >= ? AND NgayDat <= ? " +
                            "  AND TrangThai IN (N'Đã hoàn thành', N'Đã giao') ";
            if (!loaiDon.equals("Tất cả")) sqlBar += " AND LoaiDon = ?";
            sqlBar += " GROUP BY TRUNC(NgayDat) ORDER BY TRUNC(NgayDat) ASC";
                            
            try (PreparedStatement ps = conn.prepareStatement(sqlBar)) {
                ps.setTimestamp(1, tsTu);
                ps.setTimestamp(2, tsDen);
                if (!loaiDon.equals("Tất cả")) ps.setString(3, loaiDon);
                
                ResultSet rs = ps.executeQuery();
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM");
                while (rs.next()) {
                    barDS.addValue(rs.getDouble("DT"), "Doanh thu", sdf.format(rs.getDate("Ngay")));
                }
            }

            // 2. BIỂU ĐỒ TRÒN
            String sqlPie = "SELECT d.TenDM, SUM(ct.ThanhTien) as DT " +
                            "FROM DONHANG h " +
                            "JOIN CHITIET_DONHANG ct ON h.MaDH = ct.MaDH " +
                            "JOIN SANPHAM s ON ct.MaSP = s.MaSP " +
                            "JOIN DANHMUC d ON s.MaDM = d.MaDM " +
                            "WHERE h.NgayDat >= ? AND h.NgayDat <= ? " +
                            "  AND h.TrangThai IN (N'Đã hoàn thành', N'Đã giao') ";
            if (!loaiDon.equals("Tất cả")) sqlPie += " AND h.LoaiDon = ?";
            sqlPie += " GROUP BY d.TenDM";
            
            try (PreparedStatement ps = conn.prepareStatement(sqlPie)) {
                ps.setTimestamp(1, tsTu);
                ps.setTimestamp(2, tsDen);
                if (!loaiDon.equals("Tất cả")) ps.setString(3, loaiDon);
                
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    pieDS.setValue(rs.getString("TenDM"), rs.getDouble("DT"));
                }
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
        
        // 3. ĐẨY LÊN GIAO DIỆN
        JFreeChart bar = ChartFactory.createBarChart("DOANH THU THEO NGÀY", "Ngày", "VNĐ", barDS, PlotOrientation.VERTICAL, false, true, false);
        JFreeChart pie = ChartFactory.createPieChart("CƠ CẤU DOANH THU", pieDS, true, true, false);
        
        PiePlot plot = (PiePlot) pie.getPlot();
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {2}"));
        
        pnlBarChart.setChart(bar); 
        pnlPieChart.setChart(pie);
        pnlBarChart.repaint(); 
        pnlPieChart.repaint();
    }
}