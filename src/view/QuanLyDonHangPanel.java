package src.view;   

import src.dao.DonHangDAO;
import src.dao.KhachHangDAO;
import src.dao.KhuyenMaiDAO;
import src.dao.SanPhamDAO;
import src.model.ChiTietDonHang;
import src.model.DonHang;
import src.model.KhachHang;
import src.model.KhuyenMai;
import src.model.SanPham;

import src.database.DatabaseConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.io.File;
import java.io.FileOutputStream;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Import thư viện PDF mới để kẻ bảng
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

public class QuanLyDonHangPanel extends JPanel {
    
    private final Color MAIN_BG = new Color(244, 247, 246);
    private final Color BRAND_GOLD = new Color(212, 175, 55);
    private final Color SIDEBAR_BG = new Color(5, 5, 5);
    private final Color ROW_WHITE = Color.WHITE;

    private DefaultTableModel cartTableModel;
    private JTable cartTable;
    private JTextField txtTimKiem, txtKhuyenMai, txtSdtKhachHang;
    private JTextField txtMaNV, txtDiemSuDung; 
    private JComboBox<String> cmbPhuongThuc; 
    
    private JLabel lblTongTien, lblGiamGia, lblThanhTien, lblDiemThuong; 
    private JPanel pnlSearchResults; 

    private DefaultTableModel onlineOrderModel;
    private DefaultTableModel onlineOrderDetailModel;
    private JTable onlineOrderTable;
    private JTable onlineOrderDetailTable;

    private String currentMaKH = null; 
    private KhuyenMai khuyenMaiDangApDung = null;

    private double tongTien = 0;
    private double tienGiamGiaKM = 0;
    
    private int currentDiemTichLuy = 0;
    private int diemSuDungHopLe = 0;
    private double tienGiamTuDiem = 0;
    private int diemThuong = 0;
    
    // Khởi tạo tương thích với mọi phiên bản Java (thay thế Locale.of)
private final NumberFormat currencyVN = NumberFormat.getCurrencyInstance(Locale.of("vi", "VN"));
    public QuanLyDonHangPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(MAIN_BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(MAIN_BG);

        JLabel title = new JLabel("QUẢN LÝ ĐƠN HÀNG");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(SIDEBAR_BG);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(MAIN_BG);

        JButton btnOnline = new JButton("Xác nhận đơn hàng trực tuyến");
        btnOnline.setBackground(BRAND_GOLD);
        btnOnline.setForeground(Color.BLACK);
        btnOnline.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton btnTaiQuay = new JButton("Lập đơn hàng tại quầy");
        btnTaiQuay.setBackground(SIDEBAR_BG);
        btnTaiQuay.setForeground(Color.BLACK);
        btnTaiQuay.setFont(new Font("Segoe UI", Font.BOLD, 13));

        buttonPanel.add(btnOnline);
        buttonPanel.add(btnTaiQuay);

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        CardLayout cardLayout = new CardLayout();
        JPanel cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(MAIN_BG);

        cardPanel.add(buildOnlineOrderConfirmPanel(), "online");
        cardPanel.add(buildOfflineOrderPanel(), "offline");

        add(cardPanel, BorderLayout.CENTER);

        cardLayout.show(cardPanel, "online");

        btnOnline.addActionListener(e -> cardLayout.show(cardPanel, "online"));
        btnTaiQuay.addActionListener(e -> cardLayout.show(cardPanel, "offline"));
    }

    private JPanel buildProductSelectionPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(MAIN_BG);
        panel.setPreferredSize(new Dimension(380, 0));

