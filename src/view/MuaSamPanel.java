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
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

public class MuaSamPanel extends JPanel {

    private final Color MAIN_BG = new Color(244, 247, 246);
    private final Color BRAND_GOLD = new Color(212, 175, 55);
    private final NumberFormat currencyVN = NumberFormat.getCurrencyInstance(Locale.of("vi", "VN"));

    private DefaultTableModel cartModel;
    private JTable cartTable;
    private JLabel lblTongTienGioHang;
    
    // Mã khách hàng được truyền từ KhachHang_UI sang
    private String currentMaKH; 

    public MuaSamPanel(String maKH) {
        this.currentMaKH = maKH;
        
        setLayout(new BorderLayout(20, 20));
        setBackground(MAIN_BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // ========================================================
        // TIÊU ĐỀ TRANG GIỎ HÀNG
        // ========================================================
        JLabel lblTitle = new JLabel("🛒 GIỎ HÀNG CỦA TÔI", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(5, 5, 5));
        add(lblTitle, BorderLayout.NORTH);

        // ========================================================
        // KHU VỰC BẢNG GIỎ HÀNG (CÓ HÌNH ẢNH, SIZE, MÀU)
        // ========================================================
        JPanel pnlGioHang = new JPanel(new BorderLayout(0, 10));
        pnlGioHang.setBackground(MAIN_BG);

        // Bổ sung thêm "Size" và "Màu Sắc"
        // Index: 0(Chọn), 1(Ảnh), 2(Mã SP), 3(Tên SP), 4(Size), 5(Màu Sắc), 6(Số Lượng), 7(Đơn Giá), 8(Thành Tiền)
        String[] cartCols = {"Chọn", "Hình Ảnh", "Mã SP", "Tên Sản Phẩm", "Size", "Màu Sắc", "Số Lượng", "Đơn Giá", "Thành Tiền"};
        cartModel = new DefaultTableModel(cartCols, 0) {
            @Override 
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Boolean.class; // Cột tick chọn
                if (col == 1) return Icon.class;    // Cột render ảnh
                return super.getColumnClass(col);
            }
            @Override 
            public boolean isCellEditable(int row, int col) {
                return col == 0 || col == 6; // Chỉ cho tick Chọn (0) và sửa Số Lượng (6)
            }
            @Override 
            public void setValueAt(Object aValue, int row, int column) {
                super.setValueAt(aValue, row, column);
                if (column == 0 || column == 6) capNhatTongTien(); // Tự tính tiền khi thao tác
            }
        };

        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(80); // Tăng chiều cao dòng để chứa vừa ảnh
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Chỉnh độ rộng cột
        cartTable.getColumnModel().getColumn(0).setMaxWidth(50);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(80); 
        cartTable.getColumnModel().getColumn(1).setMaxWidth(90);
        cartTable.getColumnModel().getColumn(4).setMaxWidth(60); // Size
        cartTable.getColumnModel().getColumn(5).setMaxWidth(80); // Màu
        cartTable.getColumnModel().getColumn(6).setMaxWidth(80); // Số lượng
        
        // Format tiền tệ cho cột Đơn Giá (7) và Thành Tiền (8)
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        
        DefaultTableCellRenderer currencyRenderer = new DefaultTableCellRenderer() {
            @Override 
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                if (value instanceof Double) value = currencyVN.format(value);
                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            }
        };
        cartTable.getColumnModel().getColumn(7).setCellRenderer(currencyRenderer);
        cartTable.getColumnModel().getColumn(8).setCellRenderer(currencyRenderer);

