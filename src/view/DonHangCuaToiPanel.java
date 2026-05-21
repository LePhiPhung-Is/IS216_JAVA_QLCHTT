package src.view;

import src.database.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.NumberFormat;
import java.util.Locale;

public class DonHangCuaToiPanel extends JPanel {

    private final Color MAIN_BG = new Color(244, 247, 246);
    private final Color BRAND_GOLD = new Color(212, 175, 55);
    private final NumberFormat currencyVN = NumberFormat.getCurrencyInstance(Locale.of("vi", "VN"));

    private DefaultTableModel modelDonHang;
    private DefaultTableModel modelChiTiet;
    private JTable tblDonHang;
    private JTable tblChiTiet;

    private JButton btnHuyDon;
    private JButton btnDanhGia;

    private String currentMaKH;

    // Constructor chính: Nhận mã KH từ KhachHang_UI truyền sang
    public DonHangCuaToiPanel(String maKH) {
        this.currentMaKH = maKH;
        initUI();
    }

    // Constructor dự phòng: Để tránh lỗi nếu KhachHang_UI chưa kịp cập nhật tham số
    public DonHangCuaToiPanel() {
        this.currentMaKH = "KH1779215156839"; // Mã KH mặc định để chạy test
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(MAIN_BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // ========================================================
        // TIÊU ĐỀ
        // ========================================================
        JLabel lblTitle = new JLabel("📜 LỊCH SỬ MUA HÀNG & QUẢN LÝ ĐƠN", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(5, 5, 5));
        add(lblTitle, BorderLayout.NORTH);

        // ========================================================
        // GIAO DIỆN CHIA ĐÔI TRÊN - DƯỚI (MASTER - DETAIL)
        // ========================================================
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(280);
        splitPane.setBorder(null);
        splitPane.setBackground(MAIN_BG);

        // --- 1. PHẦN TRÊN: DANH SÁCH ĐƠN HÀNG ---
        JPanel pnlDonHang = new JPanel(new BorderLayout(0, 10));
        pnlDonHang.setBackground(MAIN_BG);
        pnlDonHang.setBorder(BorderFactory.createTitledBorder("Danh sách đơn hàng của bạn"));

        String[] colsDH = {"Mã Đơn Hàng", "Loại Đơn", "Hình Thức TT", "Tổng Tiền", "Trạng Thái"};
        modelDonHang = new DefaultTableModel(colsDH, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tblDonHang = new JTable(modelDonHang);
        tblDonHang.setRowHeight(35);
        tblDonHang.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Định dạng cột Tổng Tiền (3) thành VND
        tblDonHang.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                if (value instanceof Double) value = currencyVN.format(value);
                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            }
        });

        JScrollPane scrollDH = new JScrollPane(tblDonHang);
        pnlDonHang.add(scrollDH, BorderLayout.CENTER);

        // Panel chứa nút Hủy Đơn
        JPanel pnlActionDH = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlActionDH.setBackground(MAIN_BG);
        btnHuyDon = new JButton("❌ Hủy Đơn Hàng");
        btnHuyDon.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnHuyDon.setBackground(new Color(220, 53, 69));
        btnHuyDon.setForeground(Color.WHITE);
        btnHuyDon.setEnabled(false); // Mặc định ẩn, chỉ bật khi chọn đơn "Chờ xác nhận"
        btnHuyDon.addActionListener(e -> xuLyHuyDonHang());
        pnlActionDH.add(btnHuyDon);
        pnlDonHang.add(pnlActionDH, BorderLayout.SOUTH);

        // --- 2. PHẦN DƯỚI: CHI TIẾT SẢN PHẨM TRONG ĐƠN ---
        JPanel pnlChiTiet = new JPanel(new BorderLayout(0, 10));
        pnlChiTiet.setBackground(MAIN_BG);
        pnlChiTiet.setBorder(BorderFactory.createTitledBorder("Chi tiết sản phẩm thuộc đơn hàng đang chọn"));

