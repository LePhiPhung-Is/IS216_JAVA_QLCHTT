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

import com.itextpdf.text.Document;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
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

    // ===== TIÊU ĐỀ + 2 NÚT CHỌN FORM =====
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
    btnTaiQuay.setForeground(Color.WHITE);
    btnTaiQuay.setFont(new Font("Segoe UI", Font.BOLD, 13));

    buttonPanel.add(btnOnline);
    buttonPanel.add(btnTaiQuay);

    topPanel.add(title, BorderLayout.NORTH);
    topPanel.add(buttonPanel, BorderLayout.CENTER);

    add(topPanel, BorderLayout.NORTH);

    // ===== CARD LAYOUT CHỨA 2 FORM =====
    CardLayout cardLayout = new CardLayout();
    JPanel cardPanel = new JPanel(cardLayout);
    cardPanel.setBackground(MAIN_BG);

    cardPanel.add(buildOnlineOrderConfirmPanel(), "online");
    cardPanel.add(buildOfflineOrderPanel(), "offline");

    add(cardPanel, BorderLayout.CENTER);

    // Mặc định mở form xác nhận đơn online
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

    // ===== Thanh trên: mã nhân viên + nút =====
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

    // ===== Bảng đơn hàng online =====
    String[] colsDH = {
        "Mã đơn", "Mã KH", "Ngày đặt", "Thanh toán", "Tổng tiền", "Trạng thái", "Ghi chú"
    };

    onlineOrderModel = new DefaultTableModel(colsDH, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    onlineOrderTable = new JTable(onlineOrderModel);
    onlineOrderTable.setRowHeight(30);
    onlineOrderTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

    // ===== Bảng chi tiết đơn hàng =====
    String[] colsCT = {
        "Mã SP", "Tên sản phẩm", "Số lượng", "Đơn giá", "Thành tiền"
    };

    onlineOrderDetailModel = new DefaultTableModel(colsCT, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    onlineOrderDetailTable = new JTable(onlineOrderDetailModel);
    onlineOrderDetailTable.setRowHeight(30);
    onlineOrderDetailTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

    JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
    splitPane.setDividerLocation(300);

    JPanel pnlDonHang = new JPanel(new BorderLayout());
    pnlDonHang.setBackground(MAIN_BG);
    pnlDonHang.setBorder(BorderFactory.createTitledBorder("Đơn online chờ xác nhận"));
    pnlDonHang.add(new JScrollPane(onlineOrderTable), BorderLayout.CENTER);

    JPanel pnlChiTiet = new JPanel(new BorderLayout());
    pnlChiTiet.setBackground(MAIN_BG);
    pnlChiTiet.setBorder(BorderFactory.createTitledBorder("Chi tiết đơn hàng đang chọn"));
    pnlChiTiet.add(new JScrollPane(onlineOrderDetailTable), BorderLayout.CENTER);

    splitPane.setTopComponent(pnlDonHang);
    splitPane.setBottomComponent(pnlChiTiet);

    panel.add(splitPane, BorderLayout.CENTER);

    // ===== Sự kiện chọn đơn thì load chi tiết =====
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

    String sql =
        "SELECT MaDH, MaKH, NgayDat, HinhThucThanhToan, TongTien, TrangThai, GhiChu " +
        "FROM DONHANG " +
        "WHERE LoaiDon = 'ONLINE' " +
        "AND TRIM(TrangThai) IN ('Chờ xác nhận', 'Chờ xử lý') " +
        "ORDER BY NgayDat DESC";

    try (
        Connection conn = src.database.DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()
    ) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        while (rs.next()) {
            onlineOrderModel.addRow(new Object[] {
                rs.getString("MaDH"),
                rs.getString("MaKH"),
                rs.getTimestamp("NgayDat") != null
                    ? sdf.format(rs.getTimestamp("NgayDat"))
                    : "",
                rs.getString("HinhThucThanhToan"),
                currencyVN.format(rs.getDouble("TongTien")),
                rs.getString("TrangThai"),
                rs.getString("GhiChu")
            });
        }

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(
            this,
            "Lỗi tải đơn online: " + e.getMessage(),
            "Lỗi",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
    private void loadChiTietDonOnline(String maDH) {
    onlineOrderDetailModel.setRowCount(0);

    String sql =
        "SELECT ct.MaSP, sp.TenSP, ct.SoLuong, ct.DonGia, ct.SoLuong * ct.DonGia AS ThanhTien " +
        "FROM CHITIET_DONHANG ct " +
        "JOIN SANPHAM sp ON ct.MaSP = sp.MaSP " +
        "WHERE ct.MaDH = ?";

    try (
        Connection conn = src.database.DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)
    ) {
        ps.setString(1, maDH);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                onlineOrderDetailModel.addRow(new Object[] {
                    rs.getString("MaSP"),
                    rs.getString("TenSP"),
                    rs.getInt("SoLuong"),
                    currencyVN.format(rs.getDouble("DonGia")),
                    currencyVN.format(rs.getDouble("ThanhTien"))
                });
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(
            this,
            "Lỗi tải chi tiết đơn online: " + e.getMessage(),
            "Lỗi",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
    private void xacNhanDonOnline() {
    int row = onlineOrderTable.getSelectedRow();

    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn một đơn hàng online cần xác nhận!");
        return;
    }

    String maDH = onlineOrderTable.getValueAt(row, 0).toString();

    int confirm = JOptionPane.showConfirmDialog(
        this,
        "Bạn có chắc muốn xác nhận đơn hàng [" + maDH + "] không?\n" +
        "Sau khi xác nhận, khách hàng sẽ thấy trạng thái là 'Đã xác nhận'.",
        "Xác nhận đơn online",
        JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    String sql =
        "UPDATE DONHANG " +
        "SET TrangThai = 'Đã xác nhận' " +
        "WHERE MaDH = ? " +
        "AND LoaiDon = 'ONLINE' " +
        "AND TRIM(TrangThai) IN ('Chờ xác nhận', 'Chờ xử lý')";

    try (
        Connection conn = src.database.DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)
    ) {
        ps.setString(1, maDH);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            JOptionPane.showMessageDialog(
                this,
                "Xác nhận đơn hàng thành công!\nKhách hàng sẽ thấy trạng thái mới trong Lịch sử đơn hàng."
            );

            loadDonOnlineChoXacNhan();
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Không thể xác nhận đơn hàng.\nCó thể đơn đã bị hủy hoặc đã được xử lý trước đó.",
                "Thông báo",
                JOptionPane.WARNING_MESSAGE
            );

            loadDonOnlineChoXacNhan();
        }

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(
            this,
            "Lỗi xác nhận đơn online: " + e.getMessage(),
            "Lỗi",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

    private void timKiemSanPham() {
        String key = txtTimKiem.getText().trim();
        if(key.isEmpty()) { 
            JOptionPane.showMessageDialog(this, "Vui lòng nhập mã hoặc tên SP!"); 
            return; 
        }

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

        pnlInfo.add(lblTen);
        pnlInfo.add(lblGia);
        pnlInfo.add(lblChiTiet);
        pnlInfo.add(lblTonKho);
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

            // Khắc phục lỗi trùng lặp mã sản phẩm làm sập Transaction chi tiết hóa đơn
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
                    daTonTai = true;
                    break;
                }
            }

            if (!daTonTai) {
                cartTableModel.addRow(new Object[]{ 
                    sp.getMaSP(), tenSpCoChiTiet, sp.getGiaBan(), soLuongMua, sp.getGiaBan() * soLuongMua 
                });
            }
            
            capNhatTongTien();

            int tonKhoMoi = sp.getSoLuongTon() - soLuongMua;
            sp.setSoLuongTon(tonKhoMoi);
            lblTonKho.setText("Tồn kho: " + tonKhoMoi);
            spinnerModel.setMaximum(tonKhoMoi > 0 ? tonKhoMoi : 1);
            if(tonKhoMoi == 0) spinnerModel.setValue(0);
        });

        // ==============================================================
        // BẢO VỆ CHUỖI VÀ ÉP TRIM() ĐỂ LOẠI BỎ KHOẢNG TRẮNG CỦA ORACLE
        // ==============================================================
        String trangThai = sp.getTrangThai() != null ? sp.getTrangThai().trim() : "";
        
        boolean isNgungBan = trangThai.equalsIgnoreCase("Hết bán") || 
                             trangThai.equalsIgnoreCase("Ngừng bán") || 
                             trangThai.equalsIgnoreCase("AN");

        if (isNgungBan) {
            // 1. Nếu sản phẩm đã bị ngừng bán/hết bán
            btnAdd.setEnabled(false);
            btnAdd.setText("Ngừng bán");
            btnAdd.setBackground(Color.GRAY);
            spnSoLuong.setEnabled(false); // Khóa luôn ô chọn số lượng
            lblTen.setText(lblTen.getText() + " [NGỪNG BÁN]"); // Cảnh báo đỏ lên tên SP
            lblTen.setForeground(Color.RED);
            
        } else if (sp.getSoLuongTon() <= 0) {
            // 2. Nếu sản phẩm vẫn đang bán nhưng lỡ hết hàng trong kho
            btnAdd.setEnabled(false);
            btnAdd.setText("Hết hàng");
            btnAdd.setBackground(Color.GRAY);
            spnSoLuong.setEnabled(false);
        }
        // ==============================================================

        pnlAction.add(spnSoLuong);
        pnlAction.add(btnAdd);
        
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
        
        JPanel actionPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        actionPanel.setBackground(MAIN_BG);

        // 1. NHÂN VIÊN
        JPanel nvPanel = new JPanel(new BorderLayout(5, 0));
        txtMaNV = new JTextField();
        txtMaNV.setToolTipText("Nhập mã nhân viên bán hàng");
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
        txtDiemSuDung.setToolTipText("Nhập số điểm cần dùng (Bội số của 10)");
        JButton btnDungDiem = new JButton("Dùng Điểm");
        btnDungDiem.setBackground(BRAND_GOLD);
        diemPanel.add(new JLabel("Dùng điểm:"), BorderLayout.WEST);
        diemPanel.add(txtDiemSuDung, BorderLayout.CENTER);
        diemPanel.add(btnDungDiem, BorderLayout.EAST);
        btnDungDiem.addActionListener(e -> apDungDiemTichLuy());

        actionPanel.add(nvPanel);
        actionPanel.add(memberPanel);
        actionPanel.add(promoPanel);
        actionPanel.add(diemPanel);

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
        btnCheckout.setForeground(Color.WHITE); 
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

    // Khắc phục hoàn toàn lỗi Unhandled exception type Exception
   private void xuLyTimKhachHang() {
        try {
            // Loại bỏ TOÀN BỘ khoảng trắng (kể cả ở giữa) người dùng nhập vào
            String sdt = txtSdtKhachHang.getText().replaceAll("\\s+", ""); 
            
            if (sdt.isEmpty()) {
                currentMaKH = null;
                currentDiemTichLuy = 0;
                diemSuDungHopLe = 0;
                JOptionPane.showMessageDialog(this, "Khách hàng không tích điểm (Vãng lai).");
                capNhatTongTien();
                return;
            }

            KhachHangDAO khDAO = new KhachHangDAO();
            List<KhachHang> dsKhachHang = khDAO.getAllKhachHang();
            KhachHang kh = null;
            
            System.out.println("=== DANH SÁCH SĐT ĐANG CÓ TRONG DATABASE ===");
            for (KhachHang k : dsKhachHang) {
                if (k.getSdt() != null) {
                    // Loại bỏ TOÀN BỘ khoảng trắng (kể cả ở giữa) từ Database
                    String sdtDB = k.getSdt().replaceAll("\\s+", ""); 
                    System.out.println("DB có: [" + sdtDB + "] --- Bạn nhập: [" + sdt + "]");
                    
                    if (sdtDB.equals(sdt)) {
                        kh = k;
                        break; 
                    }
                }
            }
            System.out.println("============================================");
            
            if (kh != null) {
                currentMaKH = kh.getMaKH();
                currentDiemTichLuy = kh.getDiemTichLuy();
                JOptionPane.showMessageDialog(this, "Đã tìm thấy khách quen: " + kh.getTenKH() + "\nĐiểm hiện có: " + currentDiemTichLuy + " điểm");
            } else {
                JTextField txtTenKH = new JTextField();
                Object[] msg = { "SĐT:", new JTextField(sdt){{setEditable(false);}}, "Tên KH:", txtTenKH };
                
                if (JOptionPane.showConfirmDialog(this, msg, "Đăng Ký KH (Lần đầu)", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    
                    String tenKH = txtTenKH.getText().trim();
                    if (tenKH.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Tên khách hàng không được để trống!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    KhachHang newKH = new KhachHang(null, tenKH, sdt, 0, "", "");
                    
                    try {
                        if (khDAO.themKhachHang(newKH)) {
                            List<KhachHang> dsMoi = khDAO.getAllKhachHang();
                            for (KhachHang k : dsMoi) {
                                if (k.getSdt() != null && k.getSdt().replaceAll("\\s+", "").equals(sdt)) {
                                    currentMaKH = k.getMaKH(); 
                                    currentDiemTichLuy = k.getDiemTichLuy();
                                    diemSuDungHopLe = 0;
                                    JOptionPane.showMessageDialog(this, "Đăng ký thành công!\nMã số khách hàng cấp mới: " + currentMaKH);
                                    break;
                                }
                            }
                        }
                    } catch (Exception ex) {
                        String errorMsg = ex.getMessage();
                        if (errorMsg != null && (errorMsg.contains("20011") || errorMsg.contains("tồn tại"))) {
                            JOptionPane.showMessageDialog(this, "Lỗi: Số điện thoại này đã tồn tại trên hệ thống!", "Trùng lặp dữ liệu", JOptionPane.ERROR_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(this, "Lỗi hệ thống Oracle khi thêm: " + errorMsg, "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    txtSdtKhachHang.setText(""); currentMaKH = null; currentDiemTichLuy = 0;
                }
            }
            capNhatTongTien();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Hệ thống gặp sự cố: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    // Bảo vệ bằng khối try-catch tránh crash ngầm từ luồng CSDL Khuyến mãi
    // 1. VIẾT LẠI HÀM ÁP DỤNG KHUYẾN MÃI
    private void apDungKhuyenMai() {
        String maKM = txtKhuyenMai.getText().trim();
        if(maKM.isEmpty()) { 
            khuyenMaiDangApDung = null; 
            tienGiamGiaKM = 0;
            capNhatTongTien(); 
            return; 
        }

        // Tính tổng tiền giỏ hàng trước khi đẩy xuống DB kiểm tra
        double tongTienHienTai = 0;
        for (int i = 0; i < cartTableModel.getRowCount(); i++) {
            tongTienHienTai += (Double) cartTableModel.getValueAt(i, 2) * (Integer) cartTableModel.getValueAt(i, 3);
        }

        if (tongTienHienTai == 0) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng trống! Vui lòng chọn sản phẩm trước.", "Lưu ý", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            KhuyenMaiDAO dao = new KhuyenMaiDAO();
            // Đẩy xuống Oracle gọi Procedure xử lý
            Object[] ketQua = dao.apDungKhuyenMaiPROC(maKM, tongTienHienTai);
            String thongBao = (String) ketQua[0];
            double tienDuocGiam = (Double) ketQua[1];

            if ("SUCCESS".equals(thongBao)) {
                // Thành công: Tạo một object KhuyenMai ảo để lưu vết
                khuyenMaiDangApDung = new KhuyenMai();
                khuyenMaiDangApDung.setMaKM(maKM);
                tienGiamGiaKM = tienDuocGiam; 
                JOptionPane.showMessageDialog(this, "Áp dụng thành công! Được giảm: " + currencyVN.format(tienDuocGiam));
            } else {
                // Thất bại (hết hạn, không đủ điều kiện...)
                khuyenMaiDangApDung = null;
                tienGiamGiaKM = 0;
                txtKhuyenMai.setText("");
                JOptionPane.showMessageDialog(this, thongBao, "Từ chối áp dụng", JOptionPane.ERROR_MESSAGE);
            }
            capNhatTongTien(); // Cập nhật lại giao diện
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi kết nối CSDL khi tính Khuyến mãi: " + e.getMessage(), "Lỗi Hệ Thống", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 2. SỬA LẠI HÀM CẬP NHẬT TỔNG TIỀN
    private void capNhatTongTien() {
        tongTien = 0; 
        for (int i = 0; i < cartTableModel.getRowCount(); i++) {
            tongTien += (Double) cartTableModel.getValueAt(i, 2) * (Integer) cartTableModel.getValueAt(i, 3);
        }

        // Nếu giỏ hàng thay đổi (nhân viên tăng giảm số lượng SP), tự động gọi lại Procedure để cập nhật tiền giảm!
        if (khuyenMaiDangApDung != null && tongTien > 0) {
            try {
                KhuyenMaiDAO dao = new KhuyenMaiDAO();
                Object[] ketQua = dao.apDungKhuyenMaiPROC(khuyenMaiDangApDung.getMaKM(), tongTien);
                String thongBao = (String) ketQua[0];
                
                if ("SUCCESS".equals(thongBao)) {
                    tienGiamGiaKM = (Double) ketQua[1]; // Lấy mức giảm giá mới nhất
                } else {
                    // Xóa mã KM nếu tổng tiền bị tụt xuống dưới mức tối thiểu
                    khuyenMaiDangApDung = null;
                    tienGiamGiaKM = 0;
                    txtKhuyenMai.setText("");
                    JOptionPane.showMessageDialog(this, "Do giỏ hàng thay đổi nên mã KM bị gỡ: " + thongBao, "Gỡ mã Khuyến Mãi", JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            tienGiamGiaKM = 0;
        }
        
        tienGiamTuDiem = diemSuDungHopLe * 10;
        
        double tongGiamGiaCacLoai = tienGiamGiaKM + tienGiamTuDiem;
        double thanhToan = Math.max(0, tongTien - tongGiamGiaCacLoai);
        
        if (currentMaKH != null) {
            diemThuong = (int) (thanhToan / 1000);
        } else {
            diemThuong = 0; 
        }

        lblTongTien.setText("Tổng tiền: " + currencyVN.format(tongTien));
        lblGiamGia.setText("Giảm giá: -" + currencyVN.format(tongGiamGiaCacLoai));
        lblThanhTien.setText("THANH TOÁN: " + currencyVN.format(thanhToan));
        lblDiemThuong.setText("Điểm cộng sau HĐ: +" + diemThuong);
    }
    private void apDungDiemTichLuy() {
        if (currentMaKH == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng tìm Khách hàng trước khi sử dụng điểm!");
            return;
        }
        if (currentDiemTichLuy == 0) {
            JOptionPane.showMessageDialog(this, "Khách hàng hiện chưa có điểm tích lũy!");
            return;
        }
        
        String inputDiem = txtDiemSuDung.getText().trim();
        if (inputDiem.isEmpty()) {
            diemSuDungHopLe = 0; 
            capNhatTongTien(); 
            return; 
        }

        try {
            int diemNhap = Integer.parseInt(inputDiem);
            if (diemNhap < 0) throw new NumberFormatException();
            
            if (diemNhap > currentDiemTichLuy) {
                JOptionPane.showMessageDialog(this, "Khách hàng chỉ có " + currentDiemTichLuy + " điểm, không đủ số dư!");
                return;
            }
            if (diemNhap % 10 != 0) {
                JOptionPane.showMessageDialog(this, "Số điểm sử dụng phải là BỘI SỐ CỦA 10\nVí dụ: 10, 20, 30...");
                return;
            }
            
            diemSuDungHopLe = diemNhap;
            JOptionPane.showMessageDialog(this, "Áp dụng thành công " + diemNhap + " điểm.");
            capNhatTongTien();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số điểm hợp lệ!");
        }
    }

    
    private void xuLyThanhToan() {
        if (cartTableModel.getRowCount() == 0) { JOptionPane.showMessageDialog(this, "Giỏ hàng trống!"); return; }

        String inputMaNV = txtMaNV.getText().trim();
        if (inputMaNV.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã Nhân Viên trước khi thanh toán!");
            return;
        }

        double tongGiam = tienGiamGiaKM + tienGiamTuDiem;
        double thanhToanCuoi = Math.max(0, tongTien - tongGiam);

        DonHang dh = new DonHang();
        dh.setMaDH("DH" + System.currentTimeMillis());
        dh.setMaKH(currentMaKH);
        dh.setMaNV(inputMaNV); 
        dh.setMaGiamGia(khuyenMaiDangApDung != null ? khuyenMaiDangApDung.getMaKM() : null);
        dh.setTongTien(thanhToanCuoi);
        dh.setHinhThucThanhToan("Tiền mặt");
        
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
                    xuatFilePDF(taoChuoiHoadonText(dh), dh.getMaDH());
                    
                    cartTableModel.setRowCount(0); 
                    pnlSearchResults.removeAll(); pnlSearchResults.revalidate(); pnlSearchResults.repaint();
                    khuyenMaiDangApDung = null; currentMaKH = null;
                    currentDiemTichLuy = 0; diemSuDungHopLe = 0; diemThuong = 0;
                    
                    txtKhuyenMai.setText(""); txtSdtKhachHang.setText(""); txtTimKiem.setText(""); txtDiemSuDung.setText("");
                    capNhatTongTien();
                    
                    JOptionPane.showMessageDialog(this, "Lưu dữ liệu và Xuất Hóa đơn thành công!");
                } else {
                    JOptionPane.showMessageDialog(this, "Lỗi kết nối CSDL! Vui lòng kiểm tra xem Mã NV có thực sự tồn tại chưa.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi bất ngờ khi gọi tầng DAO xử lý hóa đơn: " + e.getMessage(), "Lỗi xử lý", JOptionPane.ERROR_MESSAGE);
            }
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
        sb.append("<b>Khách:</b> ").append(dh.getMaKH() != null ? dh.getMaKH() : "Khách vãng lai").append("</p>");
        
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

    private String taoChuoiHoadonText(DonHang dh) {
        StringBuilder sb = new StringBuilder();
        sb.append("============= BEAUTY SHOP =============\n");
        sb.append("Mã ĐH: ").append(dh.getMaDH()).append("\nNgày: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date())).append("\n");
        sb.append("Thu Ngân: ").append(dh.getMaNV()).append("\n");
        sb.append("Khách Hàng: ").append(dh.getMaKH() != null ? dh.getMaKH() : "Khách Vãng Lai").append("\n");
        sb.append("---------------------------------------\n");
        for (int i = 0; i < cartTableModel.getRowCount(); i++) {
            sb.append(cartTableModel.getValueAt(i, 1)).append("\n  SL: ").append(cartTableModel.getValueAt(i, 3))
              .append(" - ").append(currencyVN.format(cartTableModel.getValueAt(i, 4))).append("\n");
        }
        
        double tongGiam = tienGiamGiaKM + tienGiamTuDiem;
        sb.append("---------------------------------------\nTổng tiền: ").append(currencyVN.format(tongTien))
          .append("\nGiảm: -").append(currencyVN.format(tongGiam)).append("\nTHANH TOÁN: ").append(currencyVN.format(dh.getTongTien())).append("\n");
        
        if (dh.getMaKH() != null) {
             sb.append("\n(Dùng: -").append(dh.getDiemSuDung()).append(" diem | Cong: +").append(dh.getDiemThuong()).append(" diem)\n");
        }
        return sb.toString();
    }

    private void xuatFilePDF(String noidung, String maDH) {
        try {
            JFileChooser fc = new JFileChooser(); fc.setSelectedFile(new File("HoaDon_" + maDH + ".pdf"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                Document doc = new Document(); PdfWriter.getInstance(doc, new FileOutputStream(fc.getSelectedFile()));
                doc.open(); doc.add(new Paragraph(noidung, FontFactory.getFont(FontFactory.COURIER, 12))); doc.close();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}