        JPanel pnlSearchTop = new JPanel(new BorderLayout(5, 0));
        pnlSearchTop.setBackground(MAIN_BG);
        pnlSearchTop.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY), "🔍 Tìm Kiếm Sản Phẩm"));

        txtTimKiem = new JTextField();
        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtTimKiem.setPreferredSize(new Dimension(200, 35));
        txtTimKiem.setToolTipText("Nhập mã SP (VD: SP01) hoặc Tên SP");

        JButton btnTimKiem = new JButton("Tìm");
        btnTimKiem.setBackground(BRAND_GOLD);
        btnTimKiem.setForeground(Color.BLACK); 
        btnTimKiem.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnTimKiem.setCursor(new Cursor(Cursor.HAND_CURSOR));

        pnlSearchTop.add(txtTimKiem, BorderLayout.CENTER);
        pnlSearchTop.add(btnTimKiem, BorderLayout.EAST);
        
        pnlSearchResults = new JPanel();
        pnlSearchResults.setLayout(new BoxLayout(pnlSearchResults, BoxLayout.Y_AXIS));
        pnlSearchResults.setBackground(ROW_WHITE);

        JScrollPane scrollPane = new JScrollPane(pnlSearchResults);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        panel.add(pnlSearchTop, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        btnTimKiem.addActionListener(e -> timKiemSanPham());
        txtTimKiem.addActionListener(e -> timKiemSanPham()); 

        return panel;
    }

    private JPanel buildOfflineOrderPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout(20, 0));
        centerPanel.setBackground(MAIN_BG);

        centerPanel.add(buildProductSelectionPanel(), BorderLayout.WEST);
        centerPanel.add(buildCartAndCheckoutPanel(), BorderLayout.CENTER);

        return centerPanel;
    }

    private JPanel buildOnlineOrderConfirmPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(MAIN_BG);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setBackground(MAIN_BG);

        JButton btnLamMoi = new JButton("Làm mới");
        btnLamMoi.setBackground(BRAND_GOLD);
        btnLamMoi.setForeground(Color.BLACK);

        JButton btnXacNhan = new JButton("XÁC NHẬN ĐƠN ĐANG CHỌN");
        btnXacNhan.setBackground(new Color(40, 167, 69));
        btnXacNhan.setForeground(Color.BLACK);
        btnXacNhan.setFont(new Font("Segoe UI", Font.BOLD, 13));

        top.add(btnLamMoi);
        top.add(btnXacNhan);

        panel.add(top, BorderLayout.NORTH);

        String[] colsDH = {"Mã đơn", "Mã KH", "Ngày đặt", "Thanh toán", "Tổng tiền", "Trạng thái", "Ghi chú"};

        onlineOrderModel = new DefaultTableModel(colsDH, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        onlineOrderTable = new JTable(onlineOrderModel);
        onlineOrderTable.setRowHeight(30);
        onlineOrderTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        String[] colsCT = {"Mã SP", "Tên sản phẩm", "Số lượng", "Đơn giá", "Thành tiền"};

        onlineOrderDetailModel = new DefaultTableModel(colsCT, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        onlineOrderDetailTable = new JTable(onlineOrderDetailModel);
        onlineOrderDetailTable.setRowHeight(30);
        onlineOrderDetailTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(300);

        JPanel pnlDonHang = new JPanel(new BorderLayout());
        pnlDonHang.setBackground(MAIN_BG);
        pnlDonHang.setBorder(BorderFactory.createTitledBorder("Đơn online trong ngày"));
        pnlDonHang.add(new JScrollPane(onlineOrderTable), BorderLayout.CENTER);

        JPanel pnlChiTiet = new JPanel(new BorderLayout());
        pnlChiTiet.setBackground(MAIN_BG);
        pnlChiTiet.setBorder(BorderFactory.createTitledBorder("Chi tiết đơn hàng đang chọn"));
        pnlChiTiet.add(new JScrollPane(onlineOrderDetailTable), BorderLayout.CENTER);

        splitPane.setTopComponent(pnlDonHang);
        splitPane.setBottomComponent(pnlChiTiet);

        panel.add(splitPane, BorderLayout.CENTER);

        onlineOrderTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = onlineOrderTable.getSelectedRow();
                if (row >= 0) {
                    String maDH = onlineOrderTable.getValueAt(row, 0).toString();
                    loadChiTietDonOnline(maDH);
                }
            }
        });

        btnLamMoi.addActionListener(e -> loadDonOnlineChoXacNhan());
        btnXacNhan.addActionListener(e -> xacNhanDonOnline());

        loadDonOnlineChoXacNhan();

        return panel;
    }

    private void loadDonOnlineChoXacNhan() {
        onlineOrderModel.setRowCount(0);
        onlineOrderDetailModel.setRowCount(0);

        String sql = "SELECT MaDH, MaKH, NgayDat, HinhThucThanhToan, TongTien, TrangThai, GhiChu " +
             "FROM DONHANG " +
             "WHERE LoaiDon = 'ONLINE' " +
             "AND TRUNC(NgayDat) = TRUNC(SYSDATE) " +
             "ORDER BY NgayDat DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

            while (rs.next()) {
                onlineOrderModel.addRow(new Object[] {
                    rs.getString("MaDH"), rs.getString("MaKH"),
                    rs.getTimestamp("NgayDat") != null ? sdf.format(rs.getTimestamp("NgayDat")) : "",
                    rs.getString("HinhThucThanhToan"), currencyVN.format(rs.getDouble("TongTien")),
                    rs.getString("TrangThai"), rs.getString("GhiChu")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải đơn online: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadChiTietDonOnline(String maDH) {
        onlineOrderDetailModel.setRowCount(0);

        String sql = "SELECT ct.MaSP, sp.TenSP, ct.SoLuong, ct.DonGia, ct.SoLuong * ct.DonGia AS ThanhTien " +
                     "FROM CHITIET_DONHANG ct " +
                     "JOIN SANPHAM sp ON ct.MaSP = sp.MaSP " +
                     "WHERE ct.MaDH = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maDH);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    onlineOrderDetailModel.addRow(new Object[] {
                        rs.getString("MaSP"), rs.getString("TenSP"), rs.getInt("SoLuong"),
                        currencyVN.format(rs.getDouble("DonGia")), currencyVN.format(rs.getDouble("ThanhTien"))
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải chi tiết đơn online: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xacNhanDonOnline() {
        int row = onlineOrderTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một đơn hàng online cần xác nhận!");
            return;
        }

        String maDH = onlineOrderTable.getValueAt(row, 0).toString();

        if (JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xác nhận đơn hàng [" + maDH + "] không?", 
            "Xác nhận đơn online", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        String sql = "UPDATE DONHANG " +
             "SET TrangThai = 'Đã xác nhận', " +
             "    GhiChu = 'Đơn hàng đã được xác nhận' " +
             "WHERE MaDH = ? " +
             "AND LoaiDon = 'ONLINE' " +
             "AND TRIM(TrangThai) IN ('Chờ xác nhận', 'Chờ xử lý')";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maDH);
            if (ps.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "Xác nhận đơn hàng thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Không thể xác nhận đơn hàng.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
            loadDonOnlineChoXacNhan();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void timKiemSanPham() {
        String key = txtTimKiem.getText().trim();
        if(key.isEmpty()) { JOptionPane.showMessageDialog(this, "Vui lòng nhập mã hoặc tên SP!"); return; }

        pnlSearchResults.removeAll();
        try {
            SanPhamDAO dao = new SanPhamDAO();
            if(key.contains(",")) {
                String[] dsMa = key.split(",");
                boolean foundAny = false;
                for(String ma : dsMa) {
                    SanPham sp = dao.timKiemSanPham(ma.trim());
                    if(sp != null) {
                        pnlSearchResults.add(createProductCard(sp));
                        foundAny = true;
                    }
                }
                if(!foundAny) showNoResult();
            } else {
                SanPham sp = dao.timKiemSanPham(key);
                if (sp != null) {
                    pnlSearchResults.add(createProductCard(sp));
                } else {
                    showNoResult();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống khi tìm sản phẩm: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
        
        pnlSearchResults.revalidate();
        pnlSearchResults.repaint();
    }

    private void showNoResult() {
        JLabel lblNoResult = new JLabel("Không tìm thấy sản phẩm nào!");
        lblNoResult.setForeground(Color.RED);
        lblNoResult.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblNoResult.setBorder(new EmptyBorder(20, 0, 0, 0));
        pnlSearchResults.add(lblNoResult);
    }

    private JPanel createProductCard(SanPham sp) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(ROW_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                new EmptyBorder(10, 10, 10, 10)
        ));
        card.setMaximumSize(new Dimension(400, 150));

        JLabel lblImg = new JLabel();
        lblImg.setIcon(loadAndResizeImage(sp.getHinhAnh(), 90, 90));
        lblImg.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        card.add(lblImg, BorderLayout.WEST);

        JPanel pnlInfo = new JPanel(new GridLayout(4, 1));
        pnlInfo.setBackground(ROW_WHITE);
        
        JLabel lblTen = new JLabel(sp.getTenSP() + " (" + sp.getMaSP() + ")");
        lblTen.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel lblGia = new JLabel("Giá: " + currencyVN.format(sp.getGiaBan()));
        lblGia.setForeground(Color.RED);
        JLabel lblChiTiet = new JLabel("Size: " + sp.getKichCo() + " | Màu: " + sp.getMauSac());
        lblChiTiet.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblChiTiet.setForeground(Color.DARK_GRAY);
        JLabel lblTonKho = new JLabel("Tồn kho: " + sp.getSoLuongTon());
        lblTonKho.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        pnlInfo.add(lblTen); pnlInfo.add(lblGia); pnlInfo.add(lblChiTiet); pnlInfo.add(lblTonKho);
        card.add(pnlInfo, BorderLayout.CENTER);

        JPanel pnlAction = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlAction.setBackground(ROW_WHITE);
        pnlAction.add(new JLabel("SL:"));
        
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(1, 1, sp.getSoLuongTon() > 0 ? sp.getSoLuongTon() : 1, 1);
        JSpinner spnSoLuong = new JSpinner(spinnerModel);
        spnSoLuong.setPreferredSize(new Dimension(60, 30));

        JButton btnAdd = new JButton("Thêm");
        btnAdd.setBackground(new Color(40, 167, 69));
        btnAdd.setForeground(Color.BLACK);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnAdd.addActionListener(e -> {
            int soLuongMua = (int) spnSoLuong.getValue();
            if (soLuongMua > sp.getSoLuongTon()) {
                JOptionPane.showMessageDialog(this, "Không đủ hàng trong kho!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String tenSpCoChiTiet = sp.getTenSP() + " (Size: " + sp.getKichCo() + " - Màu: " + sp.getMauSac() + ")";
            boolean daTonTai = false;
            for (int i = 0; i < cartTableModel.getRowCount(); i++) {
                if (cartTableModel.getValueAt(i, 0).toString().equals(sp.getMaSP())) {
                    int slCu = (Integer) cartTableModel.getValueAt(i, 3);
                    int slMoi = slCu + soLuongMua;
                    if (slMoi > sp.getSoLuongTon() + slCu) {
                        JOptionPane.showMessageDialog(this, "Tổng số lượng vượt quá tồn kho hệ thống!");
                        return;
                    }
                    cartTableModel.setValueAt(slMoi, i, 3);
                    cartTableModel.setValueAt(sp.getGiaBan() * slMoi, i, 4);
                    daTonTai = true; break;
                }
            }

            if (!daTonTai) {
                cartTableModel.addRow(new Object[]{ sp.getMaSP(), tenSpCoChiTiet, sp.getGiaBan(), soLuongMua, sp.getGiaBan() * soLuongMua });
            }
            capNhatTongTien();

            int tonKhoMoi = sp.getSoLuongTon() - soLuongMua;
            sp.setSoLuongTon(tonKhoMoi);
            lblTonKho.setText("Tồn kho: " + tonKhoMoi);
            spinnerModel.setMaximum(tonKhoMoi > 0 ? tonKhoMoi : 1);
            if(tonKhoMoi == 0) spinnerModel.setValue(0);
        });

        String trangThai = sp.getTrangThai() != null ? sp.getTrangThai().trim() : "";
        if (trangThai.equalsIgnoreCase("Hết bán") || trangThai.equalsIgnoreCase("Ngừng bán") || trangThai.equalsIgnoreCase("AN")) {
            btnAdd.setEnabled(false); btnAdd.setText("Ngừng bán"); btnAdd.setBackground(Color.GRAY); spnSoLuong.setEnabled(false); 
            lblTen.setText(lblTen.getText() + " [NGỪNG BÁN]"); lblTen.setForeground(Color.RED);
        } else if (sp.getSoLuongTon() <= 0) {
            btnAdd.setEnabled(false); btnAdd.setText("Hết hàng"); btnAdd.setBackground(Color.GRAY); spnSoLuong.setEnabled(false);
        }

        pnlAction.add(spnSoLuong); pnlAction.add(btnAdd);
        card.add(pnlAction, BorderLayout.SOUTH);

        return card;
    }

    private ImageIcon loadAndResizeImage(String imgName, int w, int h) {
        try {
            ImageIcon icon = new ImageIcon("src/assets/product_images/" + imgName);
            if(icon.getImageLoadStatus() == MediaTracker.ERRORED) {
                 return new ImageIcon(new ImageIcon("src/assets/product_images/no_image.png").getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
            }
            return new ImageIcon(icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (Exception e) { return null; }
    }

    private JPanel buildCartAndCheckoutPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(MAIN_BG);

        String[] columns = {"Mã SP", "Tên SP", "Đơn Giá", "Số Lượng", "Thành Tiền"};
        cartTableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        cartTable = new JTable(cartTableModel);
        cartTable.setRowHeight(30);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(250);

        DefaultTableCellRenderer currencyRenderer = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                if (value instanceof Double) value = currencyVN.format(value);
                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            }
        };
        cartTable.getColumnModel().getColumn(2).setCellRenderer(currencyRenderer);
        cartTable.getColumnModel().getColumn(4).setCellRenderer(currencyRenderer);

        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel pnlBottom = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlBottom.setBackground(MAIN_BG);
        
        // TĂNG LÊN 5 DÒNG ĐỂ CHỨA THÊM PHƯƠNG THỨC THANH TOÁN
        JPanel actionPanel = new JPanel(new GridLayout(5, 1, 0, 10));
        actionPanel.setBackground(MAIN_BG);

        // 1. NHÂN VIÊN
        JPanel nvPanel = new JPanel(new BorderLayout(5, 0));
        txtMaNV = new JTextField();
        nvPanel.add(new JLabel("Mã NV: "), BorderLayout.WEST);
        nvPanel.add(txtMaNV, BorderLayout.CENTER);

        // 2. KHÁCH HÀNG
        JPanel memberPanel = new JPanel(new BorderLayout(5, 0));
        txtSdtKhachHang = new JTextField();
        JButton btnTichDiem = new JButton("Tìm KH");
        btnTichDiem.setBackground(BRAND_GOLD);
        memberPanel.add(new JLabel("SĐT KH: "), BorderLayout.WEST);
        memberPanel.add(txtSdtKhachHang, BorderLayout.CENTER);
        memberPanel.add(btnTichDiem, BorderLayout.EAST);
        btnTichDiem.addActionListener(e -> xuLyTimKhachHang());

        // 3. KHUYẾN MÃI
        JPanel promoPanel = new JPanel(new BorderLayout(5, 0));
        txtKhuyenMai = new JTextField();
        JButton btnKhuyenMai = new JButton("Áp Dụng KM");
        btnKhuyenMai.setBackground(BRAND_GOLD);
        promoPanel.add(new JLabel("Mã KM: "), BorderLayout.WEST);
        promoPanel.add(txtKhuyenMai, BorderLayout.CENTER);
        promoPanel.add(btnKhuyenMai, BorderLayout.EAST);
        btnKhuyenMai.addActionListener(e -> apDungKhuyenMai());

        // 4. ĐIỂM TÍCH LŨY
        JPanel diemPanel = new JPanel(new BorderLayout(5, 0));
        txtDiemSuDung = new JTextField();
        JButton btnDungDiem = new JButton("Dùng Điểm");
        btnDungDiem.setBackground(BRAND_GOLD);
        diemPanel.add(new JLabel("Dùng điểm:"), BorderLayout.WEST);
        diemPanel.add(txtDiemSuDung, BorderLayout.CENTER);
        diemPanel.add(btnDungDiem, BorderLayout.EAST);
        btnDungDiem.addActionListener(e -> apDungDiemTichLuy());

        // 5. THÊM MỚI: PHƯƠNG THỨC THANH TOÁN
        JPanel paymentPanel = new JPanel(new BorderLayout(5, 0));
        cmbPhuongThuc = new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản", "Quẹt thẻ POS"});
        paymentPanel.add(new JLabel("Thanh toán: "), BorderLayout.WEST);
        paymentPanel.add(cmbPhuongThuc, BorderLayout.CENTER);

        actionPanel.add(nvPanel);
        actionPanel.add(memberPanel);
        actionPanel.add(promoPanel);
        actionPanel.add(diemPanel);
        actionPanel.add(paymentPanel); // Đưa vào form

        JPanel totalPanel = new JPanel(new GridLayout(5, 1, 0, 5));
        totalPanel.setBackground(ROW_WHITE);
        totalPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        lblTongTien = new JLabel("Tổng tiền: 0đ", SwingConstants.RIGHT);
        lblGiamGia = new JLabel("Giảm giá: -0đ", SwingConstants.RIGHT);
        lblDiemThuong = new JLabel("Điểm cộng sau HĐ: +0", SwingConstants.RIGHT);
        lblDiemThuong.setForeground(new Color(40, 167, 69)); 
        
        lblThanhTien = new JLabel("THANH TOÁN: 0đ", SwingConstants.RIGHT);
        lblThanhTien.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblThanhTien.setForeground(Color.RED);

        JButton btnCheckout = new JButton("THANH TOÁN & IN PDF");
        btnCheckout.setBackground(SIDEBAR_BG);
        btnCheckout.setForeground(Color.BLACK); 
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCheckout.addActionListener(e -> xuLyThanhToan());

        totalPanel.add(lblTongTien);
        totalPanel.add(lblGiamGia);
        totalPanel.add(lblDiemThuong);
        totalPanel.add(lblThanhTien);
        totalPanel.add(btnCheckout);

        pnlBottom.add(actionPanel);
        pnlBottom.add(totalPanel);
        panel.add(pnlBottom, BorderLayout.SOUTH);

        return panel;
    }

    private void xuLyTimKhachHang() {
        try {
            String sdt = txtSdtKhachHang.getText().replaceAll("\\s+", ""); 
            if (sdt.isEmpty()) {
                currentMaKH = null; currentDiemTichLuy = 0; diemSuDungHopLe = 0; capNhatTongTien(); return;
            }

            KhachHangDAO khDAO = new KhachHangDAO();
            List<KhachHang> dsKhachHang = khDAO.getAllKhachHang();
            KhachHang kh = null;
            
            for (KhachHang k : dsKhachHang) {
                if (k.getSdt() != null && k.getSdt().replaceAll("\\s+", "").equals(sdt)) { kh = k; break; }
            }
            
            if (kh != null) {
                currentMaKH = kh.getMaKH(); currentDiemTichLuy = kh.getDiemTichLuy();
                JOptionPane.showMessageDialog(this, "Đã tìm thấy khách quen: " + kh.getTenKH() + "\nĐiểm hiện có: " + currentDiemTichLuy + " điểm");
            } else {
                JTextField txtTenKH = new JTextField();
                Object[] msg = { "SĐT:", new JTextField(sdt){{setEditable(false);}}, "Tên KH:", txtTenKH };
                
                if (JOptionPane.showConfirmDialog(this, msg, "Đăng Ký KH", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    KhachHang newKH = new KhachHang(null, txtTenKH.getText().trim(), sdt, 0, "", "");
                    khDAO.themKhachHang(newKH);
                    for (KhachHang k : khDAO.getAllKhachHang()) {
                        if (k.getSdt() != null && k.getSdt().replaceAll("\\s+", "").equals(sdt)) {
                            currentMaKH = k.getMaKH(); currentDiemTichLuy = k.getDiemTichLuy(); diemSuDungHopLe = 0; break;
                        }
                    }
                } else {
                    txtSdtKhachHang.setText(""); currentMaKH = null; currentDiemTichLuy = 0;
                }
            }
            capNhatTongTien();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void apDungKhuyenMai() {
        String maKM = txtKhuyenMai.getText().trim();
        if(maKM.isEmpty()) { khuyenMaiDangApDung = null; tienGiamGiaKM = 0; capNhatTongTien(); return; }

        double tongTienHienTai = 0;
        for (int i = 0; i < cartTableModel.getRowCount(); i++) tongTienHienTai += (Double) cartTableModel.getValueAt(i, 2) * (Integer) cartTableModel.getValueAt(i, 3);
        if (tongTienHienTai == 0) { JOptionPane.showMessageDialog(this, "Giỏ hàng trống!"); return; }

        try {
            KhuyenMaiDAO dao = new KhuyenMaiDAO();
            Object[] ketQua = dao.apDungKhuyenMaiPROC(maKM, tongTienHienTai);
            if ("SUCCESS".equals(ketQua[0])) {
                khuyenMaiDangApDung = new KhuyenMai(); khuyenMaiDangApDung.setMaKM(maKM);
                tienGiamGiaKM = (Double) ketQua[1]; 
                JOptionPane.showMessageDialog(this, "Áp dụng thành công! Được giảm: " + currencyVN.format(tienGiamGiaKM));
            } else {
                khuyenMaiDangApDung = null; tienGiamGiaKM = 0; txtKhuyenMai.setText("");
                JOptionPane.showMessageDialog(this, ketQua[0], "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
            capNhatTongTien();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void capNhatTongTien() {
        tongTien = 0; 
        for (int i = 0; i < cartTableModel.getRowCount(); i++) tongTien += (Double) cartTableModel.getValueAt(i, 2) * (Integer) cartTableModel.getValueAt(i, 3);

        if (khuyenMaiDangApDung != null && tongTien > 0) {
            try {
                Object[] ketQua = new KhuyenMaiDAO().apDungKhuyenMaiPROC(khuyenMaiDangApDung.getMaKM(), tongTien);
                if ("SUCCESS".equals(ketQua[0])) tienGiamGiaKM = (Double) ketQua[1];
                else { khuyenMaiDangApDung = null; tienGiamGiaKM = 0; txtKhuyenMai.setText(""); }
            } catch (Exception e) { e.printStackTrace(); }
        } else tienGiamGiaKM = 0;
        
        tienGiamTuDiem = diemSuDungHopLe * 10;
        double tongGiamGiaCacLoai = tienGiamGiaKM + tienGiamTuDiem;
        double thanhToan = Math.max(0, tongTien - tongGiamGiaCacLoai);
        diemThuong = (currentMaKH != null) ? (int) (thanhToan / 1000) : 0;

        lblTongTien.setText("Tổng tiền: " + currencyVN.format(tongTien));
        lblGiamGia.setText("Giảm giá: -" + currencyVN.format(tongGiamGiaCacLoai));
        lblThanhTien.setText("THANH TOÁN: " + currencyVN.format(thanhToan));
        lblDiemThuong.setText("Điểm cộng sau HĐ: +" + diemThuong);
    }

    private void apDungDiemTichLuy() {
        if (currentMaKH == null) { JOptionPane.showMessageDialog(this, "Vui lòng tìm Khách hàng trước!"); return; }
        String inputDiem = txtDiemSuDung.getText().trim();
        if (inputDiem.isEmpty()) { diemSuDungHopLe = 0; capNhatTongTien(); return; }

        try {
            int diemNhap = Integer.parseInt(inputDiem);
            if (diemNhap > currentDiemTichLuy) { JOptionPane.showMessageDialog(this, "Không đủ điểm!"); return; }
            if (diemNhap % 10 != 0) { JOptionPane.showMessageDialog(this, "Điểm phải là bội số của 10!"); return; }
            diemSuDungHopLe = diemNhap; capNhatTongTien();
        } catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Lỗi nhập số!"); }
    }

    private void xuLyThanhToan() {
        if (cartTableModel.getRowCount() == 0) { JOptionPane.showMessageDialog(this, "Giỏ hàng trống!"); return; }

        String inputMaNV = txtMaNV.getText().trim();
        if (inputMaNV.isEmpty()) { JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã Nhân Viên!"); return; }

        double tongGiam = tienGiamGiaKM + tienGiamTuDiem;
        double thanhToanCuoi = Math.max(0, tongTien - tongGiam);

        DonHang dh = new DonHang();
        dh.setMaDH("DH" + System.currentTimeMillis());
        dh.setMaKH(currentMaKH);
        dh.setMaNV(inputMaNV); 
        dh.setMaGiamGia(khuyenMaiDangApDung != null ? khuyenMaiDangApDung.getMaKM() : null);
        dh.setTongTien(thanhToanCuoi);
        
        // Lấy phương thức thanh toán từ ComboBox
        dh.setHinhThucThanhToan(cmbPhuongThuc.getSelectedItem().toString());
        
        dh.setDiemThuong(diemThuong);
        dh.setDiemSuDung(diemSuDungHopLe);
        dh.setGhiChu("Bán tại quầy");

        List<ChiTietDonHang> dsCTDH = new ArrayList<>();
        for (int i = 0; i < cartTableModel.getRowCount(); i++) {
            dsCTDH.add(new ChiTietDonHang(dh.getMaDH(), cartTableModel.getValueAt(i, 0).toString(), 
                       (Integer) cartTableModel.getValueAt(i, 3), (Double) cartTableModel.getValueAt(i, 2)));
        }

        JEditorPane previewPane = new JEditorPane("text/html", taoChuoiHTMLHoaDon(dh));
        previewPane.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(previewPane);
        scrollPane.setPreferredSize(new Dimension(550, 600));
        
        if (JOptionPane.showConfirmDialog(this, scrollPane, "XÁC NHẬN HÓA ĐƠN", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.YES_OPTION) {
            try {
                if(new DonHangDAO().taoDonHangTaiQuay(dh, dsCTDH)) {
                    // Truyền object dh vào thẳng hàm vẽ PDF
                    xuatFilePDF(dh);
                    
                    cartTableModel.setRowCount(0); 
                    pnlSearchResults.removeAll(); pnlSearchResults.revalidate(); pnlSearchResults.repaint();
                    khuyenMaiDangApDung = null; currentMaKH = null;
                    currentDiemTichLuy = 0; diemSuDungHopLe = 0; diemThuong = 0;
                    
                    txtKhuyenMai.setText(""); txtSdtKhachHang.setText(""); txtTimKiem.setText(""); txtDiemSuDung.setText("");
                    capNhatTongTien();
                    
                    JOptionPane.showMessageDialog(this, "Lưu dữ liệu và Xuất Hóa đơn thành công!");
                } else {
                    JOptionPane.showMessageDialog(this, "Lỗi kết nối CSDL!");
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    private String taoChuoiHTMLHoaDon(DonHang dh) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='font-family: Arial, sans-serif; padding: 10px; color: #333;'>");
        sb.append("<h2 style='text-align: center; color: #000; margin-bottom: 5px;'>BEAUTY SHOP</h2>");
        sb.append("<h4 style='text-align: center; color: #555; margin-top: 0;'>HÓA ĐƠN BÁN HÀNG</h4>");
        sb.append("<hr style='border: 1px dashed #ccc;'/>");
        sb.append("<p style='font-size: 13px;'><b>Mã đơn:</b> ").append(dh.getMaDH()).append("<br>");
        sb.append("<b>Mã thu ngân:</b> ").append(dh.getMaNV()).append("<br>");
        sb.append("<b>Ngày:</b> ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date())).append("<br>");
        sb.append("<b>Khách:</b> ").append(dh.getMaKH() != null ? dh.getMaKH() : "Khách vãng lai").append("<br>");
        
        // Thêm hình thức thanh toán vào bản xem trước
        sb.append("<b>Thanh toán:</b> ").append(dh.getHinhThucThanhToan()).append("</p>");
        
        sb.append("<table width='100%' style='border-collapse: collapse; margin-top: 10px; font-size: 13px;'>");
        sb.append("<tr style='background-color: #f9f9f9; border-bottom: 2px solid #ddd;'>");
        sb.append("<th align='left' style='padding: 6px;'>Sản phẩm</th>");
        sb.append("<th align='center'>SL</th>");
        sb.append("<th align='right'>Thành tiền</th></tr>");

        for (int i = 0; i < cartTableModel.getRowCount(); i++) {
            sb.append("<tr>");
            sb.append("<td style='padding: 6px; border-bottom: 1px solid #eee;'>").append(cartTableModel.getValueAt(i, 1)).append("</td>");
            sb.append("<td align='center' style='border-bottom: 1px solid #eee;'>").append(cartTableModel.getValueAt(i, 3)).append("</td>");
            sb.append("<td align='right' style='border-bottom: 1px solid #eee;'>").append(currencyVN.format(cartTableModel.getValueAt(i, 4))).append("</td>");
            sb.append("</tr>");
        }
        sb.append("</table>");
        sb.append("<br><p style='text-align: right; font-size: 14px;'>Tổng tiền hàng: <b>").append(currencyVN.format(tongTien)).append("</b><br>");
        
        double tongGiam = tienGiamGiaKM + tienGiamTuDiem;
        sb.append("Tổng Giảm: <b style='color: #e74c3c;'>-").append(currencyVN.format(tongGiam)).append("</b><br></p>");
        
        sb.append("<h3 style='text-align: right; color: #2ecc71; margin-top: 0;'>THANH TOÁN: ").append(currencyVN.format(dh.getTongTien())).append("</h3>");
        
        if(dh.getMaKH() != null) {
            sb.append("<p style='text-align: right; font-size: 11px; color: #888;'><i>");
            sb.append("Đã dùng: -").append(dh.getDiemSuDung()).append(" điểm | Điểm tích lũy thêm: +").append(dh.getDiemThuong()).append(" điểm");
            sb.append("</i></p>");
        }
        
        sb.append("<hr style='border: 1px dashed #ccc;'/>");
        sb.append("<p style='text-align: center; font-style: italic; font-size: 12px;'>Cảm ơn quý khách và hẹn gặp lại!</p>");
        sb.append("</body></html>");
        return sb.toString();
    }

    // =========================================================
    // HÀM XUẤT PDF CHUYÊN NGHIỆP DÙNG BẢNG (TABLE) VÀ FONT ARIAL
    // =========================================================
    private void xuatFilePDF(DonHang dh) {
        try {
            JFileChooser fc = new JFileChooser(); 
            fc.setSelectedFile(new File("HoaDon_" + dh.getMaDH() + ".pdf"));
            
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                Document doc = new Document(); 
                PdfWriter.getInstance(doc, new FileOutputStream(fc.getSelectedFile()));
                doc.open(); 
                
                // =======================================================
                // THÊM LOGO VÀO ĐỈNH HÓA ĐƠN
                // =======================================================
                try {
                    // Đường dẫn tới file logo của bạn (sửa lại cho đúng thư mục dự án)
                    String logoPath = "src/product_images/logo_beauty.png"; 
                    
                    // Gọi class Image của riêng iTextPDF để tránh lỗi đụng độ với java.awt
                    com.itextpdf.text.Image imgLogo = com.itextpdf.text.Image.getInstance(logoPath);
                    
                    // Ép kích thước logo thu nhỏ lại cho vừa vặn (khoảng 120x120 pixel)
                    imgLogo.scaleToFit(130, 130); 
                    
                    // Căn giữa tờ giấy
                    imgLogo.setAlignment(Element.ALIGN_CENTER); 
                    
                    // Dán logo vào tài liệu
                    doc.add(imgLogo); 
                } catch (Exception e) {
                    System.out.println("Không tìm thấy ảnh logo, bỏ qua bước dán logo.");
                }
                // =======================================================

                // 1. TẢI FONT ARIAL TỪ WINDOWS ĐỂ FIX LỖI TIẾNG VIỆT
                BaseFont bf = BaseFont.createFont("C:\\Windows\\Fonts\\arial.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                com.itextpdf.text.Font fontTitle = new com.itextpdf.text.Font(bf, 18, com.itextpdf.text.Font.BOLD);
                com.itextpdf.text.Font fontBold = new com.itextpdf.text.Font(bf, 12, com.itextpdf.text.Font.BOLD);
                com.itextpdf.text.Font fontNormal = new com.itextpdf.text.Font(bf, 12, com.itextpdf.text.Font.NORMAL);

                // 2. HEADER

                Paragraph subTitle = new Paragraph("HÓA ĐƠN BÁN HÀNG", fontNormal);
                subTitle.setAlignment(Element.ALIGN_CENTER);
                doc.add(subTitle);
                doc.add(new Paragraph(" ")); 
                doc.add(new Paragraph("------------------------------------------------------", fontNormal));

                // 3. THÔNG TIN ĐƠN
                doc.add(new Paragraph("Mã đơn: " + dh.getMaDH(), fontNormal));
                doc.add(new Paragraph("Nhân viên: " + dh.getMaNV(), fontNormal));
                doc.add(new Paragraph("Ngày: " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()), fontNormal));
                doc.add(new Paragraph("Khách hàng: " + (dh.getMaKH() != null ? dh.getMaKH() : "Khách vãng lai"), fontNormal));
                doc.add(new Paragraph("Thanh toán bằng: " + dh.getHinhThucThanhToan(), fontNormal)); // Thêm phương thức thanh toán
                doc.add(new Paragraph(" "));

                // 4. BẢNG CHI TIẾT (Chia làm 3 cột: Tên SP (rộng), SL (nhỏ), Thành tiền (vừa))
                PdfPTable table = new PdfPTable(3); 
                table.setWidthPercentage(100);
                table.setWidths(new float[]{5f, 1f, 3f});

                // Tiêu đề cột
                PdfPCell cell1 = new PdfPCell(new Paragraph("Sản phẩm", fontBold));
                PdfPCell cell2 = new PdfPCell(new Paragraph("SL", fontBold)); 
                cell2.setHorizontalAlignment(Element.ALIGN_CENTER);
                PdfPCell cell3 = new PdfPCell(new Paragraph("Thành tiền", fontBold)); 
                cell3.setHorizontalAlignment(Element.ALIGN_RIGHT);
                
                table.addCell(cell1); table.addCell(cell2); table.addCell(cell3);

                // Điền dữ liệu từ giỏ hàng vào PDF
                for (int i = 0; i < cartTableModel.getRowCount(); i++) {
                    table.addCell(new Paragraph(cartTableModel.getValueAt(i, 1).toString(), fontNormal));
                    
                    PdfPCell cellSl = new PdfPCell(new Paragraph(cartTableModel.getValueAt(i, 3).toString(), fontNormal));
                    cellSl.setHorizontalAlignment(Element.ALIGN_CENTER);
                    table.addCell(cellSl);

                    PdfPCell cellTien = new PdfPCell(new Paragraph(currencyVN.format(cartTableModel.getValueAt(i, 4)), fontNormal));
                    cellTien.setHorizontalAlignment(Element.ALIGN_RIGHT);
                    table.addCell(cellTien);
                }
                doc.add(table);
                doc.add(new Paragraph(" "));

                // 5. TỔNG KẾT
                Paragraph pTong = new Paragraph("Tổng tiền hàng: " + currencyVN.format(tongTien), fontNormal);
                pTong.setAlignment(Element.ALIGN_RIGHT);
                doc.add(pTong);

                double tongGiam = tienGiamGiaKM + tienGiamTuDiem;
                Paragraph pGiam = new Paragraph("Tổng giảm: -" + currencyVN.format(tongGiam), fontNormal);
                pGiam.setAlignment(Element.ALIGN_RIGHT);
                doc.add(pGiam);

                Paragraph pThanhToan = new Paragraph("THANH TOÁN: " + currencyVN.format(dh.getTongTien()), fontBold);
                pThanhToan.setAlignment(Element.ALIGN_RIGHT);
                doc.add(pThanhToan);

                doc.add(new Paragraph("------------------------------------------------------", fontNormal));
                Paragraph pThanks = new Paragraph("Cảm ơn quý khách và hẹn gặp lại!", fontNormal);
                pThanks.setAlignment(Element.ALIGN_CENTER);
                doc.add(pThanks);

                doc.close();
            }
        } catch (Exception e) { 
            e.printStackTrace(); 
            JOptionPane.showMessageDialog(this, "Lỗi khi xuất PDF: " + e.getMessage());
        }
    }
}