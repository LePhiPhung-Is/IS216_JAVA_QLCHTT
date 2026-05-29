package src.view;

import src.database.DatabaseConnection;
import src.dao.KhuyenMaiDAO; // 💡 Import DAO của bạn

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
    
    private String currentMaKH; 
    private KhuyenMaiDAO kmDAO = new KhuyenMaiDAO(); // 💡 Khởi tạo DAO

    public MuaSamPanel(String maKH) {
        this.currentMaKH = maKH;
        
        setLayout(new BorderLayout(20, 20));
        setBackground(MAIN_BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // ========================================================
        // TIÊU ĐỀ TRANG GIỎ HÀNG
        // ========================================================
        JLabel lblTitle = new JLabel("GIỎ HÀNG CỦA TÔI", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(5, 5, 5));
        add(lblTitle, BorderLayout.NORTH);

        // ========================================================
        // KHU VỰC BẢNG GIỎ HÀNG
        // ========================================================
        JPanel pnlGioHang = new JPanel(new BorderLayout(0, 10));
        pnlGioHang.setBackground(MAIN_BG);

        String[] cartCols = {"Chọn", "Hình Ảnh", "Mã SP", "Tên Sản Phẩm", "Size", "Màu Sắc", "Số Lượng", "Đơn Giá", "Thành Tiền"};
        cartModel = new DefaultTableModel(cartCols, 0) {
            @Override 
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Boolean.class; 
                if (col == 1) return Icon.class;    
                return super.getColumnClass(col);
            }
            @Override 
            public boolean isCellEditable(int row, int col) {
                return col == 0 || col == 6; 
            }
            @Override 
            public void setValueAt(Object aValue, int row, int column) {
                super.setValueAt(aValue, row, column);
                if (column == 0 || column == 6) capNhatTongTien(); 
            }
        };

        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(80); 
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        cartTable.getColumnModel().getColumn(0).setMaxWidth(50);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        cartTable.getColumnModel().getColumn(1).setMaxWidth(90);
        cartTable.getColumnModel().getColumn(4).setMaxWidth(60); 
        cartTable.getColumnModel().getColumn(5).setMaxWidth(80); 
        cartTable.getColumnModel().getColumn(6).setMaxWidth(80); 
        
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

        JPanel pnlHanhDongGio = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlHanhDongGio.setBackground(MAIN_BG);
        JButton btnXoaGio = new JButton("Xóa Sản Phẩm Đã Chọn");
        btnXoaGio.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnXoaGio.setForeground(Color.BLACK); 
        btnXoaGio.addActionListener(e -> xuLyXoaKhoiGio());
        pnlHanhDongGio.add(btnXoaGio);
        pnlGioHang.add(pnlHanhDongGio, BorderLayout.NORTH);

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
        btnCheckout.setBackground(BRAND_GOLD); 
        btnCheckout.setForeground(Color.BLACK); 
        btnCheckout.setOpaque(true); 
        btnCheckout.setBorderPainted(false);
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnCheckout.setPreferredSize(new Dimension(250, 50));
        btnCheckout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCheckout.addActionListener(e -> hienThiFormDatHang());
        pnlCheckout.add(btnCheckout, BorderLayout.EAST);

        pnlGioHang.add(pnlCheckout, BorderLayout.SOUTH);
        add(pnlGioHang, BorderLayout.CENTER);

        loadGioHangTuDB();
    }

    public void loadGioHangTuDB() {
        cartModel.setRowCount(0); 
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
                    if (mau == null) mau = "Mặc định"; 
                    
                    int soLuong = rs.getInt("SoLuong");
                    double donGia = rs.getDouble("GiaBan");
                    double thanhTien = soLuong * donGia;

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

    private void capNhatTongTien() {
        double tong = 0;
        int soItemDuocChon = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            Boolean isSelected = (Boolean) cartModel.getValueAt(i, 0);
            if (isSelected != null && isSelected) {
                try {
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
    // HÀM HIỂN THỊ DIALOG XÁC NHẬN ĐƠN HÀNG
    // ========================================================
    private void hienThiFormDatHang() {
        boolean hasItem = false;
        double tempTongTien = 0; 
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            if ((Boolean) cartModel.getValueAt(i, 0)) { 
                hasItem = true; 
                tempTongTien += (double) cartModel.getValueAt(i, 8); 
            }
        }
        if (!hasItem) { 
            JOptionPane.showMessageDialog(this, "Vui lòng tick (☑) chọn ít nhất 1 sản phẩm để tiến hành đặt hàng!"); 
            return; 
        }

        final double tongTienGoc = tempTongTien;
        final double[] finalTongTienChot = {tongTienGoc};
        final double[] tienDuocGiam = {0};
        final String[] maKhuyenMaiApDung = {""};

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Xác Nhận Đặt Hàng", true);
        dialog.setSize(550, 720); 
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        // --- Header với Logo ---
        JPanel pnlHeader = new JPanel();
        pnlHeader.setBackground(Color.WHITE);
        pnlHeader.setBorder(new EmptyBorder(15, 0, 10, 0));
        try {
            ImageIcon logoIcon = new ImageIcon(new ImageIcon("src/assets/logo.png").getImage()
                    .getScaledInstance(180, 70, Image.SCALE_SMOOTH));
            JLabel lblLogoMain = new JLabel(logoIcon, SwingConstants.CENTER);
            pnlHeader.add(lblLogoMain);
        } catch (Exception e) {
            JLabel lblFallbackTitle = new JLabel("XÁC NHẬN ĐƠN HÀNG", SwingConstants.CENTER);
            lblFallbackTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
            lblFallbackTitle.setForeground(BRAND_GOLD);
            pnlHeader.add(lblFallbackTitle);
        }
        
        // --- Khu vực Form Nhập Liệu ---
        JPanel pnlForm = new JPanel(new GridLayout(6, 2, 10, 20)); 
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setBorder(new EmptyBorder(10, 30, 20, 30));
        
        src.dao.DiaChiDAO dcDAO = new src.dao.DiaChiDAO();
        java.util.List<src.model.DiaChi> dsDiaChi = dcDAO.layDanhSachDiaChi(currentMaKH);
        JComboBox<src.model.DiaChi> cmbSoDiaChi = new JComboBox<>();
        cmbSoDiaChi.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof src.model.DiaChi) {
                    src.model.DiaChi dc = (src.model.DiaChi) value;
                    if (dc.getMaDC() == null || dc.getMaDC().isEmpty()) {
                        setText("--- Chọn địa chỉ đã lưu ---"); 
                    } else {
                        setText(dc.getTenNguoiNhan() + " - " + dc.getSdtNguoiNhan() + " (" + dc.getDiaChiChiTiet() + ", " + dc.getPhuongXa() + ", " + dc.getTinhThanh() + ")");
                    }
                }
                return this;
            }
        });
        cmbSoDiaChi.addItem(new src.model.DiaChi("", "", "", "", "", "", ""));
        for (src.model.DiaChi dc : dsDiaChi) { cmbSoDiaChi.addItem(dc); }

        JTextField txtTen = new JTextField(); txtTen.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        JTextField txtSdt = new JTextField(); txtSdt.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        JTextArea txtDiaChi = new JTextArea(3, 20);
        txtDiaChi.setLineWrap(true); txtDiaChi.setFont(new Font("Segoe UI", Font.PLAIN, 15)); 
        txtDiaChi.setBorder(BorderFactory.createLineBorder(Color.GRAY)); 
        JComboBox<String> cmbPhuongThuc = new JComboBox<>(new String[]{"Thanh toán khi nhận hàng (COD)", "Chuyển khoản Ngân hàng"});
        cmbPhuongThuc.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        // TẠO GIAO DIỆN NHẬP MÃ KHUYẾN MÃI
        JTextField txtKhuyenMai = new JTextField();
        txtKhuyenMai.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        JButton btnApDungKM = new JButton("Áp Dụng");
        btnApDungKM.setBackground(new Color(50, 150, 250));
        btnApDungKM.setForeground(Color.black);
        btnApDungKM.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnApDungKM.setFocusPainted(false);

        JPanel pnlKhuyenMai = new JPanel(new BorderLayout(5, 0));
        pnlKhuyenMai.setBackground(Color.WHITE);
        pnlKhuyenMai.add(txtKhuyenMai, BorderLayout.CENTER);
        pnlKhuyenMai.add(btnApDungKM, BorderLayout.EAST);

        cmbSoDiaChi.addActionListener(e -> {
            src.model.DiaChi selected = (src.model.DiaChi) cmbSoDiaChi.getSelectedItem();
            if (selected != null && selected.getMaDC() != null && !selected.getMaDC().isEmpty()) {
                txtTen.setText(selected.getTenNguoiNhan());
                txtSdt.setText(selected.getSdtNguoiNhan());
                txtDiaChi.setText(selected.getDiaChiChiTiet() + ", " + selected.getPhuongXa() + ", " + selected.getTinhThanh());
            }
        });

        Font labelFont = new Font("Segoe UI", Font.BOLD, 15);

        pnlForm.add(new JLabel("Sổ địa chỉ:", SwingConstants.LEFT){{ setFont(labelFont); }}); pnlForm.add(cmbSoDiaChi);
        pnlForm.add(new JLabel("Họ & Tên:", SwingConstants.LEFT){{ setFont(labelFont); }}); pnlForm.add(txtTen);
        pnlForm.add(new JLabel("Số điện thoại:", SwingConstants.LEFT){{ setFont(labelFont); }}); pnlForm.add(txtSdt);
        pnlForm.add(new JLabel("Địa chỉ cụ thể:", SwingConstants.LEFT){{ setFont(labelFont); }}); pnlForm.add(new JScrollPane(txtDiaChi));
        pnlForm.add(new JLabel("Thanh toán:", SwingConstants.LEFT){{ setFont(labelFont); }}); pnlForm.add(cmbPhuongThuc);
        pnlForm.add(new JLabel("Mã ưu đãi:", SwingConstants.LEFT){{ setFont(labelFont); }}); pnlForm.add(pnlKhuyenMai); 

        // --- Khu vực hiển thị Tiền Giảm & Tổng Tiền ---
        JPanel pnlTongTienInfo = new JPanel(new GridLayout(2, 1, 0, 5));
        pnlTongTienInfo.setBackground(Color.WHITE);
        pnlTongTienInfo.setBorder(new EmptyBorder(0, 30, 10, 30));

        JLabel lblTienGiam = new JLabel("Giảm giá: 0 đ", SwingConstants.RIGHT);
        lblTienGiam.setFont(new Font("Segoe UI", Font.ITALIC, 15));
        lblTienGiam.setForeground(new Color(0, 150, 0));

        JLabel lblTongThanhToan = new JLabel("Thành tiền: " + currencyVN.format(tongTienGoc), SwingConstants.RIGHT);
        lblTongThanhToan.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTongThanhToan.setForeground(Color.RED);

        pnlTongTienInfo.add(lblTienGiam);
        pnlTongTienInfo.add(lblTongThanhToan);

        // 💡 LOGIC NÚT ÁP DỤNG: GỌI PROCEDURE TỪ DAO
        btnApDungKM.addActionListener(e -> {
            String maKM = txtKhuyenMai.getText().trim();
            if(maKM.isEmpty()){
                JOptionPane.showMessageDialog(dialog, "Vui lòng nhập mã khuyến mãi!");
                return;
            }
            
            try {
                // Gọi Procedure
                Object[] result = kmDAO.apDungKhuyenMaiPROC(maKM, tongTienGoc);
                String thongBao = (String) result[0];
                double giam = (Double) result[1];
                
                // Cập nhật lại UI dựa trên kết quả PROCEDURE trả về
                if(giam > 0 || thongBao.equalsIgnoreCase("SUCCESS") || thongBao.toLowerCase().contains("thành công")) { 
                    tienDuocGiam[0] = giam;
                    finalTongTienChot[0] = tongTienGoc - giam;
                    maKhuyenMaiApDung[0] = maKM;
                    lblTienGiam.setText("Giảm giá: -" + currencyVN.format(giam) + " (" + maKM + ")");
                    lblTongThanhToan.setText("Thành tiền: " + currencyVN.format(finalTongTienChot[0]));
                    
                    String msg = thongBao.equalsIgnoreCase("SUCCESS") ? "Áp dụng thành công! Giảm: " + currencyVN.format(giam) : thongBao;
                    JOptionPane.showMessageDialog(dialog, msg);
                } else { 
                    tienDuocGiam[0] = 0;
                    finalTongTienChot[0] = tongTienGoc;
                    maKhuyenMaiApDung[0] = "";
                    lblTienGiam.setText("Giảm giá: 0 đ");
                    lblTongThanhToan.setText("Thành tiền: " + currencyVN.format(tongTienGoc));
                    JOptionPane.showMessageDialog(dialog, thongBao, "Thông báo", JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Lỗi kiểm tra mã ưu đãi: " + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Nút Xác Nhận
        JButton btnXacNhan = new JButton("XÁC NHẬN ĐƠN HÀNG");
        btnXacNhan.setBackground(BRAND_GOLD); 
        btnXacNhan.setForeground(Color.BLACK); 
        btnXacNhan.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnXacNhan.setOpaque(true); 
        btnXacNhan.setBorderPainted(false); 
        btnXacNhan.setPreferredSize(new Dimension(300, 45));
        btnXacNhan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btnXacNhan.addActionListener(e -> {
            src.model.DiaChi selectedDC = (src.model.DiaChi) cmbSoDiaChi.getSelectedItem();
            if(selectedDC == null || selectedDC.getMaDC() == null || selectedDC.getMaDC().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn 1 địa chỉ từ Sổ địa chỉ!");
                return;
            }
            if(txtTen.getText().isEmpty() || txtSdt.getText().isEmpty() || txtDiaChi.getText().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng điền đầy đủ thông tin nhận hàng!");
                return;
            }
            
            String thongTinGiaoHang = String.format("Người nhận: %s | SĐT: %s | Địa chỉ: %s", txtTen.getText(), txtSdt.getText(), txtDiaChi.getText());
            String phuongThuc = cmbPhuongThuc.getSelectedItem().toString();
            String maDH = "DH" + System.currentTimeMillis(); 

            if (phuongThuc.contains("Chuyển khoản")) {
                hienThiDialogChuyenKhoan(maDH, finalTongTienChot[0], selectedDC.getMaDC(), thongTinGiaoHang, phuongThuc, maKhuyenMaiApDung[0], dialog);
            } else {
                thucHienDatHangToDB(maDH, selectedDC.getMaDC(), thongTinGiaoHang, phuongThuc, finalTongTienChot[0], maKhuyenMaiApDung[0], dialog);
            }
        });
        
        JPanel pnlBottomBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlBottomBtn.setBackground(Color.WHITE);
        pnlBottomBtn.setBorder(new EmptyBorder(0, 0, 20, 0));
        pnlBottomBtn.add(btnXacNhan);

        JPanel pnlSouth = new JPanel(new BorderLayout());
        pnlSouth.setBackground(Color.WHITE);
        pnlSouth.add(pnlTongTienInfo, BorderLayout.NORTH);
        pnlSouth.add(pnlBottomBtn, BorderLayout.CENTER);

        dialog.add(pnlHeader, BorderLayout.NORTH);
        dialog.add(pnlForm, BorderLayout.CENTER);
        dialog.add(pnlSouth, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // ========================================================
    // HÀM HIỂN THỊ DIALOG QUÉT MÃ QR 
    // ========================================================
    private void hienThiDialogChuyenKhoan(String maDH, double tongTien, String maDC, String ghiChuGiaoHang, String phuongThuc, String maKM, JDialog parentDialog) {
        JDialog qrDialog = new JDialog(parentDialog, "Thanh Toán Chuyển Khoản", true);
        
        qrDialog.setSize(520, 750); 
        qrDialog.setLocationRelativeTo(parentDialog);
        qrDialog.setLayout(new BorderLayout());
        qrDialog.getContentPane().setBackground(Color.WHITE);

        JPanel pnlHeaderQR = new JPanel();
        pnlHeaderQR.setBackground(Color.WHITE);
        pnlHeaderQR.setBorder(new EmptyBorder(15, 0, 5, 0)); 
        try {
            ImageIcon logoIconQR = new ImageIcon(new ImageIcon("src/assets/logo.png").getImage()
                    .getScaledInstance(180, 70, Image.SCALE_SMOOTH));
            JLabel lblLogoQR = new JLabel(logoIconQR, SwingConstants.CENTER);
            pnlHeaderQR.add(lblLogoQR);
        } catch (Exception e) {}
        
        JPanel pnlInfo = new JPanel(new GridLayout(6, 1, 5, 5)); 
        pnlInfo.setBackground(Color.WHITE);
        pnlInfo.setBorder(new EmptyBorder(5, 80, 5, 30)); 

        JLabel lblTitle = new JLabel("THÔNG TIN THANH TOÁN QR", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(BRAND_GOLD);
        
        JPanel pnlTitle = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlTitle.setBackground(Color.WHITE);
        pnlTitle.add(lblTitle);

        Font baseFont = new Font("Segoe UI", Font.PLAIN, 16);
        Font boldFont = new Font("Segoe UI", Font.BOLD, 16);

        pnlInfo.add(new JLabel("<html>Ngân hàng: <font color='#555555'><b>Vietcombank</b></font></html>", SwingConstants.LEFT){{setFont(baseFont);}});
        pnlInfo.add(new JLabel("<html>Chủ tài khoản: <font color='#555555'><b>DOAN XUAN CHIEN</b></font></html>", SwingConstants.LEFT){{setFont(baseFont);}});
        pnlInfo.add(new JLabel("<html>Số tài khoản: <font color='#555555'><b>1049390053</b></font></html>", SwingConstants.LEFT){{setFont(baseFont);}});
        
        JLabel lblAmount = new JLabel("<html>Số tiền: </html>", SwingConstants.LEFT){{setFont(baseFont);}};
        lblAmount.setText("<html>Số tiền: <font color='red'>" + currencyVN.format(tongTien) + "</font></html>");
        lblAmount.setFont(boldFont);
        pnlInfo.add(lblAmount);

        JLabel lblNoiDung = new JLabel("<html>Nội dung CK: </html>", SwingConstants.LEFT){{setFont(baseFont);}};
        lblNoiDung.setText("<html>Nội dung CK: <font color='blue'>" + maDH + "</font></html>");
        lblNoiDung.setFont(boldFont);
        pnlInfo.add(lblNoiDung);

        JPanel pnlQRHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        pnlQRHolder.setBackground(Color.WHITE);
        JLabel lblQR = new JLabel();
        try {
            ImageIcon originalIcon = new ImageIcon("src/assets/qr_thanhtoan.jpg");
            Image img = originalIcon.getImage();
            int originalWidth = originalIcon.getIconWidth();
            int originalHeight = originalIcon.getIconHeight();
            
            if(originalWidth > 0 && originalHeight > 0) {
                int targetHeight = 320; 
                int targetWidth = (originalWidth * targetHeight) / originalHeight;
                
                Image scaledImg = img.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
                lblQR.setIcon(new ImageIcon(scaledImg));
            } else {
                lblQR.setText("Không đọc được kích thước ảnh!");
            }
        } catch (Exception ex) {
            lblQR.setText("Không load được ảnh QR!");
        }
        pnlQRHolder.add(lblQR);

        JButton btnDone = new JButton("TÔI ĐÃ CHUYỂN KHOẢN");
        btnDone.setBackground(BRAND_GOLD);
        btnDone.setForeground(Color.BLACK);
        btnDone.setOpaque(true); 
        btnDone.setBorderPainted(false); 
        btnDone.setFocusPainted(false);
        btnDone.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnDone.setPreferredSize(new Dimension(280, 48));
        btnDone.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btnDone.addActionListener(e -> {
            qrDialog.dispose();
            thucHienDatHangToDB(maDH, maDC, ghiChuGiaoHang, phuongThuc, tongTien, maKM, parentDialog);
        });

        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlBottom.setBackground(Color.WHITE);
        pnlBottom.setBorder(new EmptyBorder(5, 0, 20, 0));
        pnlBottom.add(btnDone);

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setBackground(Color.WHITE);
        pnlTop.add(pnlHeaderQR, BorderLayout.NORTH);
        pnlTop.add(pnlTitle, BorderLayout.SOUTH);

        JPanel pnlCenter = new JPanel(new BorderLayout());
        pnlCenter.setBackground(Color.WHITE);
        pnlCenter.add(pnlInfo, BorderLayout.NORTH); 
        pnlCenter.add(pnlQRHolder, BorderLayout.CENTER); 

        qrDialog.add(pnlTop, BorderLayout.NORTH); 
        qrDialog.add(pnlCenter, BorderLayout.CENTER);
        qrDialog.add(pnlBottom, BorderLayout.SOUTH);

        qrDialog.setVisible(true);
    }

    // ========================================================
    // HÀM LƯU VÀO DATABASE (💡 ĐÃ BỔ SUNG LỆNH TRỪ LƯỢT DÙNG KHUYẾN MÃI TẠI ĐÂY)
    // ========================================================
    private void thucHienDatHangToDB(String maDH, String maDC, String ghiChuGiaoHang, String phuongThuc, double tongTien, String maKM, JDialog dialog) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); 

            String sqlDH = "INSERT INTO DONHANG (MaDH, MaKH, MaDC, LoaiDon, TrangThai, TongTien, HinhThucThanhToan, GhiChu, MaKM, NgayDat) VALUES (?, ?, ?, 'ONLINE', 'Chờ xác nhận', ?, ?, ?, ?, SYSDATE)";
            PreparedStatement psDH = conn.prepareStatement(sqlDH);
            psDH.setString(1, maDH);
            psDH.setString(2, currentMaKH);
            psDH.setString(3, maDC); 
            psDH.setDouble(4, tongTien);
            psDH.setString(5, phuongThuc.contains("COD") ? "Tiền mặt" : "Chuyển khoản");
            psDH.setString(6, ghiChuGiaoHang);
            
            if (maKM != null && !maKM.isEmpty()) {
                psDH.setString(7, maKM);
            } else {
                psDH.setNull(7, java.sql.Types.VARCHAR);
            }
            
            psDH.executeUpdate();

            String sqlCTDH = "INSERT INTO CHITIET_DONHANG (MaDH, MaSP, SoLuong, DonGia) VALUES (?, ?, ?, ?)";
            String sqlDelGio = "DELETE FROM CHITIET_GIOHANG WHERE MaSP = ? AND MaGH = (SELECT MaGH FROM GIOHANG WHERE MaKH = ?)";
            
            PreparedStatement psCTDH = conn.prepareStatement(sqlCTDH);
            PreparedStatement psDelGio = conn.prepareStatement(sqlDelGio);

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                Boolean isSelected = (Boolean) cartModel.getValueAt(i, 0);
                if (isSelected != null && isSelected) {
                    
                    String maSP = cartModel.getValueAt(i, 2).toString();
                    int sl = Integer.parseInt(cartModel.getValueAt(i, 6).toString());
                    double donGia = (double) cartModel.getValueAt(i, 7);

                    psCTDH.setString(1, maDH);
                    psCTDH.setString(2, maSP);
                    psCTDH.setInt(3, sl);
                    psCTDH.setDouble(4, donGia);
                    psCTDH.addBatch();

                    psDelGio.setString(1, maSP);
                    psDelGio.setString(2, currentMaKH);
                    psDelGio.addBatch();
                }
            }

            psCTDH.executeBatch();
            psDelGio.executeBatch();

            // ========================================================
            // 💡 QUAN TRỌNG NHẤT: CẬP NHẬT TRỪ ĐI 1 LƯỢT DÙNG KHUYẾN MÃI
            // ========================================================
            if (maKM != null && !maKM.isEmpty()) {
                String sqlTruKM = "UPDATE KHUYENMAI SET SoLuotDung = SoLuotDung - 1 WHERE MaKM = ?";
                try (PreparedStatement psTruKM = conn.prepareStatement(sqlTruKM)) {
                    psTruKM.setString(1, maKM);
                    psTruKM.executeUpdate();
                }
            }

            conn.commit(); 
            
            dialog.dispose();
            JOptionPane.showMessageDialog(this, "🎉 Đặt hàng thành công!\nĐơn hàng đang chờ shop duyệt. Bạn có thể theo dõi tại tab 'Lịch sử & Hủy đơn'.");
            
            SwingUtilities.invokeLater(() -> {
                loadGioHangTuDB(); 
            });
            
        } catch (Exception ex) {
            if (conn != null) try { conn.rollback(); } catch (SQLException e) {}
            ex.printStackTrace(); 
            JOptionPane.showMessageDialog(dialog, "Lỗi Database:\n" + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) {}
        }
    }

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