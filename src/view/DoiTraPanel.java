package src.view;

import src.model.DonHang;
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

public class DoiTraPanel extends JPanel {

    // ===== MÀU GIAO DIỆN =====
    private final Color MAIN_BG = new Color(244, 247, 246);
    private final Color BRAND_GOLD = new Color(212, 175, 55);
    private final Color SIDEBAR_BG = new Color(5, 5, 5);
    private final Color ROW_WHITE = Color.WHITE;

    private final NumberFormat currencyVN = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    
    // ===== COMPONENTS =====
    private DefaultTableModel tableModel;
    private JTable table;
    
    private JTextField txtTimDH;
    private JLabel lblDonHangInfo, lblSpCuInfo;
    private JComboBox<String> cmbLyDo;

    // ===== LƯU TRỮ =====
    private DonHang currentDH = null;
    private double tongTienTraLai = 0;
    private int soLuongMonTraLai = 0;

    public DoiTraPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(MAIN_BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // ===== TOP PANEL: TIÊU ĐỀ & NÚT XEM LỊCH SỬ =====
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(MAIN_BG);
        
        JLabel title = new JLabel("XỬ LÝ TRẢ HÀNG");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(SIDEBAR_BG);
        topPanel.add(title, BorderLayout.WEST);

        // THÊM NÚT XEM LỊCH SỬ Ở GÓC PHẢI
        JButton btnLichSu = new JButton("Xem Lịch Sử Đổi Trả");
        btnLichSu.setBackground(SIDEBAR_BG);
        btnLichSu.setForeground(Color.BLACK);
        btnLichSu.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLichSu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLichSu.setFocusPainted(false);
        btnLichSu.addActionListener(e -> hienThiLichSuDoiTra());
        topPanel.add(btnLichSu, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // ===== CENTER PANEL =====
        JPanel centerPanel = new JPanel(new BorderLayout(20, 0));
        centerPanel.setBackground(MAIN_BG);
        
        centerPanel.add(buildFormPanel(), BorderLayout.WEST);
        centerPanel.add(buildTablePanel(), BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ROW_WHITE);
        panel.setPreferredSize(new Dimension(380, 0));
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), "📝 Form Xử Lý Trả Hàng"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); 
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;

        // 1. Tìm đơn hàng
        JPanel pnlTimDH = new JPanel(new BorderLayout(5, 0));
        pnlTimDH.setBackground(ROW_WHITE);
        txtTimDH = new JTextField(); txtTimDH.setPreferredSize(new Dimension(150, 32));
        JButton btnTimDH = new JButton("Tìm Đơn");
        btnTimDH.setBackground(BRAND_GOLD); btnTimDH.setForeground(Color.BLACK);
        pnlTimDH.add(txtTimDH, BorderLayout.CENTER); pnlTimDH.add(btnTimDH, BorderLayout.EAST);
        
        gbc.gridy = 0; panel.add(new JLabel("Nhập Mã Đơn Hàng:"), gbc);
        gbc.gridy = 1; panel.add(pnlTimDH, gbc);

        lblDonHangInfo = new JLabel("Chưa chọn đơn hàng...");
        lblDonHangInfo.setForeground(new Color(100, 100, 100));
        gbc.gridy = 2; panel.add(lblDonHangInfo, gbc);