        JScrollPane scrollPane = new JScrollPane(cartTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        pnlGioHang.add(scrollPane, BorderLayout.CENTER);

        // Nút Xóa khỏi giỏ hàng
        JPanel pnlHanhDongGio = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlHanhDongGio.setBackground(MAIN_BG);
        JButton btnXoaGio = new JButton("🗑️ Xóa Sản Phẩm Đã Chọn");
        btnXoaGio.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnXoaGio.setForeground(Color.BLACK); // Đổi chữ sang ĐEN
        btnXoaGio.addActionListener(e -> xuLyXoaKhoiGio());
        pnlHanhDongGio.add(btnXoaGio);
        pnlGioHang.add(pnlHanhDongGio, BorderLayout.NORTH);

        // ========================================================
        // KHU VỰC CHỐT ĐƠN HÀNG (PHÍA DƯỚI)
        // ========================================================
        JPanel pnlCheckout = new JPanel(new BorderLayout(20, 0));
        pnlCheckout.setBackground(Color.WHITE);
        pnlCheckout.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            new EmptyBorder(15, 20, 15, 20)
        ));

        lblTongTienGioHang = new JLabel("Tổng thanh toán (0 Sản phẩm): 0đ", SwingConstants.RIGHT);
        lblTongTienGioHang.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTongTienGioHang.setForeground(Color.RED);
        pnlCheckout.add(lblTongTienGioHang, BorderLayout.CENTER);

        JButton btnCheckout = new JButton("TIẾN HÀNH ĐẶT HÀNG");
        btnCheckout.setBackground(BRAND_GOLD); // NỀN VÀNG
        btnCheckout.setForeground(Color.BLACK); // CHỮ MÀU ĐEN
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnCheckout.setPreferredSize(new Dimension(250, 50));
        btnCheckout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCheckout.addActionListener(e -> hienThiFormDatHang());
        pnlCheckout.add(btnCheckout, BorderLayout.EAST);

        pnlGioHang.add(pnlCheckout, BorderLayout.SOUTH);

        add(pnlGioHang, BorderLayout.CENTER);

        // Tải dữ liệu giỏ hàng ngay khi mở Tab
        loadGioHangTuDB();
    }

    // ========================================================
    // HÀM LOAD DỮ LIỆU TỪ DATABASE
    // ========================================================
    public void loadGioHangTuDB() {
        cartModel.setRowCount(0); 
        // Lấy thêm KichCo và MauSac từ bảng SANPHAM
        String sql = "SELECT cg.MaSP, sp.TenSP, sp.HinhAnh, sp.KichCo, sp.MauSac, cg.SoLuong, sp.GiaBan " +
                     "FROM GIOHANG gh " +
                     "JOIN CHITIET_GIOHANG cg ON gh.MaGH = cg.MaGH " +
                     "JOIN SANPHAM sp ON cg.MaSP = sp.MaSP " +
                     "WHERE gh.MaKH = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, currentMaKH);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String maSp = rs.getString("MaSP");
                    String tenSp = rs.getString("TenSP");
                    String hinhAnh = rs.getString("HinhAnh");
                    String size = rs.getString("KichCo");
                    String mau = rs.getString("MauSac");
                    if (mau == null) mau = "Mặc định"; // Phòng trường hợp DB ko có màu
                    
                    int soLuong = rs.getInt("SoLuong");
                    double donGia = rs.getDouble("GiaBan");
                    double thanhTien = soLuong * donGia;

                    // Load ảnh
                    ImageIcon icon = loadAndResizeImage(hinhAnh, 70, 70);

                    cartModel.addRow(new Object[]{
                        false, icon, maSp, tenSp, size, mau, soLuong, donGia, thanhTien
                    });
                }
            }
            capNhatTongTien(); 

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ========================================================
    // HÀM XÓA SẢN PHẨM KHỎI GIỎ HÀNG
    // ========================================================
    private void xuLyXoaKhoiGio() {
        int row = cartTable.getSelectedRow();
        if (row < 0) { 
            JOptionPane.showMessageDialog(this, "Vui lòng click vào một sản phẩm trong giỏ để xóa!"); 
            return; 
        }
        
        String maSP = cartTable.getValueAt(row, 2).toString();
        String tenSP = cartTable.getValueAt(row, 3).toString();

        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn bỏ [" + tenSP + "] ra khỏi giỏ hàng?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sqlDel = "DELETE FROM CHITIET_GIOHANG WHERE MaSP = ? AND MaGH = (SELECT MaGH FROM GIOHANG WHERE MaKH = ?)";
            PreparedStatement ps = conn.prepareStatement(sqlDel);
            ps.setString(1, maSP);
            ps.setString(2, currentMaKH);
            
            if(ps.executeUpdate() > 0) {
                cartModel.removeRow(row);
                capNhatTongTien();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ========================================================
    // HÀM TỰ ĐỘNG TÍNH LẠI TIỀN KHI TICK CHỌN/ĐỔI SỐ LƯỢNG
    // ========================================================
    private void capNhatTongTien() {
        double tong = 0;
        int soItemDuocChon = 0;
        
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            Boolean isSelected = (Boolean) cartModel.getValueAt(i, 0);
            if (isSelected != null && isSelected) {
                try {
                    // Update index mới: Số Lượng (6), Đơn Giá (7), Thành Tiền (8)
                    int sl = Integer.parseInt(cartModel.getValueAt(i, 6).toString());
                    double gia = (double) cartModel.getValueAt(i, 7);
                    cartModel.setValueAt(sl * gia, i, 8); 
                    tong += (sl * gia);
                    soItemDuocChon++;
                } catch(Exception e) {}
            }
        }
        lblTongTienGioHang.setText(String.format("Tổng thanh toán (%d Sản phẩm): %s", soItemDuocChon, currencyVN.format(tong)));
    }

    // ========================================================
    // FORM ĐẶT HÀNG (CHỐT ĐƠN) TÍCH HỢP SỔ ĐỊA CHỈ
    // ========================================================
    private void hienThiFormDatHang() {
        boolean hasItem = false;
        double tongTienChot = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            if ((Boolean) cartModel.getValueAt(i, 0)) { 
                hasItem = true; 
                tongTienChot += (double) cartModel.getValueAt(i, 8); // Thành tiền ở cột 8
            }
        }
        if (!hasItem) { 
            JOptionPane.showMessageDialog(this, "Vui lòng tick (☑) chọn ít nhất 1 sản phẩm để tiến hành đặt hàng!"); 
            return; 
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Xác Nhận Đặt Hàng", true);
        dialog.setSize(500, 480); // Tăng form cao lên chút cho thoáng
        dialog.setLocationRelativeTo(this);
        
        JPanel pnlForm = new JPanel(new GridLayout(6, 2, 10, 15));
        pnlForm.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // --- LOGIC SỔ ĐỊA CHỈ ---
        src.dao.DiaChiDAO dcDAO = new src.dao.DiaChiDAO();
        java.util.List<src.model.DiaChi> dsDiaChi = dcDAO.layDanhSachDiaChi(currentMaKH);
        
        JComboBox<src.model.DiaChi> cmbSoDiaChi = new JComboBox<>();
        
        // YÊU CẦU 1: CUSTOM RENDERER ĐỂ XÓA KÝ TỰ ( , , ) THỪA THÃI
        cmbSoDiaChi.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof src.model.DiaChi) {
                    src.model.DiaChi dc = (src.model.DiaChi) value;
                    if (dc.getMaDC() == null || dc.getMaDC().isEmpty()) {
                        setText("--- Chọn địa chỉ đã lưu ---"); // Hiển thị gọn gàng khi chưa chọn
                    } else {
                        setText(dc.getTenNguoiNhan() + " - " + dc.getSdtNguoiNhan() + " (" + dc.getDiaChiChiTiet() + ", " + dc.getPhuongXa() + ", " + dc.getTinhThanh() + ")");
                    }
                }
                return this;
            }
        });

        // Add item rỗng ban đầu (Nhờ Renderer ở trên, nó sẽ chỉ hiện "--- Chọn địa chỉ đã lưu ---")
        cmbSoDiaChi.addItem(new src.model.DiaChi("", "", "", "", "", "", ""));
        for (src.model.DiaChi dc : dsDiaChi) {
            cmbSoDiaChi.addItem(dc);
        }

        JTextField txtTen = new JTextField();
        txtTen.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JTextField txtSdt = new JTextField();
        txtSdt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JTextArea txtDiaChi = new JTextArea(3, 20);
        txtDiaChi.setLineWrap(true);
        // YÊU CẦU 2: SET FONT ĐẸP CHO Ô NHẬP ĐỊA CHỈ
        txtDiaChi.setFont(new Font("Segoe UI", Font.PLAIN, 14)); 
        
        JComboBox<String> cmbPhuongThuc = new JComboBox<>(new String[]{"Thanh toán khi nhận hàng (COD)", "Chuyển khoản Ngân hàng"});
        cmbPhuongThuc.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Sự kiện: Tự động điền khi chọn địa chỉ
        cmbSoDiaChi.addActionListener(e -> {
            src.model.DiaChi selected = (src.model.DiaChi) cmbSoDiaChi.getSelectedItem();
            if (selected != null && selected.getMaDC() != null && !selected.getMaDC().isEmpty()) {
                txtTen.setText(selected.getTenNguoiNhan());
                txtSdt.setText(selected.getSdtNguoiNhan());
                txtDiaChi.setText(selected.getDiaChiChiTiet() + ", " + selected.getPhuongXa() + ", " + selected.getTinhThanh());
            }
        });

        pnlForm.add(new JLabel("Sổ địa chỉ:")); pnlForm.add(cmbSoDiaChi);
        pnlForm.add(new JLabel("Họ & Tên:")); pnlForm.add(txtTen);
        pnlForm.add(new JLabel("Số điện thoại:")); pnlForm.add(txtSdt);
        pnlForm.add(new JLabel("Địa chỉ cụ thể:")); pnlForm.add(new JScrollPane(txtDiaChi));
        pnlForm.add(new JLabel("Thanh toán:")); pnlForm.add(cmbPhuongThuc);

        JButton btnXacNhan = new JButton("CHỐT ĐƠN (" + currencyVN.format(tongTienChot) + ")");
        btnXacNhan.setBackground(BRAND_GOLD); 
        btnXacNhan.setForeground(Color.BLACK); 
        btnXacNhan.setFont(new Font("Segoe UI", Font.BOLD, 15));
        
        double finalTongTienChot = tongTienChot;
        btnXacNhan.addActionListener(e -> {
            src.model.DiaChi selectedDC = (src.model.DiaChi) cmbSoDiaChi.getSelectedItem();
            if(selectedDC == null || selectedDC.getMaDC() == null || selectedDC.getMaDC().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn 1 địa chỉ từ Sổ địa chỉ!\n(Nếu chưa có, hãy sang tab Cập Nhật Hồ Sơ để thêm mới)");
                return;
            }
            if(txtTen.getText().isEmpty() || txtSdt.getText().isEmpty() || txtDiaChi.getText().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng điền đầy đủ thông tin nhận hàng!");
                return;
            }
            String thongTinGiaoHang = String.format("Người nhận: %s | SĐT: %s | Địa chỉ: %s", txtTen.getText(), txtSdt.getText(), txtDiaChi.getText());
            thucHienDatHangToDB(selectedDC.getMaDC(), thongTinGiaoHang, cmbPhuongThuc.getSelectedItem().toString(), finalTongTienChot, dialog);
        });

        dialog.add(pnlForm, BorderLayout.CENTER);
        dialog.add(btnXacNhan, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void thucHienDatHangToDB(String maDC, String ghiChuGiaoHang, String phuongThuc, double tongTien, JDialog dialog) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); 

            // 1. Tạo Đơn Hàng 
            String maDH = "DH" + System.currentTimeMillis();
            String sqlDH = "INSERT INTO DONHANG (MaDH, MaKH, MaDC, LoaiDon, TrangThai, TongTien, HinhThucThanhToan, GhiChu, NgayDat) VALUES (?, ?, ?, 'ONLINE', 'Chờ xác nhận', ?, ?, ?, SYSDATE)";
            PreparedStatement psDH = conn.prepareStatement(sqlDH);
            psDH.setString(1, maDH);
            psDH.setString(2, currentMaKH);
            psDH.setString(3, maDC); 
            psDH.setDouble(4, tongTien);
            psDH.setString(5, phuongThuc.contains("COD") ? "Tiền mặt" : "Chuyển khoản");
            psDH.setString(6, ghiChuGiaoHang);
            psDH.executeUpdate();

            // 2. Chuyển SP từ Giỏ sang Chi Tiết Đơn Hàng
            String sqlCTDH = "INSERT INTO CHITIET_DONHANG (MaDH, MaSP, SoLuong, DonGia, ThanhTien) VALUES (?, ?, ?, ?, ?)";
            String sqlDelGio = "DELETE FROM CHITIET_GIOHANG WHERE MaSP = ? AND MaGH = (SELECT MaGH FROM GIOHANG WHERE MaKH = ?)";
            
            PreparedStatement psCTDH = conn.prepareStatement(sqlCTDH);
            PreparedStatement psDelGio = conn.prepareStatement(sqlDelGio);

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                Boolean isSelected = (Boolean) cartModel.getValueAt(i, 0);
                if (isSelected != null && isSelected) {
                    
                    String maSP = cartModel.getValueAt(i, 2).toString();
                    int sl = Integer.parseInt(cartModel.getValueAt(i, 6).toString());
                    double donGia = (double) cartModel.getValueAt(i, 7);
                    double thanhTien = (double) cartModel.getValueAt(i, 8);

                    psCTDH.setString(1, maDH);
                    psCTDH.setString(2, maSP);
                    psCTDH.setInt(3, sl);
                    psCTDH.setDouble(4, donGia);
                    psCTDH.setDouble(5, thanhTien);
                    psCTDH.addBatch();

                    psDelGio.setString(1, maSP);
                    psDelGio.setString(2, currentMaKH);
                    psDelGio.addBatch();
                }
            }

            psCTDH.executeBatch();
            psDelGio.executeBatch();

            conn.commit(); 
            
            // Đóng hộp thoại ngay lập tức để UX không bị khựng
            dialog.dispose();
            JOptionPane.showMessageDialog(this, "🎉 Đặt hàng thành công!\nĐơn hàng đang chờ shop duyệt. Bạn có thể theo dõi tại tab 'Lịch sử & Hủy đơn'.");
            
            // YÊU CẦU 3: CẬP NHẬT GIAO DIỆN MƯỢT MÀ VÀ ĐỒNG BỘ DATA BẰNG THREAD RIÊNG
            SwingUtilities.invokeLater(() -> {
                loadGioHangTuDB(); // Gọi tải lại giỏ hàng (DB lúc này đã xóa xong chi tiết giỏ)
            });
            
        } catch (Exception ex) {
            if (conn != null) try { conn.rollback(); } catch (SQLException e) {}
            System.err.println("=== LỖI KHI LƯU ĐƠN HÀNG ===");
            ex.printStackTrace();
            JOptionPane.showMessageDialog(dialog, "Lỗi hệ thống khi đặt hàng!");
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) {}
        }
    }
    private void thucHienDatHangToDB(String ghiChuGiaoHang, String phuongThuc, double tongTien, JDialog dialog) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); 

            // 1. Tạo Đơn Hàng (LoaiDon = 'ONLINE', GhiChu = Địa chỉ nhận)
            String maDH = "DH" + System.currentTimeMillis();
            String sqlDH = "INSERT INTO DONHANG (MaDH, MaKH, LoaiDon, TrangThai, TongTien, HinhThucThanhToan, GhiChu, NgayDat) VALUES (?, ?, 'ONLINE', 'Chờ xác nhận', ?, ?, ?, SYSDATE)";
            PreparedStatement psDH = conn.prepareStatement(sqlDH);
            psDH.setString(1, maDH);
            psDH.setString(2, currentMaKH);
            psDH.setDouble(3, tongTien);
            psDH.setString(4, phuongThuc.contains("COD") ? "Tiền mặt" : "Chuyển khoản");
            psDH.setString(5, ghiChuGiaoHang);
            psDH.executeUpdate();

            // 2. Chuyển SP từ Giỏ sang Chi Tiết Đơn Hàng
            String sqlCTDH = "INSERT INTO CHITIET_DONHANG (MaDH, MaSP, SoLuong, DonGia, ThanhTien) VALUES (?, ?, ?, ?, ?)";
            String sqlDelGio = "DELETE FROM CHITIET_GIOHANG WHERE MaSP = ? AND MaGH = (SELECT MaGH FROM GIOHANG WHERE MaKH = ?)";
            
            PreparedStatement psCTDH = conn.prepareStatement(sqlCTDH);
            PreparedStatement psDelGio = conn.prepareStatement(sqlDelGio);

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                Boolean isSelected = (Boolean) cartModel.getValueAt(i, 0);
                if (isSelected != null && isSelected) {
                    
                    // Lấy theo Index mới: MaSP(2), SoLuong(6), DonGia(7), ThanhTien(8)
                    String maSP = cartModel.getValueAt(i, 2).toString();
                    int sl = Integer.parseInt(cartModel.getValueAt(i, 6).toString());
                    double donGia = (double) cartModel.getValueAt(i, 7);
                    double thanhTien = (double) cartModel.getValueAt(i, 8);

                    psCTDH.setString(1, maDH);
                    psCTDH.setString(2, maSP);
                    psCTDH.setInt(3, sl);
                    psCTDH.setDouble(4, donGia);
                    psCTDH.setDouble(5, thanhTien);
                    psCTDH.addBatch();

                    psDelGio.setString(1, maSP);
                    psDelGio.setString(2, currentMaKH);
                    psDelGio.addBatch();
                }
            }

            psCTDH.executeBatch();
            psDelGio.executeBatch();

            conn.commit(); 
            JOptionPane.showMessageDialog(dialog, "🎉 Đặt hàng thành công!\nĐơn hàng đang chờ shop duyệt. Bạn có thể theo dõi tại tab 'Lịch sử & Hủy đơn'.");
            dialog.dispose();
            
            loadGioHangTuDB(); // Reload lại UI giỏ hàng
            
        } catch (Exception ex) {
            if (conn != null) try { conn.rollback(); } catch (SQLException e) {}
            ex.printStackTrace();
            JOptionPane.showMessageDialog(dialog, "Lỗi hệ thống khi đặt hàng!");
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) {}
        }
    }

    // ========================================================
    // HÀM TIỆN ÍCH: TẢI VÀ RESIZE HÌNH ẢNH
    // ========================================================
    private ImageIcon loadAndResizeImage(String imgName, int w, int h) {
        try {
            String path = "src/assets/product_images/" + imgName;
            ImageIcon icon = new ImageIcon(path);
            if (icon.getImageLoadStatus() == MediaTracker.ERRORED) {
                return new ImageIcon(new ImageIcon("src/assets/product_images/no_image.png")
                        .getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
            }
            return new ImageIcon(icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (Exception e) {
            return null;
        }
    }
}