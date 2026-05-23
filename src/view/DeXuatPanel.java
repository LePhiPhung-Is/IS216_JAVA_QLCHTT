package src.view;

import src.dao.SanPhamDAO;
import src.model.SanPham;
import src.database.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class DeXuatPanel extends JPanel {

    private final Color MAIN_BG = new Color(244, 247, 246);
    private final Color BRAND_GOLD = new Color(212, 175, 55);
    private final NumberFormat currencyVN = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    private JPanel gridPanel;
    private String currentMaKH;

    // Bộ lọc
    private JComboBox<String> cmbDanhMuc;
    private JComboBox<String> cmbSize;
    private JComboBox<String> cmbMauSac;
    private JTextField txtTimKiem;
    
    // Dữ liệu
    private List<SanPham> danhSachTatCaSP = new ArrayList<>();

    public DeXuatPanel(String maKH) {
        this.currentMaKH = maKH; 

        setLayout(new BorderLayout(0, 15));
        setBackground(MAIN_BG);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        // ========================================================
        // KHU VỰC TOP: TIÊU ĐỀ + THANH TÌM KIẾM & BỘ LỌC
        // ========================================================
        JPanel pnlTop = new JPanel(new BorderLayout(0, 10));
        pnlTop.setBackground(MAIN_BG);

        // 1. Tiêu đề
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(MAIN_BG);
        JLabel lblTitle = new JLabel("KHÁM PHÁ TẤT CẢ SẢN PHẨM", SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(new Color(5, 5, 5));
        pnlHeader.add(lblTitle, BorderLayout.WEST);

        // 2. Thanh bộ lọc
        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        pnlFilter.setBackground(MAIN_BG);

        txtTimKiem = new JTextField(15);
        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tên sản phẩm...");

        cmbDanhMuc = new JComboBox<>(new String[]{"Tất cả danh mục"});
        cmbSize = new JComboBox<>(new String[]{"Tất cả Size"});
        cmbMauSac = new JComboBox<>(new String[]{"Tất cả Màu"});

        styleComboBox(cmbDanhMuc);
        styleComboBox(cmbSize);
        styleComboBox(cmbMauSac);

        JButton btnLoc = new JButton("Lọc");
        btnLoc.setBackground(BRAND_GOLD);
        btnLoc.setForeground(Color.BLACK);
        btnLoc.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLoc.setFocusPainted(false);
        btnLoc.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLoc.addActionListener(e -> thucHienLocSanPham());

        JButton btnReset = new JButton("Làm mới");
        btnReset.setBackground(Color.WHITE);
        btnReset.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnReset.setFocusPainted(false);
        btnReset.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReset.addActionListener(e -> loadTatCaSanPham());

        pnlFilter.add(new JLabel("Tìm:")); pnlFilter.add(txtTimKiem);
        pnlFilter.add(cmbDanhMuc);
        pnlFilter.add(cmbSize);
        pnlFilter.add(cmbMauSac);
        pnlFilter.add(btnLoc);
        pnlFilter.add(btnReset);

        pnlTop.add(pnlHeader, BorderLayout.NORTH);
        pnlTop.add(pnlFilter, BorderLayout.CENTER);
        add(pnlTop, BorderLayout.NORTH);

        // ========================================================
        // LƯỚI SẢN PHẨM
        // ========================================================
        gridPanel = new JPanel(new GridLayout(0, 4, 15, 15)); 
        gridPanel.setBackground(MAIN_BG);
        
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); 
        scrollPane.getViewport().setBackground(MAIN_BG);
        
        add(scrollPane, BorderLayout.CENTER);

        // Load lần đầu tiên
        loadTatCaSanPham();
    }

    // ========================================================
    // LOGIC DỮ LIỆU & LỌC
    // ========================================================

    private void loadTatCaSanPham() {
        // Ghi chú: Đảm bảo SanPhamDAO của bạn có hàm getAllSanPham(). 
        // Nếu trước đó dùng getSanPhamDeXuat(), hãy đổi lại thành lấy tất cả.
        danhSachTatCaSP = new SanPhamDAO().getAllSanPham(); 

        // Khởi tạo lại ComboBox dựa trên dữ liệu thực tế
        capNhatDuLieuFilter(danhSachTatCaSP);

        // Đặt lại text tìm kiếm
        txtTimKiem.setText("");

        // Hiển thị toàn bộ lên lưới
        hienThiLenLuoi(danhSachTatCaSP);
    }

    private void capNhatDuLieuFilter(List<SanPham> list) {
        Set<String> sizes = new HashSet<>();
        Set<String> colors = new HashSet<>();
        Set<String> categories = new HashSet<>();

        for (SanPham sp : list) {
            if (sp.getKichCo() != null && !sp.getKichCo().isEmpty()) sizes.add(sp.getKichCo());
            if (sp.getMauSac() != null && !sp.getMauSac().isEmpty()) colors.add(sp.getMauSac());
            // Giả định model SanPham có getMaDM() hoặc getTenDM(), bạn điều chỉnh lại tên hàm cho khớp nhé!
            if (sp.getMaDM() != null && !sp.getMaDM().isEmpty()) categories.add(sp.getMaDM()); 
        }

        cmbSize.removeAllItems(); cmbSize.addItem("Tất cả Size");
        for (String s : sizes) cmbSize.addItem(s);

        cmbMauSac.removeAllItems(); cmbMauSac.addItem("Tất cả Màu");
        for (String c : colors) cmbMauSac.addItem(c);

        cmbDanhMuc.removeAllItems(); cmbDanhMuc.addItem("Tất cả danh mục");
        for (String dm : categories) cmbDanhMuc.addItem(dm);
    }

    private void thucHienLocSanPham() {
        String tuKhoa = txtTimKiem.getText().toLowerCase().trim();
        String sizeChon = cmbSize.getSelectedItem().toString();
        String mauChon = cmbMauSac.getSelectedItem().toString();
        String dmChon = cmbDanhMuc.getSelectedItem().toString();

        List<SanPham> danhSachDaLoc = new ArrayList<>();

        for (SanPham sp : danhSachTatCaSP) {
            boolean matchTen = tuKhoa.isEmpty() || sp.getTenSP().toLowerCase().contains(tuKhoa);
            boolean matchSize = sizeChon.equals("Tất cả Size") || sizeChon.equals(sp.getKichCo());
            boolean matchMau = mauChon.equals("Tất cả Màu") || mauChon.equals(sp.getMauSac());
            boolean matchDM = dmChon.equals("Tất cả danh mục") || dmChon.equals(sp.getMaDM());

            if (matchTen && matchSize && matchMau && matchDM) {
                danhSachDaLoc.add(sp);
            }
        }

        hienThiLenLuoi(danhSachDaLoc);
    }

    private void hienThiLenLuoi(List<SanPham> danhSach) {
        gridPanel.removeAll();
        
        if (danhSach.isEmpty()) {
            JLabel lblEmpty = new JLabel("Không tìm thấy sản phẩm nào phù hợp...", SwingConstants.CENTER);
            lblEmpty.setFont(new Font("Segoe UI", Font.ITALIC, 16));
            gridPanel.add(lblEmpty);
        } else {
            for (SanPham sp : danhSach) {
                gridPanel.add(createProductCard(sp));
            }
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    // ========================================================
    // GIAO DIỆN CARD & STYLE
    // ========================================================

    private JPanel createProductCard(SanPham sp) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblAnh = new JLabel();
        lblAnh.setHorizontalAlignment(SwingConstants.CENTER);
        lblAnh.setPreferredSize(new Dimension(200, 200));
        lblAnh.setIcon(loadAndResizeImage(sp.getHinhAnh(), 200, 200));
        card.add(lblAnh, BorderLayout.NORTH);

        JPanel pnlInfo = new JPanel(new GridLayout(4, 1, 0, 5));
        pnlInfo.setBackground(Color.WHITE);
        
        JLabel lblTen = new JLabel(sp.getTenSP());
        lblTen.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTen.setForeground(new Color(30, 30, 30));
        
        JLabel lblGia = new JLabel(currencyVN.format(sp.getGiaBan()));
        lblGia.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblGia.setForeground(new Color(220, 53, 69)); 
        
        JLabel lblChiTiet = new JLabel("Size: " + sp.getKichCo() + " | Màu: " + sp.getMauSac());
        lblChiTiet.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblChiTiet.setForeground(Color.GRAY);
        
        JLabel lblKho = new JLabel("Kho: " + sp.getSoLuongTon() + " SP");
        lblKho.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblKho.setForeground(new Color(150, 150, 150));

        pnlInfo.add(lblTen);
        pnlInfo.add(lblGia);
        pnlInfo.add(lblChiTiet);
        pnlInfo.add(lblKho);
        
        card.add(pnlInfo, BorderLayout.CENTER);

        JButton btnAddCart = new JButton("THÊM VÀO GIỎ");
        btnAddCart.setBackground(BRAND_GOLD);
        btnAddCart.setForeground(Color.BLACK);
        btnAddCart.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAddCart.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if (sp.getSoLuongTon() <= 0) {
            btnAddCart.setText("ĐÃ HẾT HÀNG");
            btnAddCart.setEnabled(false);
            btnAddCart.setBackground(Color.LIGHT_GRAY);
        } else {
            btnAddCart.addActionListener(e -> xuLyThemVaoGioHang(sp));
        }
        
        card.add(btnAddCart, BorderLayout.SOUTH);

        return card;
    }

    private void styleComboBox(JComboBox<String> cmb) {
        cmb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmb.setBackground(Color.WHITE);
        cmb.setPreferredSize(new Dimension(130, 30));
    }

    // ========================================================
    // DATABASE LOGIC THÊM VÀO GIỎ
    // ========================================================

    private void xuLyThemVaoGioHang(SanPham sp) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); 

            String maGH = "";
            
            String sqlCheckGio = "SELECT MaGH FROM GIOHANG WHERE MaKH = ?";
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheckGio)) {
                psCheck.setString(1, currentMaKH);
                try (ResultSet rsGio = psCheck.executeQuery()) {
                    if (rsGio.next()) {
                        maGH = rsGio.getString("MaGH"); 
                    } else {
                        maGH = "GH" + System.currentTimeMillis(); 
                        String sqlTaoGio = "INSERT INTO GIOHANG (MaGH, MaKH) VALUES (?, ?)";
                        try (PreparedStatement psTao = conn.prepareStatement(sqlTaoGio)) {
                            psTao.setString(1, maGH);
                            psTao.setString(2, currentMaKH);
                            psTao.executeUpdate();
                        }
                    }
                }
            }

            String sqlCheckChiTiet = "SELECT SoLuong FROM CHITIET_GIOHANG WHERE MaGH = ? AND MaSP = ?";
            try (PreparedStatement psCheckCT = conn.prepareStatement(sqlCheckChiTiet)) {
                psCheckCT.setString(1, maGH);
                psCheckCT.setString(2, sp.getMaSP());
                try (ResultSet rsCT = psCheckCT.executeQuery()) {
                    if (rsCT.next()) {
                        conn.rollback(); 
                        JOptionPane.showMessageDialog(this, 
                            "Sản phẩm [" + sp.getTenSP() + "] đã có trong giỏ hàng!\nBạn có thể thay đổi số lượng ở tab Giỏ Hàng.", 
                            "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                        return; 
                    }
                }
            }

            String sqlInsertCT = "INSERT INTO CHITIET_GIOHANG (MaGH, MaSP, SoLuong) VALUES (?, ?, 1)";
            try (PreparedStatement psIns = conn.prepareStatement(sqlInsertCT)) {
                psIns.setString(1, maGH);
                psIns.setString(2, sp.getMaSP());
                psIns.executeUpdate();
            }

            conn.commit(); 
            JOptionPane.showMessageDialog(this, "Đã thêm [" + sp.getTenSP() + "] vào giỏ hàng!\nHãy sang tab 'GIỎ HÀNG' để thanh toán nhé.");

        } catch (Exception ex) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException e) { e.printStackTrace(); }
            }
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi kết nối CSDL khi thêm vào giỏ hàng!\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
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