        String[] colsCT = {"Mã SP", "Tên Sản Phẩm", "Số Lượng", "Đơn Giá", "Thành Tiền"};
        modelChiTiet = new DefaultTableModel(colsCT, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tblChiTiet = new JTable(modelChiTiet);
        tblChiTiet.setRowHeight(35);
        tblChiTiet.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Định dạng tiền tệ cho cột Đơn Giá (3) và Thành Tiền (4)
        DefaultTableCellRenderer currencyRenderer = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                if (value instanceof Double) value = currencyVN.format(value);
                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            }
        };
        tblChiTiet.getColumnModel().getColumn(3).setCellRenderer(currencyRenderer);
        tblChiTiet.getColumnModel().getColumn(4).setCellRenderer(currencyRenderer);

        JScrollPane scrollCT = new JScrollPane(tblChiTiet);
        pnlChiTiet.add(scrollCT, BorderLayout.CENTER);

        // Panel chứa nút Đánh Giá
        JPanel pnlActionCT = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlActionCT.setBackground(MAIN_BG);
        btnDanhGia = new JButton("⭐ Đánh Giá Sản Phẩm");
        btnDanhGia.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnDanhGia.setBackground(BRAND_GOLD);
        btnDanhGia.setForeground(Color.BLACK);
        btnDanhGia.setEnabled(false); // Chỉ bật khi chọn sản phẩm của đơn hàng thành công
        btnDanhGia.addActionListener(e -> xuLyDanhGiaSanPham());
        pnlActionCT.add(btnDanhGia);
        pnlChiTiet.add(pnlActionCT, BorderLayout.SOUTH);

        // Thêm vào thanh SplitPane
        splitPane.setTopComponent(pnlDonHang);
        splitPane.setBottomComponent(pnlChiTiet);
        add(splitPane, BorderLayout.CENTER);

        // ========================================================
        // SỰ KIỆN CLICK CHỌN DÒNG TRÊN BẢNG ĐƠN HÀNG
        // ========================================================
        tblDonHang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblDonHang.getSelectedRow();
                if (row >= 0) {
                    String maDH = tblDonHang.getValueAt(row, 0).toString();
                    String trangThai = tblDonHang.getValueAt(row, 4).toString();

                    // Logic bật/tắt nút Hủy Đơn (Chỉ được hủy khi 'Chờ xác nhận')
                    btnHuyDon.setEnabled(trangThai.equalsIgnoreCase("Chờ xác nhận"));
                    
                    // Bật/tắt trạng thái cho phép đánh giá (Đơn hàng phải Đã giao/Đã nhận)
                    btnDanhGia.setEnabled(trangThai.equalsIgnoreCase("Đã giao") || trangThai.equalsIgnoreCase("Đã nhận"));

                    // Load chi tiết mặt hàng
                    loadChiTietDonHangTuDB(maDH);
                } else {
                    btnHuyDon.setEnabled(false);
                    btnDanhGia.setEnabled(false);
                    modelChiTiet.setRowCount(0);
                }
            }
        });

        // Tự động load dữ liệu khi khởi chạy
        loadDonHangTuDB();
    }

    // ========================================================
    // HÀM LOAD TOÀN BỘ ĐƠN HÀNG CỦA KHÁCH HÀNG
    // ========================================================
    public void loadDonHangTuDB() {
        modelDonHang.setRowCount(0);
        modelChiTiet.setRowCount(0);
        String sql = "SELECT MaDH, LoaiDon, HinhThucThanhToan, TongTien, TrangThai FROM DONHANG WHERE MaKH = ? ORDER BY MaDH DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, currentMaKH);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelDonHang.addRow(new Object[]{
                        rs.getString("MaDH"),
                        rs.getString("LoaiDon"),
                        rs.getString("HinhThucThanhToan"),
                        rs.getDouble("TongTien"),
                        rs.getString("TrangThai")
                    });
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ========================================================
    // HÀM LOAD CHI TIẾT SẢN PHẨM THEO MÃ ĐƠN HÀNG
    // ========================================================
    private void loadChiTietDonHangTuDB(String maDH) {
        modelChiTiet.setRowCount(0);
        String sql = "SELECT ct.MaSP, sp.TenSP, ct.SoLuong, ct.DonGia, ct.ThanhTien " +
                     "FROM CHITIET_DONHANG ct " +
                     "JOIN SANPHAM sp ON ct.MaSP = sp.MaSP " +
                     "WHERE ct.MaDH = ?";
                     
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, maDH);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelChiTiet.addRow(new Object[]{
                        rs.getString("MaSP"),
                        rs.getString("TenSP"),
                        rs.getInt("SoLuong"),
                        rs.getDouble("DonGia"),
                        rs.getDouble("ThanhTien")
                    });
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ========================================================
    // LOGIC HỦY ĐƠN HÀNG
    // ========================================================
    private void xuLyHuyDonHang() {
        int row = tblDonHang.getSelectedRow();
        if (row < 0) return;

        String maDH = tblDonHang.getValueAt(row, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có thực sự chắc chắn muốn hủy đơn hàng [" + maDH + "] không?", "Xác nhận hủy đơn", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "UPDATE DONHANG SET TrangThai = 'Đã hủy' WHERE MaDH = ? AND TrangThai = 'Chờ xác nhận'";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, maDH);
                
                if (ps.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Đã hủy đơn hàng thành công!");
                    loadDonHangTuDB(); // Tải lại bảng để cập nhật trạng thái mới
                } else {
                    JOptionPane.showMessageDialog(this, "Không thể hủy đơn hàng (Có thể trạng thái đã bị thay đổi)!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi kết nối CSDL khi hủy đơn!");
            }
        }
    }

    // ========================================================
    // LOGIC CHUẨN BỊ ĐÁNH GIÁ SẢN PHẨM
    // ========================================================
    private void xuLyDanhGiaSanPham() {
        int rowDH = tblDonHang.getSelectedRow();
        int rowCT = tblChiTiet.getSelectedRow();
        
        if (rowDH < 0 || rowCT < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn cụ thể một sản phẩm ở bảng Chi tiết phía dưới để tiến hành đánh giá!");
            return;
        }

        String maSP = tblChiTiet.getValueAt(rowCT, 0).toString();
        String tenSP = tblChiTiet.getValueAt(rowCT, 1).toString();

        // Kích hoạt form Dialog đánh giá
        hienThiFormDanhGia(currentMaKH, maSP, tenSP);
    }

    // ========================================================
    // JDIALOG FORM GIAO DIỆN CHẤM SAO & NHẬP NỘI DUNG ĐÁNH GIÁ
    // ========================================================
    private void hienThiFormDanhGia(String maKH, String maSP, String tenSP) {
        src.dao.DanhGiaDAO dao = new src.dao.DanhGiaDAO();
        
        // 1. Kiểm tra xem người dùng đã đánh giá sản phẩm này chưa
        if (dao.daDanhGiaChua(maKH, maSP)) {
            JOptionPane.showMessageDialog(this, "Sản phẩm này bạn đã gửi đánh giá trước đó rồi!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Tạo giao diện nhập liệu popup
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Đánh Giá Sản Phẩm", true);
        dialog.setSize(450, 360);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);
        
        JLabel lblTen = new JLabel("<html><center>Đang đánh giá sản phẩm:<br><font color='#D4AF37'><b>" + tenSP + "</b></font></center></html>", SwingConstants.CENTER);
        lblTen.setFont(new Font("Segoe UI", Font.BOLD, 15));
        
        JPanel pnlSao = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlSao.setBackground(Color.WHITE);
        pnlSao.add(new JLabel("Chọn mức độ hài lòng: "));
        JComboBox<String> cmbSao = new JComboBox<>(new String[]{"5 Sao ⭐⭐⭐⭐⭐", "4 Sao ⭐⭐⭐⭐", "3 Sao ⭐⭐⭐", "2 Sao ⭐⭐", "1 Sao ⭐"});
        pnlSao.add(cmbSao);
        
        JPanel pnlCenter = new JPanel(new BorderLayout(10, 10));
        pnlCenter.setBackground(Color.WHITE);
        pnlCenter.add(pnlSao, BorderLayout.NORTH);
        
        JTextArea txtNoiDung = new JTextArea(5, 20);
        txtNoiDung.setLineWrap(true);
        txtNoiDung.setWrapStyleWord(true);
        JScrollPane scrollNoiDung = new JScrollPane(txtNoiDung);
        scrollNoiDung.setBorder(BorderFactory.createTitledBorder("Nhập nhận xét / Ý kiến đóng góp"));
        pnlCenter.add(scrollNoiDung, BorderLayout.CENTER);
        
        JButton btnGui = new JButton("GỬI ĐÁNH GIÁ NGAY");
        btnGui.setBackground(BRAND_GOLD);
        btnGui.setForeground(Color.BLACK);
        btnGui.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnGui.setPreferredSize(new Dimension(0, 45));
        btnGui.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btnGui.addActionListener(e -> {
            if (txtNoiDung.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng nhập nội dung đánh giá trước khi gửi!");
                return;
            }
            
            int soSao = 5 - cmbSao.getSelectedIndex(); // Index từ 0 -> 4 đảo ngược thành 5 -> 1 Sao
            String noiDung = txtNoiDung.getText().trim();
            String maDG = "DG" + System.currentTimeMillis();
            
            src.model.DanhGia dg = new src.model.DanhGia(maDG, maKH, maSP, soSao, noiDung, new java.util.Date());
            
            if (dao.themDanhGia(dg)) {
                JOptionPane.showMessageDialog(dialog, "🎉 Đã gửi đánh giá thành công! Cám ơn bạn đã đóng góp.");
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Gặp lỗi hệ thống, không thể lưu đánh giá!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(lblTen, BorderLayout.NORTH);
        panel.add(pnlCenter, BorderLayout.CENTER);
        panel.add(btnGui, BorderLayout.SOUTH);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
}