        // 2. Info chọn bảng
        gbc.gridy = 3; panel.add(new JLabel("Đang chọn từ bảng:"), gbc);
        lblSpCuInfo = new JLabel("<html><i>Hãy tick (☑) và sửa số lượng trên bảng</i></html>");
        lblSpCuInfo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0, 150, 136)), new EmptyBorder(10, 10, 10, 10)));
        gbc.gridy = 4; panel.add(lblSpCuInfo, gbc);

        // 3. Lý do trả hàng
        gbc.gridy = 5; panel.add(new JLabel("Lý do Trả hàng:"), gbc);
        cmbLyDo = new JComboBox<>(new String[]{"Sản phẩm lỗi do cửa hàng", "Khách đổi ý/không thích", "Đổi size, màu sắc khác", "Lý do khác..."});
        cmbLyDo.setPreferredSize(new Dimension(0, 32)); cmbLyDo.setBackground(Color.WHITE);
        gbc.gridy = 6; panel.add(cmbLyDo, gbc);

        // 4. Nút Xác nhận
        JPanel pnlBtns = new JPanel(new GridLayout(1, 2, 10, 0)); pnlBtns.setBackground(ROW_WHITE);
        JButton btnXacNhan = new JButton("XÁC NHẬN TRẢ"); btnXacNhan.setBackground(new Color(220, 53, 69)); btnXacNhan.setForeground(Color.WHITE);
        JButton btnLamMoi = new JButton("Làm Mới"); btnLamMoi.setBackground(Color.LIGHT_GRAY);
        pnlBtns.add(btnLamMoi); pnlBtns.add(btnXacNhan);
        gbc.gridy = 7; gbc.insets = new Insets(25, 10, 10, 10); panel.add(pnlBtns, gbc);
        gbc.gridy = 8; gbc.weighty = 1.0; panel.add(new JLabel(""), gbc);

        btnTimDH.addActionListener(e -> timKiemDonHang());
        btnLamMoi.addActionListener(e -> lamMoiForm());
        btnXacNhan.addActionListener(e -> xacNhanTraHang());

        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(MAIN_BG);

        String[] cols = {"Chọn", "Mã SP", "Tên SP (Màu-Size)", "SL Mua", "SL Trả", "Đơn Giá", "Thành Tiền"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class; 
                if (columnIndex == 3 || columnIndex == 4) return Integer.class;
                if (columnIndex == 5 || columnIndex == 6) return Double.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0 || col == 4; // Chỉ cho sửa Checkbox và Cột SL Trả
            }

            @Override
            public void setValueAt(Object aValue, int row, int column) {
                if (column == 4) {
                    try {
                        int slNhap = Integer.parseInt(aValue.toString());
                        int slMua = (int) getValueAt(row, 3);
                        
                        if (slNhap < 0) slNhap = 0;
                        if (slNhap > slMua) {
                            slNhap = slMua;
                            JOptionPane.showMessageDialog(null, "Không được trả quá số lượng đã mua!");
                        }
                        
                        super.setValueAt(slNhap, row, column); 
                        super.setValueAt(slNhap > 0, row, 0); // Tự động tick

                        double donGia = (double) getValueAt(row, 5);
                        super.setValueAt(slNhap * donGia, row, 6);
                        tinhTongTienCacMonDaChon();
                    } catch (Exception ignored) {}
                } 
                else if (column == 0) {
                    boolean isChecked = (boolean) aValue;
                    super.setValueAt(isChecked, row, column);
                    
                    int currentSl = (int) getValueAt(row, 4);
                    double donGia = (double) getValueAt(row, 5);
                    
                    if (isChecked && currentSl == 0) {
                        super.setValueAt(1, row, 4); 
                        super.setValueAt(1 * donGia, row, 6);
                    } else if (!isChecked) {
                        super.setValueAt(0, row, 4); 
                        super.setValueAt(0.0, row, 6);
                    }
                    tinhTongTienCacMonDaChon();
                } else {
                    super.setValueAt(aValue, row, column);
                }
            }
        };
        
        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);

        DefaultTableCellRenderer currencyRenderer = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                if (value instanceof Double) value = currencyVN.format(value);
                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            }
        };
        table.getColumnModel().getColumn(5).setCellRenderer(currencyRenderer);
        table.getColumnModel().getColumn(6).setCellRenderer(currencyRenderer);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY), "Bảng Sản Phẩm (Nhấp đúp vào cột [SL Trả] để sửa)"));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void tinhTongTienCacMonDaChon() {
        tongTienTraLai = 0; soLuongMonTraLai = 0;
        for(int i = 0; i < tableModel.getRowCount(); i++) {
            Boolean isChecked = (Boolean) tableModel.getValueAt(i, 0);
            int sl = (int) tableModel.getValueAt(i, 4);
            if(isChecked != null && isChecked && sl > 0) {
                tongTienTraLai += (double) tableModel.getValueAt(i, 6);
                soLuongMonTraLai += sl;
            }
        }
        if(soLuongMonTraLai > 0) {
            lblSpCuInfo.setText(String.format("<html><b>Đang xử lý: %d sản phẩm</b><br><span style='color:red; font-size:12px;'>Hoàn tiền: %s</span></html>", 
                    soLuongMonTraLai, currencyVN.format(tongTienTraLai)));
        } else {
            lblSpCuInfo.setText("<html><i>Hãy tick (☑) và sửa số lượng trên bảng</i></html>");
        }
    }

    private void timKiemDonHang() {
        String maDH = txtTimDH.getText().trim();
        if(maDH.isEmpty()) return;
        currentDH = null; 
        
        String tenKhachHang = "";
        String sdtKhachHang = "";
        int diemTichLuy = 0;

        String sql = "SELECT d.MaDH, d.MaKH, d.TongTien, k.TenKH, k.SDT, k.DiemTichLuy " +
                     "FROM DONHANG d LEFT JOIN KHACHHANG k ON d.MaKH = k.MaKH " +
                     "WHERE d.MaDH = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
             ps.setString(1, maDH);
             ResultSet rs = ps.executeQuery();
             
             if(rs.next()) {
                 currentDH = new DonHang();
                 currentDH.setMaDH(rs.getString("MaDH"));
                 currentDH.setMaKH(rs.getString("MaKH")); 
                 currentDH.setTongTien(rs.getDouble("TongTien"));
                 
                 if (currentDH.getMaKH() != null) {
                     tenKhachHang = rs.getString("TenKH");
                     sdtKhachHang = rs.getString("SDT");
                     diemTichLuy = rs.getInt("DiemTichLuy");
                 }
             }
        } catch (Exception e) { e.printStackTrace(); }

        if(currentDH != null) {
            String infoHtml = "<html>Tổng tiền đơn: <b style='color:#e74c3c;'>" + currencyVN.format(currentDH.getTongTien()) + "</b><br>";
            
            if (currentDH.getMaKH() != null) {
                infoHtml += "Khách: <b>" + tenKhachHang + "</b> - SĐT: <b>" + sdtKhachHang + "</b><br>";
                infoHtml += "Điểm tích lũy: <b style='color:#27ae60;'>" + diemTichLuy + " điểm</b></html>";
            } else {
                infoHtml += "Khách: <b>Khách vãng lai</b></html>";
            }
            
            lblDonHangInfo.setText(infoHtml);
            loadChiTietDonHang(maDH);
            
        } else {
            JOptionPane.showMessageDialog(this, "Không tìm thấy đơn hàng!"); lamMoiForm();
        }
    }

    private void loadChiTietDonHang(String maDH) {
        tableModel.setRowCount(0); 
        String sql = "SELECT ct.MaSP, sp.TenSP, sp.MauSac, sp.KichCo, ct.SoLuong, ct.DonGia " +
                     "FROM CHITIET_DONHANG ct JOIN SANPHAM sp ON ct.MaSP = sp.MaSP WHERE ct.MaDH = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
             ps.setString(1, maDH);
             ResultSet rs = ps.executeQuery();
             while(rs.next()) {
                 String tenSp = rs.getString("TenSP") + " (" + rs.getString("MauSac") + " - " + rs.getString("KichCo") + ")";
                 int slMua = rs.getInt("SoLuong");
                 double donGia = rs.getDouble("DonGia");
                 tableModel.addRow(new Object[]{false, rs.getString("MaSP"), tenSp, slMua, 0, donGia, 0.0});
             }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void xacNhanTraHang() {
        if(currentDH == null || soLuongMonTraLai == 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn ít nhất 1 sản phẩm trên bảng để trả!"); return;
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); 

            String lyDo = cmbLyDo.getSelectedItem().toString();
            String sqlLichSu = "INSERT INTO LICHSUDOITRA (MaDT, MaDH, MaSP, SoLuong, LyDo, ThanhTien) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement psLichSu = conn.prepareStatement(sqlLichSu);

            for(int i = 0; i < table.getRowCount(); i++) {
                Boolean isChecked = (Boolean) table.getValueAt(i, 0);
                int slTraLai = (int) table.getValueAt(i, 4);

                if(isChecked != null && isChecked && slTraLai > 0) {
                    String maSpCu = table.getValueAt(i, 1).toString();
                    int slMuaGoc = (int) table.getValueAt(i, 3);
                    double donGiaCu = (double) table.getValueAt(i, 5);
                    double thanhTienTraMonNay = slTraLai * donGiaCu;

                    String maDT = "DT" + System.currentTimeMillis() + i; 
                    psLichSu.setString(1, maDT);
                    psLichSu.setString(2, currentDH.getMaDH());
                    psLichSu.setString(3, maSpCu);
                    psLichSu.setInt(4, slTraLai);
                    psLichSu.setString(5, lyDo);
                    psLichSu.setDouble(6, thanhTienTraMonNay);
                    psLichSu.executeUpdate();

                    if (slTraLai == slMuaGoc) {
                        try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM CHITIET_DONHANG WHERE MaDH = ? AND MaSP = ?")) {
                            psDel.setString(1, currentDH.getMaDH()); psDel.setString(2, maSpCu); psDel.executeUpdate();
                        }
                    } else {
                        try (PreparedStatement psUpd = conn.prepareStatement("UPDATE CHITIET_DONHANG SET SoLuong = ? WHERE MaDH = ? AND MaSP = ?")) {
                            psUpd.setInt(1, slMuaGoc - slTraLai); 
                            psUpd.setString(2, currentDH.getMaDH()); 
                            psUpd.setString(3, maSpCu); 
                            psUpd.executeUpdate();
                        }
                    }
                }
            }

            try (PreparedStatement psDH = conn.prepareStatement("UPDATE DONHANG SET TongTien = GREATEST(0, TongTien - ?) WHERE MaDH = ?")) {
                psDH.setDouble(1, tongTienTraLai); 
                psDH.setString(2, currentDH.getMaDH()); 
                psDH.executeUpdate();
            }

            int diemBiThuHoi = (int) (tongTienTraLai / 1000);
            if (currentDH.getMaKH() != null && !currentDH.getMaKH().trim().isEmpty() && diemBiThuHoi > 0) {
                String sqlTruDiem = "UPDATE KHACHHANG SET DiemTichLuy = GREATEST(0, DiemTichLuy - ?) WHERE MaKH = ?";
                try (PreparedStatement psTruDiem = conn.prepareStatement(sqlTruDiem)) {
                    psTruDiem.setInt(1, diemBiThuHoi);
                    psTruDiem.setString(2, currentDH.getMaKH());
                    psTruDiem.executeUpdate();
                }
            }

            conn.commit(); 
            
            String msg = "TRẢ HÀNG THÀNH CÔNG!\nCửa hàng Hoàn Tiền: " + currencyVN.format(tongTienTraLai);
            if (diemBiThuHoi > 0) {
                msg += "\nThu hồi điểm khách hàng: -" + diemBiThuHoi + " điểm";
            }
            JOptionPane.showMessageDialog(this, msg);

            timKiemDonHang();

        } catch (Exception ex) {
            if (conn != null) try { conn.rollback(); } catch (SQLException e) {}
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi Database! Đã hủy toàn bộ thao tác Trả Hàng.");
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) {}
        }
    }

    private void lamMoiForm() {
        tableModel.setRowCount(0); lblDonHangInfo.setText("...");
        lblSpCuInfo.setText("<html><i>Hãy tick (☑) và sửa số lượng trên bảng</i></html>");
        currentDH = null; 
        tongTienTraLai = 0; soLuongMonTraLai = 0;
    }

    // =========================================================================
    // HÀM MỚI: HIỂN THỊ CỬA SỔ XEM LỊCH SỬ ĐỔI TRẢ
    // =========================================================================
    private void hienThiLichSuDoiTra() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Lịch Sử Đổi Trả Gần Đây", true);
        dialog.setSize(950, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        // Khởi tạo bảng dữ liệu
        String[] columns = {"STT", "Mã Đổi Trả", "Mã Đơn Gốc", "Tên Sản Phẩm", "SL Trả", "Hoàn Tiền", "Lý Do"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        
        JTable tblLichSu = new JTable(model);
        tblLichSu.setRowHeight(30);
        tblLichSu.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        // Căn chỉnh độ rộng các cột cho đẹp mắt
        tblLichSu.getColumnModel().getColumn(0).setMaxWidth(50); // STT
        tblLichSu.getColumnModel().getColumn(3).setPreferredWidth(250); // Tên SP
        tblLichSu.getColumnModel().getColumn(4).setMaxWidth(70); // SL Trả

        // Định dạng cột Hoàn Tiền thành tiền tệ VNĐ
        DefaultTableCellRenderer currencyRenderer = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                if (value instanceof Double) value = currencyVN.format(value);
                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            }
        };
        tblLichSu.getColumnModel().getColumn(5).setCellRenderer(currencyRenderer);

        // Kéo dữ liệu từ Database lên
        String sql = "SELECT l.MaDT, l.MaDH, s.TenSP, l.SoLuong, l.ThanhTien, l.LyDo " +
                     "FROM LICHSUDOITRA l " +
                     "JOIN SANPHAM s ON l.MaSP = s.MaSP " +
                     "ORDER BY l.MaDT DESC"; // Order giảm dần theo mã để giao dịch mới nhất nằm trên cùng

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
             
            int stt = 1;
            while (rs.next()) {
                model.addRow(new Object[]{
                    stt++, 
                    rs.getString("MaDT"), 
                    rs.getString("MaDH"), 
                    rs.getString("TenSP"), 
                    rs.getInt("SoLuong"), 
                    rs.getDouble("ThanhTien"), 
                    rs.getString("LyDo")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Không thể tải lịch sử đổi trả: " + e.getMessage());
        }

        // Bọc bảng vào ScrollPane và add vào form
        JPanel pnlContent = new JPanel(new BorderLayout());
        pnlContent.setBorder(new EmptyBorder(10, 10, 10, 10));
        pnlContent.setBackground(Color.WHITE);
        pnlContent.add(new JScrollPane(tblLichSu), BorderLayout.CENTER);
        
        // Thêm nút Đóng
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBottom.setBackground(Color.WHITE);
        JButton btnClose = new JButton("Đóng Cửa Sổ");
        btnClose.setBackground(SIDEBAR_BG);
        btnClose.setForeground(Color.BLACK);
        btnClose.setFocusPainted(false);
        btnClose.addActionListener(e -> dialog.dispose());
        pnlBottom.add(btnClose);

        dialog.add(pnlContent, BorderLayout.CENTER);
        dialog.add(pnlBottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}